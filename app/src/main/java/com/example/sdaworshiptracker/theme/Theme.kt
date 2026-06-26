package com.example.sdaworshiptracker.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SdaLightBlue,
    onPrimary = DarkBackground,
    secondary = SdaLightGold,
    onSecondary = DarkBackground,
    tertiary = SdaLightTeal,
    background = DarkBackground,
    onBackground = Slate200,
    surface = Slate800,
    onSurface = Slate200,
    surfaceVariant = Slate900,
    onSurfaceVariant = Slate400
)

private val LightColorScheme = lightColorScheme(
    primary = SdaNavy,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = SdaGold,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = SdaTeal,
    background = WarmBackground,
    onBackground = Slate800,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = Slate800,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFF1F5F9),
    onSurfaceVariant = Slate600
)

@Composable
fun SdaWorshipTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor to false to preserve our custom premium spiritual brand identity
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
