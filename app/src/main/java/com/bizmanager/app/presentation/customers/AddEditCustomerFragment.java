package com.bizmanager.app.presentation.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.databinding.FragmentAddEditCustomerBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import java.util.UUID;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AddEditCustomerFragment extends Fragment {

    private FragmentAddEditCustomerBinding binding;
    private CustomerViewModel viewModel;
    private String editingCustomerId;
    private CustomerEntity existingCustomer;
    private final String[] customerTypes = {"RETAIL", "WHOLESALE", "B2B"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditCustomerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CustomerViewModel.class);

        binding.actvCustomerType.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, customerTypes));
        binding.actvCustomerType.setText(customerTypes[0], false);

        if (getArguments() != null) {
            editingCustomerId = getArguments().getString("customerId");
        }
        if (editingCustomerId != null && !editingCustomerId.isEmpty()) {
            binding.btnArchiveCustomer.setVisibility(View.VISIBLE);
            viewModel.loadCustomerOnce(editingCustomerId).observe(getViewLifecycleOwner(), c -> {
                if (c != null) {
                    existingCustomer = c;
                    populate(c);
                }
            });
        }

        binding.btnSaveCustomer.setOnClickListener(v -> save());
        binding.btnArchiveCustomer.setOnClickListener(v -> {
            if (editingCustomerId != null) {
                viewModel.archiveCustomer(editingCustomerId).observe(getViewLifecycleOwner(), res -> {
                    if (res != null && res.getStatus() != Resource.Status.LOADING) {
                        NavHostFragment.findNavController(this).popBackStack();
                    }
                });
            }
        });
    }

    private void populate(@NonNull CustomerEntity c) {
        binding.etCustomerName.setText(c.getCustomerName());
        binding.etMobile.setText(c.getMobileNumber());
        binding.etEmail.setText(c.getEmail());
        binding.etBillingAddress.setText(c.getBillingAddress());
        binding.etShippingAddress.setText(c.getShippingAddress());
        binding.etGstin.setText(c.getGstin());
        binding.actvCustomerType.setText(c.getCustomerType(), false);
        binding.etCreditLimit.setText(MoneyUtils.fromMinorUnits(c.getCreditLimitMinor()).toPlainString());
        binding.etOpeningBalance.setText(MoneyUtils.fromMinorUnits(c.getOpeningBalanceMinor()).toPlainString());
        binding.etOpeningBalance.setEnabled(false);
    }

    private void save() {
        try {
            long now = System.currentTimeMillis();
            boolean isNew = existingCustomer == null;
            String id = isNew ? UUID.randomUUID().toString() : existingCustomer.getCustomerId();
            long creditLimit = MoneyUtils.parseToMinorUnits(textOf(binding.etCreditLimit));
            long openingBal = isNew ? MoneyUtils.parseToMinorUnits(textOf(binding.etOpeningBalance))
                    : existingCustomer.getOpeningBalanceMinor();

            CustomerEntity entity = new CustomerEntity(
                    id,
                    viewModel.getBusinessId(),
                    textOf(binding.etCustomerName),
                    textOf(binding.etMobile),
                    textOf(binding.etEmail).isEmpty() ? null : textOf(binding.etEmail),
                    textOf(binding.etBillingAddress).isEmpty() ? null : textOf(binding.etBillingAddress),
                    textOf(binding.etShippingAddress).isEmpty() ? null : textOf(binding.etShippingAddress),
                    textOf(binding.etGstin).isEmpty() ? null : textOf(binding.etGstin).toUpperCase(),
                    binding.actvCustomerType.getText().toString(),
                    creditLimit,
                    openingBal,
                    isNew ? openingBal : existingCustomer.getCurrentBalanceMinor(),
                    isNew ? 0L : existingCustomer.getTotalSalesMinor(),
                    isNew ? 0L : existingCustomer.getTotalPaidMinor(),
                    true,
                    isNew ? now : existingCustomer.getCreatedAt(),
                    now
            );

            viewModel.saveCustomer(entity, isNew).observe(getViewLifecycleOwner(), res -> {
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
