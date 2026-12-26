package com.example.myexpense.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myexpense.data.repository.LedgerRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: LedgerRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.ensureBalanceInitialized()
        }
        viewModelScope.launch {
            combine(
                repository.observeBalanceMinor(),
                repository.observeRecentTransactions(),
            ) { balance, recent ->
                HomeState(
                    balanceMinor = balance,
                    recentTransactions = recent,
                    isLoading = false,
                )
            }.collect { homeState ->
                _state.value = homeState
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Refresh -> Unit
            HomeIntent.ViewAllClicked -> viewModelScope.launch {
                _effects.send(HomeEffect.NavigateToAllTransactions)
            }
            HomeIntent.AddClicked -> viewModelScope.launch {
                _effects.send(HomeEffect.NavigateToAddTransaction)
            }
        }
    }
}