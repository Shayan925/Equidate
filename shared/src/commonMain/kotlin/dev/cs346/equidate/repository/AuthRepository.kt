package dev.cs346.equidate.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

interface AuthRepository {
    suspend fun signUp(email: String, password: String)
    suspend fun signIn(email: String, password: String)
    suspend fun signOut()

    fun isLoggedIn(): Boolean
    fun authState(): Flow<Boolean>
    suspend fun initializeFromStorage()

    class Impl(
        private val supabaseClient: SupabaseClient
    ) : AuthRepository {

        override suspend fun signUp(email: String, password: String) {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
        }

        override suspend fun signIn(email: String, password: String) {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }

        override suspend fun signOut() {
            supabaseClient.auth.signOut()
        }

        override fun isLoggedIn(): Boolean =
            supabaseClient.auth.currentSessionOrNull() != null

        override fun authState(): Flow<Boolean> =
            supabaseClient.auth.sessionStatus
                .map { it is SessionStatus.Authenticated }
                .onStart { emit(isLoggedIn()) }
                .distinctUntilChanged()

        override suspend fun initializeFromStorage() {}
    }
}