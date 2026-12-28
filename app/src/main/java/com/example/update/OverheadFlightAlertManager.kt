package com.example.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.data.remote.LiveRadarResult
import com.example.widget.WidgetDataBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Candidate aircraft detected flying overhead within the user's configured alert radius.
 */
data class OverheadFlightCandidate(
    val flight: LiveAircraftFlight,
    val distanceKm: Double
)

/**
 * Detects live airborne flights flying above the user's current location on radar
 * and dispatches rich notifications with flight details (callsign, airline, route,
 * altitude, speed, heading, aircraft type, and distance).
 *
 * Uses a dedicated high-importance notification channel separate from the pinned
 * ongoing Live Flight Alert chip so manual pins are never overwritten.
 */
object OverheadFlightAlertManager {

    const val PREFS_NAME = "worldpulse_overhead_alerts"
    const val KEY_ENABLED = "enabled"
    const val KEY_RADIUS_KM = "radius_km"
    const val KEY_NOTIFIED_MAP = "notified_hex_map_json"
    const val KEY_LAST_CHECK_MS = "last_check_ms"

    const val CHANNEL_ID = "worldpulse_overhead_flights"
    const val JOB_ID_OVERHEAD_CHECK = 8841
    const val NOTIFICATION_ID_BASE = 8800

    const val DEFAULT_RADIUS_KM = 25
    val RADIUS_OPTIONS_KM = listOf(10, 25, 50)

    const val MIN_ALTITUDE_FEET = 500
    const val MAX_ALERTS_PER_CHECK = 2
    const val COOLDOWN_MS = 45L * 60_000L
    const val PERIODIC_INTERVAL_MS = 15L * 60_000L

