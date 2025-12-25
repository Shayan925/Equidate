package dev.cs346.equidate.viewmodel

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.StockSearchResult
import dev.cs346.equidate.repository.StocksRepository
import dev.cs346.equidate.repository.WatchlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchViewModel(
    private val watchlistRepository: WatchlistRepository,
    private val stocksRepository: StocksRepository
): BaseViewModel() {
    sealed class Action {
        data class AddToWatchlist(val ticker: String): Action()
        data class RemoveFromWatchlist(val stock: Stock): Action()
        data class Search(val query: String): Action()
        data object ClearSearch: Action()
    }

    val watchlist: StateFlow<List<Stock>> = watchlistRepository.watchlist

    // Set initial value here
    private val _searchResults = MutableStateFlow(StockSearchResult.popularStocks)
    val searchResults: StateFlow<List<StockSearchResult>> = _searchResults.asStateFlow()

    fun onAction(action: Action) {
        when (action) {
            is Action.AddToWatchlist -> {
                scope.launch {
                    watchlistRepository.addToWatchlist(action.ticker)
                }
            }

            is Action.RemoveFromWatchlist -> {
                scope.launch {
                    watchlistRepository.deleteFromWatchlist(action.stock.ticker)
                }
            }

            is Action.Search -> {
                scope.launch {
                    val results = stocksRepository.searchCompany(action.query)
                    withContext(Dispatchers.Main) {
                        _searchResults.update { results }
                    }
                }
            }

            is Action.ClearSearch -> {
                _searchResults.update { StockSearchResult.popularStocks }
            }
        }
    }


}
