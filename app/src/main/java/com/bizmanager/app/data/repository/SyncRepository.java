package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.domain.sync.SyncConflictResolver;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.workers.SyncScheduler;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository for observing offline sync queue state, retrying failed items,
 * and resolving synchronization conflicts.
 */
@Singleton
public class SyncRepository {

    private final SyncQueueDao syncQueueDao;
    private final SyncScheduler syncScheduler;
    private final AppExecutors executors;

    @Inject
    public SyncRepository(
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull SyncScheduler syncScheduler,
            @NonNull AppExecutors executors) {
        this.syncQueueDao = syncQueueDao;
        this.syncScheduler = syncScheduler;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<SyncQueueEntity>> observeQueue(@NonNull String businessId) {
        return syncQueueDao.observeQueueForBusiness(businessId);
    }

    @NonNull
    public LiveData<Integer> observePendingCount(@NonNull String businessId) {
        return syncQueueDao.observePendingCount(businessId);
    }

    @NonNull
    public LiveData<Integer> observeFailedCount(@NonNull String businessId) {
        return syncQueueDao.observeFailedCount(businessId);
    }

    @NonNull
    public LiveData<Integer> observeConflictCount(@NonNull String businessId) {
        return syncQueueDao.observeConflictCount(businessId);
    }

    public void triggerSyncNow() {
        syncScheduler.triggerImmediateSync();
    }

    public void retryAllFailed(@NonNull String businessId) {
        executors.diskIO().execute(() -> {
            syncQueueDao.resetAllFailedForBusiness(businessId);
            syncScheduler.triggerImmediateSync();
        });
    }

    public void resolveKeepLocalAndRetry(@NonNull SyncQueueEntity item) {
        executors.diskIO().execute(() -> {
            String bumpedPayload = SyncConflictResolver.bumpUpdatedAt(
                    item.getPayload(), System.currentTimeMillis());
            syncQueueDao.resetForForcePush(item.getId(), bumpedPayload);
            syncScheduler.triggerImmediateSync();
        });
    }

    public void resolveDiscardLocal(@NonNull SyncQueueEntity item) {
        executors.diskIO().execute(() -> syncQueueDao.deleteById(item.getId()));
    }

    public void clearSynced(@NonNull String businessId) {
        executors.diskIO().execute(() -> syncQueueDao.clearSyncedForBusiness(businessId));
    }
}
