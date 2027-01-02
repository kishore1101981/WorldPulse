package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.ui.theme.tabular
import com.example.ui.viewmodel.DownloadSyncViewModel
import com.example.update.ProgressSyncedVideoController
import java.util.Locale
import kotlin.math.roundToInt
import com.example.ui.components.DistortionWaveIconButton

/**
 * Full-screen vertical 9:16 onboarding/loading screen that plays a bundled video strictly synced
 * to a 0%–100% download stream via Media3 [ExoPlayer] + [ProgressSyncedVideoController].
 */
@OptIn(UnstableApi::class)
@Composable
fun SyncedLoadingScreen(
    modifier: Modifier = Modifier,
    @RawRes videoResId: Int = R.raw.opening_splash_video,
    syncViewModel: DownloadSyncViewModel = viewModel(),
    onSyncComplete: () -> Unit = {},
    onClose: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val progress by syncViewModel.downloadProgress.collectAsStateWithLifecycle()
    val networkStatus by syncViewModel.networkStatusLabel.collectAsStateWithLifecycle()
    val isSimPaused by syncViewModel.isPaused.collectAsStateWithLifecycle()

    val currentProgressState = rememberUpdatedState(progress)
    val currentOnComplete = rememberUpdatedState(onSyncComplete)

    var isMuted by remember { mutableStateOf(false) }
    val currentMutedState = rememberUpdatedState(isMuted)
    var activeSpeed by remember { mutableFloatStateOf(1.0f) }
    var isStalled by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }

    val exoPlayer = remember(context, videoResId) {
        ExoPlayer.Builder(context).build().apply {
            val uri = Uri.parse("android.resource://${context.packageName}/$videoResId")
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = Player.REPEAT_MODE_OFF
            prepare()
        }
    }

    val controller = remember(exoPlayer) {
        ProgressSyncedVideoController(
            player = exoPlayer,
            getDownloadProgress = { currentProgressState.value },
            isAudioMuted = { currentMutedState.value },
            onSyncStateChanged = { speed, stalled ->
                activeSpeed = speed
                isStalled = stalled
            },
            onSyncComplete = {
                isFinished = true
                currentOnComplete.value.invoke()
            }
        )
    }

    LaunchedEffect(controller) {
        controller.start()
    }

    // Pause cleanly on lifecycle stop/pause and release ExoPlayer on dispose
    DisposableEffect(lifecycleOwner, exoPlayer, controller) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    controller.stop()
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!isFinished) {
                        controller.start()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.stop()
            exoPlayer.release()
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (progress / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 120),
        label = "synced_loading_progress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030A14))
            .testTag("synced_loading_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Vertical 9:16 Media3 PlayerView container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(9f / 16f, matchHeightConstraintsFirst = false)
                .align(Alignment.Center)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                }
            )
        }

        // Top controls bar (Mute + Close)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF061224).copy(alpha = 0.72f),
                modifier = Modifier.border(
                    1.dp,
                    Color(0xFF38BDF8).copy(alpha = 0.48f),
                    RoundedCornerShape(50)
                )
            ) {
                Text(
                    text = if (isStalled) {
                        "STALLED · WAITING FOR NETWORK"
                    } else {
                        String.format(Locale.US, "SYNCED %.2f×", activeSpeed)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ).tabular(),
                    color = if (isStalled) Color(0xFFFBBF24) else Color(0xFF7DD3FC),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DistortionWaveIconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(Color(0xFF061224).copy(alpha = 0.74f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isMuted) "Unmute video" else "Mute video",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (onClose != null) {
                    DistortionWaveIconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color(0xFF061224).copy(alpha = 0.74f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close synced preview",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Bottom glassmorphism overlay showing 0%-100% progress & controls
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF091B34).copy(alpha = 0.78f),
                            Color(0xFF040D1A).copy(alpha = 0.90f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.65f),
                            Color(0xFFFBBF24).copy(alpha = 0.45f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WorldPulse Sync",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = networkStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBAE6FD)
                        )
                    }

                    Text(
                        text = "${progress.roundToInt().coerceIn(0, 100)}%",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ).tabular(),
                        color = Color(0xFFFBBF24)
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = Color(0xFF38BDF8),
                    trackColor = Color.White.copy(alpha = 0.14f),
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DistortionWaveIconButton(
                        onClick = { syncViewModel.togglePause() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isSimPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isSimPaused) "Resume download" else "Pause download",
                            tint = Color.White
                        )
                    }
                    DistortionWaveIconButton(
                        onClick = {
                            isFinished = false
                            exoPlayer.seekTo(0L)
                            syncViewModel.restartSimulation()
                            controller.start()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Restart sync simulation",
                            tint = Color(0xFF7DD3FC)
                        )
                    }
                }
            }
        }
    }
}
