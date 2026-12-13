package com.bizmanager.app.presentation.billing;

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
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.databinding.FragmentInvoiceDetailBinding;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;
import com.bizmanager.app.utils.pdf.InvoicePdfGenerator;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class InvoiceDetailFragment extends Fragment {

    private FragmentInvoiceDetailBinding binding;
    private BillingViewModel viewModel;
    private InvoiceItemDetailAdapter itemAdapter;

    private String invoiceId = "";
    private BusinessEntity activeBusiness;
    private InvoiceEntity currentInvoice;
    private List<InvoiceItemEntity> currentItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInvoiceDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BillingViewModel.class);
        if (getArguments() != null) {
            invoiceId = getArguments().getString("invoiceId", "");
        }

        itemAdapter = new InvoiceItemDetailAdapter();
        binding.rvInvoiceItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvInvoiceItems.setAdapter(itemAdapter);

        viewModel.observeActiveBusiness().observe(getViewLifecycleOwner(), biz -> activeBusiness = biz);

        viewModel.observeInvoice(invoiceId).observe(getViewLifecycleOwner(), inv -> {
            currentInvoice = inv;
            if (inv != null) {
                bindInvoice(inv);
            }
        });

        viewModel.observeInvoiceItems(invoiceId).observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                currentItems = items;
                itemAdapter.submitList(items);
            }
        });

        binding.btnSharePdf.setOnClickListener(v -> generateAndShareOrPrint(false));
        binding.btnPrintPdf.setOnClickListener(v -> generateAndShareOrPrint(true));
        binding.btnCancelInvoice.setOnClickListener(v -> confirmCancel());
    }

    private void bindInvoice(@NonNull InvoiceEntity inv) {
        String currency = activeBusiness != null ? activeBusiness.getCurrencyCode() : AppConstants.DEFAULT_CURRENCY_CODE;
        binding.tvDetailInvoiceNumber.setText(inv.getInvoiceNumber());
        binding.tvDetailStatus.setText(inv.getPaymentStatus());
        binding.tvDetailCustomer.setText(inv.getCustomerNameSnapshot()
                + " • " + DateUtils.formatDate(inv.getInvoiceDate()));
        binding.tvDetailTaxBreakdown.setText(
                inv.isInterState()
                        ? "IGST: " + MoneyUtils.format(inv.getIgstMinor(), currency)
                        : "CGST: " + MoneyUtils.format(inv.getCgstMinor(), currency)
                        + " | SGST: " + MoneyUtils.format(inv.getSgstMinor(), currency)
        );
        binding.tvDetailGrandTotal.setText(MoneyUtils.format(inv.getGrandTotalMinor(), currency));
        binding.tvDetailPaidDue.setText(
                "Paid: " + MoneyUtils.format(inv.getPaidAmountMinor(), currency)
                        + " | Due: " + MoneyUtils.format(inv.getBalanceDueMinor(), currency)
        );
        boolean isCancelled = AppConstants.INVOICE_STATUS_CANCELLED.equals(inv.getPaymentStatus());
        binding.btnCancelInvoice.setVisibility(isCancelled ? View.GONE : View.VISIBLE);
    }

    private void generateAndShareOrPrint(boolean print) {
        if (currentInvoice == null) return;
        try {
            File pdf = InvoicePdfGenerator.generateInvoicePdf(
                    requireContext(), activeBusiness, currentInvoice, currentItems);
            viewModel.updatePdfPath(currentInvoice.getInvoiceId(), pdf.getAbsolutePath());
            if (print) {
                InvoicePdfGenerator.printPdf(requireActivity(), pdf, currentInvoice.getInvoiceNumber());
            } else {
                InvoicePdfGenerator.sharePdf(requireContext(), pdf, currentInvoice.getInvoiceNumber());
            }
        } catch (IOException e) {
            Snackbar.make(binding.getRoot(), "Failed to generate PDF: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        }
    }

    private void confirmCancel() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.btn_cancel_invoice)
                .setMessage(R.string.confirm_cancel_invoice)
                .setPositiveButton(R.string.btn_cancel_invoice, (d, w) ->
                        viewModel.cancelInvoice(invoiceId).observe(getViewLifecycleOwner(), res -> {
                            if (res == null || res.getStatus() == Resource.Status.LOADING) return;
                            if (res.getStatus() == Resource.Status.ERROR) {
                                String msg = res.getError() != null ? res.getError().getMessage() : "Error";
                                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
                            } else {
                                Snackbar.make(binding.getRoot(), "Invoice cancelled.", Snackbar.LENGTH_SHORT).show();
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
