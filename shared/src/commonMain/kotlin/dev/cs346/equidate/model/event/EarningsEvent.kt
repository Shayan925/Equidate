package dev.cs346.equidate.model.event

import dev.cs346.equidate.model.EventType
import dev.cs346.equidate.util.formatShort2
import dev.cs346.equidate.util.toTwoDecimalString
import dev.cs346.equidate.util.serializer.NullableLocalDateFromStringSerializer
import dev.cs346.equidate.util.toAbbreviatedString
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
@SerialName("earnings")
data class EarningsEvent(
    @SerialName("symbol")
    override val ticker: String,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    override val date: LocalDate?,
    @Transient
    override val eventType: EventType = EventType.Company,
    val epsActual: Double? = null,
    val epsEstimated: Double? = null,
    val revenueActual: Long? = null,
    val revenueEstimated: Long? = null,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    val lastUpdated: LocalDate? = null
) : Event() {
    val formattedLastUpdated: String get() = lastUpdated?.formatShort2() ?: "Unknown"

    override val labelTitle: String get() {
        return when {
            epsActual != null && epsEstimated != null ->
                "$ticker Earnings – EPS ${epsActual.toTwoDecimalString()} (est ${epsEstimated.toTwoDecimalString()})"
            epsActual != null ->
                "$ticker Earnings – EPS ${epsActual.toTwoDecimalString()}"
            epsEstimated != null ->
                "$ticker Earnings – EPS est ${epsEstimated.toTwoDecimalString()}"
            else ->
                "$ticker Earnings"
        }
    }

    override val labelDescription: String
        get() {
            val epsPart = when {
                epsActual != null && epsEstimated != null ->
                    "Reported EPS: $${epsActual.toTwoDecimalString()} (Est: $${epsEstimated.toTwoDecimalString()})"
                epsActual != null ->
                    "Reported EPS: $${epsActual.toTwoDecimalString()}"
                epsEstimated != null ->
                    "Expected EPS: ~$${epsEstimated.toTwoDecimalString()}"
                else ->
                    "Earnings per share (EPS) data not available"
            }

            val revenuePart = when {
                revenueActual != null && revenueEstimated != null ->
                    "Revenue: $${revenueActual.toAbbreviatedString()} (Est: $${revenueEstimated.toAbbreviatedString()})"
                revenueActual != null ->
                    "Revenue: $${revenueActual.toAbbreviatedString()}"
                revenueEstimated != null ->
                    "Estimated Revenue: ~$${revenueEstimated.toAbbreviatedString()}"
                else -> null
            }

            val updatePart = "Last updated: $formattedLastUpdated"

            return buildString {
                appendLine("$ticker released its earnings on $formattedDate ($relativeDate).")
                appendLine()
                appendLine("• $epsPart")
                revenuePart?.let { appendLine("• $it") }
                appendLine("• $updatePart")
                appendLine()
                appendLine(
                    "Earnings announcements are key indicators of a company’s financial health. " +
                            "They provide insights into profitability, growth, and management performance. " +
                            "Strong results often increase investor confidence, while weaker reports can " +
                            "lead to short-term volatility in the stock price."
                )
            }
        }

    override fun idSeed(): String = buildString {
        append("type=${eventType.name}")
        append("|ticker=$ticker")
        append("|date=${date?.toString().orEmpty()}")
        append("|lastUpdated=${lastUpdated?.toString().orEmpty()}")
        append("|epsActual=${epsActual?.toString().orEmpty()}")
        append("|epsEstimated=${epsEstimated?.toString().orEmpty()}")
        append("|revActual=${revenueActual?.toString().orEmpty()}")
        append("|revEstimated=${revenueEstimated?.toString().orEmpty()}")
    }
}