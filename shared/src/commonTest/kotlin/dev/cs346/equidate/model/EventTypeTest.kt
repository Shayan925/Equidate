package dev.cs346.equidate.model

import kotlin.test.Test
import kotlin.test.assertEquals

class EventTypeTest {
    @Test
    fun titlesMatchExpectedLabels() {
        assertEquals("Company", EventType.Company.title)
        assertEquals("Personal", EventType.Personal.title)
    }
}
