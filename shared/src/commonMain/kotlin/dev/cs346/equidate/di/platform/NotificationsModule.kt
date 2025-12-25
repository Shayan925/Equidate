package dev.cs346.equidate.di.platform

import dev.cs346.equidate.manager.NotificationsManager
import org.koin.core.module.Module
import org.koin.dsl.module

fun notificationsModule(notificationsManager: NotificationsManager): Module = module {
    single<NotificationsManager> { notificationsManager }
}