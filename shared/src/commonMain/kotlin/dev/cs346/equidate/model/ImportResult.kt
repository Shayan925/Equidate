package dev.cs346.equidate.model

data class ImportResult(
    val success: Boolean,
    val message: String,
    val importedCount: Int,
    val failedTickers: List<String>
)
