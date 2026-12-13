package com.smartfinance.utils;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CurrencyUtilsTest {

    @Test
    public void rupeesToPaise_convertsExactAndHalfUp() {
        assertEquals(500000L, CurrencyUtils.rupeesToPaise(new BigDecimal("5000.00")));
        assertEquals(12346L, CurrencyUtils.rupeesToPaise(new BigDecimal("123.455")));
        assertEquals(0L, CurrencyUtils.rupeesToPaise(null));
    }

    @Test
    public void paiseToRupees_preservesTwoDecimalScale() {
        assertEquals(new BigDecimal("1000.50"), CurrencyUtils.paiseToRupees(100050L));
    }

    @Test
    public void formatPaise_formatsInrCurrency() {
        String formatted = CurrencyUtils.formatPaise(10000000L, "INR");
        assertTrue(formatted.contains("1,00,000.00") || formatted.contains("100,000.00"));
    }
}
