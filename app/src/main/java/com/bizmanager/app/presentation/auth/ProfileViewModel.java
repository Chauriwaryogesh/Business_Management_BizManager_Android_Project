package com.bizmanager.app.presentation.auth;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.UserEntity;
import com.bizmanager.app.data.repository.AuthRepository;
import com.bizmanager.app.utils.Resource;
import com.google.firebase.auth.FirebaseUser;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for viewing user profile, signing out, and account deletion with re-auth.
 */
@HiltViewModel
public class ProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;

    @Inject
    public ProfileViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @Nullable
    public LiveData<UserEntity> observeUser() {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        return user != null ? authRepository.observeLocalUser(user.getUid()) : null;
    }

    @NonNull
    public LiveData<Resource<Void>> signOut(@NonNull Activity activity) {
        return authRepository.signOut(activity);
    }

    @NonNull
    public LiveData<Resource<Void>> deleteAccount(@NonNull Activity activity) {
        return authRepository.reauthenticateAndDeleteAccount(activity);
    }
}
