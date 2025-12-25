package dev.cs346.equidate.model.event

import dev.cs346.equidate.model.EventType
import dev.cs346.equidate.util.serializer.NullableLocalDateFromStringSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
@SerialName("stock_split")
data class StockSplitEvent(
    @SerialName("symbol")
    override val ticker: String,
    @Serializable(with = NullableLocalDateFromStringSerializer::class)
    override val date: LocalDate?,
    @Transient
    override val eventType: EventType = EventType.Company,
    val numerator: Int,
    val denominator: Int
) : Event() {
    override val labelTitle: String get() =
        "$ticker Stock Split – ${numerator}-for-${denominator}"

    override val labelDescription: String
        get() = buildString {
            appendLine("$ticker announced a $numerator-for-$denominator stock split scheduled for $formattedDate ($relativeDate).")
            appendLine()
            appendLine("• **Split Ratio:** $numerator-for-$denominator")
            appendLine("• **Record Date:** $formattedDate")
            appendLine()
            appendLine(
                "This means that for every $denominator share${if (denominator > 1) "s" else ""} owned before the split, " +
                        "investors will receive $numerator ${if (numerator > 1) "shares" else "share"} after the split."
            )
            appendLine()
            appendLine(
                "Stock splits do not change the total value of an investor’s holdings but increase the number of shares " +
                        "while proportionally reducing the share price. Companies often conduct splits to make their stock more " +
                        "affordable and improve liquidity among a broader range of investors."
            )
        }

    override fun idSeed(): String = buildString {
        append("type=${eventType.name}")
        append("|ticker=$ticker")
        append("|date=${date?.toString().orEmpty()}")
        append("|numerator=$numerator")
        append("|denominator=$denominator")
    }
}