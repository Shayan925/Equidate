package dev.cs346.equidate.viewmodel

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.repository.WatchlistRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val eventsRepository: EventsRepository,
    private val watchlistRepository: WatchlistRepository
) : BaseViewModel() {
    sealed class Action {
        data class RemoveFromWatchlist(val stock: Stock) : Action()
        data object Refresh : Action()
    }

    private val _name: String = "HomeViewModel"

    val watchlist: StateFlow<List<Stock>> = watchlistRepository.watchlist
    val events: StateFlow<List<Event>> = eventsRepository.events

    fun onAction(action: Action) {
        when (action) {
            is Action.Refresh -> {
                scope.launch {
                    supervisorScope {
                        val eventsDef = async {
                            runCatching { eventsRepository.fetchEvents() }
                                .onFailure { println("$_name.Refresh events error: ${it.message}") }
                        }
                        val watchlistDef = async {
                            runCatching { watchlistRepository.fetchWatchlist() }
                                .onFailure { println("$_name.Refresh watchlist error: ${it.message}") }
                        }
                        awaitAll(eventsDef, watchlistDef)
                    }
                }
            }
            is Action.RemoveFromWatchlist -> {
                scope.launch {
                    watchlistRepository.deleteFromWatchlist(action.stock.ticker)
                }
            }
        }
    }
}