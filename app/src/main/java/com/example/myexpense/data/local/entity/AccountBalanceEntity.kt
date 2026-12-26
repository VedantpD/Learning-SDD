package com.example.myexpense.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account_balance")
data class AccountBalanceEntity(
    @PrimaryKey val id: Int = BALANCE_ROW_ID,
    val balanceMinor: Long,
) {
    companion object {
        const val BALANCE_ROW_ID = 1
    }
}