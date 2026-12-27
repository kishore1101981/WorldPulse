package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class EraPreviewMeta(
    val label: String,
    val bgDrawableRes: Int?
)

/**
 * Rich animated miniature app screenshot & interface preview illustrating how
 * WorldPulse looked and evolved in every version era from v1.0 through current,
 * combining real bundled app artwork with animated era-authentic UI overlays.
 */
@Composable
fun VersionUiMockup(
    version: String,
    accentColor: Color,
    timeSec: Float,
    modifier: Modifier = Modifier
) {
    val normalized = version.removePrefix("v").removePrefix("V")
    val majorMinor = normalized.split(".").let { parts ->
        val major = parts.getOrNull(0)?.toIntOrNull() ?: 3
        val minor = parts.getOrNull(1)?.toIntOrNull() ?: 13
        major * 100 + minor
    }

    val meta = when {
        majorMinor == 100 -> EraPreviewMeta("FX MVP", null)
        majorMinor == 101 -> EraPreviewMeta("FX & SPLIT", null)
        majorMinor < 300 -> EraPreviewMeta("LIQUID GLASS", R.drawable.img_aurora_frost_1798103779410)
        majorMinor == 300 -> EraPreviewMeta("SKYLINE HUB", R.drawable.img_city_skyline_1798103779564)
        majorMinor == 302 -> EraPreviewMeta("WAVY UI", R.drawable.img_hero_jet_dark_1798103775719)
        majorMinor in 303..304 -> EraPreviewMeta("CABIN FARES", R.drawable.img_hero_jet_dark_1798103775719)
        majorMinor in 305..307 -> EraPreviewMeta("ROUTE ARCS", R.drawable.img_flight_search_hero_1798222577363)
        majorMinor in 308..309 -> EraPreviewMeta("RADAR SWEEP", R.drawable.img_flight_search_hero_1798222577363)
        majorMinor == 311 -> EraPreviewMeta("MATRIX GLOBE", R.drawable.img_globe_dark_1798103776431)
        majorMinor == 312 -> EraPreviewMeta("DARK RADAR", R.drawable.img_globe_dark_1798103776431)
        else -> EraPreviewMeta("NEURAL HUB", R.drawable.img_worldpulse_logo_1798104223036)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (majorMinor <= 101) Color(0xFF1A2233) else Color(0xFF070C18),
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.8f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Real bundled era visual backdrop inside the phone screen
                if (meta.bgDrawableRes != null) {
                    Image(
                        painter = painterResource(id = meta.bgDrawableRes),
                        contentDescription = "${meta.label} visual preview for $version",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(if (majorMinor >= 313) 0.34f else 0.44f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF060B16).copy(alpha = 0.72f),
                                        Color(0xFF060B16).copy(alpha = 0.36f),
                                        Color(0xFF060B16).copy(alpha = 0.86f)
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Phone status bar & pill camera cutout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "09:41",
                            fontSize = 6.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color.White.copy(alpha = 0.28f))
                        )
                        Text(
                            text = version.removePrefix("v"),
                            fontSize = 6.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }

                    // Era-authentic live animated interface preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 5.dp)
                    ) {
                        when {
                            majorMinor <= 101 -> MockupFlatFxKeypad(accentColor, isSplit = majorMinor == 101, timeSec)
                            majorMinor < 300 -> MockupFrostedGlassHub(accentColor, timeSec)
                            majorMinor == 300 -> MockupSkylineBookingHub(accentColor, timeSec)
                            majorMinor == 302 -> MockupWavyUpdater(accentColor, timeSec)
                            majorMinor in 303..304 -> MockupCabinFaresDock(accentColor, timeSec)
                            majorMinor in 305..307 -> MockupRouteArcForecast(accentColor, timeSec)
                            majorMinor in 308..309 -> MockupRadarSweepBento(accentColor, timeSec)
                            majorMinor == 311 -> MockupDotMatrixGlobe(accentColor, timeSec)
                            majorMinor == 312 -> MockupObsidianLiveRadar(accentColor, timeSec)
                            else -> MockupNeuralTranslateDeck(
                                accentColor,
                                isCurrent = normalized == BuildConfig.VERSION_NAME || majorMinor >= 314,
                                timeSec
                            )
                        }
                    }

                    // Tiny bottom navigation dock indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(vertical = 3.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(4) { i ->
                            val active = i == (majorMinor % 4)
                            Box(
                                modifier = Modifier
                                    .size(width = if (active) 16.dp else 6.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (active) accentColor else Color.White.copy(alpha = 0.28f))
                            )
                        }
                    }
                }
            }
        }

        // Crisp era screenshot caption badge underneath phone
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = accentColor.copy(alpha = 0.16f),
            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Text(
                text = meta.label,
                fontSize = 7.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun MockupFlatFxKeypad(accent: Color, isSplit: Boolean, t: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF243049),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                Text("100 THB", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                Text("= ₹242 INR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
            }
        }
        if (isSplit) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.24f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Split · 3 ways", fontSize = 7.5.sp, color = Color.White, modifier = Modifier.padding(4.dp))
            }
        }
        Spacer(modifier = Modifier.height(1.dp))
        repeat(3) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(3) { col ->
                    val highlight = ((t * 3f).toInt() % 9) == (row * 3 + col)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (highlight) accent.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.12f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MockupFrostedGlassHub(accent: Color, t: Float) {
    val pulse = 0.5f + 0.5f * sin(t * 3f)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.36f), Color.White.copy(alpha = 0.16f))
                    )
                )
                .padding(7.dp)
        ) {
            Column {
                Text("WorldPulse Glass", fontSize = 7.sp, color = Color.White.copy(alpha = 0.85f))
                Text("14:32 UTC", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        listOf("Voice Translate", "GPS Timezones").forEachIndexed { i, title ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = if (i == 0) 0.18f + 0.08f * pulse else 0.12f))
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                Text(title, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}

@Composable
private fun MockupSkylineBookingHub(accent: Color, t: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxSize()) {
        Text("TRAVEL HUB", fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = accent)
        listOf("Hotels · Tokyo", "Cabs · Live ETA", "Lounges · Gate A").forEachIndexed { i, label ->
            val glow = ((t * 2f).toInt() % 3) == i
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (glow) accent.copy(alpha = 0.36f) else Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(0.6.dp, accent.copy(alpha = if (glow) 0.8f else 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(label, fontSize = 7.5.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp))
            }
        }
    }
}

@Composable
private fun MockupWavyUpdater(accent: Color, t: Float) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Text("UPDATING v3.2", fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color.White)
        Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            val path = Path()
            val midY = size.height * 0.45f
            for (x in 0..size.width.toInt() step 3) {
                val y = midY + sin(x * 0.1f + t * 6f) * 12f
                if (x == 0) path.moveTo(x.toFloat(), y) else path.lineTo(x.toFloat(), y)
            }
            drawPath(path, color = accent, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            val pct = (t * 0.45f) % 1f
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(6f, size.height * 0.82f),
                end = Offset(size.width - 6f, size.height * 0.82f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = accent,
                start = Offset(6f, size.height * 0.82f),
                end = Offset(6f + (size.width - 12f) * pct, size.height * 0.82f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
        Text("Int'l · Domestic", fontSize = 7.sp, color = accent, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun MockupCabinFaresDock(accent: Color, t: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxSize()) {
        Text("MAA → SIN", fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = accent)
        listOf("Eco · ₹14.2k", "Prem · ₹26.8k", "Bus · ₹58.4k").forEachIndexed { idx, label ->
            val glow = ((t * 2f).toInt() % 3) == idx
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (glow) accent.copy(alpha = 0.36f) else Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(0.6.dp, Color.White.copy(alpha = if (glow) 0.7f else 0.16f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(label, fontSize = 8.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp))
            }
        }
    }
}

@Composable
private fun MockupRouteArcForecast(accent: Color, t: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val start = Offset(10f, size.height * 0.42f)
        val end = Offset(size.width - 10f, size.height * 0.42f)
        val ctrl = Offset(size.width * 0.5f, 4f)
        val arc = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
        }
        drawPath(
            arc,
            color = accent,
            style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
        )
        drawCircle(Color.White, 3.8f, start)
        drawCircle(accent, 3.8f, end)

        // 14-day dotted forecast bars
        val baseY = size.height * 0.9f
        for (i in 0 until 8) {
            val x = 10f + i * ((size.width - 20f) / 7f)
            val h = 16f + 16f * sin(i * 0.9f + t * 2.5f)
            drawLine(
                color = accent.copy(alpha = 0.4f),
                start = Offset(x, baseY),
                end = Offset(x, baseY - h),
                strokeWidth = 2f
            )
            drawCircle(Color.White, 2.8f, Offset(x, baseY - h))
        }
    }
}

@Composable
private fun MockupRadarSweepBento(accent: Color, t: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width * 0.5f, size.height * 0.48f)
        val r = size.minDimension * 0.44f
        for (ring in 1..3) {
            drawCircle(accent.copy(alpha = 0.35f), r * ring / 3f, c, style = Stroke(1.4f))
        }
        val angle = t * 2.6f
        drawLine(
            color = Color.White,
            start = c,
            end = Offset(c.x + cos(angle) * r, c.y + sin(angle) * r),
            strokeWidth = 2.8f,
            cap = StrokeCap.Round
        )
        drawCircle(Color.White, 3.5f, Offset(c.x + r * 0.45f, c.y - r * 0.35f))
        drawCircle(accent, 3.5f, Offset(c.x - r * 0.52f, c.y + r * 0.22f))
    }
}

