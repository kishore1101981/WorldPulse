package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.example.BuildConfig
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AirportMeta
import com.example.data.remote.DistanceUnit
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.ui.theme.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan

enum class FlightMapLayer(val label: String) {
    DARK_RADAR("Dark"),
    TERRAIN("Terrain"),
    SATELLITE("Satellite"),
    STREET("Street")
}

internal object SlippyTileCache {
    private val cache = object : LruCache<String, ImageBitmap>(140) {}

    fun get(key: String): ImageBitmap? = cache.get(key)

    suspend fun loadTile(layer: FlightMapLayer, z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "${layer.name}_$z/$x/$y"
        cache.get(key)?.let { return it }

        if (layer == FlightMapLayer.DARK_RADAR) {
            return withContext(Dispatchers.IO) {
                // 1. Keyless ArcGIS World Dark Gray Base + high-contrast brightened Reference city/road labels
                val baseBmp = downloadBitmap(
                    "https://services.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Dark_Gray_Base/MapServer/tile/$z/$y/$x",
                    preferredConfig = Bitmap.Config.ARGB_8888
                )
                if (baseBmp != null) {
                    val out = baseBmp.copy(Bitmap.Config.ARGB_8888, true) ?: baseBmp
                    if (out !== baseBmp) {
                        baseBmp.recycle()
                    }
                    val refBmp = downloadBitmap(
                        "https://services.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Dark_Gray_Reference/MapServer/tile/$z/$y/$x",
                        preferredConfig = Bitmap.Config.ARGB_8888
                    )
                    if (refBmp != null && out.isMutable) {
                        val boostPaint = android.graphics.Paint().apply {
                            isFilterBitmap = true
                            colorFilter = android.graphics.ColorMatrixColorFilter(
                                android.graphics.ColorMatrix(
                                    floatArrayOf(
                                        1.75f, 0f, 0f, 0f, 48f,
                                        0f, 1.75f, 0f, 0f, 52f,
                                        0f, 0f, 1.85f, 0f, 60f,
                                        0f, 0f, 0f, 1.20f, 0f
                                    )
                                )
                            )
                        }
                        android.graphics.Canvas(out).drawBitmap(refBmp, 0f, 0f, boostPaint)
                        refBmp.recycle()
                    } else {
                        refBmp?.recycle()
                    }
                    val img = out.asImageBitmap()
                    cache.put(key, img)
                    return@withContext img
                }

                // 2. Zero-key OpenStreetMap fallback rendered into high-contrast Nothing OS dark radar tone
                val osmBmp = downloadBitmap(
                    "https://tile.openstreetmap.org/$z/$x/$y.png",
                    preferredConfig = Bitmap.Config.ARGB_8888
                )
                if (osmBmp != null) {
                    val darkOsm = toDarkMonochromeBitmap(osmBmp)
                    val img = darkOsm.asImageBitmap()
                    cache.put(key, img)
                    return@withContext img
                }

                // 3. Keyless ArcGIS World Street Map darkened as final resilience fallback
                val arcStreetBmp = downloadBitmap(
                    "https://services.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/$z/$y/$x",
                    preferredConfig = Bitmap.Config.ARGB_8888
                )
                if (arcStreetBmp != null) {
                    val darkStreet = toDarkMonochromeBitmap(arcStreetBmp)
                    val img = darkStreet.asImageBitmap()
                    cache.put(key, img)
                    return@withContext img
                }
                null
            }
        }

        val urls = when (layer) {
            FlightMapLayer.DARK_RADAR -> emptyList()
            FlightMapLayer.TERRAIN -> listOf(
                "https://tile.opentopomap.org/$z/$x/$y.png",
                "https://services.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/$z/$y/$x",
                "https://tile.openstreetmap.org/$z/$x/$y.png"
            )
            FlightMapLayer.SATELLITE -> listOf(
                "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x",
                "https://tile.openstreetmap.org/$z/$x/$y.png"
            )
            FlightMapLayer.STREET -> listOf(
                "https://tile.openstreetmap.org/$z/$x/$y.png",
                "https://services.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/$z/$y/$x"
            )
        }

        return withContext(Dispatchers.IO) {
            for (url in urls) {
                val bmp = downloadBitmap(url)
                if (bmp != null) {
                    val img = bmp.asImageBitmap()
                    cache.put(key, img)
                    return@withContext img
                }
            }
            null
        }
    }

