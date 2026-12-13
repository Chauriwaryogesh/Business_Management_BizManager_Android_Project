package com.bizmanager.app.presentation.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentLoginBinding;
import com.bizmanager.app.utils.Resource;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Google Sign-In screen using Android Credential Manager and FirebaseAuth.
 */
@AndroidEntryPoint
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private LoginViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        if (viewModel.isAuthenticated()) {
            routeAuthenticatedUser();
            return;
        }

        binding.btnGoogleSignIn.setOnClickListener(v -> startGoogleSignIn());
    }

    private void startGoogleSignIn() {
        if (!isAdded()) {
            return;
        }
        viewModel.signInWithGoogle(requireActivity()).observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                case OFFLINE_CACHED:
                    setLoading(false);
                    routeAuthenticatedUser();
                    break;
                case ERROR:
                    setLoading(false);
                    String msg = resource.getError() != null
                            ? resource.getError().getMessage()
                            : getString(R.string.error_generic_auth);
                    Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void routeAuthenticatedUser() {
        setLoading(true);
        viewModel.loadUserBusinesses().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || resource.getStatus() == Resource.Status.LOADING) {
                return;
            }
            setLoading(false);
            NavController navController = NavHostFragment.findNavController(this);
            if (resource.getData() == null || resource.getData().isEmpty()) {
                navController.navigate(R.id.action_loginFragment_to_businessSetupFragment);
            } else if (viewModel.getActiveBusinessId().isEmpty()) {
                navController.navigate(R.id.action_loginFragment_to_businessSelectionFragment);
            } else {
                navController.navigate(R.id.action_loginFragment_to_dashboardFragment);
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnGoogleSignIn.setEnabled(!loading);
        binding.progressSignIn.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
