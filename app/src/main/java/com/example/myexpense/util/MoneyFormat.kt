package com.example.myexpense.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object MoneyFormat {

    fun formatMinor(minor: Long, locale: Locale = Locale.getDefault()): String {
        val format = NumberFormat.getCurrencyInstance(locale)
        try {
            format.currency = Currency.getInstance(locale)
        } catch (_: Exception) {
            // Keep default currency for locale
        }
        return format.format(minor / 100.0)
    }

    fun parseToMinorOrNull(input: String): Long? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val normalized = trimmed.replace(",", "")
        val value = normalized.toDoubleOrNull() ?: return null
        if (value <= 0) return null
        return (value * 100).toLong()
    }
}