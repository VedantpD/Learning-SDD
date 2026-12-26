package com.example.myexpense.ui.home

import com.example.myexpense.domain.model.Transaction

data class HomeState(
    val balanceMinor: Long = 0L,
    val recentTransactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
)

sealed interface HomeIntent {
    data object Refresh : HomeIntent
    data object ViewAllClicked : HomeIntent
    data object AddClicked : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToAllTransactions : HomeEffect
    data object NavigateToAddTransaction : HomeEffect
}