package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.AuditLogDao;
import com.bizmanager.app.data.local.dao.InvitationDao;
import com.bizmanager.app.data.local.dao.MemberDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.AuditLogEntity;
import com.bizmanager.app.data.local.entity.InvitationEntity;
import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.AuditLogDto;
import com.bizmanager.app.data.remote.dto.InvitationDto;
import com.bizmanager.app.data.remote.dto.MemberDto;
import com.bizmanager.app.domain.validation.StaffValidator;
import com.bizmanager.app.security.PermissionManager;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Offline-first repository for Staff Management: members, invitations, RBAC updates, and audit logs.
 */
@Singleton
public class StaffRepository {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final long INVITE_TTL_MS = 7L * 24L * 60L * 60L * 1000L;

    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;
    private final MemberDao memberDao;
    private final InvitationDao invitationDao;
    private final AuditLogDao auditLogDao;
    private final SyncQueueDao syncQueueDao;
    private final PermissionManager permissionManager;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;
    private final SecureRandom secureRandom = new SecureRandom();

    @Inject
    public StaffRepository(
            @NonNull FirebaseAuth firebaseAuth,
            @NonNull FirebaseFirestore firestore,
            @NonNull MemberDao memberDao,
            @NonNull InvitationDao invitationDao,
            @NonNull AuditLogDao auditLogDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull PermissionManager permissionManager,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.firebaseAuth = firebaseAuth;
        this.firestore = firestore;
        this.memberDao = memberDao;
        this.invitationDao = invitationDao;
        this.auditLogDao = auditLogDao;
        this.syncQueueDao = syncQueueDao;
        this.permissionManager = permissionManager;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<MemberEntity>> observeMembers(@NonNull String businessId) {
        return memberDao.observeMembersForBusiness(businessId);
    }

    @NonNull
    public LiveData<List<InvitationEntity>> observeInvitations(@NonNull String businessId) {
        return invitationDao.observeInvitationsForBusiness(businessId);
    }

    @NonNull
    public LiveData<List<AuditLogEntity>> observeAuditLogs(@NonNull String businessId) {
        return auditLogDao.observeAuditLogs(businessId);
    }

    @Nullable
    public LiveData<MemberEntity> observeCurrentMember(@NonNull String businessId) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            return new MutableLiveData<>(null);
        }
        return memberDao.observeMembership(businessId, user.getUid());
    }

    public void refreshStaffData(@NonNull String businessId) {
        if (businessId.isEmpty()) {
            return;
        }
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_MEMBERS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<MemberEntity> members = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        MemberDto dto = doc.toObject(MemberDto.class);
                        if (dto != null) {
                            members.add(toMemberEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> memberDao.upsertAll(members));
                });

        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_INVITATIONS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<InvitationEntity> invites = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        InvitationDto dto = doc.toObject(InvitationDto.class);
                        if (dto != null) {
                            invites.add(toInvitationEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> invitationDao.upsertAll(invites));
                });

        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_AUDIT_LOGS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<AuditLogEntity> logs = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        AuditLogDto dto = doc.toObject(AuditLogDto.class);
                        if (dto != null) {
                            logs.add(toAuditLogEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> auditLogDao.insertAll(logs));
                });
    }

    @NonNull
    public LiveData<Resource<InvitationEntity>> inviteStaff(
            @NonNull String businessId,
            @NonNull String inviteeName,
            @NonNull String email,
            @NonNull String role) {
        MutableLiveData<Resource<InvitationEntity>> result = new MutableLiveData<>();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), null));
            return result;
        }

        String validationError = StaffValidator.validateInvite(inviteeName, email, role);
        if (validationError != null) {
            result.setValue(Resource.error(AppError.validation(validationError), null));
            return result;
        }

        result.setValue(Resource.loading(null));
        executors.diskIO().execute(() -> {
            MemberEntity actor = memberDao.getMembershipSync(businessId, currentUser.getUid());
            if (actor == null || !permissionManager.hasPermissionFromJson(
                    actor.getRole(), actor.getPermissionsJson(), PermissionManager.Permission.MANAGE_STAFF)) {
                result.postValue(Resource.error(AppError.validation("You do not have permission to invite staff."), null));
                return;
            }

            String normalizedEmail = email.trim().toLowerCase();
            MemberEntity existingMember = memberDao.getActiveMemberByEmailSync(businessId, normalizedEmail);
            if (existingMember != null) {
                result.postValue(Resource.error(AppError.validation("This email is already an active member."), null));
                return;
            }

            InvitationEntity existingInvite = invitationDao.getPendingByEmailSync(businessId, normalizedEmail);
            if (existingInvite != null) {
                result.postValue(Resource.error(AppError.validation("A pending invitation already exists for this email."), null));
                return;
            }

            long now = System.currentTimeMillis();
            String actorName = actor.getDisplayName() != null ? actor.getDisplayName() :
                    (currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Owner");
            InvitationEntity entity = new InvitationEntity(
                    UUID.randomUUID().toString(),
                    businessId,
                    normalizedEmail,
                    inviteeName.trim(),
                    role,
                    generateInviteCode(),
                    AppConstants.INVITE_PENDING,
                    currentUser.getUid(),
                    actorName,
                    now,
                    now + INVITE_TTL_MS,
                    now
            );

            invitationDao.upsert(entity);
            recordAuditLogInternal(
                    businessId,
                    currentUser.getUid(),
                    actorName,
                    AppConstants.AUDIT_STAFF_INVITED,
                    "INVITATION",
                    entity.getInvitationId(),
                    "Invited " + entity.getInviteeName() + " (" + entity.getEmail() + ") as " + entity.getRole()
            );

            InvitationDto dto = toInvitationDto(entity);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(businessId)
                        .collection(AppConstants.SUB_INVITATIONS)
                        .document(entity.getInvitationId())
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(entity)))
                        .addOnFailureListener(e -> {
                            enqueueSync(businessId, AppConstants.SUB_INVITATIONS, entity.getInvitationId(), AppConstants.OP_CREATE, dto);
                            result.postValue(Resource.offlineCached(entity));
                        });
            } else {
                enqueueSync(businessId, AppConstants.SUB_INVITATIONS, entity.getInvitationId(), AppConstants.OP_CREATE, dto);
                result.postValue(Resource.offlineCached(entity));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Boolean>> revokeInvitation(@NonNull String businessId, @NonNull String invitationId) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), false));
            return result;
        }
        result.setValue(Resource.loading(null));
        executors.diskIO().execute(() -> {
            MemberEntity actor = memberDao.getMembershipSync(businessId, currentUser.getUid());
            if (actor == null || !permissionManager.hasPermissionFromJson(
                    actor.getRole(), actor.getPermissionsJson(), PermissionManager.Permission.MANAGE_STAFF)) {
                result.postValue(Resource.error(AppError.validation("Permission denied."), false));
                return;
            }
            InvitationEntity invite = invitationDao.getInvitationByIdSync(invitationId);
            if (invite == null) {
                result.postValue(Resource.error(AppError.validation("Invitation not found."), false));
                return;
            }
            invite.setStatus(AppConstants.INVITE_REVOKED);
            invite.setUpdatedAt(System.currentTimeMillis());
            invitationDao.upsert(invite);

            String actorName = actor.getDisplayName() != null ? actor.getDisplayName() : "Admin";
            recordAuditLogInternal(
                    businessId,
                    currentUser.getUid(),
                    actorName,
                    AppConstants.AUDIT_INVITE_REVOKED,
                    "INVITATION",
                    invitationId,
                    "Revoked invitation for " + invite.getInviteeName() + " (" + invite.getEmail() + ")"
            );

            InvitationDto dto = toInvitationDto(invite);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(businessId)
                        .collection(AppConstants.SUB_INVITATIONS)
                        .document(invitationId)
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(true)))
                        .addOnFailureListener(e -> {
                            enqueueSync(businessId, AppConstants.SUB_INVITATIONS, invitationId, AppConstants.OP_UPDATE, dto);
                            result.postValue(Resource.offlineCached(true));
                        });
            } else {
                enqueueSync(businessId, AppConstants.SUB_INVITATIONS, invitationId, AppConstants.OP_UPDATE, dto);
                result.postValue(Resource.offlineCached(true));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<MemberEntity>> acceptInvitationByCode(@NonNull String rawCode) {
        MutableLiveData<Resource<MemberEntity>> result = new MutableLiveData<>();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            result.setValue(Resource.error(AppError.auth("Please sign in first.", null), null));
            return result;
        }
        String code = rawCode.trim().toUpperCase();
        if (code.length() < 6) {
            result.setValue(Resource.error(AppError.validation("Enter a valid 6-character invite code."), null));
            return result;
        }
        result.setValue(Resource.loading(null));

        if (networkMonitor.checkCurrentConnectivity()) {
            firestore.collectionGroup(AppConstants.SUB_INVITATIONS)
                    .whereEqualTo("inviteCode", code)
                    .whereEqualTo("status", AppConstants.INVITE_PENDING)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        if (!snapshot.isEmpty()) {
                            InvitationDto dto = snapshot.getDocuments().get(0).toObject(InvitationDto.class);
                            if (dto != null) {
                                executors.diskIO().execute(() -> completeAcceptInvitation(toInvitationEntity(dto), currentUser, result));
                                return;
                            }
                        }
                        executors.diskIO().execute(() -> {
                            InvitationEntity local = invitationDao.getPendingByCodeSync(code);
                            if (local != null) {
                                completeAcceptInvitation(local, currentUser, result);
                            } else {
                                result.postValue(Resource.error(AppError.validation("Invalid or expired invite code."), null));
                            }
                        });
                    })
                    .addOnFailureListener(e -> executors.diskIO().execute(() -> {
                        InvitationEntity local = invitationDao.getPendingByCodeSync(code);
                        if (local != null) {
                            completeAcceptInvitation(local, currentUser, result);
                        } else {
                            result.postValue(Resource.error(AppError.network("Could not verify invite code: " + e.getMessage(), e), null));
                        }
                    }));
        } else {
            executors.diskIO().execute(() -> {
                InvitationEntity local = invitationDao.getPendingByCodeSync(code);
                if (local != null) {
                    completeAcceptInvitation(local, currentUser, result);
                } else {
                    result.postValue(Resource.error(AppError.validation("Invite code not found offline."), null));
                }
            });
        }
        return result;
    }

    private void completeAcceptInvitation(
            @NonNull InvitationEntity invite,
            @NonNull FirebaseUser currentUser,
            @NonNull MutableLiveData<Resource<MemberEntity>> result) {
        long now = System.currentTimeMillis();
        if (invite.getExpiresAt() > 0 && now > invite.getExpiresAt()) {
            invite.setStatus(AppConstants.INVITE_EXPIRED);
            invite.setUpdatedAt(now);
            invitationDao.upsert(invite);
            result.postValue(Resource.error(AppError.validation("This invitation has expired."), null));
            return;
        }

        String displayName = currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()
                ? currentUser.getDisplayName() : invite.getInviteeName();
        String email = currentUser.getEmail() != null ? currentUser.getEmail() : invite.getEmail();

        Set<PermissionManager.Permission> defaultPerms = permissionManager.getDefaultPermissionsForRole(invite.getRole());
        MemberEntity member = new MemberEntity(
                invite.getBusinessId(),
                currentUser.getUid(),
                invite.getRole(),
                permissionManager.toPermissionsJson(defaultPerms),
                displayName,
                email,
                true,
                now,
                now
        );

        invite.setStatus(AppConstants.INVITE_ACCEPTED);
        invite.setUpdatedAt(now);

        memberDao.upsert(member);
        invitationDao.upsert(invite);
        recordAuditLogInternal(
                invite.getBusinessId(),
                currentUser.getUid(),
                displayName,
                AppConstants.AUDIT_INVITE_ACCEPTED,
                "MEMBER",
                currentUser.getUid(),
                displayName + " joined as " + invite.getRole()
        );

        MemberDto memberDto = toMemberDto(member, defaultPerms);
        InvitationDto inviteDto = toInvitationDto(invite);
        if (networkMonitor.checkCurrentConnectivity()) {
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(invite.getBusinessId())
                    .collection(AppConstants.SUB_MEMBERS)
                    .document(currentUser.getUid())
                    .set(memberDto);
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(invite.getBusinessId())
                    .collection(AppConstants.SUB_INVITATIONS)
                    .document(invite.getInvitationId())
                    .set(inviteDto)
                    .addOnSuccessListener(unused -> result.postValue(Resource.success(member)))
                    .addOnFailureListener(e -> {
                        enqueueSync(invite.getBusinessId(), AppConstants.SUB_MEMBERS, currentUser.getUid(), AppConstants.OP_CREATE, memberDto);
                        enqueueSync(invite.getBusinessId(), AppConstants.SUB_INVITATIONS, invite.getInvitationId(), AppConstants.OP_UPDATE, inviteDto);
                        result.postValue(Resource.offlineCached(member));
                    });
        } else {
            enqueueSync(invite.getBusinessId(), AppConstants.SUB_MEMBERS, currentUser.getUid(), AppConstants.OP_CREATE, memberDto);
            enqueueSync(invite.getBusinessId(), AppConstants.SUB_INVITATIONS, invite.getInvitationId(), AppConstants.OP_UPDATE, inviteDto);
            result.postValue(Resource.offlineCached(member));
        }
    }

    @NonNull
    public LiveData<Resource<MemberEntity>> updateMemberRoleAndPermissions(
            @NonNull String businessId,
            @NonNull String targetUid,
            @NonNull String newRole,
            @Nullable Set<PermissionManager.Permission> customPermissions) {
        MutableLiveData<Resource<MemberEntity>> result = new MutableLiveData<>();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), null));
            return result;
        }
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            MemberEntity actor = memberDao.getMembershipSync(businessId, currentUser.getUid());
            MemberEntity target = memberDao.getMemberAnyStatusSync(businessId, targetUid);
            if (actor == null || target == null) {
                result.postValue(Resource.error(AppError.validation("Member record not found."), null));
                return;
            }
            String err = StaffValidator.validateRoleChange(
                    actor.getRole(), currentUser.getUid(), targetUid, target.getRole(), newRole);
            if (err != null) {
                result.postValue(Resource.error(AppError.validation(err), null));
                return;
            }

            Set<PermissionManager.Permission> effectivePerms = (customPermissions != null && !customPermissions.isEmpty())
                    ? customPermissions
                    : permissionManager.getDefaultPermissionsForRole(newRole);

            target.setRole(newRole);
            target.setPermissionsJson(permissionManager.toPermissionsJson(effectivePerms));
            target.setUpdatedAt(System.currentTimeMillis());
            memberDao.upsert(target);

            String actorName = actor.getDisplayName() != null ? actor.getDisplayName() : "Admin";
            String targetName = target.getDisplayName() != null ? target.getDisplayName() : target.getEmail();
            recordAuditLogInternal(
                    businessId,
                    currentUser.getUid(),
                    actorName,
                    AppConstants.AUDIT_STAFF_ROLE_UPDATED,
                    "MEMBER",
                    targetUid,
                    "Updated " + targetName + " role to " + newRole
            );

            MemberDto dto = toMemberDto(target, effectivePerms);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(businessId)
                        .collection(AppConstants.SUB_MEMBERS)
                        .document(targetUid)
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(target)))
                        .addOnFailureListener(e -> {
                            enqueueSync(businessId, AppConstants.SUB_MEMBERS, targetUid, AppConstants.OP_UPDATE, dto);
                            result.postValue(Resource.offlineCached(target));
                        });
            } else {
                enqueueSync(businessId, AppConstants.SUB_MEMBERS, targetUid, AppConstants.OP_UPDATE, dto);
                result.postValue(Resource.offlineCached(target));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<MemberEntity>> setMemberActiveStatus(
            @NonNull String businessId,
            @NonNull String targetUid,
            boolean active) {
        MutableLiveData<Resource<MemberEntity>> result = new MutableLiveData<>();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), null));
            return result;
        }
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            MemberEntity actor = memberDao.getMembershipSync(businessId, currentUser.getUid());
            MemberEntity target = memberDao.getMemberAnyStatusSync(businessId, targetUid);
            if (actor == null || target == null) {
                result.postValue(Resource.error(AppError.validation("Member record not found."), null));
                return;
            }
            String err = StaffValidator.validateStatusChange(
                    actor.getRole(), currentUser.getUid(), targetUid, target.getRole());
            if (err != null) {
                result.postValue(Resource.error(AppError.validation(err), null));
                return;
            }

            target.setActive(active);
            target.setUpdatedAt(System.currentTimeMillis());
            memberDao.upsert(target);

            String actorName = actor.getDisplayName() != null ? actor.getDisplayName() : "Admin";
            String targetName = target.getDisplayName() != null ? target.getDisplayName() : target.getEmail();
            recordAuditLogInternal(
                    businessId,
                    currentUser.getUid(),
                    actorName,
                    active ? AppConstants.AUDIT_STAFF_REACTIVATED : AppConstants.AUDIT_STAFF_SUSPENDED,
                    "MEMBER",
                    targetUid,
                    (active ? "Reactivated " : "Suspended ") + targetName
            );

            Set<PermissionManager.Permission> perms = permissionManager.parsePermissionsJson(target.getPermissionsJson());
            MemberDto dto = toMemberDto(target, perms);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(businessId)
                        .collection(AppConstants.SUB_MEMBERS)
                        .document(targetUid)
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(target)))
                        .addOnFailureListener(e -> {
                            enqueueSync(businessId, AppConstants.SUB_MEMBERS, targetUid, AppConstants.OP_UPDATE, dto);
                            result.postValue(Resource.offlineCached(target));
                        });
            } else {
                enqueueSync(businessId, AppConstants.SUB_MEMBERS, targetUid, AppConstants.OP_UPDATE, dto);
                result.postValue(Resource.offlineCached(target));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Boolean>> removeMember(@NonNull String businessId, @NonNull String targetUid) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), false));
            return result;
        }
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            MemberEntity actor = memberDao.getMembershipSync(businessId, currentUser.getUid());
            MemberEntity target = memberDao.getMemberAnyStatusSync(businessId, targetUid);
            if (actor == null || target == null) {
                result.postValue(Resource.error(AppError.validation("Member record not found."), false));
                return;
            }
            String err = StaffValidator.validateStatusChange(
                    actor.getRole(), currentUser.getUid(), targetUid, target.getRole());
            if (err != null) {
                result.postValue(Resource.error(AppError.validation(err), false));
                return;
            }

            String actorName = actor.getDisplayName() != null ? actor.getDisplayName() : "Admin";
            String targetName = target.getDisplayName() != null ? target.getDisplayName() : target.getEmail();
            memberDao.deleteMember(businessId, targetUid);

            recordAuditLogInternal(
                    businessId,
                    currentUser.getUid(),
                    actorName,
                    AppConstants.AUDIT_STAFF_REMOVED,
                    "MEMBER",
                    targetUid,
                    "Removed " + targetName + " from business"
            );

            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(businessId)
                        .collection(AppConstants.SUB_MEMBERS)
                        .document(targetUid)
                        .delete()
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(true)))
                        .addOnFailureListener(e -> {
                            enqueueSync(businessId, AppConstants.SUB_MEMBERS, targetUid, AppConstants.OP_DELETE, null);
                            result.postValue(Resource.offlineCached(true));
                        });
            } else {
                enqueueSync(businessId, AppConstants.SUB_MEMBERS, targetUid, AppConstants.OP_DELETE, null);
                result.postValue(Resource.offlineCached(true));
            }
        });
        return result;
    }

    private void recordAuditLogInternal(
            @NonNull String businessId,
            @NonNull String actorUid,
            @NonNull String actorName,
            @NonNull String action,
            @NonNull String targetType,
            @Nullable String targetId,
            @NonNull String summary) {
        long now = System.currentTimeMillis();
        AuditLogEntity log = new AuditLogEntity(
                UUID.randomUUID().toString(),
                businessId,
                actorUid,
                actorName,
                action,
                targetType,
                targetId,
                summary,
                now
        );
        auditLogDao.insert(log);
        AuditLogDto dto = new AuditLogDto(
                log.getLogId(), businessId, actorUid, actorName,
                action, targetType, targetId, summary, now
        );
        if (networkMonitor.checkCurrentConnectivity()) {
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(businessId)
                    .collection(AppConstants.SUB_AUDIT_LOGS)
                    .document(log.getLogId())
                    .set(dto)
                    .addOnFailureListener(e ->
                            enqueueSync(businessId, AppConstants.SUB_AUDIT_LOGS, log.getLogId(), AppConstants.OP_CREATE, dto));
        } else {
            enqueueSync(businessId, AppConstants.SUB_AUDIT_LOGS, log.getLogId(), AppConstants.OP_CREATE, dto);
        }
    }

    private void enqueueSync(
            @NonNull String businessId,
            @NonNull String collectionName,
            @NonNull String docId,
            @NonNull String op,
            @Nullable Object dto) {
        long now = System.currentTimeMillis();
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId,
                collectionName,
                docId,
                op,
                dto != null ? gson.toJson(dto) : "{}",
                collectionName + "_" + docId + "_" + op + "_" + now,
                now,
                0,
                AppConstants.SYNC_PENDING,
                null
        ));
    }

    @NonNull
    private String generateInviteCode() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(CODE_ALPHABET.charAt(secureRandom.nextInt(CODE_ALPHABET.length())));
        }
        return sb.toString();
    }

    @NonNull
    private MemberDto toMemberDto(@NonNull MemberEntity e, @NonNull Set<PermissionManager.Permission> perms) {
        MemberDto dto = new MemberDto();
        dto.setBusinessId(e.getBusinessId());
        dto.setUid(e.getUid());
        dto.setRole(e.getRole());
        dto.setPermissions(permissionManager.toPermissionNames(perms));
        dto.setDisplayName(e.getDisplayName());
        dto.setEmail(e.getEmail());
        dto.setActive(e.isActive());
        dto.setJoinedAt(e.getJoinedAt());
        dto.setUpdatedAt(e.getUpdatedAt());
        return dto;
    }

    @NonNull
    private MemberEntity toMemberEntity(@NonNull MemberDto d) {
        String permsJson = "[]";
        if (d.getPermissions() != null && !d.getPermissions().isEmpty()) {
            permsJson = gson.toJson(d.getPermissions());
        }
        return new MemberEntity(
                d.getBusinessId(),
                d.getUid(),
                d.getRole(),
                permsJson,
                d.getDisplayName(),
                d.getEmail(),
                d.isActive(),
                d.getJoinedAt(),
                d.getUpdatedAt()
        );
    }

    @NonNull
    private InvitationDto toInvitationDto(@NonNull InvitationEntity e) {
        return new InvitationDto(
                e.getInvitationId(), e.getBusinessId(), e.getEmail(), e.getInviteeName(),
                e.getRole(), e.getInviteCode(), e.getStatus(), e.getInvitedByUid(),
                e.getInvitedByName(), e.getCreatedAt(), e.getExpiresAt(), e.getUpdatedAt()
        );
    }

    @NonNull
    private InvitationEntity toInvitationEntity(@NonNull InvitationDto d) {
        return new InvitationEntity(
                d.invitationId, d.businessId, d.email, d.inviteeName,
                d.role, d.inviteCode, d.status, d.invitedByUid,
                d.invitedByName, d.createdAt, d.expiresAt, d.updatedAt
        );
    }

    @NonNull
    private AuditLogEntity toAuditLogEntity(@NonNull AuditLogDto d) {
        return new AuditLogEntity(
                d.logId, d.businessId, d.actorUid, d.actorName,
                d.action, d.targetType, d.targetId, d.summary, d.createdAt
        );
    }
}
