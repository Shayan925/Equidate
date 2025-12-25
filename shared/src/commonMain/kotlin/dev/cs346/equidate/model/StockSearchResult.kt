package dev.cs346.equidate.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StockSearchResult(
    @SerialName("symbol")
    val ticker: String,
    val name: String? = null,
    val currency: String? = null,
    val exchangeFullName: String? = null,
    val exchange: String? = null,
) {
    companion object {
        val popularStocks = listOf(
            StockSearchResult(
                ticker = "AAPL",
                name = "Apple Inc.",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "MSFT",
                name = "Microsoft Corporation",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "GOOGL",
                name = "Alphabet Inc. Class A",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "AMZN",
                name = "Amazon.com, Inc.",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "META",
                name = "Meta Platforms, Inc.",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "TSLA",
                name = "Tesla, Inc.",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "NVDA",
                name = "NVIDIA Corporation",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "NFLX",
                name = "Netflix, Inc.",
                currency = "USD",
                exchangeFullName = "NASDAQ Global Select",
                exchange = "NASDAQ"
            ),
            StockSearchResult(
                ticker = "JPM",
                name = "JPMorgan Chase & Co.",
                currency = "USD",
                exchangeFullName = "New York Stock Exchange",
                exchange = "NYSE"
            ),
            StockSearchResult(
                ticker = "V",
                name = "Visa Inc.",
                currency = "USD",
                exchangeFullName = "New York Stock Exchange",
                exchange = "NYSE"
            )
        )
    }
}

