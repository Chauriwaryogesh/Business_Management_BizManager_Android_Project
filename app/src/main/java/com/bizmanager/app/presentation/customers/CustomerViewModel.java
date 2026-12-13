package com.bizmanager.app.presentation.customers;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.CustomerRepository;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.Resource;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class CustomerViewModel extends ViewModel {

    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;
    private final CustomerDao customerDao;
    private final AppExecutors executors;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    @Inject
    public CustomerViewModel(
            @NonNull CustomerRepository customerRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull CustomerDao customerDao,
            @NonNull AppExecutors executors) {
        this.customerRepository = customerRepository;
        this.businessRepository = businessRepository;
        this.customerDao = customerDao;
        this.executors = executors;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<List<CustomerEntity>> observeCustomers() {
        return Transformations.switchMap(searchQuery, query ->
                Transformations.map(customerRepository.observeCustomers(getBusinessId()), list -> {
                    if (list == null) return new ArrayList<>();
                    String q = query != null ? query.trim().toLowerCase() : "";
                    if (q.isEmpty()) return list;
                    List<CustomerEntity> filtered = new ArrayList<>();
                    for (CustomerEntity c : list) {
                        if (c.getCustomerName().toLowerCase().contains(q)
                                || c.getMobileNumber().contains(q)) {
                            filtered.add(c);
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
            customerRepository.refreshCustomers(id);
        }
    }

    @NonNull
    public LiveData<CustomerEntity> observeCustomer(@NonNull String customerId) {
        return customerRepository.observeCustomer(getBusinessId(), customerId);
    }

    @NonNull
    public LiveData<List<LedgerEntryEntity>> observeLedger(@NonNull String customerId) {
        return customerRepository.observeCustomerLedger(getBusinessId(), customerId);
    }

    @NonNull
    public LiveData<CustomerEntity> loadCustomerOnce(@NonNull String customerId) {
        MutableLiveData<CustomerEntity> live = new MutableLiveData<>();
        executors.diskIO().execute(() -> live.postValue(customerDao.getCustomerByIdSync(getBusinessId(), customerId)));
        return live;
    }

    @NonNull
    public LiveData<Resource<CustomerEntity>> saveCustomer(@NonNull CustomerEntity customer, boolean isNew) {
        return customerRepository.saveCustomer(customer, isNew);
    }

    @NonNull
    public LiveData<Resource<Void>> archiveCustomer(@NonNull String customerId) {
        return customerRepository.archiveCustomer(getBusinessId(), customerId);
    }
}
