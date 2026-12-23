package com.example.bankapplication.sdk.core.util

import java.math.BigDecimal
import java.util.Currency
import java.util.Locale
import kotlin.math.abs

public object MoneyUtils {

    public fun formatCents(amountInCents: Long, currency: String): String {
        require(currency.isNotBlank()) { "Currency code cannot be blank" }
        val isNegative = amountInCents < 0
        val absBigDecimal = centsToBigDecimal(abs(amountInCents))
        val symbol = getCurrencySymbol(currency)
        val formattedNumber = String.format(Locale.US, "%.2f", absBigDecimal)
        val sign = if (isNegative) "-" else ""
        return "$sign$symbol$formattedNumber ${currency.uppercase(Locale.US)}"
    }

    public fun formatCentsAmountOnly(amountInCents: Long, currency: String): String {
        val isNegative = amountInCents < 0
        val absBigDecimal = centsToBigDecimal(abs(amountInCents))
        val symbol = getCurrencySymbol(currency)
        val formattedNumber = String.format(Locale.US, "%.2f", absBigDecimal)
        val sign = if (isNegative) "-" else ""
        return "$sign$symbol$formattedNumber"
    }

    public fun centsToBigDecimal(amountInCents: Long): BigDecimal {
        return BigDecimal.valueOf(amountInCents, 2)
    }

    public fun getCurrencySymbol(currencyCode: String): String {
        val code = currencyCode.uppercase(Locale.US)
        return when (code) {
            "USD", "COP", "MXN", "CLP", "ARS", "CAD", "AUD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            else -> try {
                Currency.getInstance(code).getSymbol(Locale.US)
            } catch (_: Exception) {
                "$"
            }
        }
    }
}

public object CurrencyFormatter {
    public fun format(amountInCents: Long, currency: String): String {
        return MoneyUtils.formatCents(amountInCents, currency)
    }
}
