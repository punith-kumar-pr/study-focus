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

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<OnboardingRoute> {
                OnboardingScreen(onComplete = {
                    backStack.add(HomeRoute)
                })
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
                val context = androidx.compose.ui.platform.LocalContext.current
                SettingsScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onRequestDefaultLauncher = {
                        val intent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                            val roleManager = context.getSystemService(android.content.Context.ROLE_SERVICE) as? android.app.role.RoleManager
                            if (roleManager?.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME) == true) {
                                roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME)
                            } else {
                                android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
                            }
                        } else {
                            android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // ignore or log
                        }
                    },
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
                    }
                )
            }
        }
    )
}

