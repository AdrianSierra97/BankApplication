package com.example.bankapplication.sdk.core.model

public data class Transaction(
    public val id: String,
    public val dateIso: String,
    public val description: String,
    public val amountInCents: Long,
    public val currency: String,
    public val type: TransactionType
)
