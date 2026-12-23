package com.example.bankapplication.sdk.account.parser

import com.example.bankapplication.sdk.core.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

public class DelimitedTransactionParserTest {

    @Test
    public fun parseLine_validFormat_returnsTransaction() {
        val line = "tx_001|2025-01-15T10:30:00Z|Compra en Supermercado|1550|USD|CHARGE"
        val transaction = DelimitedTransactionParser.parseLine(line)

        assertNotNull(transaction)
        assertEquals("tx_001", transaction?.id)
        assertEquals("2025-01-15T10:30:00Z", transaction?.dateIso)
        assertEquals("Compra en Supermercado", transaction?.description)
        assertEquals(1550L, transaction?.amountInCents)
        assertEquals("USD", transaction?.currency)
        assertEquals(TransactionType.CHARGE, transaction?.type)
    }

    @Test
    public fun parseLine_invalidFormatOrDate_returnsNull() {
        assertNull(DelimitedTransactionParser.parseLine(""))
        assertNull(DelimitedTransactionParser.parseLine("# Comment line"))
        assertNull(DelimitedTransactionParser.parseLine("invalid|delimited|line"))
        assertNull(DelimitedTransactionParser.parseLine("tx_001|invalid-date|Desc|100|USD|CHARGE"))
        assertNull(DelimitedTransactionParser.parseLine("tx_001|2025-01-15T10:30:00Z|Desc|not_number|USD|CHARGE"))
        assertNull(DelimitedTransactionParser.parseLine("tx_001|2025-01-15T10:30:00Z|Desc|100|USD|INVALID_TYPE"))
    }

    @Test
    public fun parsePayload_multipleLines_parsesValidOnly() {
        val payload = """
            tx_001|2025-01-15T10:30:00Z|Compra|1550|USD|CHARGE
            # comment line
            tx_002|2025-01-15T11:00:00Z|Depósito|5000|USD|CREDIT
            malformed line
        """.trimIndent()

        val list = DelimitedTransactionParser.parsePayload(payload)
        assertEquals(2, list.size)
        assertEquals("tx_001", list[0].id)
        assertEquals("tx_002", list[1].id)
    }
}
