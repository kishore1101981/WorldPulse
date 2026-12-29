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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
 * - Plays the bundled 4K-upscaled `res/raw/opening_splash_video.mp4` (`3840×2160`) completely
 *   visible edge-to-edge without cropping, filters, or overlays covering the video.
 * - Places larger middle-bottom branding cleanly below the video:
 *   WorldPulse -> Track Live. Fly Smarter. Travel Connected. -> Version.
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
    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }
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
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha"
    )

    LaunchedEffect(Unit) {
        delay(120L)
        brandTargetAlpha = 1f
    }

    // Fallback auto-exit if hardware video decoder fails
    LaunchedEffect(videoFailed) {
        if (videoFailed) {
            delay(4_200L)
            finishOnce()
        }
    }

    // Safety cap so splash never hangs indefinitely (opening clip is 10.0s)
    LaunchedEffect(Unit) {
        delay(14_000L)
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
        Uri.parse("android.resource://${context.packageName}/${R.raw.opening_splash_video}")
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF02040A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            )
            .testTag("worldpulse_splash_screen")
    ) {
        val isCompactHeight = maxHeight < 520.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal top-right sound toggle kept outside the video area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(Color(0xFF0B1220))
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
            }

            // Full uncropped 4K opening video container (never covered by text or dark vignettes)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val ratio = videoAspectRatio.coerceIn(0.5f, 2.5f)
                val availW = maxWidth
                val availH = maxHeight
                val fitWidth = if (availW / availH > ratio) availH * ratio else availW
                val fitHeight = fitWidth / ratio

                Box(
                    modifier = Modifier
                        .size(width = fitWidth, height = fitHeight),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isVideoPrepared || videoFailed) {
                        Image(
                            painter = painterResource(id = R.drawable.img_flight_search_hero_1798222577363),
                            contentDescription = "Commercial jetliner on illuminated runway",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("splash_realistic_hero_image")
                        )
                    }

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
                                                        val vw = mp.videoWidth
                                                        val vh = mp.videoHeight
                                                        if (vw > 0 && vh > 0) {
                                                            videoAspectRatio = vw.toFloat() / vh.toFloat()
                                                        }
                                                        isVideoPrepared = true
                                                        val vol = if (currentIsMuted) 0f else 1f
                                                        mp.setVolume(vol, vol)
                                                        textureViewRef.setTransform(Matrix())
                                                        if (!hasFinished) {
                                                            mp.start()
                                                        }
                                                    }
                                                    setOnVideoSizeChangedListener { _, vw, vh ->
                                                        if (vw > 0 && vh > 0) {
                                                            videoAspectRatio = vw.toFloat() / vh.toFloat()
                                                        }
                                                        textureViewRef.setTransform(Matrix())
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
                                            textureViewRef.setTransform(Matrix())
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
                }
            }

            // Middle-bottom branding cleanly below the video (never covers the video):
            // First App Name -> Motto -> Version in bigger, high-contrast typography
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = if (isCompactHeight) 10.dp else 22.dp
                    )
                    .graphicsLayer { alpha = brandAlpha }
                    .testTag("splash_brand_finale"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "WorldPulse",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = if (isCompactHeight) 36.sp else 48.sp,
                        letterSpacing = (-1.0).sp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, Color(0xFFBAE6FD), Color.White)
                        )
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_app_name")
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                Text(
                    text = "Track Live. Fly Smarter. Travel Connected.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompactHeight) 15.sp else 19.sp,
                        lineHeight = if (isCompactHeight) 20.sp else 25.sp,
                        letterSpacing = 0.35.sp
                    ),
                    color = Color(0xFFFDE68A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_tagline")
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color(0xFF0E2236))
                        .border(
                            width = 1.dp,
                            color = Color(0xFF5AC8FA).copy(alpha = 0.65f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .padding(
                            horizontal = if (isCompactHeight) 14.dp else 18.dp,
                            vertical = if (isCompactHeight) 5.dp else 7.dp
                        )
                        .testTag("splash_app_version")
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isCompactHeight) 14.sp else 17.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = Color(0xFF8AD8FF)
                    )
                }
            }
        }
    }
}
