package dev.cs346.equidate.di

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.manager.NotificationsManager
import dev.cs346.equidate.repository.AuthRepository
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.repository.StocksRepository
import dev.cs346.equidate.repository.WatchlistRepository
import dev.cs346.equidate.viewmodel.AuthViewModel
import dev.cs346.equidate.viewmodel.CalendarViewModel
import dev.cs346.equidate.viewmodel.HomeViewModel
import dev.cs346.equidate.viewmodel.SearchViewModel
import dev.cs346.equidate.viewmodel.SettingsViewModel
import dev.cs346.equidate.viewmodel.event.AddEventViewModel
import dev.cs346.equidate.viewmodel.event.EventDetailsViewModel
import dev.cs346.equidate.viewmodel.stock.StockDetailsViewModel
import org.koin.core.parameter.parametersOf

// koinInject() is not available for iOS so these getter functions provide better ergonomics

// Repositories
fun injectAuthRepository(): AuthRepository = getKoin().get()
fun injectEventsRepository(): EventsRepository = getKoin().get()
fun injectStocksRepository(): StocksRepository = getKoin().get()
fun injectWatchlistRepository(): WatchlistRepository = getKoin().get()

// View Models
fun injectAuthViewModel(): AuthViewModel = getKoin().get()
fun injectHomeViewModel(): HomeViewModel = getKoin().get()
fun injectCalendarViewModel(): CalendarViewModel = getKoin().get()
fun injectSearchViewModel(): SearchViewModel = getKoin().get()
fun injectSettingsViewModel(): SettingsViewModel = getKoin().get()
fun injectAddEventViewModel(): AddEventViewModel = getKoin().get()
fun injectEventDetailsViewModel(event: Event): EventDetailsViewModel = getKoin().get(parameters = { parametersOf(event) })
fun injectStockDetailsViewModel(stock: Stock): StockDetailsViewModel = getKoin().get(parameters = { parametersOf(stock) })

// Managers
fun injectNotificationsManager(): NotificationsManager = getKoin().get()