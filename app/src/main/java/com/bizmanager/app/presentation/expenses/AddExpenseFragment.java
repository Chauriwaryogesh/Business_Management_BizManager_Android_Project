package com.bizmanager.app.presentation.expenses;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.databinding.FragmentAddExpenseBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AddExpenseFragment extends Fragment {

    private FragmentAddExpenseBinding binding;
    private ExpenseViewModel viewModel;

    private final String[] categories = {
            "Rent", "Utilities", "Salaries", "Transport", "Marketing", "Office Supplies", "Maintenance", "Other"
    };
    private final String[] paymentModes = {
            AppConstants.PAY_CASH, AppConstants.PAY_UPI, AppConstants.PAY_CARD, AppConstants.PAY_BANK
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddExpenseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        binding.actvExpenseCategory.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, categories));
        binding.actvExpenseCategory.setText(categories[0], false);

        binding.actvPaymentMode.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, paymentModes));
        binding.actvPaymentMode.setText(paymentModes[0], false);

        binding.btnSaveExpense.setOnClickListener(v -> save());
    }

    private void save() {
        String title = binding.etExpenseTitle.getText() != null
                ? binding.etExpenseTitle.getText().toString().trim() : "";
        String category = binding.actvExpenseCategory.getText() != null
                ? binding.actvExpenseCategory.getText().toString().trim() : categories[0];
        String mode = binding.actvPaymentMode.getText() != null
                ? binding.actvPaymentMode.getText().toString().trim() : AppConstants.PAY_CASH;
        String notes = binding.etNotes.getText() != null
                ? binding.etNotes.getText().toString().trim() : null;

        long amountMinor;
        try {
            String amtText = binding.etExpenseAmount.getText() != null
                    ? binding.etExpenseAmount.getText().toString().trim() : "";
            amountMinor = MoneyUtils.parseToMinorUnits(amtText);
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Enter a valid amount.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        binding.btnSaveExpense.setEnabled(false);
        viewModel.saveExpense(title, category, amountMinor, mode, notes)
                .observe(getViewLifecycleOwner(), res -> {
                    if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                    binding.btnSaveExpense.setEnabled(true);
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
