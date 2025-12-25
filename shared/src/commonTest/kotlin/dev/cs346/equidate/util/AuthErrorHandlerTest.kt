package dev.cs346.equidate.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthErrorHandlerTest {
    @Test
    fun mapsKnownAuthenticationErrorsToFriendlyMessage() {
        val message = AuthErrorHandler.getErrorMessage(Exception("Invalid login credentials supplied"))
        assertEquals(
            "Invalid email or password. Please check your credentials and try again.",
            message
        )
    }

    @Test
    fun fallsBackToOriginalMessageAndDefaultWhenMissing() {
        val original = AuthErrorHandler.getErrorMessage(Exception("Some random failure"))
        assertEquals("Some random failure", original)

        val fallback = AuthErrorHandler.getErrorMessage(object : Throwable() {
            override val message: String? = null
        })
        assertEquals("An unexpected error occurred. Please try again.", fallback)
    }

    @Test
    fun retryableErrorsDetectedFromNetworkAndServerHints() {
        assertTrue(AuthErrorHandler.isRetryableError(Exception("Gateway timeout")))
        assertTrue(AuthErrorHandler.isRetryableError(Exception("Network failure")))
        assertFalse(AuthErrorHandler.isRetryableError(Exception("User already registered")))
    }
}
