package dev.cs346.equidate.di

import dev.cs346.equidate.model.Stock
import dev.cs346.equidate.model.event.Event
import dev.cs346.equidate.viewmodel.AuthViewModel
import dev.cs346.equidate.viewmodel.CalendarViewModel
import dev.cs346.equidate.viewmodel.HomeViewModel
import dev.cs346.equidate.viewmodel.SearchViewModel
import dev.cs346.equidate.viewmodel.SettingsViewModel
import dev.cs346.equidate.viewmodel.event.AddEventViewModel
import dev.cs346.equidate.viewmodel.event.EventDetailsViewModel
import dev.cs346.equidate.viewmodel.stock.StockDetailsViewModel
import org.koin.dsl.module

// All view models should be marked factory
val viewModelModule = module {
    factory { AuthViewModel(get()) }
    factory { HomeViewModel(get(), get()) }
    factory { CalendarViewModel(get()) }
    factory { SearchViewModel(get(), get()) }
    factory { SettingsViewModel(get()) }
    factory { AddEventViewModel(get(), get(), get()) }
    factory { (event: Event) -> EventDetailsViewModel(event, get()) }
    factory { (stock: Stock) -> StockDetailsViewModel(stock, get(), get())}
}