    private fun toDarkMonochromeBitmap(source: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(out)
        val paint = android.graphics.Paint()
        val invertContrast = android.graphics.ColorMatrix(
            floatArrayOf(
                -0.90f, 0f, 0f, 0f, 234f,
                0f, -0.90f, 0f, 0f, 236f,
                0f, 0f, -0.88f, 0f, 242f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val desat = android.graphics.ColorMatrix().apply { setSaturation(0.18f) }
        desat.preConcat(invertContrast)
        paint.colorFilter = android.graphics.ColorMatrixColorFilter(desat)
        canvas.drawBitmap(source, 0f, 0f, paint)
        source.recycle()
        return out
    }

    private fun downloadBitmap(
        urlString: String,
        preferredConfig: Bitmap.Config = Bitmap.Config.RGB_565
    ): Bitmap? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("User-Agent", "WorldPulse/${BuildConfig.VERSION_NAME} (OpenMap Radar; https://worldpulse.app)")
            }
            if (conn.responseCode in 200..299) {
                val opts = BitmapFactory.Options().apply {
                    inPreferredConfig = preferredConfig
                }
                conn.inputStream.use { BitmapFactory.decodeStream(it, null, opts) }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}

internal data class GeoPoint(val latitude: Double, val longitude: Double)

internal fun sampleGreatCircleLatLngs(
    lat1Deg: Double,
    lon1Deg: Double,
    lat2Deg: Double,
    lon2Deg: Double,
    steps: Int = 48
): List<GeoPoint> {
    val lat1 = Math.toRadians(lat1Deg)
    val lon1 = Math.toRadians(lon1Deg)
    val lat2 = Math.toRadians(lat2Deg)
    val lon2 = Math.toRadians(lon2Deg)

    val x1 = cos(lat1) * cos(lon1)
    val y1 = cos(lat1) * sin(lon1)
    val z1 = sin(lat1)
    val x2 = cos(lat2) * cos(lon2)
    val y2 = cos(lat2) * sin(lon2)
    val z2 = sin(lat2)

    val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
    val omega = atan2(sqrt((1.0 - dot * dot).coerceAtLeast(0.0)), dot)
    if (omega < 1e-4) {
        return listOf(GeoPoint(lat1Deg, lon1Deg), GeoPoint(lat2Deg, lon2Deg))
    }
    val sinOmega = sin(omega)
    return (0..steps).map { i ->
        val f = i.toDouble() / steps
        val a = sin((1.0 - f) * omega) / sinOmega
        val b = sin(f * omega) / sinOmega
        val x = a * x1 + b * x2
        val y = a * y1 + b * y2
        val z = a * z1 + b * z2
        GeoPoint(
            Math.toDegrees(atan2(z, sqrt(x * x + y * y))),
            Math.toDegrees(atan2(y, x))
        )
    }
}

internal fun lonToWorldX(lon: Double, zoom: Double): Double =
    ((lon + 180.0) / 360.0) * 256.0 * 2.0.pow(zoom)

internal fun latToWorldY(lat: Double, zoom: Double): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    val mercN = ln(tan(rad) + 1.0 / cos(rad))
    return ((1.0 - mercN / PI) / 2.0) * 256.0 * 2.0.pow(zoom)
}

internal fun worldXToLon(worldX: Double, zoom: Double): Double =
    (worldX / (256.0 * 2.0.pow(zoom))) * 360.0 - 180.0

internal fun worldYToLat(worldY: Double, zoom: Double): Double {
    val n = PI - 2.0 * PI * (worldY / (256.0 * 2.0.pow(zoom)))
    return Math.toDegrees(atan2(sinh(n), 1.0)).coerceIn(-85.0511, 85.0511)
}

internal fun computeAutoFitZoom(
    minLat: Double,
    maxLat: Double,
    minLon: Double,
    maxLon: Double,
    widthPx: Float,
    heightPx: Float
): Float {
    if (widthPx <= 0f || heightPx <= 0f) return 4.2f
    val lonSpan = max(abs(maxLon - minLon), 1.2)
    val yMin = latToWorldY(maxLat, 0.0)
    val yMax = latToWorldY(minLat, 0.0)
    val yFracSpan = max(abs(yMax - yMin) / 256.0, 0.005)
    val xFracSpan = max(lonSpan / 360.0, 0.005)

    val zoomX = log2((widthPx * 0.72) / (256.0 * xFracSpan))
    val zoomY = log2((heightPx * 0.64) / (256.0 * yFracSpan))
    return min(zoomX, zoomY).toFloat().coerceIn(2.0f, 9.0f)
}

@Composable
fun FlightRouteMapViewport(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    totalLiveCount: Int,
    isRefreshing: Boolean,
    hasCustomWallpaper: Boolean,
    distanceUnit: DistanceUnit = DistanceUnit.KM,
    nowMillis: Long = System.currentTimeMillis(),
    lastFetchedAtMillis: Long = 0L,
    allFlights: List<LiveAircraftFlight> = emptyList(),
    onSelectFlight: ((LiveAircraftFlight) -> Unit)? = null,
    isFullscreen: Boolean = false,
    onMaximize: (() -> Unit)? = null,
    onMinimize: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val route = featured?.route
    val originMetaFallback = remember(route?.originIata) {
        route?.originIata?.let { code ->
            LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(code, ignoreCase = true) }
        }
    }
    val destMetaFallback = remember(route?.destinationIata) {
        route?.destinationIata?.let { code ->
            LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(code, ignoreCase = true) }
        }
    }
    val resolvedOriginLat = route?.originLat ?: originMetaFallback?.lat
    val resolvedOriginLon = route?.originLon ?: originMetaFallback?.lon
    val resolvedDestLat = route?.destinationLat ?: destMetaFallback?.lat
    val resolvedDestLon = route?.destinationLon ?: destMetaFallback?.lon

    val hasRouteCoords = route != null && resolvedOriginLat != null && resolvedOriginLon != null &&
        resolvedDestLat != null && resolvedDestLon != null
    val progress = remember(featured, nowMillis) { featured?.routeProgress() }

    val originLat = if (hasRouteCoords) resolvedOriginLat ?: airport.lat else airport.lat
    val originLon = if (hasRouteCoords) resolvedOriginLon ?: airport.lon else airport.lon
    val originLabel = if (hasRouteCoords) route?.originIata ?: airport.iata else airport.iata

    val destLat = if (hasRouteCoords) resolvedDestLat ?: airport.lat else (featured?.latitude ?: airport.lat)
    val destLon = if (hasRouteCoords) resolvedDestLon ?: airport.lon else (featured?.longitude ?: airport.lon)
    val destLabel = if (hasRouteCoords) route?.destinationIata ?: airport.iata else (featured?.iataCode ?: airport.iata)

    val livePos = remember(featured?.hex, featured?.latitude, featured?.longitude, nowMillis, lastFetchedAtMillis) {
        featured?.interpolatedLatLon(nowMillis, lastFetchedAtMillis)
    }
    val planeLat = livePos?.first ?: featured?.latitude ?: ((originLat + destLat) / 2.0)
    val planeLon = livePos?.second ?: featured?.longitude ?: ((originLon + destLon) / 2.0)

    val gcPoints = remember(originLat, originLon, destLat, destLon) {
        sampleGreatCircleLatLngs(originLat, originLon, destLat, destLon, steps = 54)
    }

    val flownFrac = (progress?.fraction ?: 0.5f).coerceIn(0f, 1f)
    val flownCount = max(2, (gcPoints.size * flownFrac).toInt())
    val flownPoints = remember(gcPoints, flownCount) { gcPoints.take(flownCount) }
    val remainingPoints = remember(gcPoints, flownCount) {
        if (flownCount >= gcPoints.size) listOf(gcPoints.last()) else gcPoints.drop(flownCount - 1)
    }
    val heading = featured?.headingDeg?.toFloat() ?: 0f

    Box(modifier = modifier.clipToBounds()) {
        SlippyFlightTerrainMap(
            airport = airport,
            featured = featured,
            allFlights = allFlights,
            distanceUnit = distanceUnit,
            nowMillis = nowMillis,
            lastFetchedAtMillis = lastFetchedAtMillis,
            originLat = originLat,
            originLon = originLon,
            originLabel = originLabel,
            destLat = destLat,
            destLon = destLon,
            destLabel = destLabel,
            planeLat = planeLat,
            planeLon = planeLon,
            hasRouteCoords = hasRouteCoords,
            gcPoints = gcPoints,
            flownPoints = flownPoints,
            remainingPoints = remainingPoints,
            heading = heading,
            isFullscreen = isFullscreen,
            onSelectFlight = onSelectFlight,
            onMaximize = onMaximize,
            onMinimize = onMinimize
        )
    }
}

