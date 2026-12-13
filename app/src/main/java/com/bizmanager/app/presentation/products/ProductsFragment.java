package com.bizmanager.app.presentation.products;

import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentProductsBinding;
import com.bizmanager.app.presentation.barcode.BarcodeScannerFragment;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.csv.CsvProductParser;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.io.InputStream;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Product catalog list with live search, barcode scan lookup, and CSV bulk import preview.
 */
@AndroidEntryPoint
public class ProductsFragment extends Fragment {

    private FragmentProductsBinding binding;
    private ProductListViewModel viewModel;
    private ProductAdapter adapter;

    private final ActivityResultLauncher<String[]> csvPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::handleCsvUri);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);

        adapter = new ProductAdapter(product -> {
            Bundle args = new Bundle();
            args.putString("productId", product.getProductId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_productsFragment_to_addEditProductFragment, args);
        });

        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);

        viewModel.observeProducts().observe(getViewLifecycleOwner(), products -> {
            adapter.submitList(products);
            boolean empty = products == null || products.isEmpty();
            binding.emptyState.getRoot().setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.etSearchProducts.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.btnScanBarcodeSearch.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_productsFragment_to_barcodeScannerFragment)
        );

        binding.btnImportCsv.setOnClickListener(v ->
                csvPickerLauncher.launch(new String[]{"text/*", "text/csv", "application/csv"})
        );

        binding.fabAddProduct.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_productsFragment_to_addEditProductFragment)
        );

        observeBarcodeResult();
        viewModel.refresh();
    }

    private void observeBarcodeResult() {
        NavController navController = NavHostFragment.findNavController(this);
        NavBackStackEntry current = navController.getCurrentBackStackEntry();
        if (current == null) {
            return;
        }
        current.getSavedStateHandle().<String>getLiveData(BarcodeScannerFragment.RESULT_BARCODE)
                .observe(getViewLifecycleOwner(), barcode -> {
                    if (barcode != null && !barcode.isEmpty()) {
                        current.getSavedStateHandle().remove(BarcodeScannerFragment.RESULT_BARCODE);
                        binding.etSearchProducts.setText(barcode);
                        viewModel.findByBarcode(barcode).observe(getViewLifecycleOwner(), res -> {
                            if (res != null && res.getStatus() == Resource.Status.ERROR) {
                                Snackbar.make(binding.getRoot(),
                                        getString(R.string.barcode_not_found_prompt),
                                        Snackbar.LENGTH_LONG).show();
                            }
                        });
                    }
                });
    }

    private void handleCsvUri(@Nullable Uri uri) {
        if (uri == null || !isAdded()) {
            return;
        }
        try (InputStream is = requireContext().getContentResolver().openInputStream(uri)) {
            if (is == null) {
                return;
            }
            List<CsvProductParser.CsvImportRow> rows = CsvProductParser.parse(is);
            int validCount = 0;
            int errorCount = 0;
            StringBuilder preview = new StringBuilder();
            for (CsvProductParser.CsvImportRow r : rows) {
                if (r.isValid()) {
                    validCount++;
                } else {
                    errorCount++;
                    if (errorCount <= 3) {
                        preview.append("Row ").append(r.lineNumber).append(": ").append(r.validationError).append("\n");
                    }
                }
            }
            int finalValid = validCount;
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.csv_import_preview_title)
                    .setMessage("Valid rows: " + validCount + "\nInvalid rows: " + errorCount +
                            (preview.length() > 0 ? "\n\nSample errors:\n" + preview : ""))
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.btn_import, (d, w) -> {
                        if (finalValid > 0) {
                            viewModel.importCsvRows(rows).observe(getViewLifecycleOwner(), res -> {
                                if (res != null && res.getStatus() == Resource.Status.SUCCESS) {
                                    Snackbar.make(binding.getRoot(),
                                            "Imported " + res.getData() + " products.",
                                            Snackbar.LENGTH_LONG).show();
                                }
                            });
                        }
                    })
                    .show();
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "CSV parse error: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
