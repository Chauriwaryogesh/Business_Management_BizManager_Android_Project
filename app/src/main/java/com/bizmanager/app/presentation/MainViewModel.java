package com.bizmanager.app.presentation;

import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.repository.AuthRepository;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.constants.AppConstants;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * Shared ViewModel for MainActivity observing connectivity, auth state, and active business context.
 */
@HiltViewModel
public class MainViewModel extends ViewModel {

    private final NetworkMonitor networkMonitor;
    private final AuthRepository authRepository;
    private final BusinessDao businessDao;
    private final SyncQueueDao syncQueueDao;
    private final SharedPreferences uiPrefs;
    private final MutableLiveData<String> activeBusinessId = new MutableLiveData<>();

    @Inject
    public MainViewModel(
            @NonNull NetworkMonitor networkMonitor,
            @NonNull AuthRepository authRepository,
            @NonNull BusinessDao businessDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull SharedPreferences uiPrefs) {
        this.networkMonitor = networkMonitor;
        this.authRepository = authRepository;
        this.businessDao = businessDao;
        this.syncQueueDao = syncQueueDao;
        this.uiPrefs = uiPrefs;
        this.activeBusinessId.setValue(uiPrefs.getString(AppConstants.PREF_ACTIVE_BUSINESS_ID, ""));
    }

    public boolean isAuthenticated() {
        return authRepository.isAuthenticated();
    }

    @NonNull
    public LiveData<Boolean> getIsOnline() {
        return networkMonitor.getIsOnline();
    }

    @NonNull
    public LiveData<String> getActiveBusinessId() {
        return activeBusinessId;
    }

    @NonNull
    public LiveData<BusinessEntity> observeActiveBusiness() {
        return Transformations.switchMap(activeBusinessId, businessDao::observeBusinessById);
    }

    @NonNull
    public LiveData<Integer> observePendingSyncCount(@NonNull String businessId) {
        return syncQueueDao.observePendingCount(businessId);
    }

    public void refreshActiveBusinessId() {
        String current = uiPrefs.getString(AppConstants.PREF_ACTIVE_BUSINESS_ID, "");
        if (!current.equals(activeBusinessId.getValue())) {
            activeBusinessId.setValue(current);
        }
    }
}
