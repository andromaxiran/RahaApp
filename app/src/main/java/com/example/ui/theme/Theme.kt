package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RahaLightColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = DeepForestOnContainer,
    secondary = PeachSecondary,
    onSecondary = Color.White,
    secondaryContainer = PeachSecondaryContainer,
    onSecondaryContainer = DeepTerracottaOnContainer,
    tertiary = MistTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MistTertiaryContainer,
    onTertiaryContainer = DeepSlateOnContainer,
    background = WarmCreamBackground,
    onBackground = DeepSageInk,
    surface = WarmCreamBackground,
    onSurface = DeepSageInk,
    surfaceVariant = SoftSandContainer,
    onSurfaceVariant = MutedMossInk,
    surfaceContainerLowest = Color(0xFFFFFDF9),
    surfaceContainerLow = SoftSandLow,
    surfaceContainer = SoftSandContainer,
    surfaceContainerHigh = SoftSandHigh,
    outline = SageOutline,
    outlineVariant = SageOutlineVariant,
    error = WarmCoralAlert
)

private val RahaDarkColorScheme = darkColorScheme(
    primary = SagePrimaryDark,
    onPrimary = OnSagePrimaryDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = OnSageContainerDark,
    secondary = PeachSecondaryDark,
    onSecondary = OnPeachSecondaryDark,
    secondaryContainer = PeachContainerDark,
    onSecondaryContainer = OnPeachContainerDark,
    tertiary = MistTertiaryDark,
    onTertiary = Color(0xFF16292D),
    tertiaryContainer = MistContainerDark,
    onTertiaryContainer = OnMistContainerDark,
    background = DarkMossBackground,
    onBackground = WarmCreamInk,
    surface = DarkMossBackground,
    onSurface = WarmCreamInk,
    surfaceVariant = DarkMossContainer,
    onSurfaceVariant = SoftSageMutedInk,
    surfaceContainerLowest = Color(0xFF111714),
    surfaceContainerLow = DarkMossLow,
    surfaceContainer = DarkMossContainer,
    surfaceContainerHigh = DarkMossHigh,
    outline = SageOutlineDark,
    outlineVariant = SageOutlineVariantDark,
    error = Color(0xFFEF9A8A)
)

val RahaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RahaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RahaDarkColorScheme else RahaLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RahaTypography,
            shapes = RahaShapes,
            content = content
        )
    }
}
