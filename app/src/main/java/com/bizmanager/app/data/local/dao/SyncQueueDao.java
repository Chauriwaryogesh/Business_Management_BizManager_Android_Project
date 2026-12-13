package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.SyncQueueEntity;

import java.util.List;

/**
 * Data Access Object for the offline synchronization queue.
 */
@Dao
public interface SyncQueueDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long enqueue(SyncQueueEntity item);

    @Query("SELECT * FROM sync_queue WHERE syncStatus IN ('PENDING', 'FAILED') AND retryCount < :maxRetries ORDER BY createdAt ASC")
    List<SyncQueueEntity> getPendingOperationsSync(int maxRetries);

    @Query("SELECT * FROM sync_queue WHERE businessId = :businessId ORDER BY createdAt DESC LIMIT 200")
    LiveData<List<SyncQueueEntity>> observeQueueForBusiness(String businessId);

    @Query("SELECT COUNT(*) FROM sync_queue WHERE businessId = :businessId AND syncStatus IN ('PENDING', 'FAILED', 'IN_PROGRESS')")
    LiveData<Integer> observePendingCount(String businessId);

    @Query("SELECT COUNT(*) FROM sync_queue WHERE businessId = :businessId AND syncStatus = 'FAILED'")
    LiveData<Integer> observeFailedCount(String businessId);

    @Query("SELECT COUNT(*) FROM sync_queue WHERE businessId = :businessId AND syncStatus = 'CONFLICT'")
    LiveData<Integer> observeConflictCount(String businessId);

    @Query("UPDATE sync_queue SET syncStatus = :status, retryCount = :retryCount, lastError = :lastError WHERE id = :id")
    void updateStatus(long id, String status, int retryCount, String lastError);

    @Query("UPDATE sync_queue SET syncStatus = 'PENDING', retryCount = 0, lastError = NULL, payload = :updatedPayload WHERE id = :id")
    void resetForForcePush(long id, String updatedPayload);

    @Query("UPDATE sync_queue SET syncStatus = 'PENDING', retryCount = 0, lastError = NULL WHERE businessId = :businessId AND syncStatus IN ('FAILED', 'CONFLICT')")
    void resetAllFailedForBusiness(String businessId);

    @Query("DELETE FROM sync_queue WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM sync_queue WHERE syncStatus = 'SYNCED' AND createdAt < :olderThanMillis")
    void pruneSyncedOlderThan(long olderThanMillis);

    @Query("DELETE FROM sync_queue WHERE businessId = :businessId AND syncStatus = 'SYNCED'")
    void clearSyncedForBusiness(String businessId);
}
