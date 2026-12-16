package com.demo.mygate.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalMyGateColors = staticCompositionLocalOf { LightExtendedColors }

private val MyGateLightColorScheme = lightColorScheme(
    primary = ToggleDarkTealLight,
    onPrimary = Color.White,
    secondary = BadgeBlueLight,
    onSecondary = Color.White,
    tertiary = ViewMoreYellowLight,
    onTertiary = TextPrimaryLight,
    background = SurfaceCardLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceCardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SectionGapBgLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    error = BadgeRedLight,
    onError = Color.White,
)

private val MyGateDarkColorScheme = darkColorScheme(
    primary = ToggleDarkTealDark,
    onPrimary = TextPrimaryLight,
    secondary = BadgeBlueDark,
    onSecondary = TextPrimaryLight,
    tertiary = ViewMoreYellowDark,
    onTertiary = TextPrimaryLight,
    background = SectionGapBgDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceCardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = NoticeBeigeDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark,
    error = BadgeRedDark,
    onError = TextPrimaryLight,
)

@Composable
fun MyGateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MyGateDarkColorScheme else MyGateLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalMyGateColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MyGateTypography,
            content = content,
        )
    }
}

object MyGateThemeTokens {
    val colors: MyGateExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMyGateColors.current
}