package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.update.EasterEggSoundOption
import java.util.Random
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Multi-layered real-time 44.1 kHz PCM audio synthesizer for WorldPulse's Version Evolution
 * Easter Egg and Developer Options live preview.
 *
 * All 13 active presets deliver realistic 34-second airport & airfield soundscapes:
 * international terminal ambience, gate boarding PA announcements with vaulted terminal echo,
 * widebody takeoff & climb, runway landing touchdown & reverse thrust, baggage claim carousel,
 * security X-ray scanners, ATC tower VHF radio & squelch, jetbridge & cabin door chimes,
 * tarmac engine start & pushback, departure lounge, customs e-gates, parallel runway spotting,
 * and midnight concourse final call.
 */
class CinematicEvolutionAudioPlayer(
    initialSoundOption: EasterEggSoundOption = EasterEggSoundOption.AIRPORT_CONCOURSE
) {

    companion object {
        private const val SAMPLE_RATE = 44_100
        const val TRACK_DURATION_SEC = 34.0
    }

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
    private var volume: Float = 0.85f

    @Volatile
    private var visualSpeed: Double = 2.0

    @Volatile
    private var isFinale: Boolean = false

    @Volatile
    private var timelineProgress: Double = 0.0

    @Volatile
    private var soundOption: EasterEggSoundOption = initialSoundOption

    @Volatile
    private var resetTrackClockRequested: Boolean = false

    @Volatile
    var currentElapsedSec: Double = 0.0
        private set

    private val pendingSfxQueue = ConcurrentLinkedQueue<ActiveSfxVoice>()
    private var audioThread: Thread? = null

    fun startSoundtrack() {
        if (audioThread != null || isReleased.get()) return
        audioThread = Thread {
            runAudioLoop()
        }.apply {
            name = "WorldPulse-AirportAudio"
            isDaemon = true
            start()
        }
    }

    fun setSoundOption(option: EasterEggSoundOption) {
        if (soundOption != option) {
            soundOption = option
            resetTrackClockRequested = true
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

    fun setPlaybackSpeed(speed: Float) {
        visualSpeed = speed.toDouble().coerceIn(0.5, 8.0)
    }

    fun updateTimelineState(progress: Float, inFinale: Boolean) {
        timelineProgress = progress.toDouble().coerceIn(0.0, 1.0)
        isFinale = inFinale
    }

    /**
     * Plays a subtle airport terminal gate chime / scanner pip on milestone transitions
     * layered gently into the active soundscape.
     */
    fun playMilestoneTransition(stepIndex: Int, inFinale: Boolean) {
        if (isReleased.get() || isMuted.get() || isPaused.get()) return
        val currentOption = soundOption
        if (currentOption == EasterEggSoundOption.SILENT) return
        val dur = if (inFinale) 0.58 else 0.34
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
        if (isReleased.get() || isMuted.get()) return
        soundOption = option
        resetTrackClockRequested = true
        if (option != EasterEggSoundOption.SILENT) {
            pendingSfxQueue.add(
                ActiveSfxVoice(
                    option = option,
                    stepIndex = 2,
                    isFinale = false,
                    durationSec = 0.45
                )
            )
        }
    }

    private fun renderTransitionCue(voice: ActiveSfxVoice): Double {
        val t = voice.elapsedSec
        val p = (t / voice.durationSec).coerceIn(0.0, 1.0)
        val env = sin(PI * p).pow(1.2)
        return when (voice.option) {
            EasterEggSoundOption.ATC_TOWER_RADIO -> {
                // Crisp subtle VHF telemetry lock tone
                val f = if (voice.isFinale) 1046.5 else 880.0
                sin(2.0 * PI * f * t) * exp(-t * 14.0) * 0.14 * env
            }
            EasterEggSoundOption.SECURITY_CHECKPOINT,
            EasterEggSoundOption.CUSTOMS_PASSPORT_HALL -> {
                // Boarding pass / e-gate optical confirmation beep
                val f = if (p < 0.45) 1318.5 else 1760.0
                sin(2.0 * PI * f * t) * exp(-t * 10.0) * 0.11 * env
            }
            EasterEggSoundOption.SILENT -> 0.0
            else -> {
                // Warm glass terminal chime cue (subtle ding-dong)
                val f1 = if (p < 0.48) 783.99 else 659.25
                val localT = if (p < 0.48) t else (t - voice.durationSec * 0.48).coerceAtLeast(0.0)
                (sin(2.0 * PI * f1 * t) * 0.7 + sin(2.0 * PI * f1 * 2.0 * t) * 0.25) *
                    exp(-localT * 9.5) * 0.12 * env
            }
        }
    }

    private fun runAudioLoop() {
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
        val activeVoices = ArrayList<ActiveSfxVoice>(8)
        val rng = Random(480861L)

        // Vaulted international terminal acoustic reverb comb taps
        val hallBuf1 = DoubleArray((SAMPLE_RATE * 0.165).toInt())
        val hallBuf2 = DoubleArray((SAMPLE_RATE * 0.295).toInt())
        var hallIdx1 = 0
        var hallIdx2 = 0

        // Stateful acoustic noise filters
        var brownNoise = 0.0
        var pinkB0 = 0.0
        var pinkB1 = 0.0
        var pinkB2 = 0.0
        var prevNoise = 0.0
        var formantLp1 = 0.0
        var formantLp2 = 0.0
        var turbinePhase = 0.0
        var glottalPhase = 0.0

        var trackElapsedSec = 0.0

        // Periodic airport concourse acoustic helpers
        fun sampleHallChime(localT: Double, baseFreq: Double, notes: Int = 3): Double {
            if (localT < 0.0 || localT > 2.6) return 0.0
            val step = 0.28
            val intervals = doubleArrayOf(1.0, 1.25, 1.5, 2.0)
            var out = 0.0
            for (n in 0 until notes.coerceAtMost(4)) {
                val nt = localT - n * step
                if (nt >= 0.0 && nt < 1.8) {
                    val f = baseFreq * intervals[n]
                    val decay = exp(-nt * 2.8)
                    val strike = (1.0 - exp(-nt * 280.0))
                    out += (sin(2.0 * PI * f * nt) * 0.72 +
                        sin(2.0 * PI * f * 2.0 * nt) * 0.22 +
                        sin(2.0 * PI * f * 3.0 * nt) * 0.06) * decay * strike
                }
            }
            return out * 0.28
        }

        // Articulated PA / radio human voice cadence using multi-formant filtered glottal pulses
        fun samplePaVoice(t: Double, windowStart: Double, windowDur: Double, pitchHz: Double, vhfRadio: Boolean): Double {
            val lt = t - windowStart
            if (lt < 0.0 || lt > windowDur) return 0.0
            val env = sin(PI * (lt / windowDur)).pow(0.35)
            // Syllabic cadence (2.8 - 4.4 syllables/sec with natural pauses)
            val syllablePhase = (lt * 3.6 + sin(lt * 1.4) * 0.6) % 1.0
            val wordPause = if (sin(lt * 1.15) < -0.58) 0.12 else 1.0
            val syllEnv = (sin(PI * syllablePhase).coerceAtLeast(0.0)).pow(1.4) * wordPause
            // Natural falling vocal pitch inflection
            val f0 = pitchHz * (1.0 + 0.08 * sin(lt * 2.3) - 0.10 * (lt / windowDur))
            glottalPhase = (glottalPhase + f0 * dt) % 1.0
            // Soft glottal pulse (rich warm odd+even harmonics)
            val glottal = sin(2.0 * PI * glottalPhase) +
                0.55 * sin(4.0 * PI * glottalPhase) +
                0.28 * sin(6.0 * PI * glottalPhase) +
                0.15 * sin(8.0 * PI * glottalPhase)
            // Dynamic vowel formants F1 (450-750Hz) and F2 (1100-1950Hz)
            val f1 = 560.0 + 180.0 * sin(lt * 5.2)
            val f2 = 1480.0 + 460.0 * cos(lt * 3.9)
            val voiceRaw = glottal * 0.45 * sin(2.0 * PI * f1 * dt * 2.0 + glottalPhase) +
                sin(2.0 * PI * f1 * lt) * 0.35 * glottal +
                sin(2.0 * PI * f2 * lt) * 0.16 * glottal
            // Subtle consonant breathiness
            val consonant = (prevNoise - brownNoise) * (if (syllablePhase > 0.72) 0.14 else 0.03)
            val dry = (voiceRaw * 0.28 + consonant) * syllEnv * env
            return if (vhfRadio) {
                tanh(dry * 2.8) * 0.36
            } else {
                dry * 0.42
            }
        }

        fun sampleJetRoar(
            n1Target: Double,
            t: Double,
            buzzGain: Double,
            jetGain: Double,
            brown: Double,
            pink: Double
        ): Double {
            val rpmHz = 54.0 + n1Target * 155.0
            turbinePhase = (turbinePhase + rpmHz * dt) % 1.0
            val buzzSaw = tanh(sin(2.0 * PI * turbinePhase) * 2.2) * 0.45 +
                sin(2.0 * PI * turbinePhase * 2.0) * 0.30 +
                sin(2.0 * PI * rpmHz * 14.0 * dt + turbinePhase * 6.0) * 0.10
            val spoolPitch = sin(2.0 * PI * (680.0 + n1Target * 1650.0) * t) * 0.055 * n1Target
            val roar = (brown * 1.15 + pink * 0.65) * (0.20 + n1Target * 0.85)
            return buzzSaw * buzzGain * n1Target + spoolPitch + roar * jetGain
        }

        while (!isReleased.get()) {
            while (true) {
                val next = pendingSfxQueue.poll() ?: break
                activeVoices.add(next)
            }

            if (resetTrackClockRequested) {
                trackElapsedSec = 0.0
                resetTrackClockRequested = false
            }

            val paused = isPaused.get()
            val muted = isMuted.get()
            val curVolume = volume.toDouble()
            val speed = visualSpeed
            val curOption = soundOption

            for (i in 0 until chunkFrames) {
                val white = rng.nextDouble() * 2.0 - 1.0
                brownNoise = (brownNoise * 0.991 + white * 0.072).coerceIn(-1.0, 1.0)
                pinkB0 = 0.997 * pinkB0 + white * 0.029
                pinkB1 = 0.985 * pinkB1 + white * 0.042
                pinkB2 = 0.950 * pinkB2 + white * 0.058
                val pinkNoise = (pinkB0 + pinkB1 + pinkB2) * 0.45
                val highNoise = white - prevNoise
                prevNoise = white

                var mix = 0.0
                if (!paused && curOption != EasterEggSoundOption.SILENT) {
                    val t = trackElapsedSec % TRACK_DURATION_SEC
                    val u = (t / TRACK_DURATION_SEC).coerceIn(0.0, 1.0)

                    val rawDry = when (curOption) {
                        EasterEggSoundOption.AIRPORT_CONCOURSE -> {
                            // Crowded international concourse murmur + rolling suitcases + periodic PA chimes + apron rumble
                            val murmur = brownNoise * 0.16 + pinkNoise * 0.14
                            val murmurSwell = murmur * (0.85 + 0.18 * sin(t * 0.9))
                            // Distant rolling hard-shell luggage across terminal floor tiles (2 passes)
                            val roll1Env = exp(-((t % 11.0) - 4.2).pow(2.0) * 0.65)
                            val tileClicks1 = if ((t * 7.8) % 1.0 < 0.09) 1.0 else 0.18
                            val luggage1 = (pinkNoise * 0.14 + highNoise * 0.05) * tileClicks1 * roll1Env
                            // Reverberant gate PA announcements at 2.5s and 18.0s
                            val chime1 = sampleHallChime(t - 2.0, 523.25, notes = 3)
                            val pa1 = samplePaVoice(t, 3.6, 5.2, 165.0, vhfRadio = false)
                            val chime2 = sampleHallChime(t - 18.0, 587.33, notes = 3)
                            val pa2 = samplePaVoice(t, 19.6, 5.4, 132.0, vhfRadio = false)
                            // Soft outside jet takeoff hum through glass terminal facade (t 11..17s)
                            val jetWindow = exp(-((t - 14.0) / 3.2).pow(2.0))
                            val distantJet = brownNoise * 0.28 * jetWindow
                            murmurSwell + luggage1 + chime1 + pa1 + chime2 + pa2 + distantJet
                        }

                        EasterEggSoundOption.TERMINAL_BOARDING_PA -> {
                            // Dedicated PA hall announcements + boarding gate scanners + boarding crowd bed
                            val concourse = brownNoise * 0.11 + pinkNoise * 0.08
                            val paBlockA = sampleHallChime(t - 0.6, 587.33, notes = 4) +
                                samplePaVoice(t, 2.3, 6.2, 178.0, vhfRadio = false)
                            val paBlockB = sampleHallChime(t - 11.5, 523.25, notes = 4) +
                                samplePaVoice(t, 13.2, 6.5, 128.0, vhfRadio = false)
                            val paBlockC = sampleHallChime(t - 22.8, 659.25, notes = 3) +
                                samplePaVoice(t, 24.3, 6.8, 172.0, vhfRadio = false)
                            // Boarding gate pass scanner beeps every ~2.6s while queue moves
                            val scanCycle = (t - 8.5) % 2.6
                            val scanBeep = if (t > 8.0 && scanCycle in 0.0..0.14) {
                                sin(2.0 * PI * 2150.0 * scanCycle) * exp(-scanCycle * 18.0) * 0.08
                            } else 0.0
                            concourse + paBlockA + paBlockB + paBlockC + scanBeep
                        }

                        EasterEggSoundOption.FLIGHT_TAKEOFF_RUNWAY -> {
                            // Realistic widebody takeoff: APU idle -> spool up -> centerline bumps -> rotation -> gear up -> climb
                            val n1 = when {
                                u < 0.12 -> 0.24 + (u / 0.12) * 0.22
                                u < 0.34 -> 0.46 + ((u - 0.12) / 0.22) * 0.50
                                u < 0.85 -> 0.96 - ((u - 0.34) / 0.51) * 0.10
                                else -> 0.86 - ((u - 0.85) / 0.15) * 0.14
                            }
                            val cockpitChime = if (t in 0.4..1.4) {
                                sin(2.0 * PI * 880.0 * (t - 0.4)) * exp(-(t - 0.4) * 5.0) * 0.12
                            } else 0.0
                            // Accelerating runway centerline joint thuds from u = 0.14..0.52
                            val centerline = if (u in 0.14..0.52) {
                                val speedFactor = (u - 0.14) / 0.38
                                val cadence = 3.5 + speedFactor * 14.0
                                val beat = (t * cadence) % 1.0
                                val bump = if (beat < 0.10) exp(-beat * 36.0) * sin(2.0 * PI * 72.0 * beat) else 0.0
                                bump * 0.28 * (1.0 - (u - 0.45).coerceAtLeast(0.0) * 12.0).coerceIn(0.0, 1.0)
                            } else 0.0
                            // Hydraulic gear retraction whine & bay thud at u ~ 0.62..0.72
                            val gearUp = if (u in 0.62..0.72) {
                                val gt = (u - 0.62) / 0.10
                                sin(2.0 * PI * (310.0 - gt * 90.0) * t) * sin(PI * gt) * 0.07 +
                                    if (gt > 0.86) exp(-(gt - 0.86) * 40.0) * brownNoise * 0.22 else 0.0
                            } else 0.0
                            cockpitChime + sampleJetRoar(n1, t, 0.36, 0.56, brownNoise, pinkNoise) + centerline + gearUp
                        }

                        EasterEggSoundOption.FLIGHT_LANDING_TOUCHDOWN -> {
                            // Final approach flaps & wind -> GPWS altitude cues -> main gear tire chirp -> reverse thrust -> idle taxi
                            val n1 = when {
                                u < 0.46 -> 0.54 - (u / 0.46) * 0.16 // Idle/descent trim
                                u < 0.53 -> 0.36 - ((u - 0.46) / 0.07) * 0.12 // Flare idle
                                u < 0.78 -> 0.26 + sin(PI * ((u - 0.53) / 0.25)) * 0.62 // Reverse thrust roar!
                                else -> 0.30 - ((u - 0.78) / 0.22) * 0.08 // Taxi off runway
                            }
                            // Flap jackscrew electric buzz around u ~ 0.12..0.22
                            val flapWhine = if (u in 0.12..0.22) {
                                val ft = (u - 0.12) / 0.10
                                sin(2.0 * PI * 420.0 * t) * sin(PI * ft) * 0.045
                            } else 0.0
                            // Main gear touchdown tire chirp + strut thump at u ~ 0.52..0.55
                            val touchdown = if (u in 0.52..0.56) {
                                val tt = (u - 0.52) / 0.04
                                val chirp = sin(2.0 * PI * (1900.0 - tt * 650.0) * t) * exp(-tt * 7.5) * 0.22
                                val thump = brownNoise * exp(-tt * 6.0) * 0.52
                                chirp + thump
                            } else 0.0
                            // Spoilers & reverse thrust turbulent rumble
                            val revAir = if (u in 0.55..0.80) {
                                val rt = sin(PI * ((u - 0.55) / 0.25))
                                (brownNoise * 0.44 + pinkNoise * 0.28) * rt
                            } else 0.0
                            // Post-landing welcome PA chime at u ~ 0.90
                            val arrivalChime = sampleHallChime(t - TRACK_DURATION_SEC * 0.89, 587.33, notes = 2)
                            sampleJetRoar(n1, t, 0.25, 0.44, brownNoise, pinkNoise) +
                                flapWhine + touchdown + revAir + arrivalChime
                        }

                        EasterEggSoundOption.BAGGAGE_CLAIM_CAROUSEL -> {
                            // Carousel motor drive + slat clack cycle + heavy suitcase thuds onto belt + claim hall echo
                            val motor = sin(2.0 * PI * 64.0 * t) * 0.11 + brownNoise * 0.16
                            val slatStep = (t * 2.4) % 1.0
                            val slatClack = if (slatStep < 0.06) exp(-slatStep * 50.0) * (pinkNoise * 0.20) else 0.0
                            // Heavy bags dropping onto carousel flaps every ~4.5 seconds
                            val dropCycle = t % 4.5
                            val bagDrop = if (dropCycle < 0.28) {
                                exp(-dropCycle * 16.0) * (brownNoise * 0.55 + sin(2.0 * PI * 74.0 * dropCycle) * 0.18)
                            } else 0.0
                            val claimPa = sampleHallChime(t - 8.0, 493.88, notes = 3) +
                                samplePaVoice(t, 9.7, 5.5, 168.0, vhfRadio = false)
                            val cartWheel = exp(-((t - 23.0) / 3.0).pow(2.0)) * pinkNoise * 0.16 *
                                (0.4 + 0.6 * sin(t * 14.0))
                            motor + slatClack + bagDrop + claimPa + cartWheel
                        }

                        EasterEggSoundOption.SECURITY_CHECKPOINT -> {
                            // X-ray roller conveyor + plastic tray slides + walk-through scanner beeps + terminal queue
                            val beltHum = sin(2.0 * PI * 112.0 * t) * 0.07 + brownNoise * 0.12
                            val queueMurmur = pinkNoise * 0.13
                            // Plastic bin slide & clack every 3.4s
                            val binCycle = t % 3.4
                            val binSlide = if (binCycle < 0.7) {
                                exp(-binCycle * 4.5) * (pinkNoise * 0.22 + highNoise * 0.06)
                            } else 0.0
                            // Clean arch scanner pass-through double beep at intervals
                            val archCycle = (t - 1.2) % 4.2
                            val archBeep = if (archCycle in 0.0..0.16) {
                                sin(2.0 * PI * 1865.0 * archCycle) * exp(-archCycle * 22.0) * 0.09
                            } else 0.0
                            val checkpointPa = sampleHallChime(t - 15.0, 587.33, notes = 2) +
                                samplePaVoice(t, 16.2, 4.8, 134.0, vhfRadio = false)
                            beltHum + queueMurmur + binSlide + archBeep + checkpointPa
                        }

                        EasterEggSoundOption.ATC_TOWER_RADIO -> {
                            // Tower observation glass hum + realistic VHF controller/pilot clearances with PTT & squelch
                            val towerAmbience = brownNoise * 0.09 + sin(2.0 * PI * 58.0 * t) * 0.04
                            val tx1 = samplePaVoice(t, 1.4, 3.8, 128.0, vhfRadio = true)
                            val tx2 = samplePaVoice(t, 7.2, 3.4, 174.0, vhfRadio = true)
                            val tx3 = samplePaVoice(t, 13.8, 4.2, 130.0, vhfRadio = true)
                            val tx4 = samplePaVoice(t, 20.6, 3.6, 166.0, vhfRadio = true)
                            val tx5 = samplePaVoice(t, 26.8, 3.8, 126.0, vhfRadio = true)
                            // Crisp FM squelch tail at end of each transmission
                            val squelchEnd = doubleArrayOf(5.2, 10.6, 18.0, 24.2, 30.6).sumOf { endT ->
                                val dtSq = t - endT
                                if (dtSq in 0.0..0.10) white * exp(-dtSq * 26.0) * 0.19 else 0.0
                            }
                            // Faint exterior jet takeoff rumble under tower windows
                            val distantClimb = brownNoise * 0.18 * exp(-((t - 19.0) / 4.5).pow(2.0))
                            towerAmbience + tx1 + tx2 + tx3 + tx4 + tx5 + squelchEnd + distantClimb
                        }

                        EasterEggSoundOption.SKYBRIDGE_BOARDING -> {
                            // Jetbridge ribbed corridor footsteps -> Boeing welcome hi-lo cabin chime -> cabin air packs
                            val bridgeAmbience = brownNoise * 0.12
                            // Walking footsteps across metal jetbridge panels (0..12s)
                            val steps = if (t < 12.5) {
                                val stepPhase = (t * 1.95) % 1.0
                                if (stepPhase < 0.09) exp(-stepPhase * 34.0) * (brownNoise * 0.34 + sin(2.0 * PI * 96.0 * stepPhase) * 0.12) else 0.0
                            } else 0.0
                            // Cabin door greeting chimes at 13.5s, 20.5s, 27.5s
                            val cabinChime1 = sampleHallChime(t - 13.5, 659.25, notes = 2)
                            val cabinChime2 = sampleHallChime(t - 20.5, 587.33, notes = 2)
                            // Cabin air-conditioning pack steady soft airflow from 12s onward
                            val cabinPacks = if (t > 12.0) {
                                val fade = ((t - 12.0) / 2.5).coerceIn(0.0, 1.0)
                                (pinkNoise * 0.17 + brownNoise * 0.12) * fade
                            } else 0.0
                            // Purser cabin announcement around 22s
                            val cabinPa = samplePaVoice(t, 22.0, 6.2, 174.0, vhfRadio = false)
                            bridgeAmbience + steps + cabinChime1 + cabinChime2 + cabinPacks + cabinPa
                        }

                        EasterEggSoundOption.TAXIWAY_APRON_GROUND -> {
                            // Deep diesel pushback tug + hydraulic park brake hiss + right & left turbofan engine start!
                            val tugIdle = (sin(2.0 * PI * 36.0 * t) * 0.15 + sin(2.0 * PI * 72.0 * t) * 0.08 + brownNoise * 0.16) *
                                (1.0 - (u - 0.72).coerceAtLeast(0.0) * 3.0).coerceIn(0.2, 1.0)
                            // Right engine (#2) spooling up from silence (4..16s) + Left engine (#1) (16..28s)
                            val eng2N1 = ((t - 4.0) / 14.0).coerceIn(0.0, 0.25)
                            val eng1N1 = ((t - 16.0) / 14.0).coerceIn(0.0, 0.25)
                            val startWhistle = sampleJetRoar(eng2N1 + eng1N1, t, 0.24, 0.28, brownNoise, pinkNoise)
                            // Pneumatic brake release hiss at t = 3.2s and 29.0s
                            val brakeHiss = listOf(3.2, 29.0).sumOf { bt ->
                                val dtB = t - bt
                                if (dtB in 0.0..0.7) pinkNoise * exp(-dtB * 4.5) * 0.26 else 0.0
                            }
                            tugIdle + startWhistle + brakeHiss
                        }

                        EasterEggSoundOption.LOUNGE_PA_CAFE -> {
                            // Relaxed departure lounge: gentle espresso steam wand, soft cups, hushed PA gate bells
                            val loungeBed = brownNoise * 0.08 + pinkNoise * 0.07
                            // Espresso milk steam hiss (t 4.5..9.0s and 21..25s)
                            val steam1 = exp(-((t - 6.8) / 1.6).pow(2.0))
                            val steam2 = exp(-((t - 23.0) / 1.4).pow(2.0))
                            val espressoSteam = (pinkNoise * 0.16 + highNoise * 0.04) * (steam1 + steam2)
                            // Ceramic saucer/cup clink
                            val cupClink = listOf(11.4, 26.5).sumOf { ct ->
                                val dtC = t - ct
                                if (dtC in 0.0..0.35) {
                                    (sin(2.0 * PI * 2420.0 * dtC) + sin(2.0 * PI * 3680.0 * dtC) * 0.5) *
                                        exp(-dtC * 24.0) * 0.07
                                } else 0.0
                            }
                            val gentlePa = sampleHallChime(t - 13.0, 523.25, notes = 3) +
                                samplePaVoice(t, 14.5, 4.8, 170.0, vhfRadio = false) * 0.65
                            loungeBed + espressoSteam + cupClink + gentlePa
                        }

                        EasterEggSoundOption.CUSTOMS_PASSPORT_HALL -> {
                            // Marble arrivals hall echo, automated e-gate glass slides + optical passport beep + suitcases
                            val marbleBed = brownNoise * 0.11 + pinkNoise * 0.09
                            // E-gate pneumatic sliding paddles & beep every 4.8s
                            val gateCycle = t % 4.8
                            val opticalBeep = if (gateCycle in 0.6..0.76) {
                                sin(2.0 * PI * 1960.0 * (gateCycle - 0.6)) * exp(-(gateCycle - 0.6) * 20.0) * 0.10
                            } else 0.0
                            val glassSwish = if (gateCycle in 0.85..1.65) {
                                pinkNoise * sin(PI * ((gateCycle - 0.85) / 0.80)) * 0.16
                            } else 0.0
                            val arrivalsPa = sampleHallChime(t - 10.5, 587.33, notes = 4) +
                                samplePaVoice(t, 12.2, 5.5, 130.0, vhfRadio = false)
                            marbleBed + opticalBeep + glassSwish + arrivalsPa
                        }

                        EasterEggSoundOption.RUNWAY_ALL_TRAFFIC -> {
                            // Spotter deck outside terminal: first 16s = heavy jet landing + reverse thrust;
                            // next 18s = heavy widebody takeoff & full climb roar!
                            if (t < 16.5) {
                                val lu = (t / 16.5).coerceIn(0.0, 1.0)
                                val n1 = when {
                                    lu < 0.35 -> 0.50 - lu * 0.4
                                    lu < 0.78 -> 0.32 + sin(PI * ((lu - 0.35) / 0.43)) * 0.60
                                    else -> 0.25
                                }
                                val chirp = if (lu in 0.34..0.38) {
                                    val tt = (lu - 0.34) / 0.04
                                    sin(2.0 * PI * (1820.0 - tt * 600.0) * t) * exp(-tt * 8.0) * 0.22 +
                                        brownNoise * exp(-tt * 6.0) * 0.45
                                } else 0.0
                                sampleJetRoar(n1, t, 0.28, 0.48, brownNoise, pinkNoise) + chirp
                            } else {
                                val tu = ((t - 16.5) / 17.5).coerceIn(0.0, 1.0)
                                val n1 = (0.30 + tu * 0.72).coerceIn(0.0, 0.98)
                                sampleJetRoar(n1, t, 0.38, 0.58, brownNoise, pinkNoise)
                            }
                        }

                        EasterEggSoundOption.NIGHT_RED_EYE_TERMINAL -> {
                            // Serene midnight empty terminal HVAC drone, solo unhurried echoing footsteps, final call gong & distant jet
                            val nightHvac = brownNoise * 0.11 + sin(2.0 * PI * 54.0 * t) * 0.05
                            val soloStepCycle = (t - 1.0) % 0.74
                            val soloSteps = if (t < 18.0 && soloStepCycle in 0.0..0.07) {
                                exp(-soloStepCycle * 42.0) * (brownNoise * 0.26 + sin(2.0 * PI * 120.0 * soloStepCycle) * 0.09)
                            } else 0.0
                            val finalCall = sampleHallChime(t - 9.0, 440.0, notes = 4) +
                                samplePaVoice(t, 11.0, 6.2, 162.0, vhfRadio = false)
                            val midnightJet = brownNoise * 0.24 * exp(-((t - 25.0) / 4.2).pow(2.0))
                            nightHvac + soloSteps + finalCall + midnightJet
                        }

                        EasterEggSoundOption.SILENT -> 0.0
                    }

                    // Vaulted international terminal acoustic hall reverb blend (warm & natural)
                    val reverbMix = when (curOption) {
                        EasterEggSoundOption.TERMINAL_BOARDING_PA,
                        EasterEggSoundOption.AIRPORT_CONCOURSE,
                        EasterEggSoundOption.BAGGAGE_CLAIM_CAROUSEL,
                        EasterEggSoundOption.CUSTOMS_PASSPORT_HALL,
                        EasterEggSoundOption.NIGHT_RED_EYE_TERMINAL -> 0.34
                        EasterEggSoundOption.SKYBRIDGE_BOARDING,
                        EasterEggSoundOption.SECURITY_CHECKPOINT,
                        EasterEggSoundOption.LOUNGE_PA_CAFE -> 0.24
                        else -> 0.10
                    }
                    val tap1 = hallBuf1[hallIdx1]
                    val tap2 = hallBuf2[hallIdx2]
                    val reverbSum = tap1 * 0.56 + tap2 * 0.44
                    hallBuf1[hallIdx1] = (rawDry * 0.7 + tap2 * 0.24).coerceIn(-1.5, 1.5)
                    hallBuf2[hallIdx2] = (rawDry * 0.5 + tap1 * 0.22).coerceIn(-1.5, 1.5)
                    hallIdx1 = (hallIdx1 + 1) % hallBuf1.size
                    hallIdx2 = (hallIdx2 + 1) % hallBuf2.size

                    // Two-pole gentle lowpass warmth for anti-aliasing
                    formantLp1 = formantLp1 * 0.58 + (rawDry + reverbSum * reverbMix) * 0.42
                    formantLp2 = formantLp2 * 0.52 + formantLp1 * 0.48
                    mix += formantLp2

                    trackElapsedSec += dt * speed.coerceIn(0.5, 3.0)
                    currentElapsedSec = trackElapsedSec % TRACK_DURATION_SEC
                }

                // Mix active milestone transition cues
                val iterator = activeVoices.iterator()
                while (iterator.hasNext()) {
                    val v = iterator.next()
                    mix += renderTransitionCue(v)
                    v.elapsedSec += dt
                    if (v.elapsedSec >= v.durationSec) {
                        iterator.remove()
                    }
                }

                val finalGain = if (muted) 0.0 else (curVolume * 0.85)
                val shaped = tanh(mix * finalGain * 1.15)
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
        pendingSfxQueue.clear()
        audioThread = null
    }
}
