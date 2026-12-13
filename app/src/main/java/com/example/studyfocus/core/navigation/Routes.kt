package com.example.studyfocus.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object OnboardingRoute : NavKey
@Serializable data object HomeRoute : NavKey
@Serializable data object FocusConfigRoute : NavKey
@Serializable data object AppManagerRoute : NavKey
@Serializable data object ActiveFocusLauncherRoute : NavKey
@Serializable data class SessionCompletionRoute(val durationMinutes: Int) : NavKey
@Serializable data object StatisticsRoute : NavKey
@Serializable data object SchedulingRoute : NavKey
@Serializable data object SettingsRoute : NavKey
