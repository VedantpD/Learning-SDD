package com.example.myexpense.domain.model

data class Transaction(
    val id: Long,
    val amountMinor: Long,
    val type: TransactionType,
    val category: ExpenseCategory,
    val title: String,
    val note: String?,
    val createdAtEpochMs: Long,
)