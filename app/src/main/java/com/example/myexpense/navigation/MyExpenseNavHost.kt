package com.example.myexpense.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myexpense.ui.home.HomeScreen
import com.example.myexpense.ui.transactionform.TransactionFormScreen
import com.example.myexpense.ui.transactions.TransactionHistoryScreen

@Composable
fun MyExpenseNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.HOME,
    ) {
        composable(NavRoutes.HOME) {
            HomeScreen(
                onNavigateToTransactions = { navController.navigate(NavRoutes.TRANSACTIONS) },
                onNavigateToAdd = { navController.navigate(NavRoutes.TRANSACTION_ADD) },
            )
        }
        composable(NavRoutes.TRANSACTIONS) {
            TransactionHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(NavRoutes.editTransaction(id))
                },
            )
        }
        composable(NavRoutes.TRANSACTION_ADD) {
            TransactionFormScreen(
                transactionId = null,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(
            route = NavRoutes.TRANSACTION_EDIT,
            arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("transactionId")
            TransactionFormScreen(
                transactionId = id,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}