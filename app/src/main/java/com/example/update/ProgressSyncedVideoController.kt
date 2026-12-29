package com.example.update

import android.os.Handler
import android.os.Looper
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlin.math.abs

/**
 * Synchronizes a Media3 [ExoPlayer] instance strictly to live 0f..100f download progress:
 * - Computes `targetPosMs = (progress / 100f) * duration` every 100ms
 * - Slows playback smoothly (`0.2x..0.9x`) when ahead of download, or pauses if stalled (`diffMs < -600L`)
 * - Accelerates playback smoothly (`1.05x..2.5x`) when download speeds ahead
 * - Mutes audio automatically whenever speed deviates from `1.0x` to prevent pitch distortion
 * - Completes smoothly at 100% and triggers [onSyncComplete]
 */
class ProgressSyncedVideoController(
    private val player: ExoPlayer,
    private val getDownloadProgress: () -> Float,
    private val isAudioMuted: () -> Boolean = { false },
    private val onSyncStateChanged: (speed: Float, isPausedForStall: Boolean) -> Unit = { _, _ -> },
    private val onSyncComplete: () -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private var isSyncing = false
    private var completedDispatched = false

    private val syncRunnable = object : Runnable {
        override fun run() {
            if (!isSyncing) return

            val duration = player.duration
            val progress = getDownloadProgress().coerceIn(0f, 100f)

            if (duration > 0L) {
                val targetPosMs = (progress / 100f) * duration
                val currentPosMs = player.currentPosition
                val diffMs = targetPosMs - currentPosMs

                when {
                    // Download finished — let video catch up smoothly to the final frame and finish
                    progress >= 100f -> {
                        if (abs(diffMs) < 150L || player.playbackState == Player.STATE_ENDED) {
                            applyPlaybackRate(speed = 1.0f, forceMute = isAudioMuted())
                            if (!completedDispatched) {
                                completedDispatched = true
                                stop()
                                onSyncComplete()
                            }
                            return
                        }
                        val catchUpSpeed = (1.0f + (diffMs / 1000f)).coerceIn(1.0f, 3.0f)
                        applyPlaybackRate(
                            speed = catchUpSpeed,
                            forceMute = isAudioMuted() || abs(catchUpSpeed - 1.0f) > 0.04f
                        )
                        if (!player.isPlaying) player.play()
                        onSyncStateChanged(catchUpSpeed, false)
                    }

                    // Download stalled or video significantly ahead — pause cleanly until download catches up
                    diffMs < -600L -> {
                        if (player.isPlaying) player.pause()
                        onSyncStateChanged(0f, true)
                    }

                    // Video is slightly ahead — stretch/slow playback smoothly (0.2x..0.9x)
                    diffMs < -100L -> {
                        val slowSpeed = (1.0f + (diffMs / 1000f)).coerceIn(0.2f, 0.9f)
                        applyPlaybackRate(speed = slowSpeed, forceMute = true)
                        if (!player.isPlaying) player.play()
                        onSyncStateChanged(slowSpeed, false)
                    }

                    // Video is behind — shrink/accelerate playback smoothly (1.05x..2.5x)
                    diffMs > 200L -> {
                        val fastSpeed = (1.0f + (diffMs / 1200f)).coerceIn(1.05f, 2.5f)
                        applyPlaybackRate(speed = fastSpeed, forceMute = true)
                        if (!player.isPlaying) player.play()
                        onSyncStateChanged(fastSpeed, false)
                    }

                    // Tightly in sync — play at native 1.0x speed
                    else -> {
                        applyPlaybackRate(speed = 1.0f, forceMute = isAudioMuted())
                        if (!player.isPlaying) player.play()
                        onSyncStateChanged(1.0f, false)
                    }
                }
            }

            // Re-evaluate every 100ms for smooth speed transitions
            handler.postDelayed(this, 100L)
        }
    }

    private fun applyPlaybackRate(speed: Float, forceMute: Boolean) {
        val currentParams = player.playbackParameters
        if (abs(currentParams.speed - speed) > 0.02f || abs(currentParams.pitch - 1.0f) > 0.01f) {
            player.playbackParameters = PlaybackParameters(speed, 1.0f)
        }
        val targetVolume = if (forceMute) 0f else 1f
        if (abs(player.volume - targetVolume) > 0.01f) {
            player.volume = targetVolume
        }
    }

    fun start() {
        completedDispatched = false
        isSyncing = true
        player.playWhenReady = true
        handler.removeCallbacks(syncRunnable)
        handler.post(syncRunnable)
    }

    fun stop() {
        isSyncing = false
        handler.removeCallbacks(syncRunnable)
    }
}
