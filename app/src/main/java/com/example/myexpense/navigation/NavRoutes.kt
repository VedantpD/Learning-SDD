package com.example.myexpense.navigation

object NavRoutes {
    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val TRANSACTION_ADD = "transaction/add"
    const val TRANSACTION_EDIT = "transaction/edit/{transactionId}"

    fun editTransaction(transactionId: Long): String = "transaction/edit/$transactionId"
}