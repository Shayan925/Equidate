package dev.cs346.equidate.util.serializer

import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.datetime.LocalDate

object NullableLocalDateFromStringSerializer : KSerializer<LocalDate?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("NullableLocalDate", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): LocalDate? {
        val raw = decoder.decodeString()
        if (raw.isBlank()) return null
        return LocalDate.parse(raw) // ISO-8601 expected by FMP
    }
    override fun serialize(encoder: Encoder, value: LocalDate?) {
        if (value == null) encoder.encodeString("") else encoder.encodeString(value.toString())
    }
}