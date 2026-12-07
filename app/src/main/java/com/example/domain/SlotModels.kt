package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

enum class JackpotTier(val label: String) {
    MINI("MINI"),
    MINOR("MINOR"),
    MAJOR("MAJOR"),
    GRAND("GRAND"),
}

enum class Denomination(
    val cents: Long,
    val label: String,
    val betLadderCents: List<Long>,
    val miniCents: Long,
    val minorCents: Long,
) {
    ONE_CENT(
        cents = 1L,
        label = "1¢",
        betLadderCents = listOf(50L, 100L, 150L, 250L, 500L),
        miniCents = 1_000L,    // $10.00
        minorCents = 5_000L,   // $50.00
    ),
    TWO_CENT(
        cents = 2L,
        label = "2¢",
        betLadderCents = listOf(100L, 200L, 300L, 500L, 1_000L),
        miniCents = 2_000L,    // $20.00
        minorCents = 10_000L,  // $100.00
    ),
    FIVE_CENT(
        cents = 5L,
        label = "5¢",
        betLadderCents = listOf(250L, 500L, 750L, 1_250L, 2_500L),
        miniCents = 5_000L,    // $50.00
        minorCents = 25_000L,  // $250.00
    ),
    TEN_CENT(
        cents = 10L,
        label = "10¢",
        betLadderCents = listOf(500L, 1_000L, 1_500L, 2_500L, 5_000L),
        miniCents = 10_000L,   // $100.00
        minorCents = 50_000L,  // $500.00
    ),
    ONE_DOLLAR(
        cents = 100L,
        label = "$1",
        betLadderCents = listOf(1_000L, 2_500L, 5_000L, 10_000L),
        miniCents = 17_000L,   // $170.00
        minorCents = 85_000L,  // $850.00
    ),
}

