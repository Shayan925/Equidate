package dev.cs346.equidate.repository

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.StockSearchResult
import dev.cs346.equidate.model.event.DividendEvent
import dev.cs346.equidate.model.event.EarningsEvent
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.model.event.StockSplitEvent
import dev.cs346.equidate.service.FMPService
import kotlin.collections.orEmpty
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class StocksRepositoryTest {
    @Test
    fun getOrFetchCompanyCachesResults() = runTest {
        val service = FakeSearchFMPService()
        val apple = Stock(ticker = "AAPL", companyName = "Apple")
        service.companyResponses["AAPL"] = apple
        val repository = StocksRepository.Impl(service)

        val first = repository.getOrFetchCompany("aapl")
        val second = repository.getOrFetchCompany("AAPL")

        assertSame(apple, first)
        assertSame(first, second)
        assertEquals(listOf("AAPL"), service.fetchCompanyCalls)
        assertEquals(mapOf("AAPL" to apple), repository.stocks.value)
    }

    @Test
    fun searchCompanyMergesResultsAndSortsByRelevance() = runTest {
        val service = FakeSearchFMPService()
        // Symbol call returns placeholder data with missing name
        service.symbolSearchResponses["AAPL"] = listOf(
            StockSearchResult(ticker = "AAPL"),
            StockSearchResult(ticker = "AAP")
        )
        // Name call returns richer data including duplicate AAPL entry that should replace earlier one
        service.nameSearchResponses["AAPL"] = listOf(
            StockSearchResult(ticker = "AAPL", name = "Apple Inc."),
            StockSearchResult(ticker = "AAPL.Q", name = "Apple Sub Share")
        )
        val repository = StocksRepository.Impl(service)

        val results = repository.searchCompany("AAPL")

        assertEquals(
            listOf(
                StockSearchResult(ticker = "AAPL", name = "Apple Inc."),
                StockSearchResult(ticker = "AAPL.Q", name = "Apple Sub Share"),
                StockSearchResult(ticker = "AAP"),
            ),
            results
        )
        assertEquals(listOf("symbol:AAPL", "name:AAPL"), service.callLog)
    }

    @Test
    fun searchCompanyPrefersNameSearchForNonSymbolQueriesAndHandlesEmptyInput() = runTest {
        val service = FakeSearchFMPService()
        service.nameSearchResponses["apple inc"] = listOf(
            StockSearchResult(ticker = "AAPL", name = "Apple Inc."),
            StockSearchResult(ticker = "AAP", name = "Advance Auto Parts")
        )
        val repository = StocksRepository.Impl(service)

        val nonSymbolResults = repository.searchCompany("apple inc")
        assertEquals(2, nonSymbolResults.size)
        assertEquals(listOf("name:apple inc", "symbol:APPLE INC"), service.callLog)

        val emptyResults = repository.searchCompany("   ")
        assertTrue(emptyResults.isEmpty())
    }
}

private class FakeSearchFMPService : FMPService {
    val companyResponses = mutableMapOf<String, Stock>()
    val fetchCompanyCalls = mutableListOf<String>()
    val symbolSearchResponses = mutableMapOf<String, List<StockSearchResult>>()
    val nameSearchResponses = mutableMapOf<String, List<StockSearchResult>>()
    val callLog = mutableListOf<String>()

    override suspend fun fetchCompany(ticker: String): Stock {
        fetchCompanyCalls += ticker
        return companyResponses[ticker] ?: error("No company for $ticker")
    }

    override suspend fun searchSymbol(query: String): List<StockSearchResult> {
        callLog += "symbol:$query"
        return symbolSearchResponses[query].orEmpty()
    }

    override suspend fun searchName(query: String): List<StockSearchResult> {
        callLog += "name:$query"
        return nameSearchResponses[query].orEmpty()
    }

    override suspend fun fetchEvents(ticker: String): List<Event> = emptyList()
    override suspend fun fetchDividends(ticker: String): List<DividendEvent> = emptyList()
    override suspend fun fetchEarnings(ticker: String): List<EarningsEvent> = emptyList()
    override suspend fun fetchStockSplits(ticker: String): List<StockSplitEvent> = emptyList()
}
