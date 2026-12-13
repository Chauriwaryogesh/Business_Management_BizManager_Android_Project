package com.bizmanager.app.data.repository;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PartyLedgerCalculatorTest {

    @Test
    public void computeCustomerBalanceMinor_receivableIncreasesWithSalesAndDecreasesWithPayments() {
        long opening = 10000L;   // ₹100.00
        long sales = 250000L;    // ₹2,500.00
        long paid = 120000L;     // ₹1,200.00

        long balance = CustomerRepository.computeCustomerBalanceMinor(opening, sales, paid);
        assertEquals(140000L, balance); // ₹1,400.00
    }

    @Test
    public void computeCustomerBalanceMinor_overpaymentCreatesNegativeAdvanceBalance() {
        long balance = CustomerRepository.computeCustomerBalanceMinor(0L, 50000L, 75000L);
        assertEquals(-25000L, balance);
    }

    @Test
    public void computeSupplierBalanceMinor_payableIncreasesWithPurchasesAndDecreasesWithPayments() {
        long opening = 50000L;   // ₹500.00
        long purchases = 300000L; // ₹3,000.00
        long paid = 200000L;     // ₹2,000.00

        long balance = SupplierRepository.computeSupplierBalanceMinor(opening, purchases, paid);
        assertEquals(150000L, balance); // ₹1,500.00
    }
}
