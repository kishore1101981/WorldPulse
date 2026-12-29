package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure-Kotlin real-time PCM synthesizer producing an atmospheric, Interstellar-inspired
 * cosmic pipe-organ and crystalline minimalist arpeggio score (A minor -> F -> C -> G).
 * Requires zero external audio assets or network access and releases cleanly on stop().
 */
class InterstellarThemeAudioPlayer {
    private val sampleRate = 22_050
    private var playJob: Job? = null
    @Volatile private var isMuted: Boolean = false
    @Volatile private var audioTrack: AudioTrack? = null

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun start(scope: CoroutineScope) {
        stop()
        playJob = scope.launch(Dispatchers.Default) {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 2)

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
            }.getOrNull() ?: return@launch

            audioTrack = track
            try {
                track.play()

                // Cinematic chord progression: Am - F - C - G (each chord lasts ~4.0s)
                val chords = arrayOf(
                    doubleArrayOf(110.00, 164.81, 220.00, 261.63), // Am (A2 E3 A3 C4)
                    doubleArrayOf(87.31, 130.81, 174.61, 220.00),  // F  (F2 C3 F3 A3)
                    doubleArrayOf(130.81, 196.00, 261.63, 329.63), // C  (C3 G3 C4 E4)
                    doubleArrayOf(98.00, 146.83, 196.00, 246.94)   // G  (G2 D3 G3 B3)
                )
                // Upper shimmering clockwork arpeggio motifs per chord
                val arpeggios = arrayOf(
                    doubleArrayOf(440.00, 659.25, 523.25, 659.25, 440.00, 523.25, 659.25, 880.00),
                    doubleArrayOf(349.23, 523.25, 440.00, 523.25, 349.23, 440.00, 523.25, 698.46),
                    doubleArrayOf(523.25, 783.99, 659.25, 783.99, 523.25, 659.25, 783.99, 1046.50),
                    doubleArrayOf(392.00, 587.33, 493.88, 587.33, 392.00, 493.88, 587.33, 783.99)
                )

                val chunkSamples = 2048
                val buffer = ShortArray(chunkSamples)
                val chordDurationSec = 4.0
                val arpStepSec = 0.5
                val twoPi = 2.0 * PI
                var sampleIndex = 0L

                while (isActive) {
                    for (i in 0 until chunkSamples) {
                        if (isMuted) {
                            buffer[i] = 0
                            sampleIndex++
                            continue
                        }

                        val t = sampleIndex.toDouble() / sampleRate
                        val cycleSec = chordDurationSec * chords.size
                        val cyclePos = t % cycleSec
                        val chordIdx = (cyclePos / chordDurationSec).toInt().coerceIn(0, chords.lastIndex)
                        val chordTime = cyclePos % chordDurationSec

                        // Lush cathedral organ swell envelope with subtle breathing vibrato
                        val organEnv = sin((chordTime / chordDurationSec) * PI).coerceIn(0.0, 1.0)
                        val organSwell = 0.42 + 0.58 * organEnv
                        val vib = 1.0 + 0.0018 * sin(twoPi * 0.45 * t)

                        val chord = chords[chordIdx]
                        var organSample = 0.0
                        // Deep sub-bass anchor (one octave below root)
                        organSample += 0.28 * sin(twoPi * (chord[0] * 0.5) * t)
                        // Pipe organ additive harmonics with warm detune
                        for (n in chord.indices) {
                            val freq = chord[n] * vib
                            organSample += 0.16 * sin(twoPi * freq * t)
                            organSample += 0.06 * sin(twoPi * (freq * 1.003) * t) // chorus shimmer
                            organSample += 0.05 * sin(twoPi * (freq * 2.0) * t)   // octave pipe
                            organSample += 0.02 * sin(twoPi * (freq * 3.0) * t)   // twelfth harmonic
                        }

                        // Subtle cinematic clock-pulse arpeggio (minimalist piano/bell attack + tail)
                        val stepIdx = (chordTime / arpStepSec).toInt().coerceIn(0, 7)
                        val stepLocal = chordTime % arpStepSec
                        val arpFreq = arpeggios[chordIdx][stepIdx]
                        val attack = (stepLocal / 0.018).coerceIn(0.0, 1.0)
                        val decay = exp(-stepLocal * 3.4)
                        val arpEnv = attack * decay
                        val arpSample = arpEnv * (
                            0.22 * sin(twoPi * arpFreq * t) +
                                0.07 * sin(twoPi * arpFreq * 2.0 * t) * exp(-stepLocal * 5.0)
                            )

                        // Soft overall fade-in over first 1.5s so launch feels majestic
                        val masterIn = (t / 1.5).coerceIn(0.0, 1.0)
                        // Gentle orchestral swell over 16s loop
                        val macroSwell = 0.72 + 0.28 * sin((t / 16.0) * twoPi - PI / 2.0)

                        val mixed = ((organSample * organEnv * 0.65 + organSample * 0.22 * organSwell) + arpSample) *
                            0.36 * masterIn * macroSwell
                        val clamped = mixed.coerceIn(-0.95, 0.95)
                        buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }

                    val written = runCatching { track.write(buffer, 0, chunkSamples) }.getOrDefault(-1)
                    if (written < 0) break
                }
            } catch (_: CancellationException) {
                // Clean cancellation
            } finally {
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop()
                    }
                    track.release()
                }
                if (audioTrack === track) {
                    audioTrack = null
                }
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        audioTrack?.let { tr ->
            runCatching {
                if (tr.playState == AudioTrack.PLAYSTATE_PLAYING) tr.stop()
                tr.release()
            }
        }
        audioTrack = null
    }
}
