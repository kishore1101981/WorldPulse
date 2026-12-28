package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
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
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.abs

enum class UpgradeFlightPhase(
    val shortTitle: String,
    val detailCaption: String
) {
    TAKEOFF("TAKEOFF 0–50%", "Takeoff roll, climb & package transfer"),
    LANDING("LANDING 50–100%", "Final approach, runway touchdown & verification"),
    LANDED("LANDED · 100%", "Update arrived & ready at gate")
}

/**
 * Computes the active flight phase directly from upgrade progress (0f..1f).
 */
fun resolveUpgradeFlightPhase(progress: Float): UpgradeFlightPhase {
    val p = progress.coerceIn(0f, 1f)
    return when {
        p >= 0.995f -> UpgradeFlightPhase.LANDED
        p < 0.50f -> UpgradeFlightPhase.TAKEOFF
        else -> UpgradeFlightPhase.LANDING
    }
}

/**
 * Full-screen transparent background video layer playing the bundled
 * `res/raw/update_cinema_video.mp4` (1280×720 H.264/AAC) inside a center-cropped
 * [TextureView] behind the App Update screen UI.
 *
 * Sync modes:
 * - When [syncToExternalProgress] is `true`, free playback is paused and the video frame is
 *   strictly seeked to [targetProgress] (used for real APK download % and settled states).
 * - When [syncToExternalProgress] is `false`, the video plays smoothly (looping when
 *   [loopPlayback] is `true`) and reports its real `currentPosition / duration` via
 *   [onPlaybackProgressChanged] so the UI progress ring stays locked to the video frame.
 */
