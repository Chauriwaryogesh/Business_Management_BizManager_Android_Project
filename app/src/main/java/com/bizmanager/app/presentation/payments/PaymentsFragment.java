package com.bizmanager.app.presentation.payments;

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
import com.bizmanager.app.databinding.FragmentPaymentsBinding;
import com.bizmanager.app.utils.constants.AppConstants;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PaymentsFragment extends Fragment {

    private FragmentPaymentsBinding binding;
    private PaymentViewModel viewModel;
    private PaymentListAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPaymentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PaymentViewModel.class);

        adapter = new PaymentListAdapter();
        binding.rvPayments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPayments.setAdapter(adapter);

        viewModel.observePayments().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.getRoot().setVisibility(
                    (list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.chipGroupDirection.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_receipts)) {
                viewModel.setDirectionFilter(AppConstants.PAYMENT_IN);
            } else if (checkedIds.contains(R.id.chip_payouts)) {
                viewModel.setDirectionFilter(AppConstants.PAYMENT_OUT);
            } else {
                viewModel.setDirectionFilter("ALL");
            }
        });

        binding.fabRecordPayment.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_paymentsFragment_to_recordPaymentFragment)
        );

        viewModel.refresh();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
