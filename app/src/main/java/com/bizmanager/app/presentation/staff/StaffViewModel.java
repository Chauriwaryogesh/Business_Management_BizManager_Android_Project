package com.bizmanager.app.presentation.staff;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.AuditLogEntity;
import com.bizmanager.app.data.local.entity.InvitationEntity;
import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.StaffRepository;
import com.bizmanager.app.security.PermissionManager;
import com.bizmanager.app.utils.Resource;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for Staff Management, Invitations, Role/Permission updates, and Audit Logs.
 */
@HiltViewModel
public class StaffViewModel extends ViewModel {

    private final StaffRepository staffRepository;
    private final BusinessRepository businessRepository;
    private final PermissionManager permissionManager;

    @Inject
    public StaffViewModel(
            @NonNull StaffRepository staffRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull PermissionManager permissionManager) {
        this.staffRepository = staffRepository;
        this.businessRepository = businessRepository;
        this.permissionManager = permissionManager;
    }

    @NonNull
    public String getActiveBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<List<MemberEntity>> observeMembers() {
        return staffRepository.observeMembers(getActiveBusinessId());
    }

    @NonNull
    public LiveData<List<InvitationEntity>> observeInvitations() {
        return staffRepository.observeInvitations(getActiveBusinessId());
    }

    @NonNull
    public LiveData<List<AuditLogEntity>> observeAuditLogs() {
        return staffRepository.observeAuditLogs(getActiveBusinessId());
    }

    @Nullable
    public LiveData<MemberEntity> observeCurrentMember() {
        return staffRepository.observeCurrentMember(getActiveBusinessId());
    }

    public boolean canManageStaff(@Nullable MemberEntity currentMember) {
        if (currentMember == null) {
            return false;
        }
        return permissionManager.hasPermissionFromJson(
                currentMember.getRole(),
                currentMember.getPermissionsJson(),
                PermissionManager.Permission.MANAGE_STAFF
        );
    }

    @NonNull
    public PermissionManager getPermissionManager() {
        return permissionManager;
    }

    public void refreshAll() {
        String businessId = getActiveBusinessId();
        if (!businessId.isEmpty()) {
            staffRepository.refreshStaffData(businessId);
        }
    }

    @NonNull
    public LiveData<Resource<InvitationEntity>> inviteStaff(
            @NonNull String name,
            @NonNull String email,
            @NonNull String role) {
        return staffRepository.inviteStaff(getActiveBusinessId(), name, email, role);
    }

    @NonNull
    public LiveData<Resource<Boolean>> revokeInvitation(@NonNull String invitationId) {
        return staffRepository.revokeInvitation(getActiveBusinessId(), invitationId);
    }

    @NonNull
    public LiveData<Resource<MemberEntity>> acceptInvitationByCode(@NonNull String inviteCode) {
        return staffRepository.acceptInvitationByCode(inviteCode);
    }

    @NonNull
    public LiveData<Resource<MemberEntity>> updateMemberRoleAndPermissions(
            @NonNull String targetUid,
            @NonNull String newRole,
            @Nullable Set<PermissionManager.Permission> customPermissions) {
        return staffRepository.updateMemberRoleAndPermissions(
                getActiveBusinessId(), targetUid, newRole, customPermissions);
    }

    @NonNull
    public LiveData<Resource<MemberEntity>> setMemberActiveStatus(
            @NonNull String targetUid,
            boolean active) {
        return staffRepository.setMemberActiveStatus(getActiveBusinessId(), targetUid, active);
    }

    @NonNull
    public LiveData<Resource<Boolean>> removeMember(@NonNull String targetUid) {
        return staffRepository.removeMember(getActiveBusinessId(), targetUid);
    }
}
