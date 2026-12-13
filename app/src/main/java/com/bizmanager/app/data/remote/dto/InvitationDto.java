package com.bizmanager.app.data.remote.dto;

/**
 * Firestore DTO for businesses/{businessId}/invitations/{invitationId}.
 */
public class InvitationDto {

    public String invitationId;
    public String businessId;
    public String email;
    public String inviteeName;
    public String role;
    public String inviteCode;
    public String status;
    public String invitedByUid;
    public String invitedByName;
    public long createdAt;
    public long expiresAt;
    public long updatedAt;

    public InvitationDto() {
        // Required no-arg constructor for Firestore
    }

    public InvitationDto(
            String invitationId,
            String businessId,
            String email,
            String inviteeName,
            String role,
            String inviteCode,
            String status,
            String invitedByUid,
            String invitedByName,
            long createdAt,
            long expiresAt,
            long updatedAt) {
        this.invitationId = invitationId;
        this.businessId = businessId;
        this.email = email;
        this.inviteeName = inviteeName;
        this.role = role;
        this.inviteCode = inviteCode;
        this.status = status;
        this.invitedByUid = invitedByUid;
        this.invitedByName = invitedByName;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.updatedAt = updatedAt;
    }
}
