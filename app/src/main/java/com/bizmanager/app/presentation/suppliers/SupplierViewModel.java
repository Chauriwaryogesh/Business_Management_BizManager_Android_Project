package com.bizmanager.app.presentation.suppliers;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.SupplierRepository;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.Resource;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SupplierViewModel extends ViewModel {

    private final SupplierRepository supplierRepository;
    private final BusinessRepository businessRepository;
    private final SupplierDao supplierDao;
    private final AppExecutors executors;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    @Inject
    public SupplierViewModel(
            @NonNull SupplierRepository supplierRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull SupplierDao supplierDao,
            @NonNull AppExecutors executors) {
        this.supplierRepository = supplierRepository;
        this.businessRepository = businessRepository;
        this.supplierDao = supplierDao;
        this.executors = executors;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<List<SupplierEntity>> observeSuppliers() {
        return Transformations.switchMap(searchQuery, query ->
                Transformations.map(supplierRepository.observeSuppliers(getBusinessId()), list -> {
                    if (list == null) return new ArrayList<>();
                    String q = query != null ? query.trim().toLowerCase() : "";
                    if (q.isEmpty()) return list;
                    List<SupplierEntity> filtered = new ArrayList<>();
                    for (SupplierEntity s : list) {
                        if (s.getSupplierName().toLowerCase().contains(q)
                                || s.getMobileNumber().contains(q)) {
                            filtered.add(s);
                        }
                    }
                    return filtered;
                })
        );
    }

    public void setSearchQuery(@NonNull String q) {
        searchQuery.setValue(q);
    }

    public void refresh() {
        String id = getBusinessId();
        if (!id.isEmpty()) {
            supplierRepository.refreshSuppliers(id);
        }
    }

    @NonNull
    public LiveData<SupplierEntity> observeSupplier(@NonNull String supplierId) {
        return supplierRepository.observeSupplier(getBusinessId(), supplierId);
    }

    @NonNull
    public LiveData<List<LedgerEntryEntity>> observeLedger(@NonNull String supplierId) {
        return supplierRepository.observeSupplierLedger(getBusinessId(), supplierId);
    }

    @NonNull
    public LiveData<SupplierEntity> loadSupplierOnce(@NonNull String supplierId) {
        MutableLiveData<SupplierEntity> live = new MutableLiveData<>();
        executors.diskIO().execute(() -> live.postValue(supplierDao.getSupplierByIdSync(getBusinessId(), supplierId)));
        return live;
    }

    @NonNull
    public LiveData<Resource<SupplierEntity>> saveSupplier(@NonNull SupplierEntity supplier, boolean isNew) {
        return supplierRepository.saveSupplier(supplier, isNew);
    }

    @NonNull
    public LiveData<Resource<Void>> archiveSupplier(@NonNull String supplierId) {
        return supplierRepository.archiveSupplier(getBusinessId(), supplierId);
    }
}
