package com.example.domain

import com.example.R
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Authentic High-Volatility Vegas Slot Math Engine.
 * Operates strictly in integer cents (Long) with weighted multi-stop virtual reel strips,
 * true 243-Ways / 25-Payline / 6x5 Pay-Anywhere evaluation, and realistic bonus simulations.
 */
class SlotMathEngine(private val rng: Random = Random.Default) {

    // 25 standard casino paylines for 5x3 cabinets (row indices 0..2 across 5 columns)
    private val twentyFivePaylines: List<IntArray> = listOf(
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(0, 0, 0, 0, 0),
        intArrayOf(2, 2, 2, 2, 2),
        intArrayOf(0, 1, 2, 1, 0),
        intArrayOf(2, 1, 0, 1, 2),
        intArrayOf(0, 0, 1, 0, 0),
        intArrayOf(2, 2, 1, 2, 2),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 2, 2, 2, 1),
        intArrayOf(1, 0, 1, 0, 1),
        intArrayOf(1, 2, 1, 2, 1),
        intArrayOf(0, 1, 0, 1, 0),
        intArrayOf(2, 1, 2, 1, 2),
        intArrayOf(1, 1, 0, 1, 1),
        intArrayOf(1, 1, 2, 1, 1),
        intArrayOf(0, 1, 1, 1, 0),
        intArrayOf(2, 1, 1, 1, 2),
        intArrayOf(0, 2, 0, 2, 0),
        intArrayOf(2, 0, 2, 0, 2),
        intArrayOf(0, 2, 2, 2, 0),
        intArrayOf(2, 0, 0, 0, 2),
        intArrayOf(0, 0, 2, 0, 0),
        intArrayOf(2, 2, 0, 2, 2),
        intArrayOf(1, 0, 2, 0, 1),
        intArrayOf(1, 2, 0, 2, 1),
    )

    // Weighted virtual reel strips per machine (calibrated for 88.0%–92.0% Las Vegas Strip RTP)
    private val wolfWeightedTable: List<Pair<SlotSymbol, Int>> = listOf(
        SlotSymbol.WOLF_STRAW to 24,
        SlotSymbol.WOLF_STICKS to 23,
        SlotSymbol.WOLF_BRICKS to 21,
        SlotSymbol.WOLF_HAMMER to 19,
        SlotSymbol.WOLF_BLUEPRINT to 17,
        SlotSymbol.PIG_TOOLBOX to 12,
        SlotSymbol.PIG_FOREMAN to 9,
        SlotSymbol.GOLD_MENSION to 6,
        SlotSymbol.WOLF_WILD to 6,
        SlotSymbol.HARD_HAT to 14,
        SlotSymbol.BUZZSAW to 5,
    )

    private val dragonWeightedTable: List<Pair<SlotSymbol, Int>> = listOf(
        SlotSymbol.DRAGON_LANTERN to 21,
        SlotSymbol.DRAGON_INGOT to 20,
        SlotSymbol.DRAGON_FAN to 18,
        SlotSymbol.DRAGON_KOI to 16,
        SlotSymbol.DRAGON_FIRECRACKERS to 15,
        SlotSymbol.JADE_COIN to 12,
        SlotSymbol.GOLDEN_LOTUS to 9,
        SlotSymbol.EMPEROR_SEAL to 6,
        SlotSymbol.DRAGON_WILD to 6,
        SlotSymbol.FIREBALL_ORB to 18,
    )

    private val imperialWeightedTable: List<Pair<SlotSymbol, Int>> = listOf(
        SlotSymbol.IMPERIAL_CHERRIES to 24,
        SlotSymbol.IMPERIAL_CHIPS to 23,
        SlotSymbol.IMPERIAL_HORSESHOE to 21,
        SlotSymbol.IMPERIAL_DICE to 19,
        SlotSymbol.IMPERIAL_CHAMPAGNE to 17,
        SlotSymbol.RUBY_BAR to 11,
        SlotSymbol.GOLDEN_BELL to 8,
        SlotSymbol.TRIPLE_SEVEN to 5,
        SlotSymbol.MULTI_WILD to 5,
        SlotSymbol.WHEEL_SCATTER to 4,
    )

    private val zeusWeightedTable: List<Pair<SlotSymbol, Int>> = listOf(
        SlotSymbol.ZEUS_RUBY to 25,
        SlotSymbol.ZEUS_SAPPHIRE to 24,
        SlotSymbol.ZEUS_AMETHYST to 22,
        SlotSymbol.ZEUS_LAUREL to 20,
        SlotSymbol.ZEUS_SANDALS to 18,
        SlotSymbol.EMERALD_CHALICE to 13,
        SlotSymbol.GOLD_RING to 10,
        SlotSymbol.HOURGLASS to 7,
        SlotSymbol.ZEUS_CROWN to 4,
        SlotSymbol.LIGHTNING_ORB to 3,
    )

    fun createInitialGrid(machine: SlotMachineType, betCents: Long, denom: Denomination): List<SlotCell> {
        val count = machine.gridCols * machine.gridRows
        val table = when (machine) {
            SlotMachineType.WOLF_FRAMES -> wolfWeightedTable
            SlotMachineType.DRAGON_HOLD_SPIN -> dragonWeightedTable
            SlotMachineType.IMPERIAL_WHEEL -> imperialWeightedTable
            SlotMachineType.ZEUS_CASCADES -> zeusWeightedTable
        }
        return List(count) { idx ->
            val col = idx % machine.gridCols
            rollCell(machine, table, col, betCents, denom, allowSpecials = false)
        }
    }

    fun evaluateBaseSpin(
        machine: SlotMachineType,
        betCents: Long,
        denom: Denomination,
        currentWolfFrames: List<Int> = List(15) { 0 },
        stickyWildIndices: Map<Int, Int> = emptyMap(),
        imperialExpandingWilds: Boolean = false,
        imperialHighWildBoost: Boolean = false,
        isZeusFreeSpin: Boolean = false,
        zeusPersistentMultiplier: Int = 1,
    ): SpinEvaluation {
        return when (machine) {
            SlotMachineType.WOLF_FRAMES -> evaluateCoralBaseSpin(betCents, denom)
            SlotMachineType.DRAGON_HOLD_SPIN -> evaluateDragonSpin(betCents, denom)
            SlotMachineType.IMPERIAL_WHEEL -> evaluateImperialSpin(
                betCents = betCents,
                denom = denom,
                stickyWildIndices = stickyWildIndices,
                expandingWilds = imperialExpandingWilds,
                highWildBoost = imperialHighWildBoost,
            )
            SlotMachineType.ZEUS_CASCADES -> evaluateZeusSpin(
                betCents = betCents,
                denom = denom,
                isFreeSpin = isZeusFreeSpin,
                persistentMultiplier = zeusPersistentMultiplier,
            )
        }
    }

    /**
     * Sunken Coral Kingdom — Clean 5×3, 243-Ways Base Spin (zero cell frames!).
     * Treasure Pearls display visible cash tags right on the reels, and 3/4/5 Electric Mantas
     * award 10/15/20 Pearl Cash-Collect Free Spins!
     */
    private fun evaluateCoralBaseSpin(
        betCents: Long,
        denom: Denomination,
    ): SpinEvaluation {
        val grid = MutableList(15) { idx ->
            val col = idx % 5
            rollCell(SlotMachineType.WOLF_FRAMES, wolfWeightedTable, col, betCents, denom, allowSpecials = true)
        }

        val hits = evaluate243Ways(
            grid = grid,
            betCents = betCents,
            wildSymbol = SlotSymbol.WOLF_WILD,
            rows = 3,
            waysScaleOverride = 0.96,
        )

        val mantaReels = (0 until 5).filter { col ->
            (0 until 3).any { row -> grid[row * 5 + col].symbol == SlotSymbol.BUZZSAW }
        }
        val mantaCount = grid.count { it.symbol == SlotSymbol.BUZZSAW }
        val awardedSpins = when {
            mantaCount >= 5 -> 20
            mantaCount == 4 -> 15
            mantaCount == 3 -> 10
            else -> 0
        }
        val mantasByReel2 = (0..2).sumOf { col ->
            (0 until 3).count { r -> grid[r * 5 + col].symbol == SlotSymbol.BUZZSAW }
        }
        val anticipationFromReel = if (mantasByReel2 >= 2) 3 else null
        val baseWin = hits.sumOf { it.payoutCents }

        return SpinEvaluation(
            machine = SlotMachineType.WOLF_FRAMES,
            finalGrid = grid,
            lineHits = hits,
            totalWinCents = baseWin,
            anticipationFromReel = anticipationFromReel,
            scatterLandReels = mantaReels,
            triggerWolfFreeSpins = awardedSpins > 0,
            coralTriggerFreeSpinsCount = awardedSpins,
            bonusLabel = if (awardedSpins > 0) "$awardedSpins CASH-COLLECT SPINS" else "",
        )
    }

    /**
     * Sunken Coral Kingdom — Pearl Cash-Collect Free Spin (Big Bass style!).
     * - Golden Manta Collectors (`BUZZSAW` with `isCoralCollector = true`) act as WILD for 243-Ways
     *   AND sweep up EVERY Cash Pearl & Jackpot Pearl on screen!
     * - Multiple Mantas on one spin each sweep the full board of Pearls.
     * - Tidal Surge Rescue: ~22% chance when a Manta lands with 0 Pearls to wash 2–4 spots into Cash Pearls.
     * - Stage Multiplier (`1× / 2× / 3× / 10×`) multiplies Cash Pearls; Jackpot Pearls pay their exact tier.
     */
    fun evaluateCoralCashCollectFreeSpin(
        betCents: Long,
        denom: Denomination,
        stageMultiplier: Int,
        majorPoolCents: Long,
        grandPoolCents: Long,
        isSuperBoost: Boolean = false,
    ): SpinEvaluation {
        val pearlWeight = if (isSuperBoost) 24 else 20
        val collectorWeight = 3
        val fsTable = wolfWeightedTable.map { (sym, w) ->
            when (sym) {
                SlotSymbol.HARD_HAT -> sym to pearlWeight
                SlotSymbol.BUZZSAW -> sym to collectorWeight
                else -> sym to w
            }
        }

        val grid = MutableList(15) { idx ->
            val col = idx % 5
            val filtered = fsTable.filter { (sym, w) ->
                if (w <= 0) return@filter false
                if (col == 0 && sym == SlotSymbol.WOLF_WILD) return@filter false
                true
            }
            val symbol = weightedPick(filtered)
            when (symbol) {
                SlotSymbol.HARD_HAT -> rollCoralPearl(
                    betCents = betCents,
                    denom = denom,
                    allowJackpots = true,
                    majorPoolCents = majorPoolCents,
                    grandPoolCents = grandPoolCents,
                )
                SlotSymbol.BUZZSAW -> SlotCell(symbol = SlotSymbol.BUZZSAW, isCoralCollector = true)
                else -> SlotCell(symbol = symbol)
            }
        }

        val collectorIndices = grid.indices.filter { grid[it].symbol == SlotSymbol.BUZZSAW }
        var pearlIndices = grid.indices.filter { grid[it].symbol == SlotSymbol.HARD_HAT }

        // Tidal Surge Rescue: when Golden Manta lands with 0 Pearls, 22% chance to spawn 2–4 Cash Pearls!
        val tidalSurgeIndices = mutableListOf<Int>()
        if (collectorIndices.isNotEmpty() && pearlIndices.isEmpty() && rng.nextDouble() < 0.22) {
            val candidates = grid.indices.filter { it !in collectorIndices && grid[it].symbol != SlotSymbol.WOLF_WILD }
            val spawnCount = weightedPick(listOf(2 to 50, 3 to 35, 4 to 15)).coerceAtMost(candidates.size)
            val chosen = candidates.shuffled(rng).take(spawnCount).sorted()
            chosen.forEach { spot ->
                grid[spot] = rollCoralPearl(
                    betCents = betCents,
                    denom = denom,
                    allowJackpots = false,
                    majorPoolCents = majorPoolCents,
                    grandPoolCents = grandPoolCents,
                )
                tidalSurgeIndices.add(spot)
            }
            pearlIndices = grid.indices.filter { grid[it].symbol == SlotSymbol.HARD_HAT }
        }

        // Golden Manta Collectors also substitute as WILD on 243-Ways line evaluations!
        val evalGridForWays = grid.map { cell ->
            if (cell.symbol == SlotSymbol.BUZZSAW) SlotCell(SlotSymbol.WOLF_WILD) else cell
        }
        val lineHits = evaluate243Ways(
            grid = evalGridForWays,
            betCents = betCents,
            wildSymbol = SlotSymbol.WOLF_WILD,
            rows = 3,
            waysScaleOverride = 0.35,
        )
        val lineWinCents = lineHits.sumOf { it.payoutCents }

        // Sequential Cash & Jackpot Collect beams (each Manta sweeps EVERY Pearl on the board!)
        val beams = mutableListOf<CoralCollectBeam>()
        val collectedJackpots = mutableListOf<JackpotTier>()
        var collectWinCents = 0L
        val safeMult = stageMultiplier.coerceAtLeast(1)

        if (collectorIndices.isNotEmpty() && pearlIndices.isNotEmpty()) {
            for (mIdx in collectorIndices) {
                for (pIdx in pearlIndices) {
                    val pearl = grid[pIdx]
                    val jp = pearl.orbJackpot
                    val payout = if (jp != null) {
                        collectedJackpots.add(jp)
                        pearl.orbCents
                    } else {
                        pearl.orbCents * safeMult
                    }
                    collectWinCents += payout
                    beams.add(
                        CoralCollectBeam(
                            mantaCell = mIdx,
                            pearlCell = pIdx,
                            rawCents = pearl.orbCents,
                            multipliedCents = payout,
                            jackpotTier = jp,
                        )
                    )
                }
            }
        }

        val totalWin = lineWinCents + collectWinCents
        val collectorReels = (0 until 5).filter { col ->
            (0 until 3).any { row -> grid[row * 5 + col].symbol == SlotSymbol.BUZZSAW }
        }

        return SpinEvaluation(
            machine = SlotMachineType.WOLF_FRAMES,
            finalGrid = grid,
            lineHits = lineHits,
            totalWinCents = totalWin,
            anticipationFromReel = null,
            scatterLandReels = collectorReels,
            coralCollectorIndices = collectorIndices,
            coralCollectedPearlIndices = if (collectorIndices.isNotEmpty()) pearlIndices else emptyList(),
            coralTidalSurgeIndices = tidalSurgeIndices,
            coralCollectBeams = beams,
            coralCollectCashCents = collectWinCents,
            coralCollectJackpotTiers = collectedJackpots,
            coralMantasLanded = collectorIndices.size,
            bonusLabel = when {
                collectedJackpots.isNotEmpty() -> "${collectedJackpots.first().label} PEARL COLLECTED!"
                collectWinCents > 0L -> "MANTA COLLECT ×$safeMult!"
                else -> ""
            },
        )
    }

    /** Rolls a Treasure Pearl with visible cash value (base + FS) or Jackpot Pearl (FS only, bet-scaled Major/Grand). */
    private fun rollCoralPearl(
        betCents: Long,
        denom: Denomination,
        allowJackpots: Boolean,
        majorPoolCents: Long,
        grandPoolCents: Long,
    ): SlotCell {
        if (allowJackpots) {
            val roll = rng.nextDouble()
            val safeMajor = majorPoolCents.coerceAtLeast(100_000L)
            val safeGrand = grandPoolCents.coerceAtLeast(1_000_000L)
            val pGrand = (0.04 * betCents / safeGrand).coerceIn(0.00001, 0.008)
            val pMajor = (0.09 * betCents / safeMajor).coerceIn(0.0001, 0.030)
            val pMinor = 0.0035
            val pMini = 0.0140
            when {
                roll < pGrand -> return SlotCell(
                    symbol = SlotSymbol.HARD_HAT,
                    orbCents = grandPoolCents,
                    orbJackpot = JackpotTier.GRAND,
                )
                roll < (pGrand + pMajor) -> return SlotCell(
                    symbol = SlotSymbol.HARD_HAT,
                    orbCents = majorPoolCents,
                    orbJackpot = JackpotTier.MAJOR,
                )
                roll < (pGrand + pMajor + pMinor) -> return SlotCell(
                    symbol = SlotSymbol.HARD_HAT,
                    orbCents = denom.minorCents,
                    orbJackpot = JackpotTier.MINOR,
                )
                roll < (pGrand + pMajor + pMinor + pMini) -> return SlotCell(
                    symbol = SlotSymbol.HARD_HAT,
                    orbCents = denom.miniCents,
                    orbJackpot = JackpotTier.MINI,
                )
            }
        }
        val mult = weightedPick(
            listOf(1.0 to 44, 1.5 to 24, 2.0 to 15, 3.0 to 9, 5.0 to 5, 10.0 to 2, 25.0 to 1)
        )
        return SlotCell(
            symbol = SlotSymbol.HARD_HAT,
            orbCents = (betCents * mult).roundToLong().coerceAtLeast(25L),
        )
    }

    /** Maps total Golden Mantas collected on the 4-stage Tidal Trail to the active Cash Pearl multiplier. */
    fun coralTrailMultiplierForMantas(mantasCollected: Int): Int = when {
        mantasCollected >= 12 -> 10
        mantasCollected >= 8 -> 3
        mantasCollected >= 4 -> 2
        else -> 1
    }

    fun coralTrailStageForMantas(mantasCollected: Int): Int = when {
        mantasCollected >= 12 -> 4
        mantasCollected >= 8 -> 3
        mantasCollected >= 4 -> 2
        else -> 1
    }

    private fun evaluateDragonSpin(betCents: Long, denom: Denomination): SpinEvaluation {
        val grid = MutableList(15) { idx ->
            val col = idx % 5
            rollCell(SlotMachineType.DRAGON_HOLD_SPIN, dragonWeightedTable, col, betCents, denom, allowSpecials = true)
        }
        val orbIndices = grid.indices.filter { grid[it].symbol == SlotSymbol.FIREBALL_ORB }
        val potEmbers = mutableSetOf<DragonPotType>()
        val emberFlights = mutableListOf<DragonEmberFlight>()
        if (orbIndices.isNotEmpty()) {
            val allPots = DragonPotType.entries
            orbIndices.take(4).forEachIndexed { i, cellIdx ->
                val targetPot = allPots[(i + rng.nextInt(allPots.size)) % allPots.size]
                potEmbers.add(targetPot)
                emberFlights.add(DragonEmberFlight(fromCell = cellIdx, targetPot = targetPot))
            }
        }

        val naturalHoldTrigger = orbIndices.size >= 6
        val directGoldPickTrigger = !naturalHoldTrigger && orbIndices.size >= 3 && rng.nextDouble() < 0.0085
        val activePots = if (naturalHoldTrigger) {
            val roll = rng.nextDouble()
            when {
                roll < 0.12 -> DragonPotType.entries.toSet() // ALL 3 POTS COMBO!
                roll < 0.48 -> DragonPotType.entries.shuffled(rng).take(2).toSet()
                else -> setOf(DragonPotType.entries.random(rng))
            }
        } else {
            emptySet()
        }

        val hits = evaluate25Paylines(grid, betCents, wildSymbol = SlotSymbol.DRAGON_WILD)
        val orbsByReel2 = (0..2).sumOf { col -> (0..2).count { r -> grid[r * 5 + col].symbol == SlotSymbol.FIREBALL_ORB } }
        val anticipationFromReel = if (orbsByReel2 >= 4) 3 else null
        val orbReels = (0 until 5).filter { col ->
            (0 until 3).any { row -> grid[row * 5 + col].symbol == SlotSymbol.FIREBALL_ORB }
        }

        return SpinEvaluation(
            machine = SlotMachineType.DRAGON_HOLD_SPIN,
            finalGrid = grid,
            lineHits = hits,
            totalWinCents = hits.sumOf { it.payoutCents },
            anticipationFromReel = anticipationFromReel,
            scatterLandReels = orbReels,
            triggerHoldAndSpin = naturalHoldTrigger,
            triggerDragonPots = activePots,
            dragonPotEmbers = potEmbers,
            dragonEmberFlights = emberFlights,
            triggerJackpotPick = directGoldPickTrigger,
            bonusLabel = when {
                naturalHoldTrigger && activePots.size == 3 -> "TRIPLE POT HOLD & SPIN"
                naturalHoldTrigger -> "HOLD & SPIN"
                directGoldPickTrigger -> "GOLD POT JACKPOT PICK"
                else -> ""
            },
        )
    }

    /**
     * Simulates one Hold & Spin respin across all currently unlocked vault slots (15 up to 30 cells!).
     * Supports Fire Link expanding rows and Jade Power Orbs: Double 2x Booster, Payer (+ALL),
     * Golden Collector, and Dragon Heart (+1 Max Respin)!
     */
    fun rollHoldAndSpinRespin(
        lockedOrbs: Map<Int, SlotCell>,
        betCents: Long,
        denom: Denomination,
        majorPoolCents: Long,
        activePots: Set<DragonPotType> = emptySet(),
        unlockedRows: Int = 3,
    ): Map<Int, SlotCell> {
        val totalSlots = (unlockedRows * 5).coerceIn(15, 30)
        val newlyLanded = mutableMapOf<Int, SlotCell>()
        val emptyCells = (0 until totalSlots).filter { it !in lockedOrbs }
        if (emptyCells.isEmpty()) return emptyMap()

        val spotsRemaining = emptyCells.size
        // Full-board Grand odds scale smoothly with bet size for denomination RTP parity
        val lastSpotChance = (0.0005 * (betCents.toDouble() / 150.0)).coerceIn(0.0002, 0.006)
        val perCellChance = when {
            spotsRemaining == 1 -> lastSpotChance
            spotsRemaining <= 3 -> 0.042
            spotsRemaining <= 6 -> 0.068
            else -> 0.095
        }

        val jadeActive = DragonPotType.JADE_POWER_ORBS in activePots
        var existingBoardSum = lockedOrbs.values.sumOf { it.orbCents }

        for (idx in emptyCells) {
            if (rng.nextDouble() < perCellChance) {
                val specialRoll = rng.nextDouble()
                val orb = when {
                    jadeActive && specialRoll < 0.045 -> {
                        // Double 2x Booster Orb!
                        SlotCell(
                            symbol = SlotSymbol.FIREBALL_ORB,
                            orbCents = (betCents * weightedPick(listOf(1.0 to 55, 1.5 to 30, 2.0 to 15))).roundToLong(),
                            powerOrbType = DragonPowerOrbType.DOUBLE_BOOSTER,
                        )
                    }
                    jadeActive && specialRoll < 0.085 -> {
                        // Payer Orb (+ALL)!
                        SlotCell(
                            symbol = SlotSymbol.FIREBALL_ORB,
                            orbCents = (betCents * weightedPick(listOf(0.5 to 60, 1.0 to 32, 1.5 to 8))).roundToLong(),
                            powerOrbType = DragonPowerOrbType.PAYER,
                        )
                    }
                    jadeActive && specialRoll < 0.115 -> {
                        // Dragon Heart (+1 Max Respin)!
                        SlotCell(
                            symbol = SlotSymbol.FIREBALL_ORB,
                            orbCents = (betCents * weightedPick(listOf(1.0 to 65, 2.0 to 35))).roundToLong(),
                            powerOrbType = DragonPowerOrbType.EXTRA_SPIN_HEART,
                        )
                    }
                    specialRoll < (if (jadeActive) 0.155 else 0.028) && lockedOrbs.size >= 8 -> {
                        // Golden Dragon Collector Orb absorbs every locked value!
                        val absorbed = existingBoardSum.coerceAtLeast(betCents * 3L)
                        SlotCell(
                            symbol = SlotSymbol.FIREBALL_ORB,
                            orbCents = absorbed,
                            isCollectorOrb = true,
                            powerOrbType = DragonPowerOrbType.COLLECTOR,
                        )
                    }
                    else -> {
                        rollCleanDragonOrb(
                            betCents = betCents,
                            denom = denom,
                            allowMajor = lockedOrbs.values.none { it.orbJackpot == JackpotTier.MAJOR },
                            majorPoolCents = majorPoolCents,
                        )
                    }
                }
                newlyLanded[idx] = orb
                existingBoardSum += orb.orbCents
                val maxPerSpin = if (unlockedRows >= 5) 3 else 2
                if (newlyLanded.size >= maxPerSpin) break
            }
        }
        return newlyLanded
    }

    private fun evaluateImperialSpin(
        betCents: Long,
        denom: Denomination,
        stickyWildIndices: Map<Int, Int>,
        expandingWilds: Boolean = false,
        highWildBoost: Boolean = false,
    ): SpinEvaluation {
        val isFreeSpin = stickyWildIndices.isNotEmpty() || expandingWilds || highWildBoost
        val spinTable = if (expandingWilds) {
            imperialWeightedTable.map { (sym, w) ->
                if (sym == SlotSymbol.MULTI_WILD) sym to 3 else sym to w
            }
        } else {
            imperialWeightedTable
        }
        val grid = MutableList(15) { idx ->
            val stickyMult = stickyWildIndices[idx]
            if (stickyMult != null) {
                SlotCell(SlotSymbol.MULTI_WILD, multiplierValue = stickyMult)
            } else {
                val col = idx % 5
                val cell = rollCell(SlotMachineType.IMPERIAL_WHEEL, spinTable, col, betCents, denom, allowSpecials = true)
                if (cell.symbol == SlotSymbol.MULTI_WILD && highWildBoost) {
                    cell.copy(multiplierValue = weightedPick(listOf(2 to 50, 3 to 38, 5 to 12)))
                } else {
                    cell
                }
            }
        }

        // Expanding Full-Reel Multiplier Wilds (Grand Palazzo VIP Free Spins mode!)
        val expandedCols = mutableSetOf<Int>()
        if (expandingWilds) {
            for (col in 1 until 5) {
                val wildMult = (0 until 3)
                    .map { r -> grid[r * 5 + col] }
                    .firstOrNull { it.symbol == SlotSymbol.MULTI_WILD }
                    ?.multiplierValue
                if (wildMult != null) {
                    expandedCols.add(col)
                    for (r in 0 until 3) {
                        grid[r * 5 + col] = SlotCell(SlotSymbol.MULTI_WILD, multiplierValue = wildMult)
                    }
                }
            }
        }

        val wheelCount = grid.count { it.symbol == SlotSymbol.WHEEL_SCATTER }
        val triggerWheel = !isFreeSpin && wheelCount >= 3

        val hits = evaluate243Ways(
            grid = grid,
            betCents = betCents,
            wildSymbol = SlotSymbol.MULTI_WILD,
            rows = 3,
            waysScaleOverride = 0.256,
            wildMultCap = 18,
        )
        val scattersByReel2 = (0..2).sumOf { col -> (0..2).count { r -> grid[r * 5 + col].symbol == SlotSymbol.WHEEL_SCATTER } }
        val anticipationFromReel = if (!isFreeSpin && scattersByReel2 >= 2) 3 else null
        val wheelReels = (0 until 5).filter { col ->
            (0 until 3).any { row -> grid[row * 5 + col].symbol == SlotSymbol.WHEEL_SCATTER }
        }

        return SpinEvaluation(
            machine = SlotMachineType.IMPERIAL_WHEEL,
            finalGrid = grid,
            lineHits = hits,
            totalWinCents = hits.sumOf { it.payoutCents },
            anticipationFromReel = anticipationFromReel,
            scatterLandReels = wheelReels,
            triggerImperialWheel = triggerWheel,
            imperialExpandingCols = expandedCols,
            bonusLabel = if (triggerWheel) "PRIZE WHEEL" else "",
        )
    }

    private fun evaluateZeusSpin(
        betCents: Long,
        denom: Denomination,
        isFreeSpin: Boolean = false,
        persistentMultiplier: Int = 1,
    ): SpinEvaluation {
        val cols = 6
        val rows = 5
        val table = if (isFreeSpin) {
            zeusWeightedTable.map { (sym, w) ->
                if (sym == SlotSymbol.LIGHTNING_ORB) sym to 6 else sym to w
            }
        } else {
            zeusWeightedTable
        }

        val initialGrid = MutableList(cols * rows) { idx ->
            rollZeusCell(table, isFreeSpin)
        }
        var currentGrid = initialGrid.toMutableList()
        val steps = mutableListOf<ZeusCascadeStep>()
        var accumulatedBaseCents = 0L
        var safetyLoop = 0
        val cascadeScale = if (isFreeSpin) 0.93 else 0.83

        while (safetyLoop < 10) {
            safetyLoop++
            val counts = currentGrid.withIndex()
                .filter { it.value.symbol != SlotSymbol.LIGHTNING_ORB }
                .groupBy { it.value.symbol }
                .filter { it.value.size >= 8 }

            if (counts.isEmpty()) break

            val allWinningIndices = mutableSetOf<Int>()
            var waveWinCents = 0L
            var topSymbol = counts.keys.first()
            var topCount = 0

            counts.forEach { (symbol, indexedCells) ->
                val n = indexedCells.size
                val mult = when {
                    n >= 12 -> symbol.pay5
                    n >= 10 -> symbol.pay4
                    else -> symbol.pay3
                }
                val pay = (betCents * mult * cascadeScale).roundToLong().coerceAtLeast(5L)
                waveWinCents += pay
                indexedCells.forEach { allWinningIndices.add(it.index) }
                if (n > topCount) {
                    topCount = n
                    topSymbol = symbol
                }
            }

            steps.add(
                ZeusCascadeStep(
                    gridBeforeShatter = currentGrid.toList(),
                    winningIndices = allWinningIndices,
                    stepBaseWinCents = waveWinCents,
                    winningSymbol = topSymbol,
                    matchCount = topCount,
                )
            )
            accumulatedBaseCents += waveWinCents

            val nextGrid = currentGrid.toMutableList()
            for (c in 0 until cols) {
                val surviving = mutableListOf<SlotCell>()
                for (r in (rows - 1) downTo 0) {
                    val idx = r * cols + c
                    if (idx !in allWinningIndices) {
                        surviving.add(currentGrid[idx])
                    }
                }
                val missingCount = rows - surviving.size
                val fresh = List(missingCount) { rollZeusCell(table, isFreeSpin) }
                val columnCells = fresh + surviving.reversed()
                for (r in 0 until rows) {
                    nextGrid[r * cols + c] = columnCells[r]
                }
            }
            currentGrid = nextGrid
        }

        val crownCount = currentGrid.count { it.symbol == SlotSymbol.ZEUS_CROWN }
        val triggerFreeSpins = !isFreeSpin && crownCount >= 4
        val retriggerSpins = if (isFreeSpin && crownCount >= 4) 5 else 0

        val landedOrbSum = if (steps.isNotEmpty()) {
            currentGrid
                .filter { it.symbol == SlotSymbol.LIGHTNING_ORB }
                .sumOf { it.multiplierValue }
        } else {
            0
        }

        // Authentic persistent global multiplier accumulation during Free Spins!
        val effectiveMultiplier: Int
        val newPersistentMultiplier: Int
        if (isFreeSpin) {
            if (steps.isNotEmpty() && landedOrbSum > 0) {
                newPersistentMultiplier = persistentMultiplier + landedOrbSum
                effectiveMultiplier = newPersistentMultiplier
            } else {
                newPersistentMultiplier = persistentMultiplier
                effectiveMultiplier = if (steps.isNotEmpty()) persistentMultiplier.coerceAtLeast(1) else 1
            }
        } else {
            newPersistentMultiplier = 1
            effectiveMultiplier = landedOrbSum.coerceAtLeast(1)
        }

        val totalWin = accumulatedBaseCents * effectiveMultiplier
        val orbReels = (0 until cols).filter { c ->
            (0 until rows).any { r -> initialGrid[r * cols + c].symbol == SlotSymbol.LIGHTNING_ORB }
        }

        return SpinEvaluation(
            machine = SlotMachineType.ZEUS_CASCADES,
            finalGrid = initialGrid,
            lineHits = emptyList(),
            totalWinCents = totalWin,
            anticipationFromReel = if (!isFreeSpin && initialGrid.count { it.symbol == SlotSymbol.ZEUS_CROWN } >= 3) 4 else null,
            scatterLandReels = orbReels,
            triggerZeusFreeSpins = triggerFreeSpins,
            zeusRetriggerSpins = retriggerSpins,
            zeusCascadeSteps = steps,
            zeusFinalGrid = currentGrid,
            zeusTotalOrbMultiplier = effectiveMultiplier,
            zeusAddedOrbMultiplier = landedOrbSum,
            zeusNewPersistentMultiplier = newPersistentMultiplier,
            bonusLabel = when {
                triggerFreeSpins -> "MOONLIT FREE SPINS"
                retriggerSpins > 0 -> "+5 RETRIGGER SPINS"
                steps.size >= 3 && effectiveMultiplier > 1 -> "${steps.size}× BLOOM • ${effectiveMultiplier}× ELIXIR"
                effectiveMultiplier > 1 -> "${effectiveMultiplier}× ELIXIR BLOOM"
                steps.size >= 2 -> "${steps.size}× BLOOM"
                else -> ""
            },
        )
    }

    private fun rollZeusCell(table: List<Pair<SlotSymbol, Int>>, isFreeSpin: Boolean): SlotCell {
        val symbol = weightedPick(table)
        return if (symbol == SlotSymbol.LIGHTNING_ORB) {
            val boltMult = if (isFreeSpin) {
                weightedPick(
                    listOf(2 to 36, 3 to 24, 5 to 16, 8 to 10, 10 to 6, 15 to 4, 25 to 2, 50 to 1, 100 to 1)
                )
            } else {
                weightedPick(
                    listOf(2 to 42, 3 to 26, 5 to 15, 8 to 8, 10 to 5, 15 to 2, 25 to 1, 50 to 1)
                )
            }
            SlotCell(symbol = symbol, multiplierValue = boltMult)
        } else {
            SlotCell(symbol = symbol)
        }
    }

    private fun evaluate243Ways(
        grid: List<SlotCell>,
        betCents: Long,
        wildSymbol: SlotSymbol,
        rows: Int = 3,
        waysScaleOverride: Double? = null,
        wildMultCap: Int = 18,
    ): List<WinLineHit> {
        val hits = mutableListOf<WinLineHit>()
        val reel0Cells = List(rows) { r -> grid[r * 5] }
        val candidateSymbols = reel0Cells.map { it.symbol }
            .filter { it.pay3 > 0.0 && it != wildSymbol }
            .distinct()

        for (symbol in candidateSymbols) {
            var streakCols = 0
            var waysCount = 1
            var wildMultiplierProduct = 1
            val winIndices = mutableSetOf<Int>()

            for (col in 0 until 5) {
                val matchingRows = (0 until rows).filter { row ->
                    val cell = grid[row * 5 + col]
                    cell.symbol == symbol || cell.symbol == wildSymbol
                }
                if (matchingRows.isEmpty()) break
                streakCols++
                waysCount *= matchingRows.size
                matchingRows.forEach { row ->
                    val idx = row * 5 + col
                    winIndices.add(idx)
                    val cell = grid[idx]
                    if (cell.symbol == wildSymbol && cell.multiplierValue > 1) {
                        wildMultiplierProduct *= cell.multiplierValue
                    }
                }
            }

            if (streakCols >= 3) {
                val basePayMult = when (streakCols) {
                    3 -> symbol.pay3
                    4 -> symbol.pay4
                    else -> symbol.pay5
                }
                val cappedWildMult = wildMultiplierProduct.coerceAtMost(wildMultCap)
                val waysScale = waysScaleOverride ?: if (rows > 3) 0.065 else 0.15
                val payoutCents = (betCents * basePayMult * waysCount.coerceAtMost(64) * cappedWildMult * waysScale).roundToLong()
                    .coerceAtLeast(5L)
                hits.add(
                    WinLineHit(
                        label = "${streakCols}× ${symbol.shortLabel} ($waysCount WAYS)",
                        cellIndices = winIndices,
                        payoutCents = payoutCents,
                        multiplierApplied = cappedWildMult,
                    )
                )
            }
        }
        return hits
    }

    private fun evaluate25Paylines(
        grid: List<SlotCell>,
        betCents: Long,
        wildSymbol: SlotSymbol,
    ): List<WinLineHit> {
        val hits = mutableListOf<WinLineHit>()
        val lineBet = (betCents / 25.0).coerceAtLeast(1.0)

        twentyFivePaylines.forEachIndexed { lineIdx, rows ->
            val lineCells = List(5) { col -> rows[col] * 5 + col to grid[rows[col] * 5 + col] }
            val firstNonWild = lineCells.firstOrNull { it.second.symbol != wildSymbol }?.second?.symbol
            val targetSymbol = when {
                firstNonWild == null -> wildSymbol
                firstNonWild.pay3 <= 0.0 -> return@forEachIndexed
                else -> firstNonWild
            }

            var matchCount = 0
            val matchedIndices = mutableSetOf<Int>()
            for ((cellIdx, cell) in lineCells) {
                if (cell.symbol == targetSymbol || cell.symbol == wildSymbol) {
                    matchCount++
                    matchedIndices.add(cellIdx)
                } else {
                    break
                }
            }

            if (matchCount >= 3) {
                val mult = when (matchCount) {
                    3 -> targetSymbol.pay3
                    4 -> targetSymbol.pay4
                    else -> targetSymbol.pay5
                }
                val pay = (lineBet * mult * 54.0).roundToLong().coerceAtLeast(5L)
                hits.add(
                    WinLineHit(
                        label = "LINE ${lineIdx + 1} • ${matchCount}× ${targetSymbol.shortLabel}",
                        cellIndices = matchedIndices,
                        payoutCents = pay,
                    )
                )
            }
        }
        return hits
    }

    private fun rollCell(
        machine: SlotMachineType,
        table: List<Pair<SlotSymbol, Int>>,
        col: Int,
        betCents: Long,
        denom: Denomination,
        allowSpecials: Boolean,
    ): SlotCell {
        val filtered = table.filter { (sym, w) ->
            if (w <= 0) return@filter false
            // Wilds appear primarily on Reels 2..5 (indices 1..4) just like Vegas 243-ways cabinets
            if (col == 0 && (sym == SlotSymbol.WOLF_WILD || sym == SlotSymbol.MULTI_WILD)) return@filter false
            if (!allowSpecials && sym.tier == SymbolTier.SPECIAL) return@filter false
            true
        }
        val symbol = weightedPick(filtered)
        return when (symbol) {
            SlotSymbol.HARD_HAT -> rollCoralPearl(
                betCents = betCents,
                denom = denom,
                allowJackpots = false,
                majorPoolCents = 100_000L,
                grandPoolCents = 1_000_000L,
            )
            SlotSymbol.FIREBALL_ORB -> rollCleanDragonOrb(betCents, denom, allowMajor = false, majorPoolCents = 100_000L)
            SlotSymbol.MULTI_WILD -> {
                val wildMult = weightedPick(listOf(2 to 72, 3 to 22, 5 to 6))
                SlotCell(symbol = symbol, multiplierValue = wildMult)
            }
            SlotSymbol.LIGHTNING_ORB -> {
                val boltMult = weightedPick(
                    listOf(2 to 50, 3 to 26, 5 to 13, 8 to 6, 10 to 3, 15 to 1, 25 to 1)
                )
                SlotCell(symbol = symbol, multiplierValue = boltMult)
            }
            else -> SlotCell(symbol = symbol)
        }
    }

    private fun rollCleanDragonOrb(
        betCents: Long,
        denom: Denomination,
        allowMajor: Boolean,
        majorPoolCents: Long,
    ): SlotCell {
        val jpRoll = rng.nextDouble()
        val safeMajor = majorPoolCents.coerceAtLeast(100_000L)
        val pMajor = if (allowMajor) (0.070 * betCents / safeMajor).coerceIn(0.0001, 0.035) else 0.0
        return when {
            allowMajor && jpRoll < pMajor -> SlotCell(
                symbol = SlotSymbol.FIREBALL_ORB,
                orbCents = majorPoolCents,
                orbJackpot = JackpotTier.MAJOR,
            )
            jpRoll < (pMajor + 0.012) -> SlotCell(
                symbol = SlotSymbol.FIREBALL_ORB,
                orbCents = denom.minorCents,
                orbJackpot = JackpotTier.MINOR,
            )
            jpRoll < (pMajor + 0.054) -> SlotCell(
                symbol = SlotSymbol.FIREBALL_ORB,
                orbCents = denom.miniCents,
                orbJackpot = JackpotTier.MINI,
            )
            else -> {
                val mult = weightedPick(
                    listOf(0.5 to 30, 1.0 to 36, 1.5 to 16, 2.0 to 10, 3.0 to 5, 5.0 to 2, 10.0 to 1)
                )
                SlotCell(
                    symbol = SlotSymbol.FIREBALL_ORB,
                    orbCents = (betCents * mult).roundToLong().coerceAtLeast(25L),
                )
            }
        }
    }

    /** Inner Reef Wheel with two glowing ABYSSAL ↑ upgrade wedges and custom 3D slice icons! */
    fun getWolfWheelSlices(): List<WheelSliceSpec> = listOf(
        WheelSliceSpec(WolfWheelOutcome.BUZZSAW_SLICE.name, "MANTA", "CURRENT", 0xFF0F766E, 22, R.drawable.sym_coral_manta),
        WheelSliceSpec(WolfWheelOutcome.SUPER_WHEEL_UPGRADE.name, "ABYSSAL ↑", "5×6 WHEEL", 0xFFD97706, 10, R.drawable.prop_coral_tidal_manta),
        WheelSliceSpec(WolfWheelOutcome.CASH_15X.name, "15× BET", "TREASURE", 0xFF1F7A4C, 22, R.drawable.sym_coral_amphora),
        WheelSliceSpec(WolfWheelOutcome.MEGA_HAT_3X3.name, "PEARL", "3×3 DROP", 0xFF0284C7, 15, R.drawable.sym_coral_pearl),
        WheelSliceSpec(WolfWheelOutcome.MINI_JACKPOT.name, "MINI", "JACKPOT", 0xFF2563EB, 14, R.drawable.sym_coral_jellyfish),
        WheelSliceSpec(WolfWheelOutcome.SUPER_WHEEL_UPGRADE.name, "ABYSSAL ↑", "5×6 WHEEL", 0xFFD49E24, 8, R.drawable.prop_coral_tidal_manta),
        WheelSliceSpec(WolfWheelOutcome.MANSION_FEATURE.name, "VAULTS", "ALL GOLD", 0xFFB45309, 6, R.drawable.prop_coral_pearl_vault),
        WheelSliceSpec(WolfWheelOutcome.MINOR_JACKPOT.name, "MINOR", "JACKPOT", 0xFF7E22CE, 3, R.drawable.sym_coral_vault),
    )

    /** Outer ABYSSAL WHEEL — bet-scaled progressive odds across 10,000 weight units! */
    fun getWolfSuperWheelSlices(
        betCents: Long = 150L,
        majorPoolCents: Long = 100_000L,
        grandPoolCents: Long = 1_000_000L,
    ): List<WheelSliceSpec> {
        val safeMajor = majorPoolCents.coerceAtLeast(100_000L)
        val safeGrand = grandPoolCents.coerceAtLeast(1_000_000L)
        val majorW = ((5.0 * betCents / safeMajor) * 10_000.0).roundToLong().toInt().coerceIn(5, 1_400)
        val grandW = ((3.0 * betCents / safeGrand) * 10_000.0).roundToLong().toInt().coerceIn(1, 400)
        val remaining = (10_000 - majorW - grandW).coerceAtLeast(4_000)
        return listOf(
            WheelSliceSpec(WolfWheelOutcome.SUPER_BUZZSAW.name, "SUPER MANTA", "5×6 REELS", 0xFF0F766E, (remaining * 0.34).toInt(), R.drawable.sym_coral_manta),
            WheelSliceSpec(WolfWheelOutcome.SUPER_MEGA_HAT.name, "SUPER PEARL", "5×6 REELS", 0xFF0284C7, (remaining * 0.28).toInt(), R.drawable.sym_coral_pearl),
            WheelSliceSpec(WolfWheelOutcome.MINOR_JACKPOT.name, "MINOR", "JACKPOT", 0xFF7E22CE, (remaining * 0.20).toInt(), R.drawable.sym_coral_vault),
            WheelSliceSpec(WolfWheelOutcome.SUPER_MANSIONS.name, "SUPER VAULTS", "5×6 GOLD", 0xFFB45309, (remaining * 0.18).toInt(), R.drawable.prop_coral_pearl_vault),
            WheelSliceSpec(WolfWheelOutcome.MAJOR_JACKPOT.name, "MAJOR", "PROGRESSIVE", 0xFFD49E24, majorW, R.drawable.prop_masq_coin),
            WheelSliceSpec(WolfWheelOutcome.GRAND_JACKPOT.name, "GRAND", "PROGRESSIVE", 0xFF991B1B, grandW, R.drawable.sym_coral_wild),
        )
    }

    /** Outer Venetian Clocktower Wheel (calibrated for 1–3 simultaneous pointers & Gala Multipliers!). */
    fun getImperialWheelSlices(upgradeBoostCount: Int = 0): List<WheelSliceSpec> {
        val base = mutableListOf(
            WheelSliceSpec("CASH_3X", "3× BET", "GALA", 0xFF1F7A4C, 22, R.drawable.sym_masq_goblet),
            WheelSliceSpec("SPINS_PICK", "FREE SPINS", "CHOOSE RISK", 0xFFB45309, 14, R.drawable.prop_masq_mask),
            WheelSliceSpec("INNER_UPGRADE", "PALAZZO ↑", "INNER CLOCK", 0xFF9333EA, 11 + upgradeBoostCount * 4, R.drawable.sym_masq_crown),
            WheelSliceSpec("CASH_5X", "5× BET", "GALA", 0xFF2563EB, 18, R.drawable.sym_masq_gondola),
            WheelSliceSpec("MINI", "MINI", "JACKPOT", 0xFF0284C7, 10, R.drawable.sym_masq_violin),
            WheelSliceSpec("CASH_8X", "8× BET", "GALA", 0xFF15803D, 12, R.drawable.sym_masq_harlequin),
            WheelSliceSpec("INNER_UPGRADE", "PALAZZO ↑", "INNER CLOCK", 0xFFD97706, 9 + upgradeBoostCount * 4, R.drawable.sym_masq_crown),
            WheelSliceSpec("SPINS_PICK", "FREE SPINS", "CHOOSE RISK", 0xFFBE123C, 10, R.drawable.prop_masq_mask),
            WheelSliceSpec("CASH_12X", "12× BET", "ROYAL", 0xFF0F766E, 7, R.drawable.prop_masq_coin),
            WheelSliceSpec("MINOR", "MINOR", "JACKPOT", 0xFF7E22CE, 3, R.drawable.sym_masq_wild),
        )
        if (upgradeBoostCount > 0) {
            base[0] = WheelSliceSpec("INNER_UPGRADE", "PALAZZO ↑", "BOOSTED!", 0xFFD49E24, 15, R.drawable.sym_masq_crown)
        }
        return base
    }

    /** Inner Astral Palazzo Clock Wheel — Sovereign single-pointer tier with bet-scaled Major/Grand! */
    fun getImperialInnerWheelSlices(
        betCents: Long = 150L,
        majorPoolCents: Long = 100_000L,
        grandPoolCents: Long = 1_000_000L,
    ): List<WheelSliceSpec> {
        val safeMajor = majorPoolCents.coerceAtLeast(100_000L)
        val safeGrand = grandPoolCents.coerceAtLeast(1_000_000L)
        val majorW = ((2.5 * betCents / safeMajor) * 10_000.0).roundToLong().toInt().coerceIn(5, 900)
        val grandW = ((0.4 * betCents / safeGrand) * 10_000.0).roundToLong().toInt().coerceIn(1, 140)
        val remaining = (10_000 - majorW - grandW).coerceAtLeast(4_000)
        return listOf(
            WheelSliceSpec("CASH_12X", "12× BET", "PALAZZO", 0xFF15803D, (remaining * 0.30).toInt(), R.drawable.sym_masq_goblet),
            WheelSliceSpec("SPINS_PICK", "GALA SPINS", "CHOOSE RISK", 0xFFB45309, (remaining * 0.24).toInt(), R.drawable.prop_masq_mask),
            WheelSliceSpec("CASH_20X", "20× BET", "HIGH ROLL", 0xFF2563EB, (remaining * 0.22).toInt(), R.drawable.sym_masq_violin),
            WheelSliceSpec("MINOR", "MINOR", "JACKPOT", 0xFF7E22CE, (remaining * 0.14).toInt(), R.drawable.sym_masq_harlequin),
            WheelSliceSpec("CASH_35X", "35× BET", "VENETIAN!", 0xFFBE123C, (remaining * 0.10).toInt(), R.drawable.sym_masq_wild),
            WheelSliceSpec("MAJOR", "MAJOR", "PROGRESSIVE", 0xFFD49E24, majorW, R.drawable.prop_masq_coin),
            WheelSliceSpec("GRAND", "GRAND", "PROGRESSIVE", 0xFF991B1B, grandW, R.drawable.sym_masq_crown),
        )
    }

    /** Generates 12 velvet Venetian Masquerade Masks for the Pick-3 pre-wheel game. */
    fun generateImperialEnvelopes(): List<EnvelopePickSlot> {
        val pool = listOf(
            EnvelopeRewardType.EXTRA_POINTER,
            EnvelopeRewardType.EXTRA_POINTER,
            EnvelopeRewardType.EXTRA_POINTER,
            EnvelopeRewardType.WHEEL_MULT_2X,
            EnvelopeRewardType.WHEEL_MULT_2X,
            EnvelopeRewardType.WHEEL_MULT_2X,
            EnvelopeRewardType.WHEEL_MULT_2X,
            EnvelopeRewardType.WHEEL_MULT_3X,
            EnvelopeRewardType.WHEEL_MULT_3X,
            EnvelopeRewardType.WHEEL_MULT_5X,
            EnvelopeRewardType.UPGRADE_BOOST,
            EnvelopeRewardType.UPGRADE_BOOST,
        ).shuffled(rng)
        return pool.mapIndexed { idx, reward -> EnvelopePickSlot(index = idx, reward = reward) }
    }

    /**
     * Generates a 12-coin Match-3 Jackpot Pick board with exact bet-scaled Major/Grand odds (~17× avg EV).
     * Guarantees ONLY the selected targetWinner can form a 3-of-a-kind match regardless of flip order
     * (each non-winning tier appears strictly twice, creating authentic 2-of-3 near-miss tension!).
     */
    fun generateJackpotPickBoard(
        betCents: Long = 150L,
        majorPoolCents: Long = 100_000L,
        grandPoolCents: Long = 1_000_000L,
    ): List<JackpotPickCoin> {
        val safeMajor = majorPoolCents.coerceAtLeast(100_000L)
        val safeGrand = grandPoolCents.coerceAtLeast(1_000_000L)
        val majorW = ((1.4 * betCents / safeMajor) * 10_000.0).roundToLong().toInt().coerceIn(4, 800)
        val grandW = ((0.4 * betCents / safeGrand) * 10_000.0).roundToLong().toInt().coerceIn(1, 140)
        val remaining = (10_000 - majorW - grandW).coerceAtLeast(4_000)
        val miniW = (remaining * 0.72).toInt()
        val minorW = (remaining - miniW).coerceAtLeast(1)

        val targetWinner = weightedPick(
            listOf(
                JackpotTier.MINI to miniW,
                JackpotTier.MINOR to minorW,
                JackpotTier.MAJOR to majorW,
                JackpotTier.GRAND to grandW,
            )
        )
        // Losing tiers appear at most 2 times each (never 3!) so no losing tier can accidentally win.
        // Remaining 6 slots hold targetWinner (or 5 + 1 Wild Crown when losing tiers are capped at 1).
        val rawPool = mutableListOf<Pair<JackpotTier?, Boolean>>()
        JackpotTier.entries.forEach { tier ->
            val count = if (tier == targetWinner) 6 else 2
            repeat(count) { rawPool.add(tier to false) }
        }
        rawPool.shuffle(rng)
        return rawPool.mapIndexed { idx, (tier, isWild) ->
            JackpotPickCoin(index = idx, tier = tier, isWildCrown = isWild, isFlipped = false)
        }
    }

    fun getImperialVolatilityOptions(): List<FreeSpinsVolatilityOption> = listOf(
        FreeSpinsVolatilityOption(
            id = "IMP_BALANCED",
            title = "CANAL BALLROOM",
            subtitle = "Sticky 2×–3× Filigree Mask Wilds lock on the reels",
            badgeText = "8 FREE SPINS • BALANCED",
            spinsCount = 8,
            startingMultiplier = 1,
            expandingWilds = false,
            highWildBoost = false,
            accentHex = 0xFF34D399,
        ),
        FreeSpinsVolatilityOption(
            id = "IMP_HIGH",
            title = "GILDED CARNIVAL",
            subtitle = "Boosted 2×–5× Sticky Mask Wilds lock on the reels",
            badgeText = "6 FREE SPINS • HIGH RISK",
            spinsCount = 6,
            startingMultiplier = 1,
            expandingWilds = false,
            highWildBoost = true,
            accentHex = 0xFFFB7185,
        ),
        FreeSpinsVolatilityOption(
            id = "IMP_EXTREME",
            title = "GRAND PALAZZO VIP",
            subtitle = "Every Mask Wild EXPANDS to cover its ENTIRE reel!",
            badgeText = "4 FREE SPINS • EXTREME",
            spinsCount = 4,
            startingMultiplier = 1,
            expandingWilds = true,
            highWildBoost = true,
            accentHex = 0xFFF4D078,
        ),
    )

    fun getZeusVolatilityOptions(): List<FreeSpinsVolatilityOption> = listOf(
        FreeSpinsVolatilityOption(
            id = "ZEUS_15",
            title = "MOONLIT CONSERVATORY",
            subtitle = "Classic botanical snowball • 2×–50× Arcane Orbs",
            badgeText = "12 FREE SPINS • START 1×",
            spinsCount = 12,
            startingMultiplier = 1,
            accentHex = 0xFF38BDF8,
        ),
        FreeSpinsVolatilityOption(
            id = "ZEUS_10",
            title = "STARBLOOM ELIXIR",
            subtitle = "Instant 3× Elixir Chalice Multiplier from Spin 1!",
            badgeText = "8 FREE SPINS • START 3×",
            spinsCount = 8,
            startingMultiplier = 3,
            accentHex = 0xFFC084FC,
        ),
        FreeSpinsVolatilityOption(
            id = "ZEUS_6",
            title = "PHILOSOPHER'S BLOOM",
            subtitle = "High-voltage 8× Elixir Chalice Multiplier right away!",
            badgeText = "5 FREE SPINS • START 8×",
            spinsCount = 5,
            startingMultiplier = 8,
            accentHex = 0xFFF4D078,
        ),
    )

    fun getBonusBuyOptions(machine: SlotMachineType): List<BonusBuyOption> = when (machine) {
        SlotMachineType.WOLF_FRAMES -> listOf(
            BonusBuyOption("CORAL_COLLECT_SPINS", "PEARL COLLECT SPINS", "10 Cash-Collect Free Spins • Sweep Cash & Jackpot Pearls up to 10×!", 45, 0xFF2DD4BF),
            BonusBuyOption("CORAL_SUPER_TIDE", "GOLDEN TIDE SUPER SPINS", "10 Free Spins starting at 2× Multiplier + Boosted Pearl Density!", 70, 0xFFF4D078),
        )
        SlotMachineType.DRAGON_HOLD_SPIN -> listOf(
            BonusBuyOption("DRAGON_HOLD_2POT", "DUAL-CAULDRON CAVERN", "Guaranteed 6 Magma Orbs + 2 Active Lava Cauldrons", 75, 0xFF34D399),
            BonusBuyOption("DRAGON_HOLD_ALL3", "TRIPLE-CAULDRON ERUPTION", "ALL 3 CAULDRONS: 6-Row Cavern + Geode Orbs + Jackpot Pick!", 110, 0xFFFF7A26),
            BonusBuyOption("DRAGON_JACKPOT_PICK", "MATCH-3 JACKPOT PICK", "Jump directly into the 12-Coin Molten Gold Vault!", 20, 0xFFF4D078),
        )
        SlotMachineType.IMPERIAL_WHEEL -> listOf(
            BonusBuyOption("IMPERIAL_ENVELOPES", "VELVET MASKS + CLOCK WHEEL", "Pick 3 Masks → Multi-Pointer 2-Tier Clocktower Wheel", 60, 0xFFF4D078),
            BonusBuyOption("IMPERIAL_VOLATILITY", "MASQUERADE SPINS PICKER", "Choose 8 Canal, 6 Carnival, or 4 Grand Palazzo Spins!", 44, 0xFFFB7185),
        )
        SlotMachineType.ZEUS_CASCADES -> listOf(
            BonusBuyOption("ZEUS_FREE_SPINS", "MOONLIT FREE SPINS", "Choose Volatility (12@1×, 8@3×, or 5@8×) + Elixir Mult!", 30, 0xFF38BDF8),
            BonusBuyOption("ZEUS_SUPER_15X", "SUPER ALCHEMY (12 SPINS @ 5×)", "12 Full Spins starting with a 5× Elixir Multiplier!", 55, 0xFFC084FC),
        )
    }

    /** Generates 6 realistic starting Fireball Orbs for Virtual Feature Buy entry into Dragon Hold & Spin. */
    fun generateFeatureBuyDragonOrbs(betCents: Long, denom: Denomination, majorPoolCents: Long): Map<Int, SlotCell> {
        val spots = (0 until 15).shuffled(rng).take(6)
        return spots.associateWith {
            rollCleanDragonOrb(betCents, denom, allowMajor = false, majorPoolCents = majorPoolCents)
        }
    }

    fun getDailyWheelSlices(vipMultiplier: Double): List<WheelSliceSpec> {
        val baseValues = listOf(
            5_000L to 24,   // $50
            7_500L to 22,   // $75
            10_000L to 20,  // $100
            12_500L to 14,  // $125
            15_000L to 10,  // $150
            20_000L to 6,   // $200
            30_000L to 3,   // $300
            50_000L to 1,   // $500
        )
        val palette = listOf(
            0xFF0F766E, 0xFFB45309, 0xFF14532D, 0xFF1E3A8A,
            0xFF581C87, 0xFF9A3412, 0xFF065F46, 0xFFD49E24,
        )
        val dailyIcons = listOf(
            R.drawable.sym_coral_pearl,
            R.drawable.sym_magma_orb,
            R.drawable.prop_masq_mask,
            R.drawable.sym_alch_elixir,
            R.drawable.sym_alch_chalice,
            R.drawable.sym_magma_crown,
            R.drawable.prop_coral_pearl_vault,
            R.drawable.prop_masq_coin,
        )
        return baseValues.mapIndexed { idx, (baseCents, weight) ->
            val scaled = ((baseCents * vipMultiplier) / 100.0).roundToLong() * 100L
            WheelSliceSpec(
                id = scaled.toString(),
                label = "$${scaled / 100L}",
                subLabel = if (vipMultiplier > 1.0) "VIP BOOST" else "BONUS",
                colorArgb = palette[idx % palette.size],
                weight = weight,
                iconResId = dailyIcons[idx % dailyIcons.size],
            )
        }
    }

    fun pickWeightedSliceIndex(slices: List<WheelSliceSpec>): Int {
        val total = slices.sumOf { it.weight }.coerceAtLeast(1)
        var roll = rng.nextInt(total)
        slices.forEachIndexed { idx, slice ->
            roll -= slice.weight
            if (roll < 0) return idx
        }
        return 0
    }

    fun classifyWinTier(winCents: Long, betCents: Long, hitJackpot: Boolean): WinCelebrationTier {
        if (winCents <= 0L) return WinCelebrationTier.NONE
        if (hitJackpot) return WinCelebrationTier.JACKPOT
        val ratio = winCents.toDouble() / betCents.coerceAtLeast(1L)
        return when {
            ratio < 1.0 -> WinCelebrationTier.SUB_BET
            ratio < 15.0 -> WinCelebrationTier.REGULAR
            ratio < 30.0 -> WinCelebrationTier.BIG
            ratio < 60.0 -> WinCelebrationTier.MEGA
            else -> WinCelebrationTier.SUPER_MEGA
        }
    }

    private fun <T> weightedPick(entries: List<Pair<T, Int>>): T {
        val total = entries.sumOf { it.second }.coerceAtLeast(1)
        var roll = rng.nextInt(total)
        for ((item, weight) in entries) {
            roll -= weight
            if (roll < 0) return item
        }
        return entries.first().first
    }
}
