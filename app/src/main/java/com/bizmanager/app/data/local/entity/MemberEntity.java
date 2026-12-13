package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;

/**
 * Local Room entity mirroring businesses/{businessId}/members/{uid}.
 * Enables offline RBAC checks and multi-business membership lookup.
 */
@Entity(
        tableName = "members",
        primaryKeys = {"businessId", "uid"},
        indices = {@Index(value = {"uid"})}
)
public class MemberEntity {

    @NonNull
    private String businessId;

    @NonNull
    private String uid;

    @NonNull
    private String role;

    @Nullable
    private String permissionsJson;

    @Nullable
    private String displayName;

    @Nullable
    private String email;

    private boolean isActive;
    private long joinedAt;
    private long updatedAt;

    public MemberEntity(
            @NonNull String businessId,
            @NonNull String uid,
            @NonNull String role,
            @Nullable String permissionsJson,
            @Nullable String displayName,
            @Nullable String email,
            boolean isActive,
            long joinedAt,
            long updatedAt) {
        this.businessId = businessId;
        this.uid = uid;
        this.role = role;
        this.permissionsJson = permissionsJson;
        this.displayName = displayName;
        this.email = email;
        this.isActive = isActive;
        this.joinedAt = joinedAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(@NonNull String businessId) {
        this.businessId = businessId;
    }

    @NonNull
    public String getUid() {
        return uid;
    }

    public void setUid(@NonNull String uid) {
        this.uid = uid;
    }

    @NonNull
    public String getRole() {
        return role;
    }

    public void setRole(@NonNull String role) {
        this.role = role;
    }

    @Nullable
    public String getPermissionsJson() {
        return permissionsJson;
    }

    public void setPermissionsJson(@Nullable String permissionsJson) {
        this.permissionsJson = permissionsJson;
    }

    @Nullable
    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(@Nullable String displayName) {
        this.displayName = displayName;
    }

    @Nullable
    public String getEmail() {
        return email;
    }

    public void setEmail(@Nullable String email) {
        this.email = email;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public long getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(long joinedAt) {
        this.joinedAt = joinedAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
