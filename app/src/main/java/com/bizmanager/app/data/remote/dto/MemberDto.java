package com.bizmanager.app.data.remote.dto;

import com.google.firebase.firestore.PropertyName;

import java.util.List;

/**
 * Firestore DTO for businesses/{businessId}/members/{uid}.
 */
public class MemberDto {

    private String businessId;
    private String uid;
    private String role;
    private List<String> permissions;
    private String displayName;
    private String email;
    private boolean isActive;
    private long joinedAt;
    private long updatedAt;

    public MemberDto() {
        // Required no-arg constructor for Firestore
    }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = permissions; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @PropertyName("isActive")
    public boolean isActive() { return isActive; }
    @PropertyName("isActive")
    public void setActive(boolean active) { isActive = active; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
