package com.ufg.registrousuarios.ui.theme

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Esquema de colores oscuro personalizado
private val DarkColorScheme = darkColorScheme(
    primary = DarkTheme.Primary,
    secondary = DarkTheme.Secondary,
    tertiary = DarkTheme.Secondary,
    background = DarkTheme.Background,
    surface = DarkTheme.Surface,
    surfaceVariant = DarkTheme.SurfaceVariant,
    onPrimary = DarkTheme.OnPrimary,
    onSecondary = DarkTheme.OnSecondary,
    onTertiary = DarkTheme.OnSecondary,
    onBackground = DarkTheme.OnBackground,
    onSurface = DarkTheme.OnSurface,
    onSurfaceVariant = DarkTheme.OnSurfaceVariant,
    error = DarkTheme.Error
)

// Esquema de colores claro (por si necesitas alternativa)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00C853),
    onPrimary = Color.White,
    secondary = Color(0xFF03DAC6),
    onSecondary = Color.Black,
    tertiary = Color(0xFF03DAC6),
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

@Composable
fun RegistroUsuariosTheme(
    darkTheme: Boolean = true, // Forzamos tema oscuro por defecto
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Deshabilitamos colores dinámicos para mantener nuestro diseño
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
            window.statusBarColor = DarkTheme.Background.toArgb()
            window.navigationBarColor = DarkTheme.Background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}