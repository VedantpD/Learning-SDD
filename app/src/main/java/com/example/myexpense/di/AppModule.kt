package com.example.myexpense.di

import androidx.room.Room
import com.example.myexpense.data.local.AppDatabase
import com.example.myexpense.data.repository.LedgerRepository
import com.example.myexpense.ui.home.HomeViewModel
import com.example.myexpense.ui.transactionform.TransactionFormViewModel
import com.example.myexpense.ui.transactions.TransactionHistoryViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            get(),
            AppDatabase::class.java,
            "my_expense.db",
        ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}

val repositoryModule = module {
    single { LedgerRepository(get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get()) }
    viewModel { TransactionHistoryViewModel(get()) }
    viewModel { (transactionId: Long?) ->
        TransactionFormViewModel(get(), transactionId)
    }
}

val appModules = listOf(databaseModule, repositoryModule, viewModelModule)