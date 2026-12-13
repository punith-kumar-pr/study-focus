package com.example.studyfocus.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onRequestDefaultLauncher: () -> Unit = {},
    onRequestNotificationAccess: () -> Unit = {},
    onRequestUsageAccess: () -> Unit = {},
    onRequestPostNotifications: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                SettingsSectionHeader("Appearance")
                SettingsItem(title = "Theme", subtitle = "System Default")
            }
            item {
                SettingsSectionHeader("Focus Defaults")
                SettingsItem(title = "Default Duration", subtitle = "45 Minutes")
                SettingsItem(title = "Break Duration", subtitle = "5 Minutes")
            }
            item {
                SettingsSectionHeader("Permissions")
                
                // Do Not Disturb
                val dndSubtitle = if (uiState.hasDndAccess) "Granted" else "Tap to grant (Required for silencing calls)"
                SettingsItem(
                    title = "Do Not Disturb (Policy Access)",
                    subtitle = dndSubtitle,
                    onClick = if (!uiState.hasDndAccess) onRequestNotificationAccess else { {} }
                )
                
                // Usage Access
                val usageSubtitle = if (uiState.hasUsageAccess) "Granted" else "Tap to grant (Required for monitoring distractions)"
                SettingsItem(
                    title = "Usage Access (Distraction Monitor)",
                    subtitle = usageSubtitle,
                    onClick = if (!uiState.hasUsageAccess) onRequestUsageAccess else { {} }
                )
                
                // Default Launcher
                val launcherSubtitle = if (uiState.isDefaultLauncher) "Set as default" else "Tap to set as Home Launcher"
                SettingsItem(
                    title = "Default Launcher",
                    subtitle = launcherSubtitle,
                    onClick = if (!uiState.isDefaultLauncher) onRequestDefaultLauncher else { {} }
                )

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    val notifSubtitle = if (uiState.hasPostNotifications) "Granted" else "Tap to grant (Required for alarms)"
                    SettingsItem(
                        title = "Post Notifications",
                        subtitle = notifSubtitle,
                        onClick = if (!uiState.hasPostNotifications) onRequestPostNotifications else { {} }
                    )
                }
            }
            item {
                SettingsSectionHeader("About")
                SettingsItem(title = "Privacy Policy", subtitle = "Offline by default. No data leaves the device.")
                SettingsItem(title = "Version", subtitle = "1.0.0")
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
