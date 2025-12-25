package dev.cs346.equidate.repository

import dev.cs346.equidate.model.ImportResult
import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.service.WatchlistService
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.supervisorScope

interface WatchlistRepository {
    val watchlist: StateFlow<List<Stock>>

    fun clear()

    suspend fun fetchWatchlist(): List<Stock>
    suspend fun addToWatchlist(ticker: String)
    suspend fun deleteFromWatchlist(ticker: String)
    suspend fun importFromCsv(csvContent: String): ImportResult

    class Impl(
        private val stocksRepository: StocksRepository,
        private val eventsRepository: EventsRepository,
        private val watchlistService: WatchlistService,
    ) : WatchlistRepository {
        private val _name: String = "WatchlistRepository"

        private val _watchlist = MutableStateFlow<List<Stock>>(emptyList())
        override val watchlist: StateFlow<List<Stock>> = _watchlist.asStateFlow()

        override suspend fun fetchWatchlist(): List<Stock> = supervisorScope {
            val tickers = watchlistService
                .fetchWatchlist()
                .map(::normalize)
                .distinct()
                .sorted()

            val results = tickers
                .map { t -> async { runCatching { stocksRepository.getOrFetchCompany(t) } } }
                .awaitAll()

            val stocks = results.mapNotNull { it.getOrNull() }.sortedBy { it.ticker }

            _watchlist.value = stocks
            return@supervisorScope stocks
        }

        override suspend fun addToWatchlist(ticker: String) {
            val key = normalize(ticker)
            if (watchlist.value.any { it.ticker == key }) return
            watchlistService.addToWatchlist(key)
            val stock = stocksRepository.getOrFetchCompany(key)
            val merged = watchlist.value + stock
            val updated = merged
                .distinctBy { it.ticker }
                .sortedBy { it.ticker }
            _watchlist.update { updated }
            // After adding to watchlist, automatically add the new events for that ticker
            eventsRepository.fetchEvents(key)
        }

        override suspend fun deleteFromWatchlist(ticker: String) {
            val key = normalize(ticker)
            watchlistService.deleteFromWatchlist(key)
            _watchlist.update { it.filterNot { s -> s.ticker == key } }
            // After deleting from watchlist, cascade the delete for events
            eventsRepository.deleteEvents(key)
        }

        override suspend fun importFromCsv(csvContent: String): ImportResult = supervisorScope {
            try {
                val lines = csvContent.lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                
                if (lines.isEmpty()) {
                    return@supervisorScope ImportResult(
                        success = false,
                        message = "CSV file is empty",
                        importedCount = 0,
                        failedTickers = emptyList()
                    )
                }

                // Extract tickers from CSV
                // Format: Single line with comma-separated tickers
                // Example: AAPL,MSFT,GOOGL,AMZN,TSLA
                val tickers = mutableSetOf<String>()

                val allContent = lines.joinToString(",")
                val parts = allContent.split(",").map { it.trim() }
                
                parts.forEach { part ->
                    val ticker = normalize(part)
                    if (ticker.isNotEmpty()) {
                        tickers.add(ticker)
                    }
                }

                if (tickers.isEmpty()) {
                    return@supervisorScope ImportResult(
                        success = false,
                        message = "No valid tickers found in CSV file",
                        importedCount = 0,
                        failedTickers = emptyList()
                    )
                }

                // Bulk add to watchlist service first (this adds to database)
                println("$_name.importFromCsv: Bulk adding ${tickers.size} tickers to database")
                tickers.forEach { ticker ->
                    try {
                        watchlistService.addToWatchlist(ticker)
                    } catch (e: Throwable) {
                        println("$_name.importFromCsv: Failed to add $ticker to database: ${e.message}")
                        // Continue with other tickers
                    }
                }
                println("$_name.importFromCsv: Completed adding tickers to database")

                // Fetch stocks for all tickers sequentially with delays to avoid rate limiting
                val successfulStocks = mutableListOf<Stock>()
                val failedTickers = mutableListOf<String>()
                
                tickers.forEachIndexed { index, ticker ->
                    try {
                        val stock = stocksRepository.getOrFetchCompany(ticker)
                        successfulStocks.add(stock)
                    } catch (e: Throwable) {
                        println("$_name.importFromCsv: Failed to fetch $ticker: ${e.message}")
                        failedTickers.add(ticker)
                    }
                }

                // Update watchlist
                val existingTickers = watchlist.value.map { it.ticker }.toSet()
                val newStocks = successfulStocks.filter { it.ticker !in existingTickers }
                val merged = (watchlist.value + newStocks)
                    .distinctBy { it.ticker }
                    .sortedBy { it.ticker }
                _watchlist.update { merged }

                // Fetch events for new tickers sequentially with delays
                newStocks.forEachIndexed { index, stock ->
                    try {
                        eventsRepository.fetchEvents(stock.ticker)
                    } catch (e: Throwable) {
                        println("$_name.importFromCsv: Failed to fetch events for ${stock.ticker}: ${e.message}")
                    }
                }

                // Refresh watchlist from database to ensure all tickers are included
                // This ensures that even if stock fetching failed for some, they're still in the DB
                try {
                    println("$_name.importFromCsv: Refreshing watchlist from database")
                    fetchWatchlist()
                    println("$_name.importFromCsv: Watchlist refreshed, current count: ${watchlist.value.size}")
                } catch (e: Throwable) {
                    println("$_name.importFromCsv: Failed to refresh watchlist: ${e.message}")
                }

                val message = if (failedTickers.isEmpty()) {
                    "Successfully imported ${successfulStocks.size} ticker(s)"
                } else {
                    "Imported ${successfulStocks.size} ticker(s), ${failedTickers.size} failed"
                }

                return@supervisorScope ImportResult(
                    success = successfulStocks.isNotEmpty(),
                    message = message,
                    importedCount = successfulStocks.size,
                    failedTickers = failedTickers
                )
            } catch (e: Throwable) {
                println("$_name.importFromCsv error: ${e.message}")
                return@supervisorScope ImportResult(
                    success = false,
                    message = "Error importing CSV: ${e.message}",
                    importedCount = 0,
                    failedTickers = emptyList()
                )
            }
        }

        override fun clear() {
            _watchlist.value = emptyList()
        }

        private fun normalize(t: String) = t.trim().uppercase()
    }
}

