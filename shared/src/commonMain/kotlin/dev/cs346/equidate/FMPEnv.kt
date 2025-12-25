package dev.cs346.equidate

import com.russhwolf.settings.Settings
import dev.cs346.equidate.di.getKoin

/**
 * Financial Modeling Prep API configuration.
 * 
 * API keys should be set at runtime using setFMPConfig() or stored in Settings.
 * Never commit API keys to version control.
 */
object FMPEnv {
    const val FMP_URL = "https://financialmodelingprep.com"
    
    /**
     * Gets the FMP API key from Settings, or returns empty string if not set.
     * This will cause API calls to fail if not properly configured.
     */
    fun getFMPApiKey(): String {
        val settings: Settings = getKoin().get()
        return settings.getString("FMP_API_KEY", "")
    }
}

/**
 * Configures FMP API key.
 * 
 * This function stores the FMP API key in the app's settings,
 * which are then used by FMPService to make API calls.
 * 
 * @param apiKey The Financial Modeling Prep API key
 */
fun setFMPConfig(apiKey: String) {
    val settings: Settings = getKoin().get()
    settings.putString("FMP_API_KEY", apiKey)
}