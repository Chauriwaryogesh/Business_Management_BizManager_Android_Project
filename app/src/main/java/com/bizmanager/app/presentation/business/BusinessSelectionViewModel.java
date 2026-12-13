package com.bizmanager.app.presentation.business;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.utils.Resource;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for listing and switching between isolated business accounts.
 */
@HiltViewModel
public class BusinessSelectionViewModel extends ViewModel {

    private final BusinessRepository businessRepository;

    @Inject
    public BusinessSelectionViewModel(@NonNull BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    @NonNull
    public LiveData<List<BusinessEntity>> observeLocalBusinesses() {
        return businessRepository.observeLocalBusinesses();
    }

    @NonNull
    public LiveData<Resource<List<BusinessEntity>>> refreshBusinesses() {
        return businessRepository.refreshUserBusinesses();
    }

    @NonNull
    public String getActiveBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    public void selectBusiness(@NonNull String businessId) {
        businessRepository.setActiveBusinessId(businessId);
    }
}
