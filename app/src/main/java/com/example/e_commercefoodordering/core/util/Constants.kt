package com.example.e_commercefoodordering.core.util

import java.text.NumberFormat
import java.util.Locale

object Formatter {
    fun formatCurrency(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale.US)
        return format.format(amount)
    }
}
