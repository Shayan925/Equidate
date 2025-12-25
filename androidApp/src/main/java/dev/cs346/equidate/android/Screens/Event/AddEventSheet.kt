package dev.cs346.equidate.android.Screens.Event

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.viewmodel.event.AddEventViewModel
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventSheet(
    initialDate: LocalDate,
    initialStock: Stock? = null,
    onDismiss: () -> Unit,
    viewModel: AddEventViewModel = koinInject()
) {
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle(emptyList())
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }

    var title by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var selectedStock by remember { mutableStateOf(initialStock) }
    var selectedDate by remember { mutableStateOf(initialDate) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.toEpochMillis()
    )
    val datePickerSelection = datePickerState.selectedDateMillis

    LaunchedEffect(selectedDate) {
        val millis = selectedDate.toEpochMillis()
        if (datePickerState.selectedDateMillis != millis) {
            datePickerState.setSelection(millis)
        }
    }

    LaunchedEffect(datePickerSelection) {
        val millis = datePickerSelection ?: return@LaunchedEffect
        val newDate = millis.toUtcLocalDate()
        if (newDate != selectedDate) {
            selectedDate = newDate
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(watchlist) {
        val current = selectedStock ?: return@LaunchedEffect
        if (watchlist.isNotEmpty() && watchlist.none { it.ticker == current.ticker }) {
            selectedStock = null
        }
    }

    val isValid = selectedStock != null &&
        title.trim().isNotEmpty() &&
        notes.trim().isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(vertical = 32.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SheetHeader(
            onCancel = onDismiss,
            onAdd = {
                val chosen = selectedStock ?: return@SheetHeader
                viewModel.onAction(
                    AddEventViewModel.Action.AddEvent(
                        title = title.trim(),
                        stock = chosen,
                        date = selectedDate,
                        notes = notes.trim()
                    )
                )
                onDismiss()
                title = ""
                notes = ""
                selectedStock = initialStock
                selectedDate = initialDate
            },
            isAddEnabled = isValid,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            SectionLabel(text = "Title")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                placeholder = { Text(text = "Enter a title") },
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            SectionLabel(text = "Stock")
            StockPicker(
                watchlist = watchlist,
                selectedStock = selectedStock,
                onStockSelected = { selectedStock = it }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(
                text = "Date",
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DatePicker(
                    state = datePickerState,
                    modifier = Modifier
                        .scale(0.92f)
                        .padding(horizontal = 4.dp),
                    showModeToggle = false
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            SectionLabel(text = "Notes")
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = "Add a few details...") },
                minLines = 3,
                maxLines = 8
            )
        }
    }
}

@Composable
private fun SheetHeader(
    onCancel: () -> Unit,
    onAdd: () -> Unit,
    isAddEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onCancel) {
            Text(text = "Cancel")
        }
        Text(
            text = "New Personal Event",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        TextButton(
            onClick = onAdd,
            enabled = isAddEnabled
        ) {
            Text(text = "Add")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockPicker(
    watchlist: List<Stock>,
    selectedStock: Stock?,
    onStockSelected: (Stock?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedStock?.ticker ?: "None",
            onValueChange = {},
            readOnly = true,
            label = { Text("Pick a stock") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("None") },
                onClick = {
                    onStockSelected(null)
                    expanded = false
                }
            )
            if (watchlist.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Your watchlist is empty") },
                    enabled = false,
                    onClick = {}
                )
            } else {
                watchlist.forEach { stock ->
                    DropdownMenuItem(
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stock.ticker,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stock.labelName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        onClick = {
                            onStockSelected(stock)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun LocalDate.toEpochMillis(): Long =
    this.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

private fun Long.toUtcLocalDate(): LocalDate =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
