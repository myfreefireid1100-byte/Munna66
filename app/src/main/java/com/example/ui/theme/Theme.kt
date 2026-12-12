package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class ExtendedColors(
    val emerald: Color,
    val emeraldContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val rose: Color,
    val roseContainer: Color,
    val onSurfaceFaint: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        emerald = EmeraldLight,
        emeraldContainer = EmeraldContainerLight,
        amber = AmberLight,
        amberContainer = AmberContainerLight,
        rose = RoseLight,
        roseContainer = RoseContainerLight,
        onSurfaceFaint = OnSurfaceFaintLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = PrimaryLight,
    secondary = PrimaryLight,
    onSecondary = Color.White,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = RoseLight,
    onError = Color.White,
    errorContainer = RoseContainerLight,
    onErrorContainer = RoseLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = Color(0xFF0B0E14),
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = PrimaryDark,
    secondary = PrimaryDark,
    onSecondary = Color(0xFF0B0E14),
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = RoseDark,
    onError = Color(0xFF0B0E14),
    errorContainer = RoseContainerDark,
    onErrorContainer = RoseDark
)

@Composable
fun SmsReceiverTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            emerald = EmeraldDark,
            emeraldContainer = EmeraldContainerDark,
            amber = AmberDark,
            amberContainer = AmberContainerDark,
            rose = RoseDark,
            roseContainer = RoseContainerDark,
            onSurfaceFaint = OnSurfaceFaintDark
        )
    } else {
        ExtendedColors(
            emerald = EmeraldLight,
            emeraldContainer = EmeraldContainerLight,
            amber = AmberLight,
            amberContainer = AmberContainerLight,
            rose = RoseLight,
            roseContainer = RoseContainerLight,
            onSurfaceFaint = OnSurfaceFaintLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

object AppColors {
    val extended: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}
