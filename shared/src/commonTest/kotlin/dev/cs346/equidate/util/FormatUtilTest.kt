package dev.cs346.equidate.util

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatUtilTest {
    @Test
    fun toTwoDecimalStringRoundsHalfUpAndPads() {
        assertEquals("1.23", 1.226.toTwoDecimalString())
        assertEquals("-4.57", (-4.567).toTwoDecimalString())
        assertEquals("0.00", 0.0.toTwoDecimalString())
    }

    @Test
    fun toAbbreviatedStringUsesUnitsForLargeNumbers() {
        assertEquals("999.99", 999.99.toAbbreviatedString())
        assertEquals("1 K", 1000.0.toAbbreviatedString())
        assertEquals("2.5 M", 2_500_000.0.toAbbreviatedString())
        assertEquals("3 B", 3_000_000_000.0.toAbbreviatedString())
        assertEquals("4.7 T", 4_700_000_000_000.0.toAbbreviatedString())
        assertEquals("-1.2 K", (-1200.0).toAbbreviatedString())
    }

    @Test
    fun longOverloadDelegatesToDoubleImplementation() {
        assertEquals("1.5 K", 1500L.toAbbreviatedString())
    }
}
