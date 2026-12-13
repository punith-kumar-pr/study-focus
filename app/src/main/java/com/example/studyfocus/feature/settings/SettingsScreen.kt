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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onRequestDefaultLauncher: () -> Unit = {},
    onRequestNotificationAccess: () -> Unit = {},
    onRequestUsageAccess: () -> Unit = {}
) {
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
                SettingsItem(
                    title = "Do Not Disturb (Policy Access)",
                    subtitle = "Tap to grant notification policy access",
                    onClick = onRequestNotificationAccess
                )
                SettingsItem(
                    title = "Usage Access (Distraction Monitor)",
                    subtitle = "Tap to grant usage stats permission",
                    onClick = onRequestUsageAccess
                )
                SettingsItem(
                    title = "Default Launcher",
                    subtitle = "Tap to set as Home Launcher",
                    onClick = onRequestDefaultLauncher
                )
            }
            item {
                SettingsSectionHeader("About")
                SettingsItem(title = "Privacy Policy", subtitle = "Offline by default")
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
