package com.example.myexpense.ui.transactionform

import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType

data class TransactionFormState(
    val isEditMode: Boolean = false,
    val transactionId: Long? = null,
    val type: TransactionType = TransactionType.DEBIT,
    val category: ExpenseCategory? = null,
    val title: String = "",
    val note: String = "",
    val amountText: String = "",
    val titleError: Boolean = false,
    val amountError: Boolean = false,
    val categoryError: Boolean = false,
    val isSaving: Boolean = false,
    val generalError: String? = null,
    val saveSucceeded: Boolean = false,
)

sealed interface TransactionFormIntent {
    data class TypeChanged(val type: TransactionType) : TransactionFormIntent
    data class CategoryChanged(val category: ExpenseCategory) : TransactionFormIntent
    data class TitleChanged(val title: String) : TransactionFormIntent
    data class NoteChanged(val note: String) : TransactionFormIntent
    data class AmountChanged(val amount: String) : TransactionFormIntent
    data object Save : TransactionFormIntent
}