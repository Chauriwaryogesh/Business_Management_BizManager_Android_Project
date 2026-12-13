package com.bizmanager.app.presentation.business;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.domain.model.BusinessRegistrationRequest;
import com.bizmanager.app.domain.validation.BusinessValidator;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.Resource;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for the Business Setup Wizard.
 */
@HiltViewModel
public class BusinessSetupViewModel extends ViewModel {

    private final BusinessRepository businessRepository;

    @Inject
    public BusinessSetupViewModel(@NonNull BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    @NonNull
    public LiveData<Resource<BusinessEntity>> registerBusiness(@NonNull BusinessRegistrationRequest request) {
        String validationError = BusinessValidator.validate(request);
        if (validationError != null) {
            MutableLiveData<Resource<BusinessEntity>> errorLive = new MutableLiveData<>();
            errorLive.setValue(Resource.error(AppError.validation(validationError), null));
            return errorLive;
        }
        return businessRepository.registerBusiness(request);
    }

    @Nullable
    public String validateOnly(@NonNull BusinessRegistrationRequest request) {
        return BusinessValidator.validate(request);
    }
}
