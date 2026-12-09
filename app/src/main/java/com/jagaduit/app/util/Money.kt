package com.jagaduit.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Money {

    private val symbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val formatter = DecimalFormat("#,###", symbols)

    /** 15000 -> "Rp15.000" */
    fun format(amount: Long): String = "Rp" + formatter.format(amount)

    /** "15.000" -> 15000. Null jika tidak ada angka. */
    fun parseRupiah(text: String): Long? {
        val digits = text.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return digits.toLongOrNull()
    }
}
