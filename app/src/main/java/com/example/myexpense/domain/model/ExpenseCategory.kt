package com.example.myexpense.domain.model

enum class ExpenseCategory {
    FOOD,
    TRAVEL,
    PERSONAL,
    GROUP,
    HOUSING,
    MISCELLANEOUS,
}

fun ExpenseCategory.displayName(): String =
    name.lowercase().replaceFirstChar { it.titlecase() }