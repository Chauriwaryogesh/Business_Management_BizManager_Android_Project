package com.bizmanager.app.presentation.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentMoreBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Hub for Reports, Expenses, Purchases, Payments, Suppliers, Inventory, Categories,
 * Staff Management, Business Switching, and Profile.
 */
@AndroidEntryPoint
public class MoreFragment extends Fragment {

    private FragmentMoreBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.cardReports.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_reportsFragment)
        );

        binding.cardExpenses.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_expensesFragment)
        );

        binding.cardPurchases.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_purchasesFragment)
        );

        binding.cardPayments.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_paymentsFragment)
        );

        binding.cardSuppliers.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_suppliersFragment)
        );

        binding.cardInventory.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_inventoryDashboardFragment)
        );

        binding.cardCategories.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_categoryManagementFragment)
        );

        binding.cardStaffManagement.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_staffManagementFragment)
        );

        binding.cardSyncCenter.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_syncStatusFragment)
        );

        binding.cardBackupRestore.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_backupRestoreFragment)
        );

        binding.cardSwitchBusiness.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_businessSelectionFragment)
        );

        binding.cardNewBusiness.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_businessSetupFragment)
        );

        binding.cardProfile.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_moreFragment_to_profileFragment)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
