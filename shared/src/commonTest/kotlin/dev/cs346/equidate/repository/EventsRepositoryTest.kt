package dev.cs346.equidate.repository

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.StockSearchResult
import dev.cs346.equidate.model.event.DividendEvent
import dev.cs346.equidate.model.event.EarningsEvent
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.model.event.PersonalEvent
import dev.cs346.equidate.model.event.StockSplitEvent
import dev.cs346.equidate.service.AddEventDto
import dev.cs346.equidate.service.EventsService
import dev.cs346.equidate.service.FMPService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class EventsRepositoryTest {
    @Test
    fun fetchEventsFiltersPastPersonalEventsAndSortsUpcomingOnes() = runTest {
        val today = currentDate()
        val past = personalEvent("PST", today.minusDays(1), id = "past")
        val later = personalEvent("AAA", today.plusDays(2), id = "later")
        val sameDateLowTicker = personalEvent("ABC", today.plusDays(1), id = "low")
        val sameDateHighTicker = personalEvent("ZZZ", today.plusDays(1), id = "high")

        val eventsService = FakeEventsService(
            fetchResult = listOf(past, later, sameDateLowTicker, sameDateHighTicker)
        )
        val repository = EventsRepository.Impl(eventsService, FakeFMPService(), FakeNotificationsManager())

        val result = repository.fetchEvents()

        val expected: List<Event> = listOf(sameDateHighTicker, sameDateLowTicker, later)
        assertEquals(expected, result)
        assertEquals(expected, repository.events.value)
        val expectedForDate: List<Event> = listOf(sameDateHighTicker, sameDateLowTicker)
        assertEquals(expectedForDate, repository.getEvents(sameDateLowTicker.date!!))
    }

    @Test
    fun fetchEventsUpsertsExistingEventsById() = runTest {
        val today = currentDate()
        val eventsService = FakeEventsService()
        val notificationsManager = FakeNotificationsManager()
        val repository = EventsRepository.Impl(eventsService, FakeFMPService(), notificationsManager)

        val dto = AddEventDto(ticker = "ABC", date = today.plusDays(5), personalTitle = "Initial", notes = "n1")
        val inserted = personalEvent(dto.ticker.uppercase(), dto.date, id = "persisted", title = dto.personalTitle, notes = dto.notes)
        eventsService.enqueueAddResponse(inserted)

        val stored = repository.addEvent(dto)

        assertEquals(inserted, stored)
        assertEquals(listOf<Event>(inserted), repository.events.value)

        val updated = inserted.copy(personalTitle = "Updated", notes = "n2")
        eventsService.fetchResult = listOf(updated)

        val refreshed = repository.fetchEvents()

        assertEquals(listOf<Event>(updated), refreshed)
        assertEquals(listOf<Event>(updated), repository.events.value)
    }

    @Test
    fun companyEventsFetchedByTickerAreMergedAndQueryable() = runTest {
        val today = currentDate()
        val eventsService = FakeEventsService()
        val fmpService = FakeFMPService()
        val repository = EventsRepository.Impl(eventsService, fmpService, FakeNotificationsManager())

        val personal = personalEvent("MSFT", today.plusDays(4), id = "personal")
        eventsService.fetchResult = listOf(personal)
        repository.fetchEvents()

        val pastCompany = dividendEvent("AAPL", today.minusDays(2), paymentDate = today.minusDays(1), amount = 0.5)
        val upcomingSoon = dividendEvent("AAPL", today.plusDays(1), paymentDate = today.plusDays(2), amount = 0.8)
        val upcomingLater = dividendEvent("AAPL", today.plusDays(3), paymentDate = today.plusDays(4), amount = 1.0)
        fmpService.eventsByTicker["AAPL"] = listOf(upcomingLater, pastCompany, upcomingSoon)

        val companyResults = repository.fetchEvents("AAPL")

        val expectedTickerEvents: List<Event> = listOf(upcomingSoon, upcomingLater)
        assertEquals(expectedTickerEvents, companyResults)
        assertEquals(expectedTickerEvents, repository.getEvents("AAPL"))
        assertEquals(listOf<Event>(personal), repository.getEvents("MSFT"))
    }

    @Test
    fun deleteOperationsRemoveEventsFromState() = runTest {
        val today = currentDate()
        val eventsService = FakeEventsService()
        val notificationsManager = FakeNotificationsManager()
        val repository = EventsRepository.Impl(eventsService, FakeFMPService(), notificationsManager)

        val dto = AddEventDto(ticker = "TSLA", date = today.plusDays(2), personalTitle = "Call", notes = "earnings")
        val dto2 = dto.copy(date = today.plusDays(3), personalTitle = "Follow up", notes = "notes2")
        val first = personalEvent("TSLA", dto.date, id = "first", title = dto.personalTitle, notes = dto.notes)
        val second = personalEvent("TSLA", dto2.date, id = "second", title = dto2.personalTitle, notes = dto2.notes)
        eventsService.enqueueAddResponse(first)
        repository.addEvent(dto)
        eventsService.enqueueAddResponse(second)
        repository.addEvent(dto2)

        repository.deleteEvent(first)

        assertEquals(listOf<Event>(first), eventsService.deletedSingleEvents)
        assertEquals(listOf(first.id), notificationsManager.unscheduledIds)
        assertEquals(listOf<Event>(second), repository.events.value)

        repository.deleteEvents("TSLA")

        assertEquals(listOf("TSLA"), eventsService.deletedTickerRequests)
        assertTrue(repository.events.value.isEmpty())
        assertEquals(listOf(first.id, second.id), notificationsManager.unscheduledIds)
    }
}

