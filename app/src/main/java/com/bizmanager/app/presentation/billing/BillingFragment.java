package com.bizmanager.app.presentation.billing;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.bizmanager.app.databinding.FragmentBillingBinding;
import com.bizmanager.app.utils.constants.AppConstants;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class BillingFragment extends Fragment {

    private FragmentBillingBinding binding;
    private BillingViewModel viewModel;
    private InvoiceListAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBillingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BillingViewModel.class);

        adapter = new InvoiceListAdapter(invoice -> {
            Bundle args = new Bundle();
            args.putString("invoiceId", invoice.getInvoiceId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_billingFragment_to_invoiceDetailFragment, args);
        });

        binding.rvInvoices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvInvoices.setAdapter(adapter);

        viewModel.observeFilteredInvoices().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.getRoot().setVisibility(
                    (list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.etSearchInvoices.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_paid)) {
                viewModel.setStatusFilter(AppConstants.INVOICE_STATUS_PAID);
            } else if (checkedIds.contains(R.id.chip_partial)) {
                viewModel.setStatusFilter(AppConstants.INVOICE_STATUS_PARTIAL);
            } else if (checkedIds.contains(R.id.chip_unpaid)) {
                viewModel.setStatusFilter(AppConstants.INVOICE_STATUS_UNPAID);
            } else if (checkedIds.contains(R.id.chip_cancelled)) {
                viewModel.setStatusFilter(AppConstants.INVOICE_STATUS_CANCELLED);
            } else {
                viewModel.setStatusFilter("ALL");
            }
        });

        binding.fabCreateInvoice.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_billingFragment_to_createInvoiceFragment)
        );

        viewModel.refreshInvoices();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
