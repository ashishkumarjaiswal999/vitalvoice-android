package com.vitalvoice.app.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary          = VitalBlue,
    onPrimary        = SurfaceWhite,
    primaryContainer = VitalBlueLight,
    secondary        = HealthGreen,
    onSecondary      = SurfaceWhite,
    error            = AlertRed,
    onError          = SurfaceWhite,
    background       = SurfaceLight,
    onBackground     = TextPrimary,
    surface          = SurfaceWhite,
    onSurface        = TextPrimary,
    outline          = Divider
)

private val DarkColorScheme = darkColorScheme(
    primary          = VitalBlueLight,
    onPrimary        = VitalBlueDark,
    primaryContainer = VitalBlueDark,
    secondary        = HealthGreen,
    onSecondary      = SurfaceDark,
    error            = AlertRed,
    onError          = SurfaceDark,
    background       = SurfaceDark,
    onBackground     = SurfaceLight,
    surface          = OnSurfaceDark,
    onSurface        = SurfaceLight
)

@Composable
fun VitalVoiceTheme(
    darkTheme: Boolean          = isSystemInDarkTheme(),
    // Dynamic color: uses Android 12+ wallpaper colors — disabled for consistent branding
    dynamicColor: Boolean       = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    // Make status bar transparent and match our theme color
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = VitalVoiceTypography,
        content     = content
    )
}
