package dev.cs346.equidate.util.serializer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json

class NullableLocalDateFromStringSerializerTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun serializeWritesIsoStringAndBlankOnNull() {
        val encoded = json.encodeToString(NullableLocalDateFromStringSerializer, LocalDate(2024, 6, 1))
        assertEquals("\"2024-06-01\"", encoded)
        val encodedNull = json.encodeToString(NullableLocalDateFromStringSerializer, null)
        assertEquals("\"\"", encodedNull)
    }

    @Test
    fun deserializeHandlesBlankStringsAsNull() {
        val decoded = json.decodeFromString(NullableLocalDateFromStringSerializer, "\"2024-07-04\"")
        assertEquals(LocalDate(2024, 7, 4), decoded)
        val decodedNull = json.decodeFromString(NullableLocalDateFromStringSerializer, "\"\"")
        assertEquals(null, decodedNull)
    }
}