@Composable
fun UpdateBackgroundVideoLayer(
    targetProgress: Float,
    syncToExternalProgress: Boolean,
    isPaused: Boolean,
    isMuted: Boolean,
    loopPlayback: Boolean,
    videoAlpha: Float,
    scrimColor: Color,
    isLightBackground: Boolean,
    restartSignal: Int = 0,
    onPlaybackProgressChanged: (Float) -> Unit,
    onPlaybackCompleted: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val clampedTarget = targetProgress.coerceIn(0f, 1f)
    val currentTargetProgress by rememberUpdatedState(clampedTarget)
    val currentSyncExternal by rememberUpdatedState(syncToExternalProgress)
    val currentIsPaused by rememberUpdatedState(isPaused)
    val currentIsMuted by rememberUpdatedState(isMuted)
    val currentLoopPlayback by rememberUpdatedState(loopPlayback)
    val currentOnProgress by rememberUpdatedState(onPlaybackProgressChanged)
    val currentOnCompleted by rememberUpdatedState(onPlaybackCompleted)

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isVideoPrepared by remember { mutableStateOf(false) }
    var videoDurationMs by remember { mutableLongStateOf(0L) }
    var lastSeekTargetMs by remember { mutableLongStateOf(-1L) }

    // Ensure looping flag stays aligned with the current mode (ReleasePreview vs single Flight Demo)
    LaunchedEffect(mediaPlayer, isVideoPrepared, loopPlayback) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isVideoPrepared) return@LaunchedEffect
        runCatching { player.isLooping = loopPlayback }
    }

    // Apply mute state; silence during external frame-scrubbing so seeks never burst audio
    LaunchedEffect(mediaPlayer, isVideoPrepared, isMuted, syncToExternalProgress) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isVideoPrepared) return@LaunchedEffect
        val vol = if (isMuted || syncToExternalProgress) 0f else 1f
        runCatching { player.setVolume(vol, vol) }
    }

    // Handle external-progress sync mode (real download %, ready 0%, landed 100%)
    LaunchedEffect(mediaPlayer, isVideoPrepared, syncToExternalProgress, clampedTarget, videoDurationMs) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isVideoPrepared || !syncToExternalProgress) return@LaunchedEffect
        val duration = videoDurationMs.takeIf { it > 0L } ?: return@LaunchedEffect
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
            val desiredMs = computeSeekFrameMs(clampedTarget, duration)
            val isEdge = clampedTarget <= 0.005f || clampedTarget >= 0.995f
            if (lastSeekTargetMs < 0L || abs(desiredMs - lastSeekTargetMs) >= 80L || (isEdge && desiredMs != lastSeekTargetMs)) {
                lastSeekTargetMs = desiredMs
                seekPlayerSafely(player, desiredMs)
            }
        }
    }

    // Handle free-playing mode (ReleasePreview loop or Flight Demo once) + live % reporting
    LaunchedEffect(mediaPlayer, isVideoPrepared, syncToExternalProgress, isPaused, loopPlayback) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isVideoPrepared || syncToExternalProgress) return@LaunchedEffect

        lastSeekTargetMs = -1L
        runCatching {
            if (isPaused) {
                if (player.isPlaying) player.pause()
            } else {
                if (!player.isPlaying) player.start()
            }
        }

        // Poll actual decoded playback position so the progress ring & % never drift from the video
        while (!currentSyncExternal && isVideoPrepared) {
            val dur = videoDurationMs.takeIf { it > 0L } ?: runCatching { player.duration.toLong() }.getOrDefault(0L)
            if (dur > 0L) {
                val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L).coerceIn(0L, dur)
                val fraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                currentOnProgress(fraction)
            }
            delay(40L)
        }
    }

    // Restart from 0% when user taps Replay or starts Flight Demo
    LaunchedEffect(restartSignal) {
        if (restartSignal <= 0) return@LaunchedEffect
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isVideoPrepared) return@LaunchedEffect
        runCatching {
            lastSeekTargetMs = 0L
            seekPlayerSafely(player, 0L)
            if (!currentSyncExternal) {
                currentOnProgress(0f)
                if (!currentIsPaused && !player.isPlaying) {
                    player.start()
                }
            }
        }
    }

    // Pause video on app background and resume cleanly on foreground
    DisposableEffect(lifecycleOwner, mediaPlayer, isVideoPrepared) {
        val observer = LifecycleEventObserver { _, event ->
            val player = mediaPlayer ?: return@LifecycleEventObserver
            if (!isVideoPrepared) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching {
                    if (player.isPlaying) player.pause()
                }
                Lifecycle.Event.ON_RESUME -> runCatching {
                    if (!currentSyncExternal && !currentIsPaused && !player.isPlaying) {
                        player.start()
                    } else if (currentSyncExternal && videoDurationMs > 0L) {
                        seekPlayerSafely(player, computeSeekFrameMs(currentTargetProgress, videoDurationMs))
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

    // Release MediaPlayer cleanly when leaving the Update screen
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) player.stop()
                    player.release()
                }
            }
            mediaPlayer = null
            isVideoPrepared = false
            videoDurationMs = 0L
            lastSeekTargetMs = -1L
        }
    }

    val videoUri = remember(context.packageName) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.update_cinema_video}")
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
                TextureView(viewCtx).apply {
                    val textureViewRef = this
                    isOpaque = false
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var boundSurface: Surface? = null

                        override fun onSurfaceTextureAvailable(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            val surface = Surface(surfaceTexture)
                            boundSurface = surface
                            runCatching {
                                mediaPlayer?.release()
                                val player = MediaPlayer().apply {
                                    setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                            .build()
                                    )
                                    setDataSource(viewCtx, videoUri)
                                    setSurface(surface)
                                    isLooping = currentLoopPlayback
                                    setOnCompletionListener {
                                        if (!currentSyncExternal && !currentLoopPlayback) {
                                            currentOnProgress(1f)
                                            currentOnCompleted?.invoke()
                                        }
                                    }
                                    setOnPreparedListener { mp ->
                                        val dur = runCatching { mp.duration.toLong() }.getOrDefault(0L)
                                        videoDurationMs = dur
                                        isVideoPrepared = true
                                        val vol = if (currentIsMuted || currentSyncExternal) 0f else 1f
                                        mp.setVolume(vol, vol)
                                        applyCenterCropMatrix(
                                            textureView = textureViewRef,
                                            videoWidth = mp.videoWidth,
                                            videoHeight = mp.videoHeight,
                                            viewWidth = width,
                                            viewHeight = height
                                        )
                                        if (currentSyncExternal && dur > 0L) {
                                            val initialMs = computeSeekFrameMs(currentTargetProgress, dur)
                                            lastSeekTargetMs = initialMs
                                            seekPlayerSafely(mp, initialMs)
                                        } else if (!currentSyncExternal && !currentIsPaused) {
                                            mp.start()
                                        }
                                    }
                                    setOnVideoSizeChangedListener { _, vw, vh ->
                                        applyCenterCropMatrix(
                                            textureView = textureViewRef,
                                            videoWidth = vw,
                                            videoHeight = vh,
                                            viewWidth = textureViewRef.width,
                                            viewHeight = textureViewRef.height
                                        )
                                    }
                                    prepareAsync()
                                }
                                mediaPlayer = player
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            val mp = mediaPlayer ?: return
                            if (isVideoPrepared) {
                                applyCenterCropMatrix(
                                    textureView = textureViewRef,
                                    videoWidth = mp.videoWidth,
                                    videoHeight = mp.videoHeight,
                                    viewWidth = width,
                                    viewHeight = height
                                )
                            }
                        }

                        override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                            runCatching {
                                mediaPlayer?.let { mp ->
                                    if (mp.isPlaying) mp.stop()
                                    mp.release()
                                }
                            }
                            mediaPlayer = null
                            isVideoPrepared = false
                            videoDurationMs = 0L
                            lastSeekTargetMs = -1L
                            boundSurface?.release()
                            boundSurface = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                    }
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
    // Hold slightly before the final container boundary so the 100% landed checkmark frame renders cleanly
    val maxFrameMs = (durationMs - 450L).coerceAtLeast(0L)
    return if (clamped >= 0.995f) {
        maxFrameMs
    } else {
        (clamped * maxFrameMs).toLong().coerceIn(0L, maxFrameMs)
    }
}

private fun seekPlayerSafely(player: MediaPlayer, positionMs: Long) {
    val safeMs = positionMs.coerceAtLeast(0L)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        player.seekTo(safeMs, MediaPlayer.SEEK_CLOSEST)
    } else {
        player.seekTo(safeMs.toInt())
    }
}

private fun applyCenterCropMatrix(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int,
    viewWidth: Int,
    viewHeight: Int
) {
    if (videoWidth <= 0 || videoHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) return
    val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
    val scaleX: Float
    val scaleY: Float
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    }
    val matrix = Matrix().apply {
        setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    }
    textureView.setTransform(matrix)
}
