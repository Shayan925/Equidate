package dev.cs346.equidate.model.event

import dev.cs346.equidate.model.EventType
import dev.cs346.equidate.util.serializer.NullableLocalDateFromStringSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class PersonalEvent(
    @SerialName("symbol")
    override val ticker: String,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    override val date: LocalDate?,
    @Transient
    override val eventType: EventType = EventType.Personal,
    val personalTitle: String,
    val notes: String,
    @SerialName("id")
    override val persistedId: String? = null,
) : Event() {
    override val labelTitle: String = personalTitle

    override val labelDescription: String = notes

    override fun idSeed(): String = listOf(
        "type=${eventType.name}",
        "ticker=$ticker",
        "date=${date?.toString().orEmpty()}",
        "title=$personalTitle"
    ).joinToString("|")
}
