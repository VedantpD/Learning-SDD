package com.example.myexpense.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.Transaction
import com.example.myexpense.domain.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["createdAtEpochMs"]),
        Index(value = ["category"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountMinor: Long,
    val type: TransactionType,
    val category: ExpenseCategory,
    val title: String,
    val note: String?,
    val createdAtEpochMs: Long,
)

fun TransactionEntity.toDomain(): Transaction =
    Transaction(
        id = id,
        amountMinor = amountMinor,
        type = type,
        category = category,
        title = title,
        note = note,
        createdAtEpochMs = createdAtEpochMs,
    )

fun Transaction.toEntity(): TransactionEntity =
    TransactionEntity(
        id = id,
        amountMinor = amountMinor,
        type = type,
        category = category,
        title = title,
        note = note,
        createdAtEpochMs = createdAtEpochMs,
    )