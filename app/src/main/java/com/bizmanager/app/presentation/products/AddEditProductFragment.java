package com.bizmanager.app.presentation.products;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.databinding.FragmentAddEditProductBinding;
import com.bizmanager.app.presentation.barcode.BarcodeScannerFragment;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Form screen to create, edit, or archive a product with barcode scanning support.
 */
@AndroidEntryPoint
public class AddEditProductFragment extends Fragment {

    private FragmentAddEditProductBinding binding;
    private AddEditProductViewModel viewModel;
    private String editingProductId;
    private ProductEntity existingProduct;
    private List<CategoryEntity> categories = new ArrayList<>();
    private final String[] units = {"pcs", "kg", "g", "L", "ml", "box", "pack", "dozen", "m"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditProductBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AddEditProductViewModel.class);

        if (getArguments() != null) {
            editingProductId = getArguments().getString("productId");
        }

        setupDropdowns();
        setupListeners();
        observeBarcodeScan();

        if (editingProductId != null && !editingProductId.isEmpty()) {
            binding.btnArchiveProduct.setVisibility(View.VISIBLE);
            viewModel.loadProduct(editingProductId).observe(getViewLifecycleOwner(), product -> {
                if (product != null) {
                    existingProduct = product;
                    populateFields(product);
                }
            });
        }
    }

    private void setupDropdowns() {
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, units);
        binding.actvUnit.setAdapter(unitAdapter);
        binding.actvUnit.setText(units[0], false);

        viewModel.observeCategories().observe(getViewLifecycleOwner(), list -> {
            categories = list != null ? list : new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (CategoryEntity c : categories) {
                names.add(c.getCategoryName());
            }
            ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_dropdown_item_1line, names);
            binding.actvCategory.setAdapter(catAdapter);
        });
    }

    private void setupListeners() {
        binding.btnScanBarcode.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_addEditProductFragment_to_barcodeScannerFragment)
        );
        binding.btnSaveProduct.setOnClickListener(v -> saveProduct());
        binding.btnArchiveProduct.setOnClickListener(v -> {
            if (editingProductId != null) {
                viewModel.archiveProduct(editingProductId).observe(getViewLifecycleOwner(), res -> {
                    if (res != null && res.getStatus() != Resource.Status.LOADING) {
                        NavHostFragment.findNavController(this).popBackStack();
                    }
                });
            }
        });
    }

    private void observeBarcodeScan() {
        NavController navController = NavHostFragment.findNavController(this);
        NavBackStackEntry current = navController.getCurrentBackStackEntry();
        if (current == null) {
            return;
        }
        current.getSavedStateHandle().<String>getLiveData(BarcodeScannerFragment.RESULT_BARCODE)
                .observe(getViewLifecycleOwner(), barcode -> {
                    if (barcode != null && !barcode.isEmpty()) {
                        current.getSavedStateHandle().remove(BarcodeScannerFragment.RESULT_BARCODE);
                        binding.etBarcode.setText(barcode);
                    }
                });
    }

    private void populateFields(@NonNull ProductEntity p) {
        binding.etProductName.setText(p.getProductName());
        binding.etSku.setText(p.getSku());
        binding.etBarcode.setText(p.getBarcode());
        binding.etBrand.setText(p.getBrand());
        binding.actvUnit.setText(p.getUnit(), false);
        binding.etPurchasePrice.setText(MoneyUtils.fromMinorUnits(p.getPurchasePriceMinor()).toPlainString());
        binding.etSellingPrice.setText(MoneyUtils.fromMinorUnits(p.getSellingPriceMinor()).toPlainString());
        binding.etTaxRate.setText(p.getTaxRate().toPlainString());
        binding.etHsnSac.setText(p.getHsnSacCode());
        binding.etOpeningStock.setText(p.getCurrentStock().toPlainString());
        binding.etOpeningStock.setEnabled(false); // Stock adjustments go through Inventory ledger
        binding.etMinStock.setText(p.getMinimumStock().toPlainString());
        binding.switchTrackInventory.setChecked(p.isTrackInventory());
    }

    private void saveProduct() {
        try {
            long now = System.currentTimeMillis();
            boolean isNew = existingProduct == null;
            String id = isNew ? UUID.randomUUID().toString() : existingProduct.getProductId();

            String selectedCatName = binding.actvCategory.getText().toString();
            String categoryId = existingProduct != null ? existingProduct.getCategoryId() : null;
            for (CategoryEntity c : categories) {
                if (c.getCategoryName().equals(selectedCatName)) {
                    categoryId = c.getCategoryId();
                    break;
                }
            }

            long purchaseMinor = MoneyUtils.parseToMinorUnits(textOf(binding.etPurchasePrice));
            long sellingMinor = MoneyUtils.parseToMinorUnits(textOf(binding.etSellingPrice));
            BigDecimal taxRate = new BigDecimal(textOf(binding.etTaxRate).isEmpty() ? "0" : textOf(binding.etTaxRate));
            BigDecimal stockVal = new BigDecimal(textOf(binding.etOpeningStock).isEmpty() ? "0" : textOf(binding.etOpeningStock));
            BigDecimal minStock = new BigDecimal(textOf(binding.etMinStock).isEmpty() ? "0" : textOf(binding.etMinStock));

            ProductEntity entity = new ProductEntity(
                    id,
                    viewModel.getBusinessId(),
                    textOf(binding.etProductName),
                    textOf(binding.etSku).isEmpty() ? null : textOf(binding.etSku),
                    textOf(binding.etBarcode).isEmpty() ? null : textOf(binding.etBarcode),
                    categoryId,
                    null,
                    textOf(binding.etBrand).isEmpty() ? null : textOf(binding.etBrand),
                    binding.actvUnit.getText().toString().trim(),
                    purchaseMinor,
                    sellingMinor,
                    taxRate,
                    textOf(binding.etHsnSac).isEmpty() ? null : textOf(binding.etHsnSac),
                    isNew ? stockVal : existingProduct.getOpeningStock(),
                    isNew ? stockVal : existingProduct.getCurrentStock(),
                    minStock,
                    BigDecimal.ZERO,
                    existingProduct != null ? existingProduct.getImageUrl() : null,
                    binding.switchTrackInventory.isChecked(),
                    true,
                    isNew ? now : existingProduct.getCreatedAt(),
                    now
            );

            viewModel.saveProduct(entity, isNew).observe(getViewLifecycleOwner(), res -> {
                if (res == null || res.getStatus() == Resource.Status.LOADING) {
                    return;
                }
                if (res.getStatus() == Resource.Status.ERROR) {
                    String msg = res.getError() != null ? res.getError().getMessage() : "Failed to save product";
                    Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                } else {
                    NavHostFragment.findNavController(this).popBackStack();
                }
            });
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Please enter valid numbers for price, tax, and stock.", Snackbar.LENGTH_LONG).show();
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
