package com.bizmanager.app.data.remote.dto;

/**
 * Firestore DTO for businesses/{businessId}/auditLogs/{logId}.
 */
public class AuditLogDto {

    public String logId;
    public String businessId;
    public String actorUid;
    public String actorName;
    public String action;
    public String targetType;
    public String targetId;
    public String summary;
    public long createdAt;

    public AuditLogDto() {
        // Required no-arg constructor for Firestore
    }

    public AuditLogDto(
            String logId,
            String businessId,
            String actorUid,
            String actorName,
            String action,
            String targetType,
            String targetId,
            String summary,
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
}
