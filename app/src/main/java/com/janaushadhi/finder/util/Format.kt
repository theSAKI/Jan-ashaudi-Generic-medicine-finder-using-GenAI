package com.janaushadhi.finder.util

import java.text.NumberFormat
import java.util.Locale

object Format {
    private val rupeeFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }

    fun rupees(amount: Double): String = "₹" + rupeeFormat.format(amount)

    fun percent(p: Int): String = "$p%"
}
