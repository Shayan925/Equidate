package dev.cs346.equidate.viewmodel.stock

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.repository.WatchlistRepository
import dev.cs346.equidate.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StockDetailsViewModel(
    val stock: Stock,
    private val watchlistRepository: WatchlistRepository,
    private val eventsRepository: EventsRepository,
) : BaseViewModel() {
    sealed class Action {
        data object AddToWatchlist: Action()
        data object RemoveFromWatchlist: Action()
    }

    fun onAction(action: Action) {
        when (action) {
            is Action.AddToWatchlist -> {
                scope.launch {
                    watchlistRepository.addToWatchlist(stock.ticker)
                }
            }
            is Action.RemoveFromWatchlist -> {
                scope.launch {
                    watchlistRepository.deleteFromWatchlist(stock.ticker)
                }
            }
        }
    }

    val isWatchlist: StateFlow<Boolean> =
        watchlistRepository.watchlist
            .map { it.any { s -> s.ticker == stock.ticker } }
            .stateIn(
                scope = scope,
                started = SharingStarted.WhileSubscribed(),
                initialValue = watchlistRepository.watchlist.value
                    .any { s -> s.ticker == stock.ticker }
    )

    val events: StateFlow<List<Event>> =
        eventsRepository.events
            .map { it.filter { s -> s.ticker == stock.ticker } }
            .stateIn(
                scope = scope,
                started = SharingStarted.WhileSubscribed(),
                initialValue = eventsRepository.getEvents(stock.ticker)
            )

}