package dev.cs346.equidate.di

import dev.cs346.equidate.service.EventsService
import dev.cs346.equidate.service.FMPService
import dev.cs346.equidate.service.WatchlistService
import org.koin.dsl.module

val serviceModule = module {
    single<WatchlistService> { WatchlistService.Impl(get()) }
    single<EventsService> { EventsService.Impl(get()) }
    single<FMPService> { FMPService.Impl(get()) }
}