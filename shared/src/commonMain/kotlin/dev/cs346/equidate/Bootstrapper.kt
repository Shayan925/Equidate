package dev.cs346.equidate

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.repository.AuthRepository
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.repository.WatchlistRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class Bootstrapper(
    private val authRepository: AuthRepository,
    private val watchlistRepository: WatchlistRepository,
    private val eventsRepository: EventsRepository,
    scope: CoroutineScope
) {
    private val name = "AppBootstrapper"

    init {
        scope.launch {
            // kick once if already authed on startup
            if (authRepository.isLoggedIn()) {
                prefetchAll()
            }

            // react to changes after that
            authRepository.authState()
                .distinctUntilChanged()
                .collect { isAuthed ->
                    if (isAuthed) prefetchAll() else clearAll()
                }
        }
    }

    private suspend fun prefetchAll() = supervisorScope {
        // 1) fetch watchlist (returns List<Stock>)
        val watchlistDef = async {
            runCatching { watchlistRepository.fetchWatchlist() }
                .onFailure { println("$name: watchlist prefetch failed: ${it.message}") }
        }

        // 2) fetch personal events
        val personalEventsDef = async {
            runCatching { eventsRepository.fetchEvents() }
                .onFailure { println("$name: personal events prefetch failed: ${it.message}") }
        }

        // wait for 1 & 2 to complete (so we can read tickers)
        val (watchlistResult, _) = awaitAll(watchlistDef, personalEventsDef)

        // 3) prefetch company events per ticker (in parallel)
        val tickers: List<String> = (watchlistResult as Result<*>)
            .getOrNull()
            ?.let { it as List<Stock> }
            ?.map { it.ticker.trim().uppercase() }
            ?.distinct()
            ?: emptyList()

        if (tickers.isNotEmpty()) {
            val companyDefs = tickers.map { t ->
                async {
                    runCatching { eventsRepository.fetchEvents(t) }
                        .onFailure { println("$name: company events prefetch failed for $t: ${it.message}") }
                }
            }
            companyDefs.awaitAll()
        }
    }

    private fun clearAll() {
        watchlistRepository.clear()
        eventsRepository.clear()
    }
}