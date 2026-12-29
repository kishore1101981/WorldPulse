package com.example.ui.components

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.update.ProgressSyncedVideoController
import kotlinx.coroutines.delay
import kotlin.math.abs

enum class UpgradeFlightPhase(
    val shortTitle: String,
    val detailCaption: String
) {
    TAKEOFF("TAKEOFF 0–30%", "Takeoff roll & climb out"),
    LANDING("LANDING 30–65%", "Final approach & runway touchdown"),
    GATE("GATE 65–100%", "Taxiing to terminal gate & verification"),
    LANDED("LANDED · 100%", "Arrived at gate & ready to install")
}

/**
 * Computes the active flight phase directly from the 4K takeoff/landing/gate video progress (0f..1f).
 */
fun resolveUpgradeFlightPhase(progress: Float): UpgradeFlightPhase {
    val p = progress.coerceIn(0f, 1f)
    return when {
        p >= 0.995f -> UpgradeFlightPhase.LANDED
        p < 0.30f -> UpgradeFlightPhase.TAKEOFF
        p < 0.65f -> UpgradeFlightPhase.LANDING
        else -> UpgradeFlightPhase.GATE
    }
}

/**
 * Full-screen Media3 [ExoPlayer] + [PlayerView] background video layer playing the bundled
 * `res/raw/update_cinema_video.mp4` behind the Automatic Update screen UI.
 *
 * Sync & dynamic speed control via [ProgressSyncedVideoController]:
 * - When [isAdaptiveDownloadSync] is `true`, [ProgressSyncedVideoController] continuously aligns
 *   video playback to real download % (slowing 0.2x–0.9x if ahead, pausing if stalled >600ms,
 *   accelerating 1.05x–2.5x to catch up, and muting audio whenever speed != 1.0x).
 * - When [syncToExternalProgress] is `true` (settled states: Ready 0%, Permission 96%,
 *   Landed 100%), playback pauses cleanly on the exact frame matching [targetProgress].
 * - When both are `false` (ReleasePreview / Flight Demo), playback runs smoothly at 1.0x and
 *   reports `currentPosition / duration` via [onPlaybackProgressChanged] so the ring stays locked.
 */
