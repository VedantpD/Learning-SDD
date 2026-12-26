package com.example.myexpense.ui.transactionform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType
import com.example.myexpense.domain.model.displayName
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    transactionId: Long?,
    onNavigateBack: () -> Unit,
) {
    val viewModel: TransactionFormViewModel = koinViewModel { parametersOf(transactionId) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saveSucceeded) {
        if (state.saveSucceeded) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (state.isEditMode) "Edit transaction" else "Add transaction")
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) { Text("Cancel") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Type")
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.type == TransactionType.CREDIT,
                    onClick = { viewModel.onIntent(TransactionFormIntent.TypeChanged(TransactionType.CREDIT)) },
                    label = { Text("Credit") },
                )
                FilterChip(
                    selected = state.type == TransactionType.DEBIT,
                    onClick = { viewModel.onIntent(TransactionFormIntent.TypeChanged(TransactionType.DEBIT)) },
                    label = { Text("Debit") },
                )
            }

            if (state.type == TransactionType.DEBIT) {
                Text("Category")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExpenseCategory.entries.forEach { category ->
                        FilterChip(
                            selected = state.category == category,
                            onClick = { viewModel.onIntent(TransactionFormIntent.CategoryChanged(category)) },
                            label = { Text(category.displayName()) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (state.categoryError) {
                    Text("Select a category")
                }
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = { viewModel.onIntent(TransactionFormIntent.TitleChanged(it)) },
                label = { Text("Title") },
                isError = state.titleError,
                supportingText = {
                    if (state.titleError) Text("Title is required")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.amountText,
                onValueChange = { viewModel.onIntent(TransactionFormIntent.AmountChanged(it)) },
                label = { Text("Amount") },
                isError = state.amountError,
                supportingText = {
                    if (state.amountError) Text("Enter a positive amount")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.note,
                onValueChange = { viewModel.onIntent(TransactionFormIntent.NoteChanged(it)) },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )

            state.generalError?.let { Text(it) }

            Button(
                onClick = { viewModel.onIntent(TransactionFormIntent.Save) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.isSaving) "Saving…" else "Save")
            }
        }
    }
}