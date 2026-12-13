package com.bizmanager.app.presentation.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentPartyDetailBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CustomerDetailFragment extends Fragment {

    private FragmentPartyDetailBinding binding;
    private CustomerViewModel viewModel;
    private LedgerAdapter ledgerAdapter;
    private String customerId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPartyDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CustomerViewModel.class);
        if (getArguments() != null) {
            customerId = getArguments().getString("customerId", "");
        }

        ledgerAdapter = new LedgerAdapter();
        binding.rvLedger.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLedger.setAdapter(ledgerAdapter);

        viewModel.observeCustomer(customerId).observe(getViewLifecycleOwner(), c -> {
            if (c != null) {
                binding.tvPartyName.setText(c.getCustomerName());
                binding.tvPartyContact.setText(c.getMobileNumber()
                        + (c.getEmail() != null ? " • " + c.getEmail() : ""));
                binding.tvOutstandingBalance.setText(
                        MoneyUtils.format(c.getCurrentBalanceMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
            }
        });

        viewModel.observeLedger(customerId).observe(getViewLifecycleOwner(), entries -> {
            ledgerAdapter.submitList(entries);
            binding.emptyState.getRoot().setVisibility(
                    (entries == null || entries.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.btnEditParty.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("customerId", customerId);
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_customerDetailFragment_to_addEditCustomerFragment, args);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
