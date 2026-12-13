package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Offline synchronization queue entry.
 * Tracks pending local mutations with idempotency keys for conflict-safe cloud sync.
 */
@Entity(
        tableName = "sync_queue",
        indices = {
                @Index(value = {"businessId", "syncStatus"}),
                @Index(value = {"idempotencyKey"}, unique = true)
        }
)
public class SyncQueueEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String businessId;

    @NonNull
    private String entityType;

    @NonNull
    private String entityId;

    @NonNull
    private String operationType;

    @NonNull
    private String payload;

    @NonNull
    private String idempotencyKey;

    private long createdAt;
    private int retryCount;

    @NonNull
    private String syncStatus;

    @Nullable
    private String lastError;

    public SyncQueueEntity(
            @NonNull String businessId,
            @NonNull String entityType,
            @NonNull String entityId,
            @NonNull String operationType,
            @NonNull String payload,
            @NonNull String idempotencyKey,
            long createdAt,
            int retryCount,
            @NonNull String syncStatus,
            @Nullable String lastError) {
        this.businessId = businessId;
        this.entityType = entityType;
        this.entityId = entityId;
        this.operationType = operationType;
        this.payload = payload;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
        this.retryCount = retryCount;
        this.syncStatus = syncStatus;
        this.lastError = lastError;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(@NonNull String businessId) {
        this.businessId = businessId;
    }

    @NonNull
    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(@NonNull String entityType) {
        this.entityType = entityType;
    }

    @NonNull
    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(@NonNull String entityId) {
        this.entityId = entityId;
    }

    @NonNull
    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(@NonNull String operationType) {
        this.operationType = operationType;
    }

    @NonNull
    public String getPayload() {
        return payload;
    }

    public void setPayload(@NonNull String payload) {
        this.payload = payload;
    }

    @NonNull
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(@NonNull String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    @NonNull
    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(@NonNull String syncStatus) {
        this.syncStatus = syncStatus;
    }

    @Nullable
    public String getLastError() {
        return lastError;
    }

    public void setLastError(@Nullable String lastError) {
        this.lastError = lastError;
    }
}