enum class SlotMachineType(
    val id: String,
    val title: String,
    val subtitle: String,
    val mechanicBadge: String,
    val bonusHookLine: String,
    val payStyleLabel: String,
    val volatilityRating: Int, // 1..5
    val gridCols: Int,
    val gridRows: Int,
    @DrawableRes val bannerResId: Int,
    val metamorphicTitle: String,
    val rulesBullets: List<String>,
) {
    WOLF_FRAMES(
        id = "wolf_frames",
        title = "Sunken Coral Kingdom",
        subtitle = "Cash Pearls • Golden Manta Collect • 10× Tidal Trail",
        mechanicBadge = "PEARL CASH COLLECT",
        bonusHookLine = "3+ Mantas → 10–20 Free Spins • Sweep Cash & Jackpot Pearls up to 10×",
        payStyleLabel = "243 WAYS",
        volatilityRating = 4,
        gridCols = 5,
        gridRows = 3,
        bannerResId = R.drawable.banner_coral_kingdom_1796587620240,
        metamorphicTitle = "TIDAL TRAIL",
        rulesBullets = listOf(
            "Clean 5×3, 243 Ways to Win! Treasure Pearls display instant dollar prizes right on the reels.",
            "Land 3, 4, or 5 Electric Mantas anywhere to trigger 10, 15, or 20 Pearl Cash-Collect Free Spins!",
            "Inside Free Spins, Golden Manta Wilds sweep up EVERY Cash Pearl and Mini, Minor, Major, or Grand Jackpot Pearl on screen!",
            "Every 4 Golden Mantas collected level up the Tidal Trail: +10 Free Spins and 2× → 3× → 10× Pearl Multiplier!",
        ),
    ),
    DRAGON_HOLD_SPIN(
        id = "dragon_hold_spin",
        title = "Obsidian Magma Core",
        subtitle = "Triple Cauldrons • 6-Row Cavern • Geode Orbs",
        mechanicBadge = "TRIPLE CAULDRONS",
        bonusHookLine = "3 Lava Cauldrons • Expanding 6-Row Hold & Spin • Match-3 Vault",
        payStyleLabel = "25 LINES",
        volatilityRating = 4,
        gridCols = 5,
        gridRows = 3,
        bannerResId = R.drawable.banner_magma_core_1796587621746,
        metamorphicTitle = "3 CAULDRONS",
        rulesBullets = listOf(
            "25 fixed paylines beneath 3 glowing Lava Cauldrons: Magma (6-Row Cavern), Geode (Power Orbs), and Molten Gold (Jackpot Pick).",
            "Trigger 1, 2, or ALL 3 Cauldrons together! Magma shatters Obsidian Chain locks at 8, 12, and 16 locked Magma Orbs.",
            "Geode Power Orbs spawn 2× Forge Boosters, +ALL Eruptions, Solar Collectors, and +1 Max Respin Hearts!",
            "Molten Gold Cauldron unlocks the interactive 12-Coin Match-3 Jackpot Pick for Mini, Minor, Major, or Grand!",
        ),
    ),
    IMPERIAL_WHEEL(
        id = "imperial_wheel",
        title = "Venetian Masquerade",
        subtitle = "Pick-3 Velvet Masks • 2-Tier Clocktower Wheel",
        mechanicBadge = "CLOCKTOWER WHEEL",
        bonusHookLine = "Pick-3 Masks • Multi-Pointer Clock Wheel • Choice Free Spins",
        payStyleLabel = "243 WAYS",
        volatilityRating = 4,
        gridCols = 5,
        gridRows = 3,
        bannerResId = R.drawable.banner_venetian_masquerade_1796587624023,
        metamorphicTitle = "GRAND CANAL",
        rulesBullets = listOf(
            "243 Ways to Win with stacked 2×, 3×, and 5× Filigree Mask Multi-Wilds.",
            "3+ Clocktower Scatters launch Pick-3 Velvet Masks to arm up to 3 active Wheel Pointers and 2×–5× Gala Multipliers!",
            "Land on PALAZZO ↑ to enter the Inner Astral Clock Wheel for massive gilded cash or Jackpots.",
            "Winning Free Spins opens the Masquerade Picker: 8 Canal Spins, 6 Carnival Spins, or 4 Grand Palazzo Expanding-Reel Wild Spins!",
        ),
    ),
    ZEUS_CASCADES(
        id = "zeus_cascades",
        title = "Moonlit Alchemy Bloom",
        subtitle = "6×5 Cascades • 12 Free Spins • Elixir Multiplier",
        mechanicBadge = "ELIXIR MULT",
        bonusHookLine = "6×5 Gravity Cascades • Persistent Elixir Chalice Multiplier",
        payStyleLabel = "PAY ANYWHERE",
        volatilityRating = 5,
        gridCols = 6,
        gridRows = 5,
        bannerResId = R.drawable.banner_alchemy_bloom_1796587623392,
        metamorphicTitle = "ELIXIR CHALICE",
        rulesBullets = listOf(
            "8+ matching botanical gems or potions anywhere on the 6×5 conservatory grid shatter and tumble under gravity.",
            "4+ Alchemist's Chalices trigger Moonlit Free Spins with a Volatility Picker (12 spins at 1×, 8 at 3×, or 5 at 8×)!",
            "During Free Spins, every winning cascade with 2×–100× Arcane Orbs permanently charges your Elixir Chalice Global Multiplier!",
            "Land 4+ Alchemist's Chalices during Free Spins for +5 Extra Free Spins.",
        ),
    ),
    ;

    fun allSymbols(): List<SlotSymbol> = SlotSymbol.entries.filter { it.machine == this }

    fun defaultFallbackSymbol(): SlotSymbol = when (this) {
        WOLF_FRAMES -> SlotSymbol.WOLF_BRICKS
        DRAGON_HOLD_SPIN -> SlotSymbol.DRAGON_INGOT
        IMPERIAL_WHEEL -> SlotSymbol.IMPERIAL_CHIPS
        ZEUS_CASCADES -> SlotSymbol.ZEUS_RUBY
    }

    fun scatterTeaseLabel(): String = when (this) {
        WOLF_FRAMES -> "1 MORE MANTA → FREE SPINS!"
        DRAGON_HOLD_SPIN -> "1 MORE ORB → MAGMA CAVERN!"
        IMPERIAL_WHEEL -> "1 MORE CLOCK → MASK PICK!"
        ZEUS_CASCADES -> "1 MORE CHALICE → FREE SPINS!"
    }

    fun bonusGuideEntries(): List<CabinetBonusGuideEntry> = when (this) {
        WOLF_FRAMES -> listOf(
            CabinetBonusGuideEntry(
                title = "Cash & Jackpot Pearls",
                badge = "VISIBLE PRIZES",
                triggerIconResId = R.drawable.sym_coral_pearl,
                heroPropResId = R.drawable.prop_coral_pearl_vault,
                howToTrigger = "Cash Pearls appear on every spin; Jackpot Pearls join during Free Spins.",
                howItPlays = "Each Treasure Pearl shows a real cash value right on the icon (1× to 50× bet). Inside Free Spins, special gilded Mini, Minor, Major, and Grand Jackpot Pearls can also land!",
                topReward = "Grand Progressive Jackpot Pearl",
                accentHex = 0xFFF5C542,
            ),
            CabinetBonusGuideEntry(
                title = "Golden Manta Collector",
                badge = "3+ MANTAS → 10–20 SPINS",
                triggerIconResId = R.drawable.sym_coral_manta,
                heroPropResId = R.drawable.prop_coral_tidal_manta,
                howToTrigger = "Land 3, 4, or 5 Electric Mantas anywhere for 10, 15, or 20 Free Spins.",
                howItPlays = "During Free Spins, Golden Manta Wilds sweep up EVERY Cash & Jackpot Pearl on the reels! Land 2+ Mantas together and each Manta collects the entire board again — plus watch for Tidal Surge rescue waves when a Manta lands alone!",
                topReward = "Multi-Manta Full-Board Cash Sweeps",
                accentHex = 0xFF2DD4BF,
            ),
            CabinetBonusGuideEntry(
                title = "4-Stage Tidal Trail",
                badge = "EVERY 4 MANTAS",
                triggerIconResId = R.drawable.sym_coral_vault,
                heroPropResId = R.drawable.prop_coral_reef_arch,
                howToTrigger = "Every Golden Manta that lands during Free Spins fills 1 pip on the Trail above the reels.",
                howItPlays = "Collect 4 Mantas for 2× Pearl Cash + 10 Extra Spins, 8 Mantas for 3× Cash + 10 Extra Spins, and 12 Mantas for 10× Abyssal Frenzy + 10 Extra Spins!",
                topReward = "10× Cash Multiplier + 30 Extra Spins",
                accentHex = 0xFF38BDF8,
            ),
        )
        DRAGON_HOLD_SPIN -> listOf(
            CabinetBonusGuideEntry(
                title = "Magma Cavern 6-Row Expand",
                badge = "CRIMSON CAULDRON",
                triggerIconResId = R.drawable.sym_magma_orb,
                heroPropResId = R.drawable.prop_magma_cauldron_crimson,
                howToTrigger = "Land 6+ Magma Orbs or erupt the Crimson Cauldron.",
                howItPlays = "Locked orbs reset respins to 3. Collect 8, 12, and 16 orbs to shatter Obsidian Chains and unlock Rows 4, 5, and 6 — fill every unlocked spot for GRAND!",
                topReward = "Full-Cavern Grand Progressive",
                accentHex = 0xFFFF6A2B,
            ),
            CabinetBonusGuideEntry(
                title = "Geode Power Orbs",
                badge = "EMERALD CAULDRON",
                triggerIconResId = R.drawable.sym_magma_collector,
                heroPropResId = R.drawable.prop_magma_cauldron_emerald,
                howToTrigger = "Activate the Emerald Geode Cauldron (solo or combined!).",
                howItPlays = "Spawns 4 special orbs during Hold & Spin: 2× Forge (doubles 3 orbs), +ALL Erupt (adds value to every orb), Solar Collector (absorbs all orbs), and +1 Max Heart (4 respins!).",
                topReward = "Stacking 2× Boosts & Collectors",
                accentHex = 0xFF34D399,
            ),
            CabinetBonusGuideEntry(
                title = "Molten Gold Jackpot Pick",
                badge = "GOLD CAULDRON",
                triggerIconResId = R.drawable.prop_masq_coin,
                heroPropResId = R.drawable.prop_magma_cauldron_gold,
                howToTrigger = "Erupt the Molten Gold Cauldron (or win it mid-bonus).",
                howItPlays = "Flip gilded medallions in a 12-coin vault until you match 3 of the same Jackpot tier — watch for Wild Crowns that count for every tier!",
                topReward = "Guaranteed Mini, Minor, Major, or Grand",
                accentHex = 0xFFF4D078,
            ),
        )
        IMPERIAL_WHEEL -> listOf(
            CabinetBonusGuideEntry(
                title = "Pick-3 Velvet Masks",
                badge = "3+ CLOCKTOWERS",
                triggerIconResId = R.drawable.sym_masq_wheel,
                heroPropResId = R.drawable.prop_masq_mask,
                howToTrigger = "Land 3+ Clocktower Scatters on any spin.",
                howItPlays = "Pick 3 masks before spinning the wheel to arm up to 3 active Wheel Pointers, 2×–5× Gala Multipliers, and extra Palazzo ↑ Upgrade wedges!",
                topReward = "3 Simultaneous Pointers × 5× Gala",
                accentHex = 0xFFFB7185,
            ),
            CabinetBonusGuideEntry(
                title = "2-Tier Venetian Clock Wheel",
                badge = "ARMED BY MASKS",
                triggerIconResId = R.drawable.sym_masq_crown,
                heroPropResId = R.drawable.sym_masq_wheel,
                howToTrigger = "Launches immediately after your 3 Velvet Mask picks.",
                howItPlays = "Every active pointer awards its Outer Wheel slice multiplied by your Gala Multiplier. Hit PALAZZO ↑ to climb onto the Sovereign Inner Wheel for 12×–35×, Major & Grand!",
                topReward = "Inner Astral Wheel + Grand Jackpot",
                accentHex = 0xFFF5C542,
            ),
            CabinetBonusGuideEntry(
                title = "Masquerade Volatility Spins",
                badge = "CHOOSE YOUR RISK",
                triggerIconResId = R.drawable.sym_masq_wild,
                heroPropResId = R.drawable.sym_masq_wild,
                howToTrigger = "Land on Free Spins on the Clocktower Wheel (or Feature Buy).",
                howItPlays = "Choose 8 Canal Spins (Sticky 2×–3× Wilds), 6 Carnival Spins (Sticky 3×–5× Wilds), or 4 Grand Palazzo VIP Spins (Full-Reel Expanding Gold Wilds!).",
                topReward = "Full-Reel Expanding Gold Wilds",
                accentHex = 0xFFC084FC,
            ),
        )
        ZEUS_CASCADES -> listOf(
            CabinetBonusGuideEntry(
                title = "6×5 Pay-Anywhere Cascades",
                badge = "EVERY SPIN",
                triggerIconResId = R.drawable.sym_alch_astrolabe,
                heroPropResId = R.drawable.sym_alch_elixir,
                howToTrigger = "Land 8+ matching botanical icons anywhere on the 6×5 grid.",
                howItPlays = "Winning clusters glow and shatter while fresh symbols tumble down under gravity — chain multiple cascades on a single spin!",
                topReward = "Chain Cascades + 100× Orbs",
                accentHex = 0xFF38BDF8,
            ),
            CabinetBonusGuideEntry(
                title = "Moonlit Volatility Picker",
                badge = "4+ CHALICES",
                triggerIconResId = R.drawable.sym_alch_chalice,
                heroPropResId = R.drawable.prop_alchemy_chalice,
                howToTrigger = "Land 4+ Alchemist's Chalices anywhere on the 6×5 grid.",
                howItPlays = "Pick your starting style: 12 Conservatory Spins (Start 1×), 8 Starbloom Spins (Start 3×), or 5 Philosopher Spins (Start 8×!). Land 4+ Chalices mid-bonus for +5 Spins.",
                topReward = "8× Instant Starting Multiplier",
                accentHex = 0xFFC084FC,
            ),
            CabinetBonusGuideEntry(
                title = "Persistent Elixir Chalice",
                badge = "FREE SPINS ENGINE",
                triggerIconResId = R.drawable.sym_alch_orb,
                heroPropResId = R.drawable.prop_alchemy_chalice,
                howToTrigger = "Land any 2×–100× Arcane Orb on a winning Free Spin cascade.",
                howItPlays = "Every Arcane Orb permanently adds to your Elixir Chalice Global Multiplier for ALL remaining Free Spins — and multiplies that entire spin's cascade total!",
                topReward = "Unlimited Snowballing Multiplier",
                accentHex = 0xFFF4D078,
            ),
        )
    }
}

