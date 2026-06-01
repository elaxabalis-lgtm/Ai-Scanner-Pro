package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ScannerDeepBlueDark,
    onPrimary = Color.White,
    secondary = ScannerTealAccent,
    onSecondary = Color.White,
    tertiary = ScannerSlateGray,
    background = ScannerDarkBackground,
    onBackground = TextLight,
    surface = ScannerDarkSurface,
    onSurface = TextLight,
    surfaceVariant = Color(0xFF162035),
    onSurfaceVariant = Color(0xFFC0CCE0)
)

private val LightColorScheme = lightColorScheme(
    primary = ScannerBluePrimary,
    onPrimary = Color.White,
    secondary = ScannerTealAccent,
    onSecondary = Color.White,
    tertiary = ScannerSlateGray,
    background = ScannerBackgroundLight,
    onBackground = ScannerDeepNavy,
    surface = Color.White,
    onSurface = ScannerDeepNavy,
    surfaceVariant = Color(0xFFE6EDF8),
    onSurfaceVariant = ScannerSlateGray
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = !darkTheme
            windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
