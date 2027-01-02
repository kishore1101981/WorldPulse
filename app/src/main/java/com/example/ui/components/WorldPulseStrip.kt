package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.remote.WorldPulseSeverity
import com.example.data.remote.WorldPulseWeatherKind
import com.example.data.remote.WorldPulseWeatherSnapshot
import com.example.data.remote.WorldPulseWeatherState
import com.example.ui.theme.tabular

private val NavyBase = Color(0xFF071222)
private val NavyHighlight = Color(0xFF0D203B)
private val NavyBorder = Color(0xFF3E7EDB)
private val PulseGreen = Color(0xFF22E57A)
private val PulseBlue = Color(0xFF4CA6FF)
private val PulseOrange = Color(0xFFFB923C)
private val PulseRed = Color(0xFFF87171)
private val PulseMuted = Color(0xFF94A3B8)

private fun severityAccent(severity: WorldPulseSeverity): Color = when (severity) {
    WorldPulseSeverity.NORMAL -> PulseBlue
    WorldPulseSeverity.ADVISORY -> PulseOrange
    WorldPulseSeverity.DISRUPTION -> PulseRed
    WorldPulseSeverity.UNAVAILABLE -> PulseMuted
}

private fun weatherIconAndTint(kind: WorldPulseWeatherKind): Pair<ImageVector, Color> = when (kind) {
    WorldPulseWeatherKind.CLEAR -> Icons.Rounded.WbSunny to Color(0xFFFFC23D)
    WorldPulseWeatherKind.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy to Color(0xFF9EC5FF)
    WorldPulseWeatherKind.CLOUDY -> Icons.Rounded.Cloud to Color(0xFFAAB8CC)
    WorldPulseWeatherKind.FOG -> Icons.Rounded.CloudQueue to Color(0xFF9EB0C7)
    WorldPulseWeatherKind.RAIN -> Icons.Rounded.WaterDrop to Color(0xFF56B4FF)
    WorldPulseWeatherKind.STORM -> Icons.Rounded.Thunderstorm to Color(0xFFFB923C)
    WorldPulseWeatherKind.SNOW -> Icons.Rounded.AcUnit to Color(0xFFCDE7FF)
    WorldPulseWeatherKind.UNKNOWN -> Icons.Rounded.CloudOff to PulseMuted
}

/**
 * Compact dark-navy glassmorphic WORLD PULSE strip designed to sit neatly
 * between the Compass/Translator row and the bottom navigation bar.
 * Displays live destination weather & derived travel status from Open-Meteo.
 */
