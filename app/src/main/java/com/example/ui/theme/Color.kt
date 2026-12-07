package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.domain.SlotMachineType

// Eclectic Boutique Arcade — Nocturnal Gallery & Obsidian Slate Core Palette
val VelvetAbyss = Color(0xFF070A12)
val VelvetCrimsonDeep = Color(0xFF0E1320)
val VelvetBurgundy = Color(0xFF171E30)
val VelvetBurgundyElevated = Color(0xFF222A42)
val ObsidianFelt = Color(0xFF090E18)
val ObsidianFeltCenter = Color(0xFF121A2B)

// Brushed Burnished Brass & Champagne Gold Metallic Tokens
val ChampagneGoldLight = Color(0xFFFFE699)
val ChampagneGold = Color(0xFFF4C84E)
val ChampagneGoldMid = Color(0xFFD49E24)
val ChampagneGoldDeep = Color(0xFF8C6208)
val AntiqueBronze = Color(0xFF5A3F10)

// Accent & Semantic Win Lighting
val EmeraldWin = Color(0xFF2ECC71)
val EmeraldWinDark = Color(0xFF145A32)
val MoltenAmber = Color(0xFFFF8C24)
val RubyEmber = Color(0xFFE63950)
val RubyGlow = Color(0xFFFF5266)
val SapphireLightning = Color(0xFF38BDF8)
val ElectricViolet = Color(0xFFC084FC)

// Typography & Surfaces
val IvoryText = Color(0xFFFFF9EE)
val WarmSilverText = Color(0xFFCDD6E4)
val MutedVelvetText = Color(0xFF8C97AE)
val SubtleGoldOutline = Color(0x55F4C84E)

// Sunken Coral Kingdom — 3-Tier Reef Frame Material Colors (Kelp -> Coral -> Sunken Gold)
val StrawFrameGold = Color(0xFF34D399)       // Tier 1: Bioluminescent Kelp Emerald
val StickFrameWood = Color(0xFFFF6B6B)       // Tier 2: Living Reef Coral Crimson
val BrickFrameCrimson = Color(0xFFF5C542)    // Tier 3: Sunken Gold Pearl Vault
val BrickMortarLight = Color(0xFFFFF1B8)     // Tier 3: Pearl Shimmer Highlight

// Per-Realm Mythic Nature Atmospheric Palettes
data class RealmVisualPalette(
    val backdropTop: Color,
    val backdropMid: Color,
    val backdropBottom: Color,
    val cardBorderAccent: Color,
    val cardGlowTint: Color,
    val reelSurfaceDark: Color,
    val reelSurfaceCenter: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
)

fun SlotMachineType.realmPalette(): RealmVisualPalette = when (this) {
    SlotMachineType.WOLF_FRAMES -> RealmVisualPalette(
        backdropTop = Color(0xFF04202C),
        backdropMid = Color(0xFF072B38),
        backdropBottom = Color(0xFF041219),
        cardBorderAccent = Color(0xFF2DD4BF),
        cardGlowTint = Color(0xFF0D9488),
        reelSurfaceDark = Color(0xFF031720),
        reelSurfaceCenter = Color(0xFF092A38),
        primaryAccent = Color(0xFF2DD4BF),
        secondaryAccent = Color(0xFFFF6B6B),
    )
    SlotMachineType.DRAGON_HOLD_SPIN -> RealmVisualPalette(
        backdropTop = Color(0xFF280D08),
        backdropMid = Color(0xFF1A0907),
        backdropBottom = Color(0xFF0D0404),
        cardBorderAccent = Color(0xFFFF7A26),
        cardGlowTint = Color(0xFFEA580C),
        reelSurfaceDark = Color(0xFF160705),
        reelSurfaceCenter = Color(0xFF29100B),
        primaryAccent = Color(0xFFFF7A26),
        secondaryAccent = Color(0xFF34D399),
    )
    SlotMachineType.IMPERIAL_WHEEL -> RealmVisualPalette(
        backdropTop = Color(0xFF1D0D2E),
        backdropMid = Color(0xFF140921),
        backdropBottom = Color(0xFF090512),
        cardBorderAccent = Color(0xFFF4C84E),
        cardGlowTint = Color(0xFFBE185D),
        reelSurfaceDark = Color(0xFF12071D),
        reelSurfaceCenter = Color(0xFF241036),
        primaryAccent = Color(0xFFF4C84E),
        secondaryAccent = Color(0xFFE63950),
    )
    SlotMachineType.ZEUS_CASCADES -> RealmVisualPalette(
        backdropTop = Color(0xFF0D1533),
        backdropMid = Color(0xFF131330),
        backdropBottom = Color(0xFF070918),
        cardBorderAccent = Color(0xFFC084FC),
        cardGlowTint = Color(0xFF38BDF8),
        reelSurfaceDark = Color(0xFF090F24),
        reelSurfaceCenter = Color(0xFF16183C),
        primaryAccent = Color(0xFF38BDF8),
        secondaryAccent = Color(0xFFC084FC),
    )
}
