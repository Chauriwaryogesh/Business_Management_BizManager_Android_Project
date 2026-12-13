package com.bizmanager.app.presentation.purchases;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.PurchaseItemEntity;
import com.bizmanager.app.databinding.FragmentPurchaseDetailBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PurchaseDetailFragment extends Fragment {

    private FragmentPurchaseDetailBinding binding;
    private PurchaseViewModel viewModel;
    private String purchaseId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPurchaseDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PurchaseViewModel.class);
        if (getArguments() != null) {
            purchaseId = getArguments().getString("purchaseId", "");
        }

        viewModel.observePurchase(purchaseId).observe(getViewLifecycleOwner(), p -> {
            if (p != null) {
                binding.tvDetailPurchaseNumber.setText(p.getPurchaseNumber());
                binding.tvDetailPurchaseStatus.setText(p.getPaymentStatus());
                binding.tvDetailSupplier.setText(p.getSupplierNameSnapshot()
                        + " • " + DateUtils.formatDate(p.getPurchaseDate()));
                binding.tvDetailPurchaseTotal.setText(
                        MoneyUtils.format(p.getGrandTotalMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
                binding.tvDetailPurchasePaidDue.setText(
                        "Paid: " + MoneyUtils.format(p.getPaidAmountMinor(), AppConstants.DEFAULT_CURRENCY_CODE)
                                + " | Due: " + MoneyUtils.format(p.getBalanceDueMinor(), AppConstants.DEFAULT_CURRENCY_CODE)
                );
                boolean returned = AppConstants.PURCHASE_STATUS_RETURNED.equals(p.getPaymentStatus());
                binding.btnReturnPurchase.setVisibility(returned ? View.GONE : View.VISIBLE);
            }
        });

        binding.rvPurchaseDetailItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        viewModel.observePurchaseItems(purchaseId).observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                StringBuilder sb = new StringBuilder();
                for (PurchaseItemEntity it : items) {
                    sb.append(it.getProductNameSnapshot())
                            .append(" (").append(it.getQuantity().toPlainString()).append(" ")
                            .append(it.getUnitSnapshot()).append(") — ")
                            .append(MoneyUtils.format(it.getTotalAmountMinor(), AppConstants.DEFAULT_CURRENCY_CODE))
                            .append("\n");
                }
                binding.tvPurchaseItemsSummary.setText(sb.toString().trim());
            }
        });

        binding.btnReturnPurchase.setOnClickListener(v -> confirmReturn());
    }

    private void confirmReturn() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.btn_return_purchase)
                .setMessage(R.string.confirm_return_purchase)
                .setPositiveButton(R.string.btn_return_purchase, (d, w) ->
                        viewModel.returnPurchase(purchaseId).observe(getViewLifecycleOwner(), res -> {
                            if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                            if (res.getStatus() == Resource.Status.ERROR) {
                                String msg = res.getError() != null ? res.getError().getMessage() : "Error";
                                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                            } else {
                                Snackbar.make(binding.getRoot(), "Purchase returned.", Snackbar.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
