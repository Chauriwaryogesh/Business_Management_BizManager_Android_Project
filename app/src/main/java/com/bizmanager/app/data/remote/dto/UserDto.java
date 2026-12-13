package com.bizmanager.app.data.remote.dto;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.PropertyName;

/**
 * Firestore DTO for users/{uid}.
 * Never stores passwords or OAuth access tokens.
 */
public class UserDto {

    private String uid;
    private String displayName;
    private String email;
    private String photoUrl;
    private String phoneNumber;
    private String accountStatus;
    private long createdAt;
    private long updatedAt;

    public UserDto() {
        // Required no-arg constructor for Firestore deserialization
    }

    public UserDto(
            String uid,
            @Nullable String displayName,
            @Nullable String email,
            @Nullable String photoUrl,
            @Nullable String phoneNumber,
            String accountStatus,
            long createdAt,
            long updatedAt) {
        this.uid = uid;
        this.displayName = displayName;
        this.email = email;
        this.photoUrl = photoUrl;
        this.phoneNumber = phoneNumber;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PropertyName("uid")
    public String getUid() { return uid; }
    @PropertyName("uid")
    public void setUid(String uid) { this.uid = uid; }

    @PropertyName("displayName")
    public String getDisplayName() { return displayName; }
    @PropertyName("displayName")
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    @PropertyName("email")
    public String getEmail() { return email; }
    @PropertyName("email")
    public void setEmail(String email) { this.email = email; }

    @PropertyName("photoUrl")
    public String getPhotoUrl() { return photoUrl; }
    @PropertyName("photoUrl")
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    @PropertyName("phoneNumber")
    public String getPhoneNumber() { return phoneNumber; }
    @PropertyName("phoneNumber")
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @PropertyName("accountStatus")
    public String getAccountStatus() { return accountStatus; }
    @PropertyName("accountStatus")
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    @PropertyName("createdAt")
    public long getCreatedAt() { return createdAt; }
    @PropertyName("createdAt")
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @PropertyName("updatedAt")
    public long getUpdatedAt() { return updatedAt; }
    @PropertyName("updatedAt")
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
