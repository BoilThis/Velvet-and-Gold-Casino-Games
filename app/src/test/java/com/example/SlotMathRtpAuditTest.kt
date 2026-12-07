package com.example

import com.example.data.local.WalletSnapshot
import com.example.domain.Denomination
import com.example.domain.DragonPotType
import com.example.domain.DragonPowerOrbType
import com.example.domain.EnvelopeRewardType
import com.example.domain.JackpotTier
import com.example.domain.SlotCell
import com.example.domain.SlotMachineType
import com.example.domain.SlotMathEngine
import com.example.domain.SlotSymbol
import com.example.domain.WheelSliceSpec
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Full-Spectrum Monte Carlo RTP Certification Suite for Velvet & Gold.
 *
 * Mirrors the exact end-to-end game loops in SlotCabinetViewModel across all four cabinets:
 *  - Sunken Coral Kingdom (WOLF_FRAMES): clean frameless 243-Ways base game, 3/4/5 Electric Manta
 *    Scatters triggering 10/15/20 Cash-Collect Free Spins, Golden Manta Collector Wilds,
 *    22% Tidal Surge Rescue, Jackpot Pearls (Mini/Minor/Major/Grand), and 4-stage Tidal Trail (1x->2x->3x->10x, +10 spins).
 *  - Obsidian Magma Core (DRAGON_HOLD_SPIN): 25 paylines, Triple-Cauldron Hold & Spin with
 *    6-row unlocks (8/12/16), 2x Booster / Payer / +1 Max Heart / Collector orbs, Full-Board Grand,
 *    Gold Cauldron Match-3 Jackpot Pick, and Direct Gold Pick triggers.
 *  - Venetian Masquerade (IMPERIAL_WHEEL): 243 Ways + Multi-Wilds, Pick-3 Velvet Masks,
 *    Outer & Inner Clocktower Multi-Pointer Wheels (exact 270/180/0 deg pointer geometry),
 *    and Masquerade Volatility Free Spins (Sticky & Expanding Wilds).
 *  - Moonlit Alchemy Bloom (ZEUS_CASCADES): 6x5 Pay-Anywhere Cascades, Arcane Multiplier Orbs,
 *    Volatility Picker Free Spins with persistent accumulating global multiplier & retriggers.
 */
class SlotMathRtpAuditTest {

    companion object {
        private const val PRIMARY_SPINS_PER_CABINET = 250_000
        private const val DENOM_PARITY_SPINS = 100_000
        private const val FEATURE_BUY_TRIALS = 5_000
        private const val TARGET_MIN_RTP_PCT = 88.0
        private const val TARGET_MAX_RTP_PCT = 92.0
    }

    private data class SimulationMetrics(
        val machine: SlotMachineType,
        val denom: Denomination,
        val betCents: Long,
        val spins: Int,
        val totalWageredCents: Long,
        val baseWinCents: Long,
        val bonusWinCents: Long,
        val winningSpins: Int,
        val bonusTriggers: Int,
        val majorHits: Int,
        val grandHits: Int,
    ) {
        val totalWinCents: Long get() = baseWinCents + bonusWinCents
        val baseRtpPct: Double get() = baseWinCents * 100.0 / totalWageredCents
        val bonusRtpPct: Double get() = bonusWinCents * 100.0 / totalWageredCents
        val totalRtpPct: Double get() = totalWinCents * 100.0 / totalWageredCents
        val hitFreqPct: Double get() = winningSpins * 100.0 / spins
        val bonusFreqSpins: Double get() = if (bonusTriggers > 0) spins.toDouble() / bonusTriggers else Double.POSITIVE_INFINITY
        val avgBonusMult: Double get() = if (bonusTriggers > 0) (bonusWinCents.toDouble() / bonusTriggers) / betCents else 0.0

        fun summaryLine(): String = String.format(
            "%-22s [%s @ $%.2f] | Total RTP: %6.2f%% (Base: %5.2f%% + Bonus: %5.2f%%) | Hit: %5.1f%% | Bonus 1/%5.1f (Avg %5.1fx) | Maj:%d Grd:%d",
            machine.title,
            denom.label,
            betCents / 100.0,
            totalRtpPct,
            baseRtpPct,
            bonusRtpPct,
            hitFreqPct,
            bonusFreqSpins,
            avgBonusMult,
            majorHits,
            grandHits,
        )
    }

