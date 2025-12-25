package dev.cs346.equidate.service

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

interface WatchlistService {
    suspend fun fetchWatchlist(): List<String>
    suspend fun addToWatchlist(ticker: String)
    suspend fun deleteFromWatchlist(ticker: String)
    suspend fun bulkAddToWatchlist(tickers: List<String>)

    class Impl(
        private val supabaseClient: SupabaseClient
    ) : WatchlistService {
        private val _name = "WatchlistService"
        private val _table = "watchlist"

        override suspend fun fetchWatchlist(): List<String> = try {
            withContext(Dispatchers.IO) {
                supabaseClient
                    .from(_table)
                    .select()
                    .decodeList<FetchWatchlistDto>()
                    .map { it.ticker.uppercase() }
            }
        } catch (e: Throwable) {
            println("$_name.getWatchlist error: ${e.message}")
            throw e
        }

        override suspend fun addToWatchlist(ticker: String) {
            try {
                withContext(Dispatchers.IO) {
                    supabaseClient
                        .from(_table)
                        .upsert(
                            mapOf(
                                "ticker" to ticker.uppercase()
                            )
                        )
                }
            } catch (e: Throwable) {
                println("$_name.addToWatchlist error: ${e.message}")
                throw e
            }
        }

        override suspend fun deleteFromWatchlist(ticker: String) {
            try {
                withContext(Dispatchers.IO) {
                    supabaseClient
                        .from(_table)
                        .delete {
                            filter {
                                eq("ticker", ticker.uppercase())
                            }
                        }
                }
            } catch (e: Throwable) {
                println("$_name.deleteFromWatchlist error: ${e.message}")
                throw e
            }
        }

        override suspend fun bulkAddToWatchlist(tickers: List<String>) {
            // Use individual upserts instead of bulk to work with RLS policy
            // This ensures each insert goes through the same path as addToWatchlist
            val normalizedTickers = tickers.map { it.trim().uppercase() }.distinct()
            if (normalizedTickers.isEmpty()) {
                println("$_name.bulkAddToWatchlist: No tickers to add")
                return
            }
            
            println("$_name.bulkAddToWatchlist: Adding ${normalizedTickers.size} tickers: $normalizedTickers")
            
            normalizedTickers.forEach { ticker ->
                try {
                    // Use the same method as single add to ensure RLS policy works
                    addToWatchlist(ticker)
                } catch (e: Throwable) {
                    println("$_name.bulkAddToWatchlist: Failed to add $ticker: ${e.message}")
                    // Continue with other tickers even if one fails
                }
            }
            
            println("$_name.bulkAddToWatchlist: Completed adding tickers")
        }
    }
}

@Serializable
data class FetchWatchlistDto(
    val ticker: String
)
