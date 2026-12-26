package com.example.myexpense.ui.transactions

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.displayName
import com.example.myexpense.ui.components.TransactionRow
import com.example.myexpense.util.MoneyFormat
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    viewModel: TransactionHistoryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TransactionHistoryEffect.NavigateToEdit ->
                    onNavigateToEdit(effect.transactionId)
            }
        }
    }

    LaunchedEffect(state.actionMenuTransactionId) {
        menuExpanded = state.actionMenuTransactionId != null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transactions") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) { Text("Back") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            CategoryFilterRow(
                selected = state.selectedCategory,
                onSelected = { viewModel.onIntent(TransactionHistoryIntent.CategoryFilterSelected(it)) },
            )
            state.filteredDebitTotalMinor?.let { total ->
                Text(
                    text = "Total: ${MoneyFormat.formatMinor(total)}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(state.transactions, key = { it.id }) { transaction ->
                    BoxWithActionMenu(
                        menuVisible = menuExpanded && state.actionMenuTransactionId == transaction.id,
                        onDismissMenu = {
                            menuExpanded = false
                            viewModel.onIntent(TransactionHistoryIntent.DismissActionMenu)
                        },
                        onEdit = {
                            menuExpanded = false
                            viewModel.onIntent(TransactionHistoryIntent.Edit(transaction.id))
                        },
                        onDelete = {
                            menuExpanded = false
                            viewModel.onIntent(TransactionHistoryIntent.RequestDelete(transaction.id))
                        },
                    ) {
                        TransactionRow(
                            transaction = transaction,
                            showCategory = true,
                            onLongClick = {
                                viewModel.onIntent(TransactionHistoryIntent.LongPress(transaction.id))
                            },
                        )
                    }
                }
            }
        }
    }

    state.pendingDeleteId?.let {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(TransactionHistoryIntent.DismissDelete) },
            title = { Text("Delete transaction?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { viewModel.onIntent(TransactionHistoryIntent.ConfirmDelete) }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(TransactionHistoryIntent.DismissDelete) }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun CategoryFilterRow(
    selected: ExpenseCategory?,
    onSelected: (ExpenseCategory?) -> Unit,
) {
    val scroll = rememberScrollState()
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelected(null) },
            label = { Text("All") },
        )
        ExpenseCategory.entries.forEach { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onSelected(category) },
                label = { Text(category.displayName()) },
            )
        }
    }
}

@Composable
private fun BoxWithActionMenu(
    menuVisible: Boolean,
    onDismissMenu: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Box {
        content()
        DropdownMenu(
            expanded = menuVisible,
            onDismissRequest = onDismissMenu,
        ) {
            DropdownMenuItem(
                text = { Text("Edit") },
                onClick = onEdit,
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                onClick = onDelete,
            )
        }
    }
}