    @Test
    fun auditAllFourCabinetsStripTargetRtp() {
        val denom = Denomination.ONE_CENT
        val betCents = 150L // Default $1.50 bet on 1c denom
        val failures = mutableListOf<String>()

        println("=== VELVET & GOLD MONTE CARLO RTP AUDIT ($PRIMARY_SPINS_PER_CABINET spins/cabinet) ===")
        SlotMachineType.entries.forEachIndexed { idx, machine ->
            val metrics = simulateCabinet(
                machine = machine,
                denom = denom,
                betCents = betCents,
                spins = PRIMARY_SPINS_PER_CABINET,
                seed = 42_000L + idx * 1_009L,
            )
            println(metrics.summaryLine())
            if (metrics.totalRtpPct < TARGET_MIN_RTP_PCT || metrics.totalRtpPct > TARGET_MAX_RTP_PCT) {
                failures.add(
                    "${machine.title} RTP=${String.format("%.2f%%", metrics.totalRtpPct)} outside $TARGET_MIN_RTP_PCT%-$TARGET_MAX_RTP_PCT%"
                )
            }
        }
        println("=========================================================================")

        assertTrue(
            "Cabinets outside target Strip RTP range ($TARGET_MIN_RTP_PCT%-$TARGET_MAX_RTP_PCT%):\n${failures.joinToString("\n")}",
            failures.isEmpty(),
        )
    }

    @Test
    fun auditMultiDenominationRtpParity() {
        val configs = listOf(
            Denomination.ONE_CENT to 150L,
            Denomination.FIVE_CENT to 750L,
            Denomination.ONE_DOLLAR to 2_500L,
        )
        val failures = mutableListOf<String>()
        val perCabinetRtps = SlotMachineType.entries.associateWith { mutableListOf<Double>() }
        println("=== MULTI-DENOMINATION PARITY CHECK ($DENOM_PARITY_SPINS spins/config) ===")
        for ((denom, betCents) in configs) {
            SlotMachineType.entries.forEachIndexed { idx, machine ->
                val metrics = simulateCabinet(
                    machine = machine,
                    denom = denom,
                    betCents = betCents,
                    spins = DENOM_PARITY_SPINS,
                    seed = 99_000L + denom.cents * 31L + idx * 17L,
                )
                println(metrics.summaryLine())
                perCabinetRtps.getValue(machine).add(metrics.totalRtpPct)
                if (metrics.totalRtpPct < 83.0 || metrics.totalRtpPct > 97.0) {
                    failures.add(
                        "${machine.title} [${denom.label} @ $${betCents / 100.0}] RTP=${String.format("%.2f%%", metrics.totalRtpPct)}"
                    )
                }
            }
        }
        perCabinetRtps.forEach { (machine, rtps) ->
            val meanRtp = rtps.average()
            println(String.format("  -> %-22s 3-Denom Mean RTP: %6.2f%%", machine.title, meanRtp))
            if (meanRtp < TARGET_MIN_RTP_PCT || meanRtp > TARGET_MAX_RTP_PCT) {
                failures.add("${machine.title} 3-Denom Mean RTP=${String.format("%.2f%%", meanRtp)} outside $TARGET_MIN_RTP_PCT%-$TARGET_MAX_RTP_PCT%")
            }
        }
        println("=========================================================================")
        assertTrue(
            "Denomination parity violations:\n${failures.joinToString("\n")}",
            failures.isEmpty(),
        )
    }

