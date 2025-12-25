package dev.cs346.equidate.android.Screens.Calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cs346.equidate.android.Screens.Event.AddEventSheet
import dev.cs346.equidate.android.Screens.Event.EventDetailsScreen
import dev.cs346.equidate.android.Screens.Event.EventListItem
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.viewmodel.CalendarViewModel
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    padding: PaddingValues,
    viewModel: CalendarViewModel = koinInject()
) {
    val events by viewModel.events.collectAsStateWithLifecycle(emptyList())
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.toEpochMillis()
    )

    LaunchedEffect(selectedDate) {
        val millis = selectedDate.toEpochMillis()
        if (datePickerState.selectedDateMillis != millis) {
            datePickerState.setSelection(millis)
        }
    }

    LaunchedEffect(datePickerState.selectedDateMillis) {
        val millis = datePickerState.selectedDateMillis ?: return@LaunchedEffect
        val newDate = millis.toUtcLocalDate()
        if (newDate != selectedDate) {
            viewModel.onAction(CalendarViewModel.Action.SelectDate(newDate))
        }
    }

    var selectedEvent by remember { mutableStateOf<Event?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    val formattedDate = remember(selectedDate) { selectedDate.formatForDisplay() }

    val eventSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val addSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            DatePickerCard(datePickerState = datePickerState)
        }

        item {
            CalendarHeader(
                dateLabel = formattedDate,
                onAddClicked = { showAddSheet = true },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        if (events.isEmpty()) {
            item {
                CalendarEmptyState(
                    date = formattedDate,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else {
            items(events, key = { it.id }) { event ->
                EventListItem(
                    event = event,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    onClick = { selectedEvent = event }
                )
            }
        }
    }

    selectedEvent?.let { event ->
        LaunchedEffect(event) {
            eventSheetState.expand()
        }
        ModalBottomSheet(
            onDismissRequest = { selectedEvent = null },
            sheetState = eventSheetState
        ) {
            EventDetailsScreen(
                event = event,
                onClose = { selectedEvent = null }
            )
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = addSheetState
        ) {
            AddEventSheet(
                initialDate = selectedDate,
                onDismiss = { showAddSheet = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerCard(
    datePickerState: DatePickerState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DatePicker(
                state = datePickerState,
                modifier = Modifier
                    .scale(0.92f)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                showModeToggle = false
            )
        }
    }
}

@Composable
private fun CalendarHeader(
    dateLabel: String,
    onAddClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Selected date",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        IconButton(onClick = onAddClicked) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add personal event"
            )
        }
    }
    Divider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    )
}

@Composable
private fun CalendarEmptyState(
    date: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "No events",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun LocalDate.formatForDisplay(): String {
    val locale = Locale.getDefault()
    val monthName = month.name
        .lowercase(locale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    return "$monthName $dayOfMonth, $year"
}

private fun LocalDate.toEpochMillis(): Long =
    this.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

private fun Long.toUtcLocalDate(): LocalDate =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
