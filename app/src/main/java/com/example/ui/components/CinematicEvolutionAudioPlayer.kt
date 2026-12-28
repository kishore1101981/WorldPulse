package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.update.EasterEggSoundOption
import java.util.Random
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Unified zero-asset audio synthesizer for the Version Evolution Easter Egg.
 * - Default (`TIMELINE_ZOOM`): zero continuous background music; plays a crisp
 *   frequency-swept timeline zoom swoosh sound effect whenever a milestone changes.
 * - Supports all 14 selectable sound presets (11 synthesized milestone-transition SFX,
 *   2 full continuous musical scores, and Silent).
 */
class CinematicEvolutionAudioPlayer(
    initialSoundOption: EasterEggSoundOption = EasterEggSoundOption.TIMELINE_ZOOM
) {

    companion object {
        private const val SAMPLE_RATE = 44_100
    }

    private data class BrassNote(
        val timeSec: Double,
        val freq: Double,
        val durSec: Double,
        val vel: Double
    )

    private data class ActiveSfxVoice(
        val option: EasterEggSoundOption,
        val stepIndex: Int,
        val isFinale: Boolean,
        var elapsedSec: Double = 0.0,
        val durationSec: Double
    )

    private val isMuted = AtomicBoolean(false)
    private val isPaused = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)

    @Volatile
    private var volume: Float = 0.80f

    @Volatile
    private var visualSpeed: Double = 2.0

    @Volatile
    private var isFinale: Boolean = false

    @Volatile
    private var timelineProgress: Double = 0.0

    @Volatile
    private var soundOption: EasterEggSoundOption = initialSoundOption

    private val pendingSfxQueue = ConcurrentLinkedQueue<ActiveSfxVoice>()
    private var audioThread: Thread? = null

    fun startSoundtrack() {
        if (audioThread != null || isReleased.get()) return
        audioThread = Thread {
            runAudioLoop()
        }.apply {
            name = "WorldPulse-EvolutionAudio"
            isDaemon = true
            start()
        }
    }

    fun setSoundOption(option: EasterEggSoundOption) {
        soundOption = option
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

    fun setPlaybackSpeed(speed: Float) {
        visualSpeed = speed.toDouble().coerceIn(0.5, 8.0)
    }

    fun updateTimelineState(progress: Float, inFinale: Boolean) {
        timelineProgress = progress.toDouble().coerceIn(0.0, 1.0)
        isFinale = inFinale
    }

    fun playMilestoneTransition(stepIndex: Int, inFinale: Boolean) {
        val currentOption = soundOption
        if (currentOption == EasterEggSoundOption.SILENT) return
        if (currentOption.isContinuousTrack) return

        val dur = when (currentOption) {
            EasterEggSoundOption.TIMELINE_ZOOM -> if (inFinale) 0.58 else 0.34
            EasterEggSoundOption.SONIC_WARP -> 0.42
            EasterEggSoundOption.SONAR_PING -> 0.52
            EasterEggSoundOption.DOPPLER_JET -> 0.46
            EasterEggSoundOption.GLASS_CHIME -> 0.55
            EasterEggSoundOption.TELEMETRY_BLIP -> 0.24
            EasterEggSoundOption.FILM_SHUTTER -> 0.20
            EasterEggSoundOption.TYPEWRITER_BELL -> 0.36
            EasterEggSoundOption.SYNTH_PLUCK -> 0.38
            EasterEggSoundOption.TAIKO_IMPACT -> 0.62
            EasterEggSoundOption.LIQUID_DROP -> 0.28
            else -> 0.32
        }
        pendingSfxQueue.add(
            ActiveSfxVoice(
                option = currentOption,
                stepIndex = stepIndex,
                isFinale = inFinale,
                durationSec = dur
            )
        )
    }

    fun previewSoundOption(option: EasterEggSoundOption) {
        soundOption = option
        if (!option.isContinuousTrack && option != EasterEggSoundOption.SILENT) {
            pendingSfxQueue.clear()
            playMilestoneTransition(stepIndex = 3, inFinale = false)
        }
    }

    private fun renderSfxSample(voice: ActiveSfxVoice, white: Double): Double {
        val t = voice.elapsedSec
        val dur = voice.durationSec
        if (t < 0.0 || t > dur) return 0.0
        val norm = (t / dur).coerceIn(0.0, 1.0)
        val pitchScale = 1.0 + (voice.stepIndex % 6) * 0.055

        return when (voice.option) {
            EasterEggSoundOption.TIMELINE_ZOOM -> {
                // Sleek velocity zoom whoosh + tonal shimmer lock-in
                val attack = (t / 0.045).coerceIn(0.0, 1.0)
                val decay = exp(-norm * 3.8)
                val sweepFreq = (if (voice.isFinale) 240.0 else 190.0) +
                    (if (voice.isFinale) 980.0 else 640.0) * (norm * norm) * pitchScale
                val airEnv = sin(PI * norm).coerceAtLeast(0.0)
                val tone = sin(2.0 * PI * sweepFreq * t) * 0.42 +
                    sin(2.0 * PI * (sweepFreq * 1.5) * t) * 0.16
                val lockPing = if (norm > 0.48) {
                    val lt = t - dur * 0.48
                    sin(2.0 * PI * 880.0 * pitchScale * lt) * exp(-lt * 16.0) * 0.25
                } else 0.0
                (tone * attack * decay + white * airEnv * 0.16 + lockPing) * 0.92
            }

            EasterEggSoundOption.SONIC_WARP -> {
                val env = (t / 0.02).coerceIn(0.0, 1.0) * exp(-norm * 3.6)
                val f = 140.0 * exp(norm * 2.1) * pitchScale
                (sin(2.0 * PI * f * t) * 0.52 + sin(2.0 * PI * (f * 2.0) * t) * 0.22 + white * 0.12 * (1.0 - norm)) * env
            }

            EasterEggSoundOption.SONAR_PING -> {
                val env = (t / 0.006).coerceIn(0.0, 1.0) * exp(-t * 8.5)
                val echoEnv = if (t > 0.16) exp(-(t - 0.16) * 10.5) * 0.42 else 0.0
                val baseF = 1180.0 * (1.0 + (voice.stepIndex % 4) * 0.04)
                sin(2.0 * PI * baseF * t) * (env + echoEnv) * 0.55
            }

            EasterEggSoundOption.DOPPLER_JET -> {
                val env = sin(PI * norm).coerceAtLeast(0.0)
                val doppler = 680.0 * (1.35 - 0.65 * norm) * pitchScale
                val whine = sin(2.0 * PI * doppler * t) * 0.24
                val jetWash = white * env * (0.28 + 0.20 * sin(PI * norm))
                (whine + jetWash) * env
            }

            EasterEggSoundOption.GLASS_CHIME -> {
                val scale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)
                val f = scale[voice.stepIndex % scale.size]
                val env = (t / 0.005).coerceIn(0.0, 1.0) * exp(-t * 7.2)
                (sin(2.0 * PI * f * t) * 0.52 + sin(2.0 * PI * (f * 2.0) * t) * 0.28 + sin(2.0 * PI * (f * 3.0) * t) * 0.14) * env
            }

            EasterEggSoundOption.TELEMETRY_BLIP -> {
                val f1 = 920.0 * pitchScale
                val f2 = 1380.0 * pitchScale
                val tone = if (t < 0.065) {
                    sin(2.0 * PI * f1 * t) * exp(-t * 14.0)
                } else if (t in 0.085..0.21) {
                    val lt = t - 0.085
                    sin(2.0 * PI * f2 * lt) * exp(-lt * 16.0)
                } else 0.0
                tone * 0.45
            }

            EasterEggSoundOption.FILM_SHUTTER -> {
                val click1 = if (t < 0.04) white * exp(-t * 140.0) * 0.55 else 0.0
                val click2 = if (t in 0.075..0.12) white * exp(-(t - 0.075) * 160.0) * 0.45 else 0.0
                val thump = sin(2.0 * PI * 95.0 * t) * exp(-t * 28.0) * 0.45
                click1 + click2 + thump
            }

            EasterEggSoundOption.TYPEWRITER_BELL -> {
                val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 10.5)
                val strike = if (t < 0.015) white * exp(-t * 180.0) * 0.3 else 0.0
                val bell = sin(2.0 * PI * 1567.98 * t) * 0.48 + sin(2.0 * PI * 3135.96 * t) * 0.20
                bell * env + strike
            }

            EasterEggSoundOption.SYNTH_PLUCK -> {
                val notes = doubleArrayOf(261.63, 329.63, 392.00, 440.00, 523.25, 659.25)
                val f = notes[voice.stepIndex % notes.size]
                val env = (t / 0.008).coerceIn(0.0, 1.0) * exp(-t * 8.5)
                val brightness = exp(-t * 14.0)
                (sin(2.0 * PI * f * t) * 0.55 +
                    sin(2.0 * PI * f * 2.0 * t) * 0.35 * brightness +
                    sin(2.0 * PI * f * 3.0 * t) * 0.18 * brightness) * env
            }

            EasterEggSoundOption.TAIKO_IMPACT -> {
                val f = 105.0 * exp(-t * 11.0) + 46.0
                val boom = sin(2.0 * PI * f * t) * exp(-t * 5.2) * 0.72
                val slap = if (t < 0.05) white * exp(-t * 65.0) * 0.35 else 0.0
                boom + slap
            }

            EasterEggSoundOption.LIQUID_DROP -> {
                val f = (380.0 + norm * 780.0) * pitchScale
                val env = (t / 0.005).coerceIn(0.0, 1.0) * exp(-t * 18.0)
                sin(2.0 * PI * f * t) * env * 0.58
            }

            else -> 0.0
        }
    }

    private fun renderTrumpetTone(
        dt: Double,
        freq: Double,
        durSec: Double,
        vel: Double,
        breathNoise: Double = 0.0
    ): Double {
        if (dt < 0.0 || dt > durSec + 0.35) return 0.0

        val attackSec = 0.042
        val releaseSec = 0.16
        val env = when {
            dt < attackSec -> (dt / attackSec) * (dt / attackSec)
            dt <= durSec -> 0.88 + 0.12 * exp(-(dt - attackSec) * 4.5)
            else -> {
                val rDt = dt - durSec
                (0.88 * exp(-rDt / (releaseSec * 0.45))).coerceAtLeast(0.0)
            }
        }
        if (env < 0.001) return 0.0

        val scoop = 1.0 - 0.022 * exp(-dt * 42.0)
        val vibDepth = if (dt > 0.18) 0.0065 * ((dt - 0.18) / 0.25).coerceAtMost(1.0) else 0.0
        val vib = 1.0 + vibDepth * sin(2.0 * PI * 5.6 * dt)
        val f = freq * scoop * vib

        val flare = (0.35 + 0.65 * env) * (0.72 + 0.28 * exp(-dt * 3.0))
        val p = 2.0 * PI * f * dt
        val tone = sin(p) * 0.56 +
            sin(p * 2.0) * 0.42 * flare +
            sin(p * 3.0) * 0.32 * flare +
            sin(p * 4.0) * 0.22 * flare * flare +
            sin(p * 5.0) * 0.13 * flare * flare +
            sin(p * 6.0) * 0.07 * flare * flare

        val breath = if (dt < 0.07) breathNoise * exp(-dt * 55.0) * 0.10 else 0.0
        return (tone * 0.52 + breath) * env * vel
    }

    private fun renderMiSynthKey(dt: Double, freq: Double, durSec: Double, vel: Double): Double {
        if (dt < 0.0 || dt > durSec + 0.12) return 0.0
        val env = when {
            dt < 0.008 -> dt / 0.008
            dt <= durSec -> exp(-(dt - 0.008) * 3.8)
            else -> exp(-(dt - durSec) * 14.0) * exp(-durSec * 3.8)
        }.coerceAtLeast(0.0)
        val p = 2.0 * PI * freq * dt
        return (sin(p) * 0.55 + sin(p * 2.0) * 0.28 + sin(p * 3.0) * 0.14) * env * vel
    }

    private fun runAudioLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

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

        val loopSec = 8.4
        val trumpetLead = listOf(
            BrassNote(0.20, 466.16, 0.17, 0.90),
            BrassNote(0.40, 466.16, 0.17, 0.94),
            BrassNote(0.60, 466.16, 0.17, 0.98),
            BrassNote(0.82, 587.33, 0.95, 1.00),
            BrassNote(1.95, 698.46, 0.22, 0.92),
            BrassNote(2.22, 698.46, 0.22, 0.95),
            BrassNote(2.49, 783.99, 0.36, 0.96),
            BrassNote(2.90, 932.33, 1.10, 1.00),
            BrassNote(4.25, 783.99, 0.28, 0.88),
            BrassNote(4.58, 698.46, 0.36, 0.90),
            BrassNote(5.00, 622.25, 0.32, 0.88),
            BrassNote(5.38, 587.33, 0.55, 0.94),
            BrassNote(6.10, 698.46, 0.24, 0.92),
            BrassNote(6.38, 783.99, 0.24, 0.94),
            BrassNote(6.66, 880.00, 0.28, 0.98),
            BrassNote(7.00, 932.33, 1.15, 1.00)
        )
        val hornHarmony = listOf(
            BrassNote(0.82, 233.08, 1.05, 0.55),
            BrassNote(0.82, 349.23, 1.05, 0.45),
            BrassNote(2.90, 293.66, 1.15, 0.58),
            BrassNote(2.90, 466.16, 1.15, 0.48),
            BrassNote(5.38, 233.08, 0.65, 0.52),
            BrassNote(7.00, 233.08, 1.25, 0.62),
            BrassNote(7.00, 349.23, 1.25, 0.50),
            BrassNote(7.00, 466.16, 1.25, 0.48)
        )
        val timpaniHits = doubleArrayOf(0.05, 0.82, 2.90, 4.25, 6.10, 7.00)
        val finaleChord = doubleArrayOf(233.08, 293.66, 349.23, 466.16, 587.33, 698.46, 932.33)
        val fireworkBoops = doubleArrayOf(0.18, 0.62, 1.05, 1.48, 2.10, 2.65, 3.25, 3.85, 4.50, 5.12)

        // 5/4 Mission-style pulse riff in G minor
        val miBarSec = 1.68
        val miNotes = listOf(
            BrassNote(0.00, 98.00, 0.34, 0.72),
            BrassNote(0.50, 98.00, 0.34, 0.72),
            BrassNote(1.00, 116.54, 0.24, 0.68),
            BrassNote(1.34, 130.81, 0.24, 0.68),
            BrassNote(0.00, 783.99, 0.14, 0.36),
            BrassNote(0.34, 880.00, 0.14, 0.32),
            BrassNote(0.68, 932.33, 0.28, 0.42),
            BrassNote(1.18, 783.99, 0.18, 0.34)
        )

        val rng = Random(2026L)
        val activeVoices = ArrayList<ActiveSfxVoice>(8)

        var clapEnv = 0.0
        var crackleEnv = 0.0
        var prevNoise = 0.0
        var lpState = 0.0

        val chunkSamples = 512
        val buffer = ShortArray(chunkSamples)
        var tGlobal = 0.0
        var finaleElapsed = 0.0
        var smoothedPitch = 1.0
        val wallDt = 1.0 / SAMPLE_RATE

        try {
            track.play()
            while (!isReleased.get()) {
                while (true) {
                    val next = pendingSfxQueue.poll() ?: break
                    activeVoices.add(next)
                }

                val paused = isPaused.get()
                val muted = isMuted.get()
                val vol = if (muted) 0f else volume
                val vSpeed = visualSpeed
                val inFinale = isFinale
                val curOption = soundOption

                val targetPitch = if (vSpeed <= 1.0) 1.0 else (1.0 + ((vSpeed - 1.0) / 7.0) * 0.22)
                val audioTempo = if (vSpeed <= 1.0) 1.0 else vSpeed
                val dtSample = audioTempo / SAMPLE_RATE

                for (i in 0 until chunkSamples) {
                    smoothedPitch += (targetPitch - smoothedPitch) * 0.0005
                    var mix = 0.0
                    val white = rng.nextDouble() * 2.0 - 1.0

                    if (vol > 0.001f) {
                        // 1. Render active milestone SFX voices (always crisp even when continuous track is off)
                        if (activeVoices.isNotEmpty()) {
                            var idx = activeVoices.size - 1
                            while (idx >= 0) {
                                val v = activeVoices[idx]
                                mix += renderSfxSample(v, white)
                                v.elapsedSec += wallDt
                                if (v.elapsedSec >= v.durationSec) {
                                    activeVoices.removeAt(idx)
                                }
                                idx--
                            }
                        }

                        // 2. Render continuous background track ONLY when explicitly chosen in Developer Options
                        if (!paused && curOption == EasterEggSoundOption.TRUMPET_FANFARE) {
                            if (inFinale) {
                                var chordSum = 0.0
                                for (fi in finaleChord.indices) {
                                    val delay = fi * 0.032
                                    val localDt = finaleElapsed - delay
                                    if (localDt in 0.0..2.8) {
                                        chordSum += renderTrumpetTone(
                                            dt = localDt,
                                            freq = finaleChord[fi] * smoothedPitch,
                                            durSec = 2.0,
                                            vel = 0.20,
                                            breathNoise = white
                                        )
                                    }
                                }
                                mix += chordSum

                                val applauseFadeIn = (finaleElapsed / 0.35).coerceIn(0.0, 1.0)
                                if (rng.nextDouble() < 0.0115 * applauseFadeIn) {
                                    clapEnv = (clapEnv + 0.38 + rng.nextDouble() * 0.52).coerceAtMost(1.35)
                                }
                                clapEnv *= 0.9962
                                val hp = white - prevNoise * 0.65
                                prevNoise = white
                                lpState += (hp - lpState) * 0.38
                                mix += lpState * clapEnv * 0.28 * applauseFadeIn

                                val fLoop = finaleElapsed % 5.6
                                for (ft in fireworkBoops) {
                                    val bDt = fLoop - ft
                                    if (bDt in 0.0..0.65) {
                                        val boomFreq = 92.0 * exp(-bDt * 6.5) + 38.0
                                        mix += sin(2.0 * PI * boomFreq * bDt) * exp(-bDt * 7.2) * 0.28
                                        mix += white * exp(-bDt * 18.0) * 0.32
                                    }
                                }
                                if (finaleElapsed > 0.25 && rng.nextDouble() < 0.0028) {
                                    crackleEnv = 0.85 + rng.nextDouble() * 0.45
                                }
                                crackleEnv *= 0.985
                                if (crackleEnv > 0.01) {
                                    mix += (white - prevNoise * 0.85) * crackleEnv * 0.38
                                }
                                finaleElapsed += dtSample
                            } else {
                                finaleElapsed = 0.0
                                clapEnv = 0.0
                                crackleEnv = 0.0
                                val tLoop = tGlobal % loopSec
                                for (n in trumpetLead) {
                                    val dt = tLoop - n.timeSec
                                    val wDt = if (dt < -0.5) dt + loopSec else dt
                                    if (wDt in 0.0..(n.durSec + 0.36)) {
                                        mix += renderTrumpetTone(
                                            dt = wDt,
                                            freq = n.freq * smoothedPitch,
                                            durSec = n.durSec,
                                            vel = n.vel * 0.46,
                                            breathNoise = white
                                        )
                                    }
                                }
                                for (n in hornHarmony) {
                                    val dt = tLoop - n.timeSec
                                    val wDt = if (dt < -0.5) dt + loopSec else dt
                                    if (wDt in 0.0..(n.durSec + 0.36)) {
                                        mix += renderTrumpetTone(
                                            dt = wDt,
                                            freq = n.freq * smoothedPitch,
                                            durSec = n.durSec,
                                            vel = n.vel * 0.32,
                                            breathNoise = white
                                        )
                                    }
                                }
                                if (tLoop in 0.0..0.24 || tLoop in 1.72..1.98 || tLoop in 5.86..6.12) {
                                    val rollPulse = 0.45 + 0.55 * sin(2.0 * PI * 24.0 * tLoop).let { if (it > 0) it else -it }
                                    mix += white * rollPulse * 0.085
                                }
                                for (th in timpaniHits) {
                                    val dt = tLoop - th
                                    if (dt in 0.0..0.75) {
                                        val timpFreq = 86.0 * exp(-dt * 4.2) + 58.3
                                        mix += sin(2.0 * PI * timpFreq * dt) * exp(-dt * 4.8) * 0.26
                                    }
                                }
                            }
                        } else if (!paused && curOption == EasterEggSoundOption.MI_KEYBOARD) {
                            val barT = tGlobal % miBarSec
                            for (n in miNotes) {
                                val dt = barT - n.timeSec
                                val wDt = if (dt < -0.3) dt + miBarSec else dt
                                if (wDt in 0.0..(n.durSec + 0.14)) {
                                    mix += renderMiSynthKey(wDt, n.freq * smoothedPitch, n.durSec, n.vel * 0.55)
                                }
                            }
                        }
                    }

                    val out = tanh(mix * 1.15) * vol * 0.92
                    buffer[i] = (out.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    if (!paused) {
                        tGlobal += dtSample
                    }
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
        pendingSfxQueue.clear()
        audioThread = null
    }
}
