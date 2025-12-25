package dev.cs346.equidate.android.Screens.Settings

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cs346.equidate.manager.NotificationsManager
import dev.cs346.equidate.viewmodel.AuthViewModel
import dev.cs346.equidate.viewmodel.SettingsViewModel
import dev.cs346.equidate.viewmodel.SettingsViewModel.Action
import org.koin.compose.koinInject
import java.io.InputStream

@Composable
fun SettingsScreen(
    padding: PaddingValues,
    authViewModel: AuthViewModel,
    settingsViewModel: SettingsViewModel = koinInject(),
    notificationsManager: NotificationsManager = koinInject(),
) {
    val context = LocalContext.current
    val isImporting by settingsViewModel.isImporting.collectAsStateWithLifecycle(false)
    val importResult by settingsViewModel.importResult.collectAsStateWithLifecycle(null)
    
    var showImportDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val contentResolver: ContentResolver = context.contentResolver
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                inputStream?.use { stream ->
                    val csvContent = stream.bufferedReader().use { it.readText() }
                    settingsViewModel.onAction(Action.ImportCSV(csvContent))
                } ?: run {
                    errorMessage = "Could not read file"
                    showImportDialog = true
                }
            } catch (e: Exception) {
                errorMessage = "Error reading file: ${e.message}"
                showImportDialog = true
            }
        }
    }

    LaunchedEffect(importResult) {
        if (importResult != null) {
            showImportDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Manage your account preferences and sign out when you're done.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Import Watchlist Button
        OutlinedButton(
            onClick = { filePickerLauncher.launch("*/*") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isImporting
        ) {
            Icon(
                imageVector = Icons.Default.Upload,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(if (isImporting) "Importing..." else "Import Watchlist from CSV")
        }
        
        Button(
            onClick = { authViewModel.signOut() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Text("Sign Out")
        }

        Button(
            onClick = { notificationsManager._debugSchedulePushNotification(
                id = "Demo",
                title = "AAPL Q4 Report Today",
                body = "Apple is set to release Q4 results on October 30, 2025."
            ) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Demo Notification")
        }
    }

    // Import Result Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = {
                showImportDialog = false
                settingsViewModel.onAction(Action.ClearImport)
                errorMessage = null
            },
            title = {
                Text(
                    text = if (errorMessage != null) "Error" else if (importResult?.success == true) "Import Successful" else "Import Failed"
                )
            },
            text = {
                Text(
                    text = errorMessage ?: importResult?.message ?: "Unknown error"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showImportDialog = false
                        settingsViewModel.onAction(Action.ClearImport)
                        errorMessage = null
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}
