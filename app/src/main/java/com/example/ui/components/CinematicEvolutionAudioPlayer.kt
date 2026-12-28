package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.update.EasterEggSoundOption
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Real-time 44.1 kHz polyphonic ringtone synthesizer for WorldPulse's Version Evolution
 * Easter Egg and Developer Options preview.
 *
 * Defaults to [EasterEggSoundOption.SILENT] (sound muted unless selected).
 * Offers 13 iconic smartphone brand signature ringtones (34-second musical phrases):
 * Nokia, Apple, Sony, Moto, Samsung, Oppo, Realme, Xiaomi, Vivo, iQOO, Huawei, RedMagic,
 * and OnePlus & Pixel.
 */
class CinematicEvolutionAudioPlayer(
    initialSoundOption: EasterEggSoundOption = EasterEggSoundOption.SILENT
) {

    companion object {
        private const val SAMPLE_RATE = 44_100
        const val TRACK_DURATION_SEC = 34.0

        private const val TIMBRE_BELL = 0
        private const val TIMBRE_MARIMBA = 1
        private const val TIMBRE_HARP = 2
        private const val TIMBRE_SYNTH = 3
        private const val TIMBRE_PIANO = 4
        private const val TIMBRE_KALIMBA = 5
    }

    private data class RingtoneNote(
        val startBeat: Double,
        val durBeats: Double,
        val freqHz: Double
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
    private var volume: Float = 0.85f

    @Volatile
    private var visualSpeed: Double = 1.0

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
            name = "WorldPulse-RingtoneAudio"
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

    fun playMilestoneTransition(stepIndex: Int, inFinale: Boolean) {
        if (isReleased.get() || isMuted.get() || isPaused.get()) return
        val currentOption = soundOption
        if (currentOption == EasterEggSoundOption.SILENT) return
        val dur = if (inFinale) 0.55 else 0.30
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
                    durationSec = 0.42
                )
            )
        }
    }

    private fun renderTransitionCue(voice: ActiveSfxVoice): Double {
        if (voice.option == EasterEggSoundOption.SILENT) return 0.0
        val t = voice.elapsedSec
        val p = (t / voice.durationSec).coerceIn(0.0, 1.0)
        val env = sin(PI * p).pow(1.2)
        val f = when (voice.option) {
            EasterEggSoundOption.NOKIA_TUNE -> 1318.51
            EasterEggSoundOption.APPLE_MARIMBA -> 783.99
            EasterEggSoundOption.SAMSUNG_HORIZON -> 880.0
            EasterEggSoundOption.MOTO_HELLO -> 1046.5
            EasterEggSoundOption.IQOO_MONSTER,
            EasterEggSoundOption.RED_MAGIC_CYBER -> 1174.66
            else -> if (voice.isFinale) 1046.5 else 880.0
        }
        return (sin(2.0 * PI * f * t) * 0.72 + sin(2.0 * PI * f * 2.0 * t) * 0.22) *
            exp(-t * 10.0) * 0.11 * env
    }

    private fun sampleTone(timbre: Int, freq: Double, ageSec: Double, durSec: Double): Double {
        if (ageSec < 0.0 || ageSec > durSec + 0.6) return 0.0
        val attack = 1.0 - exp(-ageSec * 320.0)
        return when (timbre) {
            TIMBRE_MARIMBA -> {
                val env = attack * exp(-ageSec * 7.5)
                (sin(2.0 * PI * freq * ageSec) * 0.78 +
                    sin(2.0 * PI * freq * 3.98 * ageSec) * 0.18 * exp(-ageSec * 22.0) +
                    sin(2.0 * PI * freq * 2.0 * ageSec) * 0.10) * env
            }
            TIMBRE_HARP -> {
                val env = attack * exp(-ageSec * 3.8)
                (sin(2.0 * PI * freq * ageSec) * 0.68 +
                    sin(2.0 * PI * freq * 2.0 * ageSec) * 0.24 +
                    sin(2.0 * PI * freq * 3.0 * ageSec) * 0.12 * exp(-ageSec * 9.0)) * env
            }
            TIMBRE_SYNTH -> {
                val sustain = if (ageSec < durSec) 1.0 else exp(-(ageSec - durSec) * 14.0)
                val env = attack * sustain * (0.45 + 0.55 * exp(-ageSec * 4.5))
                val sawApprox = sin(2.0 * PI * freq * ageSec) * 0.60 +
                    sin(2.0 * PI * freq * 2.0 * ageSec) * 0.30 +
                    sin(2.0 * PI * freq * 3.0 * ageSec) * 0.18 +
                    sin(2.0 * PI * freq * 4.0 * ageSec) * 0.10
                tanh(sawApprox * 1.35) * env * 0.75
            }
            TIMBRE_PIANO -> {
                val sustain = if (ageSec < durSec) 1.0 else exp(-(ageSec - durSec) * 8.5)
                val env = attack * sustain * exp(-ageSec * 2.4)
                (sin(2.0 * PI * freq * ageSec) * 0.66 +
                    sin(2.0 * PI * freq * 2.0 * ageSec) * 0.25 +
                    sin(2.0 * PI * freq * 3.0 * ageSec) * 0.10 +
                    sin(2.0 * PI * freq * 4.0 * ageSec) * 0.05) * env
            }
            TIMBRE_KALIMBA -> {
                val env = attack * exp(-ageSec * 5.6)
                (sin(2.0 * PI * freq * ageSec) * 0.74 +
                    sin(2.0 * PI * freq * 2.92 * ageSec) * 0.18 * exp(-ageSec * 16.0) +
                    sin(2.0 * PI * freq * 2.0 * ageSec) * 0.12) * env
            }
            else -> { // TIMBRE_BELL
                val env = attack * exp(-ageSec * 4.8)
                (sin(2.0 * PI * freq * ageSec) * 0.65 +
                    sin(2.0 * PI * freq * 2.0 * ageSec) * 0.26 +
                    sin(2.0 * PI * freq * 3.01 * ageSec) * 0.12 * exp(-ageSec * 10.0)) * env
            }
        }
    }

    private fun renderPhrase(
        t: Double,
        loopBeats: Double,
        beatSec: Double,
        notes: List<RingtoneNote>,
        timbre: Int,
        padRootHz: Double = 0.0,
        subBassPulse: Boolean = false
    ): Double {
        val totalBeats = t / beatSec
        val loopBeat = totalBeats % loopBeats
        var sum = 0.0
        for (n in notes) {
            val ageBeats = if (loopBeat >= n.startBeat) {
                loopBeat - n.startBeat
            } else {
                loopBeat + (loopBeats - n.startBeat)
            }
            val ageSec = ageBeats * beatSec
            val durSec = n.durBeats * beatSec
            if (ageSec <= durSec + 0.55) {
                sum += sampleTone(timbre, n.freqHz, ageSec, durSec) * 0.36
            }
        }
        if (padRootHz > 0.0) {
            val fifthHz = padRootHz * 1.4983
            val padSwell = 0.65 + 0.35 * sin(2.0 * PI * (t / 6.0))
            sum += (sin(2.0 * PI * padRootHz * t) * 0.11 +
                sin(2.0 * PI * fifthHz * t) * 0.07) * padSwell
        }
        if (subBassPulse) {
            val beatFrac = totalBeats % 1.0
            val bassEnv = exp(-beatFrac * 5.2)
            val bassHz = if (loopBeat < loopBeats * 0.5) 82.41 else 98.00
            sum += sin(2.0 * PI * bassHz * t) * bassEnv * 0.22
        }
        return sum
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

        // Authentic ringtone motifs across 13 iconic phone brands
        val nokiaNotes = listOf(
            RingtoneNote(0.0, 0.5, 1318.51), // E6
            RingtoneNote(0.5, 0.5, 1174.66), // D6
            RingtoneNote(1.0, 1.0, 739.99),  // F#5
            RingtoneNote(2.0, 1.0, 830.61),  // G#5
            RingtoneNote(3.0, 0.5, 1108.73), // C#6
            RingtoneNote(3.5, 0.5, 987.77),  // B5
            RingtoneNote(4.0, 1.0, 587.33),  // D5
            RingtoneNote(5.0, 1.0, 659.25),  // E5
            RingtoneNote(6.0, 0.5, 987.77),  // B5
            RingtoneNote(6.5, 0.5, 880.00),  // A5
            RingtoneNote(7.0, 1.0, 554.37),  // C#5
            RingtoneNote(8.0, 1.0, 659.25),  // E5
            RingtoneNote(9.0, 2.5, 880.00)   // A5
        )
        val appleMarimbaNotes = listOf(
            RingtoneNote(0.0, 0.4, 392.00), // G4
            RingtoneNote(0.4, 0.4, 466.16), // A#4
            RingtoneNote(0.8, 0.4, 587.33), // D5
            RingtoneNote(1.2, 0.6, 783.99), // G5
            RingtoneNote(2.0, 0.4, 349.23), // F4
            RingtoneNote(2.4, 0.4, 440.00), // A4
            RingtoneNote(2.8, 0.4, 523.25), // C5
            RingtoneNote(3.2, 0.6, 698.46), // F5
            RingtoneNote(4.0, 0.4, 392.00), // G4
            RingtoneNote(4.4, 0.4, 466.16), // A#4
            RingtoneNote(4.8, 0.4, 622.25), // D#5
            RingtoneNote(5.2, 0.6, 783.99), // G5
            RingtoneNote(6.0, 0.4, 523.25), // C5
            RingtoneNote(6.4, 0.4, 659.25), // E5
            RingtoneNote(6.8, 0.8, 783.99)  // G5
        )
        val sonyXperiaNotes = listOf(
            RingtoneNote(0.0, 0.8, 587.33), // D5
            RingtoneNote(0.6, 0.8, 739.99), // F#5
            RingtoneNote(1.2, 0.8, 880.00), // A5
            RingtoneNote(1.8, 1.2, 1174.66),// D6
            RingtoneNote(3.0, 0.8, 987.77), // B5
            RingtoneNote(3.6, 0.8, 880.00), // A5
            RingtoneNote(4.2, 1.2, 739.99), // F#5
            RingtoneNote(5.4, 0.6, 659.25), // E5
            RingtoneNote(6.0, 1.8, 587.33)  // D5
        )
        val motoHelloNotes = listOf(
            RingtoneNote(0.0, 0.5, 523.25), // C5
            RingtoneNote(0.45, 0.5, 659.25),// E5
            RingtoneNote(0.90, 0.5, 783.99),// G5
            RingtoneNote(1.35, 1.5, 1046.50),// C6
            RingtoneNote(3.2, 0.4, 783.99),
            RingtoneNote(3.6, 0.4, 880.00),
            RingtoneNote(4.0, 1.2, 1046.50),
            RingtoneNote(5.8, 0.5, 659.25),
            RingtoneNote(6.3, 1.4, 783.99)
        )
        val samsungHorizonNotes = listOf(
            RingtoneNote(0.0, 0.7, 523.25), // C5
            RingtoneNote(0.7, 0.7, 587.33), // D5
            RingtoneNote(1.4, 1.1, 783.99), // G5
            RingtoneNote(2.5, 0.7, 698.46), // F5
            RingtoneNote(3.2, 0.7, 587.33), // D5
            RingtoneNote(3.9, 1.6, 783.99), // G5
            RingtoneNote(5.8, 0.7, 622.25), // Eb5
            RingtoneNote(6.5, 0.7, 698.46), // F5
            RingtoneNote(7.2, 1.8, 932.33)  // Bb5
        )
        val oppoSerenityNotes = listOf(
            RingtoneNote(0.0, 0.6, 659.25),
            RingtoneNote(0.7, 0.6, 783.99),
            RingtoneNote(1.4, 0.8, 987.77),
            RingtoneNote(2.4, 1.2, 1318.51),
            RingtoneNote(4.0, 0.7, 1174.66),
            RingtoneNote(4.8, 0.7, 987.77),
            RingtoneNote(5.6, 1.6, 783.99)
        )
        val realmeSparkNotes = listOf(
            RingtoneNote(0.0, 0.4, 587.33),
            RingtoneNote(0.4, 0.4, 739.99),
            RingtoneNote(0.8, 0.4, 880.00),
            RingtoneNote(1.2, 0.7, 1108.73),
            RingtoneNote(2.2, 0.4, 880.00),
            RingtoneNote(2.6, 0.4, 987.77),
            RingtoneNote(3.0, 0.9, 1174.66),
            RingtoneNote(4.4, 0.4, 739.99),
            RingtoneNote(4.8, 1.0, 880.00)
        )
        val xiaomiMiNotes = listOf(
            RingtoneNote(0.0, 0.45, 587.33), // D5
            RingtoneNote(0.45, 0.45, 659.25),// E5
            RingtoneNote(0.90, 0.45, 880.00),// A5
            RingtoneNote(1.35, 0.90, 1174.66),// D6
            RingtoneNote(2.6, 0.45, 987.77), // B5
            RingtoneNote(3.05, 0.45, 880.00),// A5
            RingtoneNote(3.50, 0.90, 659.25),// E5
            RingtoneNote(4.8, 0.45, 739.99), // F#5
            RingtoneNote(5.25, 1.2, 880.00)  // A5
        )
        val vivoAuraNotes = listOf(
            RingtoneNote(0.0, 0.5, 523.25),
            RingtoneNote(0.5, 0.5, 659.25),
            RingtoneNote(1.0, 0.5, 987.77),
            RingtoneNote(1.5, 1.0, 1046.50),
            RingtoneNote(2.8, 0.5, 880.00),
            RingtoneNote(3.3, 0.5, 783.99),
            RingtoneNote(3.8, 1.4, 659.25)
        )
        val iqooMonsterNotes = listOf(
            RingtoneNote(0.0, 0.35, 329.63), // E4
            RingtoneNote(0.35, 0.35, 659.25),// E5
            RingtoneNote(0.7, 0.35, 783.99), // G5
            RingtoneNote(1.05, 0.45, 987.77),// B5
            RingtoneNote(1.6, 0.35, 880.00), // A5
            RingtoneNote(1.95, 0.35, 783.99),// G5
            RingtoneNote(2.3, 0.65, 659.25), // E5
            RingtoneNote(3.2, 0.35, 493.88), // B4
            RingtoneNote(3.55, 0.85, 659.25) // E5
        )
        val huaweiDreamNotes = listOf(
            RingtoneNote(0.0, 0.8, 440.00), // A4
            RingtoneNote(0.8, 0.8, 523.25), // C5
            RingtoneNote(1.6, 0.8, 659.25), // E5
            RingtoneNote(2.4, 1.4, 880.00), // A5
            RingtoneNote(4.0, 0.8, 783.99), // G5
            RingtoneNote(4.8, 0.8, 659.25), // E5
            RingtoneNote(5.6, 1.8, 523.25)  // C5
        )
        val redMagicNotes = listOf(
            RingtoneNote(0.0, 0.3, 440.00),
            RingtoneNote(0.3, 0.3, 523.25),
            RingtoneNote(0.6, 0.3, 659.25),
            RingtoneNote(0.9, 0.3, 880.00),
            RingtoneNote(1.2, 0.6, 1046.50),
            RingtoneNote(2.0, 0.3, 987.77),
            RingtoneNote(2.3, 0.3, 880.00),
            RingtoneNote(2.6, 0.8, 659.25),
            RingtoneNote(3.6, 0.4, 783.99),
            RingtoneNote(4.0, 0.8, 880.00)
        )
        val onePlusPixelNotes = listOf(
            RingtoneNote(0.0, 0.7, 587.33),
            RingtoneNote(0.6, 0.7, 880.00),
            RingtoneNote(1.2, 0.7, 987.77),
            RingtoneNote(2.0, 1.4, 1174.66),
            RingtoneNote(3.8, 0.7, 880.00),
            RingtoneNote(4.6, 1.6, 659.25)
        )

        val chunkFrames = 512
        val pcmBuffer = ShortArray(chunkFrames)
        val dt = 1.0 / SAMPLE_RATE.toDouble()
        val activeVoices = ArrayList<ActiveSfxVoice>(8)

        // Subtle crystal ringtone reverb comb taps
        val hallBuf1 = DoubleArray((SAMPLE_RATE * 0.115).toInt())
        val hallBuf2 = DoubleArray((SAMPLE_RATE * 0.195).toInt())
        var hallIdx1 = 0
        var hallIdx2 = 0
        var lp1 = 0.0
        var trackElapsedSec = 0.0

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
                var mix = 0.0
                if (!paused && curOption != EasterEggSoundOption.SILENT) {
                    val t = trackElapsedSec % TRACK_DURATION_SEC
                    val rawDry = when (curOption) {
                        EasterEggSoundOption.NOKIA_TUNE ->
                            renderPhrase(t, loopBeats = 12.0, beatSec = 0.36, notes = nokiaNotes, timbre = TIMBRE_BELL, padRootHz = 220.0)
                        EasterEggSoundOption.APPLE_MARIMBA ->
                            renderPhrase(t, loopBeats = 8.0, beatSec = 0.40, notes = appleMarimbaNotes, timbre = TIMBRE_MARIMBA, padRootHz = 196.0)
                        EasterEggSoundOption.SONY_XPERIA ->
                            renderPhrase(t, loopBeats = 8.0, beatSec = 0.46, notes = sonyXperiaNotes, timbre = TIMBRE_HARP, padRootHz = 146.83)
                        EasterEggSoundOption.MOTO_HELLO ->
                            renderPhrase(t, loopBeats = 8.0, beatSec = 0.42, notes = motoHelloNotes, timbre = TIMBRE_SYNTH, padRootHz = 130.81)
                        EasterEggSoundOption.SAMSUNG_HORIZON ->
                            renderPhrase(t, loopBeats = 9.5, beatSec = 0.46, notes = samsungHorizonNotes, timbre = TIMBRE_PIANO, padRootHz = 130.81)
                        EasterEggSoundOption.OPPO_SERENITY ->
                            renderPhrase(t, loopBeats = 7.6, beatSec = 0.48, notes = oppoSerenityNotes, timbre = TIMBRE_MARIMBA, padRootHz = 164.81)
                        EasterEggSoundOption.REALME_SPARK ->
                            renderPhrase(t, loopBeats = 6.2, beatSec = 0.38, notes = realmeSparkNotes, timbre = TIMBRE_SYNTH, padRootHz = 146.83)
                        EasterEggSoundOption.XIAOMI_MI ->
                            renderPhrase(t, loopBeats = 6.8, beatSec = 0.42, notes = xiaomiMiNotes, timbre = TIMBRE_BELL, padRootHz = 146.83)
                        EasterEggSoundOption.VIVO_AURA ->
                            renderPhrase(t, loopBeats = 5.6, beatSec = 0.44, notes = vivoAuraNotes, timbre = TIMBRE_KALIMBA, padRootHz = 130.81)
                        EasterEggSoundOption.IQOO_MONSTER ->
                            renderPhrase(t, loopBeats = 4.6, beatSec = 0.36, notes = iqooMonsterNotes, timbre = TIMBRE_SYNTH, subBassPulse = true)
                        EasterEggSoundOption.HUAWEI_DREAM ->
                            renderPhrase(t, loopBeats = 7.6, beatSec = 0.48, notes = huaweiDreamNotes, timbre = TIMBRE_PIANO, padRootHz = 220.0)
                        EasterEggSoundOption.RED_MAGIC_CYBER ->
                            renderPhrase(t, loopBeats = 5.2, beatSec = 0.34, notes = redMagicNotes, timbre = TIMBRE_SYNTH, subBassPulse = true)
                        EasterEggSoundOption.ONEPLUS_PIXEL ->
                            renderPhrase(t, loopBeats = 6.6, beatSec = 0.44, notes = onePlusPixelNotes, timbre = TIMBRE_KALIMBA, padRootHz = 146.83)
                        EasterEggSoundOption.SILENT -> 0.0
                    }

                    val tap1 = hallBuf1[hallIdx1]
                    val tap2 = hallBuf2[hallIdx2]
                    val reverbSum = tap1 * 0.54 + tap2 * 0.46
                    hallBuf1[hallIdx1] = (rawDry * 0.65 + tap2 * 0.22).coerceIn(-1.5, 1.5)
                    hallBuf2[hallIdx2] = (rawDry * 0.45 + tap1 * 0.20).coerceIn(-1.5, 1.5)
                    hallIdx1 = (hallIdx1 + 1) % hallBuf1.size
                    hallIdx2 = (hallIdx2 + 1) % hallBuf2.size

                    lp1 = lp1 * 0.46 + (rawDry + reverbSum * 0.26) * 0.54
                    mix += lp1

                    trackElapsedSec += dt * speed.coerceIn(0.5, 3.0)
                    currentElapsedSec = trackElapsedSec % TRACK_DURATION_SEC
                }

                val iterator = activeVoices.iterator()
                while (iterator.hasNext()) {
                    val v = iterator.next()
                    mix += renderTransitionCue(v)
                    v.elapsedSec += dt
                    if (v.elapsedSec >= v.durationSec) {
                        iterator.remove()
                    }
                }

                val finalGain = if (muted) 0.0 else (curVolume * 0.88)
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