@Composable
private fun MockupDotMatrixGlobe(accent: Color, t: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width * 0.5f, size.height * 0.48f)
        val r = size.minDimension * 0.45f
        for (row in -4..4) {
            for (col in -4..4) {
                val x = c.x + col * (r / 4.2f)
                val y = c.y + row * (r / 4.2f)
                if (hypot(x - c.x, y - c.y) <= r) {
                    val shimmer = 0.3f + 0.7f * sin(t * 4f + col * 0.6f + row * 0.5f).coerceAtLeast(0f)
                    drawCircle(accent.copy(alpha = 0.3f + shimmer * 0.68f), 2.3f, Offset(x, y))
                }
            }
        }
    }
}

@Composable
private fun MockupObsidianLiveRadar(accent: Color, t: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        for (i in 1..4) {
            val y = size.height * i / 5f
            drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, y), Offset(size.width, y), 1f)
        }
        val p = (t * 0.32f) % 1f
        val pathX = size.width * p
        val pathY = size.height * (0.74f - p * 0.46f)
        drawLine(
            color = accent.copy(alpha = 0.65f),
            start = Offset(6f, size.height * 0.74f),
            end = Offset(pathX, pathY),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
        )
        drawCircle(Color.White, 4.5f, Offset(pathX, pathY))
        drawCircle(accent.copy(alpha = 0.55f), 9.5f, Offset(pathX, pathY), style = Stroke(1.6f))
    }
}

@Composable
private fun MockupNeuralTranslateDeck(accent: Color, isCurrent: Boolean, t: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = Color(0xFF0E1B30).copy(alpha = 0.85f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isCurrent) "Hello, world!" else "Where is gate 4?",
                fontSize = 8.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = accent.copy(alpha = 0.25f),
            border = BorderStroke(0.9.dp, accent.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                Text("नमस्ते, दुनिया!", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Namaste, duniya!", fontSize = 6.5.sp, color = accent)
            }
        }
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
        ) {
            repeat(5) { idx ->
                val h = 6f + 12f * (0.5f + 0.5f * sin(t * 7f + idx))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .width(3.5.dp)
                        .height(h.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(accent)
                )
            }
        }
    }
}
