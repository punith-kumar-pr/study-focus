package com.example.studyfocus

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.studyfocus.core.navigation.*
import com.example.studyfocus.feature.apps.AppManagerScreen
import com.example.studyfocus.feature.focus.FocusConfigScreen
import com.example.studyfocus.feature.focus.SessionCompletionScreen
import com.example.studyfocus.feature.home.HomeScreen
import com.example.studyfocus.feature.launcher.ActiveFocusLauncherScreen
import com.example.studyfocus.feature.onboarding.OnboardingScreen
import com.example.studyfocus.feature.schedule.SchedulingScreen
import com.example.studyfocus.feature.settings.SettingsScreen
import com.example.studyfocus.feature.statistics.StatisticsScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(OnboardingRoute)
    val context = androidx.compose.ui.platform.LocalContext.current

    val roleLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { _ -> }

    val requestDefaultLauncher: () -> Unit = {
        // 1. Enable HomeLauncherAlias so Android recognizes Study Focus as handling HOME
        val launcherComponent = android.content.ComponentName(
            context.packageName,
            "${context.packageName}.HomeLauncherAlias"
        )
        try {
            context.packageManager.setComponentEnabledSetting(
                launcherComponent,
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                android.content.pm.PackageManager.DONT_KILL_APP
            )
        } catch (e: Exception) {}

        // 2. Request role via ActivityResultLauncher so callingPackage is provided
        var roleRequested = false
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(android.content.Context.ROLE_SERVICE) as? android.app.role.RoleManager
            if (roleManager?.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME) == true) {
                try {
                    val roleIntent = roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME)
                    roleLauncher.launch(roleIntent)
                    roleRequested = true
                } catch (e: Exception) {
                    roleRequested = false
                }
            }
        }

        // 3. Fallback to Home Settings
        if (!roleRequested) {
            try {
                val homeSettingsIntent = android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS).apply {
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(homeSettingsIntent)
            } catch (e: Exception) {
                try {
                    val manageAppsIntent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(manageAppsIntent)
                } catch (e2: Exception) {}
            }
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<OnboardingRoute> {
                OnboardingScreen(
                    onComplete = { backStack.add(HomeRoute) },
                    onRequestNotificationAccess = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {}
                    },
                    onRequestUsageAccess = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {}
                    },
                    onRequestDefaultLauncher = requestDefaultLauncher,
                    onRequestPostNotifications = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {}
                    }
                )
            }
            entry<HomeRoute> {
                HomeScreen(
                    onStartFocusClick = { backStack.add(FocusConfigRoute) },
                    onSettingsClick = { backStack.add(SettingsRoute) },
                    onStatisticsClick = { backStack.add(StatisticsRoute) }
                )
            }
            entry<FocusConfigRoute> {
                FocusConfigScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onStartSession = { backStack.add(ActiveFocusLauncherRoute) },
                    onAppManagerClick = { backStack.add(AppManagerRoute) }
                )
            }
            entry<AppManagerRoute> {
                AppManagerScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<ActiveFocusLauncherRoute> {
                ActiveFocusLauncherScreen(
                    onEndSession = { actualMinutes ->
                        backStack.removeLastOrNull() 
                        backStack.add(SessionCompletionRoute(durationMinutes = actualMinutes.coerceAtLeast(1)))
                    }
                )
            }
            entry<SessionCompletionRoute> { route ->
                SessionCompletionScreen(
                    durationMinutes = route.durationMinutes,
                    onTakeBreak = {
                        // Go back to home after break setup
                        backStack.clear()
                        backStack.add(HomeRoute)
                    },
                    onSkipBreak = {
                        backStack.clear()
                        backStack.add(HomeRoute)
                    }
                )
            }
            entry<StatisticsRoute> {
                StatisticsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<SchedulingRoute> {
                SchedulingScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<SettingsRoute> {
                SettingsScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onRequestDefaultLauncher = requestDefaultLauncher,
                    onRequestNotificationAccess = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // ignore or log
                        }
                    },
                    onRequestUsageAccess = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // ignore or log
                        }
                    },
                    onRequestPostNotifications = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {}
                    }
                )
            }
        }
    )
}

