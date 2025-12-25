package dev.cs346.equidate.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.datetime.minus

class DateUtilTest {
    private val reference = LocalDate(2024, 1, 10)

    @Test
    fun formattersHandleNullsAndProduceExpectedLabels() {
        val formatted = LocalDate(2025, 11, 5).formatShort2()
        assertEquals("Nov 5, 2025", formatted)
        assertEquals("-", null.formatShort())
    }

    @Test
    fun relativeToProvidesDayWeekMonthYearBuckets() {
        assertEquals("Today", reference.relativeTo(reference))
        assertEquals("Tomorrow", reference.plusDays(1).relativeTo(reference))
        assertEquals("Yesterday", reference.minusDays(1).relativeTo(reference))
        assertEquals("In 3 days", reference.plusDays(3).relativeTo(reference))
        assertEquals("4 days ago", reference.minusDays(4).relativeTo(reference))
        assertEquals("In 2 weeks", reference.plusDays(14).relativeTo(reference))
        assertEquals("3 weeks ago", reference.minusDays(21).relativeTo(reference))
        assertEquals("In 5 months", reference.plusMonths(5).relativeTo(reference))
        assertEquals("2 years ago", reference.minusYears(2).relativeTo(reference))
    }
}

private fun LocalDate.plusDays(days: Int): LocalDate = this.plus(kotlinx.datetime.DatePeriod(days = days))
private fun LocalDate.minusDays(days: Int): LocalDate = this.minus(kotlinx.datetime.DatePeriod(days = days))
private fun LocalDate.plusMonths(months: Int): LocalDate = this.plus(kotlinx.datetime.DatePeriod(months = months))
private fun LocalDate.minusYears(years: Int): LocalDate = this.minus(kotlinx.datetime.DatePeriod(years = years))
