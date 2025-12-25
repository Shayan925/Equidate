package dev.cs346.equidate.util

import kotlinx.datetime.*
import kotlin.math.abs

private val MONTH_ABBR = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

/** Converts an Instant → LocalDate in the system’s current timezone. */
fun Instant.toLocalDateInSystemZone(): LocalDate {
    val tz = TimeZone.currentSystemDefault()
    return this.toLocalDateTime(tz).date
}

/** Converts a LocalDate into a readable format like “Nov 10, 2025”. */
fun LocalDate.formatShort2(): String =
    "${MONTH_ABBR[this.monthNumber - 1]} ${this.dayOfMonth}, ${this.year}"

fun LocalDate?.formatShort(): String =
    this?.let { it.formatShort2() } ?: "-"

/** Returns a relative label like “Today”, “Tomorrow”, or “3 days ago”. */
fun LocalDate.relativeTo(
    today: LocalDate = Clock.System.now().toLocalDateInSystemZone()
): String {
    val days = today.daysUntil(this) // positive if in the future
    return when {
        days == 0 -> "Today"
        days == 1 -> "Tomorrow"
        days == -1 -> "Yesterday"
        abs(days) < 7 -> if (days > 0) "In $days days" else "${-days} days ago"
        else -> {
            val weeks = days / 7
            if (abs(weeks) < 8) {
                if (weeks > 0) "In $weeks week${if (weeks == 1) "" else "s"}"
                else "${-weeks} week${if (weeks == -1) "" else "s"} ago"
            } else {
                val months = today.until(this, DateTimeUnit.MONTH)
                if (abs(months) < 18) {
                    if (months > 0) "In $months month${if (months == 1) "" else "s"}"
                    else "${-months} month${if (months == -1) "" else "s"} ago"
                } else {
                    val years = today.until(this, DateTimeUnit.YEAR)
                    if (years > 0) "In $years year${if (years == 1) "" else "s"}"
                    else "${-years} year${if (years == -1) "" else "s"} ago"
                }
            }
        }
    }
}