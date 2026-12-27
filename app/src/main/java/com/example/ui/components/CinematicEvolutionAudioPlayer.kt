package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Zero-asset real-time cinematic soundtrack & Foley synthesizer for the
 * Marvel/Avengers-inspired Version Evolution experience.
 *
 * Features:
 * - Mission: Impossible-style 5/4 rhythmic keyboard ostinato & bass pulse (continuous stream)
 * - Synthesized orchestral fanfare & layered brass accents
 * - Timpani drum rolls building dramatic tension
 * - Comic page flips, paper friction sweeps, and crisp paper snap effects
 * - Deep cinematic sub-bass impacts
 */
class CinematicEvolutionAudioPlayer {
    private val sampleRate = 44_100
    private val isMuted = AtomicBoolean(false)
    private val isPaused = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)
    @Volatile
    private var visualSpeed: Double = 2.0
    @Volatile
    private var targetProgress: Double = 0.0
    @Volatile
    private var targetMotionEnergy: Double = 0.0
    @Volatile
    private var targetIsFinale: Boolean = false
    private var soundtrackThread: Thread? = null
    private val activeSfxTracks = mutableListOf<AudioTrack>()

    // Pre-rendered Foley / impact buffers for zero-latency playback
    private val pageFlipPcm: ShortArray by lazy { synthesizeComicPageFlip() }
    private val bassImpactPcm: ShortArray by lazy { synthesizeDeepBassImpact() }
    private val timpaniRollPcm: ShortArray by lazy { synthesizeTimpaniRoll() }
    private val brassFanfarePcm: ShortArray by lazy { synthesizeBrassAccent(196.0, 293.66, 392.0, 0.72) }
    private val finaleFanfarePcm: ShortArray by lazy { synthesizeOrchestralFinale() }
    private val fireworkBurstPcm: ShortArray by lazy { synthesizeFireworkBurst() }

    fun startSoundtrack() {
        if (soundtrackThread != null || isReleased.get()) return
        soundtrackThread = Thread {
            runSoundtrackLoop()
        }.apply {
            name = "WorldPulse-CinematicScore"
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

    /**
     * Visual speed range: 0.5x .. 8.0x.
     * Baseline: 2.0x visual speed corresponds to exact normal (1.0x) soundtrack & SFX speed.
     */
    fun setPlaybackSpeed(speed: Float) {
        visualSpeed = speed.toDouble().coerceIn(0.5, 8.0)
    }

    /**
     * Updates the adaptive soundtrack in real time to match the movement,
     * era progression, and transition energy of the versions on screen.
     */
    fun updateVersionMotion(
        timelineProgress: Float,
        cardMotionEnergy: Float,
        isFinale: Boolean
    ) {
        targetProgress = timelineProgress.toDouble().coerceIn(0.0, 1.0)
        targetMotionEnergy = cardMotionEnergy.toDouble().coerceIn(0.0, 1.0)
        targetIsFinale = isFinale
    }

    suspend fun playPageFlipAndSnap() {
        if (isMuted.get() || isPaused.get() || isReleased.get()) return
        withContext(Dispatchers.Default) {
            playStaticPcm(pageFlipPcm)
        }
    }

    suspend fun playBassImpact() {
        if (isMuted.get() || isPaused.get() || isReleased.get()) return
        withContext(Dispatchers.Default) {
            playStaticPcm(bassImpactPcm)
        }
    }

    suspend fun playTimpaniRoll() {
        if (isMuted.get() || isPaused.get() || isReleased.get()) return
        withContext(Dispatchers.Default) {
            playStaticPcm(timpaniRollPcm)
        }
    }

    suspend fun playBrassAccent() {
        if (isMuted.get() || isPaused.get() || isReleased.get()) return
        withContext(Dispatchers.Default) {
            playStaticPcm(brassFanfarePcm)
        }
    }

    suspend fun playFinaleFanfare() {
        if (isMuted.get() || isPaused.get() || isReleased.get()) return
        withContext(Dispatchers.Default) {
            playStaticPcm(finaleFanfarePcm)
        }
    }

    suspend fun playFireworkBurst() {
        if (isMuted.get() || isPaused.get() || isReleased.get()) return
        withContext(Dispatchers.Default) {
            playStaticPcm(fireworkBurstPcm)
        }
    }

    /**
     * Continuous Mission: Impossible-style 5/4 rhythmic keyboard ostinato
     * (10 eighth-note pulse: 3 + 3 + 2 + 2 feel in G minor) with brass pad swell.
     */
    private fun runSoundtrackLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        try {
            track.play()
            val chunkSamples = 1024
            val buffer = ShortArray(chunkSamples)

            // Classic spy 5/4 rhythm at ~152 BPM (eighth note ≈ 0.197s)
            val eighthSec = 0.197
            val cycleSec = eighthSec * 10.0 // 5/4 bar = 10 eighth notes
            // Frequencies: G2, G2, Bb2, C3 (pulse hits on steps 0, 3, 6, 8)
            val bassHitTimes = doubleArrayOf(0.0, 3.0 * eighthSec, 6.0 * eighthSec, 8.0 * eighthSec)
            val bassHitFreqs = doubleArrayOf(98.0, 98.0, 116.54, 130.81) // G2, G2, Bb2, C3
            // Crisp upper keyboard staccato motif
            val keyHitTimes = doubleArrayOf(
                0.0, 1.0 * eighthSec, 2.0 * eighthSec, 3.0 * eighthSec, 5.0 * eighthSec,
                6.0 * eighthSec, 7.0 * eighthSec, 8.0 * eighthSec, 9.0 * eighthSec
            )
            val keyHitFreqs = doubleArrayOf(
                392.00, 392.00, 466.16, 392.00, 523.25,
                392.00, 466.16, 587.33, 523.25
            )

            var tGlobal = 0.0
            var smoothedProgress = 0.0
            var smoothedMotion = 0.0
            var lastPitchShift = 1.0
            while (!isReleased.get()) {
                val muted = isMuted.get()
                val paused = isPaused.get()
                val vSpeed = visualSpeed
                // 2.0x visual speed == exact 1.0x normal sound tempo!
                val audioTempoRatio = (vSpeed / 2.0).coerceIn(0.25, 4.0)
                // Gentle pitch lift tied to speed so changes are unmistakable yet musical
                val speedPitchFactor = when {
                    vSpeed < 2.0 -> 0.86 + ((vSpeed - 0.5) / 1.5) * 0.14
                    else -> 1.0 + ((vSpeed - 2.0) / 6.0) * 0.34
                }
                val tgtProg = targetProgress
                val tgtMotion = targetMotionEnergy
                val inFinale = targetIsFinale
                if (paused) {
                    buffer.fill(0)
                    track.write(buffer, 0, chunkSamples)
                    continue
                }

                // Era-based key lift as versions evolve from v1.0 to current
                val baseEraShift = when {
                    inFinale -> 1.33484 // Grand C resolution
                    tgtProg < 0.16 -> 1.0 // G minor (origin v1.x)
                    tgtProg < 0.34 -> 1.05946 // G# minor (v2.x Glass Horizon)
                    tgtProg < 0.56 -> 1.12246 // A minor (v3.0–v3.4)
                    tgtProg < 0.78 -> 1.18921 // Bb minor (v3.5–v3.10)
                    else -> 1.25992 // B minor propulsion (v3.11–v3.13+)
                }
                val targetShift = baseEraShift * speedPitchFactor
                // Subtle musical intensity acceleration as versions march forward
                val eraTempoBoost = if (inFinale) 0.94 else (0.94 + tgtProg * 0.18)
                val dtPerSample = (audioTempoRatio * eraTempoBoost) / sampleRate
                for (i in 0 until chunkSamples) {
                    smoothedProgress += (tgtProg - smoothedProgress) * 0.00045
                    smoothedMotion += (tgtMotion - smoothedMotion) * 0.0025
                    lastPitchShift += (targetShift - lastPitchShift) * 0.0008
                    val shift = lastPitchShift

                    val tBar = tGlobal % cycleSec
                    var mix = 0.0

                    if (!muted) {
                        val energy = 0.58 + smoothedProgress * 0.42 + smoothedMotion * 0.22
                        // Scale note decay slightly with tempo so fast speeds stay crisp & non-muddy
                        val decaySpeedScale = (0.75 + 0.5 * audioTempoRatio).coerceIn(0.65, 2.4)

                        // 1. Punchy 5/4 bassline (warmer early, punchier & deeper later)
                        for (h in bassHitTimes.indices) {
                            val dt = tBar - bassHitTimes[h]
                            if (dt in 0.0..0.28) {
                                val f = bassHitFreqs[h] * shift
                                val env = (if (dt < 0.005) dt / 0.005 else 1.0) *
                                    exp(-dt * (11.5 - smoothedProgress * 2.0) * decaySpeedScale)
                                val harmonic2 = 0.22 + 0.36 * smoothedProgress
                                val harmonic3 = 0.08 + 0.22 * smoothedProgress
                                val sub = sin(2.0 * PI * f * dt) +
                                    harmonic2 * sin(2.0 * PI * f * 2.0 * dt) * exp(-dt * 14.0 * decaySpeedScale) +
                                    harmonic3 * sin(2.0 * PI * f * 3.0 * dt) * exp(-dt * 20.0 * decaySpeedScale)
                                mix += sub * env * (0.20 + 0.08 * energy)
                            }
                        }

                        // 2. Mission: Impossible-style electric keyboard ostinato
                        for (k in keyHitTimes.indices) {
                            // Sparse rhythmic hits on v1.0, full driving spy motif as versions grow
                            val skipEarly = smoothedProgress < 0.20 && (k % 2 == 1)
                            if (skipEarly) continue
                            val dt = tBar - keyHitTimes[k]
                            if (dt in 0.0..0.16) {
                                val f = keyHitFreqs[k] * shift
                                val env = (if (dt < 0.004) dt / 0.004 else 1.0) *
                                    exp(-dt * (25.0 - smoothedProgress * 5.0) * decaySpeedScale)
                                val ep = sin(2.0 * PI * f * dt) +
                                    (0.32 + 0.22 * smoothedProgress) * sin(2.0 * PI * f * 2.0 * dt) * exp(-dt * 24.0 * decaySpeedScale) +
                                    (0.10 + 0.16 * smoothedProgress) * sin(2.0 * PI * f * 3.0 * dt) * exp(-dt * 32.0 * decaySpeedScale)
                                mix += ep * env * (0.09 + 0.07 * energy)
                            }
                        }

                        // 3. Soaring octave shimmer layer rising from v2.0 onward
                        val arpGain = ((smoothedProgress - 0.18).coerceAtLeast(0.0) / 0.82) * 0.085
                        if (arpGain > 0.001) {
                            val stepIdx = ((tBar / eighthSec).toInt()) % keyHitFreqs.size
                            val stepDt = tBar % eighthSec
                            val highF = keyHitFreqs[stepIdx] * shift * 2.0
                            val arpEnv = exp(-stepDt * 24.0)
                            mix += sin(2.0 * PI * highF * stepDt) * arpEnv * arpGain
                        }

                        // 4. Orchestral string pad bed (minor tension -> triumphant major in Finale)
                        val padRoot = 196.0 * shift
                        val thirdRatio = if (inFinale) 1.25992 else 1.18921
                        val swell = 0.65 + 0.35 * sin(2.0 * PI * tGlobal * 0.28)
                        val padVol = (0.032 + 0.042 * smoothedProgress + if (inFinale) 0.045 else 0.0) * swell
                        val pad = (sin(2.0 * PI * padRoot * tGlobal) +
                            0.62 * sin(2.0 * PI * padRoot * thirdRatio * tGlobal) +
                            0.74 * sin(2.0 * PI * padRoot * 1.4983 * tGlobal)) * padVol
                        mix += pad

                        // 5. Card-flip motion energy shimmer (syncs directly with version card movement)
                        if (smoothedMotion > 0.02) {
                            val liftFreq = padRoot * (1.5 + smoothedMotion * 0.85)
                            mix += sin(2.0 * PI * liftFreq * tGlobal) * smoothedMotion * 0.052
                        }
                    }

                    val softClip = tanh(mix * 1.15)
                    buffer[i] = (softClip * Short.MAX_VALUE * 0.86).toInt().toShort()
                    tGlobal += dtPerSample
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

    /**
     * Layered comic page flip + paper friction sweep + crisp snap transient.
     */
    private fun synthesizeComicPageFlip(): ShortArray {
        val durationSec = 0.24
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val rng = Random(42L)
        var prevNoise = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            // High-pass / friction texture
            val frictionNoise = white - prevNoise * 0.72
            prevNoise = white

            // Swish envelope rising quickly then falling
            val swishEnv = sin(PI * (t / durationSec).coerceIn(0.0, 1.0)) * exp(-t * 6.5)
            // Crisp paper snap right around 0.11s
            val snapDt = t - 0.11
            val snapEnv = if (snapDt >= 0.0 && snapDt < 0.032) exp(-snapDt * 180.0) else 0.0
            val snapTone = if (snapEnv > 0.0) sin(2.0 * PI * 680.0 * snapDt) * 0.4 + white * 0.6 else 0.0

            val sample = (frictionNoise * swishEnv * 0.28 + snapTone * snapEnv * 0.36).coerceIn(-1.0, 1.0)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Deep cinematic sub-bass impact hit with pitch drop.
     */
    private fun synthesizeDeepBassImpact(): ShortArray {
        val durationSec = 0.65
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        var phase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = 38.0 + 96.0 * exp(-t * 14.0)
            phase += 2.0 * PI * freq / sampleRate
            val env = (if (t < 0.008) t / 0.008 else 1.0) * exp(-t * 4.8)
            val punch = sin(phase) + 0.35 * sin(phase * 2.0) * exp(-t * 11.0)
            val sample = tanh(punch * env * 1.4) * 0.75
            pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Dramatic timpani roll building tension into major eras.
     */
    private fun synthesizeTimpaniRoll(): ShortArray {
        val durationSec = 0.85
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val hitTimes = doubleArrayOf(0.0, 0.09, 0.17, 0.24, 0.31, 0.38, 0.44, 0.50, 0.56, 0.62, 0.68, 0.74)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val swell = 0.35 + 0.65 * (t / durationSec).coerceIn(0.0, 1.0)
            var sum = 0.0
            for (h in hitTimes) {
                val dt = t - h
                if (dt in 0.0..0.14) {
                    val f = 82.4 + 28.0 * exp(-dt * 28.0)
                    val env = exp(-dt * 24.0)
                    sum += (sin(2.0 * PI * f * dt) + 0.28 * sin(2.0 * PI * f * 1.5 * dt)) * env
                }
            }
            pcm[i] = (tanh(sum * swell * 0.55) * Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return pcm
    }

    /**
     * Layered warm orchestral brass triad stab.
     */
    private fun synthesizeBrassAccent(f1: Double, f2: Double, f3: Double, durationSec: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val freqs = doubleArrayOf(f1, f2, f3)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (if (t < 0.055) t / 0.055 else 1.0) * exp(-t * 3.1)
            var sum = 0.0
            for (f in freqs) {
                // Soft saw-like brass harmonics
                sum += sin(2.0 * PI * f * t) +
                    0.50 * sin(2.0 * PI * f * 2.0 * t) +
                    0.26 * sin(2.0 * PI * f * 3.0 * t) +
                    0.12 * sin(2.0 * PI * f * 4.0 * t)
            }
            val valOut = tanh(sum * env * 0.14) * 0.72
            pcm[i] = (valOut.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Heroic Avengers-inspired finale orchestral fanfare chord + sub-bass boom.
     */
    private fun synthesizeOrchestralFinale(): ShortArray {
        val durationSec = 2.0
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val chord = doubleArrayOf(98.0, 196.0, 293.66, 392.0, 493.88, 587.33) // Grand G major resolution
        var bassPhase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val fanfareEnv = (if (t < 0.08) t / 0.08 else 1.0) * exp(-t * 1.45)
            var brass = 0.0
            for (f in chord) {
                brass += sin(2.0 * PI * f * t) +
                    0.42 * sin(2.0 * PI * f * 2.0 * t) +
                    0.18 * sin(2.0 * PI * f * 3.0 * t)
            }
            val bf = 42.0 + 75.0 * exp(-t * 10.0)
            bassPhase += 2.0 * PI * bf / sampleRate
            val boom = sin(bassPhase) * exp(-t * 2.8) * 0.55

            val mix = tanh((brass * fanfareEnv * 0.10) + boom) * 0.8
            pcm[i] = (mix.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /**
     * Aerial firework thump followed by shimmering crackle tail.
     */
    private fun synthesizeFireworkBurst(): ShortArray {
        val durationSec = 0.58
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val rng = Random(777L)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = 52.0 + 130.0 * exp(-t * 22.0)
            phase += 2.0 * PI * freq / sampleRate
            val thump = sin(phase) * exp(-t * 9.5) * 0.48
            val noise = rng.nextDouble() * 2.0 - 1.0
            val burst = noise * exp(-t * 7.2) * 0.32
            val crackle = if (t > 0.14 && rng.nextDouble() > 0.992) (noise * 0.55) else 0.0
            val sample = tanh((thump + burst + crackle) * 1.2) * 0.65
            pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun resamplePcm(samples: ShortArray, rate: Double): ShortArray {
        val clamped = rate.coerceIn(0.45, 2.8)
        if (kotlin.math.abs(clamped - 1.0) < 0.01) return samples
        val newLen = (samples.size / clamped).toInt().coerceAtLeast(1)
        val out = ShortArray(newLen)
        for (i in 0 until newLen) {
            val srcPos = i * clamped
            val i0 = srcPos.toInt().coerceAtMost(samples.lastIndex)
            val i1 = (i0 + 1).coerceAtMost(samples.lastIndex)
            val frac = srcPos - i0
            val v = samples[i0] * (1.0 - frac) + samples[i1] * frac
            out[i] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playStaticPcm(rawSamples: ShortArray) {
        if (isReleased.get() || isMuted.get() || isPaused.get()) return
        // 2.0x visual speed produces exact 1.0x normal SFX playback
        val sfxRate = (visualSpeed / 2.0).coerceIn(0.45, 2.8)
        val samples = resamplePcm(rawSamples, sfxRate)
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            synchronized(activeSfxTracks) {
                // Trim older finished tracks to avoid exhausting AudioTrack slots
                val iter = activeSfxTracks.iterator()
                while (iter.hasNext()) {
                    val old = iter.next()
                    if (old.playState != AudioTrack.PLAYSTATE_PLAYING) {
                        runCatching { old.release() }
                        iter.remove()
                    }
                }
                if (activeSfxTracks.size >= 4) {
                    runCatching {
                        val drop = activeSfxTracks.removeAt(0)
                        drop.stop()
                        drop.release()
                    }
                }
                activeSfxTracks.add(track)
            }
            track.write(samples, 0, samples.size)
            track.play()
        }
    }

    fun release() {
        isReleased.set(true)
        soundtrackThread = null
        synchronized(activeSfxTracks) {
            activeSfxTracks.forEach { t ->
                runCatching {
                    t.stop()
                    t.release()
                }
            }
            activeSfxTracks.clear()
        }
    }
}
