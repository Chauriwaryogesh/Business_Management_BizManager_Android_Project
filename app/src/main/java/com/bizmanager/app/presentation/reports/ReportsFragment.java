package com.bizmanager.app.presentation.reports;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bizmanager.app.R;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.databinding.FragmentReportsBinding;
import com.bizmanager.app.domain.reports.ReportCalculator;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.pdf.ReportExporter;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;
    private ReportsViewModel viewModel;

    private BusinessEntity activeBusiness;
    private ReportCalculator.FinancialReportSummary currentSummary;
    private int currentRange = ReportsViewModel.RANGE_THIS_MONTH;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ReportsViewModel.class);

        viewModel.observeActiveBusiness().observe(getViewLifecycleOwner(), biz -> activeBusiness = biz);

        viewModel.observeReportSummary().observe(getViewLifecycleOwner(), summary -> {
            currentSummary = summary;
            if (summary != null) {
                bindSummary(summary);
                renderCharts(summary);
            }
        });

        binding.chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_last_30_days)) {
                currentRange = ReportsViewModel.RANGE_LAST_30_DAYS;
            } else if (checkedIds.contains(R.id.chip_all_time)) {
                currentRange = ReportsViewModel.RANGE_ALL_TIME;
            } else {
                currentRange = ReportsViewModel.RANGE_THIS_MONTH;
            }
            viewModel.loadReport(currentRange);
        });

        binding.btnExportCsv.setOnClickListener(v -> exportReport(false));
        binding.btnExportPdf.setOnClickListener(v -> exportReport(true));

        viewModel.loadReport(currentRange);
    }

    private void bindSummary(@NonNull ReportCalculator.FinancialReportSummary s) {
        String currency = activeBusiness != null ? activeBusiness.getCurrencyCode() : AppConstants.DEFAULT_CURRENCY_CODE;
        binding.tvReportSales.setText(MoneyUtils.format(s.totalSalesGrandMinor, currency));
        binding.tvReportCogs.setText(MoneyUtils.format(s.cogsMinor, currency));
        binding.tvReportGrossProfit.setText(MoneyUtils.format(s.grossProfitMinor, currency));
        binding.tvReportExpenses.setText(MoneyUtils.format(s.totalExpensesMinor, currency));
        binding.tvReportNetProfit.setText(MoneyUtils.format(s.netProfitMinor, currency));

        binding.tvReportOutputGst.setText(MoneyUtils.format(s.totalOutputGstMinor, currency));
        binding.tvReportInputGst.setText(MoneyUtils.format(s.totalInputGstMinor, currency));
        binding.tvReportNetGst.setText(MoneyUtils.format(s.netGstPayableMinor, currency));
    }

    private void renderCharts(@NonNull ReportCalculator.FinancialReportSummary s) {
        // BarChart: Sales, Purchases, Expenses
        List<BarEntry> barEntries = new ArrayList<>();
        barEntries.add(new BarEntry(0f, s.totalSalesGrandMinor / 100f));
        barEntries.add(new BarEntry(1f, s.totalPurchasesGrandMinor / 100f));
        barEntries.add(new BarEntry(2f, s.totalExpensesMinor / 100f));

        BarDataSet barSet = new BarDataSet(barEntries, "Sales / Purchases / Expenses");
        barSet.setColors(ColorTemplate.MATERIAL_COLORS);
        barSet.setValueTextColor(Color.DKGRAY);
        binding.barChartOverview.setData(new BarData(barSet));
        binding.barChartOverview.getDescription().setEnabled(false);
        binding.barChartOverview.invalidate();

        // PieChart: Expense Breakdown
        List<PieEntry> pieEntries = new ArrayList<>();
        for (Map.Entry<String, Long> e : s.expenseByCategory.entrySet()) {
            if (e.getValue() > 0L) {
                pieEntries.add(new PieEntry(e.getValue() / 100f, e.getKey()));
            }
        }
        if (pieEntries.isEmpty()) {
            binding.pieChartExpenses.setVisibility(View.GONE);
        } else {
            binding.pieChartExpenses.setVisibility(View.VISIBLE);
            PieDataSet pieSet = new PieDataSet(pieEntries, "Expenses");
            pieSet.setColors(ColorTemplate.COLORFUL_COLORS);
            binding.pieChartExpenses.setData(new PieData(pieSet));
            binding.pieChartExpenses.getDescription().setEnabled(false);
            binding.pieChartExpenses.invalidate();
        }
    }

    private void exportReport(boolean pdf) {
        if (currentSummary == null) return;
        String bizName = activeBusiness != null ? activeBusiness.getBusinessName() : "BizManager";
        String currency = activeBusiness != null ? activeBusiness.getCurrencyCode() : AppConstants.DEFAULT_CURRENCY_CODE;
        String period = currentRange == ReportsViewModel.RANGE_THIS_MONTH ? "This Month"
                : (currentRange == ReportsViewModel.RANGE_LAST_30_DAYS ? "Last 30 Days" : "All Time");
        try {
            File file = pdf
                    ? ReportExporter.exportPdf(requireContext(), bizName, period, currentSummary, currency)
                    : ReportExporter.exportCsv(requireContext(), bizName, period, currentSummary, currency);
            ReportExporter.shareExportedFile(requireContext(), file, pdf ? "application/pdf" : "text/csv");
        } catch (IOException e) {
            Snackbar.make(binding.getRoot(), "Export failed: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
