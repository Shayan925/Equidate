package dev.cs346.equidate.util

import kotlin.test.Test
import kotlin.test.assertEquals

class IdUtilTest {
    @Test
    fun fnv1a64ProducesStableHash() {
        val expected = 0x045887761ea12553uL
        assertEquals(expected, fnv1a64("equidate"))
        assertEquals(expected, fnv1a64("equidate")) // determinism
    }
}
