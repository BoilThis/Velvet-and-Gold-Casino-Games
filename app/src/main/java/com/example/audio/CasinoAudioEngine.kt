package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural PCM Casino Audio Synthesizer using Android AudioTrack.
 * Generates mechanical reel tumblers, damped column stops, ascending scatter chimes,
 * pitch-bending anticipation risers with heartbeat, peg-synced wheel clacks,
 * Wolf huff gusts, Zeus thunder cracks, and Vegas bell count-up chords.
 */
class CasinoAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    var enabled: Boolean = true

    fun playSpinStart() {
        if (!enabled) return
        // Crisp brass button click + soft mechanical reel tumbler spin-up
        playPcm(buildToneSequence(listOf(
            ToneSegment(180.0, 260.0, 45, 0.35f, wave = WaveType.TRIANGLE),
            ToneSegment(95.0, 125.0, 140, 0.16f, wave = WaveType.NOISE_LOWPASS),
        )))
    }

    fun playReelStop(reelIndex: Int) {
        if (!enabled) return
        // Authentic damped mechanical cabinet thud slightly pitched by reel column
        val baseFreq = 115.0 + reelIndex * 11.0
        playPcm(buildPercussiveThud(baseFreq, durationMs = 75, volume = 0.42f))
    }

    fun playScatterLand(scatterCountSoFar: Int) {
        if (!enabled) return
        // Ascending Vegas pentatonic tension chime as Scatter/Hat/Orb #1, #2, #3+ drop
        val notes = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5)
        val freq = notes[(scatterCountSoFar - 1).coerceIn(0, notes.lastIndex)]
        playPcm(buildBellTone(freq, durationMs = 240, volume = 0.48f))
    }

    fun playAnticipationPulse(step: Int) {
        if (!enabled) return
        // Sub-bass heartbeat thump + rising metallic tension shimmer
        val riserFreq = 320.0 + (step * 42.0).coerceAtMost(560.0)
        val samples = (sampleRate * 0.19).toInt()
        val buf = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 11.0)
            val heartbeat = sin(2.0 * PI * 64.0 * t) * exp(-t * 18.0) * 0.6
            val tension = sin(2.0 * PI * (riserFreq + t * 180.0) * t) * env * 0.35
            val mixed = ((heartbeat + tension) * 0.45).coerceIn(-0.95, 0.95)
            buf[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(buf)
    }

    fun playSubBetTeaser() {
        if (!enabled) return
        // Understated two-note Vegas "LDW" metallic chime (not over-celebratory)
        playPcm(buildChord(listOf(587.33, 880.0), durationMs = 150, volume = 0.24f))
    }

    fun playRegularWin(multiplier: Double) {
        if (!enabled) return
        val notes = if (multiplier >= 5.0) {
            listOf(523.25, 659.25, 783.99, 1046.5, 1318.5)
        } else {
            listOf(523.25, 659.25, 783.99, 1046.5)
        }
        val segments = notes.mapIndexed { idx, freq ->
            ToneSegment(freq, freq * 1.005, 85 + idx * 12, 0.36f, WaveType.BELL)
        }
        playPcm(buildToneSequence(segments))
    }

    fun playBigWinFanfare(isGrand: Boolean = false) {
        if (!enabled) return
        val chords = if (isGrand) {
            listOf(
                listOf(523.25, 659.25, 783.99),
                listOf(587.33, 739.99, 880.0),
                listOf(659.25, 830.61, 987.77),
                listOf(783.99, 987.77, 1174.66, 1567.98),
            )
        } else {
            listOf(
                listOf(440.0, 554.37, 659.25),
                listOf(523.25, 659.25, 783.99),
                listOf(659.25, 783.99, 1046.5),
            )
        }
        val chunks = chords.mapIndexed { idx, freqs ->
            val dur = if (idx == chords.lastIndex) 380 else 150
            buildChord(freqs, dur, volume = 0.45f)
        }
        val total = chunks.sumOf { it.size }
        val combined = ShortArray(total)
        var offset = 0
        chunks.forEach { chunk ->
            chunk.copyInto(combined, offset)
            offset += chunk.size
        }
        playPcm(combined)
    }

    fun playCoinTick(stepIndex: Int) {
        if (!enabled) return
        val pitch = 1180.0 + (stepIndex % 8) * 65.0
        playPcm(buildBellTone(pitch, durationMs = 45, volume = 0.25f))
    }

    fun playWheelPegClick(speedRatio: Float) {
        if (!enabled) return
        // Crisp wooden/brass physical wheel flapper clack pitched subtly by velocity
        val freq = 900.0 + speedRatio.coerceIn(0f, 1f) * 420.0
        playPcm(buildPercussiveThud(freq, durationMs = 28, volume = 0.36f))
    }

    fun playWolfHuff() {
        if (!enabled) return
        // Filtered wind gust swoosh + dramatic house pop
        val samples = (sampleRate * 0.36).toInt()
        val buf = ShortArray(samples)
        var prev = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val env = sin(PI * (i.toDouble() / samples)).coerceAtLeast(0.0)
            val white = Random.nextDouble(-1.0, 1.0)
            prev = prev * 0.84 + white * 0.16
            val howl = sin(2.0 * PI * (240.0 - t * 90.0) * t) * 0.25
            val mixed = ((prev * 0.9 + howl) * env * 0.55).coerceIn(-0.95, 0.95)
            buf[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(buf)
    }

    fun playOrbLock(isCollector: Boolean = false) {
        if (!enabled) return
        if (isCollector) {
            playPcm(buildChord(listOf(392.0, 587.33, 783.99, 1174.66), durationMs = 290, volume = 0.48f))
        } else {
            playPcm(buildBellTone(698.46, durationMs = 170, volume = 0.42f))
        }
    }

    fun playThunderCascade(chainLevel: Int) {
        if (!enabled) return
        val base = 420.0 + (chainLevel * 95.0).coerceAtMost(760.0)
        val samples = (sampleRate * 0.22).toInt()
        val buf = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 12.0)
            val crack = Random.nextDouble(-1.0, 1.0) * exp(-t * 28.0) * 0.45
            val shimmer = sin(2.0 * PI * base * t) * 0.45 + sin(2.0 * PI * base * 1.5 * t) * 0.25
            val mixed = ((crack + shimmer * env) * 0.45).coerceIn(-0.95, 0.95)
            buf[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(buf)
    }

    fun playBuzzsawSlice() {
        if (!enabled) return
        // Metallic whining buzzsaw blade rev + welding spark crackle across the row
        val samples = (sampleRate * 0.42).toInt()
        val buf = ShortArray(samples)
        for (i in 0 until samples) {
            val p = i.toDouble() / samples
            val t = i.toDouble() / sampleRate
            val env = sin(PI * p).coerceAtLeast(0.0)
            val freq = 220.0 + 360.0 * sin(PI * p) + sin(2.0 * PI * 28.0 * t) * 25.0
            val saw = ((t * freq) % 1.0) * 2.0 - 1.0
            val whine = sin(2.0 * PI * (freq * 2.5) * t) * 0.32
            val spark = if (Random.nextDouble() < 0.08) Random.nextDouble(-0.9, 0.9) else 0.0
            val mixed = ((saw * 0.34 + whine + spark * 0.45) * env * 0.52).coerceIn(-0.95, 0.95)
            buf[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(buf)
    }

    fun playFrameUpgrade(level: Int) {
        if (!enabled) return
        when (level) {
            1 -> {
                // Straw frame: sunlit golden chime + breezy straw rustle
                playPcm(buildToneSequence(listOf(
                    ToneSegment(587.33, 659.25, 75, 0.32f, WaveType.BELL),
                    ToneSegment(880.0, 932.33, 95, 0.28f, WaveType.BELL),
                )))
            }
            2 -> {
                // Stick / Wood frame: crisp timber hammer knock + warm ascending chord
                val knock = buildPercussiveThud(190.0, durationMs = 55, volume = 0.44f)
                val chime = buildChord(listOf(523.25, 659.25, 783.99), durationMs = 150, volume = 0.36f)
                val combined = ShortArray(knock.size + chime.size)
                knock.copyInto(combined, 0)
                chime.copyInto(combined, knock.size)
                playPcm(combined)
            }
            else -> {
                // Brick Mansion frame: heavy masonry slam + triumphant golden royal triad
                val slam = buildPercussiveThud(110.0, durationMs = 85, volume = 0.55f)
                val royal = buildChord(listOf(523.25, 659.25, 783.99, 1046.5), durationMs = 240, volume = 0.46f)
                val combined = ShortArray(slam.size + royal.size)
                slam.copyInto(combined, 0)
                royal.copyInto(combined, slam.size)
                playPcm(combined)
            }
        }
    }

    fun playEmberLaunch() {
        if (!enabled) return
        // Warm rising molten shimmer whoosh arcing into the Dragon Pots
        playPcm(buildToneSequence(listOf(
            ToneSegment(340.0, 740.0, 140, 0.28f, WaveType.SINE),
            ToneSegment(740.0, 1180.0, 110, 0.24f, WaveType.BELL),
        )))
    }

    fun playPadlockShatter() {
        if (!enabled) return
        // Heavy metallic brass chain snap + fiery vault unlock burst
        val samples = (sampleRate * 0.38).toInt()
        val buf = ShortArray(samples)
        var lp = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val snap = if (t < 0.09) {
                (sin(2.0 * PI * 1420.0 * t) * 0.45 + sin(2.0 * PI * 2180.0 * t) * 0.35 + Random.nextDouble(-1.0, 1.0) * 0.4) * exp(-t * 28.0)
            } else {
                0.0
            }
            val n = Random.nextDouble(-1.0, 1.0)
            lp = lp * 0.80 + n * 0.20
            val fireWhoosh = lp * sin(PI * (i.toDouble() / samples)).coerceAtLeast(0.0) * 0.52
            val goldChord = (sin(2.0 * PI * 659.25 * t) + sin(2.0 * PI * 987.77 * t)) * 0.22 * exp(-t * 7.0)
            val mixed = ((snap + fireWhoosh + goldChord) * 0.58).coerceIn(-0.95, 0.95)
            buf[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(buf)
    }

    fun playWildExpand() {
        if (!enabled) return
        // Ascending gilded harp/brass glissando as full-reel Imperial Wild rises
        playPcm(buildToneSequence(listOf(
            ToneSegment(440.0, 554.37, 65, 0.34f, WaveType.BELL),
            ToneSegment(554.37, 659.25, 65, 0.38f, WaveType.BELL),
            ToneSegment(659.25, 880.0, 95, 0.42f, WaveType.BELL),
            ToneSegment(880.0, 1108.73, 130, 0.44f, WaveType.BELL),
        )))
    }

    fun playStickyClamp() {
        if (!enabled) return
        // Crisp metallic latch clamp + diamond sparkle ping
        val clack = buildPercussiveThud(460.0, durationMs = 36, volume = 0.42f)
        val ping = buildBellTone(1396.91, durationMs = 115, volume = 0.34f)
        val combined = ShortArray(clack.size + ping.size)
        clack.copyInto(combined, 0)
        ping.copyInto(combined, clack.size)
        playPcm(combined)
    }

    fun playOrbTransfer(index: Int) {
        if (!enabled) return
        // Ascending electric lightning zap chime as each Zeus Orb slams into the Global Pedestal
        val base = 523.25 + (index.coerceIn(0, 6) * 115.0)
        val samples = (sampleRate * 0.24).toInt()
        val buf = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 10.5) * (1.0 - exp(-t * 220.0))
            val zap = sin(2.0 * PI * (base + t * 520.0) * t) * 0.55 +
                sin(2.0 * PI * (base * 1.5) * t) * 0.25 +
                Random.nextDouble(-1.0, 1.0) * exp(-t * 32.0) * 0.28
            buf[i] = ((zap * env * 0.48).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        playPcm(buf)
    }

    fun playUiClick() {
        if (!enabled) return
        playPcm(buildPercussiveThud(520.0, durationMs = 22, volume = 0.22f))
    }

    private enum class WaveType { SINE, TRIANGLE, BELL, NOISE_LOWPASS }

    private data class ToneSegment(
        val startFreq: Double,
        val endFreq: Double,
        val durationMs: Int,
        val volume: Float,
        val wave: WaveType,
    )

    private fun buildToneSequence(segments: List<ToneSegment>): ShortArray {
        val totalSamples = segments.sumOf { (sampleRate * it.durationMs) / 1000 }
        val buf = ShortArray(totalSamples)
        var offset = 0
        var lowpass = 0.0
        for (seg in segments) {
            val count = (sampleRate * seg.durationMs) / 1000
            for (i in 0 until count) {
                val p = i.toDouble() / count.coerceAtLeast(1)
                val t = i.toDouble() / sampleRate
                val freq = seg.startFreq + (seg.endFreq - seg.startFreq) * p
                val env = (1.0 - p) * (1.0 - exp(-t * 140.0))
                val raw = when (seg.wave) {
                    WaveType.SINE -> sin(2.0 * PI * freq * t)
                    WaveType.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(2.0 * PI * freq * t))
                    WaveType.BELL -> sin(2.0 * PI * freq * t) * 0.7 + sin(2.0 * PI * freq * 2.0 * t) * 0.3
                    WaveType.NOISE_LOWPASS -> {
                        val n = Random.nextDouble(-1.0, 1.0)
                        lowpass = lowpass * 0.85 + n * 0.15
                        lowpass
                    }
                }
                val sample = (raw * env * seg.volume).coerceIn(-0.95, 0.95)
                buf[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            offset += count
        }
        return buf
    }

    private fun buildPercussiveThud(freq: Double, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 48.0)
            val f = freq * exp(-t * 16.0)
            val raw = sin(2.0 * PI * f * t) * 0.8 + Random.nextDouble(-1.0, 1.0) * 0.2
            buf[i] = ((raw * env * volume).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return buf
    }

    private fun buildBellTone(freq: Double, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 13.0) * (1.0 - exp(-t * 250.0))
            val raw = sin(2.0 * PI * freq * t) * 0.65 +
                sin(2.0 * PI * freq * 2.0 * t) * 0.25 +
                sin(2.0 * PI * freq * 3.0 * t) * 0.10
            buf[i] = ((raw * env * volume).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return buf
    }

    private fun buildChord(freqs: List<Double>, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val buf = ShortArray(count)
        val scale = 1.0 / freqs.size.coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 7.5) * (1.0 - exp(-t * 180.0))
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t) * 0.72 + sin(2.0 * PI * f * 2.0 * t) * 0.28
            }
            val mixed = (sum * scale * env * volume).coerceIn(-0.95, 0.95)
            buf[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        return buf
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        scope.launch {
            runCatching {
                val byteSize = samples.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(byteSize)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }
}
