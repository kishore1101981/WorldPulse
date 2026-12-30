package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Smooth ambient pad and soft glass-swoosh sound engine for the
 * scrolling Reels Version Timeline Easter Egg.
 * Pure Kotlin PCM synthesis (22.05 kHz mono) — no bundled media assets required.
 */
class SmoothReelsAudioPlayer {
    private val sampleRate = 22_050

    @Volatile private var isMuted: Boolean = false
    @Volatile private var isReleased: Boolean = false
    @Volatile private var ambientTrack: AudioTrack? = null
    @Volatile private var transitionTrack: AudioTrack? = null
    private var ambientJob: Job? = null
    private var transitionJob: Job? = null

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            stopAmbientTrack()
            stopTransitionTrack()
        }
    }

    /**
     * Starts a gentle, warm, looping ambient chord pad suitable for Reels browsing.
     */
    fun startAmbientLoop(scope: CoroutineScope) {
        if (isReleased || ambientJob?.isActive == true) return
        ambientJob = scope.launch(Dispatchers.Default) {
            val chordDurationSec = 4.0
            val chords = arrayOf(
                doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                doubleArrayOf(146.83, 220.00, 261.63, 329.63), // Dm9
                doubleArrayOf(196.00, 246.94, 293.66, 392.00), // G6
                doubleArrayOf(130.81, 196.00, 246.94, 329.63)  // Cmaj7
            )
            val totalSamples = (chords.size * chordDurationSec * sampleRate).toInt()
            val pcm = ShortArray(totalSamples)
            val twoPi = 2.0 * PI

            chords.forEachIndexed { cIdx, freqs ->
                val startSample = (cIdx * chordDurationSec * sampleRate).toInt()
                val segSamples = (chordDurationSec * sampleRate).toInt()
                for (n in 0 until segSamples) {
                    val outIdx = startSample + n
                    if (outIdx >= totalSamples) break
                    val localT = n.toDouble() / sampleRate
                    val norm = localT / chordDurationSec
                    // Silky raised-sine crossfade envelope per chord
                    val env = sin(norm * PI).let { it * it }
                    val shimmer = 0.85 + 0.15 * sin(twoPi * 0.25 * localT)

                    var sum = 0.0
                    for (f in freqs) {
                        sum += sin(twoPi * f * localT)
                        sum += 0.18 * sin(twoPi * f * 2.0 * localT)
                    }
                    val normalized = (sum / freqs.size) * env * shimmer * 0.16
                    pcm[outIdx] = (normalized.coerceIn(-0.9, 0.9) * 32767.0).toInt().toShort()
                }
            }

            while (isActive && !isReleased) {
                if (isMuted) {
                    Thread.sleep(160L)
                    continue
                }
                val track = buildStaticTrack(pcm) ?: break
                ambientTrack = track
                runCatching {
                    track.setLoopPoints(0, totalSamples, -1)
                    track.play()
                    while (isActive && !isReleased && !isMuted) {
                        Thread.sleep(180L)
                    }
                }
                stopAmbientTrack()
            }
        }
    }

    /**
     * Plays a silky soft glass-swoosh + warm pentatonic harmonic chime on each Reel scroll.
     */
    fun playReelTransition(scope: CoroutineScope, stepIndex: Int) {
        if (isMuted || isReleased) return
        transitionJob?.cancel()
        transitionJob = scope.launch(Dispatchers.Default) {
            val scaleNotes = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)
            val rootFreq = scaleNotes[stepIndex.mod(scaleNotes.size)]
            val durationSec = 0.48
            val totalSamples = (durationSec * sampleRate).toInt()
            val pcm = ShortArray(totalSamples)
            val twoPi = 2.0 * PI
            val rng = Random(stepIndex + 17)
            var lastNoise = 0.0

            for (n in 0 until totalSamples) {
                val t = n.toDouble() / sampleRate
                // Soft breathy low-passed air swoosh during the first 180ms
                val rawNoise = (rng.nextDouble() * 2.0 - 1.0)
                lastNoise = lastNoise * 0.88 + rawNoise * 0.12
                val swooshEnv = sin((t / 0.24).coerceIn(0.0, 1.0) * PI)
                val swoosh = lastNoise * swooshEnv * 0.065

                // Gentle silky sine chime with soft attack and smooth tail
                val chimeAttack = (t / 0.028).coerceIn(0.0, 1.0)
                val chimeDecay = exp(-t * 6.2)
                val chime = (0.68 * sin(twoPi * rootFreq * t) +
                    0.22 * sin(twoPi * rootFreq * 1.5 * t) * exp(-t * 8.5)) *
                    chimeAttack * chimeDecay * 0.22

                val sample = (swoosh + chime).coerceIn(-0.92, 0.92)
                pcm[n] = (sample * 32767.0).toInt().toShort()
            }

            stopTransitionTrack()
            if (isMuted || isReleased) return@launch
            val track = buildStaticTrack(pcm) ?: return@launch
            transitionTrack = track
            runCatching {
                track.play()
                Thread.sleep((durationSec * 1000L).toLong())
            }
            if (transitionTrack === track) {
                stopTransitionTrack()
            }
        }
    }

    private fun buildStaticTrack(samples: ShortArray): AudioTrack? {
        return runCatching {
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
                .also { it.write(samples, 0, samples.size) }
        }.getOrNull()
    }

    private fun stopAmbientTrack() {
        val t = ambientTrack
        ambientTrack = null
        if (t != null) {
            runCatching { t.stop() }
            runCatching { t.release() }
        }
    }

    private fun stopTransitionTrack() {
        val t = transitionTrack
        transitionTrack = null
        if (t != null) {
            runCatching { t.stop() }
            runCatching { t.release() }
        }
    }

    fun release() {
        isReleased = true
        ambientJob?.cancel()
        ambientJob = null
        transitionJob?.cancel()
        transitionJob = null
        stopAmbientTrack()
        stopTransitionTrack()
    }
}
