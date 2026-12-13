package com.bizmanager.app.presentation.staff;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.AuditLogEntity;
import com.bizmanager.app.data.local.entity.InvitationEntity;
import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.databinding.FragmentStaffManagementBinding;
import com.bizmanager.app.security.PermissionManager;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Staff Management hub: Members, Pending/Past Invitations, RBAC Permissions, and Audit Logs.
 */
@AndroidEntryPoint
public class StaffManagementFragment extends Fragment {

    private static final int TAB_MEMBERS = 0;
    private static final int TAB_INVITATIONS = 1;
    private static final int TAB_AUDIT = 2;

    private FragmentStaffManagementBinding binding;
    private StaffViewModel viewModel;

    private StaffMemberAdapter memberAdapter;
    private InvitationAdapter invitationAdapter;
    private AuditLogAdapter auditLogAdapter;

    private int activeTab = TAB_MEMBERS;
    private boolean canManageStaff = false;
    private List<MemberEntity> latestMembers;
    private List<InvitationEntity> latestInvitations;
    private List<AuditLogEntity> latestLogs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStaffManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(StaffViewModel.class);

        memberAdapter = new StaffMemberAdapter(this::onMemberClicked);
        invitationAdapter = new InvitationAdapter(this::confirmRevokeInvitation);
        auditLogAdapter = new AuditLogAdapter();

        binding.rvStaff.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStaff.setAdapter(memberAdapter);

