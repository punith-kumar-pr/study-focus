package com.example.studyfocus.core.designsystem.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = MutedSageGreen,
    secondary = MutedSageGreenDark,
    tertiary = MutedSageGreen,
    background = DeepCharcoal,
    surface = ForestGreenBackground,
    onPrimary = DeepCharcoal,
    onSecondary = DeepCharcoal,
    onTertiary = DeepCharcoal,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    surfaceVariant = DeepCharcoal,
    onSurfaceVariant = DarkTextSecondary,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = MutedSageGreen,
    secondary = MutedSageGreenDark,
    tertiary = MutedSageGreen,
    background = WarmIvory,
    surface = OffWhite,
    onPrimary = OffWhite,
    onSecondary = OffWhite,
    onTertiary = OffWhite,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    surfaceVariant = WarmIvory,
    onSurfaceVariant = LightTextSecondary,
    error = ErrorRed
)

@Composable
fun StudyFocusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    // But we are enforcing our premium palette to avoid generic M3 look.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