@Composable
private fun SlippyFlightTerrainMap(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    allFlights: List<LiveAircraftFlight>,
    distanceUnit: DistanceUnit,
    nowMillis: Long,
    lastFetchedAtMillis: Long,
    originLat: Double,
    originLon: Double,
    originLabel: String,
    destLat: Double,
    destLon: Double,
    destLabel: String,
    planeLat: Double,
    planeLon: Double,
    hasRouteCoords: Boolean,
    gcPoints: List<GeoPoint>,
    flownPoints: List<GeoPoint>,
    remainingPoints: List<GeoPoint>,
    heading: Float,
    isFullscreen: Boolean = false,
    onSelectFlight: ((LiveAircraftFlight) -> Unit)? = null,
    onMaximize: (() -> Unit)? = null,
    onMinimize: (() -> Unit)? = null
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    val infiniteTransition = rememberInfiniteTransition(label = "nothing_radar_pulse")
    val flowPhasePx by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "route_flow"
    )
    val radarPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_ping"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color(0xFF07080A))
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val minLat = min(min(originLat, destLat), planeLat)
        val maxLat = max(max(originLat, destLat), planeLat)
        val minLon = min(min(originLon, destLon), planeLon)
        val maxLon = max(max(originLon, destLon), planeLon)

        val autoZoom = remember(minLat, maxLat, minLon, maxLon, widthPx, heightPx) {
            if (hasRouteCoords) {
                computeAutoFitZoom(minLat, maxLat, minLon, maxLon, widthPx, heightPx)
            } else {
                5.4f
            }
        }
        val autoCenterLat = remember(minLat, maxLat, planeLat, hasRouteCoords) {
            if (hasRouteCoords) (minLat + maxLat) / 2.0 else planeLat
        }
        val autoCenterLon = remember(minLon, maxLon, planeLon, hasRouteCoords) {
            if (hasRouteCoords) (minLon + maxLon) / 2.0 else planeLon
        }

        var centerLat by remember(airport.iata) { mutableStateOf(autoCenterLat) }
        var centerLon by remember(airport.iata) { mutableStateOf(autoCenterLon) }
        var zoomFloat by remember(airport.iata) { mutableFloatStateOf(autoZoom) }
        var tileTick by remember { mutableIntStateOf(0) }

        LaunchedEffect(featured?.hex, hasRouteCoords, originLat, originLon, destLat, destLon) {
            centerLat = autoCenterLat
            centerLon = autoCenterLon
            zoomFloat = autoZoom
        }

        val latestFlights by rememberUpdatedState(allFlights)
        val latestOnSelect by rememberUpdatedState(onSelectFlight)
        val latestNowMillis by rememberUpdatedState(nowMillis)
        val latestFetchedMillis by rememberUpdatedState(lastFetchedAtMillis)

        val tileZoomShift = remember(density.density) { computeDensityTileZoomShift(density.density) }
        val tileZoom = (zoomFloat - tileZoomShift).roundToInt().coerceIn(2, 14)
        val tileDisplayPx = (256.0 * 2.0.pow((zoomFloat - tileZoom).toDouble())).toFloat()
        val nTiles = 1 shl tileZoom
        val cityLabels = remember(airport.city) { WorldCityLabelDirectory.allCities(airport) }

        val centerWorldX = lonToWorldX(centerLon, zoomFloat.toDouble())
        val centerWorldY = latToWorldY(centerLat, zoomFloat.toDouble())

        val minTx = floor((centerWorldX - widthPx / 2.0) / tileDisplayPx).toInt() - 1
        val maxTx = floor((centerWorldX + widthPx / 2.0) / tileDisplayPx).toInt() + 1
        val minTy = floor((centerWorldY - heightPx / 2.0) / tileDisplayPx).toInt().coerceAtLeast(0)
        val maxTy = floor((centerWorldY + heightPx / 2.0) / tileDisplayPx).toInt().coerceAtMost(nTiles - 1)

        LaunchedEffect(tileZoom, minTx, maxTx, minTy, maxTy) {
            coroutineScope {
                val jobs = buildList {
                    for (ty in minTy..maxTy) {
                        for (tx in minTx..maxTx) {
                            val wrappedTx = ((tx % nTiles) + nTiles) % nTiles
                            add(async {
                                if (SlippyTileCache.loadTile(FlightMapLayer.DARK_RADAR, tileZoom, wrappedTx, ty) != null) {
                                    tileTick++
                                }
                            })
                        }
                    }
                }
                jobs.awaitAll()
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val callback = latestOnSelect ?: return@detectTapGestures
                        val cWorldX = lonToWorldX(centerLon, zoomFloat.toDouble())
                        val cWorldY = latToWorldY(centerLat, zoomFloat.toDouble())
                        val hit = latestFlights.mapNotNull { fl ->
                            val pos = fl.interpolatedLatLon(latestNowMillis, latestFetchedMillis)
                            val fLat = pos?.first ?: fl.latitude ?: return@mapNotNull null
                            val fLon = pos?.second ?: fl.longitude ?: return@mapNotNull null
                            val wx = lonToWorldX(fLon, zoomFloat.toDouble())
                            val wy = latToWorldY(fLat, zoomFloat.toDouble())
                            val sx = widthPx / 2f + (wx - cWorldX).toFloat()
                            val sy = heightPx / 2f + (wy - cWorldY).toFloat()
                            val dist = hypot(tapOffset.x - sx, tapOffset.y - sy)
                            if (dist <= 54f) fl to dist else null
                        }.minByOrNull { it.second }?.first
                        if (hit != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            callback(hit)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val nextZoom = (zoomFloat + ln(zoomChange.toDouble()).toFloat() / ln(2f)).coerceIn(2.0f, 15.0f)
                        val curCenterX = lonToWorldX(centerLon, nextZoom.toDouble()) - pan.x
                        val curCenterY = latToWorldY(centerLat, nextZoom.toDouble()) - pan.y
                        val totalWorldPx = 256.0 * 2.0.pow(nextZoom.toDouble())
                        centerLon = worldXToLon(curCenterX, nextZoom.toDouble()).let { lon ->
                            when {
                                lon > 180.0 -> lon - 360.0
                                lon < -180.0 -> lon + 360.0
                                else -> lon
                            }
                        }
                        centerLat = worldYToLat(curCenterY.coerceIn(0.0, totalWorldPx), nextZoom.toDouble())
                        zoomFloat = nextZoom
                    }
                }
        ) {
            @Suppress("UNUSED_VARIABLE")
            val redrawTrigger = tileTick

            fun project(lat: Double, lon: Double): Offset {
                val wx = lonToWorldX(lon, zoomFloat.toDouble())
                val wy = latToWorldY(lat, zoomFloat.toDouble())
                return Offset(
                    x = size.width / 2f + (wx - centerWorldX).toFloat(),
                    y = size.height / 2f + (wy - centerWorldY).toFloat()
                )
            }

            // 1. Dark Google Maps-style tiles (roads, borders, coastlines & labeled cities)
            val drawTilePx = ceil(tileDisplayPx).toInt() + 1
            for (ty in minTy..maxTy) {
                for (tx in minTx..maxTx) {
                    val wrappedTx = ((tx % nTiles) + nTiles) % nTiles
                    val left = (size.width / 2f + tx * tileDisplayPx - centerWorldX).toFloat()
                    val top = (size.height / 2f + ty * tileDisplayPx - centerWorldY).toFloat()
                    val tileBitmap = SlippyTileCache.get("${FlightMapLayer.DARK_RADAR.name}_$tileZoom/$wrappedTx/$ty")
                    if (tileBitmap != null) {
                        drawImage(
                            image = tileBitmap,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(drawTilePx, drawTilePx)
                        )
                    } else {
                        drawRect(
                            color = Color(0xFF0B0C10),
                            topLeft = Offset(left, top),
                            size = Size(drawTilePx.toFloat(), drawTilePx.toFloat())
                        )
                    }
                }
            }

            // Light obsidian contrast veil so monochrome overlays pop cleanly
            drawRect(color = Color.Black.copy(alpha = 0.06f))

            // 1b. Crisp zoom-adaptive city labels (ultra-clear even at 1–25 km scale)
            drawCrispCityLabels(
                textMeasurer = textMeasurer,
                cities = cityLabels,
                zoomFloat = zoomFloat,
                project = ::project
            )

            // 2. Nearby live aircraft moving across airspace (Nothing stark white + dark outline)
            val jetPath = Path()
            allFlights.take(120).forEach { fl ->
                if (fl.callsign == featured?.callsign) return@forEach
                val pos = fl.interpolatedLatLon(nowMillis, lastFetchedAtMillis)
                val lat = pos?.first ?: fl.latitude ?: return@forEach
                val lon = pos?.second ?: fl.longitude ?: return@forEach
                val pt = project(lat, lon)
                if (pt.x < -30f || pt.x > size.width + 30f || pt.y < -30f || pt.y > size.height + 30f) return@forEach
                val rot = fl.headingDeg?.toFloat() ?: 0f
                val t = fl.aircraftType.uppercase(Locale.ROOT)
                val sizeDp = when {
                    t.contains("777") || t.contains("787") || t.contains("747") ||
                        t.contains("350") || t.contains("380") || t.contains("330") || t.contains("340") -> 10.2f
                    t.contains("ATR") || t.contains("Q400") || t.contains("DH8") ||
                        t.contains("CRJ") || t.contains("E17") || t.contains("E19") || t.contains("C17") -> 6.8f
                    else -> 8.5f
                }
                val s = sizeDp.dp.toPx()
                jetPath.reset()
                jetPath.moveTo(pt.x, pt.y - s * 1.12f)
                jetPath.lineTo(pt.x + s * 0.20f, pt.y - s * 0.30f)
                jetPath.lineTo(pt.x + s * 1.04f, pt.y + s * 0.22f)
                jetPath.lineTo(pt.x + s * 1.04f, pt.y + s * 0.44f)
                jetPath.lineTo(pt.x + s * 0.20f, pt.y + s * 0.22f)
                jetPath.lineTo(pt.x + s * 0.14f, pt.y + s * 0.72f)
                jetPath.lineTo(pt.x + s * 0.46f, pt.y + s * 0.96f)
                jetPath.lineTo(pt.x + s * 0.46f, pt.y + s * 1.10f)
                jetPath.lineTo(pt.x, pt.y + s * 0.94f)
                jetPath.lineTo(pt.x - s * 0.46f, pt.y + s * 1.10f)
                jetPath.lineTo(pt.x - s * 0.46f, pt.y + s * 0.96f)
                jetPath.lineTo(pt.x - s * 0.14f, pt.y + s * 0.72f)
                jetPath.lineTo(pt.x - s * 0.20f, pt.y + s * 0.22f)
                jetPath.lineTo(pt.x - s * 1.04f, pt.y + s * 0.44f)
                jetPath.lineTo(pt.x - s * 1.04f, pt.y + s * 0.22f)
                jetPath.lineTo(pt.x - s * 0.20f, pt.y - s * 0.30f)
                jetPath.close()
                rotate(degrees = rot, pivot = pt) {
                    drawPath(jetPath, color = Color.Black.copy(alpha = 0.78f), style = Stroke(width = 1.6.dp.toPx()))
                    drawPath(jetPath, color = Color(0xFFEAECEF))
                }
            }

            // 3. Featured route: animated white dotted remaining track + solid crisp white flown arc
            if (featured != null) {
                val animatedDash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), -flowPhasePx)
                val remainOffsets = (remainingPoints.ifEmpty { gcPoints }).map { project(it.latitude, it.longitude) }
                if (remainOffsets.size >= 2) {
                    val remainPath = Path().apply {
                        moveTo(remainOffsets.first().x, remainOffsets.first().y)
                        for (i in 1 until remainOffsets.size) lineTo(remainOffsets[i].x, remainOffsets[i].y)
                    }
                    drawPath(
                        path = remainPath,
                        color = Color.Black.copy(alpha = 0.55f),
                        style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = remainPath,
                        color = Color.White.copy(alpha = 0.74f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, pathEffect = animatedDash)
                    )
                }

                val flownOffsets = flownPoints.map { project(it.latitude, it.longitude) }
                if (flownOffsets.size >= 2) {
                    val flownPath = Path().apply {
                        moveTo(flownOffsets.first().x, flownOffsets.first().y)
                        for (i in 1 until flownOffsets.size) lineTo(flownOffsets[i].x, flownOffsets[i].y)
                    }
                    drawPath(
                        path = flownPath,
                        color = Color.Black.copy(alpha = 0.62f),
                        style = Stroke(width = 5.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = flownPath,
                        color = Color.White,
                        style = Stroke(width = 3.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            // 4. Origin & Destination Nothing OS airport labels
            val originPt = project(originLat, originLon)
            drawAirportLabel(
                textMeasurer = textMeasurer,
                center = originPt,
                code = originLabel,
                bgColor = Color(0xFF0C0D10),
                textColor = Color.White
            )
            if (hasRouteCoords) {
                val destPt = project(destLat, destLon)
                drawAirportLabel(
                    textMeasurer = textMeasurer,
                    center = destPt,
                    code = destLabel,
                    bgColor = Color(0xFF0C0D10),
                    textColor = Color.White,
                    pinDotColor = Color(0xFFEF4444)
                )
            }

            // 5. Featured active aircraft with Nothing Red pulsing beacon & crisp label
            val planePt = project(planeLat, planeLon)
            val pulseRadius = (11f + radarPulse * 15f).dp.toPx()
            drawCircle(
                color = Color(0xFFEF4444).copy(alpha = (1f - radarPulse) * 0.55f),
                radius = pulseRadius,
                center = planePt,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = Color(0xFFEF4444).copy(alpha = 0.16f),
                radius = 14.dp.toPx(),
                center = planePt
            )
            rotate(degrees = heading, pivot = planePt) {
                val s = 11.2.dp.toPx()
                val jet = Path().apply {
                    moveTo(planePt.x, planePt.y - s * 1.12f)
                    lineTo(planePt.x + s * 0.22f, planePt.y - s * 0.32f)
                    lineTo(planePt.x + s * 1.05f, planePt.y + s * 0.24f)
                    lineTo(planePt.x + s * 1.05f, planePt.y + s * 0.48f)
                    lineTo(planePt.x + s * 0.22f, planePt.y + s * 0.24f)
                    lineTo(planePt.x + s * 0.16f, planePt.y + s * 0.72f)
                    lineTo(planePt.x + s * 0.48f, planePt.y + s * 0.96f)
                    lineTo(planePt.x + s * 0.48f, planePt.y + s * 1.12f)
                    lineTo(planePt.x, planePt.y + s * 0.96f)
                    lineTo(planePt.x - s * 0.48f, planePt.y + s * 1.12f)
                    lineTo(planePt.x - s * 0.48f, planePt.y + s * 0.96f)
                    lineTo(planePt.x - s * 0.16f, planePt.y + s * 0.72f)
                    lineTo(planePt.x - s * 0.22f, planePt.y + s * 0.24f)
                    lineTo(planePt.x - s * 1.05f, planePt.y + s * 0.48f)
                    lineTo(planePt.x - s * 1.05f, planePt.y + s * 0.24f)
                    lineTo(planePt.x - s * 0.22f, planePt.y - s * 0.32f)
                    close()
                }
                drawPath(jet, color = Color(0xFF07080A), style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round))
                drawPath(jet, color = Color.White)
            }

            if (featured != null) {
                val flLabel = featured.altitudeFeet?.let { if (it <= 0) "GND" else "FL${it / 100}" } ?: ""
                val spdLabel = featured.groundSpeedKmh?.let { distanceUnit.formatSpeed(it) } ?: ""
                val tag = listOf(featured.iataCode, flLabel, spdLabel).filter { it.isNotBlank() }.joinToString(" · ")
                val measured = textMeasurer.measure(
                    tag,
                    style = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                )
                val boxW = measured.size.width + 12.dp.toPx()
                val boxH = measured.size.height + 5.dp.toPx()
                val bx = (planePt.x + 13.dp.toPx()).coerceIn(6f, (size.width - boxW - 6f).coerceAtLeast(6f))
                val by = (planePt.y - boxH / 2f).coerceIn(6f, (size.height - boxH - 6f).coerceAtLeast(6f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.26f),
                    topLeft = Offset(bx - 1f, by - 1f),
                    size = Size(boxW + 2f, boxH + 2f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF0B0C10).copy(alpha = 0.90f),
                    topLeft = Offset(bx, by),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(bx + 6.dp.toPx(), by + 2.5.dp.toPx())
                )
            }
        }

        // Bottom-left minimalist Nothing OS scale pill
        val metersPerPixel = (156543.03392 * cos(Math.toRadians(centerLat))) / 2.0.pow(zoomFloat.toDouble())
        val barWidthPx = with(density) { 64.dp.toPx() }.toDouble()
        val rawKm = (metersPerPixel * barWidthPx) / 1000.0
        val scaleKm = computeReadableScaleBarKm(rawKm)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0B0C10).copy(alpha = 0.88f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)) {
                Text(
                    text = distanceUnit.formatDistance(scaleKm),
                    style = MaterialTheme.typography.labelSmall.tabular().copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .size(width = 64.dp, height = 2.dp)
                        .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(1.dp))
                )
            }
        }

        // Bottom-right minimalist Nothing OS map controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MapOverlayControlButton(
                icon = Icons.Outlined.MyLocation,
                contentDescription = "Fit full route",
                onClick = {
                    centerLat = autoCenterLat
                    centerLon = autoCenterLon
                    zoomFloat = autoZoom
                }
            )
            MapOverlayControlButton(
                icon = Icons.Outlined.Remove,
                contentDescription = "Zoom out",
                onClick = { zoomFloat = (zoomFloat - 0.8f).coerceAtLeast(2.0f) }
            )
            MapOverlayControlButton(
                icon = Icons.Outlined.Add,
                contentDescription = "Zoom in",
                onClick = { zoomFloat = (zoomFloat + 0.8f).coerceAtMost(15.0f) }
            )
            if (!isFullscreen && onMaximize != null) {
                MapOverlayControlButton(
                    icon = Icons.Rounded.Fullscreen,
                    contentDescription = "Maximize radar map",
                    onClick = onMaximize,
                    modifier = Modifier.testTag("hero_map_maximize_button")
                )
            } else if (isFullscreen && onMinimize != null) {
                MapOverlayControlButton(
                    icon = Icons.Rounded.FullscreenExit,
                    contentDescription = "Minimize radar map",
                    onClick = onMinimize,
                    modifier = Modifier.testTag("hero_map_minimize_button")
                )
            }
        }
    }
}

