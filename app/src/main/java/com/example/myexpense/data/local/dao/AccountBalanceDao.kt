package com.example.myexpense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myexpense.data.local.entity.AccountBalanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountBalanceDao {

    @Query("SELECT balanceMinor FROM account_balance WHERE id = :id LIMIT 1")
    fun observeBalance(id: Int = AccountBalanceEntity.BALANCE_ROW_ID): Flow<Long?>

    @Query("SELECT balanceMinor FROM account_balance WHERE id = :id LIMIT 1")
    suspend fun getBalance(id: Int = AccountBalanceEntity.BALANCE_ROW_ID): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AccountBalanceEntity)

    @Update
    suspend fun update(entity: AccountBalanceEntity)
}