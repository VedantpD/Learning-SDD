package com.example.myexpense.ui.transactions

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.myexpense.data.local.AppDatabase
import com.example.myexpense.data.repository.LedgerRepository
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class TransactionHistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var database: AppDatabase
    private lateinit var repository: LedgerRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LedgerRepository(database)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        database.close()
    }

    @Test
    fun filterUpdatesListAndTotal() = runTest {
        repository.addTransaction(100, TransactionType.DEBIT, ExpenseCategory.FOOD, "A", null)
        repository.addTransaction(50, TransactionType.DEBIT, ExpenseCategory.TRAVEL, "B", null)
        val viewModel = TransactionHistoryViewModel(repository)
        advanceUntilIdle()
        viewModel.onIntent(TransactionHistoryIntent.CategoryFilterSelected(ExpenseCategory.FOOD))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.transactions.size)
        assertEquals(100L, viewModel.state.value.filteredDebitTotalMinor)
    }

    @Test
    fun clearFilterHidesTotal() = runTest {
        val viewModel = TransactionHistoryViewModel(repository)
        advanceUntilIdle()
        viewModel.onIntent(TransactionHistoryIntent.CategoryFilterSelected(ExpenseCategory.FOOD))
        advanceUntilIdle()
        viewModel.onIntent(TransactionHistoryIntent.CategoryFilterSelected(null))
        advanceUntilIdle()
        assertNull(viewModel.state.value.filteredDebitTotalMinor)
    }

    @Test
    fun deleteReducesBalance() = runTest {
        repository.addTransaction(500, TransactionType.CREDIT, ExpenseCategory.MISCELLANEOUS, "In", null)
        val id = repository.addTransaction(200, TransactionType.DEBIT, ExpenseCategory.FOOD, "Out", null)
        val viewModel = TransactionHistoryViewModel(repository)
        advanceUntilIdle()
        viewModel.onIntent(TransactionHistoryIntent.RequestDelete(id))
        viewModel.onIntent(TransactionHistoryIntent.ConfirmDelete)
        advanceUntilIdle()
        assertEquals(500L, repository.observeBalanceMinor().first())
    }
}