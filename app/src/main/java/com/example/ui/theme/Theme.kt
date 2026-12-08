package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

private val LightBroadsheetColors = lightColorScheme(
    primary = SaffronVermilion,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = AshokaIndigo,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = OnIndigoContainer,
    tertiary = EmeraldVerify,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = IvoryBackground,
    onBackground = EditorialInk,
    surface = IvorySurface,
    onSurface = EditorialInk,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = EditorialMutedInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFDFBF8),
    surfaceContainer = Color(0xFFF5F1EA),
    surfaceContainerHigh = IvorySurfaceHigh,
    outline = EditorialOutline,
    outlineVariant = EditorialOutlineSubtle,
    error = BreakingRedLight,
    onError = Color.White,
)

private val DarkBroadsheetColors = darkColorScheme(
    primary = CoralSaffronDark,
    onPrimary = Color(0xFF2B0801),
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = OnSaffronContainerDark,
    secondary = SkyIndigoDark,
    onSecondary = Color(0xFF0A1D38),
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = OnIndigoContainerDark,
    tertiary = MintVerifyDark,
    onTertiary = Color(0xFF052417),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = ObsidianBackground,
    onBackground = AlabasterInk,
    surface = ObsidianSurface,
    onSurface = AlabasterInk,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = AlabasterMutedInk,
    surfaceContainerLowest = Color(0xFF0C0F14),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = Color(0xFF1C212C),
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = BreakingRedDark,
    onError = Color(0xFF2E0404),
)

private val EditorialShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun BharatTodayTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isHindi: Boolean = false,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) DarkBroadsheetColors else LightBroadsheetColors
    val typography = remember(isHindi, fontScale) {
        buildBharatTodayTypography(isHindi = isHindi, scale = fontScale)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = EditorialShapes,
        content = content
    )
}
