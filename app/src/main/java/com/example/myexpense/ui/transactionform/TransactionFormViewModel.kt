package com.example.myexpense.ui.transactionform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myexpense.data.repository.LedgerRepository
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType
import com.example.myexpense.util.MoneyFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TransactionFormViewModel(
    private val repository: LedgerRepository,
    private val transactionId: Long?,
) : ViewModel() {

    private val _state = MutableStateFlow(TransactionFormState(isEditMode = transactionId != null))
    val state: StateFlow<TransactionFormState> = _state.asStateFlow()

    init {
        transactionId?.let { id ->
            viewModelScope.launch {
                val existing = repository.getTransaction(id)
                if (existing != null) {
                    _state.update {
                        it.copy(
                            transactionId = id,
                            type = existing.type,
                            category = if (existing.type == TransactionType.DEBIT) {
                                existing.category
                            } else {
                                null
                            },
                            title = existing.title,
                            note = existing.note.orEmpty(),
                            amountText = formatAmountForField(existing.amountMinor),
                        )
                    }
                }
            }
        }
    }

    fun onIntent(intent: TransactionFormIntent) {
        when (intent) {
            is TransactionFormIntent.TypeChanged -> _state.update {
                it.copy(
                    type = intent.type,
                    category = if (intent.type == TransactionType.DEBIT) {
                        it.category ?: ExpenseCategory.FOOD
                    } else {
                        null
                    },
                    categoryError = false,
                )
            }
            is TransactionFormIntent.CategoryChanged -> _state.update {
                it.copy(category = intent.category, categoryError = false)
            }
            is TransactionFormIntent.TitleChanged -> _state.update {
                it.copy(title = intent.title, titleError = false)
            }
            is TransactionFormIntent.NoteChanged -> _state.update {
                it.copy(note = intent.note)
            }
            is TransactionFormIntent.AmountChanged -> _state.update {
                it.copy(amountText = intent.amount, amountError = false)
            }
            TransactionFormIntent.Save -> save()
        }
    }

    private fun save() {
        val current = _state.value
        val titleValid = current.title.isNotBlank()
        val amountMinor = MoneyFormat.parseToMinorOrNull(current.amountText)
        val amountValid = amountMinor != null
        val categoryValid = current.type != TransactionType.DEBIT || current.category != null

        if (!titleValid || !amountValid || !categoryValid) {
            _state.update {
                it.copy(
                    titleError = !titleValid,
                    amountError = !amountValid,
                    categoryError = !categoryValid,
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, generalError = null) }
            try {
                val category = current.category ?: ExpenseCategory.MISCELLANEOUS
                val note = current.note.takeIf { it.isNotBlank() }
                if (current.isEditMode && current.transactionId != null) {
                    repository.updateTransaction(
                        id = current.transactionId,
                        amountMinor = amountMinor!!,
                        type = current.type,
                        category = category,
                        title = current.title.trim(),
                        note = note,
                    )
                } else {
                    repository.addTransaction(
                        amountMinor = amountMinor!!,
                        type = current.type,
                        category = category,
                        title = current.title.trim(),
                        note = note,
                    )
                }
                _state.update { it.copy(isSaving = false, saveSucceeded = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, generalError = e.message ?: "Save failed")
                }
            }
        }
    }

    private fun formatAmountForField(amountMinor: Long): String =
        (amountMinor / 100.0).toString()
}