data class CabinetBonusGuideEntry(
    val title: String,
    val badge: String,
    @DrawableRes val triggerIconResId: Int,
    @DrawableRes val heroPropResId: Int,
    val howToTrigger: String,
    val howItPlays: String,
    val topReward: String,
    val accentHex: Long,
)

enum class SymbolTier { LOW, PREMIUM, SPECIAL }

enum class SymbolMotionProfile {
    SPIN_CONTINUOUS,
    CHARACTER_ALIVE,
    SWAY_PENDULUM,
    ENERGY_PULSE,
    GLOSSY_SHEEN,
}

enum class SlotSymbol(
    val machine: SlotMachineType,
    val shortLabel: String,
    val tier: SymbolTier,
    val motionProfile: SymbolMotionProfile,
    @DrawableRes val iconResId: Int,
    val pay3: Double, // 3-of-a-kind (or 8-9 in Alchemy)
    val pay4: Double, // 4-of-a-kind (or 10-11 in Alchemy)
    val pay5: Double, // 5-of-a-kind (or 12+ in Alchemy)
) {
    // --- SUNKEN CORAL KINGDOM (Bioluminescent Underwater Reef Theme) ---
    WOLF_STRAW(SlotMachineType.WOLF_FRAMES, "KELP", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_coral_kelp, 0.12, 0.30, 0.85),
    WOLF_STICKS(SlotMachineType.WOLF_FRAMES, "NAUTILUS", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_coral_shell, 0.14, 0.35, 1.00),
    WOLF_BRICKS(SlotMachineType.WOLF_FRAMES, "CORAL", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_coral_branch, 0.16, 0.42, 1.25),
    WOLF_HAMMER(SlotMachineType.WOLF_FRAMES, "COMPASS", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_coral_compass, 0.20, 0.55, 1.60),
    WOLF_BLUEPRINT(SlotMachineType.WOLF_FRAMES, "STARFISH", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_coral_starfish, 0.24, 0.65, 2.00),
    PIG_TOOLBOX(SlotMachineType.WOLF_FRAMES, "AMPHORA", SymbolTier.PREMIUM, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_coral_amphora, 0.40, 1.10, 3.20),
    PIG_FOREMAN(SlotMachineType.WOLF_FRAMES, "JELLYFISH", SymbolTier.PREMIUM, SymbolMotionProfile.CHARACTER_ALIVE, R.drawable.sym_coral_jellyfish, 0.55, 1.50, 4.50),
    GOLD_MENSION(SlotMachineType.WOLF_FRAMES, "SHRINE", SymbolTier.PREMIUM, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_coral_vault, 0.85, 2.40, 7.50),
    WOLF_WILD(SlotMachineType.WOLF_FRAMES, "WILD", SymbolTier.SPECIAL, SymbolMotionProfile.CHARACTER_ALIVE, R.drawable.sym_coral_wild, 1.00, 3.00, 10.00),
    HARD_HAT(SlotMachineType.WOLF_FRAMES, "PEARL", SymbolTier.SPECIAL, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_coral_pearl, 0.0, 0.0, 0.0),
    BUZZSAW(SlotMachineType.WOLF_FRAMES, "MANTA", SymbolTier.SPECIAL, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_coral_manta, 0.0, 0.0, 0.0),

    // --- OBSIDIAN MAGMA CORE (Subterranean Volcanic Cavern Theme) ---
    DRAGON_LANTERN(SlotMachineType.DRAGON_HOLD_SPIN, "BASALT", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_magma_basalt, 0.12, 0.30, 0.85),
    DRAGON_INGOT(SlotMachineType.DRAGON_HOLD_SPIN, "SULFUR", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_magma_sulfur, 0.14, 0.35, 1.00),
    DRAGON_FAN(SlotMachineType.DRAGON_HOLD_SPIN, "OBSIDIAN", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_magma_obsidian, 0.16, 0.42, 1.25),
    DRAGON_KOI(SlotMachineType.DRAGON_HOLD_SPIN, "SALAMANDER", SymbolTier.LOW, SymbolMotionProfile.CHARACTER_ALIVE, R.drawable.sym_magma_salamander, 0.20, 0.55, 1.60),
    DRAGON_FIRECRACKERS(SlotMachineType.DRAGON_HOLD_SPIN, "LANTERN", SymbolTier.LOW, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_magma_lantern, 0.24, 0.65, 2.00),
    JADE_COIN(SlotMachineType.DRAGON_HOLD_SPIN, "GEODE", SymbolTier.PREMIUM, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_magma_geode, 0.45, 1.25, 3.50),
    GOLDEN_LOTUS(SlotMachineType.DRAGON_HOLD_SPIN, "FEATHER", SymbolTier.PREMIUM, SymbolMotionProfile.CHARACTER_ALIVE, R.drawable.sym_magma_feather, 0.60, 1.65, 5.00),
    EMPEROR_SEAL(SlotMachineType.DRAGON_HOLD_SPIN, "CORE CROWN", SymbolTier.PREMIUM, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_magma_crown, 0.90, 2.60, 8.50),
    DRAGON_WILD(SlotMachineType.DRAGON_HOLD_SPIN, "WILD", SymbolTier.SPECIAL, SymbolMotionProfile.CHARACTER_ALIVE, R.drawable.sym_magma_wild, 1.10, 3.50, 12.00),
    FIREBALL_ORB(SlotMachineType.DRAGON_HOLD_SPIN, "MAGMA ORB", SymbolTier.SPECIAL, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_magma_orb, 0.0, 0.0, 0.0),

    // --- VENETIAN MASQUERADE (Candlelit Midnight Grand Canal Theme) ---
    IMPERIAL_CHERRIES(SlotMachineType.IMPERIAL_WHEEL, "ROSE", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_masq_rose, 0.12, 0.30, 0.85),
    IMPERIAL_CHIPS(SlotMachineType.IMPERIAL_WHEEL, "WAX SEAL", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_masq_seal, 0.14, 0.35, 1.00),
    IMPERIAL_HORSESHOE(SlotMachineType.IMPERIAL_WHEEL, "PLUME FAN", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_masq_fan, 0.16, 0.42, 1.25),
    IMPERIAL_DICE(SlotMachineType.IMPERIAL_WHEEL, "GOBLET", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_masq_goblet, 0.20, 0.55, 1.60),
    IMPERIAL_CHAMPAGNE(SlotMachineType.IMPERIAL_WHEEL, "GONDOLA", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_masq_gondola, 0.24, 0.65, 2.00),
    RUBY_BAR(SlotMachineType.IMPERIAL_WHEEL, "HARLEQUIN", SymbolTier.PREMIUM, SymbolMotionProfile.CHARACTER_ALIVE, R.drawable.sym_masq_harlequin, 0.42, 1.15, 3.40),
    GOLDEN_BELL(SlotMachineType.IMPERIAL_WHEEL, "VIOLIN", SymbolTier.PREMIUM, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_masq_violin, 0.60, 1.70, 5.20),
    TRIPLE_SEVEN(SlotMachineType.IMPERIAL_WHEEL, "CROWN", SymbolTier.PREMIUM, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_masq_crown, 0.95, 2.80, 9.50),
    MULTI_WILD(SlotMachineType.IMPERIAL_WHEEL, "WILD", SymbolTier.SPECIAL, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_masq_wild, 1.20, 3.80, 12.50),
    WHEEL_SCATTER(SlotMachineType.IMPERIAL_WHEEL, "CLOCKWHEEL", SymbolTier.SPECIAL, SymbolMotionProfile.SPIN_CONTINUOUS, R.drawable.sym_masq_wheel, 0.0, 0.0, 0.0),

    // --- MOONLIT ALCHEMY BLOOM (Enchanted Starlit Botanical Conservatory Theme) ---
    ZEUS_RUBY(SlotMachineType.ZEUS_CASCADES, "MOONSTONE", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_alch_moonstone, 0.12, 0.30, 0.85),
    ZEUS_SAPPHIRE(SlotMachineType.ZEUS_CASCADES, "DEWDROP", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_alch_dewdrop, 0.14, 0.35, 1.00),
    ZEUS_AMETHYST(SlotMachineType.ZEUS_CASCADES, "STARBLOOM", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_alch_starbloom, 0.16, 0.42, 1.25),
    ZEUS_LAUREL(SlotMachineType.ZEUS_CASCADES, "MORTAR", SymbolTier.LOW, SymbolMotionProfile.GLOSSY_SHEEN, R.drawable.sym_alch_mortar, 0.20, 0.55, 1.60),
    ZEUS_SANDALS(SlotMachineType.ZEUS_CASCADES, "CRESCENT", SymbolTier.LOW, SymbolMotionProfile.SWAY_PENDULUM, R.drawable.sym_alch_crescent, 0.24, 0.65, 2.00),
    EMERALD_CHALICE(SlotMachineType.ZEUS_CASCADES, "ELIXIR", SymbolTier.PREMIUM, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_alch_elixir, 0.55, 1.40, 4.20),
    GOLD_RING(SlotMachineType.ZEUS_CASCADES, "ASTROLABE", SymbolTier.PREMIUM, SymbolMotionProfile.SPIN_CONTINUOUS, R.drawable.sym_alch_astrolabe, 0.75, 2.00, 6.20),
    HOURGLASS(SlotMachineType.ZEUS_CASCADES, "MIST GLASS", SymbolTier.PREMIUM, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_alch_hourglass, 1.10, 3.10, 9.50),
    ZEUS_CROWN(SlotMachineType.ZEUS_CASCADES, "CHALICE", SymbolTier.PREMIUM, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_alch_chalice, 1.80, 5.20, 16.00),
    LIGHTNING_ORB(SlotMachineType.ZEUS_CASCADES, "ARCANE ORB", SymbolTier.SPECIAL, SymbolMotionProfile.ENERGY_PULSE, R.drawable.sym_alch_orb, 0.0, 0.0, 0.0),
}

