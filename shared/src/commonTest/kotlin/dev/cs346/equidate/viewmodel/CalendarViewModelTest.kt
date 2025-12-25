package dev.cs346.equidate.viewmodel

import app.cash.turbine.test
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.model.event.PersonalEvent
import dev.cs346.equidate.repository.EventsRepository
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
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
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
    fun eventsFlowFiltersBySelectedDate() = runTest {
        val repository = CalendarEventsRepository()
        val viewModel = CalendarViewModel(repository)
        val today = viewModel.selectedDate.value
        val tomorrow = today.plus(DatePeriod(days = 1))
        val todayEvent = personalEvent("AAA", today, id = "today")
        val tomorrowEvent = personalEvent("BBB", tomorrow, id = "tomorrow")

        viewModel.events.test {
            assertEquals(emptyList<Event>(), awaitItem())

            repository.emit(listOf(todayEvent, tomorrowEvent))
            assertEquals(listOf(todayEvent), awaitItem())

            viewModel.onAction(CalendarViewModel.Action.SelectDate(tomorrow))
            assertEquals(listOf(tomorrowEvent), awaitItem())
        }
    }
}

private class CalendarEventsRepository : EventsRepository {
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    override val events: StateFlow<List<Event>> = _events.asStateFlow()

    fun emit(events: List<Event>) { _events.value = events }

    override fun clear() { _events.value = emptyList() }
    override fun getEvents(): List<Event> = _events.value
    override fun getEvents(date: LocalDate): List<Event> = _events.value.filter { it.date == date }
    override fun getEvents(ticker: String): List<Event> = _events.value.filter { it.ticker == ticker }
    override suspend fun fetchEvents(): List<Event> = _events.value
    override suspend fun fetchEvents(ticker: String): List<Event> = _events.value.filter { it.ticker == ticker }
    override suspend fun addEvent(dto: AddEventDto): Event = error("Not used")
    override suspend fun deleteEvent(event: Event) {}
    override suspend fun deleteEvents(ticker: String) {}
}

private fun personalEvent(ticker: String, date: LocalDate, id: String): PersonalEvent =
    PersonalEvent(
        ticker = ticker,
        date = date,
        personalTitle = "$ticker event",
        notes = "notes",
        persistedId = id
    )
