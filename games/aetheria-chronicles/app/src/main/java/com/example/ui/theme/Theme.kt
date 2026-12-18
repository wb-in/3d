package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AetheriaDarkColorScheme = darkColorScheme(
    primary = CrownGold,
    onPrimary = ObsidianVoid,
    primaryContainer = CrownGoldDim,
    onPrimaryContainer = ParchmentLight,
    secondary = AetherCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = AetherCyanDeep,
    onSecondaryContainer = ParchmentLight,
    tertiary = VioletArcane,
    onTertiary = ParchmentLight,
    background = ObsidianVoid,
    onBackground = ParchmentLight,
    surface = ObsidianSurface,
    onSurface = ParchmentLight,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistMuted,
    outline = SlateBorder,
    error = CrimsonDanger,
    onError = ParchmentLight,
)

@Composable
fun AetheriaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AetheriaDarkColorScheme,
        typography = AetheriaTypography,
        content = content,
    )
}