    @Test
    fun auditFeatureBuyExpectedValue() {
        val denom = Denomination.ONE_CENT
        val betCents = 150L
        val failures = mutableListOf<String>()
        println("=== FEATURE BUY EXPECTED VALUE AUDIT ($FEATURE_BUY_TRIALS trials/buy) ===")
        SlotMachineType.entries.forEachIndexed { mIdx, machine ->
            val engine = SlotMathEngine(Random(77_000L + mIdx * 101L))
            val simRng = Random(88_000L + mIdx * 101L)
            for (option in engine.getBonusBuyOptions(machine)) {
                val costCents = betCents * option.costMultiplier
                var totalReturnCents = 0L
                val majorPool = WalletSnapshot.BASE_MAJOR_POOL_CENTS
                val grandPool = WalletSnapshot.BASE_GRAND_POOL_CENTS
                repeat(FEATURE_BUY_TRIALS) {
                    val payout = when (option.id) {
                        "CORAL_COLLECT_SPINS" -> resolveCoralCashCollectFreeSpins(
                            engine = engine,
                            initialSpins = 10,
                            startStage2 = false,
                            betCents = betCents,
                            denom = denom,
                            majorPool = majorPool,
                            grandPool = grandPool,
                        ).first
                        "CORAL_SUPER_TIDE" -> resolveCoralCashCollectFreeSpins(
                            engine = engine,
                            initialSpins = 10,
                            startStage2 = true,
                            betCents = betCents,
                            denom = denom,
                            majorPool = majorPool,
                            grandPool = grandPool,
                        ).first
                        "DRAGON_HOLD_2POT" -> {
                            val orbs = engine.generateFeatureBuyDragonOrbs(betCents, denom, majorPool)
                            val pots = DragonPotType.entries.shuffled(simRng).take(2).toSet()
                            resolveDragonHoldAndSpin(engine, simRng, orbs, pots, betCents, denom, majorPool, grandPool).first
                        }
                        "DRAGON_HOLD_ALL3" -> {
                            val orbs = engine.generateFeatureBuyDragonOrbs(betCents, denom, majorPool)
                            resolveDragonHoldAndSpin(engine, simRng, orbs, DragonPotType.entries.toSet(), betCents, denom, majorPool, grandPool).first
                        }
                        "DRAGON_JACKPOT_PICK" -> {
                            resolveJackpotPick(engine, betCents, denom, majorPool, grandPool).first
                        }
                        "IMPERIAL_ENVELOPES" -> {
                            resolveImperialEnvelopeAndWheel(engine, simRng, betCents, denom, majorPool, grandPool).first
                        }
                        "IMPERIAL_VOLATILITY" -> {
                            val opts = engine.getImperialVolatilityOptions()
                            resolveImperialFreeSpins(engine, opts[simRng.nextInt(opts.size)], betCents, denom)
                        }
                        "ZEUS_FREE_SPINS" -> {
                            val opts = engine.getZeusVolatilityOptions()
                            resolveZeusFreeSpins(engine, opts[simRng.nextInt(opts.size)], betCents, denom)
                        }
                        "ZEUS_SUPER_15X" -> {
                            val opt = engine.getZeusVolatilityOptions().first().copy(
                                id = "ZEUS_SUPER_15X",
                                spinsCount = 12,
                                startingMultiplier = 5,
                            )
                            resolveZeusFreeSpins(engine, opt, betCents, denom)
                        }
                        else -> 0L
                    }
                    totalReturnCents += payout
                }
                val evPct = totalReturnCents * 100.0 / (costCents.toDouble() * FEATURE_BUY_TRIALS)
                println(String.format("%-22s | %-20s (%3dx) | Buy EV: %6.2f%%", machine.title, option.id, option.costMultiplier, evPct))
                if (evPct < 78.0 || evPct > 98.0) {
                    failures.add("${option.id} EV=${String.format("%.2f%%", evPct)} outside 78%-98%")
                }
            }
        }
        println("=========================================================================")
        assertTrue(
            "Feature Buy EVs outside 78%-98%:\n${failures.joinToString("\n")}",
            failures.isEmpty(),
        )
    }

