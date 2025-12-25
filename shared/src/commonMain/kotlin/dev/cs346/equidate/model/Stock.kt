package dev.cs346.equidate.model

import dev.cs346.equidate.util.toTwoDecimalString
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Stock(
    @SerialName("symbol")
    val ticker: String,
    val price: Double? = null,
    val marketCap: Double? = null,
    val change: Double? = null,
    val changePercentage: Double? = null,
    val volume: Double? = null,
    val averageVolume: Double? = null,
    val companyName: String? = null,
    val currency: String? = null,
    val exchange: String? = null,
    val industry: String? = null,
    val description: String? = null,
    val sector: String? = null,
    val country: String? = null,
    @SerialName("image")
    val imageUrl: String? = null
) {
    val labelName: String = companyName ?: ticker
    val labelDescription: String = description ?: "No description"
    val labelCurrency: String = currency ?: ""

    val labelPrice: String = "$labelCurrency ${price?.toTwoDecimalString() ?: "-"}"

    val labelChange: String
        get() = change?.let { "$labelCurrency ${it.toTwoDecimalString()}" } ?: "-"

    val labelChangePercentage: String
        get() = changePercentage?.let { pct ->
            val sign = if (pct > 0) "+" else ""
            "$sign${pct.toTwoDecimalString()}%"
        } ?: "-"

    val priceDirection: PriceDirection
        get() = when {
            changePercentage == null -> PriceDirection.Neutral
            changePercentage > 0 -> PriceDirection.Up
            changePercentage < 0 -> PriceDirection.Down
            else -> PriceDirection.Neutral
        }
}
