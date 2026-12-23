package com.example.bankapplication.sdk.account.parser

import com.example.bankapplication.sdk.core.model.Transaction
import com.example.bankapplication.sdk.core.model.TransactionType
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.Locale

public object DelimitedTransactionParser {

    private const val DELIMITER: String = "|"

    public fun parseLine(line: String): Transaction? {
        val trimmed = line.trim()
        if (trimmed.isBlank() || trimmed.startsWith("#")) return null

        val parts = trimmed.split(DELIMITER)
        if (parts.size < 6) return null

        val id = parts[0].trim()
        val dateIso = parts[1].trim()
        val description = parts[2].trim()
        val amountStr = parts[3].trim()
        val currency = parts[4].trim().uppercase(Locale.US)
        val typeStr = parts[5].trim().uppercase(Locale.US)

        if (id.isBlank() || dateIso.isBlank() || description.isBlank() || currency.isBlank()) {
            return null
        }

        val amountInCents = amountStr.toLongOrNull() ?: return null

        // Validate ISO 8601 date format
        try {
            Instant.parse(dateIso)
        } catch (_: DateTimeParseException) {
            return null
        }

        val type = try {
            TransactionType.valueOf(typeStr)
        } catch (_: IllegalArgumentException) {
            return null
        }

        return Transaction(
            id = id,
            dateIso = dateIso,
            description = description,
            amountInCents = amountInCents,
            currency = currency,
            type = type
        )
    }

    public fun parsePayload(payload: String): List<Transaction> {
        if (payload.isBlank()) return emptyList()

        return payload.lineSequence()
            .mapNotNull { parseLine(it) }
            .toList()
    }
}