    private fun simulateCabinet(
        machine: SlotMachineType,
        denom: Denomination,
        betCents: Long,
        spins: Int,
        seed: Long,
    ): SimulationMetrics {
        val rng = Random(seed)
        val engine = SlotMathEngine(rng)
        val simRng = Random(seed + 7_919L)

        var wolfFrames = List(15) { 0 }
        var majorPool = WalletSnapshot.BASE_MAJOR_POOL_CENTS
        var grandPool = WalletSnapshot.BASE_GRAND_POOL_CENTS

        var baseWinCents = 0L
        var bonusWinCents = 0L
        var winningSpins = 0
        var bonusTriggers = 0
        var majorHits = 0
        var grandHits = 0

        val totalWagered = betCents * spins.toLong()

        for (i in 0 until spins) {
            // Exact WalletPreferences progressive pool accrual
            majorPool += (betCents * 6L / 1000L).coerceAtLeast(1L)
            grandPool += (betCents * 9L / 1000L).coerceAtLeast(1L)

            val eval = engine.evaluateBaseSpin(
                machine = machine,
                betCents = betCents,
                denom = denom,
            )

            var spinWin = eval.totalWinCents
            baseWinCents += eval.totalWinCents

            var triggered = false
            var bWin = 0L
            var hitMajor = false
            var hitGrand = false

            when {
                eval.coralTriggerFreeSpinsCount > 0 -> {
                    triggered = true
                    val res = resolveCoralCashCollectFreeSpins(
                        engine = engine,
                        initialSpins = eval.coralTriggerFreeSpinsCount,
                        startStage2 = false,
                        betCents = betCents,
                        denom = denom,
                        majorPool = majorPool,
                        grandPool = grandPool,
                    )
                    bWin = res.first
                    hitMajor = res.second
                    hitGrand = res.third
                }
                eval.triggerHoldAndSpin -> {
                    triggered = true
                    val initialLocked = eval.finalGrid.withIndex()
                        .filter { it.value.symbol == SlotSymbol.FIREBALL_ORB }
                        .associate { it.index to it.value }
                    val pots = eval.triggerDragonPots.ifEmpty { setOf(DragonPotType.CRIMSON_EXPAND) }
                    val res = resolveDragonHoldAndSpin(engine, simRng, initialLocked, pots, betCents, denom, majorPool, grandPool)
                    bWin = res.first
                    hitMajor = res.second
                    hitGrand = res.third
                }
                eval.triggerJackpotPick -> {
                    triggered = true
                    val res = resolveJackpotPick(engine, betCents, denom, majorPool, grandPool)
                    bWin = res.first
                    hitMajor = res.second
                    hitGrand = res.third
                }
                eval.triggerImperialWheel -> {
                    triggered = true
                    val res = resolveImperialEnvelopeAndWheel(engine, simRng, betCents, denom, majorPool, grandPool)
                    bWin = res.first
                    hitMajor = res.second
                    hitGrand = res.third
                }
                eval.triggerZeusFreeSpins -> {
                    triggered = true
                    val opts = engine.getZeusVolatilityOptions()
                    val pickedOpt = opts[simRng.nextInt(opts.size)]
                    bWin = resolveZeusFreeSpins(engine, pickedOpt, betCents, denom)
                }
            }

            if (triggered) {
                bonusTriggers++
                bonusWinCents += bWin
                spinWin += bWin
            }
            if (hitMajor) {
                majorHits++
                majorPool = WalletSnapshot.BASE_MAJOR_POOL_CENTS
            }
            if (hitGrand) {
                grandHits++
                grandPool = WalletSnapshot.BASE_GRAND_POOL_CENTS
            }
            if (spinWin > 0L) winningSpins++
        }

        return SimulationMetrics(
            machine = machine,
            denom = denom,
            betCents = betCents,
            spins = spins,
            totalWageredCents = totalWagered,
            baseWinCents = baseWinCents,
            bonusWinCents = bonusWinCents,
            winningSpins = winningSpins,
            bonusTriggers = bonusTriggers,
            majorHits = majorHits,
            grandHits = grandHits,
        )
    }

