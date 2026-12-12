package com.example.ui.theme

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

private val ClimaDarkColorScheme = darkColorScheme(
    primary = NightMoonSilver,
    onPrimary = NightDeepNavy,
    primaryContainer = NightIndigoSurface,
    onPrimaryContainer = NightStarlightText,
    secondary = SkyAzureLight,
    onSecondary = NightDeepNavy,
    tertiary = SunAmberAccent,
    onTertiary = NightDeepNavy,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted
)

private val ClimaLightColorScheme = lightColorScheme(
    primary = SkyCobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = SkyMistContainer,
    onPrimaryContainer = SkyCobaltPrimary,
    secondary = SkyAzureLight,
    onSecondary = Color.White,
    tertiary = SunAmberAccent,
    onTertiary = Color.White,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted
)

@Composable
fun ClimaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ClimaDarkColorScheme
        else -> ClimaLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ClimaTypography,
        content = content
    )
}