enum class WolfFrameLevel(val level: Int, val label: String) {
    NONE(0, ""),
    STRAW(1, "KELP"),
    STICK(2, "CORAL"),
    BRICK(3, "VAULT");

    fun upgraded(): WolfFrameLevel = when (this) {
        NONE -> STRAW
        STRAW -> STICK
        STICK -> BRICK
        BRICK -> BRICK
    }

    companion object {
        fun fromInt(value: Int): WolfFrameLevel = entries.firstOrNull { it.level == value } ?: NONE
    }
}

enum class DragonPotType(val label: String, val shortTitle: String, val accentHex: Long) {
    CRIMSON_EXPAND("MAGMA CAVERN", "EXPAND 5×6", 0xFFFF6B1A),
    JADE_POWER_ORBS("GEODE ORBS", "POWER ORBS", 0xFF34D399),
    GOLD_JACKPOT_PICK("MOLTEN GOLD", "JACKPOT PICK", 0xFFF4D078),
}

enum class DragonPowerOrbType(val badge: String, val accentHex: Long) {
    NONE("", 0xFFF59E0B),
    DOUBLE_BOOSTER("2× FORGE", 0xFF34D399),
    PAYER("+ALL ERUPT", 0xFF38BDF8),
    COLLECTOR("COLLECT", 0xFFF4D078),
    EXTRA_SPIN_HEART("+1 MAX", 0xFFFB7185),
}

