package dev.cs346.equidate.repository

import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.manager.NotificationsManager
import dev.cs346.equidate.service.AddEventDto
import dev.cs346.equidate.service.EventsService
import dev.cs346.equidate.service.FMPService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.*

interface EventsRepository {
    val events: StateFlow<List<Event>>

    fun clear()
    fun getEvents(): List<Event>
    fun getEvents(date: LocalDate): List<Event>
    fun getEvents(ticker: String): List<Event>
    suspend fun fetchEvents(): List<Event>                // personal events
    suspend fun fetchEvents(ticker: String): List<Event>  // company events
    suspend fun addEvent(dto: AddEventDto): Event
    suspend fun deleteEvent(event: Event)
    suspend fun deleteEvents(ticker: String)

    class Impl(
        private val eventsService: EventsService,
        private val fmpService: FMPService,
        private val notificationsManager: NotificationsManager,
    ) : EventsRepository {
        private val _name: String = "EventsRepository"

        private val _events = MutableStateFlow<List<Event>>(emptyList())
        override val events: StateFlow<List<Event>> = _events.asStateFlow()

        private val eventComparator = compareBy<Event> { it.date }
            .thenByDescending { it.ticker }
            .thenByDescending { it.eventType.name }

        private fun today(): LocalDate =
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

        private fun Iterable<Event>.filterUpcoming(from: LocalDate = today()): List<Event> =
            this.filter { event -> event.date?.let { it >= from } == true }

        /** Upsert by Event.id, keep only upcoming, then sort. */
        private fun mergeById(current: List<Event>, incoming: List<Event>): List<Event> {
            val today = today()
            val map = current.associateBy { it.id }.toMutableMap()
            for (event in incoming) {
                // only upsert upcoming events
                if (event.date?.let { d -> d >= today } == true) {
                    map[event.id] = event
                }
            }
            return map.values.filterUpcoming(today).sortedWith(eventComparator)
        }

        override fun getEvents(): List<Event> =
            events.value.filterUpcoming()

        override fun getEvents(date: LocalDate): List<Event> =
            events.value.filterUpcoming().filter { it.date == date }

        override fun getEvents(ticker: String): List<Event> =
            events.value.filterUpcoming().filter { it.ticker == ticker }

        override suspend fun fetchEvents(): List<Event> {
            val incoming = eventsService.fetchEvents()
            _events.update { cur -> mergeById(cur, incoming) }
            return incoming.filterUpcoming().sortedWith(eventComparator)
        }

        override suspend fun fetchEvents(ticker: String): List<Event> {
            val incoming = fmpService.fetchEvents(ticker)
            _events.update { cur -> mergeById(cur, incoming) }
            return incoming.filterUpcoming().sortedWith(eventComparator)
        }

        override suspend fun addEvent(dto: AddEventDto): Event {
            val inserted = eventsService.addEvent(dto)
            _events.update { cur -> mergeById(cur, listOf(inserted)) }
            return inserted
        }

        override suspend fun deleteEvent(event: Event) {
            _events.update { cur -> cur.filterNot { it.id == event.id } }
            eventsService.deleteEvent(event)
            notificationsManager.unschedulePushNotification(event.id)
        }

        override suspend fun deleteEvents(ticker: String) {
            val toDelete = events.value.filter { it.ticker == ticker }
            _events.update { cur -> cur.filterNot { it.ticker == ticker} }
            eventsService.deleteEvents(ticker)
            toDelete.forEach { notificationsManager.unschedulePushNotification(it.id) }
        }

        override fun clear() {
            _events.value = emptyList()
        }
    }
}