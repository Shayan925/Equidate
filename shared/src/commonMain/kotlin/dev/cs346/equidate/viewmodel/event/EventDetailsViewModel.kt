package dev.cs346.equidate.viewmodel.event

import dev.cs346.equidate.model.EventType
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.viewmodel.BaseViewModel
import kotlinx.coroutines.launch

class EventDetailsViewModel(
    val event: Event,
    private val eventsRepository: EventsRepository,
): BaseViewModel() {
    sealed class Action {
        data object DeleteEvent: Action()
    }

    fun onAction(action: Action) {
        when (action) {
            is Action.DeleteEvent -> {
                if (event.eventType == EventType.Personal) {
                    scope.launch {
                        eventsRepository.deleteEvent(event)
                    }
                }
            }
        }
    }
}
