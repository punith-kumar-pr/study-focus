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
                    onEndSession = { 
                        backStack.removeLastOrNull() 
                        backStack.add(SessionCompletionRoute(durationMinutes = 45))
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
                SettingsScreen(onBack = { backStack.removeLastOrNull() })
            }
        }
    )
}

