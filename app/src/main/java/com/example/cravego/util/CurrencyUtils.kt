package com.example.cravego.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    fun formatRupiah(amount: Double): String {
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        val formatted = numberFormat.format(amount)
        // Ensure standard Rp format like "Rp 25.000"
        return formatted.replace("Rp", "Rp ").replace(",00", "")
    }

    fun formatRupiah(amount: Long): String {
        return formatRupiah(amount.toDouble())
    }
}
