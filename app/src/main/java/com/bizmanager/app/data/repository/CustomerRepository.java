package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.dao.LedgerEntryDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.CustomerDto;
import com.bizmanager.app.domain.validation.PartyValidator;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Offline-first repository for Customer CRUD, Ledger timeline, and balance reconciliation.
 */
@Singleton
public class CustomerRepository {

    private final FirebaseFirestore firestore;
    private final CustomerDao customerDao;
    private final LedgerEntryDao ledgerEntryDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public CustomerRepository(
            @NonNull FirebaseFirestore firestore,
            @NonNull CustomerDao customerDao,
            @NonNull LedgerEntryDao ledgerEntryDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.firestore = firestore;
        this.customerDao = customerDao;
        this.ledgerEntryDao = ledgerEntryDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    public static long computeCustomerBalanceMinor(
            long openingBalanceMinor, long totalSalesMinor, long totalPaidMinor) {
        return openingBalanceMinor + totalSalesMinor - totalPaidMinor;
    }

    @NonNull
    public LiveData<List<CustomerEntity>> observeCustomers(@NonNull String businessId) {
        return customerDao.observeActiveCustomers(businessId);
    }

    @NonNull
    public LiveData<CustomerEntity> observeCustomer(@NonNull String businessId, @NonNull String customerId) {
        return customerDao.observeCustomerById(businessId, customerId);
    }

    @NonNull
    public LiveData<List<LedgerEntryEntity>> observeCustomerLedger(@NonNull String businessId, @NonNull String customerId) {
        return ledgerEntryDao.observeLedgerForParty(businessId, AppConstants.PARTY_CUSTOMER, customerId);
    }

    public void refreshCustomers(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_CUSTOMERS)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<CustomerEntity> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        CustomerDto dto = doc.toObject(CustomerDto.class);
                        if (dto != null) {
                            list.add(toEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> customerDao.upsertAll(list));
                });
    }

    @NonNull
    public LiveData<Resource<CustomerEntity>> saveCustomer(@NonNull CustomerEntity customer, boolean isNew) {
        MutableLiveData<Resource<CustomerEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        String error = PartyValidator.validateCustomer(
                customer.getCustomerName(),
                customer.getMobileNumber(),
                customer.getEmail(),
                customer.getGstin(),
                customer.getCreditLimitMinor()
        );
        if (error != null) {
            result.setValue(Resource.error(AppError.validation(error), null));
            return result;
        }

        executors.diskIO().execute(() -> {
            customerDao.upsert(customer);

            if (isNew && customer.getOpeningBalanceMinor() != 0L) {
                LedgerEntryEntity openingEntry = new LedgerEntryEntity(
                        UUID.randomUUID().toString(),
                        customer.getBusinessId(),
                        AppConstants.PARTY_CUSTOMER,
                        customer.getCustomerId(),
                        "OPENING",
                        customer.getCustomerId(),
                        "Opening Balance",
                        customer.getOpeningBalanceMinor(),
                        0L,
                        customer.getOpeningBalanceMinor(),
                        System.currentTimeMillis()
                );
                ledgerEntryDao.insert(openingEntry);
            }

            CustomerDto dto = toDto(customer);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(customer.getBusinessId())
                        .collection(AppConstants.SUB_CUSTOMERS)
                        .document(customer.getCustomerId())
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(customer)))
                        .addOnFailureListener(e -> {
                            enqueueSync(customer.getBusinessId(), customer.getCustomerId(),
                                    isNew ? AppConstants.OP_CREATE : AppConstants.OP_UPDATE, dto);
                            result.postValue(Resource.offlineCached(customer));
                        });
            } else {
                enqueueSync(customer.getBusinessId(), customer.getCustomerId(),
                        isNew ? AppConstants.OP_CREATE : AppConstants.OP_UPDATE, dto);
                result.postValue(Resource.offlineCached(customer));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Void>> archiveCustomer(@NonNull String businessId, @NonNull String customerId) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        long now = System.currentTimeMillis();
        executors.diskIO().execute(() -> {
            customerDao.archiveCustomer(businessId, customerId, now);
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(businessId)
                    .collection(AppConstants.SUB_CUSTOMERS)
                    .document(customerId)
                    .update("isActive", false, "updatedAt", now)
                    .addOnSuccessListener(unused -> result.postValue(Resource.success(null)))
                    .addOnFailureListener(e -> result.postValue(Resource.offlineCached(null)));
        });
        return result;
    }

    private void enqueueSync(@NonNull String businessId, @NonNull String id, @NonNull String op, @NonNull CustomerDto dto) {
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId, "CUSTOMER", id, op, gson.toJson(dto),
                "CUST_" + id + "_" + op + "_" + System.currentTimeMillis(),
                System.currentTimeMillis(), 0, AppConstants.SYNC_PENDING, null
        ));
    }

    @NonNull
    private CustomerEntity toEntity(@NonNull CustomerDto d) {
        return new CustomerEntity(
                d.getCustomerId(), d.getBusinessId(), d.getCustomerName(), d.getMobileNumber(),
                d.getEmail(), d.getBillingAddress(), d.getShippingAddress(), d.getGstin(),
                d.getCustomerType() != null ? d.getCustomerType() : "RETAIL",
                d.getCreditLimitMinor(), d.getOpeningBalanceMinor(), d.getCurrentBalanceMinor(),
                d.getTotalSalesMinor(), d.getTotalPaidMinor(), d.isActive(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    @NonNull
    private CustomerDto toDto(@NonNull CustomerEntity e) {
        CustomerDto d = new CustomerDto();
        d.setCustomerId(e.getCustomerId());
        d.setBusinessId(e.getBusinessId());
        d.setCustomerName(e.getCustomerName());
        d.setMobileNumber(e.getMobileNumber());
        d.setEmail(e.getEmail());
        d.setBillingAddress(e.getBillingAddress());
        d.setShippingAddress(e.getShippingAddress());
        d.setGstin(e.getGstin());
        d.setCustomerType(e.getCustomerType());
        d.setCreditLimitMinor(e.getCreditLimitMinor());
        d.setOpeningBalanceMinor(e.getOpeningBalanceMinor());
        d.setCurrentBalanceMinor(e.getCurrentBalanceMinor());
        d.setTotalSalesMinor(e.getTotalSalesMinor());
        d.setTotalPaidMinor(e.getTotalPaidMinor());
        d.setActive(e.isActive());
        d.setCreatedAt(e.getCreatedAt());
        d.setUpdatedAt(e.getUpdatedAt());
        return d;
    }
}
