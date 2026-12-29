package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ColorErrorSoft = androidx.compose.ui.graphics.Color(0xFFF6CACA)

private val GoldAndCoalColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = CoalNoir,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldOnContainer,
    secondary = GoldChampagne,
    onSecondary = CoalNoir,
    secondaryContainer = CoalCardHigh,
    onSecondaryContainer = CreamIvory,
    tertiary = StyleChaleureuseAccent,
    onTertiary = CoalNoir,
    background = CoalNoir,
    onBackground = CreamIvory,
    surface = CoalElevated,
    onSurface = CreamIvory,
    surfaceVariant = CoalCard,
    onSurfaceVariant = CreamMuted,
    surfaceContainerLowest = CoalDeep,
    surfaceContainerLow = CoalNoir,
    surfaceContainer = CoalElevated,
    surfaceContainerHigh = CoalCard,
    surfaceContainerHighest = CoalCardHigh,
    outline = CoalOutline,
    outlineVariant = CoalOutlineSubtle,
    error = StatusError,
    onError = CreamIvory,
    errorContainer = StatusErrorBg,
    onErrorContainer = ColorErrorSoft
)

@Composable
fun BeautizySawtTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
                @Suppress("DEPRECATION")
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                @Suppress("DEPRECATION")
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
            }
        }
    }

    MaterialTheme(
        colorScheme = GoldAndCoalColorScheme,
        typography = BeautizyTypography,
        shapes = BeautizyShapes,
        content = content
    )
}
