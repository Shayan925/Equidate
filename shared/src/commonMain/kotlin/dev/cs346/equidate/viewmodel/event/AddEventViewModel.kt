package dev.cs346.equidate.viewmodel.event

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.manager.NotificationsManager
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.repository.WatchlistRepository
import dev.cs346.equidate.service.AddEventDto
import dev.cs346.equidate.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

class AddEventViewModel(
    private val eventsRepository: EventsRepository,
    watchlistRepository: WatchlistRepository,
    private val notificationsManager: NotificationsManager,
): BaseViewModel() {
    sealed class Action {
        data class AddEvent(
            val title: String,
            val stock: Stock,
            val date: LocalDate,
            val notes: String
        ): Action()
    }

    val watchlist: StateFlow<List<Stock>> = watchlistRepository.watchlist

    fun onAction(action: Action) {
        when (action) {
            is Action.AddEvent -> {
                scope.launch {
                    val dto = AddEventDto(
                        ticker = action.stock.ticker,
                        date = action.date,
                        personalTitle = action.title,
                        notes = action.notes,
                    )
                    val event = eventsRepository.addEvent(dto)
                    notificationsManager.schedulePushNotification(
                        id = event.id,
                        title = event.labelTitle,
                        body = event.labelDescription,
                        triggerAtMillis = action.date
                            .atTime(6, 0)
                            .toInstant(TimeZone.currentSystemDefault())
                            .toEpochMilliseconds()
                    )
                }
            }
        }
    }
}
