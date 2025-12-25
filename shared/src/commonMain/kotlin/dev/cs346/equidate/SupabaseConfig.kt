package dev.cs346.equidate

import com.russhwolf.settings.Settings
import dev.cs346.equidate.di.getKoin

/**
 * Configures Supabase client with credentials.
 * 
 * This function stores the Supabase URL and anonymous key in the app's settings,
 * which are then used by the SupabaseClient to establish connections.
 * 
 * @param url The Supabase project URL (defaults to SupabaseEnv.SUPABASE_URL)
 * @param anonKey The Supabase anonymous key (defaults to SupabaseEnv.SUPABASE_ANON_KEY)
 */
fun setSupabaseConfig(url: String = SupabaseEnv.SUPABASE_URL, anonKey: String = SupabaseEnv.SUPABASE_ANON_KEY) {
    val settings: Settings = getKoin().get()
    // Store credentials in platform-specific settings for runtime access
    settings.putString("SUPABASE_URL", url)
    settings.putString("SUPABASE_ANON_KEY", anonKey)
}
