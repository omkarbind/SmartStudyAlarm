package com.om.project.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Color Palette ─────────────────────────────────────────────────────────────
val Purple80        = Color(0xFFD0BCFF)
val PurpleGrey80    = Color(0xFFCCC2DC)
val Pink80          = Color(0xFFEFB8C8)
val Purple40        = Color(0xFF6650A4)
val PurpleGrey40    = Color(0xFF625B71)
val Pink40          = Color(0xFF7D5260)

val DeepIndigo      = Color(0xFF1A1040)
val AccentViolet    = Color(0xFF7C4DFF)
val SoftLavender    = Color(0xFFEDE7FF)

// ── Color Schemes ─────────────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary        = Purple80,
    secondary      = PurpleGrey80,
    tertiary       = Pink80,
    background     = Color(0xFF1C1B1F),
    surface        = Color(0xFF1C1B1F),
    onPrimary      = Color(0xFF381E72),
    onBackground   = Color(0xFFE6E1E5),
    onSurface      = Color(0xFFE6E1E5)
)

private val LightColorScheme = lightColorScheme(
    primary        = Purple40,
    secondary      = PurpleGrey40,
    tertiary       = Pink40,
    background     = Color(0xFFFFFBFE),
    surface        = Color(0xFFFFFBFE),
    onPrimary      = Color.White,
    onBackground   = Color(0xFF1C1B1F),
    onSurface      = Color(0xFF1C1B1F)
)

@Composable
fun SmartStudyAlarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,   // Material You on Android 12+
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme  -> DarkColorScheme
        else       -> LightColorScheme
    }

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
        typography  = Typography,
        content     = content
    )
}
