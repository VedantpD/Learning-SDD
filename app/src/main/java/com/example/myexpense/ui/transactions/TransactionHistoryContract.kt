package com.example.myexpense.ui.transactions

import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.Transaction

data class TransactionHistoryState(
    val transactions: List<Transaction> = emptyList(),
    val selectedCategory: ExpenseCategory? = null,
    val filteredDebitTotalMinor: Long? = null,
    val pendingDeleteId: Long? = null,
    val actionMenuTransactionId: Long? = null,
)

sealed interface TransactionHistoryIntent {
    data class CategoryFilterSelected(val category: ExpenseCategory?) : TransactionHistoryIntent
    data class LongPress(val transactionId: Long) : TransactionHistoryIntent
    data class Edit(val transactionId: Long) : TransactionHistoryIntent
    data class RequestDelete(val transactionId: Long) : TransactionHistoryIntent
    data object ConfirmDelete : TransactionHistoryIntent
    data object DismissDelete : TransactionHistoryIntent
    data object DismissActionMenu : TransactionHistoryIntent
}

sealed interface TransactionHistoryEffect {
    data class NavigateToEdit(val transactionId: Long) : TransactionHistoryEffect
}