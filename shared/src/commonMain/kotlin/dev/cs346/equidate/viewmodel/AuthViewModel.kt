package dev.cs346.equidate.viewmodel

import dev.cs346.equidate.repository.AuthRepository
import dev.cs346.equidate.util.AuthErrorHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class AuthViewModel(
    private val authRepository: AuthRepository
) : BaseViewModel() {

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword = _confirmPassword.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(authRepository.isLoggedIn())
    val isLoggedIn = _isLoggedIn.asStateFlow()

    init {
        scope.launch {
            runCatching { authRepository.initializeFromStorage() }
        }

        scope.launch {
            authRepository.authState().collect { loggedIn ->
                _isLoggedIn.value = loggedIn
            }
        }
    }

    fun refreshAuthState() {
        _isLoggedIn.value = authRepository.isLoggedIn()
    }

    fun updateEmail(email: String) {
        _email.value = email
        _errorMessage.value = null
    }

    fun updatePassword(password: String) {
        _password.value = password
        _errorMessage.value = null
    }

    fun updateConfirmPassword(confirmPassword: String) {
        _confirmPassword.value = confirmPassword
        _errorMessage.value = null
    }

    fun signIn(onAuthSuccess: (() -> Unit)? = null) {
        val currentEmail = _email.value
        val currentPassword = _password.value

        if (currentEmail.isBlank() || currentPassword.isBlank()) {
            _errorMessage.value = "Email and password are required"
            return
        }

        if (!isValidEmail(currentEmail.trim())) {
            _errorMessage.value = "Please enter a valid email address"
            return
        }

        scope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                withContext(Dispatchers.IO) {
                    authRepository.signIn(currentEmail.trim(), currentPassword)
                }
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                    onAuthSuccess?.invoke()
                }
            } catch (t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = AuthErrorHandler.getErrorMessage(t)
            }
        }
    }

    fun signUp(onAuthSuccess: (() -> Unit)? = null) {
        val currentEmail = _email.value
        val currentPassword = _password.value
        val currentConfirmPassword = _confirmPassword.value

        if (currentEmail.isBlank() || currentPassword.isBlank()) {
            _errorMessage.value = "Email and password are required"
            return
        }
        if (!isValidEmail(currentEmail.trim())) {
            _errorMessage.value = "Please enter a valid email address"
            return
        }
        if (currentPassword.length < 8) {
            _errorMessage.value = "Password must be at least 8 characters long"
            return
        }
        if (currentPassword != currentConfirmPassword) {
            _errorMessage.value = "Passwords do not match"
            return
        }

        scope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                withContext(Dispatchers.IO) {
                    authRepository.signUp(currentEmail.trim(), currentPassword)
                }
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                    onAuthSuccess?.invoke()
                }
            } catch (t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = AuthErrorHandler.getErrorMessage(t)
            }
        }
    }

    fun signOut() {
        scope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                withContext(Dispatchers.IO) {
                    authRepository.signOut()
                }
                _email.value = ""
                _password.value = ""
                _confirmPassword.value = ""
                _isLoading.value = false
                _isLoggedIn.value = false
            } catch (t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = AuthErrorHandler.getErrorMessage(t)
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$".toRegex()
        return emailRegex.matches(email)
    }
}
