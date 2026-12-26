package com.example.myexpense.ui.transactionform

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.myexpense.data.local.AppDatabase
import com.example.myexpense.data.repository.LedgerRepository
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class TransactionFormViewModelTest {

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
    fun invalidSaveSetsErrors() = runTest {
        val viewModel = TransactionFormViewModel(repository, null)
        viewModel.onIntent(TransactionFormIntent.Save)
        advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue(state.titleError)
        assertTrue(state.amountError)
    }

    @Test
    fun debitRequiresCategory() = runTest {
        val viewModel = TransactionFormViewModel(repository, null)
        viewModel.onIntent(TransactionFormIntent.TypeChanged(TransactionType.DEBIT))
        viewModel.onIntent(TransactionFormIntent.TitleChanged("Lunch"))
        viewModel.onIntent(TransactionFormIntent.AmountChanged("12.50"))
        viewModel.onIntent(TransactionFormIntent.Save)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.categoryError)
    }

    @Test
    fun validDebitSaveSucceeds() = runTest {
        val viewModel = TransactionFormViewModel(repository, null)
        viewModel.onIntent(TransactionFormIntent.TypeChanged(TransactionType.DEBIT))
        viewModel.onIntent(TransactionFormIntent.CategoryChanged(ExpenseCategory.FOOD))
        viewModel.onIntent(TransactionFormIntent.TitleChanged("Lunch"))
        viewModel.onIntent(TransactionFormIntent.AmountChanged("10"))
        viewModel.onIntent(TransactionFormIntent.Save)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.saveSucceeded)
    }
}