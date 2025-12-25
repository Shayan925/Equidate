package dev.cs346.equidate.android

import android.app.Application
import dev.cs346.equidate.di.androidModule
import dev.cs346.equidate.di.initKoin
import dev.cs346.equidate.initAppContext
import dev.cs346.equidate.setSupabaseConfig
import dev.cs346.equidate.setFMPConfig

class EquidateApp: Application() {
    override fun onCreate() {
        super.onCreate()
        initAppContext(this)
        initKoin(androidModule)
        
        // Configure Supabase credentials
        // In production, these should be loaded from BuildConfig, resources, or environment variables
        // Example: setSupabaseConfig(url = "YOUR_SUPABASE_URL", anonKey = "YOUR_SUPABASE_ANON_KEY")
        val supabaseUrl = System.getenv("SUPABASE_URL") ?: ""
        val supabaseKey = System.getenv("SUPABASE_ANON_KEY") ?: ""
        setSupabaseConfig(url = supabaseUrl, anonKey = supabaseKey)
        
        // Configure FMP API key
        System.getenv("FMP_API_KEY")?.let { apiKey ->
            setFMPConfig(apiKey = apiKey)
        }
    }
}