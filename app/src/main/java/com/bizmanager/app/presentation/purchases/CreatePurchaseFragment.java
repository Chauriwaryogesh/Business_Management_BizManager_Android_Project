package com.bizmanager.app.presentation.purchases;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.databinding.FragmentCreatePurchaseBinding;
import com.bizmanager.app.domain.billing.GstCalculator;
import com.bizmanager.app.presentation.billing.BillingViewModel;
import com.bizmanager.app.presentation.billing.CartItemAdapter;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CreatePurchaseFragment extends Fragment {

    private FragmentCreatePurchaseBinding binding;
    private PurchaseViewModel viewModel;
    private CartItemAdapter cartAdapter;

    private BusinessEntity activeBusiness;
    private List<SupplierEntity> activeSuppliers = new ArrayList<>();
    private List<ProductEntity> activeProducts = new ArrayList<>();
    @Nullable private SupplierEntity selectedSupplier = null;
    private boolean userEditedPaid = false;

    private final String[] paymentModes = {
            AppConstants.PAY_CASH,
            AppConstants.PAY_UPI,
            AppConstants.PAY_BANK,
            AppConstants.PAY_CREDIT
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreatePurchaseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PurchaseViewModel.class);

        cartAdapter = new CartItemAdapter(new CartItemAdapter.CartActionListener() {
            @Override
            public void onIncrement(@NonNull BillingViewModel.CartItem item) {
                viewModel.updateCartQuantity(item.product.getProductId(), item.quantity.add(BigDecimal.ONE));
            }

            @Override
            public void onDecrement(@NonNull BillingViewModel.CartItem item) {
                viewModel.updateCartQuantity(item.product.getProductId(), item.quantity.subtract(BigDecimal.ONE));
            }

            @Override
            public void onRemove(@NonNull BillingViewModel.CartItem item) {
                viewModel.removeCartItem(item.product.getProductId());
            }
        });

        binding.rvPurchaseItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPurchaseItems.setAdapter(cartAdapter);

        binding.actvPaymentMode.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, paymentModes));
        binding.actvPaymentMode.setText(paymentModes[0], false);
        binding.actvPaymentMode.setOnItemClickListener((parent, v, pos, id) -> {
            if (AppConstants.PAY_CREDIT.equals(paymentModes[pos])) {
                binding.etPaidAmount.setText("0.00");
                userEditedPaid = true;
            }
        });

        viewModel.observeActiveBusiness().observe(getViewLifecycleOwner(), biz -> {
            activeBusiness = biz;
            recalculateTotals();
        });
        viewModel.observeActiveSuppliers().observe(getViewLifecycleOwner(), list -> {
            if (list != null) activeSuppliers = list;
        });
        viewModel.observeActiveProducts().observe(getViewLifecycleOwner(), list -> {
            if (list != null) activeProducts = list;
        });
        viewModel.observeCartItems().observe(getViewLifecycleOwner(), items -> {
            cartAdapter.submitList(items);
            recalculateTotals();
        });

        binding.btnSelectSupplier.setOnClickListener(v -> showSupplierPicker());
        binding.btnAddPurchaseItem.setOnClickListener(v -> showProductPicker());
        binding.etPaidAmount.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) userEditedPaid = true;
        });
        binding.btnSavePurchase.setOnClickListener(v -> savePurchase());
    }

    private void showSupplierPicker() {
        if (activeSuppliers.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.empty_suppliers_for_purchase, Snackbar.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[activeSuppliers.size()];
        for (int i = 0; i < activeSuppliers.size(); i++) {
            SupplierEntity s = activeSuppliers.get(i);
            labels[i] = s.getSupplierName() + " (" + s.getMobileNumber() + ")";
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.label_select_supplier)
                .setItems(labels, (d, which) -> {
                    selectedSupplier = activeSuppliers.get(which);
                    binding.btnSelectSupplier.setText(selectedSupplier.getSupplierName());
                    recalculateTotals();
                })
                .show();
    }

    private void showProductPicker() {
        if (activeProducts.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.empty_products_for_billing, Snackbar.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[activeProducts.size()];
        String currency = activeBusiness != null ? activeBusiness.getCurrencyCode() : AppConstants.DEFAULT_CURRENCY_CODE;
        for (int i = 0; i < activeProducts.size(); i++) {
            ProductEntity p = activeProducts.get(i);
            long cost = p.getPurchasePriceMinor() > 0L ? p.getPurchasePriceMinor() : p.getSellingPriceMinor();
            labels[i] = p.getProductName() + " — " + MoneyUtils.format(cost, currency);
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.hint_select_product)
                .setItems(labels, (d, which) -> viewModel.addOrIncrementProduct(activeProducts.get(which)))
                .show();
    }

    private void recalculateTotals() {
        GstCalculator.InvoiceTaxSummary summary = viewModel.calculateSummary(activeBusiness, selectedSupplier);
        String currency = activeBusiness != null ? activeBusiness.getCurrencyCode() : AppConstants.DEFAULT_CURRENCY_CODE;
        binding.tvPurchaseGrandTotal.setText(MoneyUtils.format(summary.grandTotalMinor, currency));
        if (!userEditedPaid) {
            binding.etPaidAmount.setText(MoneyUtils.fromMinorUnits(summary.grandTotalMinor).toPlainString());
        }
    }

    private void savePurchase() {
        if (selectedSupplier == null) {
            Snackbar.make(binding.getRoot(), R.string.label_select_supplier, Snackbar.LENGTH_SHORT).show();
            return;
        }
        String billNo = binding.etSupplierBillNumber.getText() != null
                ? binding.etSupplierBillNumber.getText().toString().trim() : null;
        String paymentMode = binding.actvPaymentMode.getText() != null
                ? binding.actvPaymentMode.getText().toString().trim() : AppConstants.PAY_CASH;
        String notes = binding.etNotes.getText() != null
                ? binding.etNotes.getText().toString().trim() : null;

        long paidMinor;
        try {
            String paidText = binding.etPaidAmount.getText() != null
                    ? binding.etPaidAmount.getText().toString().trim() : "0";
            paidMinor = MoneyUtils.parseToMinorUnits(paidText);
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Enter a valid paid amount.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        binding.btnSavePurchase.setEnabled(false);
        viewModel.createPurchase(selectedSupplier, billNo, paymentMode, paidMinor, notes)
                .observe(getViewLifecycleOwner(), res -> {
                    if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                    binding.btnSavePurchase.setEnabled(true);
                    if (res.getStatus() == Resource.Status.ERROR) {
                        String msg = res.getError() != null ? res.getError().getMessage() : "Error";
                        Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                    } else {
                        NavHostFragment.findNavController(this).popBackStack();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