data class SlotCell(
    val symbol: SlotSymbol,
    val orbCents: Long = 0L,
    val orbJackpot: JackpotTier? = null,
    val isCollectorOrb: Boolean = false,
    val powerOrbType: DragonPowerOrbType = if (isCollectorOrb) DragonPowerOrbType.COLLECTOR else DragonPowerOrbType.NONE,
    val multiplierValue: Int = 1,
    val isCoralCollector: Boolean = false,
) {
    @DrawableRes
    fun resolvedDrawableRes(): Int {
        return when {
            (isCollectorOrb || powerOrbType == DragonPowerOrbType.COLLECTOR) && symbol == SlotSymbol.FIREBALL_ORB ->
                R.drawable.sym_magma_collector
            isCoralCollector && symbol == SlotSymbol.BUZZSAW ->
                R.drawable.prop_coral_tidal_manta
            else -> symbol.iconResId
        }
    }
}

data class WinLineHit(
    val label: String,
    val cellIndices: Set<Int>,
    val payoutCents: Long,
    val multiplierApplied: Int = 1,
)

enum class WinCelebrationTier(val headline: String) {
    NONE(""),
    SUB_BET(""),
    REGULAR("WIN"),
    BIG("BIG WIN"),
    MEGA("MEGA WIN"),
    SUPER_MEGA("SUPER MEGA WIN"),
    JACKPOT("JACKPOT!"),
}

