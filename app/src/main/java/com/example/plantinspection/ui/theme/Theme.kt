package com.example.plantinspection.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PlantGreenLight,
    onPrimary = OnBackgroundDark,
    secondary = LeafGreenLight,
    onSecondary = OnBackgroundDark,
    tertiary = SunYellowLight,
    onTertiary = OnBackgroundDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = EarthBrownDark,
    onSurfaceVariant = OnBackgroundDark,
    error = ErrorRedLight,
    onError = OnBackgroundDark
)

private val LightColorScheme = lightColorScheme(
    primary = PlantGreen,
    onPrimary = Color.White,
    secondary = LeafGreen,
    onSecondary = Color.White,
    tertiary = SunYellow,
    onTertiary = OnBackgroundLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = Color(0xFFF0F4F0),
    onSurfaceVariant = OnBackgroundLight,
    error = ErrorRed,
    onError = Color.White,
    outline = PlantGreenDark.copy(alpha = 0.5f),
    outlineVariant = PlantGreenLight.copy(alpha = 0.3f)
)

@Composable
fun PlantInspectionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}