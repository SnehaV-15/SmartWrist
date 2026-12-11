package com.example.smartwristdemo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

// Small helper so text sits legibly on the bright mint accent.
private val Color0F = androidx.compose.ui.graphics.Color(0xFF04140F)

private val DarkColorScheme = darkColorScheme(
    primary = AccentMint,
    onPrimary = Color0F,
    secondary = AccentMintDim,
    onSecondary = TextPrimary,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevatedDark,
    onSurfaceVariant = TextSecondary,
    error = StatusDanger,
    onError = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = AccentMintLight,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = AccentMintLight,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondaryLight,
    error = StatusDanger,
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun SmartWristDemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is disabled by default so the app keeps its own brand identity
    // instead of Material You reskinning it per-device.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalContext.current
    if (view is Activity) {
        SideEffect {
            val window = view.window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}