package com.bizmanager.app.domain.reports;

import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.utils.constants.AppConstants;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class ReportCalculatorTest {

    @Test
    public void computeSummary_calculatesCogsGrossNetProfitAndNetGst() {
        ProductEntity p1 = new ProductEntity(
                "p1", "b1", "Rice", "SKU1", null, null, null, null, "kg",
                6000L, // cost ₹60.00
                10000L, // sell ₹100.00
                new BigDecimal("18"), null,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ONE,
                null, true, true, 1L, 1L
        );
        Map<String, ProductEntity> productMap = new HashMap<>();
        productMap.put("p1", p1);

        InvoiceEntity inv = new InvoiceEntity(
                "inv1", "b1", "INV-0001", "c1", "Customer", null, "Maharashtra", "Maharashtra",
                false, false, 1000L, 1000L,
                20000L, 0L, 20000L, // taxable ₹200.00
                1800L, 1800L, 0L, 3600L, 0L, 23600L, // GST ₹36.00, total ₹236.00
                23600L, 0L, AppConstants.INVOICE_STATUS_PAID, AppConstants.PAY_CASH,
                null, null, "u1", 1000L, 1000L
        );

        InvoiceItemEntity item = new InvoiceItemEntity(
                "it1", "inv1", "b1", "p1", "Rice", null, "kg",
                new BigDecimal("2"), 10000L, 0L, 20000L, new BigDecimal("18"),
                1800L, 1800L, 0L, 23600L
        );

        PurchaseEntity pur = new PurchaseEntity(
                "pur1", "b1", "PUR-0001", "s1", "Supplier", null,
                false, 900L, 10000L, 10000L, 900L, 900L, 0L, 1800L, 11800L,
                11800L, 0L, AppConstants.PURCHASE_STATUS_PAID, AppConstants.PAY_CASH,
                null, "u1", 900L, 900L
        );

        ExpenseEntity exp = new ExpenseEntity(
                "e1", "b1", "Rent", "Shop Rent", 5000L, AppConstants.PAY_CASH, 950L, null, true, "u1", 950L, 950L
        );

        ReportCalculator.FinancialReportSummary summary = ReportCalculator.computeSummary(
                Collections.singletonList(inv),
                Collections.singletonList(item),
                productMap,
                Collections.singletonList(pur),
                Collections.singletonList(exp)
        );

        // COGS = 2 * 6000 = 12000; Gross Profit = 20000 - 12000 = 8000; Net Profit = 8000 - 5000 = 3000
        assertEquals(12000L, summary.cogsMinor);
        assertEquals(8000L, summary.grossProfitMinor);
        assertEquals(3000L, summary.netProfitMinor);
        // Output GST = 3600, Input GST = 1800, Net GST Payable = 1800
        assertEquals(3600L, summary.totalOutputGstMinor);
        assertEquals(1800L, summary.totalInputGstMinor);
        assertEquals(1800L, summary.netGstPayableMinor);
        assertEquals(Long.valueOf(5000L), summary.expenseByCategory.get("Rent"));
    }
}
