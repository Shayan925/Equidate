package dev.cs346.equidate.model.event

import dev.cs346.equidate.model.EventType
import dev.cs346.equidate.util.formatShort2
import dev.cs346.equidate.util.relativeTo
import dev.cs346.equidate.util.serializer.NullableLocalDateFromStringSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.math.round

@Serializable
@SerialName("dividend")
data class DividendEvent(
    @SerialName("symbol")
    override val ticker: String,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    override val date: LocalDate?,
    @Transient
    override val eventType: EventType = EventType.Company,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    val recordDate: LocalDate? = null,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    val paymentDate: LocalDate? = null,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    val declarationDate: LocalDate? = null,
    val adjDividend: Double? = null,
    val dividend: Double? = null,
    @SerialName("yield")
    val yieldPercent: Double? = null,
    val frequency: String? = null
) : Event() {
    override val labelTitle: String get() {
        val amount = dividend?.let {
            val rounded = round(it * 100) / 100
            "$ticker Dividend – $$rounded per share"
        } ?: "$ticker Dividend"
        return amount
    }

    override val labelDescription: String
        get() {
            val exDate = date?.formatShort2()
            val relative = date?.relativeTo()
            val record = recordDate?.formatShort2()
            val pay = paymentDate?.formatShort2()
            val declare = declarationDate?.formatShort2()

            val amount = dividend?.let { "$${(round(it * 100) / 100)}" }
            val yieldText = yieldPercent?.let { " (${round(it * 1000) / 10}% yield)" } ?: ""
            val freq = frequency?.let { "The company pays dividends on a $it basis." } ?: ""

            return buildString {
                appendLine("$ticker announced a dividend${amount?.let { " of $it per share$yieldText" } ?: ""}.")
                appendLine()
                appendLine("• Declaration date: ${declare ?: exDate ?: "-"}")
                appendLine("• Ex-dividend date: ${exDate ?: "-"} (${relative ?: "-"})")
                record?.let { appendLine("• Record date: $it") }
                pay?.let { appendLine("• Payment date: $it") }
                appendLine()
                appendLine(freq)
                appendLine()
                append("Dividends are a portion of a company’s profits returned to shareholders. ")
                append("Regular dividends are often viewed as a sign of financial stability and management confidence in future earnings.")
            }
        }

    override val formattedDate: String get() = paymentDate?.formatShort2() ?: date?.formatShort2() ?: "-"

    override val relativeDate: String get() = paymentDate?.relativeTo() ?: date?.relativeTo() ?: "-"

    override fun idSeed(): String = buildString {
        append("type=${eventType.name}")
        append("|ticker=$ticker")
        append("|exDate=${date?.toString().orEmpty()}")
        append("|recordDate=${recordDate?.toString().orEmpty()}")
        append("|paymentDate=${paymentDate?.toString().orEmpty()}")
        append("|declarationDate=${declarationDate?.toString().orEmpty()}")
        append("|dividend=${dividend?.toString().orEmpty()}")
        append("|adjDividend=${adjDividend?.toString().orEmpty()}")
        append("|yield=${yieldPercent?.toString().orEmpty()}")
        append("|frequency=${frequency.orEmpty()}")
    }
}
