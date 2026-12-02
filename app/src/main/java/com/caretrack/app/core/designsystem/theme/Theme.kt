package com.caretrack.app.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = OnTealPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = OnTealContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSlateContainerLight,
    tertiary = IndigoTertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = IndigoContainerLight,
    onTertiaryContainer = Color(0xFF1E1B4B),
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = StatusAlertFgLight,
    onError = Color.White,
    errorContainer = StatusAlertBgLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSlateContainerDark,
    tertiary = IndigoTertiaryDark,
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = IndigoContainerDark,
    onTertiaryContainer = Color(0xFFE0E7FF),
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = StatusAlertFgDark,
    onError = Color(0xFF450A0A),
    errorContainer = StatusAlertBgDark,
    onErrorContainer = Color(0xFFFEE2E2)
)

data class CareTrackExtendedColors(
    val isDark: Boolean,
    val statusNormalFg: Color,
    val statusNormalBg: Color,
    val statusElevatedFg: Color,
    val statusElevatedBg: Color,
    val statusAlertFg: Color,
    val statusAlertBg: Color,
    val heartRateContainer: Color,
    val bloodPressureContainer: Color,
    val spo2Container: Color,
    val weightContainer: Color
)

private val LightExtendedColors = CareTrackExtendedColors(
    isDark = false,
    statusNormalFg = StatusNormalFgLight,
    statusNormalBg = StatusNormalBgLight,
    statusElevatedFg = StatusElevatedFgLight,
    statusElevatedBg = StatusElevatedBgLight,
    statusAlertFg = StatusAlertFgLight,
    statusAlertBg = StatusAlertBgLight,
    heartRateContainer = HeartRateContainerLight,
    bloodPressureContainer = BloodPressureContainerLight,
    spo2Container = Spo2ContainerLight,
    weightContainer = WeightContainerLight
)

private val DarkExtendedColors = CareTrackExtendedColors(
    isDark = true,
    statusNormalFg = StatusNormalFgDark,
    statusNormalBg = StatusNormalBgDark,
    statusElevatedFg = StatusElevatedFgDark,
    statusElevatedBg = StatusElevatedBgDark,
    statusAlertFg = StatusAlertFgDark,
    statusAlertBg = StatusAlertBgDark,
    heartRateContainer = HeartRateContainerDark,
    bloodPressureContainer = BloodPressureContainerDark,
    spo2Container = Spo2ContainerDark,
    weightContainer = WeightContainerDark
)

val LocalCareTrackColors = staticCompositionLocalOf { LightExtendedColors }

object CareTrackTheme {
    val extendedColors: CareTrackExtendedColors
        @Composable
        get() = LocalCareTrackColors.current
}

@Composable
fun CareTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalCareTrackColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CareTrackTypography,
            shapes = CareTrackShapes,
            content = content
        )
    }
}
