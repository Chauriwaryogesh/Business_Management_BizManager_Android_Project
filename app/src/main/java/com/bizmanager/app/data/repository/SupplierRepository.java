package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.LedgerEntryDao;
import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.SupplierDto;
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
 * Offline-first repository for Supplier CRUD, Ledger timeline, and payable reconciliation.
 */
@Singleton
public class SupplierRepository {

    private final FirebaseFirestore firestore;
    private final SupplierDao supplierDao;
    private final LedgerEntryDao ledgerEntryDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public SupplierRepository(
            @NonNull FirebaseFirestore firestore,
            @NonNull SupplierDao supplierDao,
            @NonNull LedgerEntryDao ledgerEntryDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.firestore = firestore;
        this.supplierDao = supplierDao;
        this.ledgerEntryDao = ledgerEntryDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    public static long computeSupplierBalanceMinor(
            long openingBalanceMinor, long totalPurchasesMinor, long totalPaidMinor) {
        return openingBalanceMinor + totalPurchasesMinor - totalPaidMinor;
    }

    @NonNull
    public LiveData<List<SupplierEntity>> observeSuppliers(@NonNull String businessId) {
        return supplierDao.observeActiveSuppliers(businessId);
    }

    @NonNull
    public LiveData<SupplierEntity> observeSupplier(@NonNull String businessId, @NonNull String supplierId) {
        return supplierDao.observeSupplierById(businessId, supplierId);
    }

    @NonNull
    public LiveData<List<LedgerEntryEntity>> observeSupplierLedger(@NonNull String businessId, @NonNull String supplierId) {
        return ledgerEntryDao.observeLedgerForParty(businessId, AppConstants.PARTY_SUPPLIER, supplierId);
    }

    public void refreshSuppliers(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_SUPPLIERS)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<SupplierEntity> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        SupplierDto dto = doc.toObject(SupplierDto.class);
                        if (dto != null) {
                            list.add(toEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> supplierDao.upsertAll(list));
                });
    }

    @NonNull
    public LiveData<Resource<SupplierEntity>> saveSupplier(@NonNull SupplierEntity supplier, boolean isNew) {
        MutableLiveData<Resource<SupplierEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        String error = PartyValidator.validateSupplier(
                supplier.getSupplierName(),
                supplier.getMobileNumber(),
                supplier.getEmail(),
                supplier.getGstin()
        );
        if (error != null) {
            result.setValue(Resource.error(AppError.validation(error), null));
            return result;
        }

        executors.diskIO().execute(() -> {
            supplierDao.upsert(supplier);

            if (isNew && supplier.getOpeningBalanceMinor() != 0L) {
                LedgerEntryEntity openingEntry = new LedgerEntryEntity(
                        UUID.randomUUID().toString(),
                        supplier.getBusinessId(),
                        AppConstants.PARTY_SUPPLIER,
                        supplier.getSupplierId(),
                        "OPENING",
                        supplier.getSupplierId(),
                        "Opening Payable Balance",
                        supplier.getOpeningBalanceMinor(),
                        0L,
                        supplier.getOpeningBalanceMinor(),
                        System.currentTimeMillis()
                );
                ledgerEntryDao.insert(openingEntry);
            }

            SupplierDto dto = toDto(supplier);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(supplier.getBusinessId())
                        .collection(AppConstants.SUB_SUPPLIERS)
                        .document(supplier.getSupplierId())
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(supplier)))
                        .addOnFailureListener(e -> {
                            enqueueSync(supplier.getBusinessId(), supplier.getSupplierId(),
                                    isNew ? AppConstants.OP_CREATE : AppConstants.OP_UPDATE, dto);
                            result.postValue(Resource.offlineCached(supplier));
                        });
            } else {
                enqueueSync(supplier.getBusinessId(), supplier.getSupplierId(),
                        isNew ? AppConstants.OP_CREATE : AppConstants.OP_UPDATE, dto);
                result.postValue(Resource.offlineCached(supplier));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Void>> archiveSupplier(@NonNull String businessId, @NonNull String supplierId) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        long now = System.currentTimeMillis();
        executors.diskIO().execute(() -> {
            supplierDao.archiveSupplier(businessId, supplierId, now);
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(businessId)
                    .collection(AppConstants.SUB_SUPPLIERS)
                    .document(supplierId)
                    .update("isActive", false, "updatedAt", now)
                    .addOnSuccessListener(unused -> result.postValue(Resource.success(null)))
                    .addOnFailureListener(e -> result.postValue(Resource.offlineCached(null)));
        });
        return result;
    }

    private void enqueueSync(@NonNull String businessId, @NonNull String id, @NonNull String op, @NonNull SupplierDto dto) {
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId, "SUPPLIER", id, op, gson.toJson(dto),
                "SUPP_" + id + "_" + op + "_" + System.currentTimeMillis(),
                System.currentTimeMillis(), 0, AppConstants.SYNC_PENDING, null
        ));
    }

    @NonNull
    private SupplierEntity toEntity(@NonNull SupplierDto d) {
        return new SupplierEntity(
                d.getSupplierId(), d.getBusinessId(), d.getSupplierName(), d.getContactPerson(),
                d.getMobileNumber(), d.getEmail(), d.getAddress(), d.getGstin(),
                d.getOpeningBalanceMinor(), d.getCurrentBalanceMinor(),
                d.getTotalPurchasesMinor(), d.getTotalPaidMinor(),
                d.isActive(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    @NonNull
    private SupplierDto toDto(@NonNull SupplierEntity e) {
        SupplierDto d = new SupplierDto();
        d.setSupplierId(e.getSupplierId());
        d.setBusinessId(e.getBusinessId());
        d.setSupplierName(e.getSupplierName());
        d.setContactPerson(e.getContactPerson());
        d.setMobileNumber(e.getMobileNumber());
        d.setEmail(e.getEmail());
        d.setAddress(e.getAddress());
        d.setGstin(e.getGstin());
        d.setOpeningBalanceMinor(e.getOpeningBalanceMinor());
        d.setCurrentBalanceMinor(e.getCurrentBalanceMinor());
        d.setTotalPurchasesMinor(e.getTotalPurchasesMinor());
        d.setTotalPaidMinor(e.getTotalPaidMinor());
        d.setActive(e.isActive());
        d.setCreatedAt(e.getCreatedAt());
        d.setUpdatedAt(e.getUpdatedAt());
        return d;
    }
}
