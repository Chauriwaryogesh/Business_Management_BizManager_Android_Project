package com.bizmanager.app.presentation.sync;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.SyncRepository;
import com.bizmanager.app.utils.NetworkMonitor;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for the Offline Sync Center and Conflict Resolution screen.
 */
@HiltViewModel
public class SyncViewModel extends ViewModel {

    private final SyncRepository syncRepository;
    private final BusinessRepository businessRepository;
    private final NetworkMonitor networkMonitor;

    @Inject
    public SyncViewModel(
            @NonNull SyncRepository syncRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull NetworkMonitor networkMonitor) {
        this.syncRepository = syncRepository;
        this.businessRepository = businessRepository;
        this.networkMonitor = networkMonitor;
    }

    @NonNull
    public String getActiveBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<Boolean> observeIsOnline() {
        return networkMonitor.getIsOnline();
    }

    @NonNull
    public LiveData<List<SyncQueueEntity>> observeQueue() {
        return syncRepository.observeQueue(getActiveBusinessId());
    }

    @NonNull
    public LiveData<Integer> observePendingCount() {
        return syncRepository.observePendingCount(getActiveBusinessId());
    }

    @NonNull
    public LiveData<Integer> observeFailedCount() {
        return syncRepository.observeFailedCount(getActiveBusinessId());
    }

    @NonNull
    public LiveData<Integer> observeConflictCount() {
        return syncRepository.observeConflictCount(getActiveBusinessId());
    }

    public void triggerSyncNow() {
        syncRepository.triggerSyncNow();
    }

    public void retryAllFailed() {
        syncRepository.retryAllFailed(getActiveBusinessId());
    }

    public void resolveKeepLocal(@NonNull SyncQueueEntity item) {
        syncRepository.resolveKeepLocalAndRetry(item);
    }

    public void resolveDiscardLocal(@NonNull SyncQueueEntity item) {
        syncRepository.resolveDiscardLocal(item);
    }

    public void clearSynced() {
        syncRepository.clearSynced(getActiveBusinessId());
    }
}
