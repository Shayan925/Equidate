package dev.cs346.equidate.repository

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.StockSearchResult
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.service.AddEventDto
import dev.cs346.equidate.service.WatchlistService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class WatchlistRepositoryTest {
    @Test
    fun fetchWatchlistNormalizesTickersAndPopulatesState() = runTest {
        val stocksRepository = FakeStocksRepository().apply {
            stockResponses["AAPL"] = Stock("AAPL")
            stockResponses["MSFT"] = Stock("MSFT")
        }
        val eventsRepository = RecordingEventsRepository()
        val watchlistService = FakeWatchlistService(fetchPayload = listOf(" msft ", "AAPL", "MSFT"))
        val repository = WatchlistRepository.Impl(stocksRepository, eventsRepository, watchlistService)

        val result = repository.fetchWatchlist()

        assertEquals(listOf("AAPL", "MSFT"), result.map { it.ticker })
        assertEquals(result, repository.watchlist.value)
        assertEquals(listOf("AAPL", "MSFT"), stocksRepository.getOrFetchCalls)
    }

    @Test
    fun addToWatchlistAvoidsDuplicatesAndTriggersEventFetch() = runTest {
        val stocksRepository = FakeStocksRepository().apply {
            stockResponses["TSLA"] = Stock("TSLA")
        }
        val eventsRepository = RecordingEventsRepository()
        val watchlistService = FakeWatchlistService()
        val repository = WatchlistRepository.Impl(stocksRepository, eventsRepository, watchlistService)

        repository.addToWatchlist("tsla")
        repository.addToWatchlist(" TSLA ") // should be ignored because already added

        assertEquals(listOf("TSLA"), repository.watchlist.value.map { it.ticker })
        assertEquals(listOf("TSLA"), watchlistService.addCalls)
        assertEquals(listOf("TSLA"), eventsRepository.fetchTickerRequests)
        assertEquals(listOf("TSLA"), stocksRepository.getOrFetchCalls)
    }

    @Test
    fun deleteFromWatchlistUpdatesStateAndCascadesDeletes() = runTest {
        val stocksRepository = FakeStocksRepository().apply {
            stockResponses["TSLA"] = Stock("TSLA")
        }
        val eventsRepository = RecordingEventsRepository()
        val watchlistService = FakeWatchlistService()
        val repository = WatchlistRepository.Impl(stocksRepository, eventsRepository, watchlistService)

        repository.addToWatchlist("TSLA")
        repository.deleteFromWatchlist("tsla")

        assertTrue(repository.watchlist.value.isEmpty())
        assertEquals(listOf("TSLA"), watchlistService.deleteCalls)
        assertEquals(listOf("TSLA"), eventsRepository.deleteTickerRequests)
    }

    @Test
    fun importFromCsvReturnsErrorWhenEmpty() = runTest {
        val repository = WatchlistRepository.Impl(
            stocksRepository = FakeStocksRepository(),
            eventsRepository = RecordingEventsRepository(),
            watchlistService = FakeWatchlistService()
        )

        val result = repository.importFromCsv("")

        assertEquals(false, result.success)
        assertEquals(0, result.importedCount)
        assertTrue(result.failedTickers.isEmpty())
        assertTrue(repository.watchlist.value.isEmpty())
    }

    @Test
    fun importFromCsvAddsTickersFetchesStocksAndEvents() = runTest {
        val stocksRepository = FakeStocksRepository().apply {
            stockResponses["AAPL"] = Stock("AAPL")
            stockResponses["MSFT"] = Stock("MSFT")
        }
        val eventsRepository = RecordingEventsRepository()
        val watchlistService = FakeWatchlistService()
        val repository = WatchlistRepository.Impl(stocksRepository, eventsRepository, watchlistService)

        val result = repository.importFromCsv(" aapl,msft , aapl ")

        assertEquals(true, result.success)
        assertEquals(2, result.importedCount)
        assertEquals(listOf("AAPL", "MSFT"), repository.watchlist.value.map { it.ticker })
        assertEquals(listOf("AAPL", "MSFT"), watchlistService.addCalls)
        assertEquals(listOf("AAPL", "MSFT"), eventsRepository.fetchTickerRequests)
    }
}

private class FakeStocksRepository : StocksRepository {
    private val _stocks = MutableStateFlow<Map<String, Stock>>(emptyMap())
    override val stocks: StateFlow<Map<String, Stock>> = _stocks.asStateFlow()
    val stockResponses = mutableMapOf<String, Stock>()
    val getOrFetchCalls = mutableListOf<String>()

    override suspend fun getOrFetchCompany(ticker: String): Stock {
        val key = ticker.trim().uppercase()
        getOrFetchCalls += key
        val stock = stockResponses[key] ?: error("Missing stock for $key")
        _stocks.value = _stocks.value + (key to stock)
        return stock
    }

    override suspend fun searchCompany(query: String): List<StockSearchResult> = emptyList()

    override fun clear() {
        _stocks.value = emptyMap()
    }
}

private class RecordingEventsRepository : EventsRepository {
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    override val events: StateFlow<List<Event>> = _events.asStateFlow()

    val fetchTickerRequests = mutableListOf<String>()
    val deleteTickerRequests = mutableListOf<String>()

    override fun clear() { _events.value = emptyList() }
    override fun getEvents(): List<Event> = _events.value
    override fun getEvents(date: LocalDate): List<Event> = _events.value.filter { it.date == date }
    override fun getEvents(ticker: String): List<Event> = _events.value.filter { it.ticker == ticker }
    override suspend fun fetchEvents(): List<Event> = emptyList()
    override suspend fun fetchEvents(ticker: String): List<Event> {
        fetchTickerRequests += ticker
        return emptyList()
    }
    override suspend fun addEvent(dto: AddEventDto) = error("Not implemented for test")
    override suspend fun deleteEvent(event: Event) { }
    override suspend fun deleteEvents(ticker: String) { deleteTickerRequests += ticker }
}

private class FakeWatchlistService(
    private val fetchPayload: List<String> = emptyList()
) : WatchlistService {
    val addCalls = mutableListOf<String>()
    val deleteCalls = mutableListOf<String>()
    val bulkAddCalls = mutableListOf<List<String>>()
    private val storedTickers = fetchPayload.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.toMutableSet()

    override suspend fun fetchWatchlist(): List<String> = storedTickers.toList()

    override suspend fun addToWatchlist(ticker: String) {
        addCalls += ticker
        storedTickers += ticker.uppercase()
    }

    override suspend fun deleteFromWatchlist(ticker: String) {
        deleteCalls += ticker
        storedTickers -= ticker.uppercase()
    }

    override suspend fun bulkAddToWatchlist(tickers: List<String>) {
        bulkAddCalls += tickers
        storedTickers += tickers.map { it.trim().uppercase() }
    }
}