enum class WolfWheelOutcome(
    val label: String,
    val accentHex: Long,
    val isSuperExpanded: Boolean = false,
) {
    BUZZSAW_SLICE("MANTA CURRENT", 0xFF2DD4BF),
    MEGA_HAT_3X3("GIANT PEARL 3×3", 0xFFFF9F1C),
    MANSION_FEATURE("GOLDEN PEARL VAULTS", 0xFFD49E24),
    SUPER_WHEEL_UPGRADE("ABYSSAL WHEEL ↑", 0xFFF4D078),
    SUPER_BUZZSAW("SUPER MANTA 5×6", 0xFF2DD4BF, isSuperExpanded = true),
    SUPER_MEGA_HAT("SUPER PEARL 5×6", 0xFFFF9F1C, isSuperExpanded = true),
    SUPER_MANSIONS("SUPER VAULTS 5×6", 0xFFD49E24, isSuperExpanded = true),
    CASH_15X("15× TREASURE", 0xFF2ECC71),
    MINI_JACKPOT("MINI JACKPOT", 0xFF38BDF8),
    MINOR_JACKPOT("MINOR JACKPOT", 0xFFA855F7),
    MAJOR_JACKPOT("MAJOR JACKPOT", 0xFFF5C542),
    GRAND_JACKPOT("GRAND JACKPOT", 0xFFFF4D5A),
}

