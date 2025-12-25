package dev.cs346.equidate.util

import kotlin.math.round
import kotlin.math.abs

/** KMP-safe function to format a Double with exactly two decimals. */
fun Double.toTwoDecimalString(): String {
    val cents = round(this * 100).toLong()
    val negative = cents < 0
    val absCents = abs(cents)
    val whole = absCents / 100
    val frac = (absCents % 100).toInt()
    val prefix = if (negative && (whole > 0 || frac > 0)) "-" else ""
    return "$prefix$whole.${frac.toString().padStart(2, '0')}"
}

/** Formats a Double or Long into a short human-readable unit (e.g., 1.2K, 5.6M, 3B). */
fun Double.toAbbreviatedString(): String {
    val absValue = abs(this)
    val suffix: String
    val divisor: Double

    when {
        absValue >= 1_000_000_000_000.0 -> { suffix = "T"; divisor = 1_000_000_000_000.0 }
        absValue >= 1_000_000_000.0 -> { suffix = "B"; divisor = 1_000_000_000.0 }
        absValue >= 1_000_000.0 -> { suffix = "M"; divisor = 1_000_000.0 }
        absValue >= 1_000.0 -> { suffix = "K"; divisor = 1_000.0 }
        else -> return this.toTwoDecimalString()
    }

    val scaled = this / divisor
    val rounded = (round(scaled * 10) / 10) // 1 decimal place max
    return "${rounded.toTwoDecimalString().trimEnd('0').trimEnd('.')} $suffix"
}

/** Overload for Long toAbbreviatedString(). */
fun Long.toAbbreviatedString(): String = this.toDouble().toAbbreviatedString()
