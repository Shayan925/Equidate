package dev.cs346.equidate.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class StockTest {
    @Test
    fun derivesLabelsAndFormattingFromProvidedFields() {
        val stock = Stock(
            ticker = "AAPL",
            price = 150.1234,
            change = -1.234,
            changePercentage = -0.82,
            companyName = "Apple Inc.",
            currency = "USD",
            description = "Tech giant"
        )

        assertEquals("Apple Inc.", stock.labelName)
        assertEquals("Tech giant", stock.labelDescription)
        assertEquals("USD", stock.labelCurrency)
        assertEquals("USD 150.12", stock.labelPrice)
        assertEquals("USD -1.23", stock.labelChange)
        assertEquals("-0.82%", stock.labelChangePercentage)
        assertSame(PriceDirection.Down, stock.priceDirection)
    }

    @Test
    fun fallsBackToTickerAndDefaultsWhenFieldsMissing() {
        val stock = Stock(ticker = "MSFT")
        assertEquals("MSFT", stock.labelName)
        assertEquals("No description", stock.labelDescription)
        assertEquals("", stock.labelCurrency)
        assertEquals(" -", stock.labelPrice)
        assertEquals("-", stock.labelChange)
        assertEquals("-", stock.labelChangePercentage)
        assertSame(PriceDirection.Neutral, stock.priceDirection)
    }
}