@OptIn(UnstableApi::class)
@Composable
fun UpdateBackgroundVideoLayer(
    targetProgress: Float,
    syncToExternalProgress: Boolean,
    isAdaptiveDownloadSync: Boolean = false,
    targetSpeedMultiplier: Float = 1.0f,
    isPaused: Boolean,
    isMuted: Boolean,
    loopPlayback: Boolean,
    videoAlpha: Float,
    scrimColor: Color,
    isLightBackground: Boolean,
    restartSignal: Int = 0,
    onPlaybackProgressChanged: (Float) -> Unit,
    onSyncStateChanged: (speed: Float, isPausedForStall: Boolean) -> Unit = { _, _ -> },
    onPlaybackCompleted: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val clampedTarget = targetProgress.coerceIn(0f, 1f)
    val clampedSpeed = targetSpeedMultiplier.coerceIn(0.2f, 3.0f)

    val currentTargetProgress by rememberUpdatedState(clampedTarget)
    val currentSyncExternal by rememberUpdatedState(syncToExternalProgress)
    val currentAdaptiveDownload by rememberUpdatedState(isAdaptiveDownloadSync)
    val currentIsPaused by rememberUpdatedState(isPaused)
    val currentIsMuted by rememberUpdatedState(isMuted)
    val currentLoopPlayback by rememberUpdatedState(loopPlayback)
    val currentOnProgress by rememberUpdatedState(onPlaybackProgressChanged)
    val currentOnSyncState by rememberUpdatedState(onSyncStateChanged)
    val currentOnCompleted by rememberUpdatedState(onPlaybackCompleted)

    var videoDurationMs by remember { mutableLongStateOf(0L) }
    var isPlayerReady by remember { mutableStateOf(false) }
    var lastSeekTargetMs by remember { mutableLongStateOf(-1L) }

    val videoUri = remember(context.packageName) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.update_cinema_video}")
    }

    val exoPlayer = remember(context, videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            repeatMode = Player.REPEAT_MODE_OFF
            prepare()
        }
    }

    val syncController = remember(exoPlayer) {
        ProgressSyncedVideoController(
            player = exoPlayer,
            getDownloadProgress = { currentTargetProgress * 100f },
            isAudioMuted = { currentIsMuted },
            onSyncStateChanged = { speed, stalled ->
                currentOnSyncState(speed, stalled)
            },
            onSyncComplete = {
                currentOnProgress(1f)
                currentOnCompleted?.invoke()
            }
        )
    }

    // Listen for player readiness & natural end in Flight Demo / Preview mode
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        val dur = exoPlayer.duration
                        if (dur > 0L) {
                            videoDurationMs = dur
                        }
                        isPlayerReady = true
                    }
                    Player.STATE_ENDED -> {
                        if (!currentSyncExternal && !currentAdaptiveDownload && !currentLoopPlayback) {
                            currentOnProgress(1f)
                            currentOnCompleted?.invoke()
                        }
                    }
                    else -> Unit
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Keep ExoPlayer repeatMode synchronized
    LaunchedEffect(exoPlayer, loopPlayback, isAdaptiveDownloadSync, syncToExternalProgress) {
        exoPlayer.repeatMode = if (!isAdaptiveDownloadSync && !syncToExternalProgress && loopPlayback) {
            Player.REPEAT_MODE_ALL
        } else {
            Player.REPEAT_MODE_OFF
        }
    }

    // Manage volume in non-adaptive modes (adaptive mode muting is handled pitch-safely inside syncController)
    LaunchedEffect(exoPlayer, isMuted, syncToExternalProgress, isAdaptiveDownloadSync) {
        if (!isAdaptiveDownloadSync) {
            exoPlayer.volume = if (isMuted || syncToExternalProgress) 0f else 1f
        }
    }

    // 1. Adaptive real-download sync mode driven by Media3 ProgressSyncedVideoController
    LaunchedEffect(syncController, isPlayerReady, isAdaptiveDownloadSync) {
        if (isPlayerReady && isAdaptiveDownloadSync) {
            val dur = exoPlayer.duration.takeIf { it > 0L } ?: videoDurationMs
            if (dur > 0L && abs(exoPlayer.currentPosition - computeSeekFrameMs(currentTargetProgress, dur)) > 1500L) {
                exoPlayer.seekTo(computeSeekFrameMs(currentTargetProgress, dur))
            }
            syncController.start()
        } else {
            syncController.stop()
        }
    }

    // 2. External-progress static frame hold mode (Ready 0%, Permission 96%, Landed 100%)
    LaunchedEffect(exoPlayer, isPlayerReady, syncToExternalProgress, isAdaptiveDownloadSync, clampedTarget, videoDurationMs) {
        if (!isPlayerReady || !syncToExternalProgress || isAdaptiveDownloadSync) return@LaunchedEffect
        val duration = videoDurationMs.takeIf { it > 0L } ?: exoPlayer.duration.takeIf { it > 0L } ?: return@LaunchedEffect
        syncController.stop()
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
        val desiredMs = computeSeekFrameMs(clampedTarget, duration)
        val isEdge = clampedTarget <= 0.005f || clampedTarget >= 0.995f
        if (lastSeekTargetMs < 0L || abs(desiredMs - lastSeekTargetMs) >= 80L || (isEdge && desiredMs != lastSeekTargetMs)) {
            lastSeekTargetMs = desiredMs
            exoPlayer.seekTo(desiredMs)
        }
    }

    // 3. Normal preview mode (ReleasePreview loop or Flight Demo once) + live % reporting
    LaunchedEffect(exoPlayer, isPlayerReady, syncToExternalProgress, isAdaptiveDownloadSync, isPaused, loopPlayback) {
        if (!isPlayerReady || syncToExternalProgress || isAdaptiveDownloadSync) return@LaunchedEffect
        syncController.stop()
        lastSeekTargetMs = -1L
        exoPlayer.playbackParameters = PlaybackParameters(1.0f, 1.0f)
        if (isPaused) {
            exoPlayer.pause()
        } else {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        }

        while (!currentSyncExternal && !currentAdaptiveDownload && isPlayerReady) {
            val dur = videoDurationMs.takeIf { it > 0L } ?: exoPlayer.duration.takeIf { it > 0L } ?: 0L
            if (dur > 0L) {
                val pos = exoPlayer.currentPosition.coerceIn(0L, dur)
                val fraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                currentOnProgress(fraction)
            }
            delay(40L)
        }
    }

    // Restart from 0% when user taps Replay or starts Flight Demo
    LaunchedEffect(restartSignal) {
        if (restartSignal <= 0) return@LaunchedEffect
        lastSeekTargetMs = 0L
        exoPlayer.seekTo(0L)
        if (!currentSyncExternal && !currentAdaptiveDownload) {
            currentOnProgress(0f)
            exoPlayer.playbackParameters = PlaybackParameters(1.0f, 1.0f)
            if (!currentIsPaused) {
                exoPlayer.playWhenReady = true
                exoPlayer.play()
            }
        }
    }

    // Pause cleanly on background and resume on foreground
    DisposableEffect(lifecycleOwner, exoPlayer, syncController, isPlayerReady) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    syncController.stop()
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!isPlayerReady) return@LifecycleEventObserver
                    when {
                        currentAdaptiveDownload -> syncController.start()
                        !currentSyncExternal && !currentIsPaused -> {
                            exoPlayer.playbackParameters = PlaybackParameters(1.0f, 1.0f)
                            exoPlayer.play()
                        }
                        currentSyncExternal && videoDurationMs > 0L -> {
                            exoPlayer.seekTo(computeSeekFrameMs(currentTargetProgress, videoDurationMs))
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Release ExoPlayer cleanly when leaving the Automatic Update screen
    DisposableEffect(exoPlayer, syncController) {
        onDispose {
            syncController.stop()
            runCatching { exoPlayer.release() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("upgrade_flight_background_video")
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .alpha(videoAlpha.coerceIn(0f, 1f))
                .testTag("update_cinema_video_view"),
            factory = { viewCtx ->
                PlayerView(viewCtx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    setKeepContentOnPlayerReset(true)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    player = exoPlayer
                }
            },
            update = { playerView ->
                if (playerView.player !== exoPlayer) {
                    playerView.player = exoPlayer
                }
            }
        )

        // Smooth translucent theme-tinted scrim keeping foreground text crisp while video shines through
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to scrimColor.copy(alpha = if (isLightBackground) 0.72f else 0.62f),
                            0.28f to scrimColor.copy(alpha = if (isLightBackground) 0.36f else 0.24f),
                            0.55f to scrimColor.copy(alpha = if (isLightBackground) 0.30f else 0.20f),
                            0.82f to scrimColor.copy(alpha = if (isLightBackground) 0.56f else 0.46f),
                            1.0f to scrimColor.copy(alpha = if (isLightBackground) 0.80f else 0.72f)
                        )
                    )
                )
        )
    }
}

private fun computeSeekFrameMs(progress: Float, durationMs: Long): Long {
    if (durationMs <= 0L) return 0L
    val clamped = progress.coerceIn(0f, 1f)
    val maxFrameMs = (durationMs - 250L).coerceAtLeast(0L)
    return if (clamped >= 0.995f) {
        maxFrameMs
    } else {
        (clamped * maxFrameMs).toLong().coerceIn(0L, maxFrameMs)
    }
}
