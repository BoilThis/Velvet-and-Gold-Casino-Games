package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VelvetGoldColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = VelvetAbyss,
    primaryContainer = ChampagneGoldDeep,
    onPrimaryContainer = IvoryText,
    secondary = RubyEmber,
    onSecondary = IvoryText,
    secondaryContainer = VelvetBurgundyElevated,
    onSecondaryContainer = ChampagneGoldLight,
    tertiary = EmeraldWin,
    onTertiary = VelvetAbyss,
    background = VelvetCrimsonDeep,
    onBackground = IvoryText,
    surface = VelvetBurgundy,
    onSurface = IvoryText,
    surfaceVariant = VelvetBurgundyElevated,
    onSurfaceVariant = WarmSilverText,
    outline = SubtleGoldOutline,
    outlineVariant = AntiqueBronze,
    error = RubyGlow,
    onError = VelvetAbyss,
)

@Composable
fun VelvetGoldTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VelvetGoldColorScheme,
        typography = VelvetGoldTypography,
        content = content,
    )
}
