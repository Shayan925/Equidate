package dev.cs346.equidate.di

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import com.russhwolf.settings.Settings
import dev.cs346.equidate.Bootstrapper
import dev.cs346.equidate.SupabaseEnv
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

val coreModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        prettyPrint = false
                    }
                )
            }
        }
    }

    // application-wide coroutine scope
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    // Multiplatform default (SharedPreferences on Android, NSUserDefaults on iOS).
    single<Settings> { Settings() }

    single<SupabaseClient> {
        val settings: Settings = get()
        val supabaseUrl =
            if (settings.hasKey("SUPABASE_URL")) settings.getString("SUPABASE_URL", "")
            else SupabaseEnv.SUPABASE_URL
        val supabaseKey =
            if (settings.hasKey("SUPABASE_ANON_KEY")) settings.getString("SUPABASE_ANON_KEY", "")
            else SupabaseEnv.SUPABASE_ANON_KEY

        createSupabaseClient(
            supabaseUrl = supabaseUrl,
            supabaseKey = supabaseKey
        ) {
            install(Auth) {
                autoSaveToStorage = true
                autoLoadFromStorage = true
                alwaysAutoRefresh = true
            }
            install(Postgrest)
        }
    }

    single(createdAtStart = true) { Bootstrapper(get(), get(), get(), get()) }
}
