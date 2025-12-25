package dev.cs346.equidate.viewmodel.event

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.model.event.PersonalEvent
import dev.cs346.equidate.manager.NotificationsManager
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.model.ImportResult
import dev.cs346.equidate.repository.WatchlistRepository
import dev.cs346.equidate.service.AddEventDto
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

@OptIn(ExperimentalCoroutinesApi::class)
class AddEventViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addEventActionAddsEventAndSchedulesNotification() = runTest {
        val date = LocalDate(2025, 5, 10)
        val storedEvent = PersonalEvent(
            ticker = "TSLA",
            date = date,
            personalTitle = "Stored",
            notes = "Stored notes",
            persistedId = "event-123"
        )
        val eventsRepository = RecordingEventsRepository(storedEvent)
        val notificationsManager = RecordingNotificationsManager()
        val viewModel = AddEventViewModel(
            eventsRepository = eventsRepository,
            watchlistRepository = FakeWatchlistRepository(),
            notificationsManager = notificationsManager
        )

        val action = AddEventViewModel.Action.AddEvent(
            title = "Board Meeting",
            stock = Stock(ticker = "TSLA"),
            date = date,
            notes = "Prepare slides"
        )

        viewModel.onAction(action)
        dispatcher.scheduler.advanceUntilIdle()

        val expectedDto = AddEventDto(
            ticker = action.stock.ticker,
            date = action.date,
            personalTitle = action.title,
            notes = action.notes
        )
        assertEquals(listOf(expectedDto), eventsRepository.addedDtos)

        val scheduled = notificationsManager.scheduledCalls.single()
        assertEquals(storedEvent.id, scheduled.id)
        assertEquals(storedEvent.labelTitle, scheduled.title)
        assertEquals(storedEvent.labelDescription, scheduled.body)

        val expectedTrigger = action.date
            .atTime(6, 0)
            .toInstant(TimeZone.currentSystemDefault())
            .toEpochMilliseconds()
        assertEquals(expectedTrigger, scheduled.triggerAtMillis)
    }
}

private class RecordingEventsRepository(
    private val eventToReturn: Event
) : EventsRepository {
    val addedDtos = mutableListOf<AddEventDto>()
    override val events: StateFlow<List<Event>> = MutableStateFlow(emptyList())

    override fun clear() = error("Not used")
    override fun getEvents(): List<Event> = emptyList()
    override fun getEvents(date: LocalDate): List<Event> = emptyList()
    override fun getEvents(ticker: String): List<Event> = emptyList()
    override suspend fun fetchEvents(): List<Event> = emptyList()
    override suspend fun fetchEvents(ticker: String): List<Event> = emptyList()

    override suspend fun addEvent(dto: AddEventDto): Event {
        addedDtos += dto
        return eventToReturn
    }

    override suspend fun deleteEvent(event: Event) = error("Not used")
    override suspend fun deleteEvents(ticker: String) = error("Not used")
}

private class FakeWatchlistRepository(
    initialStocks: List<Stock> = emptyList()
) : WatchlistRepository {
    private val _watchlist = MutableStateFlow(initialStocks)
    override val watchlist: StateFlow<List<Stock>> = _watchlist.asStateFlow()

    override fun clear() { _watchlist.value = emptyList() }
    override suspend fun fetchWatchlist(): List<Stock> = _watchlist.value
    override suspend fun addToWatchlist(ticker: String) { }
    override suspend fun deleteFromWatchlist(ticker: String) {
        _watchlist.value = _watchlist.value.filterNot { it.ticker == ticker }
    }
    override suspend fun importFromCsv(csvContent: String): ImportResult = error("Not used")
}

private class RecordingNotificationsManager : NotificationsManager {
    data class ScheduledCall(
        val id: String,
        val title: String,
        val body: String,
        val triggerAtMillis: Long,
    )

    val scheduledCalls = mutableListOf<ScheduledCall>()

    override fun requestAuthorization() {}

    override fun schedulePushNotification(
        id: String,
        title: String,
        body: String,
        triggerAtMillis: Long
    ) {
        scheduledCalls += ScheduledCall(id, title, body, triggerAtMillis)
    }

    override fun unschedulePushNotification(id: String) {}
    override fun _debugSchedulePushNotification(id: String, title: String, body: String) {}
}
