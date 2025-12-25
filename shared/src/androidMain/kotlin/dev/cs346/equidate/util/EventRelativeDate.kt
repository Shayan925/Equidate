package dev.cs346.equidate.util

import kotlin.math.absoluteValue
import kotlin.math.ceil

private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L

fun formatRelativeDay(targetMillis: Long): String {
    val now = System.currentTimeMillis()
    val diff = targetMillis - now
    val days = diff.toDouble() / MILLIS_PER_DAY
    return if (diff >= 0) {
        when {
            days < 1 -> "Today"
            days < 2 -> "Tomorrow"
            else -> "In ${ceil(days).toInt()} days"
        }
    } else {
        when {
            days.absoluteValue < 1 -> "Today"
            days.absoluteValue < 2 -> "Yesterday"
            else -> "${ceil(days.absoluteValue).toInt()} days ago"
        }
    }
}
