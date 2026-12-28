package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.delay

/**
 * Full-screen launch experience (~4.6 seconds; tap anywhere to continue immediately):
 * - Photorealistic aircraft-above-the-clouds & Earth horizon photography backdrop (no 3D text effects).
 * - Unchanged WorldPulse logo emblem, "WorldPulse" app name, and
 *   "Track Live. Fly Smarter. Travel Connected." motto.
 * - Clear app purpose card explaining Live Flight Radar, World Time, FX & Voice Translation.
 */
@Composable
fun WorldPulseSplashScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var heroZoomTarget by remember { mutableFloatStateOf(0f) }
    val heroZoomProgress by animateFloatAsState(
        targetValue = heroZoomTarget,
        animationSpec = tween(durationMillis = 4400, easing = FastOutSlowInEasing),
        label = "splash_hero_zoom"
    )

    var brandTargetAlpha by remember { mutableFloatStateOf(0f) }
    val brandAlpha by animateFloatAsState(
        targetValue = brandTargetAlpha,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha"
    )
    val brandScale by animateFloatAsState(
        targetValue = if (brandTargetAlpha > 0f) 1f else 0.90f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "splash_brand_scale"
    )

    LaunchedEffect(Unit) {
        heroZoomTarget = 1f
        delay(180L)
        brandTargetAlpha = 1f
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
        val isLandscape = maxWidth > maxHeight
        val isCompactHeight = maxHeight < 480.dp
        val backdropScale = 1.0f + heroZoomProgress * 0.08f

        // Photorealistic Earth & high-altitude airliner horizon photography
        Image(
            painter = painterResource(id = R.drawable.img_globe_dark_1798103776431),
            contentDescription = "Earth horizon from orbit",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = backdropScale * 1.02f
                    scaleY = backdropScale * 1.02f
                    alpha = 0.88f
                }
                .testTag("splash_realistic_globe_image")
        )

        Image(
            painter = painterResource(id = R.drawable.img_flight_search_hero_1798222577363),
            contentDescription = "Commercial jetliner cruising above golden clouds at sunset",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = backdropScale
                    scaleY = backdropScale
                    alpha = 0.72f + heroZoomProgress * 0.14f
                }
                .testTag("splash_realistic_hero_image")
        )

        // Atmospheric twilight vignette for legible centered copy without harsh flatness
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF020611).copy(alpha = 0.56f),
                        0.45f to Color(0xFF040B1A).copy(alpha = 0.62f),
                        0.85f to Color(0xFF020611).copy(alpha = 0.82f),
                        1.0f to Color(0xFF020409).copy(alpha = 0.90f)
                    )
                )
        )

        // Subtle ambient glow behind emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.22f * brandAlpha),
                        Color(0xFF2563EB).copy(alpha = 0.08f * brandAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.5f, size.height * 0.42f)
            )
        }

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
                    SplashFlatWordmark(text = "WorldPulse", fontSize = titleSize)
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
                SplashFlatWordmark(text = "WorldPulse", fontSize = titleSize)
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
                    color = Color(0xFFE2E8F0).copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun SplashFlatWordmark(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            letterSpacing = (-1.0).sp,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFBAE6FD), Color.White)
            )
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("splash_app_name")
    )
}

@Composable
private fun SplashPurposeCard() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF071326).copy(alpha = 0.80f),
        modifier = Modifier
            .border(
                width = 0.9.dp,
                color = Color(0xFF38BDF8).copy(alpha = 0.42f),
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
                    color = Color(0xFFE2E8F0)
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
            .background(Color(0xFF0E2236).copy(alpha = 0.82f))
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
