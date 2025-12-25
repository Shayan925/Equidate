package dev.cs346.equidate.repository

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.StockSearchResult
import dev.cs346.equidate.service.FMPService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface StocksRepository {
    val stocks: StateFlow<Map<String, Stock>>

    fun clear()

    suspend fun getOrFetchCompany(ticker: String): Stock
    suspend fun searchCompany(query: String): List<StockSearchResult>

    class Impl(
        private val fmpService: FMPService
    ): StocksRepository {
        private val _stocks = MutableStateFlow<Map<String, Stock>>(emptyMap())
        override val stocks: StateFlow<Map<String, Stock>> get() = _stocks.asStateFlow()

        override suspend fun getOrFetchCompany(ticker: String): Stock {
            val key = ticker.trim().uppercase()
            stocks.value[key]?.let { return it }
            val stock = fmpService.fetchCompany(key)
            _stocks.update { it + (key to stock) }
            return stock
        }

        override suspend fun searchCompany(query: String): List<StockSearchResult> {
            val q = query.trim()
            if (q.isEmpty()) return emptyList()

            val qUpper = q.uppercase()
            val likelySymbol = isLikelySymbol(q)

            // Collect results from both endpoints, deduplicating by ticker
            val resultsByTicker = mutableMapOf<String, StockSearchResult>()
            
            fun addResults(results: List<StockSearchResult>) {
                results.forEach { result ->
                    val tickerUpper = result.ticker.uppercase()
                    // Keep first occurrence (or prioritize ones with more complete data)
                    if (!resultsByTicker.containsKey(tickerUpper)) {
                        resultsByTicker[tickerUpper] = result
                    } else {
                        // If we have a result with more complete data, prefer it
                        val existing = resultsByTicker[tickerUpper]!!
                        if (result.name != null && existing.name == null) {
                            resultsByTicker[tickerUpper] = result
                        }
                    }
                }
            }
            
            if (likelySymbol) {
                // For symbol searches, prioritize symbol search but also try name search
                val symbolHits = runCatching { fmpService.searchSymbol(qUpper) }.getOrElse { emptyList() }
                addResults(symbolHits)
                // Also try name search to get more comprehensive results
                val nameHits = runCatching { fmpService.searchName(q) }.getOrElse { emptyList() }
                addResults(nameHits)
            } else {
                // For name searches, try name first then symbol
                val nameHits = runCatching { fmpService.searchName(q) }.getOrElse { emptyList() }
                addResults(nameHits)
                val symbolHits = runCatching { fmpService.searchSymbol(qUpper) }.getOrElse { emptyList() }
                addResults(symbolHits)
            }

            val allResults = resultsByTicker.values.toList()

            // Sort results by relevance: exact match > starts with > contains > alphabetical
            return allResults.sortedWith(compareBy(
                // Exact ticker match (case-insensitive) comes first
                { result -> if (result.ticker.uppercase() == qUpper) 0 else 1 },
                // Tickers that start with the query come next
                { result -> if (result.ticker.uppercase().startsWith(qUpper)) 0 else 1 },
                // Prefer shorter tickers (more likely to be what user wants)
                { result -> result.ticker.length },
                // Alphabetical order as tiebreaker
                { result -> result.ticker.uppercase() }
            ))
        }

        override fun clear() {
            _stocks.update { emptyMap() }
        }

        private fun isLikelySymbol(raw: String): Boolean {
            val s = raw.trim()
            // Symbols are typically short and have no spaces
            if (s.isEmpty() || s.contains(' ')) return false
            if (s.length > 8) return false // generous cap to allow suffixes

            // Allow letters, digits, dots, dashes, colons (exchange separators)
            val allowed = s.all { it.isLetterOrDigit() || it == '.' || it == '-' || it == ':' }
            if (!allowed) return false

            // Short alphanumeric strings without spaces are likely ticker symbols
            // (regardless of case - users often type tickers in lowercase)
            // If it's very short (<= 5 chars) and all letters/digits, it's likely a symbol
            if (s.length <= 5 && s.all { it.isLetterOrDigit() }) return true

            // For longer strings, prefer if mostly uppercase (traditional ticker format)
            // but also accept if it looks like a ticker (all caps or all lowercase short strings)
            val letters = s.count { it.isLetter() }
            if (letters == 0) return true // All digits, likely a symbol
            
            val uppers = s.count { it.isUpperCase() }
            val lowers = s.count { it.isLowerCase() }
            // If mostly one case (80%+), consider it a symbol
            val upperRatioOk = uppers * 1.0 / letters >= 0.8
            val lowerRatioOk = lowers * 1.0 / letters >= 0.8
            
            return upperRatioOk || lowerRatioOk
        }
    }
}