private class FakeEventsService(
    var fetchResult: List<Event> = emptyList(),
) : EventsService {
    val addedDtos = mutableListOf<AddEventDto>()
    val deletedSingleEvents = mutableListOf<Event>()
    val deletedTickerRequests = mutableListOf<String>()
    private val addResponses = ArrayDeque<Event>()

    fun enqueueAddResponse(event: Event) {
        addResponses.addLast(event)
    }

    override suspend fun fetchEvents(): List<Event> = fetchResult

    override suspend fun addEvent(dto: AddEventDto): Event {
        addedDtos += dto
        return addResponses.removeFirstOrNull() ?: PersonalEvent(
            ticker = dto.ticker.uppercase(),
            date = dto.date,
            personalTitle = dto.personalTitle,
            notes = dto.notes,
            persistedId = "generated-${addedDtos.size}"
        )
    }

    override suspend fun deleteEvent(event: Event) {
        deletedSingleEvents += event
    }

    override suspend fun deleteEvents(ticker: String) {
        deletedTickerRequests += ticker
    }
}

private class FakeFMPService : FMPService {
    val eventsByTicker = mutableMapOf<String, List<Event>>()

    override suspend fun fetchEvents(ticker: String): List<Event> = eventsByTicker[ticker].orEmpty()

    override suspend fun fetchDividends(ticker: String): List<DividendEvent> = error("Not used in tests")

    override suspend fun fetchEarnings(ticker: String): List<EarningsEvent> = error("Not used in tests")

    override suspend fun fetchStockSplits(ticker: String): List<StockSplitEvent> = error("Not used in tests")

    override suspend fun fetchCompany(ticker: String): Stock = error("Not used in tests")

    override suspend fun searchName(query: String): List<StockSearchResult> = error("Not used in tests")

    override suspend fun searchSymbol(query: String): List<StockSearchResult> = error("Not used in tests")
}

private class FakeNotificationsManager : dev.cs346.equidate.manager.NotificationsManager {
    data class ScheduledCall(
        val id: String,
        val title: String,
        val body: String,
        val triggerAtMillis: Long,
    )

    val scheduledCalls = mutableListOf<ScheduledCall>()
    val unscheduledIds = mutableListOf<String>()

    override fun requestAuthorization() {}

    override fun schedulePushNotification(
        id: String,
        title: String,
        body: String,
        triggerAtMillis: Long
    ) {
        scheduledCalls += ScheduledCall(id, title, body, triggerAtMillis)
    }

    override fun unschedulePushNotification(id: String) {
        unscheduledIds += id
    }

    override fun _debugSchedulePushNotification(id: String, title: String, body: String) {}
}

private fun currentDate(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

private fun personalEvent(
    ticker: String,
    date: LocalDate,
    id: String,
    title: String = "$ticker event",
    notes: String = "notes"
): PersonalEvent = PersonalEvent(
    ticker = ticker,
    date = date,
    personalTitle = title,
    notes = notes,
    persistedId = id
)

private fun dividendEvent(
    ticker: String,
    date: LocalDate,
    paymentDate: LocalDate,
    amount: Double
): DividendEvent = DividendEvent(
    ticker = ticker,
    date = date,
    paymentDate = paymentDate,
    dividend = amount,
    adjDividend = amount,
    yieldPercent = 0.01,
    frequency = "quarterly"
)

private fun LocalDate.plusDays(days: Int): LocalDate = this.plus(DatePeriod(days = days))

private fun LocalDate.minusDays(days: Int): LocalDate = this.minus(DatePeriod(days = days))
