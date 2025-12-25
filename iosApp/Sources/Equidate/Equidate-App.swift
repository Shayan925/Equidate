import SwiftUI
import Shared

@main
struct EquidateApp: App {
    init() {
        setupKoin()
        setupSupabase()
    }
    
    var body: some Scene {
        WindowGroup {
            AuthView()
        }
    }
}

private extension EquidateApp {
    @discardableResult
    func setupKoin() -> Koin_coreKoin {
        let notificationsManager: NotificationsManagerImpl = .init()
        let notificationsModule = notificationsModule(notificationsManager: notificationsManager)
        
        // Swift/Kotlin ergonomics are weird lol
        let modules = KotlinArray<Koin_coreModule>(size: 2) { idx in
            if idx == 0 {
                return iosModule
            } else {
                return notificationsModule
            }
        }
        
        return doInitKoin(extra: modules)
    }
    
    func setupSupabase() {
        // Configure Supabase credentials
        // In production, these should be loaded from environment variables or Info.plist
        // Example: setSupabaseConfig(url: "YOUR_SUPABASE_URL", anonKey: "YOUR_SUPABASE_ANON_KEY")
        
        // For now, using empty strings will cause the app to fail at runtime if not configured
        // This ensures developers must explicitly set their credentials
        let supabaseUrl = ProcessInfo.processInfo.environment["SUPABASE_URL"] ?? ""
        let supabaseKey = ProcessInfo.processInfo.environment["SUPABASE_ANON_KEY"] ?? ""
        setSupabaseConfig(url: supabaseUrl, anonKey: supabaseKey)
        
        // Also configure FMP API key
        if let fmpApiKey = ProcessInfo.processInfo.environment["FMP_API_KEY"] {
            setFMPConfig(apiKey: fmpApiKey)
        }
    }
}