    private const val DEEP_LINK_FLIGHTS = "quickpocket://mode/flights"

    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) {
            schedulePeriodicChecks(context, forceReschedule = true)
        } else {
            cancelPeriodicChecks(context)
        }
        WidgetDataBridge.refreshOverheadWidget(context)
    }

    fun getRadiusKm(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_RADIUS_KM, DEFAULT_RADIUS_KM)
            .takeIf { it in RADIUS_OPTIONS_KM } ?: DEFAULT_RADIUS_KM
    }

    fun setRadiusKm(context: Context, radiusKm: Int) {
        val valid = radiusKm.takeIf { it in RADIUS_OPTIONS_KM } ?: DEFAULT_RADIUS_KM
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_RADIUS_KM, valid).apply()
        WidgetDataBridge.refreshOverheadWidget(context)
    }

    fun getLastCheckMillis(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_LAST_CHECK_MS, 0L)
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasNotificationPermission(context: Context): Boolean =
        FlightLiveAlertNotifier.hasNotificationPermission(context)

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Overhead Flight Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when an airborne flight passes above your current location on radar."
                    enableLights(true)
                    lightColor = Color.parseColor("#38BDF8")
                    enableVibration(true)
                    setShowBadge(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun schedulePeriodicChecks(context: Context, forceReschedule: Boolean = false) {
        if (!isEnabled(context)) return
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        if (!forceReschedule && scheduler.allPendingJobs.any { it.id == JOB_ID_OVERHEAD_CHECK }) {
            return
        }
        val component = ComponentName(context, OverheadFlightJobService::class.java)
        val info = JobInfo.Builder(JOB_ID_OVERHEAD_CHECK, component)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPeriodic(PERIODIC_INTERVAL_MS)
            .setPersisted(true)
            .build()
        runCatching { scheduler.schedule(info) }
    }

    fun cancelPeriodicChecks(context: Context) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        runCatching { scheduler.cancel(JOB_ID_OVERHEAD_CHECK) }
    }

    /**
     * Pure selection function: returns closest newly detected airborne flights within
     * [radiusKm] of ([userLat], [userLon]) that haven't triggered an alert inside [cooldownMs].
     */
    fun selectNewOverheadFlights(
        flights: List<LiveAircraftFlight>,
        userLat: Double,
        userLon: Double,
        radiusKm: Int,
        notifiedAtByHex: Map<String, Long>,
        nowMs: Long,
        cooldownMs: Long = COOLDOWN_MS,
        minAltitudeFeet: Int = MIN_ALTITUDE_FEET,
        maxAlerts: Int = MAX_ALERTS_PER_CHECK
    ): List<OverheadFlightCandidate> {
        if (radiusKm <= 0 || maxAlerts <= 0) return emptyList()
        val maxDist = radiusKm.toDouble()
        return flights
            .asSequence()
            .filter { it.status == LiveFlightStatus.IN_AIR }
            .filter { (it.altitudeFeet ?: 0) >= minAltitudeFeet }
            .map { flight ->
                val distKm = if (flight.latitude != null && flight.longitude != null) {
                    LiveFlightRadarService.haversineKm(
                        userLat,
                        userLon,
                        flight.latitude,
                        flight.longitude
                    )
                } else {
                    flight.distanceKm.toDouble()
                }
                OverheadFlightCandidate(flight = flight, distanceKm = distKm)
            }
            .filter { it.distanceKm <= maxDist }
            .filter { candidate ->
                val key = candidate.flight.hex.trim().uppercase(Locale.ROOT)
                val lastNotified = notifiedAtByHex[key]
                key.isNotBlank() && (lastNotified == null || (nowMs - lastNotified) >= cooldownMs)
            }
            .sortedBy { it.distanceKm }
            .take(maxAlerts)
            .toList()
    }

    fun pruneExpiredCooldowns(
        notifiedAtByHex: Map<String, Long>,
        nowMs: Long,
        cooldownMs: Long = COOLDOWN_MS
    ): Map<String, Long> = notifiedAtByHex.filterValues { timestamp ->
        (nowMs - timestamp) < cooldownMs
    }

    fun compassDirection(headingDeg: Int?): String {
        if (headingDeg == null) return ""
        val normalized = ((headingDeg % 360) + 360) % 360
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = ((normalized + 22.5) / 45.0).toInt() % 8
        return dirs[idx]
    }

    fun formatFlightNotificationContent(
        flight: LiveAircraftFlight,
        distanceKm: Double
    ): Pair<String, String> {
        val code = flight.iataCode.ifBlank { flight.callsign }.ifBlank { flight.hex.uppercase(Locale.ROOT) }
        val distLabel = if (distanceKm < 10.0) {
            String.format(Locale.US, "%.1f km", distanceKm)
        } else {
            "${distanceKm.roundToInt()} km"
        }
        val title = "Flight $code overhead · $distLabel"

        val lines = mutableListOf<String>()
        val airlineText = flight.airline.takeIf { it.isNotBlank() && !it.startsWith("Carrier ") }
            ?: flight.callsign.ifBlank { "Live Aircraft" }
        val route = flight.route
        val routeLine = if (route != null) {
            "$airlineText · ${route.codePair} (${route.cityPair})"
        } else {
            "$airlineText · En route overhead"
        }
        lines += routeLine

        val telemetry = mutableListOf<String>()
        flight.altitudeFeet?.let { alt ->
            telemetry += "${String.format(Locale.US, "%,d", alt)} ft"
        }
        flight.groundSpeedKmh?.let { speed ->
            telemetry += "${String.format(Locale.US, "%,d", speed)} km/h"
        }
        flight.headingDeg?.let { hdg ->
            val dir = compassDirection(hdg)
            telemetry += if (dir.isNotEmpty()) "Hdg $hdg° $dir" else "Hdg $hdg°"
        }
        telemetry += "$distLabel away"
        lines += telemetry.joinToString(" · ")

        val airframeParts = mutableListOf<String>()
        flight.aircraftType.takeIf { it.isNotBlank() && !it.equals("Unknown", ignoreCase = true) }
            ?.let { airframeParts += it }
        flight.registration.takeIf { it.isNotBlank() }?.let { airframeParts += it }
        if (flight.isCargo) airframeParts += "Cargo"
        if (airframeParts.isNotEmpty()) {
            lines += airframeParts.joinToString(" · ")
        }

        return title to lines.joinToString("\n")
    }

    /**
     * Evaluates an already-fetched radar snapshot (e.g. from the live Flight Radar screen)
     * and posts notifications for newly detected overhead flights.
     */
    suspend fun evaluateAndNotify(
        context: Context,
        userLat: Double,
        userLon: Double,
        flights: List<LiveAircraftFlight>
    ): Int = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        if (!isEnabled(appContext) || !hasNotificationPermission(appContext)) return@withContext 0

        val nowMs = System.currentTimeMillis()
        val radiusKm = getRadiusKm(appContext)
        val notifiedMap = pruneExpiredCooldowns(readNotifiedMap(appContext), nowMs).toMutableMap()
        val candidates = selectNewOverheadFlights(
            flights = flights,
            userLat = userLat,
            userLon = userLon,
            radiusKm = radiusKm,
            notifiedAtByHex = notifiedMap,
            nowMs = nowMs
        )
        if (candidates.isEmpty()) {
            writeNotifiedMap(appContext, notifiedMap)
            recordLastCheck(appContext, nowMs)
            return@withContext 0
        }

        var sentCount = 0
        for (candidate in candidates) {
            var enriched = candidate.flight
            if (enriched.route == null && enriched.callsign.isNotBlank()) {
                val route = runCatching {
                    LiveFlightRadarService.fetchRouteForCallsign(enriched.callsign)
                }.getOrNull()
                if (route != null) {
                    enriched = enriched.copy(
                        route = route,
                        airline = route.officialAirline?.takeIf { it.isNotBlank() } ?: enriched.airline
                    )
                }
            }
            if (postOverheadNotification(appContext, enriched, candidate.distanceKm)) {
                val key = enriched.hex.trim().uppercase(Locale.ROOT)
                notifiedMap[key] = nowMs
                sentCount++
            }
            if (candidate == candidates.first()) {
                val (title, bigText) = formatFlightNotificationContent(enriched, candidate.distanceKm)
                val lines = bigText.lines()
                val oIata = enriched.route?.originIata.orEmpty()
                val dIata = enriched.route?.destinationIata.orEmpty()
                val schedLabel = if (oIata.isNotBlank() && dIata.isNotBlank()) "DEP ($oIata) ➔ ARR ($dIata)" else ""
                WidgetDataBridge.saveOverheadFlight(
                    context = appContext,
                    title = title,
                    route = lines.getOrElse(0) { "" },
                    telemetry = lines.drop(1).joinToString(" · "),
                    updatedAtMillis = nowMs,
                    departureAirport = oIata,
                    arrivalAirport = dIata,
                    scheduleLabel = schedLabel
                )
            }
        }
        writeNotifiedMap(appContext, notifiedMap)
        recordLastCheck(appContext, nowMs)
        sentCount
    }

    /**
     * Runs a lightweight background radar check using the device's most recent known location
     * without requiring background location permission.
     */
    suspend fun checkOverheadNow(context: Context): Int = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        if (!isEnabled(appContext)) return@withContext 0
        if (!hasNotificationPermission(appContext) || !hasLocationPermission(appContext)) {
            return@withContext 0
        }
        val location = getBestLastKnownLocation(appContext) ?: return@withContext 0
        val radiusKm = getRadiusKm(appContext)
        val radiusNm = ceil(radiusKm / 1.852).toInt().coerceIn(10, 40)

        return@withContext when (
            val result = LiveFlightRadarService.fetchLiveTraffic(
                lat = location.latitude,
                lon = location.longitude,
                radiusNm = radiusNm
            )
        ) {
            is LiveRadarResult.Success -> {
                evaluateAndNotify(
                    context = appContext,
                    userLat = location.latitude,
                    userLon = location.longitude,
                    flights = result.flights
                )
            }
            is LiveRadarResult.Error -> 0
        }
    }

    private fun getBestLastKnownLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = try {
                lm.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            } catch (_: Exception) {
                null
            }
            if (loc != null && (best == null || loc.time > best.time)) {
                best = loc
            }
        }
        return best
    }

    private fun postOverheadNotification(
        context: Context,
        flight: LiveAircraftFlight,
        distanceKm: Double
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val (title, bigText) = formatFlightNotificationContent(flight, distanceKm)
        val summaryLine = bigText.lineSequence().firstOrNull() ?: bigText

        val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(DEEP_LINK_FLIGHTS), context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val notifId = NOTIFICATION_ID_BASE + abs(flight.hex.hashCode() % 100)
        val openPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subText = buildString {
            append("Overhead Radar")
            flight.callsign.takeIf { it.isNotBlank() }?.let { append(" · $it") }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_worldpulse)
            .setSubText(subText)
            .setContentTitle(title)
            .setContentText(summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText).setBigContentTitle(title))
            .setColor(Color.parseColor("#38BDF8"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notification)
        return true
    }

    private fun readNotifiedMap(context: Context): Map<String, Long> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTIFIED_MAP, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            val map = HashMap<String, Long>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = json.optLong(key, 0L)
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun writeNotifiedMap(context: Context, map: Map<String, Long>) {
        val json = JSONObject()
        map.forEach { (hex, ts) -> json.put(hex, ts) }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_NOTIFIED_MAP, json.toString()).apply()
    }

    private fun recordLastCheck(context: Context, nowMs: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_LAST_CHECK_MS, nowMs).apply()
    }
}
