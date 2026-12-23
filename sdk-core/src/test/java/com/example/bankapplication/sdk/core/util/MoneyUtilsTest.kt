package com.example.bankapplication.sdk.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.math.BigDecimal

public class MoneyUtilsTest {

    @Test
    public fun formatCents_positiveAmount_returnsLegibleFormat() {
        val result = MoneyUtils.formatCents(1050L, "USD")
        assertEquals("$10.50 USD", result)
    }

    @Test
    public fun formatCents_zeroAmount_returnsZeroFormat() {
        val result = MoneyUtils.formatCents(0L, "USD")
        assertEquals("$0.00 USD", result)
    }

    @Test
    public fun formatCents_singleDigitCents_returnsPaddedFormat() {
        val result = MoneyUtils.formatCents(5L, "USD")
        assertEquals("$0.05 USD", result)
    }

    @Test
    public fun formatCents_negativeAmount_returnsNegativeFormat() {
        val result = MoneyUtils.formatCents(-150L, "USD")
        assertEquals("-$1.50 USD", result)
    }

    @Test
    public fun formatCents_largeAmount_returnsCorrectFormat() {
        val result = MoneyUtils.formatCents(1000000L, "USD")
        assertEquals("$10000.00 USD", result)
    }

    @Test
    public fun centsToBigDecimal_exactDecimalConversion() {
        val bd = MoneyUtils.centsToBigDecimal(1050L)
        assertEquals(BigDecimal("10.50"), bd)
        assertEquals(2, bd.scale())
    }

    @Test
    public fun currencyFormatter_delegatesToMoneyUtils() {
        val formatted = CurrencyFormatter.format(2500L, "EUR")
        assertNotNull(formatted)
        assertEquals("€25.00 EUR", formatted)
    }
}
