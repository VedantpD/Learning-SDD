package com.example.myexpense.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.myexpense.data.local.dao.AccountBalanceDao
import com.example.myexpense.data.local.dao.TransactionDao
import com.example.myexpense.data.local.entity.AccountBalanceEntity
import com.example.myexpense.data.local.entity.TransactionEntity
import com.example.myexpense.domain.model.ExpenseCategory
import com.example.myexpense.domain.model.TransactionType

@Database(
    entities = [TransactionEntity::class, AccountBalanceEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun accountBalanceDao(): AccountBalanceDao
}

class AppTypeConverters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.valueOf(value)

    @TypeConverter
    fun fromExpenseCategory(value: ExpenseCategory): String = value.name

    @TypeConverter
    fun toExpenseCategory(value: String): ExpenseCategory =
        ExpenseCategory.valueOf(value)
}