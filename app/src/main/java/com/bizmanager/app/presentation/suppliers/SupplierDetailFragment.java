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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentPartyDetailBinding;
import com.bizmanager.app.presentation.customers.LedgerAdapter;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SupplierDetailFragment extends Fragment {

    private FragmentPartyDetailBinding binding;
    private SupplierViewModel viewModel;
    private LedgerAdapter ledgerAdapter;
    private String supplierId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPartyDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SupplierViewModel.class);
        if (getArguments() != null) {
            supplierId = getArguments().getString("supplierId", "");
        }

        ledgerAdapter = new LedgerAdapter();
        binding.rvLedger.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLedger.setAdapter(ledgerAdapter);

        viewModel.observeSupplier(supplierId).observe(getViewLifecycleOwner(), s -> {
            if (s != null) {
                binding.tvPartyName.setText(s.getSupplierName());
                binding.tvPartyContact.setText(s.getMobileNumber()
                        + (s.getEmail() != null ? " • " + s.getEmail() : ""));
                binding.tvOutstandingBalance.setText(
                        MoneyUtils.format(s.getCurrentBalanceMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
            }
        });

        viewModel.observeLedger(supplierId).observe(getViewLifecycleOwner(), entries -> {
            ledgerAdapter.submitList(entries);
            binding.emptyState.getRoot().setVisibility(
                    (entries == null || entries.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.btnEditParty.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("supplierId", supplierId);
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_supplierDetailFragment_to_addEditSupplierFragment, args);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
