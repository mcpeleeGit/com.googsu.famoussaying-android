package com.googsu.famoussaying.ui.theme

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
    primary = CoralLight, onPrimary = androidx.compose.ui.graphics.Color(0xFF650B2A),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF512333), onPrimaryContainer = CoralLight,
    secondary = CoralLight, secondaryContainer = androidx.compose.ui.graphics.Color(0xFF512333),
    onSecondaryContainer = CoralLight,
    background = androidx.compose.ui.graphics.Color(0xFF171717),
    surface = androidx.compose.ui.graphics.Color(0xFF222222),
    onBackground = androidx.compose.ui.graphics.Color(0xFFF5F5F5),
    onSurface = androidx.compose.ui.graphics.Color(0xFFF5F5F5),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFBBBBBB),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF3D3D3D)
)

private val LightColorScheme = lightColorScheme(
    primary = Coral, onPrimary = Paper,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFE8EE), onPrimaryContainer = Coral,
    secondary = Coral, secondaryContainer = androidx.compose.ui.graphics.Color(0xFFFFE8EE),
    onSecondaryContainer = Coral,
    background = SoftPaper, surface = Paper, onBackground = Ink, onSurface = Ink,
    onSurfaceVariant = MutedInk, outlineVariant = Hairline
)

@Composable
fun FamousSayingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}