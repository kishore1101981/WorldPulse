package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.Location
import android.location.LocationManager
import android.view.Display
import android.view.Surface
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.tabular
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private val MINI_CARDINALS = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")

private fun miniCardinal(deg: Float): String {
    val norm = ((deg % 360f) + 360f) % 360f
    return MINI_CARDINALS[((norm + 11.25f) / 22.5f).toInt() % 16]
}

private fun miniShortestDelta(fromDeg: Float, toDeg: Float): Float {
    var diff = (toDeg - fromDeg) % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}

/**
 * Compact sensor-fused Live Compass Bento card for the Home cockpit page.
 * Uses Rotation Vector (with Accel + Magnetometer fallback), DisplayManager
 * axis remapping, GeomagneticField declination, circular sin/cos smoothing,
 * and a live 2D bubble level dot. Tap to open the full precision compass.
 */
@Composable
fun LiveCompassBentoCard(
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val rotationSensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    val accelSensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magSensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    val hasSensor = rotationSensor != null || (accelSensor != null && magSensor != null)

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var continuousDialDeg by remember { mutableFloatStateOf(0f) }
    var declinationDeg by remember { mutableFloatStateOf(0f) }
    var hasDeclination by remember { mutableStateOf(false) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var rollDeg by remember { mutableFloatStateOf(0f) }
    var fluxUt by remember { mutableFloatStateOf(0f) }
    var hasReading by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            try {
                val loc: Location? = lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                if (loc != null) {
                    val field = GeomagneticField(
                        loc.latitude.toFloat(),
                        loc.longitude.toFloat(),
                        loc.altitude.toFloat(),
                        System.currentTimeMillis()
                    )
                    declinationDeg = field.declination
                    hasDeclination = true
                }
            } catch (_: SecurityException) {
            }
        }
    }

    DisposableEffect(sensorManager, rotationSensor, accelSensor, magSensor) {
        val rotMatrix = FloatArray(9)
        val remapped = FloatArray(9)
        val orient = FloatArray(3)
        val grav = FloatArray(3)
        val mag = FloatArray(3)
        var hasGrav = false
        var hasMag = false
        var sSin = 0.0
        var sCos = 1.0
        var init = false
        val hAlpha = 0.16

        fun extract(matrix: FloatArray) {
            val rot = context.getSystemService(DisplayManager::class.java)
                ?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (ax, ay) = when (rot) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            if (!SensorManager.remapCoordinateSystem(matrix, ax, ay, remapped)) return
            SensorManager.getOrientation(remapped, orient)
            val rad = orient[0].toDouble()
            if (!init) {
                sSin = sin(rad)
                sCos = cos(rad)
                init = true
            } else {
                sSin += hAlpha * (sin(rad) - sSin)
                sCos += hAlpha * (cos(rad) - sCos)
            }
            azimuthDeg = ((Math.toDegrees(atan2(sSin, sCos)) + 360.0) % 360.0).toFloat()
            pitchDeg += 0.2f * (Math.toDegrees(orient[1].toDouble()).toFloat() - pitchDeg)
            rollDeg += 0.2f * (Math.toDegrees(orient[2].toDouble()).toFloat() - rollDeg)
            hasReading = true
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        extract(rotMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        grav[0] += 0.22f * (event.values[0] - grav[0])
                        grav[1] += 0.22f * (event.values[1] - grav[1])
                        grav[2] += 0.22f * (event.values[2] - grav[2])
                        hasGrav = true
                        if (rotationSensor == null && hasMag && SensorManager.getRotationMatrix(rotMatrix, null, grav, mag)) {
                            extract(rotMatrix)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val m = sqrt((event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2]).toDouble()).toFloat()
                        fluxUt = if (fluxUt == 0f) m else fluxUt + 0.15f * (m - fluxUt)
                        mag[0] += 0.22f * (event.values[0] - mag[0])
                        mag[1] += 0.22f * (event.values[1] - mag[1])
                        mag[2] += 0.22f * (event.values[2] - mag[2])
                        hasMag = true
                        if (rotationSensor == null && hasGrav && SensorManager.getRotationMatrix(rotMatrix, null, grav, mag)) {
                            extract(rotMatrix)
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (magSensor != null) {
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val trueAzimuth = remember(azimuthDeg, declinationDeg, hasDeclination) {
        val offset = if (hasDeclination) declinationDeg else 0f
        ((azimuthDeg + offset) % 360f + 360f) % 360f
    }

    LaunchedEffect(trueAzimuth, hasReading) {
        if (!hasReading) return@LaunchedEffect
        val target = -trueAzimuth
        val currMod = ((continuousDialDeg % 360f) + 360f) % 360f
        val targMod = ((target % 360f) + 360f) % 360f
        continuousDialDeg += miniShortestDelta(currMod, targMod)
    }

    val animatedDial by animateFloatAsState(
        targetValue = continuousDialDeg,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "home_compass_dial"
    )

    val inf = rememberInfiniteTransition(label = "home_compass_anim")
    val sweepDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "home_compass_sweep"
    )
    val glowPulse by inf.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "home_compass_glow"
    )

    val isLevel = abs(pitchDeg) < 2.5f && abs(rollDeg) < 2.5f
    val northRed = Color(0xFFEF4444)
    val levelGreen = Color(0xFF10B981)

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_card_compass")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Compass",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (!hasSensor) "N/A" else if (hasDeclination) "TRUE N" else "MAG N",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp
                    ),
                    color = if (!hasSensor) northRed else hudCyan
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Crisp Live Mini Animated Compass Dial
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.45f

                        // Glow ring
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(hudCyan.copy(alpha = 0.18f * glowPulse), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = r * 1.18f
                            ),
                            radius = r * 1.18f,
                            center = Offset(cx, cy)
                        )

                        // Rotating radar sweep
                        rotate(degrees = sweepDeg, pivot = Offset(cx, cy)) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color.Transparent, hudCyan.copy(alpha = 0.24f)),
                                    center = Offset(cx, cy)
                                ),
                                startAngle = 0f,
                                sweepAngle = 60f,
                                useCenter = true,
                                topLeft = Offset(cx - r * 0.92f, cy - r * 0.92f),
                                size = Size(r * 1.84f, r * 1.84f)
                            )
                        }

                        // Outer bezel ring
                        drawCircle(
                            color = hudCyan.copy(alpha = 0.45f),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.2.dp.toPx())
                        )

                        // Fixed lubber tick at top
                        drawLine(
                            color = hudGold,
                            start = Offset(cx, cy - r - 3.dp.toPx()),
                            end = Offset(cx, cy - r + 5.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        // Rotating ticks + crimson North tip needle
                        rotate(degrees = animatedDial, pivot = Offset(cx, cy)) {
                            for (d in 0 until 360 step 30) {
                                val rad = Math.toRadians((d - 90).toDouble())
                                val inner = if (d % 90 == 0) r * 0.72f else r * 0.82f
                                drawLine(
                                    color = if (d == 0) northRed else scheme.onSurface.copy(alpha = 0.55f),
                                    start = Offset(cx + (r * 0.96f * cos(rad)).toFloat(), cy + (r * 0.96f * sin(rad)).toFloat()),
                                    end = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                    strokeWidth = if (d % 90 == 0) 2.dp.toPx() else 1.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            val nPath = Path().apply {
                                moveTo(cx, cy - r * 0.76f)
                                lineTo(cx - r * 0.14f, cy - r * 0.16f)
                                lineTo(cx + r * 0.14f, cy - r * 0.16f)
                                close()
                            }
                            drawPath(nPath, northRed)

                            val sPath = Path().apply {
                                moveTo(cx, cy + r * 0.72f)
                                lineTo(cx - r * 0.11f, cy + r * 0.16f)
                                lineTo(cx + r * 0.11f, cy + r * 0.16f)
                                close()
                            }
                            drawPath(sPath, scheme.onSurfaceVariant.copy(alpha = 0.5f))
                        }

                        // Live 2D bubble level center dot
                        val bColor = if (isLevel) levelGreen else hudCyan
                        val bx = cx + ((rollDeg / 25f).coerceIn(-1f, 1f) * r * 0.28f)
                        val by = cy + ((pitchDeg / 25f).coerceIn(-1f, 1f) * r * 0.28f)
                        drawCircle(color = bColor, radius = 3.2.dp.toPx(), center = Offset(bx, by))
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (hasReading) "${trueAzimuth.roundToInt()}°" else "—°",
                        style = MaterialTheme.typography.titleLarge.tabular().copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        ),
                        color = scheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = if (hasReading) miniCardinal(trueAzimuth) else if (!hasSensor) "No sensor" else "Syncing",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (!hasSensor) northRed else hudGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLevel) "Level ✓" else if (fluxUt > 0f) "%.0f µT".format(fluxUt) else "Tap to expand",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (isLevel) levelGreen else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
