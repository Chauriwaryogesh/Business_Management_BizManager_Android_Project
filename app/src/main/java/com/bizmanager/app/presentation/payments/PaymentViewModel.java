package com.bizmanager.app.presentation.payments;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.PurchaseDao;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.PaymentEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.CustomerRepository;
import com.bizmanager.app.data.repository.PaymentRepository;
import com.bizmanager.app.data.repository.SupplierRepository;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.Resource;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class PaymentViewModel extends ViewModel {

    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final BusinessRepository businessRepository;
    private final InvoiceDao invoiceDao;
    private final PurchaseDao purchaseDao;
    private final FirebaseAuth firebaseAuth;
    private final AppExecutors executors;

    private final MutableLiveData<String> directionFilter = new MutableLiveData<>("ALL");

    @Inject
    public PaymentViewModel(
            @NonNull PaymentRepository paymentRepository,
            @NonNull CustomerRepository customerRepository,
            @NonNull SupplierRepository supplierRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull InvoiceDao invoiceDao,
            @NonNull PurchaseDao purchaseDao,
            @NonNull FirebaseAuth firebaseAuth,
            @NonNull AppExecutors executors) {
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.businessRepository = businessRepository;
        this.invoiceDao = invoiceDao;
        this.purchaseDao = purchaseDao;
        this.firebaseAuth = firebaseAuth;
        this.executors = executors;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public String getCurrentUserId() {
        return firebaseAuth.getCurrentUser() != null ? firebaseAuth.getCurrentUser().getUid() : "local_user";
    }

    @NonNull
    public LiveData<List<PaymentEntity>> observePayments() {
        return Transformations.switchMap(directionFilter, dir ->
                Transformations.map(paymentRepository.observePayments(getBusinessId()), list -> {
                    if (list == null) return new ArrayList<>();
                    if (dir == null || "ALL".equals(dir)) return list;
                    List<PaymentEntity> filtered = new ArrayList<>();
                    for (PaymentEntity p : list) {
                        if (dir.equalsIgnoreCase(p.getDirection())) {
                            filtered.add(p);
                        }
                    }
                    return filtered;
                })
        );
    }

    public void setDirectionFilter(@NonNull String direction) {
        directionFilter.setValue(direction);
    }

    public void refresh() {
        String id = getBusinessId();
        if (!id.isEmpty()) {
            paymentRepository.refreshPayments(id);
        }
    }

    @NonNull
    public LiveData<List<CustomerEntity>> observeCustomers() {
        return customerRepository.observeCustomers(getBusinessId());
    }

    @NonNull
    public LiveData<List<SupplierEntity>> observeSuppliers() {
        return supplierRepository.observeSuppliers(getBusinessId());
    }

    @NonNull
    public LiveData<List<InvoiceEntity>> loadOpenInvoices(@NonNull String customerId) {
        MutableLiveData<List<InvoiceEntity>> live = new MutableLiveData<>();
        executors.diskIO().execute(() ->
                live.postValue(invoiceDao.getOpenInvoicesForCustomerSync(getBusinessId(), customerId)));
        return live;
    }

    @NonNull
    public LiveData<List<PurchaseEntity>> loadOpenPurchases(@NonNull String supplierId) {
        MutableLiveData<List<PurchaseEntity>> live = new MutableLiveData<>();
        executors.diskIO().execute(() ->
                live.postValue(purchaseDao.getOpenPurchasesForSupplierSync(getBusinessId(), supplierId)));
        return live;
    }

    @NonNull
    public LiveData<Resource<PaymentEntity>> recordPayment(
            @NonNull String direction,
            @NonNull String partyId,
            @NonNull String partyName,
            @Nullable String referenceId,
            long amountMinor,
            @NonNull String paymentMode,
            @Nullable String referenceNumber,
            @Nullable String notes) {
        return paymentRepository.recordPayment(
                getBusinessId(),
                direction,
                partyId,
                partyName,
                referenceId,
                amountMinor,
                paymentMode,
                referenceNumber,
                notes,
                getCurrentUserId()
        );
    }
}
