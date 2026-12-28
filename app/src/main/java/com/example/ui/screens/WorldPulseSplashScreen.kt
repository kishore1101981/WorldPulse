package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Full-screen launch animation (~4.6 seconds so users can comfortably read what
 * WorldPulse is and its purpose; tap anywhere to continue immediately):
 * - Animated 3D-extruded "WORLDPULSE" wordmark floating & rotating across the background.
 * - Hero airliner sweeps smoothly from left to right across the twilight horizon.
 * - Clear app purpose card explaining Live Flight Radar, World Time, FX & Voice Translation.
 */
@Composable
fun WorldPulseSplashScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var jetTargetProgress by remember { mutableFloatStateOf(0f) }
    val jetProgress by animateFloatAsState(
        targetValue = jetTargetProgress,
        animationSpec = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
        label = "splash_jet_progress"
    )

    var brandTargetAlpha by remember { mutableFloatStateOf(0f) }
    val brandAlpha by animateFloatAsState(
        targetValue = brandTargetAlpha,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha"
    )
    val brandScale by animateFloatAsState(
        targetValue = if (brandTargetAlpha > 0f) 1f else 0.86f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "splash_brand_scale"
    )

    val bgAnim = rememberInfiniteTransition(label = "splash_3d_bg_transition")
    val bgPhase by bgAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_3d_phase"
    )

    LaunchedEffect(Unit) {
        jetTargetProgress = 1f
        delay(180L)
        brandTargetAlpha = 1f
        // Keep visible long enough (~4.6s total) to read the app name and purpose comfortably
        delay(4400L)
        onFinish()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030508))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinish
            )
            .testTag("worldpulse_splash_screen")
    ) {
        val density = LocalDensity.current
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val isLandscape = maxWidth > maxHeight
        val isCompactHeight = maxHeight < 480.dp

        // Deep twilight & glowing horizon sky
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF010205),
                        0.40f to Color(0xFF040B18),
                        0.68f to Color(0xFF0A1D36),
                        0.85f to Color(0xFF1A3A5C).copy(alpha = 0.84f),
                        0.96f to Color(0xFF060E1A),
                        1.0f to Color(0xFF020408)
                    )
                )
        )

        // Subtle radial ambient glow behind emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.24f * brandAlpha),
                        Color(0xFF2563EB).copy(alpha = 0.09f * brandAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.62f
                ),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.5f, size.height * 0.44f)
            )
        }

        // Animated 3D-extruded "WORLDPULSE" background typography drifting with perspective depth
        val wave = sin(bgPhase * 2f * PI.toFloat())
        val rotY = wave * 18f
        val rotX = 12f + sin(bgPhase * 2f * PI.toFloat() + 1.1f) * 6f
        val driftY = wave * 14f
        val bgWordSize = if (isCompactHeight) 56.sp else 82.sp
        val bgRows = if (isCompactHeight) 3 else 5

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 14f * density.density
                    rotationY = rotY
                    rotationX = rotX
                    scaleX = 1.18f + 0.04f * wave
                    scaleY = 1.18f + 0.04f * wave
                    translationY = driftY
                    alpha = (0.28f + 0.14f * brandAlpha).coerceIn(0f, 0.45f)
                }
                .testTag("splash_3d_background_text"),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            repeat(bgRows) { rowIdx ->
                val rowShift = (if (rowIdx % 2 == 0) 1f else -1f) * (-120f + bgPhase * 240f)
                Box(
                    modifier = Modifier.graphicsLayer {
                        translationX = rowShift
                    },
                    contentAlignment = Alignment.Center
                ) {
                    // Extruded 3D depth layers
                    for (depth in 7 downTo 1) {
                        Text(
                            text = "WORLDPULSE  •  WORLDPULSE",
                            maxLines = 1,
                            softWrap = false,
                            fontSize = bgWordSize,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 5.sp,
                            color = lerp(Color(0xFF38BDF8), Color(0xFF040914), 0.32f + depth * 0.08f)
                                .copy(alpha = 0.55f),
                            modifier = Modifier.graphicsLayer {
                                translationX = depth * 2.2f
                                translationY = depth * 3.0f
                            }
                        )
                    }
                    Text(
                        text = "WORLDPULSE  •  WORLDPULSE",
                        maxLines = 1,
                        softWrap = false,
                        fontSize = bgWordSize,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 5.sp,
                        style = MaterialTheme.typography.displayLarge.copy(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF7DD3FC).copy(alpha = 0.65f),
                                    Color(0xFFFFFFFF).copy(alpha = 0.85f),
                                    Color(0xFFFBBF24).copy(alpha = 0.55f),
                                    Color(0xFF38BDF8).copy(alpha = 0.60f)
                                )
                            )
                        )
                    )
                }
            }
        }

        // Travelling jet sweeping across the screen with glowing contrail
        val travelT = jetProgress.coerceIn(0f, 1f)
        val tx = (-0.72f + travelT * 1.54f) * screenWidthPx
        val ty = (0.14f - travelT * 0.28f) * screenHeightPx
        val jetScale = 0.92f + travelT * 0.20f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val trailEndX = (size.width * (-0.06f + travelT * 1.18f)).coerceIn(0f, size.width)
            val trailStartY = size.height * 0.58f
            val trailEndY = size.height * (0.56f - travelT * 0.24f)
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF5AC8FA).copy(alpha = 0.26f),
                        Color(0xFFE6F0FF).copy(alpha = 0.62f)
                    ),
                    start = Offset(0f, trailStartY),
                    end = Offset(trailEndX, trailEndY)
                ),
                start = Offset(0f, trailStartY),
                end = Offset(trailEndX, trailEndY),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Image(
            painter = painterResource(id = R.drawable.img_hero_jet_dark_1798103775719),
            contentDescription = "WorldPulse departing aircraft",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = tx
                    translationY = ty
                    scaleX = jetScale
                    scaleY = jetScale
                    alpha = when {
                        travelT < 0.08f -> (travelT / 0.08f).coerceIn(0.35f, 1f)
                        travelT > 0.90f -> ((1f - travelT) / 0.10f).coerceIn(0f, 1f)
                        else -> 1f
                    } * 0.56f
                }
                .testTag("splash_travelling_jet")
        )

        // Contrast scrim so centered emblem, app name, and purpose description stay razor sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF030711).copy(alpha = 0.48f),
                            Color(0xFF020409).copy(alpha = 0.80f)
                        )
                    )
                )
        )

        val iconOuterSize = if (isCompactHeight) 96.dp else 136.dp
        val iconInnerSize = if (isCompactHeight) 84.dp else 120.dp
        val titleSize = if (isCompactHeight) 38.sp else 50.sp
        val mottoSize = if (isCompactHeight) 14.sp else 17.sp

        if (isLandscape && isCompactHeight) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .safeDrawingPadding()
                    .padding(horizontal = 32.dp)
                    .graphicsLayer {
                        alpha = brandAlpha
                        scaleX = brandScale
                        scaleY = brandScale
                    }
                    .testTag("splash_brand_finale"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                SplashHeroIcon(outerSize = iconOuterSize, innerSize = iconInnerSize)
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.widthIn(max = 420.dp)
                ) {
                    Splash3DWordmark(text = "WorldPulse", fontSize = titleSize)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Track Live. Fly Smarter. Travel Connected.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = mottoSize,
                            letterSpacing = 0.35.sp
                        ),
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.testTag("splash_tagline")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SplashPurposeCard()
                    Spacer(modifier = Modifier.height(8.dp))
                    SplashVersionPill()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 420.dp)
                    .graphicsLayer {
                        alpha = brandAlpha
                        scaleX = brandScale
                        scaleY = brandScale
                    }
                    .testTag("splash_brand_finale"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SplashHeroIcon(outerSize = iconOuterSize, innerSize = iconInnerSize)
                Spacer(modifier = Modifier.height(22.dp))
                Splash3DWordmark(text = "WorldPulse", fontSize = titleSize)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Track Live. Fly Smarter. Travel Connected.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = mottoSize,
                        letterSpacing = 0.4.sp
                    ),
                    color = Color(0xFFFDE68A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_tagline")
                )
                Spacer(modifier = Modifier.height(16.dp))
                SplashPurposeCard()
                Spacer(modifier = Modifier.height(16.dp))
                SplashVersionPill()
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tap anywhere to enter",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8).copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
private fun Splash3DWordmark(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Box(contentAlignment = Alignment.Center) {
        for (depth in 5 downTo 1) {
            Text(
                text = text,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = fontSize,
                    letterSpacing = (-1.0).sp
                ),
                color = lerp(Color(0xFF38BDF8), Color(0xFF020617), 0.35f + depth * 0.10f),
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    translationX = depth * 1.4f
                    translationY = depth * 2.0f
                }
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                letterSpacing = (-1.0).sp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFF7DD3FC), Color.White)
                )
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("splash_app_name")
        )
    }
}

