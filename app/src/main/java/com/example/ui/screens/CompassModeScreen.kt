package com.example.ui.screens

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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private val CARDINAL_NAMES = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")

private fun azimuthToCardinal(azimuthDeg: Float): String {
    val norm = ((azimuthDeg % 360f) + 360f) % 360f
    val idx = ((norm + 11.25f) / 22.5f).toInt() % 16
    return CARDINAL_NAMES[idx]
}

private fun shortestAngleDelta(fromDeg: Float, toDeg: Float): Float {
    var diff = (toDeg - fromDeg) % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}

/**
 * High-precision, sensor-fused live animated compass using Android's Rotation Vector
 * (with Accelerometer + Magnetometer fallback), DisplayManager axis remapping,
 * GeomagneticField True/Magnetic North declination, circular low-pass smoothing,
 * 2-axis spirit level, magnetic interference detection (µT), and target bearing lock.
 */
@Composable
fun CompassModeScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val rotationVectorSensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    val accelSensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magnetSensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    val hasHardwareCompass = rotationVectorSensor != null || (accelSensor != null && magnetSensor != null)
    val activeSensorSourceLabel = when {
        rotationVectorSensor != null -> "Rotation Vector (Fused)"
        accelSensor != null && magnetSensor != null -> "Accel + Magnetometer"
        else -> "No Sensor"
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    var useTrueNorth by remember { mutableStateOf(true) }
    var declinationDeg by remember { mutableFloatStateOf(0f) }
    var hasDeclinationFix by remember { mutableStateOf(false) }
    var lastLat by remember { mutableDoubleStateOf(0.0) }
    var lastLon by remember { mutableDoubleStateOf(0.0) }

    var magneticAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var continuousDialDeg by remember { mutableFloatStateOf(0f) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var rollDeg by remember { mutableFloatStateOf(0f) }
    var fieldStrengthUt by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_NO_CONTACT) }
    var hasFirstReading by remember { mutableStateOf(false) }
    var lockedBearingDeg by remember { mutableStateOf<Float?>(null) }
    var showCalibrationHelp by remember { mutableStateOf(false) }
    var lastCardinalBucket by remember { mutableIntStateOf(-1) }

    // Fetch last known location for accurate GeomagneticField declination (True North)
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            try {
                val loc: Location? = lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                if (loc != null) {
                    lastLat = loc.latitude
                    lastLon = loc.longitude
                    val field = GeomagneticField(
                        loc.latitude.toFloat(),
                        loc.longitude.toFloat(),
                        loc.altitude.toFloat(),
                        System.currentTimeMillis()
                    )
                    declinationDeg = field.declination
                    hasDeclinationFix = true
                }
            } catch (_: SecurityException) {
            }
        }
    }

    // Real-time sensor fusion with DisplayManager rotation remapping and shortest-arc sin/cos smoothing
    DisposableEffect(sensorManager, rotationVectorSensor, accelSensor, magnetSensor) {
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        // Circular exponential moving average components to eliminate 359° ↔ 0° discontinuity
        var smoothedSin = 0.0
        var smoothedCos = 1.0
        var initializedHeading = false
        val headingAlpha = 0.14 // Responsive yet jitter-free
        val tiltAlpha = 0.18f
        val fluxAlpha = 0.15f

        fun remapAndExtract(baseMatrix: FloatArray) {
            val rotation = context.getSystemService(DisplayManager::class.java)
                ?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            if (!SensorManager.remapCoordinateSystem(baseMatrix, axisX, axisY, remappedMatrix)) return
            SensorManager.getOrientation(remappedMatrix, orientation)

            val rawAzimuthRad = orientation[0].toDouble()
            if (!initializedHeading) {
                smoothedSin = sin(rawAzimuthRad)
                smoothedCos = cos(rawAzimuthRad)
                initializedHeading = true
            } else {
                smoothedSin += headingAlpha * (sin(rawAzimuthRad) - smoothedSin)
                smoothedCos += headingAlpha * (cos(rawAzimuthRad) - smoothedCos)
            }
            val smoothDeg = ((Math.toDegrees(atan2(smoothedSin, smoothedCos)) + 360.0) % 360.0).toFloat()
            magneticAzimuthDeg = smoothDeg

            val rawPitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val rawRoll = Math.toDegrees(orientation[2].toDouble()).toFloat()
            pitchDeg += tiltAlpha * (rawPitch - pitchDeg)
            rollDeg += tiltAlpha * (rawRoll - rollDeg)
            hasFirstReading = true
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        remapAndExtract(rotationMatrix)
                        if (sensorAccuracy == SensorManager.SENSOR_STATUS_NO_CONTACT) {
                            sensorAccuracy = if (event.accuracy >= 0) event.accuracy else SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        val a = 0.2f
                        gravity[0] += a * (event.values[0] - gravity[0])
                        gravity[1] += a * (event.values[1] - gravity[1])
                        gravity[2] += a * (event.values[2] - gravity[2])
                        hasGravity = true
                        if (rotationVectorSensor == null && hasMag) {
                            if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                remapAndExtract(rotationMatrix)
                            }
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val mx = event.values[0]
                        val my = event.values[1]
                        val mz = event.values[2]
                        val magStrength = sqrt((mx * mx + my * my + mz * mz).toDouble()).toFloat()
                        fieldStrengthUt = if (fieldStrengthUt == 0f) magStrength else fieldStrengthUt + fluxAlpha * (magStrength - fieldStrengthUt)

                        val a = 0.2f
                        geomagnetic[0] += a * (mx - geomagnetic[0])
                        geomagnetic[1] += a * (my - geomagnetic[1])
                        geomagnetic[2] += a * (mz - geomagnetic[2])
                        hasMag = true
                        if (rotationVectorSensor == null && hasGravity) {
                            if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                remapAndExtract(rotationMatrix)
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    sensorAccuracy = accuracy
                }
            }
        }

        if (rotationVectorSensor != null) {
            sensorManager.registerListener(listener, rotationVectorSensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_GAME)
        }
        if (magnetSensor != null) {
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val effectiveAzimuthDeg = remember(magneticAzimuthDeg, useTrueNorth, declinationDeg, hasDeclinationFix) {
        val offset = if (useTrueNorth && hasDeclinationFix) declinationDeg else 0f
        ((magneticAzimuthDeg + offset) % 360f + 360f) % 360f
    }

    // Track continuous unwrapped dial angle so rotation never whips 359° -> 0°
    LaunchedEffect(effectiveAzimuthDeg, hasFirstReading) {
        if (!hasFirstReading) return@LaunchedEffect
        val target = -effectiveAzimuthDeg
        val currentMod = ((continuousDialDeg % 360f) + 360f) % 360f
        val targetMod = ((target % 360f) + 360f) % 360f
        val delta = shortestAngleDelta(currentMod, targetMod)
        continuousDialDeg += delta

        // Micro-haptic tick precisely when crossing N / E / S / W cardinal bearings
        val bucket = (((effectiveAzimuthDeg + 2.5f) % 360f) / 90f).toInt()
        val nearCardinal = (effectiveAzimuthDeg % 90f) < 2.5f || (effectiveAzimuthDeg % 90f) > 87.5f
        if (nearCardinal && bucket != lastCardinalBucket) {
            lastCardinalBucket = bucket
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val animatedDialAngle by androidx.compose.animation.core.animateFloatAsState(
        targetValue = continuousDialDeg,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "compass_dial_angle"
    )

    val isInterferenceDetected = fieldStrengthUt > 65f || (fieldStrengthUt in 1f..20f)
    val isLevelFlat = abs(pitchDeg) < 2.0f && abs(rollDeg) < 2.0f
    val accuracyLabel = when (sensorAccuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High Precision"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low · Calibrate"
        SensorManager.SENSOR_STATUS_UNRELIABLE -> "Unreliable"
        else -> if (hasHardwareCompass) "Waiting…" else "Unavailable"
    }
    val accuracyColor by animateColorAsState(
        targetValue = when {
            !hasHardwareCompass -> Color(0xFFEF4444)
            isInterferenceDetected || sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE -> Color(0xFFEF4444)
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW -> Color(0xFFF59E0B)
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> Color(0xFF10B981)
            else -> MaterialTheme.colorScheme.primary
        },
        label = "compass_accuracy_color"
    )

    // Continuous luminous pulse for radar sweep & outer compass ring glow
    val infTransition = rememberInfiniteTransition(label = "compass_live_anim")
    val glowPulse by infTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "compass_glow_pulse"
    )
    val radarSweepDeg by infTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "compass_sweep"
    )
    val figureEightPhase by infTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "figure_eight_phase"
    )

    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val cardBg = if (isLight) Color.White.copy(alpha = 0.88f) else Color(0xFF0E1420).copy(alpha = 0.88f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Readout + Accuracy / Sensor Status Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (hasFirstReading) "%.1f° %s".format(effectiveAzimuthDeg, azimuthToCardinal(effectiveAzimuthDeg)) else "— °",
                    style = MaterialTheme.typography.headlineLarge.tabular().copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        letterSpacing = (-0.6).sp
                    ),
                    color = onSurface,
                    modifier = Modifier.testTag("compass_heading_readout")
                )
                Text(
                    text = buildString {
                        append(if (useTrueNorth && hasDeclinationFix) "True North" else "Magnetic North")
                        if (hasDeclinationFix) {
                            val dir = if (declinationDeg >= 0f) "E" else "W"
                            append(" · Decl. %+.1f° %s".format(declinationDeg, dir))
                        }
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = onSurfaceVar,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = accuracyColor.copy(alpha = 0.14f),
                border = BorderStroke(0.9.dp, accuracyColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showCalibrationHelp = !showCalibrationHelp
                    }
                    .testTag("compass_accuracy_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH && !isInterferenceDetected) {
                            Icons.Rounded.CheckCircle
                        } else if (isInterferenceDetected || sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                            Icons.Outlined.WarningAmber
                        } else {
                            Icons.Outlined.Explore
                        },
                        contentDescription = "Sensor accuracy",
                        tint = accuracyColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isInterferenceDetected) "Interference" else accuracyLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = accuracyColor
                    )
                }
            }
        }

        // Animated Live Precision Compass Dial
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .aspectRatio(1f)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            val northCrimson = Color(0xFFEF4444)
            val levelEmerald = Color(0xFF10B981)
            val goldAccent = Color(0xFFFBBF24)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("compass_live_canvas")
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension * 0.46f
                val tickOuterR = outerR * 0.94f
                val innerGlassR = outerR * 0.50f

                // Ambient breathing halo glow behind the instrument
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.22f * glowPulse),
                            goldAccent.copy(alpha = 0.08f * glowPulse),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = outerR * 1.15f
                    ),
                    radius = outerR * 1.15f,
                    center = Offset(cx, cy)
                )

                // Main dark glass face / crisp light face
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isLight) {
                            listOf(Color.White, Color(0xFFEFF3F8), Color(0xFFE2E8F0))
                        } else {
                            listOf(Color(0xFF111827), Color(0xFF090E18), Color(0xFF04070D))
                        },
                        center = Offset(cx, cy),
                        radius = outerR
                    ),
                    radius = outerR,
                    center = Offset(cx, cy)
                )

                // Subtle rotating radar sweep arc inside the instrument glass
                rotate(degrees = radarSweepDeg, pivot = Offset(cx, cy)) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                primary.copy(alpha = 0.06f),
                                primary.copy(alpha = 0.20f)
                            ),
                            center = Offset(cx, cy)
                        ),
                        startAngle = 0f,
                        sweepAngle = 72f,
                        useCenter = true,
                        topLeft = Offset(cx - outerR * 0.92f, cy - outerR * 0.92f),
                        size = Size(outerR * 1.84f, outerR * 1.84f)
                    )
                }

                // Rotating outer compass bezel + ticks + N/E/S/W markers
                rotate(degrees = animatedDialAngle, pivot = Offset(cx, cy)) {
                    for (deg in 0 until 360 step 5) {
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val isMajor = deg % 30 == 0
                        val isCardinal = deg % 90 == 0
                        val isMid = deg % 15 == 0
                        val innerTickR = when {
                            isCardinal -> tickOuterR - outerR * 0.14f
                            isMajor -> tickOuterR - outerR * 0.10f
                            isMid -> tickOuterR - outerR * 0.065f
                            else -> tickOuterR - outerR * 0.038f
                        }
                        val sx = cx + (tickOuterR * cos(rad)).toFloat()
                        val sy = cy + (tickOuterR * sin(rad)).toFloat()
                        val ex = cx + (innerTickR * cos(rad)).toFloat()
                        val ey = cy + (innerTickR * sin(rad)).toFloat()

                        val strokeColor = when {
                            deg == 0 -> northCrimson
                            isCardinal -> onSurface
                            isMajor -> onSurface.copy(alpha = 0.85f)
                            else -> onSurfaceVar.copy(alpha = 0.42f)
                        }
                        val strokeW = when {
                            isCardinal -> 3.0.dp.toPx()
                            isMajor -> 2.0.dp.toPx()
                            else -> 1.0.dp.toPx()
                        }
                        drawLine(
                            color = strokeColor,
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }

                    // Glowing Magnetic North triangle pointer on bezel
                    val nTip = Offset(cx, cy - outerR * 0.88f)
                    val nLeft = Offset(cx - outerR * 0.052f, cy - outerR * 0.72f)
                    val nRight = Offset(cx + outerR * 0.052f, cy - outerR * 0.72f)
                    val northPath = Path().apply {
                        moveTo(nTip.x, nTip.y)
                        lineTo(nLeft.x, nLeft.y)
                        lineTo(nRight.x, nRight.y)
                        close()
                    }
                    drawPath(path = northPath, color = northCrimson)

                    // South counterweight arrow
                    val sTip = Offset(cx, cy + outerR * 0.86f)
                    val sLeft = Offset(cx - outerR * 0.042f, cy + outerR * 0.74f)
                    val sRight = Offset(cx + outerR * 0.042f, cy + outerR * 0.74f)
                    val southPath = Path().apply {
                        moveTo(sTip.x, sTip.y)
                        lineTo(sLeft.x, sLeft.y)
                        lineTo(sRight.x, sRight.y)
                        close()
                    }
                    drawPath(path = southPath, color = onSurfaceVar.copy(alpha = 0.65f))

                    // Locked Target Bearing marker on the rotating dial
                    lockedBearingDeg?.let { targetDeg ->
                        val tRad = Math.toRadians((targetDeg - 90f).toDouble())
                        val tx = cx + (outerR * 0.90f * cos(tRad)).toFloat()
                        val ty = cy + (outerR * 0.90f * sin(tRad)).toFloat()
                        drawCircle(
                            color = goldAccent.copy(alpha = 0.35f),
                            radius = 12.dp.toPx(),
                            center = Offset(tx, ty)
                        )
                        drawCircle(
                            color = goldAccent,
                            radius = 6.dp.toPx(),
                            center = Offset(tx, ty)
                        )
                    }
                }

                // Target bearing deviation guiding arc along the bezel
                lockedBearingDeg?.let { targetDeg ->
                    val diff = shortestAngleDelta(effectiveAzimuthDeg, targetDeg)
                    drawArc(
                        color = goldAccent.copy(alpha = 0.72f),
                        startAngle = -90f,
                        sweepAngle = diff,
                        useCenter = false,
                        topLeft = Offset(cx - outerR, cy - outerR),
                        size = Size(outerR * 2f, outerR * 2f),
                        style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Luminous outer precision bezel ring
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.85f),
                            goldAccent.copy(alpha = 0.45f),
                            primary.copy(alpha = 0.35f)
                        )
                    ),
                    radius = outerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx())
                )

                // Fixed lubber index line at 12 o'clock (device heading pointer)
                drawLine(
                    color = primary,
                    start = Offset(cx, cy - outerR - 8.dp.toPx()),
                    end = Offset(cx, cy - outerR + 12.dp.toPx()),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Inner spirit / bubble level ring
                val bubbleColor = if (isLevelFlat) levelEmerald else primary
                drawCircle(
                    color = onSurfaceVar.copy(alpha = 0.25f),
                    radius = innerGlassR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCrosshair(cx, cy, innerGlassR * 0.42f, onSurfaceVar.copy(alpha = 0.35f), 1.dp.toPx())
                drawCircle(
                    color = bubbleColor.copy(alpha = if (isLevelFlat) 0.55f else 0.32f),
                    radius = innerGlassR * 0.24f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.1.dp.toPx())
                )

                // Live 2D spirit level bubble position driven by pitch & roll
                val maxOffset = innerGlassR * 0.72f
                val bx = cx + ((rollDeg / 25f).coerceIn(-1f, 1f) * maxOffset)
                val by = cy + ((pitchDeg / 25f).coerceIn(-1f, 1f) * maxOffset)
                drawCircle(
                    color = bubbleColor.copy(alpha = 0.26f),
                    radius = 16.dp.toPx(),
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = bubbleColor,
                    radius = 9.dp.toPx(),
                    center = Offset(bx, by)
                )
            }

            // Crisp N / E / S / W cardinal letters rotating smoothly inside the dial
            val cardinalRadius = maxWidth * 0.305f
            listOf(
                Triple("N", 0f, northCrimson),
                Triple("E", 90f, onSurface),
                Triple("S", 180f, onSurfaceVar),
                Triple("W", 270f, onSurface)
            ).forEach { (letter, baseAngle, color) ->
                val totalRad = Math.toRadians((baseAngle + animatedDialAngle - 90f).toDouble())
                val ox = cardinalRadius * cos(totalRad).toFloat()
                val oy = cardinalRadius * sin(totalRad).toFloat()
                Text(
                    text = letter,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = if (letter == "N") 19.sp else 15.sp
                    ),
                    color = color,
                    modifier = Modifier.offset(x = ox, y = oy)
                )
            }
        }

        // Control pills: True/Magnetic North, GPS Declination, Lock Bearing
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (useTrueNorth) primary.copy(alpha = 0.16f) else cardBg,
                border = BorderStroke(0.9.dp, if (useTrueNorth) primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        useTrueNorth = !useTrueNorth
                    }
                    .testTag("compass_north_mode_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        tint = if (useTrueNorth) primary else onSurfaceVar,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (useTrueNorth) "True N" else "Mag N",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (useTrueNorth) primary else onSurface,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (lockedBearingDeg != null) Color(0xFFFBBF24).copy(alpha = 0.18f) else cardBg,
                border = BorderStroke(0.9.dp, if (lockedBearingDeg != null) Color(0xFFFBBF24) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        lockedBearingDeg = if (lockedBearingDeg != null) null else effectiveAzimuthDeg
                    }
                    .testTag("compass_lock_bearing_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (lockedBearingDeg != null) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                        contentDescription = null,
                        tint = if (lockedBearingDeg != null) Color(0xFFFBBF24) else onSurfaceVar,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = lockedBearingDeg?.let { "Lock ${it.roundToInt()}°" } ?: "Lock Bearing",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (lockedBearingDeg != null) Color(0xFFFBBF24) else onSurface,
                        maxLines = 1
                    )
                }
            }

            if (!hasLocationPermission) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = primary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                        .testTag("compass_enable_gps_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GPS",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Precision Telemetry Grid
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = cardBg,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryCell(
                        label = "Magnetic Field",
                        value = if (fieldStrengthUt > 0f) "%.1f µT".format(fieldStrengthUt) else "—",
                        highlight = if (isInterferenceDetected) Color(0xFFEF4444) else onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryCell(
                        label = "Pitch / Roll",
                        value = "%.1f° / %.1f°".format(pitchDeg, rollDeg),
                        highlight = if (isLevelFlat) Color(0xFF10B981) else onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryCell(
                        label = lockedBearingDeg?.let { "Deviation" } ?: "Declination",
                        value = lockedBearingDeg?.let {
                            val d = shortestAngleDelta(effectiveAzimuthDeg, it)
                            "%+.1f°".format(d)
                        } ?: if (hasDeclinationFix) "%+.1f°".format(declinationDeg) else "GPS Needed",
                        highlight = lockedBearingDeg?.let { Color(0xFFFBBF24) } ?: onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sensor: $activeSensorSourceLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = onSurfaceVar
                    )
                    Text(
                        text = if (isLevelFlat) "Level · Optimal" else "Hold flat for precision",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isLevelFlat) Color(0xFF10B981) else primary
                    )
                }
            }
        }

        // Expandable Calibration Guide with live figure-8 animation
        AnimatedVisibility(
            visible = showCalibrationHelp || isInterferenceDetected || !hasHardwareCompass,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (!hasHardwareCompass) Color(0xFFEF4444).copy(alpha = 0.14f) else cardBg,
                border = BorderStroke(
                    0.9.dp,
                    if (!hasHardwareCompass || isInterferenceDetected) Color(0xFFEF4444).copy(alpha = 0.5f)
                    else primary.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (hasHardwareCompass) {
                        Canvas(modifier = Modifier.size(64.dp, 40.dp)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val rx = size.width * 0.40f
                            val ry = size.height * 0.34f
                            val path = Path().apply {
                                for (i in 0..48) {
                                    val t = (i / 48.0) * 2.0 * PI
                                    val px = cx + (rx * sin(t)).toFloat()
                                    val py = cy + (ry * sin(2.0 * t) / 1.4).toFloat()
                                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                                }
                            }
                            drawPath(
                                path = path,
                                color = primary.copy(alpha = 0.45f),
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val dotX = cx + (rx * sin(figureEightPhase.toDouble())).toFloat()
                            val dotY = cy + (ry * sin(2.0 * figureEightPhase.toDouble()) / 1.4).toFloat()
                            drawCircle(color = primary, radius = 4.5.dp.toPx(), center = Offset(dotX, dotY))
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "No compass sensor",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!hasHardwareCompass) "Magnetometer Unavailable"
                            else if (isInterferenceDetected) "Magnetic Interference Detected"
                            else "Calibrate for Maximum Precision",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (!hasHardwareCompass || isInterferenceDetected) Color(0xFFEF4444) else onSurface
                        )
                        Text(
                            text = if (!hasHardwareCompass) {
                                "This device or emulator does not report a hardware magnetometer/rotation sensor."
                            } else {
                                "Move your phone gently in a figure-8 away from laptops, magnets, or metal cases."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVar,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(92.dp))
    }
}

private fun DrawScope.drawCrosshair(cx: Float, cy: Float, halfLen: Float, color: Color, strokeWidth: Float) {
    drawLine(color, Offset(cx - halfLen, cy), Offset(cx + halfLen, cy), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(cx, cy - halfLen), Offset(cx, cy + halfLen), strokeWidth, StrokeCap.Round)
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    highlight: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
            color = highlight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