@Composable
private fun MapOverlayControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0D0E12).copy(alpha = 0.90f),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAirportLabel(
    textMeasurer: TextMeasurer,
    center: Offset,
    code: String,
    bgColor: Color,
    textColor: Color,
    pinDotColor: Color = Color.White
) {
    drawCircle(color = Color.Black, radius = 4.6.dp.toPx(), center = center)
    drawCircle(color = pinDotColor, radius = 3.1.dp.toPx(), center = center)

    val measured = textMeasurer.measure(
        code,
        style = TextStyle(color = textColor, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
    )
    val padX = 6.dp.toPx()
    val padY = 2.5.dp.toPx()
    val w = measured.size.width + padX * 2f
    val h = measured.size.height + padY * 2f
    val lx = (center.x - w / 2f).coerceIn(4f, (size.width - w - 4f).coerceAtLeast(4f))
    val ly = (center.y - h - 7.dp.toPx()).coerceIn(4f, (size.height - h - 4f).coerceAtLeast(4f))

    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(lx - 1f, ly - 1f),
        size = Size(w + 2f, h + 2f),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawRoundRect(
        color = bgColor,
        topLeft = Offset(lx, ly),
        size = Size(w, h),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawText(measured, topLeft = Offset(lx + padX, ly + padY))
}
