package dev.cs346.equidate.android.Screens.Auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cs346.equidate.android.Screens.ContentScreen
import dev.cs346.equidate.android.Screens.LandingScreen
import dev.cs346.equidate.model.AuthMode
import dev.cs346.equidate.viewmodel.AuthViewModel
import org.koin.compose.koinInject

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = koinInject()
) {
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    var authMode by rememberSaveable { mutableStateOf<AuthMode?>(null) }

    BackHandler(enabled = authMode != null) { authMode = null }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            isLoggedIn -> {
                ContentScreen(authViewModel = viewModel)
            }
            else -> {
                // Landing
                LandingScreen(
                    onLogin = { authMode = AuthMode.SignIn },
                    onGetStarted = { authMode = AuthMode.SignUp }
                )

                // Modal auth sheet/overlay
                if (authMode != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    )

                    AuthInputScreen(
                        viewModel = viewModel,
                        mode = authMode!!,
                        onDismiss = { authMode = null },
                        onAuthSuccess = { authMode = null }
                    )
                }
            }
        }
    }
}
