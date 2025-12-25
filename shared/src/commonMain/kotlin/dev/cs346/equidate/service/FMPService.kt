package dev.cs346.equidate.service

import dev.cs346.equidate.FMPEnv
import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.StockSearchResult
import dev.cs346.equidate.model.event.DividendEvent
import dev.cs346.equidate.model.event.EarningsEvent
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.model.event.StockSplitEvent
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.URLBuilder
import io.ktor.http.appendPathSegments
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

// Docs: https://site.financialmodelingprep.com/developer/docs
interface FMPService {
    suspend fun fetchEvents(ticker: String): List<Event>
    suspend fun fetchDividends(ticker: String): List<DividendEvent>
    suspend fun fetchEarnings(ticker: String): List<EarningsEvent>
    suspend fun fetchStockSplits(ticker: String): List<StockSplitEvent>
    suspend fun fetchCompany(ticker: String): Stock
    suspend fun searchName(query: String): List<StockSearchResult>
    suspend fun searchSymbol(query: String): List<StockSearchResult>

    class Impl(
        private val httpClient: HttpClient
    ): FMPService {
        private fun endpointUrl(
            path: String,
            queryParams: Map<String, String>
        ): String = URLBuilder(FMPEnv.FMP_URL).apply {
            appendPathSegments("stable", path)
            parameters.append("apikey", FMPEnv.getFMPApiKey())
            for ((key, value) in queryParams) {
                parameters.append(key, value)
            }
        }.buildString()

        override suspend fun fetchDividends(ticker: String): List<DividendEvent> {
            val url = endpointUrl("dividends", mapOf("symbol" to ticker))
            return httpClient.get(url).body()
        }

        override suspend fun fetchEarnings(ticker: String): List<EarningsEvent> {
            val url = endpointUrl("earnings", mapOf("symbol" to ticker))
            return httpClient.get(url).body()
        }

        override suspend fun fetchStockSplits(ticker: String): List<StockSplitEvent> {
            val url = endpointUrl("splits", mapOf("symbol" to ticker))
            return httpClient.get(url).body()
        }

        override suspend fun fetchEvents(ticker: String): List<Event> = coroutineScope {
            val dividendsDef = async { fetchDividends(ticker) }
            val earningsDef = async { fetchEarnings(ticker) }
            val splitsDef = async { fetchStockSplits(ticker) }

            val dividends = dividendsDef.await()
            val earnings = earningsDef.await()
            val splits = splitsDef.await()

            buildList {
                addAll(dividends)
                addAll(earnings)
                addAll(splits)
            }.sortedWith(
                compareByDescending<Event> { it.date }
                    .thenByDescending { it.date }
            )
        }

        override suspend fun fetchCompany(ticker: String): Stock {
            val url = endpointUrl("profile", mapOf("symbol" to ticker))
            val companies: List<Stock> = httpClient.get(url).body()
            return companies.firstOrNull()
                ?: error("No company found for ticker $ticker")
        }

        override suspend fun searchName(query: String): List<StockSearchResult> {
            val url = endpointUrl("search-name", mapOf("query" to query))
            return httpClient.get(url).body()
        }

        override suspend fun searchSymbol(query: String): List<StockSearchResult> {
            val url = endpointUrl("search-symbol", mapOf("query" to query))
            return httpClient.get(url).body()
        }
    }
}