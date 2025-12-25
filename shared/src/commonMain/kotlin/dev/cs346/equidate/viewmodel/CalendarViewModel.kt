package dev.cs346.equidate.viewmodel

import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.repository.EventsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class CalendarViewModel(
    eventsRepository: EventsRepository
) : BaseViewModel() {
    sealed class Action {
        data class SelectDate(val date: LocalDate) : Action()
    }

    private fun today(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    private val _selectedDate = MutableStateFlow(today())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val events: StateFlow<List<Event>> =
        combine(
            eventsRepository.events,
            selectedDate
        ) { allEvents, day ->
            allEvents.filter { it.date == day }
        }
            .distinctUntilChanged()
            .stateIn(
                scope = scope,
                started = SharingStarted.WhileSubscribed(),
                initialValue = emptyList()
            )

    fun onAction(action: Action) {
        when (action) {
            is Action.SelectDate -> {
                _selectedDate.value = action.date
            }
        }
    }
}