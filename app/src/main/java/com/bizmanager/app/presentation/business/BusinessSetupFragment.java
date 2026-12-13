package com.bizmanager.app.presentation.business;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentBusinessSetupBinding;
import com.bizmanager.app.domain.model.BusinessRegistrationRequest;
import com.bizmanager.app.domain.model.BusinessType;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Business Setup Wizard for registering a new isolated business tenant.
 */
@AndroidEntryPoint
public class BusinessSetupFragment extends Fragment {

    private FragmentBusinessSetupBinding binding;
    private BusinessSetupViewModel viewModel;
    private Uri selectedLogoUri;
    private final BusinessType[] businessTypes = BusinessType.values();
    private final String[] supportedCurrencies = {"INR", "USD", "EUR", "GBP", "AED"};
    private final String[] financialYearStarts = {"04-01 (Apr - Mar)", "01-01 (Jan - Dec)"};

    private final ActivityResultLauncher<String> logoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && binding != null) {
                    selectedLogoUri = uri;
                    Glide.with(this).load(uri).circleCrop().into(binding.ivBusinessLogo);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBusinessSetupBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BusinessSetupViewModel.class);

        setupDropdowns();
        setupListeners();
    }

    private void setupDropdowns() {
        List<String> typeLabels = new ArrayList<>();
        for (BusinessType t : businessTypes) {
            typeLabels.add(t.getDisplayName());
        }
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, typeLabels);
        binding.actvBusinessType.setAdapter(typeAdapter);
        binding.actvBusinessType.setText(businessTypes[0].getDisplayName(), false);

        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, supportedCurrencies);
        binding.actvCurrency.setAdapter(currencyAdapter);
        binding.actvCurrency.setText(AppConstants.DEFAULT_CURRENCY_CODE, false);

        ArrayAdapter<String> fyAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, financialYearStarts);
        binding.actvFinancialYear.setAdapter(fyAdapter);
        binding.actvFinancialYear.setText(financialYearStarts[0], false);

        binding.etCountry.setText("India");
        binding.etTimeZone.setText(TimeZone.getDefault().getID());
        binding.etInvoicePrefix.setText("INV");
        binding.etStartingInvoiceNumber.setText("1");
        binding.etDefaultTaxRate.setText("18");
    }

    private void setupListeners() {
        binding.btnPickLogo.setOnClickListener(v -> logoPickerLauncher.launch("image/*"));

        binding.switchGstRegistered.setOnCheckedChangeListener((buttonView, isChecked) -> {
            binding.tilGstin.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            binding.tilDefaultTaxRate.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked) {
                binding.etGstin.setText("");
                binding.etDefaultTaxRate.setText("0");
            }
        });

        binding.btnCreateBusiness.setOnClickListener(v -> submitRegistration());
    }

    private void submitRegistration() {
        String selectedTypeLabel = binding.actvBusinessType.getText().toString();
        String businessTypeCode = BusinessType.OTHER.getCode();
        for (BusinessType t : businessTypes) {
            if (t.getDisplayName().equals(selectedTypeLabel)) {
                businessTypeCode = t.getCode();
                break;
            }
        }

        long startingNo = 1L;
        try {
            String startStr = textOf(binding.etStartingInvoiceNumber);
            if (!startStr.isEmpty()) {
                startingNo = Long.parseLong(startStr);
            }
        } catch (NumberFormatException ignored) {
            startingNo = 0L;
        }

        BigDecimal taxRate = BigDecimal.ZERO;
        try {
            String taxStr = textOf(binding.etDefaultTaxRate);
            if (!taxStr.isEmpty()) {
                taxRate = new BigDecimal(taxStr);
            }
        } catch (NumberFormatException ignored) {
            taxRate = new BigDecimal("-1");
        }

        String fyRaw = binding.actvFinancialYear.getText().toString();
        String fyStart = fyRaw.startsWith("01-01") ? "01-01" : "04-01";

        BusinessRegistrationRequest request = new BusinessRegistrationRequest(
                textOf(binding.etBusinessName),
                businessTypeCode,
                textOf(binding.etOwnerName),
                textOf(binding.etBusinessEmail),
                textOf(binding.etBusinessPhone),
                textOf(binding.etAddress),
                textOf(binding.etCountry),
                textOf(binding.etState),
                textOf(binding.etCity),
                textOf(binding.etPostalCode),
                textOf(binding.etGstin),
                selectedLogoUri,
                binding.actvCurrency.getText().toString(),
                textOf(binding.etTimeZone),
                fyStart,
                textOf(binding.etInvoicePrefix),
                startingNo,
                binding.switchGstRegistered.isChecked(),
                taxRate,
                binding.switchTaxInclusive.isChecked()
        );

        viewModel.registerBusiness(request).observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                    setLoading(false);
                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_businessSetupFragment_to_dashboardFragment);
                    break;
                case ERROR:
                    setLoading(false);
                    String msg = resource.getError() != null
                            ? resource.getError().getMessage()
                            : getString(R.string.error_business_registration);
                    Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnCreateBusiness.setEnabled(!loading);
        binding.progressSetup.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @NonNull
    private String textOf(@NonNull android.widget.EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
