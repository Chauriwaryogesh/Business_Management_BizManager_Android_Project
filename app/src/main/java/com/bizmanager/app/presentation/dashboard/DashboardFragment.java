package com.bizmanager.app.presentation.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.databinding.FragmentDashboardBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Live Business Dashboard displaying Sales, Receivables, Payables, Expenses, Low-Stock alerts,
 * and quick navigation actions.
 */
@AndroidEntryPoint
public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private String currency = AppConstants.DEFAULT_CURRENCY_CODE;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        viewModel.observeActiveBusiness().observe(getViewLifecycleOwner(), biz -> {
            if (biz != null) {
                currency = biz.getCurrencyCode();
                binding.tvDashboardBusinessName.setText(biz.getBusinessName());
            }
        });

        viewModel.observeKpis().observe(getViewLifecycleOwner(), kpis -> {
            if (kpis != null) {
                binding.tvKpiSales.setText(MoneyUtils.format(kpis.totalSalesMinor, currency));
                binding.tvKpiExpenses.setText(MoneyUtils.format(kpis.totalExpensesMinor, currency));
                binding.tvKpiLowStock.setText(String.valueOf(kpis.lowStockCount));
            }
        });

        viewModel.observeCustomers().observe(getViewLifecycleOwner(), customers -> {
            long rec = 0L;
            if (customers != null) {
                for (CustomerEntity c : customers) {
                    if (c.getCurrentBalanceMinor() > 0L) rec += c.getCurrentBalanceMinor();
                }
            }
            binding.tvKpiReceivables.setText(MoneyUtils.format(rec, currency));
        });

        viewModel.observeSuppliers().observe(getViewLifecycleOwner(), suppliers -> {
            long pay = 0L;
            if (suppliers != null) {
                for (SupplierEntity s : suppliers) {
                    if (s.getCurrentBalanceMinor() > 0L) pay += s.getCurrentBalanceMinor();
                }
            }
            binding.tvKpiPayables.setText(MoneyUtils.format(pay, currency));
        });

        binding.btnQuickNewInvoice.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_dashboardFragment_to_createInvoiceFragment)
        );
        binding.btnQuickAddExpense.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_dashboardFragment_to_addExpenseFragment)
        );
        binding.btnQuickViewReports.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_dashboardFragment_to_reportsFragment)
        );

        viewModel.loadKpis();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
