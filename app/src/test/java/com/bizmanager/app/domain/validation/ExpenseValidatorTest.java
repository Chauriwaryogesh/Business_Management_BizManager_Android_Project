package com.bizmanager.app.domain.validation;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class ExpenseValidatorTest {

    @Test
    public void validateExpense_validInputs_returnsNull() {
        assertNull(ExpenseValidator.validateExpense("Shop Rent", "Rent", 1500000L));
    }

    @Test
    public void validateExpense_blankTitle_returnsError() {
        assertNotNull(ExpenseValidator.validateExpense(" ", "Rent", 10000L));
    }

    @Test
    public void validateExpense_blankCategory_returnsError() {
        assertNotNull(ExpenseValidator.validateExpense("Electricity", "", 10000L));
    }

    @Test
    public void validateExpense_zeroAmount_returnsError() {
        assertNotNull(ExpenseValidator.validateExpense("Electricity", "Utilities", 0L));
    }
}
