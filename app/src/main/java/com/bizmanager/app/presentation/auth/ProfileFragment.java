package com.bizmanager.app.presentation.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.UserEntity;
import com.bizmanager.app.databinding.FragmentProfileBinding;
import com.bizmanager.app.utils.Resource;
import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Displays authenticated user profile, logout, and re-authenticated account deletion.
 */
@AndroidEntryPoint
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        LiveData<UserEntity> userLiveData = viewModel.observeUser();
        if (userLiveData != null) {
            userLiveData.observe(getViewLifecycleOwner(), user -> {
                if (user != null) {
                    binding.tvUserName.setText(user.getDisplayName());
                    binding.tvUserEmail.setText(user.getEmail());
                    if (user.getPhotoUrl() != null) {
                        Glide.with(this)
                                .load(user.getPhotoUrl())
                                .circleCrop()
                                .into(binding.ivUserAvatar);
                    }
                }
            });
        }

        binding.btnSignOut.setOnClickListener(v -> confirmSignOut());
        binding.btnDeleteAccount.setOnClickListener(v -> confirmAccountDeletion());
    }

    private void confirmSignOut() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.sign_out_title)
                .setMessage(R.string.sign_out_confirm_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.sign_out, (dialog, which) -> executeSignOut())
                .show();
    }

    private void executeSignOut() {
        viewModel.signOut(requireActivity()).observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS) {
                NavHostFragment.findNavController(this).navigate(R.id.action_global_loginFragment);
            } else if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(), R.string.error_sign_out_failed, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void confirmAccountDeletion() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_confirm_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete_account, (dialog, which) -> executeDeleteAccount())
                .show();
    }

    private void executeDeleteAccount() {
        viewModel.deleteAccount(requireActivity()).observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            if (resource.getStatus() == Resource.Status.SUCCESS) {
                NavHostFragment.findNavController(this).navigate(R.id.action_global_loginFragment);
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                String msg = resource.getError() != null
                        ? resource.getError().getMessage()
                        : getString(R.string.error_generic_auth);
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
