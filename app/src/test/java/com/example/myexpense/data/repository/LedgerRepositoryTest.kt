package com.example.myexpense.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.myexpense.data.local.AppDatabase
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LedgerRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: LedgerRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LedgerRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun initialBalanceIsZero() = runTest {
        repository.ensureBalanceInitialized()
        assertEquals(0L, repository.observeBalanceMinor().first())
    }

    @Test
    fun creditIncreasesBalance() = runTest {
        repository.addTransaction(
            amountMinor = 500,
            type = TransactionType.CREDIT,
            category = ExpenseCategory.MISCELLANEOUS,
            title = "Paycheck",
            note = null,
        )
        assertEquals(500L, repository.observeBalanceMinor().first())
    }

    @Test
    fun debitDecreasesBalance() = runTest {
        repository.addTransaction(
            amountMinor = 1000,
            type = TransactionType.CREDIT,
            category = ExpenseCategory.MISCELLANEOUS,
            title = "Seed",
            note = null,
        )
        repository.addTransaction(
            amountMinor = 300,
            type = TransactionType.DEBIT,
            category = ExpenseCategory.FOOD,
            title = "Lunch",
            note = null,
        )
        assertEquals(700L, repository.observeBalanceMinor().first())
    }

    @Test
    fun editReversesAndAppliesBalance() = runTest {
        val id = repository.addTransaction(
            amountMinor = 200,
            type = TransactionType.DEBIT,
            category = ExpenseCategory.FOOD,
            title = "Snack",
            note = null,
        )
        repository.updateTransaction(
            id = id,
            amountMinor = 500,
            type = TransactionType.DEBIT,
            category = ExpenseCategory.FOOD,
            title = "Meal",
            note = null,
        )
        assertEquals(-500L, repository.observeBalanceMinor().first())
    }

    @Test
    fun deleteReversesBalance() = runTest {
        val id = repository.addTransaction(
            amountMinor = 400,
            type = TransactionType.CREDIT,
            category = ExpenseCategory.MISCELLANEOUS,
            title = "Refund",
            note = null,
        )
        repository.deleteTransaction(id)
        assertEquals(0L, repository.observeBalanceMinor().first())
    }

    @Test
    fun filterByCategoryAndDebitSum() = runTest {
        repository.addTransaction(
            amountMinor = 100,
            type = TransactionType.DEBIT,
            category = ExpenseCategory.FOOD,
            title = "A",
            note = null,
        )
        repository.addTransaction(
            amountMinor = 250,
            type = TransactionType.DEBIT,
            category = ExpenseCategory.FOOD,
            title = "B",
            note = null,
        )
        repository.addTransaction(
            amountMinor = 80,
            type = TransactionType.DEBIT,
            category = ExpenseCategory.TRAVEL,
            title = "C",
            note = null,
        )
        val food = repository.observeTransactions(ExpenseCategory.FOOD).first()
        assertEquals(2, food.size)
        assertEquals(350L, repository.observeDebitSumByCategory(ExpenseCategory.FOOD).first())
    }
}