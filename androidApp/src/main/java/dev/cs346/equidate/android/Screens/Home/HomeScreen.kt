package dev.cs346.equidate.android.Screens.Home

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cs346.equidate.android.Screens.Event.EventDetailsScreen
import dev.cs346.equidate.android.Screens.Event.EventListItem
import dev.cs346.equidate.android.Screens.Stock.StockDetailsScreen
import dev.cs346.equidate.android.Screens.Stock.StockListItem
import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.viewmodel.HomeViewModel
import org.koin.compose.koinInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@SuppressLint("NewApi")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinInject(),
    padding: PaddingValues,
) {
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle(emptyList())
    val events by viewModel.events.collectAsStateWithLifecycle(emptyList())

    var selectedStock by remember { mutableStateOf<Stock?>(null) }
    var selectedEvent by remember { mutableStateOf<Event?>(null) }
    val stockSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val eventSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.onAction(HomeViewModel.Action.Refresh)
    }

    val formattedDate = remember {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
        today.format(fmt)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp)
    ) {
        item {
            HomeHeader(
                title = "Equidate",
                subtitle = formattedDate,
                onRefresh = { viewModel.onAction(HomeViewModel.Action.Refresh) }
            )
        }

        item {
            WatchlistSection(
                stocks = watchlist,
                onStockClick = { selectedStock = it }
            )
        }

        item {
            UpcomingEventsSection(
                events = events,
                onEventClick = { selectedEvent = it }
            )
        }
    }

    selectedStock?.let { stock ->
        ModalBottomSheet(
            onDismissRequest = { selectedStock = null },
            sheetState = stockSheetState
        ) {
            StockDetailsScreen(
                stock = stock,
                onClose = { selectedStock = null },
                onEventSelected = { event -> selectedEvent = event }
            )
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
}

@Composable
private fun HomeHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(onClick = onRefresh) {
            Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Refresh")
        }
    }
}

@Composable
private fun WatchlistSection(
    stocks: List<Stock>,
    onStockClick: (Stock) -> Unit,
    modifier: Modifier = Modifier
) {
    HomeSection(
        title = "Watchlist",
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            stocks.forEach { stock ->
                StockListItem(
                    stock = stock,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onStockClick(stock) }
                )
            }
        }
    }
}

@Composable
private fun UpcomingEventsSection(
    events: List<Event>,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    HomeSection(
        title = "Upcoming Events",
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            events.forEach { event ->
                EventListItem(
                    event = event,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onEventClick(event) }
                )
            }
        }
    }
}

@Composable
private fun HomeSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        content()
    }
}
