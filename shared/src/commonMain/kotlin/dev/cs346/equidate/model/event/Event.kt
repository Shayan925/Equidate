package dev.cs346.equidate.model.event

import dev.cs346.equidate.model.EventType
import dev.cs346.equidate.util.formatShort2
import dev.cs346.equidate.util.relativeTo
import dev.cs346.equidate.util.serializer.NullableLocalDateFromStringSerializer
import dev.cs346.equidate.util.fnv1a64
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class Event {
    @SerialName("symbol")
    abstract val ticker: String
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    abstract val date: LocalDate?
    abstract val eventType: EventType

    // Use persisted id from DB if available, otherwise stableId
    open val persistedId: String? = null
    open val id: String get() = persistedId ?: stableId()

    open val labelTitle: String get() = "$ticker event"
    open val labelDescription: String get() = ""
    open val formattedDate: String get() = date?.formatShort2() ?: "-"
    open val relativeDate: String get() = date?.relativeTo() ?: "-"

    protected open fun idSeed(): String = listOf(
        "type=${eventType.name}",
        "ticker=$ticker",
        "date=${date?.toString().orEmpty()}"
    ).joinToString("|")

    protected fun stableId(): String = fnv1a64(idSeed()).toString(16)
}
