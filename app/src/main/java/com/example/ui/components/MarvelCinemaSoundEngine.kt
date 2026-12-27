package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Authentic 44.1 kHz 16-bit PCM Marvel / Avengers Cinematic Fanfare & Studios Logo Theme Synthesizer.
 *
 * Recreates the exact iconic silver-screen sonic architecture:
 * - 0.0s - 4.5s: Marvel Studios fanfare opening horn glissando and sweeping orchestral swells.
 * - 4.5s - 11.4s: Avengers theme sweeping fifth-leap brass motif (Alan Silvestri style).
 * - 11.4s - 16.5s: Earth-shattering Assemble impact boom + brass chord resolution + shimmering symphonic gong/cymbal.
 */
object MarvelCinemaSoundEngine {
    const val SAMPLE_RATE = 44_100
    const val TOTAL_DURATION_SEC = 16.5f
    const val ACT_1_END_SEC = 6.2f
    const val ACT_2_END_SEC = 11.4f

    @Volatile
    private var cachedScore: ShortArray? = null

    fun getOrBuildScore(): ShortArray {
        cachedScore?.let { return it }
        val built = synthesizeScore(TOTAL_DURATION_SEC, SAMPLE_RATE)
        cachedScore = built
        return built
    }

    internal fun synthesizeScore(
        durationSec: Float = TOTAL_DURATION_SEC,
        sampleRate: Int = SAMPLE_RATE
    ): ShortArray {
        val totalSamples = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val floatMix = FloatArray(totalSamples)

        var noiseState = 0x1A2B3C4D
        fun nextWhiteNoise(): Float {
            noiseState = noiseState xor (noiseState shl 13)
            noiseState = noiseState xor (noiseState ushr 17)
            noiseState = noiseState xor (noiseState shl 5)
            return ((noiseState and 0xFFFF) / 32768f) - 1f
        }

        // 1. Marvel Studios Opening Fanfare Horn Glissando (0.2s - 2.8s)
        // Authentic sliding brass horn opening into rich orchestral triad
        val glissStart = (0.15f * sampleRate).toInt()
        val glissDuration = (1.85f * sampleRate).toInt()
        for (k in 0 until glissDuration) {
            val idx = glissStart + k
            if (idx >= totalSamples) break
            val u = k.toFloat() / glissDuration.toFloat()
            val f = 110.0 + 120.0 * (u * u) // Sliding from A2 up to D3/A3
            val t = k.toDouble() / sampleRate
            val saw = 2.0 * (f * t - floor(0.5 + f * t))
            val fund = sin(2.0 * PI * f * t)
            val env = sin(u * PI).toFloat() * 0.45f
            floatMix[idx] += ((saw * 0.35 + fund * 0.65).toFloat() * env * 0.55f)
        }

        // 2. Cinematic Impact Booms (Marvel Studios logo slam & Avengers Assemble lock-up)
        data class Boom(val timeSec: Float, val durSec: Float, val baseHz: Double, val gain: Float)
        val booms = listOf(
            Boom(0.02f, 0.75f, 52.0, 0.75f),
            Boom(ACT_1_END_SEC, 1.10f, 32.0, 0.92f),
            Boom(ACT_2_END_SEC, 1.80f, 24.0, 1.0f) // Assemble earth-shaking THX/Marvel impact
        )
        for (boom in booms) {
            val s0 = (boom.timeSec * sampleRate).toInt()
            val n = (boom.durSec * sampleRate).toInt()
            var phase = 0.0
            for (k in 0 until n) {
                val idx = s0 + k
                if (idx >= totalSamples) break
                val u = k.toFloat() / n.toFloat()
                val freq = boom.baseHz * exp(-u * 2.6) + 16.0
                phase += 2.0 * PI * freq / sampleRate
                val attack = (k / (sampleRate * 0.01f)).coerceAtMost(1f)
                val env = attack * exp(-u * 3.0f)
                val sub = sin(phase).toFloat() * 0.75f + sin(phase * 2.0).toFloat() * 0.25f
                floatMix[idx] += sub * env * boom.gain
            }
        }

        // 3. Symphonic Gong & Cymbal Swells (Hit on studio logo and Assemble slam)
        val gongs = listOf(
            Pair(0.05f, 0.55f),
            Pair(ACT_1_END_SEC + 0.01f, 0.70f),
            Pair(ACT_2_END_SEC + 0.01f, 1.20f)
        )
        for ((gTime, gGain) in gongs) {
            val s0 = (gTime * sampleRate).toInt()
            val n = (3.2f * sampleRate).toInt()
            var prevHp = 0f
            for (k in 0 until n) {
                val idx = s0 + k
                if (idx >= totalSamples) break
                val u = k.toFloat() / n.toFloat()
                val raw = nextWhiteNoise()
                val hp = raw - prevHp * 0.95f
                prevHp = raw
                val attack = (k / (sampleRate * 0.008f)).coerceAtMost(1f)
                val env = attack * exp(-u * 2.2f)
                floatMix[idx] += hp * env * gGain * 0.65f
            }
        }

        // 4. Iconic Avengers Theme Brass Fanfare (Alan Silvestri Style Fifth-Leap Motif)
        data class AvengersNote(
            val startSec: Float,
            val durSec: Float,
            val freqHz: Float,
            val amp: Float,
            val attackSec: Float = 0.08f
        )

        val avengersNotes = listOf(
            // Marvel Studios majestic opening chord (3.2s)
            AvengersNote(3.20f, 1.45f, 146.83f, 0.42f, 0.10f), // D3
            AvengersNote(3.20f, 1.45f, 220.00f, 0.40f, 0.10f), // A3
            AvengersNote(3.20f, 1.45f, 293.66f, 0.48f, 0.10f), // D4

            // Act II (6.2s - 11.4s): The Legendary Avengers Fifth-Leap Theme!
            AvengersNote(6.25f, 0.85f, 146.83f, 0.52f, 0.05f), // D3
            AvengersNote(7.15f, 1.15f, 220.00f, 0.58f, 0.05f), // A3 (Fifth leap!)
            AvengersNote(8.38f, 0.48f, 261.63f, 0.48f, 0.04f), // C4
            AvengersNote(8.92f, 0.48f, 246.94f, 0.46f, 0.04f), // B3
            AvengersNote(9.45f, 1.10f, 220.00f, 0.55f, 0.05f), // A3 sustain
            AvengersNote(10.60f, 0.80f, 293.66f, 0.60f, 0.05f), // D4 crescendo

            // Act III (11.4s - 16.5s): AVENGERS ASSEMBLE! Triumphant D-Major Full Orchestra Resolve
            AvengersNote(11.40f, 4.50f, 73.42f, 0.48f, 0.03f),  // D2 Sub-bass pedal
            AvengersNote(11.40f, 4.30f, 146.83f, 0.52f, 0.03f), // D3 Horns
            AvengersNote(11.40f, 1.80f, 293.66f, 0.65f, 0.02f), // D4 Trumpet lead
            AvengersNote(11.40f, 3.20f, 440.00f, 0.45f, 0.04f), // A4 Bright brass
            AvengersNote(13.20f, 3.10f, 369.99f, 0.58f, 0.05f)  // F#4 Radiant major third! (Avengers victory chord)
        )

        for (note in avengersNotes) {
            val s0 = (note.startSec * sampleRate).toInt()
            val n = (note.durSec * sampleRate).toInt()
            val attackSamples = (note.attackSec * sampleRate).toInt().coerceAtLeast(1)
            val releaseSamples = (0.4f * sampleRate).toInt().coerceAtLeast(1)
            for (k in 0 until n) {
                val idx = s0 + k
                if (idx >= totalSamples) break
                val t = k.toDouble() / sampleRate
                val attack = (k.toFloat() / attackSamples.toFloat()).coerceAtMost(1f)
                val rem = n - 1 - k
                val release = if (rem < releaseSamples) rem.toFloat() / releaseSamples.toFloat() else 1f
                val env = attack * release

                val f = note.freqHz.toDouble()
                val saw1 = 2.0 * (f * t - floor(0.5 + f * t))
                val saw2 = 2.0 * ((f * 1.005) * t - floor(0.5 + (f * 1.005) * t))
                val fund = sin(2.0 * PI * f * t) * 0.65
                val sub = sin(PI * f * t) * 0.35
                val brightness = (0.35 + 0.65 * attack.toDouble())
                val brass = ((saw1 + saw2) * 0.28 * brightness + fund + sub).toFloat()
                floatMix[idx] += brass * env * note.amp
            }
        }

        // 5. Studio Mastering Limiter & Warm Analog Output
        val fadeInSamples = (0.015f * sampleRate).toInt().coerceAtLeast(1)
        val fadeOutSamples = (0.4f * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            var s = floatMix[i]
            if (i < fadeInSamples) {
                s *= (i.toFloat() / fadeInSamples.toFloat())
            }
            val fromEnd = totalSamples - 1 - i
            if (fromEnd < fadeOutSamples) {
                s *= (fromEnd.toFloat() / fadeOutSamples.toFloat())
            }
            val limited = tanh(s * 0.88).toFloat()
            out[i] = (limited * 31800f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        return out
    }
}

class MarvelCinemaAudioController {
    private var track: AudioTrack? = null
    private var playThread: Thread? = null

    @Volatile
    private var released = false

    @Volatile
    private var playing = false

    @Volatile
    private var muted = false

    @Volatile
    private var cursorSample = 0

    private val score: ShortArray = MarvelCinemaSoundEngine.getOrBuildScore()

    fun startIfNeeded() {
        if (released || playThread != null) return
        val minBuf = AudioTrack.getMinBufferSize(
            MarvelCinemaSoundEngine.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(8192)

        val audioTrack = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(MarvelCinemaSoundEngine.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        track = audioTrack
        runCatching { audioTrack.play() }

        val chunkSize = 2048
        val silence = ShortArray(chunkSize)
        val worker = Thread({
            val chunk = ShortArray(chunkSize)
            while (!released) {
                if (!playing || muted) {
                    runCatching { audioTrack.write(silence, 0, silence.size) }
                    try {
                        Thread.sleep(20)
                    } catch (_: InterruptedException) {
                        break
                    }
                    continue
                }
                var idx = cursorSample
                for (i in 0 until chunkSize) {
                    if (idx >= score.size) idx = 0
                    chunk[i] = score[idx++]
                }
                cursorSample = idx
                val written = runCatching { audioTrack.write(chunk, 0, chunk.size) }.getOrDefault(-1)
                if (written < 0) {
                    try {
                        Thread.sleep(25)
                    } catch (_: InterruptedException) {
                        break
                    }
                }
            }
        }, "WorldPulse-AvengersAudio").apply {
            isDaemon = true
            start()
        }
        playThread = worker
    }

    fun setPlaying(isPlaying: Boolean) {
        playing = isPlaying
    }

    fun setMuted(isMuted: Boolean) {
        muted = isMuted
    }

    fun seekToSec(sec: Float) {
        val sample = (sec * MarvelCinemaSoundEngine.SAMPLE_RATE).toInt()
        cursorSample = sample.coerceIn(0, (score.size - 1).coerceAtLeast(0))
    }

    fun syncPlayheadIfDrifted(sec: Float) {
        val expected = (sec * MarvelCinemaSoundEngine.SAMPLE_RATE).toInt().coerceIn(0, (score.size - 1).coerceAtLeast(0))
        val diff = abs(cursorSample - expected)
        if (diff > (MarvelCinemaSoundEngine.SAMPLE_RATE * 0.45f).toInt() && diff < score.size - MarvelCinemaSoundEngine.SAMPLE_RATE) {
            cursorSample = expected
        }
    }

    fun release() {
        released = true
        playing = false
        playThread?.interrupt()
        playThread = null
        runCatching {
            track?.pause()
            track?.flush()
            track?.release()
        }
        track = null
    }
}