enum class WolfBlowDownWave(val label: String, val buttonLabel: String) {
    STRAW("WAVE 1 • KELP RIPPLE", "BURST KELP PODS"),
    STICK("WAVE 2 • CORAL SWELL", "SURGE CORAL ARCHES"),
    BRICK("WAVE 3 • PEARL VAULTS", "OPEN NEXT VAULT"),
}

enum class WheelThemeStyle {
    CORAL_REEF,
    VENETIAN_PALAZZO,
    BOUTIQUE_DAILY,
}

data class WheelSliceSpec(
    val id: String,
    val label: String,
    val subLabel: String = "",
    val colorArgb: Long,
    val weight: Int,
    @DrawableRes val iconResId: Int = 0,
)

data class WolfHouseReveal(
    val cellIndex: Int,
    val frameLevel: WolfFrameLevel,
    val prizeCents: Long,
    val jackpotTier: JackpotTier? = null,
    val multiplierApplied: Int = 1,
    val triggersJackpotPick: Boolean = false,
    val isRevealed: Boolean = false,
)

enum class EnvelopeRewardType(val title: String, val badge: String, val accentHex: Long) {
    EXTRA_POINTER("+1 POINTER", "EXTRA POINTER", 0xFFFB7185),
    WHEEL_MULT_2X("2× CLOCK", "2× MULTIPLIER", 0xFF34D399),
    WHEEL_MULT_3X("3× CLOCK", "3× MULTIPLIER", 0xFF38BDF8),
    WHEEL_MULT_5X("5× GALA", "5× ROYAL MULT", 0xFFF4D078),
    UPGRADE_BOOST("PALAZZO ↑", "INNER BOOST", 0xFFC084FC),
}

