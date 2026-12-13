package com.bizmanager.app.presentation.payments;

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

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.databinding.FragmentRecordPaymentBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class RecordPaymentFragment extends Fragment {

    private FragmentRecordPaymentBinding binding;
    private PaymentViewModel viewModel;

    private String direction = AppConstants.PAYMENT_IN;
    private List<CustomerEntity> customers = new ArrayList<>();
    private List<SupplierEntity> suppliers = new ArrayList<>();
    @Nullable private String selectedPartyId = null;
    @NonNull private String selectedPartyName = "";
    @Nullable private String selectedReferenceId = null;

    private final String[] paymentModes = {
            AppConstants.PAY_CASH,
            AppConstants.PAY_UPI,
            AppConstants.PAY_CARD,
            AppConstants.PAY_BANK
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecordPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PaymentViewModel.class);

        binding.actvPaymentMode.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, paymentModes));
        binding.actvPaymentMode.setText(paymentModes[0], false);

        viewModel.observeCustomers().observe(getViewLifecycleOwner(), list -> {
            if (list != null) customers = list;
        });
        viewModel.observeSuppliers().observe(getViewLifecycleOwner(), list -> {
            if (list != null) suppliers = list;
        });

        binding.chipGroupPaymentType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_type_payout)) {
                direction = AppConstants.PAYMENT_OUT;
            } else {
                direction = AppConstants.PAYMENT_IN;
            }
            selectedPartyId = null;
            selectedPartyName = "";
            selectedReferenceId = null;
            binding.btnPickParty.setText(R.string.label_select_party);
            binding.btnPickDocument.setText(R.string.label_on_account);
        });

        binding.btnPickParty.setOnClickListener(v -> showPartyPicker());
        binding.btnPickDocument.setOnClickListener(v -> showDocumentPicker());
        binding.btnSavePayment.setOnClickListener(v -> save());
    }

    private void showPartyPicker() {
        if (AppConstants.PAYMENT_IN.equals(direction)) {
            if (customers.isEmpty()) {
                Snackbar.make(binding.getRoot(), R.string.empty_state_default_title, Snackbar.LENGTH_SHORT).show();
                return;
            }
            String[] labels = new String[customers.size()];
            for (int i = 0; i < customers.size(); i++) {
                CustomerEntity c = customers.get(i);
                labels[i] = c.getCustomerName() + " (" + MoneyUtils.format(
                        c.getCurrentBalanceMinor(), AppConstants.DEFAULT_CURRENCY_CODE) + ")";
            }
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.label_select_customer)
                    .setItems(labels, (d, which) -> {
                        CustomerEntity c = customers.get(which);
                        selectedPartyId = c.getCustomerId();
                        selectedPartyName = c.getCustomerName();
                        selectedReferenceId = null;
                        binding.btnPickParty.setText(selectedPartyName);
                        binding.btnPickDocument.setText(R.string.label_on_account);
                    })
                    .show();
        } else {
            if (suppliers.isEmpty()) {
                Snackbar.make(binding.getRoot(), R.string.empty_state_default_title, Snackbar.LENGTH_SHORT).show();
                return;
            }
            String[] labels = new String[suppliers.size()];
            for (int i = 0; i < suppliers.size(); i++) {
                SupplierEntity s = suppliers.get(i);
                labels[i] = s.getSupplierName() + " (" + MoneyUtils.format(
                        s.getCurrentBalanceMinor(), AppConstants.DEFAULT_CURRENCY_CODE) + ")";
            }
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.label_select_supplier)
                    .setItems(labels, (d, which) -> {
                        SupplierEntity s = suppliers.get(which);
                        selectedPartyId = s.getSupplierId();
                        selectedPartyName = s.getSupplierName();
                        selectedReferenceId = null;
                        binding.btnPickParty.setText(selectedPartyName);
                        binding.btnPickDocument.setText(R.string.label_on_account);
                    })
                    .show();
        }
    }

    private void showDocumentPicker() {
        if (selectedPartyId == null) {
            Snackbar.make(binding.getRoot(), R.string.label_select_party, Snackbar.LENGTH_SHORT).show();
            return;
        }
        if (AppConstants.PAYMENT_IN.equals(direction)) {
            viewModel.loadOpenInvoices(selectedPartyId).observe(getViewLifecycleOwner(), invoices -> {
                List<String> labels = new ArrayList<>();
                labels.add(getString(R.string.label_on_account));
                if (invoices != null) {
                    for (InvoiceEntity inv : invoices) {
                        labels.add(inv.getInvoiceNumber() + " — Due "
                                + MoneyUtils.format(inv.getBalanceDueMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
                    }
                }
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.label_allocate_document)
                        .setItems(labels.toArray(new String[0]), (d, which) -> {
                            if (which == 0 || invoices == null) {
                                selectedReferenceId = null;
                                binding.btnPickDocument.setText(R.string.label_on_account);
                            } else {
                                InvoiceEntity inv = invoices.get(which - 1);
                                selectedReferenceId = inv.getInvoiceId();
                                binding.btnPickDocument.setText(inv.getInvoiceNumber());
                                binding.etPaymentAmount.setText(
                                        MoneyUtils.fromMinorUnits(inv.getBalanceDueMinor()).toPlainString());
                            }
                        })
                        .show();
            });
        } else {
            viewModel.loadOpenPurchases(selectedPartyId).observe(getViewLifecycleOwner(), purchases -> {
                List<String> labels = new ArrayList<>();
                labels.add(getString(R.string.label_on_account));
                if (purchases != null) {
                    for (PurchaseEntity pur : purchases) {
                        labels.add(pur.getPurchaseNumber() + " — Due "
                                + MoneyUtils.format(pur.getBalanceDueMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
                    }
                }
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.label_allocate_document)
                        .setItems(labels.toArray(new String[0]), (d, which) -> {
                            if (which == 0 || purchases == null) {
                                selectedReferenceId = null;
                                binding.btnPickDocument.setText(R.string.label_on_account);
                            } else {
                                PurchaseEntity pur = purchases.get(which - 1);
                                selectedReferenceId = pur.getPurchaseId();
                                binding.btnPickDocument.setText(pur.getPurchaseNumber());
                                binding.etPaymentAmount.setText(
                                        MoneyUtils.fromMinorUnits(pur.getBalanceDueMinor()).toPlainString());
                            }
                        })
                        .show();
            });
        }
    }

    private void save() {
        if (selectedPartyId == null) {
            Snackbar.make(binding.getRoot(), R.string.label_select_party, Snackbar.LENGTH_SHORT).show();
            return;
        }
        long amountMinor;
        try {
            String text = binding.etPaymentAmount.getText() != null
                    ? binding.etPaymentAmount.getText().toString().trim() : "";
            amountMinor = MoneyUtils.parseToMinorUnits(text);
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Enter a valid amount.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String mode = binding.actvPaymentMode.getText() != null
                ? binding.actvPaymentMode.getText().toString().trim() : AppConstants.PAY_CASH;
        String refNo = binding.etReferenceNumber.getText() != null
                ? binding.etReferenceNumber.getText().toString().trim() : null;
        String notes = binding.etNotes.getText() != null
                ? binding.etNotes.getText().toString().trim() : null;

        binding.btnSavePayment.setEnabled(false);
        viewModel.recordPayment(direction, selectedPartyId, selectedPartyName, selectedReferenceId,
                amountMinor, mode, refNo, notes)
                .observe(getViewLifecycleOwner(), res -> {
                    if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                    binding.btnSavePayment.setEnabled(true);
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
