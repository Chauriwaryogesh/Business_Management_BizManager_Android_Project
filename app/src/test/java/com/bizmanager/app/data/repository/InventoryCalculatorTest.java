package com.bizmanager.app.data.repository;

import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.utils.constants.AppConstants;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for InventoryRepository stock arithmetic and valuation,
 * including Real-World Scenario 1 (100 + 50 - 20 + 2 = 132).
 */
public class InventoryCalculatorTest {

    @Test
    public void realWorldScenario1_openingPurchaseSaleReturn_equals132() {
        BigDecimal stock = new BigDecimal("100");
        stock = InventoryRepository.computeNewStock(stock, new BigDecimal("50"), AppConstants.MOVEMENT_PURCHASE, false);
        stock = InventoryRepository.computeNewStock(stock, new BigDecimal("20"), AppConstants.MOVEMENT_SALE, false);
        stock = InventoryRepository.computeNewStock(stock, new BigDecimal("2"), AppConstants.MOVEMENT_SALES_RETURN, false);
        assertEquals(0, new BigDecimal("132").compareTo(stock));
    }

    @Test(expected = IllegalStateException.class)
    public void computeNewStock_negativeDisabled_throwsOnOversell() {
        InventoryRepository.computeNewStock(
                new BigDecimal("5"),
                new BigDecimal("6"),
                AppConstants.MOVEMENT_SALE,
                false
        );
    }

    @Test
    public void computeTotalValuationMinor_usesPurchasePriceTimesStock() {
        ProductEntity p = new ProductEntity(
                "p1", "b1", "Rice 1kg", "SKU1", null, null, null, null, "kg",
                5000L, 6500L, new BigDecimal("5"), null,
                new BigDecimal("10"), new BigDecimal("12.5"), new BigDecimal("2"),
                BigDecimal.ZERO, null, true, true, 0L, 0L
        );
        long valuation = InventoryRepository.computeTotalValuationMinor(Collections.singletonList(p));
        assertEquals(62500L, valuation); // 50.00 * 12.5 = 625.00
    }
}
