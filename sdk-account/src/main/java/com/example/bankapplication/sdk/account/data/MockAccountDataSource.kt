package com.example.bankapplication.sdk.account.data

import com.example.bankapplication.sdk.core.model.AccountBalance
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale

public object MockAccountDataSource {

    public fun getBalanceForUser(userId: String): AccountBalance {
        return when (userId) {
            "usr_user123" -> AccountBalance(balanceInCents = 1_543_250L, currency = "USD") // $15,432.50 USD
            "usr_user456" -> AccountBalance(balanceInCents = 825_075L, currency = "EUR")   // €8,250.75 EUR
            else -> AccountBalance(balanceInCents = 500_000L, currency = "USD") // $5,000.00 USD
        }
    }

    public fun getRawDelimitedTransactionsForUser(userId: String): String {
        val now = Instant.now()
        val builder = StringBuilder()
        val currency = if (userId == "usr_user456") "EUR" else "USD"
        val count = if (userId == "usr_user456") 30 else 65

        for (i in 1..count) {
            val date = now.minus((i / 2).toLong(), ChronoUnit.HOURS).toString()
            val id = String.format(Locale.US, "tx_%03d", i)
            val type = if (i % 3 == 0) "CREDIT" else "CHARGE"
            val amount = if (type == "CREDIT") (1_000L * i) else (250L * i)
            val desc = when (i % 4) {
                0 -> if (userId == "usr_user456") "Nómina Internacional SEPA" else "Transferencia Recibida de Banco"
                1 -> if (userId == "usr_user456") "Supermercado Europa" else "Compra en Supermercado"
                2 -> if (userId == "usr_user456") "Factura de Luz y Gas" else "Pago de Servicios Públicos"
                else -> if (userId == "usr_user456") "Cafetería París" else "Restaurante y Alimentación"
            }
            builder.append("$id|$date|$desc|$amount|$currency|$type\n")
        }

        return builder.toString()
    }
}
