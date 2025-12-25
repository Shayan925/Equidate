package dev.cs346.equidate.android.Screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.cs346.equidate.android.Screens.Calendar.CalendarScreen
import dev.cs346.equidate.android.Screens.Search.SearchScreen
import dev.cs346.equidate.android.Screens.Settings.SettingsScreen
import dev.cs346.equidate.android.Screens.Home.HomeScreen
import dev.cs346.equidate.viewmodel.AuthViewModel
import org.koin.compose.koinInject

private enum class ContentDestination { Home, Calendar, Search, Settings }

private data class ContentNavigationItem(
    val destination: ContentDestination,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun ContentScreen(
    authViewModel: AuthViewModel = koinInject()
) {
    var selectedDestination by rememberSaveable { mutableStateOf(ContentDestination.Home) }

    val navigationItems = remember {
        listOf(
            ContentNavigationItem(
                destination = ContentDestination.Home,
                label = "Home",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            ContentNavigationItem(
                destination = ContentDestination.Calendar,
                label = "Calendar",
                selectedIcon = Icons.Filled.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth
            ),
            ContentNavigationItem(
                destination = ContentDestination.Search,
                label = "Search",
                selectedIcon = Icons.Filled.Search,
                unselectedIcon = Icons.Outlined.Search
            ),
            ContentNavigationItem(
                destination = ContentDestination.Settings,
                label = "Settings",
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings
            )
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = if (isSystemInDarkTheme()) Color.Black else Color.White
            ) {
                navigationItems.forEach { item ->
                    val selected = selectedDestination == item.destination
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedDestination = item.destination },
                        icon = {
                            androidx.compose.material3.Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedDestination) {
            ContentDestination.Home -> HomeScreen(
                padding = innerPadding
            )
            ContentDestination.Calendar -> CalendarScreen(
                padding = innerPadding
            )
            ContentDestination.Search -> SearchScreen(
                padding = innerPadding
            )
            ContentDestination.Settings -> SettingsScreen(
                padding = innerPadding,
                authViewModel = authViewModel
            )
        }
    }
}