@Composable
fun WorldPulseStrip(
    destinationIata: String,
    destinationCity: String,
    state: WorldPulseWeatherState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isLight = scheme.background.luminance() > 0.5f

    val shape = RoundedCornerShape(16.dp)
    val bgBrush = if (isLight) {
        Brush.horizontalGradient(listOf(Color(0xFF0E1D34), Color(0xFF152946)))
    } else {
        Brush.horizontalGradient(
            listOf(
                NavyBase.copy(alpha = 0.90f),
                NavyHighlight.copy(alpha = 0.86f)
            )
        )
    }

    val liveSnapshot = (state as? WorldPulseWeatherState.Live)?.data
    val statusColor = when (state) {
        is WorldPulseWeatherState.Live -> severityAccent(state.data.severity)
        is WorldPulseWeatherState.Loading -> PulseBlue
        is WorldPulseWeatherState.Unavailable -> PulseMuted
    }

    val badgePulse by rememberInfiniteTransition(label = "world_pulse_live_dot").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_dot_alpha"
    )

    val badgeLabel = when (state) {
        is WorldPulseWeatherState.Live -> "LIVE"
        is WorldPulseWeatherState.Loading -> "SYNC"
        is WorldPulseWeatherState.Unavailable -> "OFFLINE"
    }
    val badgeDotColor = when (state) {
        is WorldPulseWeatherState.Live -> PulseGreen
        is WorldPulseWeatherState.Loading -> PulseOrange
        is WorldPulseWeatherState.Unavailable -> PulseMuted
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 0.9.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        NavyBorder.copy(alpha = 0.42f),
                        statusColor.copy(alpha = 0.34f)
                    )
                ),
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .testTag("home_world_pulse_strip")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Compact Header: Globe + WORLD PULSE + glowing LIVE badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = PulseBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "WORLD PULSE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.0.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeDotColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.7.dp, badgeDotColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    badgeDotColor.copy(
                                        alpha = if (state is WorldPulseWeatherState.Unavailable) 0.7f else badgePulse
                                    )
                                )
                        )
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = badgeDotColor
                        )
                    }
                }
            }

            // Hairline divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(NavyBorder.copy(alpha = 0.28f))
            )

            // Main 2-column content: Left Weather | Right Travel Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Destination Weather
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    val leftHeader = (liveSnapshot?.city ?: destinationCity)
                        .ifBlank { destinationIata }
                        .uppercase()
                    Text(
                        text = "$leftHeader · WEATHER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = PulseMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    when (state) {
                        is WorldPulseWeatherState.Live -> {
                            val data = state.data
                            val (wIcon, wTint) = weatherIconAndTint(data.weatherKind)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${data.iata} · ${data.tempDisplay()}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ).tabular(),
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = wIcon,
                                    contentDescription = data.conditionLabel,
                                    tint = wTint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = data.conditionLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        is WorldPulseWeatherState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(11.dp),
                                    strokeWidth = 1.6.dp,
                                    color = PulseBlue
                                )
                                Text(
                                    text = "$destinationIata · Syncing weather…",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        is WorldPulseWeatherState.Unavailable -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = "Weather unavailable",
                                    tint = PulseMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${state.iata} · Weather unavailable",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color.White.copy(alpha = 0.75f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Right: Travel Update Status
                Column(
                    modifier = Modifier.weight(0.95f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "TRAVEL UPDATE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = PulseMuted,
                        maxLines = 1
                    )
                    val (headline, subline) = when (state) {
                        is WorldPulseWeatherState.Live ->
                            state.data.travelStatusHeadline to "Updated ${state.data.updatedTimeLabel()}"
                        is WorldPulseWeatherState.Loading ->
                            "Checking status…" to "Live destination feed"
                        is WorldPulseWeatherState.Unavailable ->
                            "Status unavailable" to "Tap to retry"
                    }
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = subline,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp
                        ).tabular(),
                        color = Color.White.copy(alpha = 0.58f),
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

/**
 * Detailed World Pulse overview dialog opened when tapping the compact strip.
 * Shows live destination weather metrics, airport conditions, and real rule-based advisories.
 */
@Composable
fun WorldPulseDetailDialog(
    destinationIata: String,
    destinationCity: String,
    state: WorldPulseWeatherState,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val live = (state as? WorldPulseWeatherState.Live)?.data
    val accent = when (state) {
        is WorldPulseWeatherState.Live -> severityAccent(state.data.severity)
        is WorldPulseWeatherState.Loading -> PulseBlue
        is WorldPulseWeatherState.Unavailable -> PulseMuted
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF0A1424),
            border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .testTag("world_pulse_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PulseBlue.copy(alpha = 0.16f))
                                .border(0.8.dp, PulseBlue.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = PulseBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "WORLD PULSE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${live?.city ?: destinationCity} · ${live?.iata ?: destinationIata}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PulseMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DistortionWaveIconButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("world_pulse_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh live destination weather",
                                tint = PulseBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DistortionWaveIconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("world_pulse_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close World Pulse details",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = NavyBorder.copy(alpha = 0.25f))

                when (state) {
                    is WorldPulseWeatherState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.4.dp,
                                color = PulseBlue
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Fetching live destination weather…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    is WorldPulseWeatherState.Unavailable -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF101D33),
                            border = BorderStroke(0.8.dp, PulseMuted.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = PulseMuted
                                    )
                                    Text(
                                        text = "Live data unavailable",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = state.reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PulseMuted
                                )
                                Text(
                                    text = "Tap the refresh icon above when connected to retrieve real weather and advisory status.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    is WorldPulseWeatherState.Live -> {
                        WorldPulseLiveDetailsContent(data = state.data, accent = accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldPulseLiveDetailsContent(
    data: WorldPulseWeatherSnapshot,
    accent: Color
) {
    val (wIcon, wTint) = weatherIconAndTint(data.weatherKind)

    // Weather Hero
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0F2039),
        border = BorderStroke(0.9.dp, NavyBorder.copy(alpha = 0.32f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = data.airportName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PulseBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = data.tempDisplay(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black
                        ).tabular(),
                        color = Color.White
                    )
                    Icon(
                        imageVector = wIcon,
                        contentDescription = data.conditionLabel,
                        tint = wTint,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "${data.conditionLabel} · Feels like ${data.feelsLikeDisplay()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = when (data.severity) {
                            WorldPulseSeverity.NORMAL -> Icons.Rounded.FlightLand
                            WorldPulseSeverity.ADVISORY -> Icons.Rounded.Info
                            WorldPulseSeverity.DISRUPTION -> Icons.Rounded.WarningAmber
                            WorldPulseSeverity.UNAVAILABLE -> Icons.Rounded.CloudOff
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when (data.severity) {
                            WorldPulseSeverity.NORMAL -> "NORMAL"
                            WorldPulseSeverity.ADVISORY -> "ADVISORY"
                            WorldPulseSeverity.DISRUPTION -> "ALERT"
                            WorldPulseSeverity.UNAVAILABLE -> "N/A"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        ),
                        color = accent
                    )
                }
            }
        }
    }

    // Airport Conditions Grid
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PulseMetricTile(
            icon = Icons.Rounded.Air,
            label = "WIND",
            value = data.windDisplay(),
            sub = "Gusts ${data.gustsDisplay()}",
            modifier = Modifier.weight(1f)
        )
        PulseMetricTile(
            icon = Icons.Rounded.WaterDrop,
            label = "HUMIDITY",
            value = "${data.humidityPercent}%",
            sub = if (data.precipitationMm > 0.0) "${String.format(java.util.Locale.US, "%.1f", data.precipitationMm)} mm rain" else "Dry air",
            modifier = Modifier.weight(1f)
        )
        PulseMetricTile(
            icon = Icons.Rounded.Visibility,
            label = "VISIBILITY",
            value = data.visibilityDisplay(),
            sub = data.timeZoneId.substringAfterLast('/'),
            modifier = Modifier.weight(1f)
        )
    }

    // Travel Advisories Card
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.36f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = data.travelStatusHeadline,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            data.advisories.forEach { advisory ->
                Text(
                    text = "• $advisory",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f)
                )
            }
        }
    }

    // Footer attribution & timestamp
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Source: Open-Meteo live observations",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = PulseMuted
        )
        Text(
            text = "Updated ${data.updatedTimeLabel()}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp).tabular(),
            color = Color.White.copy(alpha = 0.65f)
        )
    }
}

@Composable
private fun PulseMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0E1B30),
        border = BorderStroke(0.75.dp, NavyBorder.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PulseBlue,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = PulseMuted,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold
                ).tabular(),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
