package com.bizmanager.app.domain.reports;

import androidx.annotation.NonNull;

import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.utils.currency.MoneyUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure financial report calculator for Profit & Loss (P&L), COGS, GST Output vs Input,
 * and Expense Breakdown. Uses integer minor units exclusively.
 */
public final class ReportCalculator {

    private ReportCalculator() {
    }

    public static final class FinancialReportSummary {
        public final long totalSalesTaxableMinor;
        public final long totalSalesGrandMinor;
        public final long totalPurchasesTaxableMinor;
        public final long totalPurchasesGrandMinor;
        public final long cogsMinor;
        public final long grossProfitMinor;
        public final long totalExpensesMinor;
        public final long netProfitMinor;

        public final long outputCgstMinor;
        public final long outputSgstMinor;
        public final long outputIgstMinor;
        public final long totalOutputGstMinor;

        public final long inputCgstMinor;
        public final long inputSgstMinor;
        public final long inputIgstMinor;
        public final long totalInputGstMinor;
        public final long netGstPayableMinor;

        @NonNull
        public final Map<String, Long> expenseByCategory;

        public FinancialReportSummary(
                long totalSalesTaxableMinor,
                long totalSalesGrandMinor,
                long totalPurchasesTaxableMinor,
                long totalPurchasesGrandMinor,
                long cogsMinor,
                long grossProfitMinor,
                long totalExpensesMinor,
                long netProfitMinor,
                long outputCgstMinor,
                long outputSgstMinor,
                long outputIgstMinor,
                long totalOutputGstMinor,
                long inputCgstMinor,
                long inputSgstMinor,
                long inputIgstMinor,
                long totalInputGstMinor,
                long netGstPayableMinor,
                @NonNull Map<String, Long> expenseByCategory) {
            this.totalSalesTaxableMinor = totalSalesTaxableMinor;
            this.totalSalesGrandMinor = totalSalesGrandMinor;
            this.totalPurchasesTaxableMinor = totalPurchasesTaxableMinor;
            this.totalPurchasesGrandMinor = totalPurchasesGrandMinor;
            this.cogsMinor = cogsMinor;
            this.grossProfitMinor = grossProfitMinor;
            this.totalExpensesMinor = totalExpensesMinor;
            this.netProfitMinor = netProfitMinor;
            this.outputCgstMinor = outputCgstMinor;
            this.outputSgstMinor = outputSgstMinor;
            this.outputIgstMinor = outputIgstMinor;
            this.totalOutputGstMinor = totalOutputGstMinor;
            this.inputCgstMinor = inputCgstMinor;
            this.inputSgstMinor = inputSgstMinor;
            this.inputIgstMinor = inputIgstMinor;
            this.totalInputGstMinor = totalInputGstMinor;
            this.netGstPayableMinor = netGstPayableMinor;
            this.expenseByCategory = expenseByCategory;
        }
    }

    @NonNull
    public static FinancialReportSummary computeSummary(
            @NonNull List<InvoiceEntity> invoices,
            @NonNull List<InvoiceItemEntity> soldItems,
            @NonNull Map<String, ProductEntity> productMap,
            @NonNull List<PurchaseEntity> purchases,
            @NonNull List<ExpenseEntity> expenses) {
        long salesTaxable = 0L;
        long salesGrand = 0L;
        long outCgst = 0L;
        long outSgst = 0L;
        long outIgst = 0L;

        for (InvoiceEntity inv : invoices) {
            salesTaxable += inv.getTaxableAmountMinor();
            salesGrand += inv.getGrandTotalMinor();
            outCgst += inv.getCgstMinor();
            outSgst += inv.getSgstMinor();
            outIgst += inv.getIgstMinor();
        }
        long totalOutGst = outCgst + outSgst + outIgst;

        long cogs = 0L;
        for (InvoiceItemEntity item : soldItems) {
            ProductEntity prod = productMap.get(item.getProductId());
            if (prod != null && prod.getPurchasePriceMinor() > 0L) {
                cogs += MoneyUtils.multiplyPriceByQuantity(prod.getPurchasePriceMinor(), item.getQuantity());
            }
        }

        long purTaxable = 0L;
        long purGrand = 0L;
        long inCgst = 0L;
        long inSgst = 0L;
        long inIgst = 0L;
        for (PurchaseEntity pur : purchases) {
            purTaxable += pur.getTaxableAmountMinor();
            purGrand += pur.getGrandTotalMinor();
            inCgst += pur.getCgstMinor();
            inSgst += pur.getSgstMinor();
            inIgst += pur.getIgstMinor();
        }
        long totalInGst = inCgst + inSgst + inIgst;

        long totalExpenses = 0L;
        Map<String, Long> byCat = new LinkedHashMap<>();
        for (ExpenseEntity exp : expenses) {
            totalExpenses += exp.getAmountMinor();
            String cat = exp.getCategory();
            byCat.put(cat, byCat.getOrDefault(cat, 0L) + exp.getAmountMinor());
        }

        long grossProfit = salesTaxable - cogs;
        long netProfit = grossProfit - totalExpenses;
        long netGstPayable = totalOutGst - totalInGst;

        return new FinancialReportSummary(
                salesTaxable,
                salesGrand,
                purTaxable,
                purGrand,
                cogs,
                grossProfit,
                totalExpenses,
                netProfit,
                outCgst,
                outSgst,
                outIgst,
                totalOutGst,
                inCgst,
                inSgst,
                inIgst,
                totalInGst,
                netGstPayable,
                byCat
        );
    }
}
