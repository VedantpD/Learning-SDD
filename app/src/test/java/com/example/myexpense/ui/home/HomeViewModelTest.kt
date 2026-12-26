package com.example.myexpense.ui.home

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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class HomeViewModelTest {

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
    fun emptyStateShowsZeroBalance() = runTest {
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()
        assertEquals(0L, viewModel.state.value.balanceMinor)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun showsRecentTransactions() = runTest {
        repository.addTransaction(
            100, TransactionType.DEBIT, ExpenseCategory.FOOD, "A", null,
        )
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.recentTransactions.size)
    }
}