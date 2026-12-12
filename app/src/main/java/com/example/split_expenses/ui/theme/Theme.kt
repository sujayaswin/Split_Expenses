package com.example.split_expenses.ui.theme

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
import com.example.split_expenses.data.model.AppTheme

// Subtle Warm Light Color Palette (Soft, neutral, gentle warm porcelain & amber)
private val WarmPrimary = Color(0xFFB45309)             // Subtle Warm Amber-Bronze
private val WarmOnPrimary = Color(0xFFFFFFFF)
private val WarmPrimaryContainer = Color(0xFFF7EBE1)    // Soft Subtle Warm Cream Container
private val WarmOnPrimaryContainer = Color(0xFF451A03)  // Deep Warm Charcoal Brown

private val WarmSecondary = Color(0xFFD97706)           // Soft Amber Accent
private val WarmOnSecondary = Color(0xFFFFFFFF)
private val WarmSecondaryContainer = Color(0xFFFDF3E7)  // Delicate Amber Tint
private val WarmOnSecondaryContainer = Color(0xFF572504)

private val WarmBackground = Color(0xFFFAF7F4)          // Clean Warm Porcelain White
private val WarmOnBackground = Color(0xFF231C18)

private val WarmSurface = Color(0xFFFAF7F4)             // Soft Warm Surface
private val WarmOnSurface = Color(0xFF231C18)

private val WarmSurfaceVariant = Color(0xFFEFE7E1)      // Subtle Neutral Sand Variant
private val WarmOnSurfaceVariant = Color(0xFF4E433E)
private val WarmOutline = Color(0xFF81736D)

private val LightColors = lightColorScheme(
    primary = WarmPrimary,
    onPrimary = WarmOnPrimary,
    primaryContainer = WarmPrimaryContainer,
    onPrimaryContainer = WarmOnPrimaryContainer,
    secondary = WarmSecondary,
    onSecondary = WarmOnSecondary,
    secondaryContainer = WarmSecondaryContainer,
    onSecondaryContainer = WarmOnSecondaryContainer,
    background = WarmBackground,
    onBackground = WarmOnBackground,
    surface = WarmSurface,
    onSurface = WarmOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmOnSurfaceVariant,
    outline = WarmOutline
)

// Subtle Warm Dark Color Palette
private val WarmDarkPrimary = Color(0xFFFBBF24)         // Soft Warm Gold
private val WarmDarkOnPrimary = Color(0xFF451A03)
private val WarmDarkPrimaryContainer = Color(0xFF78350F) // Muted Warm Brown
private val WarmDarkOnPrimaryContainer = Color(0xFFFEF3C7)

private val WarmDarkSecondary = Color(0xFFF59E0B)
private val WarmDarkOnSecondary = Color(0xFF451A03)
private val WarmDarkSecondaryContainer = Color(0xFF572504)
private val WarmDarkOnSecondaryContainer = Color(0xFFFDF3E7)

private val WarmDarkBackground = Color(0xFF1B1715)      // Subtle Warm Dark Charcoal
private val WarmDarkOnBackground = Color(0xFFEDE6E1)

private val WarmDarkSurface = Color(0xFF1B1715)
private val WarmDarkOnSurface = Color(0xFFEDE6E1)

private val WarmDarkSurfaceVariant = Color(0xFF332B27)
private val WarmDarkOnSurfaceVariant = Color(0xFFCFBFB7)
private val WarmDarkOutline = Color(0xFF988880)

private val DarkColors = darkColorScheme(
    primary = WarmDarkPrimary,
    onPrimary = WarmDarkOnPrimary,
    primaryContainer = WarmDarkPrimaryContainer,
    onPrimaryContainer = WarmDarkOnPrimaryContainer,
    secondary = WarmDarkSecondary,
    onSecondary = WarmDarkOnSecondary,
    secondaryContainer = WarmDarkSecondaryContainer,
    onSecondaryContainer = WarmDarkOnSecondaryContainer,
    background = WarmDarkBackground,
    onBackground = WarmDarkOnBackground,
    surface = WarmDarkSurface,
    onSurface = WarmDarkOnSurface,
    surfaceVariant = WarmDarkSurfaceVariant,
    onSurfaceVariant = WarmDarkOnSurfaceVariant,
    outline = WarmDarkOutline
)

@Composable
fun SplitExpensesTheme(
    appTheme: AppTheme = AppTheme.LIGHT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemInDark = isSystemInDarkTheme()

    val darkTheme = when (appTheme) {
        AppTheme.SYSTEM_DEFAULT -> systemInDark
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.DYNAMIC -> systemInDark
    }

    val colorScheme = when {
        appTheme == AppTheme.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
