package dev.cs346.equidate

/**
 * Centralized Supabase configuration constants.
 * 
 * NOTE: These are fallback values. In production, credentials should be set
 * at runtime using setSupabaseConfig() or stored in Settings.
 * Never commit sensitive keys to version control.
 * 
 * The Supabase anonymous key is designed to be public (used in client-side code),
 * but it's still recommended to configure it at runtime for better security practices.
 */
object SupabaseEnv {
    /** Supabase project URL - used to connect to the backend services */
    const val SUPABASE_URL = ""
    
    /** Supabase anonymous key - used for client-side authentication */
    const val SUPABASE_ANON_KEY = ""
}


