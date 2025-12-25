package dev.cs346.equidate.viewmodel

import dev.cs346.equidate.model.ImportResult
import dev.cs346.equidate.repository.WatchlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val watchlistRepository: WatchlistRepository
) : BaseViewModel() {
    sealed class Action {
        data class ImportCSV(val content: String): Action()
        data object ClearImport: Action()
    }

    private val _isImporting = MutableStateFlow(false)
    val isImporting = _isImporting.asStateFlow()

    private val _importResult = MutableStateFlow<ImportResult?>(null)
    val importResult = _importResult.asStateFlow()

    fun onAction(action: Action) {
        when (action) {
            is Action.ImportCSV -> {
                importFromCsv(action.content)
            }
            is Action.ClearImport -> {
                _importResult.value = null
            }
        }
    }

    private fun importFromCsv(csvContent: String) {
        scope.launch {
            _isImporting.value = true
            _importResult.value = null
            try {
                val result = watchlistRepository.importFromCsv(csvContent)
                _importResult.value = result
            } catch (e: Throwable) {
                _importResult.value = ImportResult(
                    success = false,
                    message = "Error importing CSV: ${e.message ?: "Unknown error"}",
                    importedCount = 0,
                    failedTickers = emptyList()
                )
            } finally {
                _isImporting.value = false
            }
        }
    }
}

