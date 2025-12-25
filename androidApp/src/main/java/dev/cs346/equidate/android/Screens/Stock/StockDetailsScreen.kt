package dev.cs346.equidate.android.Screens.Stock

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cs346.equidate.android.Screens.Components.BadgeItem
import dev.cs346.equidate.android.Screens.Event.EventListItem
import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.viewmodel.stock.StockDetailsViewModel
import dev.cs346.equidate.android.Screens.Event.AddEventSheet
import androidx.compose.material3.ModalBottomSheet
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StockDetailsScreen(
    stock: Stock,
    onClose: () -> Unit = {},
    onEventSelected: (Event) -> Unit = {}
) {
    val viewModel: StockDetailsViewModel = koinInject(parameters = { parametersOf(stock) })
    val events by viewModel.events.collectAsStateWithLifecycle(emptyList())
    val isWatchlist by viewModel.isWatchlist.collectAsStateWithLifecycle(false)

    var showMenu by remember { mutableStateOf(false) }
    var descriptionExpanded by rememberSaveable { mutableStateOf(false) }
    var showAddEvent by remember { mutableStateOf(false) }

    val priceColor = priceChangeColor(stock.changePercentage ?: 0.0)
    val metaItems = listOfNotNull(stock.industry, stock.exchange, stock.sector, stock.country)
        .filter { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StockLogo(
                stock = stock,
                modifier = Modifier.size(56.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stock.ticker,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stock.labelName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(imageVector = Icons.Filled.MoreVert, contentDescription = "Stock actions")
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    if (isWatchlist) {
                        DropdownMenuItem(
                            text = { Text("New event") },
                            onClick = {
                                showMenu = false
                                showAddEvent = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remove from watchlist") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                viewModel.onAction(StockDetailsViewModel.Action.RemoveFromWatchlist)
                                showMenu = false
                                onClose()
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Add to watchlist") },
                            onClick = {
                                viewModel.onAction(StockDetailsViewModel.Action.AddToWatchlist)
                                showMenu = false
                            }
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = priceColor.copy(alpha = 0.1f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stock.labelPrice,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = priceColor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stock.labelChange,
                        style = MaterialTheme.typography.bodyMedium,
                        color = priceColor
                    )
                    Text(
                        text = stock.labelChangePercentage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = priceColor
                    )
                }
            }
        }

        if (metaItems.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                metaItems.forEach { item ->
                    BadgeItem(
                        text = item,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        if (stock.labelDescription.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Text(
                    text = stock.labelDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (descriptionExpanded) Int.MAX_VALUE else 6
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (descriptionExpanded) "Show less" else "Read more",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { descriptionExpanded = !descriptionExpanded }
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

        Column(
            modifier = Modifier.padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Events",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (events.isEmpty()) {
                Text(
                    text = "No upcoming events for this stock.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    events.forEach { event ->
                        EventListItem(
                            event = event,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onEventSelected(event) }
                        )
                    }
                }
            }
        }
    }

    if (isWatchlist && showAddEvent) {
        ModalBottomSheet(
            onDismissRequest = { showAddEvent = false }
        ) {
            AddEventSheet(
                initialDate = Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date,
                initialStock = stock,
                onDismiss = { showAddEvent = false }
            )
        }
    }
}
