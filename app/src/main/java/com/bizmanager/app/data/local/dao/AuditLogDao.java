package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.AuditLogEntity;

import java.util.List;

/**
 * Data Access Object for business audit logs.
 */
@Dao
public interface AuditLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AuditLogEntity log);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AuditLogEntity> logs);

    @Query("SELECT * FROM audit_logs WHERE businessId = :businessId ORDER BY createdAt DESC LIMIT 200")
    LiveData<List<AuditLogEntity>> observeAuditLogs(String businessId);

    @Query("SELECT * FROM audit_logs WHERE businessId = :businessId ORDER BY createdAt DESC LIMIT :limit")
    List<AuditLogEntity> getRecentLogsSync(String businessId, int limit);
}
