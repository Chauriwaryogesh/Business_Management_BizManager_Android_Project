package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/invitations/{invitationId}.
 */
@Entity(
        tableName = "invitations",
        indices = {
                @Index(value = {"businessId", "status"}),
                @Index(value = {"email", "status"})
        }
)
public class InvitationEntity {

    @PrimaryKey
    @NonNull
    private String invitationId;

    @NonNull
    private String businessId;

    @NonNull
    private String email;

    @NonNull
    private String inviteeName;

    @NonNull
    private String role;

    @NonNull
    private String inviteCode;

    @NonNull
    private String status;

    @NonNull
    private String invitedByUid;

    @Nullable
    private String invitedByName;

    private long createdAt;
    private long expiresAt;
    private long updatedAt;

    public InvitationEntity(
            @NonNull String invitationId,
            @NonNull String businessId,
            @NonNull String email,
            @NonNull String inviteeName,
            @NonNull String role,
            @NonNull String inviteCode,
            @NonNull String status,
            @NonNull String invitedByUid,
            @Nullable String invitedByName,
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

    @NonNull public String getInvitationId() { return invitationId; }
    public void setInvitationId(@NonNull String invitationId) { this.invitationId = invitationId; }

    @NonNull public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull public String getEmail() { return email; }
    public void setEmail(@NonNull String email) { this.email = email; }

    @NonNull public String getInviteeName() { return inviteeName; }
    public void setInviteeName(@NonNull String inviteeName) { this.inviteeName = inviteeName; }

    @NonNull public String getRole() { return role; }
    public void setRole(@NonNull String role) { this.role = role; }

    @NonNull public String getInviteCode() { return inviteCode; }
    public void setInviteCode(@NonNull String inviteCode) { this.inviteCode = inviteCode; }

    @NonNull public String getStatus() { return status; }
    public void setStatus(@NonNull String status) { this.status = status; }

    @NonNull public String getInvitedByUid() { return invitedByUid; }
    public void setInvitedByUid(@NonNull String invitedByUid) { this.invitedByUid = invitedByUid; }

    @Nullable public String getInvitedByName() { return invitedByName; }
    public void setInvitedByName(@Nullable String invitedByName) { this.invitedByName = invitedByName; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
