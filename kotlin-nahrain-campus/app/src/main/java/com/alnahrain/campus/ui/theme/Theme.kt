package com.alnahrain.campus.ui.theme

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

/**
 * Light Color Scheme for Campus App
 * Uses the colors specified by the user for light mode
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryLightMode,
    onPrimary = White,
    primaryContainer = PrimaryLightVariant,
    onPrimaryContainer = PrimaryDarkLightMode,
    
    secondary = Secondary,
    onSecondary = White,
    secondaryContainer = SecondaryLight,
    onSecondaryContainer = SecondaryDark,
    
    tertiary = Info,
    onTertiary = White,
    
    error = Error,
    onError = White,
    errorContainer = Error.copy(alpha = 0.1f),
    onErrorContainer = Error,
    
    background = LightBackground,
    onBackground = LightTextPrimary,
    
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightTextSecondary,
    
    outline = LightBorder
)

/**
 * Dark Color Scheme for Campus App
 * Uses the colors specified by the user for dark mode
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDarkMode,
    onPrimary = White,
    primaryContainer = PrimaryDarkVariant,
    onPrimaryContainer = PrimaryLightDarkMode,
    
    secondary = SecondaryLight,
    onSecondary = Black,
    secondaryContainer = PrimaryDarkVariant,
    onSecondaryContainer = PrimaryLightDarkMode,
    
    tertiary = Info,
    onTertiary = White,
    
    error = Error.copy(alpha = 0.9f),
    onError = Error,
    errorContainer = Error.copy(alpha = 0.2f),
    onErrorContainer = Error.copy(alpha = 0.9f),
    
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    
    outline = DarkBorder
)

/**
 * Campus Theme
 * 
 * Main theme composable that applies the app's design system
 * 
 * @param darkTheme Whether to use dark theme (default: follows system)
 * @param dynamicColor Whether to use dynamic colors from wallpaper (Android 12+)
 * @param content The content to display within the theme
 */
@Composable
fun CampusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S -> {
            // Dynamic color would go here if supported
            if (darkTheme) DarkColorScheme else LightColorScheme
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            
            // Update status bar color
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            
            // Update navigation bar color
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * Get current color scheme
 * Use this to access theme colors in composables
 */
object AppColors {
    val primary: Color
        @Composable
        get() = MaterialTheme.colorScheme.primary
    
    val secondary: Color
        @Composable
        get() = MaterialTheme.colorScheme.secondary
    
    val background: Color
        @Composable
        get() = MaterialTheme.colorScheme.background
    
    val surface: Color
        @Composable
        get() = MaterialTheme.colorScheme.surface
    
    val error: Color
        @Composable
        get() = MaterialTheme.colorScheme.error
    
    val success: Color
        @Composable
        get() = Success
    
    val warning: Color
        @Composable
        get() = Warning
}
