package dev.cs346.equidate.di

import dev.cs346.equidate.di.platform.notificationsModule
import dev.cs346.equidate.manager.NotificationsManagerImpl
import org.koin.dsl.module

val androidModule = module {
    includes(notificationsModule(NotificationsManagerImpl()))
}