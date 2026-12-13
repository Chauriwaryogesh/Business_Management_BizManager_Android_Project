package com.bizmanager.app.presentation.inventory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.repository.InventoryRepository;
import com.bizmanager.app.databinding.DialogStockAdjustmentBinding;
import com.bizmanager.app.databinding.FragmentInventoryBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Inventory Dashboard showing total stock valuation, low-stock count,
 * stock adjustment workflow, and auditable stock movement history.
 */
@AndroidEntryPoint
public class InventoryDashboardFragment extends Fragment {

    private FragmentInventoryBinding binding;
    private InventoryViewModel viewModel;
    private StockMovementAdapter adapter;
    private List<ProductEntity> products = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInventoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);

        adapter = new StockMovementAdapter();
        binding.rvMovements.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMovements.setAdapter(adapter);

        viewModel.observeProducts().observe(getViewLifecycleOwner(), list -> {
            products = list != null ? list : new ArrayList<>();
            long valuation = InventoryRepository.computeTotalValuationMinor(products);
            int lowStockCount = 0;
            for (ProductEntity p : products) {
                if (p.isLowStock()) {
                    lowStockCount++;
                }
            }
            binding.tvStockValuation.setText(MoneyUtils.format(valuation, AppConstants.DEFAULT_CURRENCY_CODE));
            binding.tvLowStockCount.setText(String.valueOf(lowStockCount));
        });

        viewModel.observeMovements().observe(getViewLifecycleOwner(), movements -> {
            adapter.submitList(movements);
            binding.emptyState.getRoot().setVisibility(
                    (movements == null || movements.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.fabAdjustStock.setOnClickListener(v -> showAdjustmentDialog());
    }

    private void showAdjustmentDialog() {
        if (products.isEmpty()) {
            Snackbar.make(binding.getRoot(), "Add a product first before adjusting stock.", Snackbar.LENGTH_SHORT).show();
            return;
        }
        DialogStockAdjustmentBinding dlg = DialogStockAdjustmentBinding.inflate(getLayoutInflater());

        List<String> productNames = new ArrayList<>();
        for (ProductEntity p : products) {
            productNames.add(p.getProductName() + " (" + p.getCurrentStock().toPlainString() + " " + p.getUnit() + ")");
        }
        dlg.actvProduct.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, productNames));
        dlg.actvProduct.setText(productNames.get(0), false);

        String[] types = {
                AppConstants.MOVEMENT_ADJUSTMENT + " (Add)",
                AppConstants.MOVEMENT_ADJUSTMENT + " (Remove)",
                AppConstants.MOVEMENT_DAMAGE,
                AppConstants.MOVEMENT_EXPIRY
        };
        dlg.actvMovementType.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, types));
        dlg.actvMovementType.setText(types[0], false);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.title_stock_adjustment)
                .setView(dlg.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.btn_apply, (d, w) -> {
                    String selectedProd = dlg.actvProduct.getText().toString();
                    int idx = productNames.indexOf(selectedProd);
                    if (idx < 0) idx = 0;
                    ProductEntity target = products.get(idx);

                    String typeChoice = dlg.actvMovementType.getText().toString();
                    boolean isDeduction = typeChoice.contains("Remove")
                            || typeChoice.equals(AppConstants.MOVEMENT_DAMAGE)
                            || typeChoice.equals(AppConstants.MOVEMENT_EXPIRY);
                    String moveType = typeChoice.startsWith(AppConstants.MOVEMENT_ADJUSTMENT)
                            ? AppConstants.MOVEMENT_ADJUSTMENT : typeChoice;

                    String qtyStr = dlg.etQuantity.getText() != null ? dlg.etQuantity.getText().toString().trim() : "";
                    String notes = dlg.etNotes.getText() != null ? dlg.etNotes.getText().toString().trim() : "";

                    try {
                        BigDecimal qty = new BigDecimal(qtyStr);
                        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                            Snackbar.make(binding.getRoot(), "Quantity must be greater than 0.", Snackbar.LENGTH_SHORT).show();
                            return;
                        }
                        viewModel.adjustStock(target.getProductId(), moveType, qty, isDeduction, notes)
                                .observe(getViewLifecycleOwner(), res -> {
                                    if (res != null && res.getStatus() == Resource.Status.ERROR && res.getError() != null) {
                                        Snackbar.make(binding.getRoot(), res.getError().getMessage(), Snackbar.LENGTH_LONG).show();
                                    }
                                });
                    } catch (NumberFormatException e) {
                        Snackbar.make(binding.getRoot(), "Invalid quantity.", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
