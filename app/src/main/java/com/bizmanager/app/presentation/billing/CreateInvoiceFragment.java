package com.bizmanager.app.presentation.billing;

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
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.databinding.FragmentCreateInvoiceBinding;
import com.bizmanager.app.domain.billing.GstCalculator;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CreateInvoiceFragment extends Fragment {

    private FragmentCreateInvoiceBinding binding;
    private BillingViewModel viewModel;
    private CartItemAdapter cartAdapter;

    private BusinessEntity activeBusiness;
    private List<ProductEntity> activeProducts = new ArrayList<>();
    private List<CustomerEntity> activeCustomers = new ArrayList<>();
    @Nullable private CustomerEntity selectedCustomer = null;
    private boolean userEditedPaidAmount = false;

    private final String[] paymentModes = {
            AppConstants.PAY_CASH,
            AppConstants.PAY_UPI,
            AppConstants.PAY_CARD,
            AppConstants.PAY_BANK,
            AppConstants.PAY_CREDIT
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateInvoiceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BillingViewModel.class);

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

        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCartItems.setAdapter(cartAdapter);

        binding.actvPaymentMode.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, paymentModes));
        binding.actvPaymentMode.setText(paymentModes[0], false);
        binding.actvPaymentMode.setOnItemClickListener((parent, v, pos, id) -> {
            if (AppConstants.PAY_CREDIT.equals(paymentModes[pos])) {
                binding.etPaidAmount.setText("0.00");
                userEditedPaidAmount = true;
            }
        });

        viewModel.observeActiveBusiness().observe(getViewLifecycleOwner(), biz -> {
            activeBusiness = biz;
            if (biz != null && (binding.etPlaceOfSupply.getText() == null
                    || binding.etPlaceOfSupply.getText().toString().trim().isEmpty())) {
                binding.etPlaceOfSupply.setText(biz.getState() != null ? biz.getState() : "");
            }
            recalculateTotals();
        });

        viewModel.observeActiveProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                activeProducts = products;
            }
        });

        viewModel.observeActiveCustomers().observe(getViewLifecycleOwner(), customers -> {
            if (customers != null) {
                activeCustomers = customers;
            }
        });

        viewModel.observeCartItems().observe(getViewLifecycleOwner(), items -> {
            cartAdapter.submitList(items);
            recalculateTotals();
        });

        // Listen for barcode result from BarcodeScannerFragment
        NavBackStackEntry currentEntry = NavHostFragment.findNavController(this).getCurrentBackStackEntry();
        if (currentEntry != null) {
            currentEntry.getSavedStateHandle().<String>getLiveData("scanned_barcode")
                    .observe(getViewLifecycleOwner(), barcode -> {
                        if (barcode != null && !barcode.trim().isEmpty()) {
                            currentEntry.getSavedStateHandle().remove("scanned_barcode");
                            addProductByBarcode(barcode.trim());
                        }
                    });
        }

        binding.btnSelectCustomer.setOnClickListener(v -> showCustomerPicker());
        binding.btnAddProductLine.setOnClickListener(v -> showProductPicker());
        binding.btnScanBarcodeLine.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_createInvoiceFragment_to_barcodeScannerFragment)
        );
        binding.switchTaxInclusive.setOnCheckedChangeListener((btn, checked) -> recalculateTotals());
        binding.etPaidAmount.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                userEditedPaidAmount = true;
            }
        });

        binding.btnSaveInvoice.setOnClickListener(v -> saveInvoice());
    }

    private void addProductByBarcode(@NonNull String barcode) {
        for (ProductEntity p : activeProducts) {
            if (barcode.equals(p.getBarcode())) {
                viewModel.addOrIncrementProduct(p);
                return;
            }
        }
        Snackbar.make(binding.getRoot(), R.string.barcode_not_found_prompt, Snackbar.LENGTH_SHORT).show();
    }

    private void showCustomerPicker() {
        List<String> names = new ArrayList<>();
        names.add("Walk-in Customer");
        for (CustomerEntity c : activeCustomers) {
            names.add(c.getCustomerName() + " (" + c.getMobileNumber() + ")");
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.label_select_customer)
                .setItems(names.toArray(new String[0]), (dialog, which) -> {
                    if (which == 0) {
                        selectedCustomer = null;
                        binding.btnSelectCustomer.setText(R.string.label_walk_in_customer);
                    } else {
                        selectedCustomer = activeCustomers.get(which - 1);
                        binding.btnSelectCustomer.setText(selectedCustomer.getCustomerName());
                    }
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
            labels[i] = p.getProductName() + " — " + MoneyUtils.format(p.getSellingPriceMinor(), currency);
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.hint_select_product)
                .setItems(labels, (dialog, which) -> viewModel.addOrIncrementProduct(activeProducts.get(which)))
                .show();
    }

    private void recalculateTotals() {
        String pos = binding.etPlaceOfSupply.getText() != null
                ? binding.etPlaceOfSupply.getText().toString().trim() : "";
        boolean taxInclusive = binding.switchTaxInclusive.isChecked();
        GstCalculator.InvoiceTaxSummary summary = viewModel.calculateCartSummary(
                activeBusiness, selectedCustomer, pos, taxInclusive);

        String currency = activeBusiness != null ? activeBusiness.getCurrencyCode() : AppConstants.DEFAULT_CURRENCY_CODE;
        binding.tvSummaryTaxable.setText(MoneyUtils.format(summary.taxableAmountMinor, currency));
        binding.tvSummaryTax.setText(MoneyUtils.format(summary.totalTaxMinor, currency));
        binding.tvSummaryGrandTotal.setText(MoneyUtils.format(summary.grandTotalMinor, currency));

        if (!userEditedPaidAmount) {
            binding.etPaidAmount.setText(MoneyUtils.fromMinorUnits(summary.grandTotalMinor).toPlainString());
        }
    }

    private void saveInvoice() {
        String pos = binding.etPlaceOfSupply.getText() != null
                ? binding.etPlaceOfSupply.getText().toString().trim() : "";
        boolean taxInclusive = binding.switchTaxInclusive.isChecked();
        String paymentMode = binding.actvPaymentMode.getText() != null
                ? binding.actvPaymentMode.getText().toString().trim() : AppConstants.PAY_CASH;
        String notes = binding.etNotes.getText() != null
                ? binding.etNotes.getText().toString().trim() : null;

        long paidMinor = 0L;
        try {
            String paidText = binding.etPaidAmount.getText() != null
                    ? binding.etPaidAmount.getText().toString().trim() : "0";
            paidMinor = MoneyUtils.parseToMinorUnits(paidText);
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Enter a valid paid amount.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        binding.btnSaveInvoice.setEnabled(false);
        viewModel.createInvoice(selectedCustomer, pos, taxInclusive, paymentMode, paidMinor, notes)
                .observe(getViewLifecycleOwner(), res -> {
                    if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                    binding.btnSaveInvoice.setEnabled(true);
                    if (res.getStatus() == Resource.Status.ERROR) {
                        String msg = res.getError() != null ? res.getError().getMessage() : "Could not save invoice.";
                        Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                    } else if (res.getData() != null) {
                        Bundle args = new Bundle();
                        args.putString("invoiceId", res.getData().getInvoiceId());
                        NavHostFragment.findNavController(this)
                                .navigate(R.id.action_createInvoiceFragment_to_invoiceDetailFragment, args);
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