        binding.toggleStaffTab.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.btn_tab_members) {
                activeTab = TAB_MEMBERS;
                binding.rvStaff.setAdapter(memberAdapter);
            } else if (checkedId == R.id.btn_tab_invitations) {
                activeTab = TAB_INVITATIONS;
                binding.rvStaff.setAdapter(invitationAdapter);
            } else if (checkedId == R.id.btn_tab_audit) {
                activeTab = TAB_AUDIT;
                binding.rvStaff.setAdapter(auditLogAdapter);
            }
            updateEmptyState();
        });

        binding.fabInviteStaff.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_staffManagementFragment_to_inviteStaffFragment)
        );

        binding.btnJoinByCode.setOnClickListener(v -> showJoinByCodeDialog());

        observeData();
        viewModel.refreshAll();
    }

    private void observeData() {
        if (viewModel.observeCurrentMember() != null) {
            viewModel.observeCurrentMember().observe(getViewLifecycleOwner(), current -> {
                canManageStaff = viewModel.canManageStaff(current);
                binding.fabInviteStaff.setVisibility(canManageStaff ? View.VISIBLE : View.GONE);
                invitationAdapter.setCanManage(canManageStaff);
            });
        }

        viewModel.observeMembers().observe(getViewLifecycleOwner(), members -> {
            latestMembers = members;
            memberAdapter.submitList(members);
            if (activeTab == TAB_MEMBERS) {
                updateEmptyState();
            }
        });

        viewModel.observeInvitations().observe(getViewLifecycleOwner(), invites -> {
            latestInvitations = invites;
            invitationAdapter.submitList(invites);
            if (activeTab == TAB_INVITATIONS) {
                updateEmptyState();
            }
        });

        viewModel.observeAuditLogs().observe(getViewLifecycleOwner(), logs -> {
            latestLogs = logs;
            auditLogAdapter.submitList(logs);
            if (activeTab == TAB_AUDIT) {
                updateEmptyState();
            }
        });
    }

    private void updateEmptyState() {
        boolean isEmpty;
        if (activeTab == TAB_MEMBERS) {
            isEmpty = latestMembers == null || latestMembers.isEmpty();
        } else if (activeTab == TAB_INVITATIONS) {
            isEmpty = latestInvitations == null || latestInvitations.isEmpty();
        } else {
            isEmpty = latestLogs == null || latestLogs.isEmpty();
        }
        binding.tvEmptyStaff.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void onMemberClicked(@NonNull MemberEntity member) {
        if (!canManageStaff || AppConstants.ROLE_OWNER.equals(member.getRole())) {
            return;
        }
        String suspendLabel = member.isActive() ? "Suspend Member" : "Reactivate Member";
        String[] options = new String[]{
                "Change Role (Manager / Staff)",
                "Customize Permissions",
                suspendLabel,
                "Remove Member"
        };

        String title = member.getDisplayName() != null ? member.getDisplayName() : member.getEmail();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showChangeRoleDialog(member);
                    } else if (which == 1) {
                        showCustomizePermissionsDialog(member);
                    } else if (which == 2) {
                        toggleMemberStatus(member);
                    } else if (which == 3) {
                        confirmRemoveMember(member);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showChangeRoleDialog(@NonNull MemberEntity member) {
        String[] roles = new String[]{AppConstants.ROLE_MANAGER, AppConstants.ROLE_STAFF};
        int checked = AppConstants.ROLE_MANAGER.equals(member.getRole()) ? 0 : 1;
        final int[] selected = {checked};

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Select Role")
                .setSingleChoiceItems(roles, checked, (d, which) -> selected[0] = which)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String newRole = roles[selected[0]];
                    viewModel.updateMemberRoleAndPermissions(member.getUid(), newRole, null)
                            .observe(getViewLifecycleOwner(), res -> handleActionResult(res, "Role updated"));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showCustomizePermissionsDialog(@NonNull MemberEntity member) {
        PermissionManager pm = viewModel.getPermissionManager();
        PermissionManager.Permission[] allPerms = PermissionManager.Permission.values();
        String[] labels = new String[allPerms.length];
        boolean[] checked = new boolean[allPerms.length];

        Set<PermissionManager.Permission> current = pm.parsePermissionsJson(member.getPermissionsJson());
        if (current.isEmpty()) {
            current = pm.getDefaultPermissionsForRole(member.getRole());
        }

        for (int i = 0; i < allPerms.length; i++) {
            labels[i] = allPerms[i].getDisplayLabel();
            checked[i] = current.contains(allPerms[i]);
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Permissions")
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    Set<PermissionManager.Permission> updated = EnumSet.noneOf(PermissionManager.Permission.class);
                    for (int i = 0; i < allPerms.length; i++) {
                        if (checked[i]) {
                            updated.add(allPerms[i]);
                        }
                    }
                    viewModel.updateMemberRoleAndPermissions(member.getUid(), member.getRole(), updated)
                            .observe(getViewLifecycleOwner(), res -> handleActionResult(res, "Permissions updated"));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void toggleMemberStatus(@NonNull MemberEntity member) {
        boolean targetActive = !member.isActive();
        viewModel.setMemberActiveStatus(member.getUid(), targetActive)
                .observe(getViewLifecycleOwner(), res ->
                        handleActionResult(res, targetActive ? "Member reactivated" : "Member suspended"));
    }

    private void confirmRemoveMember(@NonNull MemberEntity member) {
        String name = member.getDisplayName() != null ? member.getDisplayName() : member.getEmail();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Remove Staff Member")
                .setMessage("Remove " + name + " from this business? They will lose access immediately.")
                .setPositiveButton("Remove", (d, w) ->
                        viewModel.removeMember(member.getUid())
                                .observe(getViewLifecycleOwner(), res -> handleActionResult(res, "Member removed")))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmRevokeInvitation(@NonNull InvitationEntity invitation) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Revoke Invitation")
                .setMessage("Revoke invitation for " + invitation.getInviteeName() + "?")
                .setPositiveButton("Revoke", (d, w) ->
                        viewModel.revokeInvitation(invitation.getInvitationId())
                                .observe(getViewLifecycleOwner(), res -> handleActionResult(res, "Invitation revoked")))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showJoinByCodeDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("6-character Invite Code");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.btn_join_by_invite_code)
                .setView(input)
                .setPositiveButton("Join", (d, w) -> {
                    String code = input.getText().toString().trim();
                    viewModel.acceptInvitationByCode(code)
                            .observe(getViewLifecycleOwner(), res ->
                                    handleActionResult(res, "Joined business successfully"));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private <T> void handleActionResult(@NonNull Resource<T> res, @NonNull String successMsg) {
        if (res.status == Resource.Status.SUCCESS || res.status == Resource.Status.OFFLINE_CACHED) {
            Toast.makeText(requireContext(), successMsg, Toast.LENGTH_SHORT).show();
        } else if (res.status == Resource.Status.ERROR && res.error != null) {
            Toast.makeText(requireContext(), res.error.userMessage, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