    private fun resolveCoralCashCollectFreeSpins(
        engine: SlotMathEngine,
        initialSpins: Int,
        startStage2: Boolean,
        betCents: Long,
        denom: Denomination,
        majorPool: Long,
        grandPool: Long,
    ): Triple<Long, Boolean, Boolean> {
        var spinsLeft = initialSpins
        var mantasCollected = if (startStage2) 4 else 0
        var activeMult = engine.coralTrailMultiplierForMantas(mantasCollected)
        var totalWin = 0L
        var hitMajor = false
        var hitGrand = false
        var safety = 0

        while (spinsLeft > 0 && safety < 60) {
            spinsLeft--
            safety++
            val eval = engine.evaluateCoralCashCollectFreeSpin(
                betCents = betCents,
                denom = denom,
                stageMultiplier = activeMult,
                majorPoolCents = majorPool,
                grandPoolCents = grandPool,
                isSuperBoost = startStage2,
            )
            totalWin += eval.totalWinCents
            if (JackpotTier.MAJOR in eval.coralCollectJackpotTiers) hitMajor = true
            if (JackpotTier.GRAND in eval.coralCollectJackpotTiers) hitGrand = true

            if (eval.coralMantasLanded > 0) {
                val prev = mantasCollected
                mantasCollected += eval.coralMantasLanded
                val milestones = listOf(4, 8, 12).count { m -> prev < m && mantasCollected >= m }
                if (milestones > 0) {
                    spinsLeft += milestones * 10
                    activeMult = engine.coralTrailMultiplierForMantas(mantasCollected)
                }
            }
        }
        return Triple(totalWin, hitMajor, hitGrand)
    }

    private fun resolveDragonHoldAndSpin(
        engine: SlotMathEngine,
        simRng: Random,
        initialLocked: Map<Int, SlotCell>,
        activePots: Set<DragonPotType>,
        betCents: Long,
        denom: Denomination,
        majorPool: Long,
        grandPool: Long,
    ): Triple<Long, Boolean, Boolean> {
        val locked = initialLocked.toMutableMap()
        var respins = 3
        var maxRespins = 3
        var unlockedRows = computeDragonUnlockedRows(activePots, locked.size)
        var safety = 0

        while (respins > 0 && safety < 60) {
            safety++
            respins--
            val newOrbs = engine.rollHoldAndSpinRespin(locked, betCents, denom, majorPool, activePots, unlockedRows)
            if (newOrbs.isNotEmpty()) {
                newOrbs.forEach { (idx, orb) -> locked[idx] = orb }
                newOrbs.forEach { (idx, orb) ->
                    when (orb.powerOrbType) {
                        DragonPowerOrbType.DOUBLE_BOOSTER -> {
                            val cands = locked.entries
                                .filter { it.key != idx && it.value.orbJackpot == null }
                                .shuffled(simRng)
                                .take(2)
                            cands.forEach { (k, cell) -> locked[k] = cell.copy(orbCents = cell.orbCents * 2L) }
                        }
                        DragonPowerOrbType.PAYER -> {
                            val boost = orb.orbCents
                            locked.keys.filter { it != idx }.forEach { k ->
                                val existing = locked[k] ?: return@forEach
                                locked[k] = existing.copy(orbCents = existing.orbCents + boost)
                            }
                        }
                        DragonPowerOrbType.EXTRA_SPIN_HEART -> {
                            maxRespins = 4
                        }
                        DragonPowerOrbType.COLLECTOR -> {
                            val absorbed = locked.entries.filter { it.key != idx }.sumOf { it.value.orbCents }
                            locked[idx] = orb.copy(orbCents = maxOf(orb.orbCents, absorbed))
                        }
                        DragonPowerOrbType.NONE -> Unit
                    }
                }
                respins = maxRespins
            }
            unlockedRows = computeDragonUnlockedRows(activePots, locked.size)
            if (locked.size >= unlockedRows * 5) break
        }

        val boardFull = locked.size >= unlockedRows * 5
        var total = locked.values.sumOf { it.orbCents } + if (boardFull) grandPool else 0L
        var hitMajor = locked.values.any { it.orbJackpot == JackpotTier.MAJOR }
        var hitGrand = boardFull

        if (DragonPotType.GOLD_JACKPOT_PICK in activePots) {
            val pickRes = resolveJackpotPick(engine, betCents, denom, majorPool, grandPool)
            total += pickRes.first
            hitMajor = hitMajor || pickRes.second
            hitGrand = hitGrand || pickRes.third
        }

        return Triple(total, hitMajor, hitGrand)
    }

    private fun computeDragonUnlockedRows(activePots: Set<DragonPotType>, lockedCount: Int): Int {
        if (DragonPotType.CRIMSON_EXPAND !in activePots) return 3
        return when {
            lockedCount >= 16 -> 6
            lockedCount >= 12 -> 5
            lockedCount >= 8 -> 4
            else -> 3
        }
    }

