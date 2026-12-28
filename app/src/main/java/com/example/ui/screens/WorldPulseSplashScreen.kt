package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.delay

/**
 * Full-screen 4K opening video splash screen:
 * - Plays the bundled 4K-upscaled `res/raw/update_cinema_video.mp4` full-screen edge-to-edge.
 * - Shows App Name ("WorldPulse") at the bottom center, followed by Motto, then Version.
 * - Falls back gracefully to static hero artwork if video decoding fails on an emulator/device.
 * - Tap anywhere to enter immediately, or wait for the opening video to finish automatically.
 */
@Composable
fun WorldPulseSplashScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isVideoPrepared by remember { mutableStateOf(false) }
    var videoFailed by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var hasFinished by remember { mutableStateOf(false) }

    val currentOnFinish by rememberUpdatedState(onFinish)
    val currentIsMuted by rememberUpdatedState(isMuted)

    fun finishOnce() {
        if (!hasFinished) {
            hasFinished = true
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            mediaPlayer = null
            currentOnFinish()
        }
    }

    var brandTargetAlpha by remember { mutableFloatStateOf(0f) }
    val brandAlpha by animateFloatAsState(
        targetValue = brandTargetAlpha,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha"
    )

    LaunchedEffect(Unit) {
        delay(180L)
        brandTargetAlpha = 1f
    }

    // Fallback auto-exit if hardware video decoder fails or takes too long
    LaunchedEffect(videoFailed) {
        if (videoFailed) {
            delay(4_200L)
            finishOnce()
        }
    }

    // Safety cap so splash never hangs indefinitely
    LaunchedEffect(Unit) {
        delay(24_000L)
        finishOnce()
    }

    LaunchedEffect(mediaPlayer, isVideoPrepared, isMuted) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isVideoPrepared) return@LaunchedEffect
        val vol = if (isMuted) 0f else 1f
        runCatching { player.setVolume(vol, vol) }
    }

    DisposableEffect(lifecycleOwner, mediaPlayer, isVideoPrepared) {
        val observer = LifecycleEventObserver { _, event ->
            val player = mediaPlayer ?: return@LifecycleEventObserver
            if (!isVideoPrepared) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching { if (player.isPlaying) player.pause() }
                Lifecycle.Event.ON_RESUME -> runCatching { if (!hasFinished && !player.isPlaying) player.start() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            mediaPlayer = null
            isVideoPrepared = false
        }
    }

    val videoUri = remember(context.packageName) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.update_cinema_video}")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030508))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            )
            .testTag("worldpulse_splash_screen")
    ) {
        // Static hero fallback underneath while the first 4K video frame decodes
        Image(
            painter = painterResource(id = R.drawable.img_flight_search_hero_1798222577363),
            contentDescription = "Commercial jetliner cruising above golden clouds at sunset",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (isVideoPrepared) 0f else 0.85f }
                .testTag("splash_realistic_hero_image")
        )

        // Full-screen 4K opening video layer
        if (!videoFailed) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("splash_opening_video_view"),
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
                                        isLooping = false
                                        setOnErrorListener { _, _, _ ->
                                            videoFailed = true
                                            true
                                        }
                                        setOnCompletionListener {
                                            finishOnce()
                                        }
                                        setOnPreparedListener { mp ->
                                            isVideoPrepared = true
                                            val vol = if (currentIsMuted) 0f else 1f
                                            mp.setVolume(vol, vol)
                                            applySplashCenterCrop(
                                                textureView = textureViewRef,
                                                videoWidth = mp.videoWidth,
                                                videoHeight = mp.videoHeight,
                                                viewWidth = width,
                                                viewHeight = height
                                            )
                                            if (!hasFinished) {
                                                mp.start()
                                            }
                                        }
                                        setOnVideoSizeChangedListener { _, vw, vh ->
                                            applySplashCenterCrop(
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
                                }.onFailure {
                                    videoFailed = true
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                val mp = mediaPlayer ?: return
                                if (isVideoPrepared) {
                                    applySplashCenterCrop(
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
                                boundSurface?.release()
                                boundSurface = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                }
            )
        }

        // Bottom atmospheric vignette keeping the bottom-center brand lockup razor sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF020611).copy(alpha = 0.28f),
                        0.50f to Color.Transparent,
                        0.72f to Color(0xFF020611).copy(alpha = 0.56f),
                        1.0f to Color(0xFF020409).copy(alpha = 0.90f)
                    )
                )
        )

        // Subtle mute toggle in top-right (48.dp touch target)
        IconButton(
            onClick = { isMuted = !isMuted },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 14.dp)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color(0xFF060C18).copy(alpha = 0.62f))
                .border(0.8.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                .testTag("splash_sound_toggle_button")
        ) {
            Icon(
                imageVector = if (isMuted) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = if (isMuted) "Unmute opening video" else "Mute opening video",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Bottom-center lockup: App Name -> Motto -> Version
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .graphicsLayer { alpha = brandAlpha }
                .testTag("splash_brand_finale"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "WorldPulse",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 40.sp,
                    letterSpacing = (-0.8).sp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White, Color(0xFFBAE6FD), Color.White)
                    )
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("splash_app_name")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Track Live. Fly Smarter. Travel Connected.",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    letterSpacing = 0.35.sp
                ),
                color = Color(0xFFFDE68A),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("splash_tagline")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(Color(0xFF0E2236).copy(alpha = 0.80f))
                    .border(
                        width = 0.9.dp,
                        color = Color(0xFF5AC8FA).copy(alpha = 0.52f),
                        shape = RoundedCornerShape(percent = 50)
                    )
                    .padding(horizontal = 14.dp, vertical = 5.dp)
                    .testTag("splash_app_version")
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color(0xFF8AD8FF)
                )
            }
        }
    }
}

private fun applySplashCenterCrop(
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
