package com.bizmanager.app.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.hilt.work.HiltWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.domain.sync.SyncConflictResolver;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;

/**
 * Background synchronization worker powered by WorkManager + Hilt.
 * Dispatches queued local mutations for all business entities to Firestore
 * with conflict detection, retry tracking, and stale-record pruning.
 */
@HiltWorker
public class SyncWorker extends Worker {

    private static final String TAG = "SyncWorker";
    private static final long FIRESTORE_TIMEOUT_SEC = 15L;
    private static final long PRUNE_AGE_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {}.getType();

    private final SyncQueueDao syncQueueDao;
    private final FirebaseFirestore firestore;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;

    @AssistedInject
    public SyncWorker(
            @Assisted @NonNull Context context,
            @Assisted @NonNull WorkerParameters workerParams,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull FirebaseFirestore firestore,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson) {
        super(context, workerParams);
        this.syncQueueDao = syncQueueDao;
        this.firestore = firestore;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
    }

    @NonNull
    @Override
    public Result doWork() {
        if (!networkMonitor.checkCurrentConnectivity()) {
            Log.d(TAG, "No network connectivity; deferring sync.");
            return Result.retry();
        }

        boolean hasRetryableFailure = false;
        try {
            List<SyncQueueEntity> pending = syncQueueDao.getPendingOperationsSync(AppConstants.MAX_SYNC_RETRIES);
            Log.d(TAG, "Processing " + pending.size() + " pending sync operations.");

            for (SyncQueueEntity item : pending) {
                String subcollection = SyncConflictResolver.resolveSubcollection(item.getEntityType());
                if (subcollection.isEmpty()) {
                    syncQueueDao.updateStatus(
                            item.getId(),
                            AppConstants.SYNC_FAILED,
                            AppConstants.MAX_SYNC_RETRIES,
                            "Unknown entity type: " + item.getEntityType()
                    );
                    continue;
                }

                syncQueueDao.updateStatus(item.getId(), AppConstants.SYNC_IN_PROGRESS, item.getRetryCount(), null);
                DocumentReference docRef = firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(item.getBusinessId())
                        .collection(subcollection)
                        .document(item.getEntityId());

                try {
                    if (AppConstants.OP_DELETE.equals(item.getOperationType())) {
                        Tasks.await(docRef.delete(), FIRESTORE_TIMEOUT_SEC, TimeUnit.SECONDS);
                        syncQueueDao.updateStatus(item.getId(), AppConstants.SYNC_SYNCED, item.getRetryCount(), null);
                        continue;
                    }

                    if (AppConstants.OP_UPDATE.equals(item.getOperationType())) {
                        DocumentSnapshot remoteSnap = Tasks.await(docRef.get(), FIRESTORE_TIMEOUT_SEC, TimeUnit.SECONDS);
                        if (remoteSnap.exists()) {
                            Long remoteUpdatedObj = remoteSnap.getLong("updatedAt");
                            long remoteUpdatedAt = remoteUpdatedObj != null ? remoteUpdatedObj : 0L;
                            long localUpdatedAt = SyncConflictResolver.extractUpdatedAt(item.getPayload());
                            if (SyncConflictResolver.isConflict(localUpdatedAt, remoteUpdatedAt, item.getOperationType())) {
                                syncQueueDao.updateStatus(
                                        item.getId(),
                                        AppConstants.SYNC_CONFLICT,
                                        item.getRetryCount(),
                                        "Cloud record was modified more recently than this offline edit."
                                );
                                continue;
                            }
                        }
                    }

                    Map<String, Object> payloadMap = gson.fromJson(item.getPayload(), MAP_TYPE);
                    if (payloadMap == null) {
                        syncQueueDao.updateStatus(
                                item.getId(),
                                AppConstants.SYNC_FAILED,
                                AppConstants.MAX_SYNC_RETRIES,
                                "Empty or invalid sync payload"
                        );
                        continue;
                    }

                    Tasks.await(docRef.set(payloadMap, SetOptions.merge()), FIRESTORE_TIMEOUT_SEC, TimeUnit.SECONDS);
                    syncQueueDao.updateStatus(item.getId(), AppConstants.SYNC_SYNCED, item.getRetryCount(), null);
                } catch (Exception itemEx) {
                    int nextRetry = item.getRetryCount() + 1;
                    String msg = itemEx.getMessage() != null ? itemEx.getMessage() : "Sync error";
                    syncQueueDao.updateStatus(item.getId(), AppConstants.SYNC_FAILED, nextRetry, msg);
                    if (nextRetry < AppConstants.MAX_SYNC_RETRIES) {
                        hasRetryableFailure = true;
                    }
                    Log.w(TAG, "Failed syncing " + item.getEntityType() + "/" + item.getEntityId(), itemEx);
                }
            }

            syncQueueDao.pruneSyncedOlderThan(System.currentTimeMillis() - PRUNE_AGE_MS);
            return hasRetryableFailure ? Result.retry() : Result.success();
        } catch (Exception e) {
            Log.e(TAG, "SyncWorker encountered unexpected error", e);
            return Result.retry();
        }
    }
}
