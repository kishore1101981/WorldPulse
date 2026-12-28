package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Progress-synchronized real-time 44.1 kHz PCM aviation audio engine for the Upgrade Page.
 *
 * - 0% – 50% progress: Boeing 787 ("780") Takeoff — cockpit ding, GEnx turbofan TOGA spool-up,
 *   accelerating runway centerline thuds, Vr liftoff climb roar & hydraulic gear retraction.
 * - 50% – 100% progress: Boeing 787 Landing — flap extension, gear down lock, flare hush,
 *   soft radar-altimeter cues, dual main-gear touchdown chirp & thump, reverse-thrust roar,
 *   taxi idle deceleration, and a smooth arrival completion chime at 100%.
 */
class BoeingUpgradeAudioPlayer {

    companion object {
        private const val SAMPLE_RATE = 44_100
    }

    private val isActive = AtomicBoolean(false)
    private val isMuted = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)

    @Volatile
    private var targetProgress: Float = 0f

    @Volatile
    private var volume: Float = 0.85f

    private var audioThread: Thread? = null

    fun start() {
        if (audioThread != null || isReleased.get()) return
        audioThread = Thread {
            runLoop()
        }.apply {
            name = "WorldPulse-Boeing787UpgradeAudio"
            isDaemon = true
            start()
        }
    }

    fun updateState(progress: Float, activePlayback: Boolean, muted: Boolean, volumeLevel: Float = 0.85f) {
        targetProgress = progress.coerceIn(0f, 1f)
        isActive.set(activePlayback)
        isMuted.set(muted)
        volume = volumeLevel.coerceIn(0f, 1f)
    }

    private fun runLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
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
        } catch (_: Throwable) {
            null
        } ?: return

        try {
            audioTrack.play()
        } catch (_: Throwable) {
            runCatching { audioTrack.release() }
            return
        }

        val chunkFrames = 512
        val pcmBuffer = ShortArray(chunkFrames)
        val dt = 1.0 / SAMPLE_RATE.toDouble()
        val rng = Random(787_31327L)

        var brownNoise = 0.0
        var pinkB0 = 0.0
        var pinkB1 = 0.0
        var pinkB2 = 0.0
        var lp1 = 0.0
        var lp2 = 0.0
        var turbinePhase = 0.0
        var smoothedP = 0.0
        var soundClockSec = 0.0

        // One-shot landmark clocks (seconds remaining / elapsed since phase trigger)
        var boardingDingSec = -1.0
        var gearUpSec = -1.0
        var cruiseChimeSec = -1.0
        var gearDownSec = -1.0
        var touchdownSec = -1.0
        var arrivalChimeSec = -1.0
        var prevP = 0.0

        while (!isReleased.get()) {
            val playing = isActive.get()
            val muted = isMuted.get()
            val curVol = volume.toDouble()
            val goalP = targetProgress.toDouble()

            for (i in 0 until chunkFrames) {
                val white = rng.nextDouble() * 2.0 - 1.0
                brownNoise = (brownNoise * 0.991 + white * 0.070).coerceIn(-1.0, 1.0)
                pinkB0 = 0.997 * pinkB0 + white * 0.029
                pinkB1 = 0.985 * pinkB1 + white * 0.042
                pinkB2 = 0.950 * pinkB2 + white * 0.058
                val pinkNoise = (pinkB0 + pinkB1 + pinkB2) * 0.45

                // Handle reset when replaying from 0%
                if (goalP < 0.02 && prevP > 0.25) {
                    smoothedP = goalP
                    boardingDingSec = -1.0
                    gearUpSec = -1.0
                    cruiseChimeSec = -1.0
                    gearDownSec = -1.0
                    touchdownSec = -1.0
                    arrivalChimeSec = -1.0
                }
                prevP = goalP

                // Smooth progress tracking to eliminate jumps on coarse download callbacks
                smoothedP += (goalP - smoothedP) * 0.00045
                val p = smoothedP.coerceIn(0.0, 1.0)

                // Trigger discrete aircraft mechanical & cabin cues when thresholds cross
                if (playing) {
                    if (p in 0.005..0.05 && boardingDingSec < 0.0) boardingDingSec = 0.0
                    if (p in 0.36..0.44 && gearUpSec < 0.0) gearUpSec = 0.0
                    if (p in 0.495..0.54 && cruiseChimeSec < 0.0) cruiseChimeSec = 0.0
                    if (p in 0.59..0.67 && gearDownSec < 0.0) gearDownSec = 0.0
                    if (p in 0.835..0.88 && touchdownSec < 0.0) touchdownSec = 0.0
                    if (p >= 0.992 && arrivalChimeSec < 0.0) arrivalChimeSec = 0.0
                }

                var mix = 0.0
                if (playing) {
                    // Continuous Boeing 787 GEnx twin-turbofan N1 envelope driven by progress (0..50% takeoff, 50..100% landing)
                    val n1 = when {
                        p < 0.08 -> 0.26 + (p / 0.08) * 0.40
                        p < 0.35 -> 0.66 + ((p - 0.08) / 0.27) * 0.32 // Full TOGA climb thrust
                        p < 0.50 -> 0.98 - ((p - 0.35) / 0.15) * 0.16 // Top-of-climb ease
                        p < 0.72 -> 0.68 - ((p - 0.50) / 0.22) * 0.26 // Descent approach throttle
                        p < 0.84 -> 0.42 - ((p - 0.72) / 0.12) * 0.14 // Flare idle
                        p < 0.94 -> 0.28 + sin(PI * ((p - 0.84) / 0.10)) * 0.64 // Reverse thrust roar!
                        else -> 0.28 - ((p - 0.94) / 0.06) * 0.10 // Serene taxi idle fade
                    }

                    // High-bypass turbofan fundamental + harmonic buzzsaw
                    val rpmHz = 56.0 + n1 * 158.0
                    turbinePhase = (turbinePhase + rpmHz * dt) % 1.0
                    val fanTone = tanh(sin(2.0 * PI * turbinePhase) * 2.1) * 0.42 +
                        sin(2.0 * PI * turbinePhase * 2.0) * 0.28 +
                        sin(2.0 * PI * (720.0 + n1 * 1550.0) * soundClockSec) * 0.045 * n1
                    val jetAirflow = (brownNoise * 1.12 + pinkNoise * 0.62) * (0.18 + n1 * 0.82)

                    val airframeEnvelope = if (p >= 0.985) {
                        (1.0 - ((p - 0.985) / 0.015)).coerceIn(0.0, 1.0)
                    } else 1.0

                    mix += (fanTone * 0.34 * n1 + jetAirflow * 0.52) * airframeEnvelope

                    // First 50% Takeoff Runway Centerline Bumps (0.06 .. 0.32)
                    if (p in 0.06..0.32) {
                        val accel = (p - 0.06) / 0.26
                        val bumpHz = 3.8 + accel * 14.5
                        val beat = (soundClockSec * bumpHz) % 1.0
                        val fadeOut = (1.0 - (p - 0.28).coerceAtLeast(0.0) * 24.0).coerceIn(0.0, 1.0)
                        if (beat < 0.09) {
                            mix += exp(-beat * 38.0) * sin(2.0 * PI * 76.0 * beat) * 0.28 * fadeOut
                        }
                    }

                    // Next 50% Flap / Airspeed Wind Hiss + Soft GPWS 50-30-10 cues (0.50 .. 0.84)
                    if (p in 0.50..0.84) {
                        val approachGain = sin(PI * ((p - 0.50) / 0.34)) * 0.20
                        mix += pinkNoise * approachGain
                    }
                    if (p in 0.74..0.82) {
                        val altPhase = ((p - 0.74) / 0.08 * 3.0) % 1.0
                        if (altPhase < 0.14) {
                            mix += sin(2.0 * PI * 987.77 * soundClockSec) * exp(-altPhase * 22.0) * 0.08
                        }
                    }

                    // Reverse thrust aerodynamic spoiler scatter (0.85 .. 0.95)
                    if (p in 0.85..0.95) {
                        val revBell = sin(PI * ((p - 0.85) / 0.10))
                        mix += (brownNoise * 0.42 + pinkNoise * 0.24) * revBell
                    }

                    // Discrete triggered sounds
                    if (boardingDingSec in 0.0..1.4) {
                        val t = boardingDingSec
                        val f = if (t < 0.34) 880.0 else 659.25
                        val lt = if (t < 0.34) t else t - 0.34
                        mix += sin(2.0 * PI * f * t) * exp(-lt * 5.2) * 0.16
                        boardingDingSec += dt
                    }
                    if (gearUpSec in 0.0..1.6) {
                        val t = gearUpSec
                        val pt = t / 1.6
                        mix += sin(2.0 * PI * (310.0 - pt * 95.0) * soundClockSec) * sin(PI * pt) * 0.08
                        if (t in 1.32..1.46) mix += brownNoise * exp(-(t - 1.32) * 28.0) * 0.24
                        gearUpSec += dt
                    }
                    if (cruiseChimeSec in 0.0..1.6) {
                        val t = cruiseChimeSec
                        mix += (sin(2.0 * PI * 587.33 * t) * 0.7 + sin(2.0 * PI * 880.0 * t) * 0.3) *
                            exp(-t * 3.6) * 0.14
                        cruiseChimeSec += dt
                    }
                    if (gearDownSec in 0.0..1.6) {
                        val t = gearDownSec
                        val pt = t / 1.6
                        mix += sin(2.0 * PI * (240.0 + pt * 80.0) * soundClockSec) * sin(PI * pt) * 0.075
                        if (t in 1.25..1.40) mix += brownNoise * exp(-(t - 1.25) * 26.0) * 0.26
                        gearDownSec += dt
                    }
                    if (touchdownSec in 0.0..0.9) {
                        val t = touchdownSec
                        val chirp = sin(2.0 * PI * (1920.0 - t * 720.0) * soundClockSec) * exp(-t * 9.5) * 0.24
                        val thump = brownNoise * exp(-t * 7.2) * 0.56
                        mix += chirp + thump
                        touchdownSec += dt
                    }

                    soundClockSec += dt
                }

                // Arrival completion shimmer plays at 100% landing even after active engine stops
                if (arrivalChimeSec in 0.0..2.6) {
                    val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
                    var chime = 0.0
                    for (idx in notes.indices) {
                        val nt = arrivalChimeSec - idx * 0.16
                        if (nt >= 0.0 && nt < 2.0) {
                            chime += (sin(2.0 * PI * notes[idx] * nt) * 0.78 +
                                sin(2.0 * PI * notes[idx] * 2.0 * nt) * 0.18) *
                                exp(-nt * 2.6) * (1.0 - exp(-nt * 260.0))
                        }
                    }
                    mix += chime * 0.16
                    arrivalChimeSec += dt
                }

                lp1 = lp1 * 0.56 + mix * 0.44
                lp2 = lp2 * 0.50 + lp1 * 0.50

                val finalGain = if (muted) 0.0 else (curVol * 0.85)
                val shaped = tanh(lp2 * finalGain * 1.15)
                pcmBuffer[i] = (shaped.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
            }

            try {
                audioTrack.write(pcmBuffer, 0, chunkFrames)
            } catch (_: Throwable) {
                break
            }
        }

        runCatching {
            audioTrack.stop()
            audioTrack.release()
        }
    }

    fun release() {
        isReleased.set(true)
        audioThread = null
    }
}
