package com.example.myexpense.data.repository

import androidx.room.withTransaction
import com.example.myexpense.data.local.AppDatabase
import com.example.myexpense.data.local.entity.AccountBalanceEntity
import com.example.myexpense.data.local.entity.TransactionEntity
import com.example.myexpense.data.local.entity.toDomain
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.Transaction
import com.example.myexpense.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LedgerRepository(private val database: AppDatabase) {

    private val transactionDao = database.transactionDao()
    private val balanceDao = database.accountBalanceDao()

    fun observeBalanceMinor(): Flow<Long> =
        balanceDao.observeBalance().map { it ?: 0L }

    fun observeAllTransactions(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeRecentTransactions(): Flow<List<Transaction>> =
        transactionDao.observeRecentFive().map { list -> list.map { it.toDomain() } }

    fun observeTransactions(category: ExpenseCategory?): Flow<List<Transaction>> =
        if (category == null) {
            observeAllTransactions()
        } else {
            transactionDao.observeByCategory(category)
                .map { list -> list.map { it.toDomain() } }
        }

    fun observeDebitSumByCategory(category: ExpenseCategory): Flow<Long> =
        transactionDao.observeDebitSumByCategory(category = category)

    suspend fun getTransaction(id: Long): Transaction? =
        transactionDao.getById(id)?.toDomain()

    suspend fun ensureBalanceInitialized() {
        if (balanceDao.getBalance() == null) {
            balanceDao.insert(AccountBalanceEntity(balanceMinor = 0L))
        }
    }

    suspend fun addTransaction(
        amountMinor: Long,
        type: TransactionType,
        category: ExpenseCategory,
        title: String,
        note: String?,
        createdAtEpochMs: Long = System.currentTimeMillis(),
    ): Long {
        require(amountMinor > 0)
        val resolvedCategory = resolveCategory(type, category)
        return database.withTransaction {
            ensureBalanceInitialized()
            applyBalanceDelta(balanceDelta(type, amountMinor))
            transactionDao.insert(
                TransactionEntity(
                    amountMinor = amountMinor,
                    type = type,
                    category = resolvedCategory,
                    title = title,
                    note = note,
                    createdAtEpochMs = createdAtEpochMs,
                ),
            )
        }
    }

    suspend fun updateTransaction(
        id: Long,
        amountMinor: Long,
        type: TransactionType,
        category: ExpenseCategory,
        title: String,
        note: String?,
    ) {
        require(amountMinor > 0)
        database.withTransaction {
            ensureBalanceInitialized()
            val existing = transactionDao.getById(id) ?: return@withTransaction
            applyBalanceDelta(-balanceDelta(existing.type, existing.amountMinor))
            val resolvedCategory = resolveCategory(type, category)
            applyBalanceDelta(balanceDelta(type, amountMinor))
            transactionDao.update(
                existing.copy(
                    amountMinor = amountMinor,
                    type = type,
                    category = resolvedCategory,
                    title = title,
                    note = note,
                ),
            )
        }
    }

    suspend fun deleteTransaction(id: Long) {
        database.withTransaction {
            ensureBalanceInitialized()
            val existing = transactionDao.getById(id) ?: return@withTransaction
            applyBalanceDelta(-balanceDelta(existing.type, existing.amountMinor))
            transactionDao.deleteById(id)
        }
    }

    private suspend fun applyBalanceDelta(delta: Long) {
        val current = balanceDao.getBalance() ?: 0L
        balanceDao.update(
            AccountBalanceEntity(balanceMinor = current + delta),
        )
    }

    private fun balanceDelta(type: TransactionType, amountMinor: Long): Long =
        when (type) {
            TransactionType.CREDIT -> amountMinor
            TransactionType.DEBIT -> -amountMinor
        }

    private fun resolveCategory(type: TransactionType, category: ExpenseCategory): ExpenseCategory =
        when (type) {
            TransactionType.CREDIT -> ExpenseCategory.MISCELLANEOUS
            TransactionType.DEBIT -> category
        }
}