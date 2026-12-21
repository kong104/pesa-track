package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US)
    private val wholeFormat = DecimalFormat("#,##0", symbols)
    private val decimalFormat = DecimalFormat("#,##0.00", symbols)

    fun formatKsh(amount: Double, includeSign: Boolean = false): String {
        val absVal = abs(amount)
        val hasCents = abs(absVal - absVal.toLong()) > 0.004
        val numberStr = if (hasCents) decimalFormat.format(absVal) else wholeFormat.format(absVal)
        val prefix = when {
            includeSign && amount > 0.004 -> "+KSh "
            amount < -0.004 -> "-KSh "
            else -> "KSh "
        }
        return "$prefix$numberStr"
    }

    fun formatPlainKsh(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < -0.004) "-" else ""
        return "${sign}KSh ${decimalFormat.format(absVal)}"
    }

    fun formatCompact(amount: Double): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1_000_000 -> "${DecimalFormat("0.#", symbols).format(absVal / 1_000_000)}M"
            absVal >= 1_000 -> "${DecimalFormat("0.#", symbols).format(absVal / 1_000)}k"
            absVal == 0.0 -> "0"
            else -> wholeFormat.format(absVal)
        }
    }
}