    private fun resolveJackpotPick(
        engine: SlotMathEngine,
        betCents: Long,
        denom: Denomination,
        majorPool: Long,
        grandPool: Long,
    ): Triple<Long, Boolean, Boolean> {
        val board = engine.generateJackpotPickBoard(betCents, majorPool, grandPool)
        // Simulate player flipping coins sequentially in shuffled order until 3 of a tier match (exact ViewModel rule!)
        val counts = mutableMapOf<JackpotTier, Int>()
        var wonTier = JackpotTier.MINI
        for (coin in board) {
            if (coin.isWildCrown) {
                JackpotTier.entries.forEach { t -> counts[t] = (counts[t] ?: 0) + 1 }
            } else if (coin.tier != null) {
                counts[coin.tier] = (counts[coin.tier] ?: 0) + 1
            }
            val winner = listOf(JackpotTier.GRAND, JackpotTier.MAJOR, JackpotTier.MINOR, JackpotTier.MINI)
                .firstOrNull { (counts[it] ?: 0) >= 3 }
            if (winner != null) {
                wonTier = winner
                break
            }
        }
        val prize = when (wonTier) {
            JackpotTier.MINI -> denom.miniCents
            JackpotTier.MINOR -> denom.minorCents
            JackpotTier.MAJOR -> majorPool
            JackpotTier.GRAND -> grandPool
        }
        return Triple(prize, wonTier == JackpotTier.MAJOR, wonTier == JackpotTier.GRAND)
    }

    private fun resolveImperialEnvelopeAndWheel(
        engine: SlotMathEngine,
        simRng: Random,
        betCents: Long,
        denom: Denomination,
        majorPool: Long,
        grandPool: Long,
    ): Triple<Long, Boolean, Boolean> {
        val envelopes = engine.generateImperialEnvelopes()
        var pointers = 1
        var mult = 1
        var upgrades = 0
        for (slot in envelopes.take(3)) {
            when (slot.reward) {
                EnvelopeRewardType.EXTRA_POINTER -> pointers = (pointers + 1).coerceAtMost(3)
                EnvelopeRewardType.WHEEL_MULT_2X -> mult = if (mult == 1) 2 else (mult + 1).coerceAtMost(5)
                EnvelopeRewardType.WHEEL_MULT_3X -> mult = if (mult == 1) 3 else (mult + 2).coerceAtMost(5)
                EnvelopeRewardType.WHEEL_MULT_5X -> mult = 5
                EnvelopeRewardType.UPGRADE_BOOST -> upgrades++
            }
        }

        val outerSlices = engine.getImperialWheelSlices(upgradeBoostCount = upgrades)
        val outerTarget = engine.pickWeightedSliceIndex(outerSlices)
        val outerLanded = resolveMultiPointerSlices(outerSlices, outerTarget, pointers)

        var total = 0L
        var hitInner = false
        var hitSpins = false
        var hitMajor = false
        var hitGrand = false

        fun applySlices(landed: List<WheelSliceSpec>, isInner: Boolean, activeMult: Int) {
            landed.forEach { s ->
                when (s.id) {
                    "INNER_UPGRADE" -> if (!isInner) hitInner = true
                    "SPINS_PICK", "SPINS_8", "SPINS_12" -> hitSpins = true
                    "CASH_3X" -> total += betCents * 3L * activeMult
                    "CASH_5X" -> total += betCents * 5L * activeMult
                    "CASH_8X" -> total += betCents * 8L * activeMult
                    "CASH_10X" -> total += betCents * 10L * activeMult
                    "CASH_12X" -> total += betCents * 12L * activeMult
                    "CASH_15X" -> total += betCents * 15L * activeMult
                    "CASH_20X" -> total += betCents * 20L * activeMult
                    "CASH_25X" -> total += betCents * 25L * activeMult
                    "CASH_35X" -> total += betCents * 35L * activeMult
                    "CASH_50X" -> total += betCents * 50L * activeMult
                    "CASH_60X" -> total += betCents * 60L * activeMult
                    "CASH_120X" -> total += betCents * 120L * activeMult
                    "MINI" -> total += denom.miniCents
                    "MINOR" -> total += denom.minorCents
                    "MAJOR" -> {
                        total += majorPool
                        hitMajor = true
                    }
                    "GRAND" -> {
                        total += grandPool
                        hitGrand = true
                    }
                    else -> total += betCents * 5L * activeMult
                }
            }
        }

        applySlices(outerLanded, isInner = false, activeMult = mult)

        if (hitInner) {
            val innerSlices = engine.getImperialInnerWheelSlices(betCents, majorPool, grandPool)
            val innerTarget = engine.pickWeightedSliceIndex(innerSlices)
            val innerLanded = resolveMultiPointerSlices(innerSlices, innerTarget, activePointerCount = 1)
            applySlices(innerLanded, isInner = true, activeMult = mult.coerceAtMost(3))
        }

        if (hitSpins) {
            val opts = engine.getImperialVolatilityOptions()
            val chosen = opts[simRng.nextInt(opts.size)]
            total += resolveImperialFreeSpins(engine, chosen, betCents, denom)
        }

        return Triple(total, hitMajor, hitGrand)
    }

