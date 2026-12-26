package com.example.myexpense.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myexpense.data.repository.LedgerRepository
import com.example.myexpense.domain.model.ExpenseCategory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TransactionHistoryViewModel(
    private val repository: LedgerRepository,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ExpenseCategory?>(null)
    private val actionMenuTransactionId = MutableStateFlow<Long?>(null)

    private val _state = MutableStateFlow(TransactionHistoryState())
    val state: StateFlow<TransactionHistoryState> = _state.asStateFlow()

    private val _effects = Channel<TransactionHistoryEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            selectedCategory
                .flatMapLatest { category ->
                    if (category == null) {
                        combine(
                            repository.observeAllTransactions(),
                            kotlinx.coroutines.flow.flowOf(null as Long?),
                        ) { transactions, _ -> transactions to null }
                    } else {
                        combine(
                            repository.observeTransactions(category),
                            repository.observeDebitSumByCategory(category),
                        ) { transactions, sum -> transactions to sum }
                    }
                }
                .collect { (transactions, debitTotal) ->
                    _state.update {
                        it.copy(
                            transactions = transactions,
                            selectedCategory = selectedCategory.value,
                            filteredDebitTotalMinor = debitTotal,
                        )
                    }
                }
        }
    }

    fun onIntent(intent: TransactionHistoryIntent) {
        when (intent) {
            is TransactionHistoryIntent.CategoryFilterSelected -> {
                selectedCategory.value = intent.category
            }
            is TransactionHistoryIntent.LongPress -> {
                actionMenuTransactionId.value = intent.transactionId
                _state.update { it.copy(actionMenuTransactionId = intent.transactionId) }
            }
            is TransactionHistoryIntent.Edit -> {
                actionMenuTransactionId.value = null
                _state.update { it.copy(actionMenuTransactionId = null) }
                viewModelScope.launch {
                    _effects.send(TransactionHistoryEffect.NavigateToEdit(intent.transactionId))
                }
            }
            is TransactionHistoryIntent.RequestDelete -> {
                actionMenuTransactionId.value = null
                _state.update { it.copy(actionMenuTransactionId = null, pendingDeleteId = intent.transactionId) }
            }
            TransactionHistoryIntent.ConfirmDelete -> {
                val id = _state.value.pendingDeleteId ?: return
                viewModelScope.launch {
                    repository.deleteTransaction(id)
                    _state.update { it.copy(pendingDeleteId = null) }
                }
            }
            TransactionHistoryIntent.DismissDelete -> {
                _state.update { it.copy(pendingDeleteId = null) }
            }
            TransactionHistoryIntent.DismissActionMenu -> {
                actionMenuTransactionId.value = null
                _state.update { it.copy(actionMenuTransactionId = null) }
            }
        }
    }
}