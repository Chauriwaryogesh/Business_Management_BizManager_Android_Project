package com.bizmanager.app.presentation.suppliers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.databinding.FragmentAddEditSupplierBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import java.util.UUID;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AddEditSupplierFragment extends Fragment {

    private FragmentAddEditSupplierBinding binding;
    private SupplierViewModel viewModel;
    private String editingSupplierId;
    private SupplierEntity existingSupplier;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditSupplierBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SupplierViewModel.class);

        if (getArguments() != null) {
            editingSupplierId = getArguments().getString("supplierId");
        }
        if (editingSupplierId != null && !editingSupplierId.isEmpty()) {
            binding.btnArchiveSupplier.setVisibility(View.VISIBLE);
            viewModel.loadSupplierOnce(editingSupplierId).observe(getViewLifecycleOwner(), s -> {
                if (s != null) {
                    existingSupplier = s;
                    populate(s);
                }
            });
        }

        binding.btnSaveSupplier.setOnClickListener(v -> save());
        binding.btnArchiveSupplier.setOnClickListener(v -> {
            if (editingSupplierId != null) {
                viewModel.archiveSupplier(editingSupplierId).observe(getViewLifecycleOwner(), res -> {
                    if (res != null && res.getStatus() != Resource.Status.LOADING) {
                        NavHostFragment.findNavController(this).popBackStack();
                    }
                });
            }
        });
    }

    private void populate(@NonNull SupplierEntity s) {
        binding.etSupplierName.setText(s.getSupplierName());
        binding.etContactPerson.setText(s.getContactPerson());
        binding.etMobile.setText(s.getMobileNumber());
        binding.etEmail.setText(s.getEmail());
        binding.etAddress.setText(s.getAddress());
        binding.etGstin.setText(s.getGstin());
        binding.etOpeningBalance.setText(MoneyUtils.fromMinorUnits(s.getOpeningBalanceMinor()).toPlainString());
        binding.etOpeningBalance.setEnabled(false);
    }

    private void save() {
        try {
            long now = System.currentTimeMillis();
            boolean isNew = existingSupplier == null;
            String id = isNew ? UUID.randomUUID().toString() : existingSupplier.getSupplierId();
            long openingBal = isNew ? MoneyUtils.parseToMinorUnits(textOf(binding.etOpeningBalance))
                    : existingSupplier.getOpeningBalanceMinor();

            SupplierEntity entity = new SupplierEntity(
                    id,
                    viewModel.getBusinessId(),
                    textOf(binding.etSupplierName),
                    textOf(binding.etContactPerson).isEmpty() ? null : textOf(binding.etContactPerson),
                    textOf(binding.etMobile),
                    textOf(binding.etEmail).isEmpty() ? null : textOf(binding.etEmail),
                    textOf(binding.etAddress).isEmpty() ? null : textOf(binding.etAddress),
                    textOf(binding.etGstin).isEmpty() ? null : textOf(binding.etGstin).toUpperCase(),
                    openingBal,
                    isNew ? openingBal : existingSupplier.getCurrentBalanceMinor(),
                    isNew ? 0L : existingSupplier.getTotalPurchasesMinor(),
                    isNew ? 0L : existingSupplier.getTotalPaidMinor(),
                    true,
                    isNew ? now : existingSupplier.getCreatedAt(),
                    now
            );

            viewModel.saveSupplier(entity, isNew).observe(getViewLifecycleOwner(), res -> {
                if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                if (res.getStatus() == Resource.Status.ERROR && res.getError() != null) {
                    Snackbar.make(binding.getRoot(), res.getError().getMessage(), Snackbar.LENGTH_LONG).show();
                } else {
                    NavHostFragment.findNavController(this).popBackStack();
                }
            });
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Invalid numeric value.", Snackbar.LENGTH_SHORT).show();
        }
    }

    @NonNull
    private String textOf(@NonNull android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
