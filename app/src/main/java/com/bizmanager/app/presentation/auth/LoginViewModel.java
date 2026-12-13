package com.bizmanager.app.presentation.auth;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.UserEntity;
import com.bizmanager.app.data.repository.AuthRepository;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.utils.Resource;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for Google Sign-In and initial session restoration.
 */
@HiltViewModel
public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final BusinessRepository businessRepository;

    @Inject
    public LoginViewModel(
            @NonNull AuthRepository authRepository,
            @NonNull BusinessRepository businessRepository) {
        this.authRepository = authRepository;
        this.businessRepository = businessRepository;
    }

    public boolean isAuthenticated() {
        return authRepository.isAuthenticated();
    }

    @NonNull
    public LiveData<Resource<UserEntity>> signInWithGoogle(@NonNull Activity activity) {
        return authRepository.signInWithGoogle(activity);
    }

    @NonNull
    public LiveData<Resource<List<BusinessEntity>>> loadUserBusinesses() {
        return businessRepository.refreshUserBusinesses();
    }

    @NonNull
    public String getActiveBusinessId() {
        return businessRepository.getActiveBusinessId();
    }
}
