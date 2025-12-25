package dev.cs346.equidate.di

import dev.cs346.equidate.repository.AuthRepository
import dev.cs346.equidate.repository.EventsRepository
import dev.cs346.equidate.repository.StocksRepository
import dev.cs346.equidate.repository.WatchlistRepository
import org.koin.dsl.module

// All repositories should be marked single (singleton)
val repositoryModule = module {
    single<AuthRepository> { AuthRepository.Impl(get()) }
    single<StocksRepository> { StocksRepository.Impl(get()) }
    single<EventsRepository> { EventsRepository.Impl(get(), get(), get()) }
    single<WatchlistRepository> { WatchlistRepository.Impl(get(), get(), get()) }
}