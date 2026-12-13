package com.bizmanager.app.presentation.staff;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.data.local.entity.InvitationEntity;
import com.bizmanager.app.databinding.FragmentInviteStaffBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Form screen to invite a new Manager or Staff member to the active business.
 */
@AndroidEntryPoint
public class InviteStaffFragment extends Fragment {

    private FragmentInviteStaffBinding binding;
    private StaffViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInviteStaffBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(StaffViewModel.class);

        binding.btnSendInvite.setOnClickListener(v -> submitInvite());
    }

    private void submitInvite() {
        String name = binding.etStaffName.getText() != null ? binding.etStaffName.getText().toString() : "";
        String email = binding.etStaffEmail.getText() != null ? binding.etStaffEmail.getText().toString() : "";
        String role = binding.rbRoleManager.isChecked() ? AppConstants.ROLE_MANAGER : AppConstants.ROLE_STAFF;

        binding.btnSendInvite.setEnabled(false);
        viewModel.inviteStaff(name, email, role).observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                return;
            }
            binding.btnSendInvite.setEnabled(true);
            if ((res.status == Resource.Status.SUCCESS || res.status == Resource.Status.OFFLINE_CACHED)
                    && res.data != null) {
                showInviteCodeDialog(res.data);
            } else if (res.status == Resource.Status.ERROR && res.error != null) {
                Toast.makeText(requireContext(), res.error.userMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showInviteCodeDialog(@NonNull InvitationEntity invite) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Invitation Created")
                .setMessage("Share this 6-character invite code with " + invite.getInviteeName()
                        + " (" + invite.getEmail() + "):\n\nCode: " + invite.getInviteCode())
                .setPositiveButton(android.R.string.ok, (d, w) ->
                        NavHostFragment.findNavController(this).navigateUp())
                .setCancelable(false)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
