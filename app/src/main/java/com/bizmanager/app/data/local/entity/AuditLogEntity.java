package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/auditLogs/{logId}.
 */
@Entity(
        tableName = "audit_logs",
        indices = {@Index(value = {"businessId", "createdAt"})}
)
public class AuditLogEntity {

    @PrimaryKey
    @NonNull
    private String logId;

    @NonNull
    private String businessId;

    @NonNull
    private String actorUid;

    @NonNull
    private String actorName;

    @NonNull
    private String action;

    @NonNull
    private String targetType;

    @Nullable
    private String targetId;

    @NonNull
    private String summary;

    private long createdAt;

    public AuditLogEntity(
            @NonNull String logId,
            @NonNull String businessId,
            @NonNull String actorUid,
            @NonNull String actorName,
            @NonNull String action,
            @NonNull String targetType,
            @Nullable String targetId,
            @NonNull String summary,
            long createdAt) {
        this.logId = logId;
        this.businessId = businessId;
        this.actorUid = actorUid;
        this.actorName = actorName;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.summary = summary;
        this.createdAt = createdAt;
    }

    @NonNull public String getLogId() { return logId; }
    public void setLogId(@NonNull String logId) { this.logId = logId; }

    @NonNull public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull public String getActorUid() { return actorUid; }
    public void setActorUid(@NonNull String actorUid) { this.actorUid = actorUid; }

    @NonNull public String getActorName() { return actorName; }
    public void setActorName(@NonNull String actorName) { this.actorName = actorName; }

    @NonNull public String getAction() { return action; }
    public void setAction(@NonNull String action) { this.action = action; }

    @NonNull public String getTargetType() { return targetType; }
    public void setTargetType(@NonNull String targetType) { this.targetType = targetType; }

    @Nullable public String getTargetId() { return targetId; }
    public void setTargetId(@Nullable String targetId) { this.targetId = targetId; }

    @NonNull public String getSummary() { return summary; }
    public void setSummary(@NonNull String summary) { this.summary = summary; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
