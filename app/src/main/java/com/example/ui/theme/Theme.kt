package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SmartPriceDarkColorScheme = darkColorScheme(
    primary = SpPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = SpPurpleDim,
    onPrimaryContainer = SpPurpleGlow,
    secondary = SpPurpleNeon,
    onSecondary = SpBgPrimary,
    secondaryContainer = SpSurfaceElevated,
    onSecondaryContainer = SpPurpleGlow,
    tertiary = SpSuccess,
    onTertiary = SpBgPrimary,
    tertiaryContainer = SpSuccessContainer,
    onTertiaryContainer = SpSuccess,
    background = SpBgPrimary,
    onBackground = SpTextPrimary,
    surface = SpBgSecondary,
    onSurface = SpTextPrimary,
    surfaceVariant = SpSurfaceCard,
    onSurfaceVariant = SpTextSecondary,
    surfaceContainerLowest = SpBgPrimary,
    surfaceContainerLow = SpBgSecondary,
    surfaceContainer = SpSurfaceCard,
    surfaceContainerHigh = SpSurfaceElevated,
    surfaceContainerHighest = Color(0xFF2C2242),
    outline = SpSurfaceBorder,
    outlineVariant = Color(0xFF261D3B),
    error = SpError,
    onError = Color.White,
    errorContainer = SpErrorContainer,
    onErrorContainer = SpError
)

val SmartPriceShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartPriceTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = SmartPriceDarkColorScheme,
        typography = SmartPriceTypography,
        shapes = SmartPriceShapes,
        content = content
    )
}