@Composable
private fun SplashPurposeCard() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF071326).copy(alpha = 0.76f),
        modifier = Modifier
            .border(
                width = 0.9.dp,
                color = Color(0xFF38BDF8).copy(alpha = 0.38f),
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("splash_purpose_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Your all-in-one global travel companion",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE0F2FE)
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Live Flight Radar & overhead alerts · Global World Time · Live Currency & Unit Converter · Instant Voice Translator across 45 languages.",
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = 18.sp,
                    color = Color(0xFFCBD5E1)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SplashHeroIcon(
    outerSize: androidx.compose.ui.unit.Dp,
    innerSize: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .size(outerSize)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A365D).copy(alpha = 0.92f),
                        Color(0xFF0A1424).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF7DD3FC).copy(alpha = 0.92f),
                        Color(0xFF38BDF8).copy(alpha = 0.28f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
            contentDescription = "WorldPulse app icon",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(innerSize)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun SplashVersionPill() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(0xFF0E2236).copy(alpha = 0.78f))
            .border(
                width = 1.dp,
                color = Color(0xFF5AC8FA).copy(alpha = 0.55f),
                shape = RoundedCornerShape(percent = 50)
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("splash_app_version")
    ) {
        Text(
            text = "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.6.sp
            ),
            color = Color(0xFF8AD8FF)
        )
    }
}