data class EnvelopePickSlot(
    val index: Int,
    val reward: EnvelopeRewardType,
    val isOpened: Boolean = false,
)

data class JackpotPickCoin(
    val index: Int,
    val tier: JackpotTier?,
    val isWildCrown: Boolean = false,
    val isFlipped: Boolean = false,
)

data class FreeSpinsVolatilityOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val spinsCount: Int,
    val startingMultiplier: Int = 1,
    val expandingWilds: Boolean = false,
    val highWildBoost: Boolean = false,
    val accentHex: Long,
)

data class BonusBuyOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val costMultiplier: Int,
    val accentHex: Long,
)

data class WolfBuzzsawSweep(
    val id: Int,
    val row: Int,
    val startCol: Int,
    val endCol: Int,
    val directionRight: Boolean,
    val upgradedCells: List<Int>,
    val isSuper: Boolean = false,
)

data class WolfOverflowArc(
    val fromCell: Int,
    val toCell: Int,
    val newLevel: Int,
)

data class WolfWheelFeaturePlan(
    val outcome: WolfWheelOutcome,
    val targetRows: Int,
    val startingFrames: List<Int>,
    val finalFrames: List<Int>,
    val buzzsawSweeps: List<WolfBuzzsawSweep> = emptyList(),
    val megaHatCells: List<Int> = emptyList(),
    val mansionCells: List<Int> = emptyList(),
)

data class DragonEmberFlight(
    val fromCell: Int,
    val targetPot: DragonPotType,
)

data class ZeusOrbFlight(
    val fromCell: Int,
    val multiplierValue: Int,
    val sequenceIndex: Int,
)

data class ZeusCascadeStep(
    val gridBeforeShatter: List<SlotCell>,
    val winningIndices: Set<Int>,
    val stepBaseWinCents: Long,
    val winningSymbol: SlotSymbol,
    val matchCount: Int,
)

data class CoralCollectBeam(
    val mantaCell: Int,
    val pearlCell: Int,
    val rawCents: Long,
    val multipliedCents: Long,
    val jackpotTier: JackpotTier? = null,
)

data class SpinEvaluation(
    val machine: SlotMachineType,
    val finalGrid: List<SlotCell>,
    val lineHits: List<WinLineHit>,
    val totalWinCents: Long,
    val anticipationFromReel: Int?,
    val scatterLandReels: List<Int>,
    val updatedWolfFrames: List<Int>? = null,
    val wolfOverflowBonusCents: Long = 0L,
    val wolfOverflowArcs: List<WolfOverflowArc> = emptyList(),
    val triggerWolfFreeSpins: Boolean = false,
    val triggerWolfWheel: Boolean = false,
    val triggerWolfSuperWheel: Boolean = false,
    val coralTriggerFreeSpinsCount: Int = 0,
    val coralCollectorIndices: List<Int> = emptyList(),
    val coralCollectedPearlIndices: List<Int> = emptyList(),
    val coralTidalSurgeIndices: List<Int> = emptyList(),
    val coralCollectBeams: List<CoralCollectBeam> = emptyList(),
    val coralCollectCashCents: Long = 0L,
    val coralCollectJackpotTiers: List<JackpotTier> = emptyList(),
    val coralMantasLanded: Int = 0,
    val triggerHoldAndSpin: Boolean = false,
    val triggerDragonPots: Set<DragonPotType> = emptySet(),
    val dragonPotEmbers: Set<DragonPotType> = emptySet(),
    val dragonEmberFlights: List<DragonEmberFlight> = emptyList(),
    val triggerJackpotPick: Boolean = false,
    val triggerImperialWheel: Boolean = false,
    val imperialExpandingCols: Set<Int> = emptySet(),
    val triggerZeusFreeSpins: Boolean = false,
    val zeusRetriggerSpins: Int = 0,
    val zeusCascadeSteps: List<ZeusCascadeStep> = emptyList(),
    val zeusFinalGrid: List<SlotCell> = emptyList(),
    val zeusTotalOrbMultiplier: Int = 1,
    val zeusAddedOrbMultiplier: Int = 0,
    val zeusNewPersistentMultiplier: Int = 1,
    val bonusLabel: String = "",
)

enum class AutoSpinMode(val label: String, val spinsRemaining: Int, val untilBonus: Boolean = false) {
    OFF("OFF", 0),
    TEN("10 SPINS", 10),
    TWENTY_FIVE("25 SPINS", 25),
    FIFTY("50 SPINS", 50),
    UNTIL_BONUS("UNTIL BONUS", 999, untilBonus = true),
}