    /** Exact geometric mirror of InteractiveWheelOverlay pointer angles (270°, 180°, 0°). */
    private fun resolveMultiPointerSlices(
        slices: List<WheelSliceSpec>,
        targetSliceIndex: Int,
        activePointerCount: Int,
    ): List<WheelSliceSpec> {
        val sliceSweep = 360.0 / slices.size
        val safeTarget = targetSliceIndex.coerceIn(0, slices.lastIndex)
        val targetCenterDeg = (safeTarget + 0.5) * sliceSweep
        val finalAngle = (270.0 - targetCenterDeg + 360.0) % 360.0
        val pointerAngles = when (activePointerCount.coerceIn(1, 3)) {
            1 -> listOf(270.0)
            2 -> listOf(270.0, 180.0)
            else -> listOf(270.0, 180.0, 0.0)
        }
        return pointerAngles.map { pAngle ->
            val localDeg = ((pAngle - finalAngle) % 360.0 + 360.0) % 360.0
            val idx = (localDeg / sliceSweep).toInt().coerceIn(0, slices.lastIndex)
            slices[idx]
        }
    }

    private fun resolveImperialFreeSpins(
        engine: SlotMathEngine,
        option: com.example.domain.FreeSpinsVolatilityOption,
        betCents: Long,
        denom: Denomination,
    ): Long {
        val stickyWilds = mutableMapOf<Int, Int>()
        var total = 0L
        repeat(option.spinsCount) {
            val eval = engine.evaluateBaseSpin(
                machine = SlotMachineType.IMPERIAL_WHEEL,
                betCents = betCents,
                denom = denom,
                stickyWildIndices = if (option.expandingWilds) emptyMap() else stickyWilds.toMap(),
                imperialExpandingWilds = option.expandingWilds,
                imperialHighWildBoost = option.highWildBoost,
            )
            if (!option.expandingWilds) {
                eval.finalGrid.forEachIndexed { idx, cell ->
                    if (cell.symbol == SlotSymbol.MULTI_WILD && idx !in stickyWilds && stickyWilds.size < 4) {
                        stickyWilds[idx] = cell.multiplierValue
                    }
                }
            }
            total += eval.totalWinCents
        }
        return total
    }

    private fun resolveZeusFreeSpins(
        engine: SlotMathEngine,
        option: com.example.domain.FreeSpinsVolatilityOption,
        betCents: Long,
        denom: Denomination,
    ): Long {
        var spinsLeft = option.spinsCount
        var persistentMult = option.startingMultiplier.coerceAtLeast(1)
        var total = 0L
        var safety = 0
        while (spinsLeft > 0 && safety < 45) {
            spinsLeft--
            safety++
            val eval = engine.evaluateBaseSpin(
                machine = SlotMachineType.ZEUS_CASCADES,
                betCents = betCents,
                denom = denom,
                isZeusFreeSpin = true,
                zeusPersistentMultiplier = persistentMult,
            )
            if (eval.zeusNewPersistentMultiplier > persistentMult) {
                persistentMult = eval.zeusNewPersistentMultiplier
            }
            if (eval.zeusRetriggerSpins > 0) {
                spinsLeft += eval.zeusRetriggerSpins
            }
            total += eval.totalWinCents
        }
        return total
    }
}
