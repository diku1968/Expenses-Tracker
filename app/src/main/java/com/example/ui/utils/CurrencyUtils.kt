package com.example.ui.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    fun formatINR(amount: Double): String {
        // Indian number formatting (Lakhs / Crores) or standard currency format
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        try {
            return formatter.format(amount)
        } catch (e: Exception) {
            val df = DecimalFormat("#,##,##0.00")
            return "₹${df.format(amount)}"
        }
    }
}
