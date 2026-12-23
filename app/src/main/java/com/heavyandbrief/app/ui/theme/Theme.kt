package com.heavyandbrief.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HeavyBriefColorScheme = darkColorScheme(
    primary = VoltLime,
    onPrimary = VoltLimeOn,
    primaryContainer = VoltLimeDim,
    onPrimaryContainer = VoltLime,
    secondary = WarmUpAmber,
    onSecondary = WarmUpAmberOn,
    secondaryContainer = WarmUpAmberDim,
    onSecondaryContainer = WarmUpAmber,
    tertiary = LevelUpEmerald,
    onTertiary = ObsidianBg,
    tertiaryContainer = LevelUpEmeraldDim,
    onTertiaryContainer = LevelUpEmerald,
    error = DropSetCoral,
    onError = ObsidianBg,
    errorContainer = DropSetCoralDim,
    onErrorContainer = DropSetCoral,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = SlateMuted
)

@Composable
fun HeavyAndBriefTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HeavyBriefColorScheme,
        typography = HeavyBriefTypography,
        content = content
    )
}
