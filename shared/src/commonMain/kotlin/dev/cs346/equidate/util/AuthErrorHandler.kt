package dev.cs346.equidate.util

/**
 * Handles authentication error messages and retry logic.
 * 
 * This utility object provides user-friendly error messages by parsing Supabase
 * error messages and mapping them to actionable user guidance. 
 */
object AuthErrorHandler {
    
    /**
     * Converts technical error messages to user-friendly messages.
     * 
     * @param throwable The exception that occurred
     * @return A user-friendly error message that explains what went wrong and suggests next steps
     */
    fun getErrorMessage(throwable: Throwable): String {
        val message = throwable.message ?: "An unexpected error occurred. Please try again."
        
        return when {
            // Authentication errors - user credential or account issues
            message.contains("Invalid login credentials", ignoreCase = true) -> 
                "Invalid email or password. Please check your credentials and try again."
            message.contains("Email not confirmed", ignoreCase = true) -> 
                "Please check your email and click the confirmation link before signing in."
            message.contains("User not found", ignoreCase = true) -> 
                "No account found with this email address. Please sign up first."
            message.contains("Password should be at least", ignoreCase = true) -> 
                "Password is too weak. Please choose a stronger password with at least 8 characters."
            message.contains("User already registered", ignoreCase = true) -> 
                "An account with this email already exists. Please sign in instead."
            message.contains("Invalid email", ignoreCase = true) -> 
                "Please enter a valid email address."
            message.contains("Signup is disabled", ignoreCase = true) -> 
                "New account registration is currently disabled."
            message.contains("Invalid refresh token", ignoreCase = true) -> 
                "Your session has expired. Please sign in again."
            message.contains("Invalid access token", ignoreCase = true) -> 
                "Your session is invalid. Please sign in again."
            message.contains("Invalid grant", ignoreCase = true) -> 
                "Invalid authentication credentials."
            message.contains("Invalid request", ignoreCase = true) -> 
                "Invalid request. Please check your input and try again."
            message.contains("Unauthorized", ignoreCase = true) -> 
                "You are not authorized to perform this action."
            message.contains("Forbidden", ignoreCase = true) -> 
                "Access denied. Please contact support if this persists."
            message.contains("Too many requests", ignoreCase = true) -> 
                "Too many requests. Please wait a moment and try again."
            message.contains("Internal server error", ignoreCase = true) -> 
                "Server error. Please try again later."
            message.contains("Bad gateway", ignoreCase = true) -> 
                "Service temporarily unavailable. Please try again later."
            message.contains("Service unavailable", ignoreCase = true) -> 
                "Service is currently unavailable. Please try again later."
            message.contains("Gateway timeout", ignoreCase = true) -> 
                "Request timed out. Please check your connection and try again."
            
            // Network connectivity issues
            message.contains("network", ignoreCase = true) -> 
                "Network error. Please check your internet connection and try again."
            message.contains("timeout", ignoreCase = true) -> 
                "Request timed out. Please try again."
            message.contains("connection", ignoreCase = true) -> 
                "Connection error. Please check your internet connection and try again."
            message.contains("unreachable", ignoreCase = true) -> 
                "Unable to reach the server. Please check your internet connection and try again."
            
            // Fallback to original message if no pattern matches
            else -> message
        }
    }
    
    /**
     * Determines if an error is retryable.
     * 
     * @param throwable The exception that occurred
     * @return true if the error is retryable, false otherwise
     */
    fun isRetryableError(throwable: Throwable): Boolean {
        val message = throwable.message ?: return false
        
        return when {
            // Server-side issues that might be temporary
            message.contains("Too many requests", ignoreCase = true) ||
            message.contains("Internal server error", ignoreCase = true) ||
            message.contains("Bad gateway", ignoreCase = true) ||
            message.contains("Service unavailable", ignoreCase = true) ||
            message.contains("Gateway timeout", ignoreCase = true) ||
            // Network issues that might resolve
            message.contains("network", ignoreCase = true) ||
            message.contains("timeout", ignoreCase = true) ||
            message.contains("connection", ignoreCase = true) ||
            message.contains("unreachable", ignoreCase = true) -> true
            else -> false
        }
    }
}
