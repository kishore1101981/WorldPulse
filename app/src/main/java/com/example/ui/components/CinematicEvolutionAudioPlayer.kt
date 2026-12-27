package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Zero-asset polyphonic keyboard synthesizer playing a Mission: Impossible-style
 * 5/4 theme on a rich layered grand/electric keyboard timbre.
 *
 * - Default 1.0× visual speed maps directly to exact normal (1.0×) tempo & pitch.
 * - Features real-time volume slider control, mute, pause, and speed scaling (0.5×–8×).
 * - Resolves smoothly into a warm triumphant major keyboard chord during the finale.
 */
class CinematicEvolutionAudioPlayer {

    companion object {
        private const val SAMPLE_RATE = 44_100
    }

    private data class KeyNote(
        val timeSec: Double,
        val freq: Double,
        val durSec: Double,
        val vel: Double
    )

    private val isMuted = AtomicBoolean(false)
    private val isPaused = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)

    @Volatile
    private var volume: Float = 0.80f

    @Volatile
    private var visualSpeed: Double = 1.0

    @Volatile
    private var isFinale: Boolean = false

    @Volatile
    private var timelineProgress: Double = 0.0

    private var audioThread: Thread? = null

    fun startSoundtrack() {
        if (audioThread != null || isReleased.get()) return
        audioThread = Thread {
            runKeyboardThemeLoop()
        }.apply {
            name = "WorldPulse-MIKeyboardTheme"
            isDaemon = true
            start()
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted.set(muted)
    }

    fun setPaused(paused: Boolean) {
        isPaused.set(paused)
    }

    fun setVolume(level: Float) {
        volume = level.coerceIn(0f, 1f)
    }

    /**
     * Visual speed range: 0.5× .. 8.0×.
     * Baseline: 1.0× visual speed == exact normal (1.0×) keyboard music speed & pitch.
     */
    fun setPlaybackSpeed(speed: Float) {
        visualSpeed = speed.toDouble().coerceIn(0.5, 8.0)
    }

    fun updateTimelineState(progress: Float, inFinale: Boolean) {
        timelineProgress = progress.toDouble().coerceIn(0.0, 1.0)
        isFinale = inFinale
    }

    /**
     * Synthesizes a single piano/keyboard note with subtle steel-string inharmonicity,
     * unison detune, and soft hammer click.
     */
    private fun renderKeyboardTone(
        dt: Double,
        freq: Double,
        decayRate: Double,
        brightness: Double = 1.0
    ): Double {
        if (dt < 0.0 || dt > 1.2) return 0.0
        val attack = if (dt < 0.005) dt / 0.005 else 1.0
        val env = attack * exp(-dt * decayRate)
        if (env < 0.001) return 0.0

        val b = 0.00016
        val p1 = 2.0 * PI * freq * dt
        val h1 = sin(p1 * 0.9991) * 0.52 + sin(p1 * 1.0009) * 0.48
        val f2 = freq * 2.0 * sqrt(1.0 + b * 4.0)
        val f3 = freq * 3.0 * sqrt(1.0 + b * 9.0)
        val h2 = sin(2.0 * PI * f2 * dt) * 0.36 * brightness * exp(-dt * 2.2)
        val h3 = sin(2.0 * PI * f3 * dt) * 0.16 * brightness * exp(-dt * 4.6)
        val click = if (dt < 0.008) sin(2.0 * PI * (freq * 4.5).coerceAtMost(3800.0) * dt) * 0.12 * exp(-dt * 320.0) else 0.0
        return (h1 + h2 + h3 + click) * env
    }

    private fun runKeyboardThemeLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        // Classic 5/4 Mission: Impossible keyboard groove (~156 BPM -> 1 eighth note = 0.192s)
        val e = 0.192
        val barSec = 10.0 * e // 5/4 bar = 10 eighth notes (3+3+2+2 feel)
        val totalBars = 4
        val loopSec = barSec * totalBars

        // Bass ostinato played on lower piano keys: G2, G2, Bb2, C3 (hits at 0, 3, 6, 8)
        val bassNotes = ArrayList<KeyNote>()
        for (bar in 0 until totalBars) {
            val offset = bar * barSec
            bassNotes.add(KeyNote(offset + 0.0 * e, 98.00, 0.48, 0.92)) // G2
            bassNotes.add(KeyNote(offset + 0.0 * e, 196.00, 0.34, 0.55)) // G3 octave punch
            bassNotes.add(KeyNote(offset + 3.0 * e, 98.00, 0.48, 0.88)) // G2
            bassNotes.add(KeyNote(offset + 3.0 * e, 196.00, 0.34, 0.52)) // G3
            bassNotes.add(KeyNote(offset + 6.0 * e, 116.54, 0.36, 0.82)) // Bb2
            bassNotes.add(KeyNote(offset + 8.0 * e, 130.81, 0.36, 0.85)) // C3
        }

        // Upper keyboard spy melody motif (iconic alternating minor phrases in G minor)
        val melodyNotes = listOf(
            // Bar 0: G minor driving hook (D5-F5-G5 echo)
            KeyNote(0.0 * e, 587.33, 0.32, 0.72), // D5
            KeyNote(1.5 * e, 587.33, 0.24, 0.65),
            KeyNote(3.0 * e, 698.46, 0.30, 0.78), // F5
            KeyNote(4.5 * e, 783.99, 0.40, 0.86), // G5
            KeyNote(6.0 * e, 587.33, 0.32, 0.72), // D5
            KeyNote(7.5 * e, 523.25, 0.28, 0.68), // C5
            KeyNote(8.5 * e, 554.37, 0.30, 0.76), // C#5 tension

            // Bar 1: Chromatic spy motif answer
            KeyNote(barSec + 0.0 * e, 587.33, 0.30, 0.74), // D5
            KeyNote(barSec + 3.0 * e, 466.16, 0.36, 0.78), // Bb4
            KeyNote(barSec + 6.0 * e, 392.00, 0.48, 0.82), // G4
            KeyNote(barSec + 8.0 * e, 466.16, 0.34, 0.68), // Bb4

            // Bar 2: Higher keyboard urgency phrase
            KeyNote(2 * barSec + 0.0 * e, 783.99, 0.28, 0.82), // G5
            KeyNote(2 * barSec + 1.5 * e, 783.99, 0.22, 0.70),
            KeyNote(2 * barSec + 3.0 * e, 880.00, 0.26, 0.80), // A5
            KeyNote(2 * barSec + 4.5 * e, 932.33, 0.34, 0.86), // Bb5
            KeyNote(2 * barSec + 6.0 * e, 783.99, 0.30, 0.76), // G5
            KeyNote(2 * barSec + 8.0 * e, 698.46, 0.32, 0.76), // F5

            // Bar 3: Resolve down into the next cycle
            KeyNote(3 * barSec + 0.0 * e, 587.33, 0.30, 0.76), // D5
            KeyNote(3 * barSec + 3.0 * e, 523.25, 0.30, 0.72), // C5
            KeyNote(3 * barSec + 6.0 * e, 466.16, 0.32, 0.78), // Bb4
            KeyNote(3 * barSec + 8.0 * e, 392.00, 0.50, 0.84)  // G4
        )

        // Subtle crisp keyboard rim/hi-hat rhythmic tick keeping the 5/4 pulse taut
        val hatTimes = doubleArrayOf(0.0, 2.0 * e, 3.0 * e, 5.0 * e, 6.0 * e, 8.0 * e)
        val rng = Random(504L)
        val finaleChordFreqs = doubleArrayOf(196.00, 246.94, 293.66, 392.00, 493.88, 587.33) // Grand G major resolve

        val chunkSamples = 1024
        val buffer = ShortArray(chunkSamples)
        var tGlobal = 0.0
        var finaleElapsed = 0.0
        var smoothedPitch = 1.0
        var smoothedEnergy = 0.5

        try {
            track.play()
            while (!isReleased.get()) {
                val paused = isPaused.get()
                val muted = isMuted.get()
                val vol = if (muted) 0f else volume
                val vSpeed = visualSpeed // 1.0x visual speed == exact 1.0x normal tempo & pitch!
                val inFinale = isFinale
                val prog = timelineProgress

                if (paused) {
                    buffer.fill(0)
                    track.write(buffer, 0, chunkSamples)
                    continue
                }

                // Gentle pitch lift only when the user speeds up/slows down from 1.0x
                val targetPitch = when {
                    vSpeed < 1.0 -> 0.90 + ((vSpeed - 0.5) / 0.5) * 0.10
                    else -> 1.0 + ((vSpeed - 1.0) / 7.0) * 0.28
                }
                val dtSample = vSpeed / SAMPLE_RATE
                val decayScale = (0.85 + 0.25 * vSpeed).coerceIn(0.75, 2.4)

                for (i in 0 until chunkSamples) {
                    smoothedPitch += (targetPitch - smoothedPitch) * 0.0005
                    smoothedEnergy += ((0.55 + prog * 0.45) - smoothedEnergy) * 0.0004
                    var mix = 0.0

                    if (vol > 0.001f) {
                        if (inFinale) {
                            // Triumphant ringing G-major grand keyboard finale chord
                            var chordSum = 0.0
                            for (fi in finaleChordFreqs.indices) {
                                val delay = fi * 0.045
                                val localDt = finaleElapsed - delay
                                if (localDt >= 0.0) {
                                    chordSum += renderKeyboardTone(
                                        dt = localDt,
                                        freq = finaleChordFreqs[fi] * smoothedPitch,
                                        decayRate = 0.58 + fi * 0.05,
                                        brightness = 1.05
                                    ) * 0.22
                                }
                            }
                            mix += chordSum
                            finaleElapsed += dtSample
                        } else {
                            finaleElapsed = 0.0
                            val tLoop = tGlobal % loopSec
                            val tBar = tGlobal % barSec

                            // 1. Lower piano 5/4 ostinato bassline
                            for (n in bassNotes) {
                                val dt = tLoop - n.timeSec
                                val wrappedDt = if (dt < -0.5) dt + loopSec else dt
                                if (wrappedDt in 0.0..0.55) {
                                    mix += renderKeyboardTone(
                                        dt = wrappedDt,
                                        freq = n.freq * smoothedPitch,
                                        decayRate = 6.2 * decayScale,
                                        brightness = 0.85
                                    ) * 0.24 * n.vel
                                }
                            }

                            // 2. Iconic upper keyboard melody motif
                            for (n in melodyNotes) {
                                val dt = tLoop - n.timeSec
                                val wrappedDt = if (dt < -0.5) dt + loopSec else dt
                                if (wrappedDt in 0.0..0.60) {
                                    mix += renderKeyboardTone(
                                        dt = wrappedDt,
                                        freq = n.freq * smoothedPitch,
                                        decayRate = 5.4 * decayScale,
                                        brightness = 1.15
                                    ) * 0.20 * n.vel * (0.78 + 0.28 * smoothedEnergy)
                                }
                            }

                            // 3. Soft brushed percussion click for crisp 5/4 spy drive
                            for (ht in hatTimes) {
                                val dt = tBar - ht
                                if (dt in 0.0..0.045) {
                                    val noise = rng.nextDouble() * 2.0 - 1.0
                                    mix += noise * exp(-dt * 120.0) * 0.045
                                }
                            }

                            // 4. Warm subtle minor keyboard string bed underneath
                            val root = 196.0 * smoothedPitch
                            val bed = (sin(2.0 * PI * root * tGlobal) +
                                0.55 * sin(2.0 * PI * root * 1.1892 * tGlobal) +
                                0.65 * sin(2.0 * PI * root * 1.4983 * tGlobal)) * (0.025 + 0.020 * smoothedEnergy)
                            mix += bed
                        }
                    }

                    val out = tanh(mix * 1.2) * vol * 0.90
                    buffer[i] = (out.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    tGlobal += dtSample
                }
                track.write(buffer, 0, chunkSamples)
            }
        } catch (_: Throwable) {
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        isReleased.set(true)
        audioThread = null
    }
}
