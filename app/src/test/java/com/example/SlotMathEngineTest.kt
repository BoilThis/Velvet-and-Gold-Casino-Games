package com.example

import com.example.data.CurrencyFormatter
import com.example.data.VipTier
import com.example.domain.Denomination
import com.example.domain.DragonPotType
import com.example.domain.DragonPowerOrbType
import com.example.domain.JackpotTier
import com.example.domain.SlotCell
import com.example.domain.SlotMachineType
import com.example.domain.SlotMathEngine
import com.example.domain.SlotSymbol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SlotMathEngineTest {

    @Test
    fun allFourMachinesEvaluateCleanlyOverSimulation() {
        val engine = SlotMathEngine(Random(42))
        for (machine in SlotMachineType.entries) {
            var totalWon = 0L
            var hitCount = 0
            val spins = 400
            val betCents = 250L
            var frames = List(15) { 0 }

            repeat(spins) {
                val eval = engine.evaluateBaseSpin(
                    machine = machine,
                    betCents = betCents,
                    denom = Denomination.ONE_CENT,
                    currentWolfFrames = frames,
                )
                assertEquals(machine.gridCols * machine.gridRows, eval.finalGrid.size)
                assertTrue("Win cents must never be negative", eval.totalWinCents >= 0L)
                if (eval.totalWinCents > 0L) hitCount++
                totalWon += eval.totalWinCents
                if (eval.updatedWolfFrames != null) frames = eval.updatedWolfFrames
            }
            assertTrue("Machine ${machine.id} should produce wins across $spins spins", hitCount > 0)
            assertTrue("Machine ${machine.id} should pay out positive total", totalWon > 0L)
        }
    }

    @Test
    fun coralBaseSpinsAreCleanFramelessWithCashPearlsAndScatterTriggers() {
        val engine = SlotMathEngine(Random(7))
        var sawPearlWithCash = false
        var sawScatterTrigger = false

        repeat(2_000) {
            val eval = engine.evaluateBaseSpin(
                machine = SlotMachineType.WOLF_FRAMES,
                betCents = 250L,
                denom = Denomination.ONE_CENT,
            )
            assertNull("Sunken Coral base spins must be clean and frameless", eval.updatedWolfFrames)
            assertEquals(15, eval.finalGrid.size)
            eval.finalGrid.filter { it.symbol == SlotSymbol.HARD_HAT }.forEach { pearl ->
                sawPearlWithCash = true
                assertTrue("Base-game Treasure Pearl must display cash value", pearl.orbCents > 0L)
                assertNull("Jackpot Pearls belong exclusively inside Free Spins", pearl.orbJackpot)
            }
            val scatters = eval.finalGrid.count { it.symbol == SlotSymbol.BUZZSAW }
            val expectedSpins = when {
                scatters >= 5 -> 20
                scatters == 4 -> 15
                scatters == 3 -> 10
                else -> 0
            }
            assertEquals(expectedSpins, eval.coralTriggerFreeSpinsCount)
            if (expectedSpins > 0) sawScatterTrigger = true
        }
        assertTrue("Base spins should land cash-tagged Treasure Pearls", sawPearlWithCash)
        assertTrue("3+ Electric Manta Scatters should trigger Cash-Collect Free Spins", sawScatterTrigger)
    }

    @Test
    fun vipTiersAndCurrencyFormattingMatchVegasSpec() {
        assertEquals(2_500L, VipTier.CLASSIC.maxUnlockedBetCents)
        assertEquals(5_000L, VipTier.GOLD.maxUnlockedBetCents)
        assertEquals(10_000L, VipTier.PLATINUM.maxUnlockedBetCents)

        assertEquals("$1,000.00", CurrencyFormatter.formatDisplayAmount(100_000L, showCredits = false, denomCents = 1L))
        assertEquals("100,000 CR", CurrencyFormatter.formatDisplayAmount(100_000L, showCredits = true, denomCents = 1L))
        assertEquals("20,000 CR", CurrencyFormatter.formatDisplayAmount(100_000L, showCredits = true, denomCents = 5L))
    }

    @Test
    fun dragonTriplePotExpandingRowsAndPowerOrbsWork() {
        val engine = SlotMathEngine(Random(123))
        val initial = (0 until 6).associateWith {
            SlotCell(SlotSymbol.FIREBALL_ORB, orbCents = 500L)
        }
        var landedUpperRow = false
        var landedPowerOrb = false
        val allPots = DragonPotType.entries.toSet()

        repeat(60) {
            val res = engine.rollHoldAndSpinRespin(
                lockedOrbs = initial,
                betCents = 250L,
                denom = Denomination.ONE_CENT,
                majorPoolCents = 100_000L,
                activePots = allPots,
                unlockedRows = 6,
            )
            if (res.keys.any { it >= 15 }) landedUpperRow = true
            if (res.values.any { it.powerOrbType != DragonPowerOrbType.NONE }) landedPowerOrb = true
            assertTrue(res.keys.all { it in 0 until 30 })
            assertTrue(res.values.all { it.orbCents > 0L })
        }
        assertTrue("Expanding 6-row vault should land orbs in rows 4-6", landedUpperRow)
        assertTrue("Jade Power Orbs pot should spawn power orbs", landedPowerOrb)
    }

    @Test
    fun imperialEnvelopesInnerWheelAndVolatilityOptionsValid() {
        val engine = SlotMathEngine(Random(99))
        val envelopes = engine.generateImperialEnvelopes()
        assertEquals(12, envelopes.size)
        assertTrue(envelopes.none { it.isOpened })

        val outerBoosted = engine.getImperialWheelSlices(upgradeBoostCount = 2)
        assertTrue(outerBoosted.any { it.id == "INNER_UPGRADE" })
        val inner = engine.getImperialInnerWheelSlices()
        assertTrue(inner.any { it.id == "GRAND" })

        val options = engine.getImperialVolatilityOptions()
        assertEquals(3, options.size)
        assertTrue(options.any { it.expandingWilds })
    }

    @Test
    fun zeusOlympusFreeSpinsAccumulatesPersistentGlobalMultiplier() {
        val engine = SlotMathEngine(Random(2026))
        var persistent = 5
        var grewMultiplier = false
        repeat(80) {
            val eval = engine.evaluateBaseSpin(
                machine = SlotMachineType.ZEUS_CASCADES,
                betCents = 250L,
                denom = Denomination.ONE_CENT,
                isZeusFreeSpin = true,
                zeusPersistentMultiplier = persistent,
            )
            assertTrue("Persistent multiplier must never shrink during Olympus Free Spins", eval.zeusNewPersistentMultiplier >= persistent)
            if (eval.zeusNewPersistentMultiplier > persistent) {
                grewMultiplier = true
                persistent = eval.zeusNewPersistentMultiplier
            }
        }
        assertTrue("Zeus Olympus Free Spins should accumulate global multiplier from orbs", grewMultiplier)
        assertEquals(3, engine.getZeusVolatilityOptions().size)
    }

    @Test
    fun matchThreeJackpotPickBoardIsAlwaysSolvable() {
        val engine = SlotMathEngine(Random(55))
        repeat(25) {
            val board = engine.generateJackpotPickBoard()
            assertEquals(12, board.size)
            val solvable = JackpotTier.entries.any { tier ->
                board.count { it.tier == tier || it.isWildCrown } >= 3
            }
            assertTrue("Match-3 Jackpot Pick board must always contain at least one 3-of-a-kind match", solvable)
        }
    }

    @Test
    fun allCabinetsExposeVirtualBonusBuyOptions() {
        val engine = SlotMathEngine(Random(1))
        for (machine in SlotMachineType.entries) {
            val opts = engine.getBonusBuyOptions(machine)
            assertTrue("Cabinet ${machine.id} must offer virtual feature buys", opts.size >= 2)
            assertTrue(opts.all { it.costMultiplier in 15..200 })
        }
    }

    @Test
    fun coralCashCollectFreeSpinsSweepsPearlsMultipliesCashAndTriggersTidalSurge() {
        val engine = SlotMathEngine(Random(2027))
        // Verify 4-stage Tidal Collector Trail mapping
        assertEquals(1, engine.coralTrailMultiplierForMantas(0))
        assertEquals(1, engine.coralTrailMultiplierForMantas(3))
        assertEquals(2, engine.coralTrailMultiplierForMantas(4))
        assertEquals(3, engine.coralTrailMultiplierForMantas(8))
        assertEquals(10, engine.coralTrailMultiplierForMantas(12))
        assertEquals(4, engine.coralTrailStageForMantas(14))

        var sawCollectBeam = false
        var sawMultiMantaSweep = false
        var sawTidalSurge = false
        var sawJackpotPearl = false

        repeat(4_000) {
            val eval = engine.evaluateCoralCashCollectFreeSpin(
                betCents = 250L,
                denom = Denomination.ONE_CENT,
                stageMultiplier = 3,
                majorPoolCents = 100_000L,
                grandPoolCents = 1_000_000L,
                isSuperBoost = false,
            )
            assertEquals(15, eval.finalGrid.size)
            // Every Buzzsaw cell inside FS must be marked as Golden Manta Collector
            eval.coralCollectorIndices.forEach { idx ->
                assertTrue(eval.finalGrid[idx].isCoralCollector)
            }
            if (eval.coralCollectBeams.isNotEmpty()) {
                sawCollectBeam = true
                if (eval.coralMantasLanded >= 2) sawMultiMantaSweep = true
                val expectedBeams = eval.coralMantasLanded * eval.coralCollectedPearlIndices.size
                assertEquals(expectedBeams, eval.coralCollectBeams.size)
                assertEquals(eval.coralCollectBeams.sumOf { it.multipliedCents }, eval.coralCollectCashCents)
                eval.coralCollectBeams.forEach { beam ->
                    if (beam.jackpotTier != null) {
                        sawJackpotPearl = true
                        // Jackpot Pearls pay exact tier amount, NOT multiplied by stage multiplier!
                        assertEquals(beam.rawCents, beam.multipliedCents)
                    } else {
                        // Cash Pearls scale cleanly by stageMultiplier (3x here)
                        assertEquals(beam.rawCents * 3L, beam.multipliedCents)
                    }
                }
            }
            if (eval.coralTidalSurgeIndices.isNotEmpty()) {
                sawTidalSurge = true
                assertTrue("Tidal Surge must spawn Pearls collected by landed Manta", eval.coralCollectBeams.isNotEmpty())
            }
        }
        assertTrue("Cash-Collect Free Spins should produce Pearl-to-Manta collect beams", sawCollectBeam)
        assertTrue("Multiple Mantas should sweep every Pearl once per Manta", sawMultiMantaSweep)
        assertTrue("Lone Manta should occasionally trigger Tidal Surge Rescue", sawTidalSurge)
        assertTrue("Jackpot Pearls should appear and collect inside Free Spins", sawJackpotPearl)
    }

    @Test
    fun dragonEmberFlightsAndImperialExpandingColumnsRecordedInEvaluation() {
        val engine = SlotMathEngine(Random(314))
        var sawEmberFlight = false
        repeat(80) {
            val eval = engine.evaluateBaseSpin(
                machine = SlotMachineType.DRAGON_HOLD_SPIN,
                betCents = 250L,
                denom = Denomination.ONE_CENT,
            )
            if (eval.dragonEmberFlights.isNotEmpty()) {
                sawEmberFlight = true
                assertTrue(
                    "Ember flights must originate from valid grid cells",
                    eval.dragonEmberFlights.all { it.fromCell in eval.finalGrid.indices },
                )
            }
        }
        assertTrue("Dragon spins should emit ember flights to metamorphic pots", sawEmberFlight)

        var sawExpandingWild = false
        repeat(80) {
            val eval = engine.evaluateBaseSpin(
                machine = SlotMachineType.IMPERIAL_WHEEL,
                betCents = 250L,
                denom = Denomination.ONE_CENT,
                imperialExpandingWilds = true,
            )
            if (eval.imperialExpandingCols.isNotEmpty()) {
                sawExpandingWild = true
                for (col in eval.imperialExpandingCols) {
                    assertTrue(col in 0..4)
                    for (row in 0..2) {
                        assertEquals(
                            SlotSymbol.MULTI_WILD,
                            eval.finalGrid[row * 5 + col].symbol,
                        )
                    }
                }
            }
        }
        assertTrue("Noir VIP expanding wilds mode should record expanded columns", sawExpandingWild)
    }
}
