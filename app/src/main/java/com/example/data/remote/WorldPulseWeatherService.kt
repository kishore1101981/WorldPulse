package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

enum class WorldPulseSeverity(val label: String) {
    NORMAL("All systems normal"),
    ADVISORY("Weather advisory"),
    DISRUPTION("Airport disruption"),
    UNAVAILABLE("Status unavailable")
}

enum class WorldPulseWeatherKind {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    STORM,
    SNOW,
    UNKNOWN
}

data class WorldPulseWeatherSnapshot(
    val iata: String,
    val city: String,
    val country: String,
    val airportName: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val precipitationMm: Double,
    val visibilityMeters: Double?,
    val weatherCode: Int,
    val weatherKind: WorldPulseWeatherKind,
    val conditionLabel: String,
    val severity: WorldPulseSeverity,
    val travelStatusHeadline: String,
    val travelStatusDetail: String,
    val advisories: List<String>,
    val updatedAtMillis: Long,
    val timeZoneId: String
) {
    fun updatedTimeLabel(): String {
        val fmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
        return Instant.ofEpochMilli(updatedAtMillis)
            .atZone(ZoneId.systemDefault())
            .format(fmt)
    }

    fun tempDisplay(): String = "${temperatureC.roundToInt()}°C"
    fun feelsLikeDisplay(): String = "${apparentTemperatureC.roundToInt()}°C"
    fun windDisplay(): String = "${windSpeedKmh.roundToInt()} km/h"
    fun gustsDisplay(): String = "${windGustsKmh.roundToInt()} km/h"
    fun visibilityDisplay(): String {
        val vis = visibilityMeters ?: return "N/A"
        return if (vis >= 1000.0) {
            String.format(Locale.US, "%.1f km", vis / 1000.0)
        } else {
            "${vis.roundToInt()} m"
        }
    }
}

sealed interface WorldPulseWeatherState {
    data object Loading : WorldPulseWeatherState
    data class Live(val data: WorldPulseWeatherSnapshot) : WorldPulseWeatherState
    data class Unavailable(val iata: String, val city: String, val reason: String) : WorldPulseWeatherState
}

/**
 * Fetches real destination weather and WMO conditions from the keyless Open-Meteo API
 * and derives honest, rule-based aviation/travel advisories strictly from live measurements.
 * Never fabricates live weather or travel disruption data.
 */
object WorldPulseWeatherService {

    private const val CACHE_TTL_MS = 5 * 60 * 1000L
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 6_000

    private data class CacheEntry(
        val snapshot: WorldPulseWeatherSnapshot,
        val cachedAtMillis: Long
    )

    private val cache = ConcurrentHashMap<String, CacheEntry>()

    fun resolveAirport(iata: String): AirportMeta? {
        val clean = iata.trim().uppercase(Locale.ROOT)
        if (clean.isEmpty()) return null
        return LiveFlightRadarService.knownAirports.firstOrNull {
            it.iata.equals(clean, ignoreCase = true)
        }
    }

    fun cached(iata: String): WorldPulseWeatherSnapshot? {
        val key = iata.trim().uppercase(Locale.ROOT)
        val entry = cache[key] ?: return null
        return if (System.currentTimeMillis() - entry.cachedAtMillis <= CACHE_TTL_MS) {
            entry.snapshot
        } else {
            null
        }
    }

    suspend fun fetchDestinationWeather(
        iata: String,
        fallbackLat: Double? = null,
        fallbackLon: Double? = null,
        fallbackCity: String? = null,
        fallbackCountry: String? = null,
        forceRefresh: Boolean = false
    ): WorldPulseWeatherState = withContext(Dispatchers.IO) {
        val code = iata.trim().uppercase(Locale.ROOT)
        val airport = resolveAirport(code)
        val lat = airport?.lat ?: fallbackLat
        val lon = airport?.lon ?: fallbackLon
        val city = airport?.city ?: fallbackCity?.takeIf { it.isNotBlank() } ?: code.ifEmpty { "Destination" }
        val country = airport?.country ?: fallbackCountry.orEmpty()
        val airportName = airport?.name ?: if (code.isNotEmpty()) "$code Airport" else city

        if (lat == null || lon == null) {
            return@withContext WorldPulseWeatherState.Unavailable(
                iata = code.ifEmpty { "---" },
                city = city,
                reason = "Coordinates unavailable for $city"
            )
        }

        if (!forceRefresh && code.isNotEmpty()) {
            val hit = cached(code)
            if (hit != null) return@withContext WorldPulseWeatherState.Live(hit)
        }

        var conn: HttpURLConnection? = null
        try {
            val urlStr = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m,wind_gusts_10m,precipitation,visibility&timezone=auto",
                lat,
                lon
            )
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "WorldPulseAndroid/1.0")
            }

            if (conn.responseCode !in 200..299) {
                return@withContext WorldPulseWeatherState.Unavailable(
                    iata = code.ifEmpty { "---" },
                    city = city,
                    reason = "Weather service returned HTTP ${conn.responseCode}"
                )
            }

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val current = json.optJSONObject("current")
                ?: return@withContext WorldPulseWeatherState.Unavailable(
                    iata = code.ifEmpty { "---" },
                    city = city,
                    reason = "Incomplete weather response"
                )

            val tempC = current.optDouble("temperature_2m", Double.NaN)
            if (tempC.isNaN()) {
                return@withContext WorldPulseWeatherState.Unavailable(
                    iata = code.ifEmpty { "---" },
                    city = city,
                    reason = "Temperature reading unavailable"
                )
            }

            val apparentC = current.optDouble("apparent_temperature", tempC)
            val humidity = current.optInt("relative_humidity_2m", 0)
            val weatherCode = current.optInt("weather_code", -1)
            val windKmh = current.optDouble("wind_speed_10m", 0.0)
            val gustsKmh = current.optDouble("wind_gusts_10m", windKmh)
            val precipMm = current.optDouble("precipitation", 0.0)
            val visibilityM = if (current.has("visibility") && !current.isNull("visibility")) {
                current.optDouble("visibility", Double.NaN).takeIf { !it.isNaN() }
            } else {
                null
            }
            val tzId = json.optString("timezone").takeIf { it.isNotBlank() } ?: "UTC"

            val (kind, conditionLabel) = mapWmoWeatherCode(weatherCode)
            val advisoryResult = deriveTravelAdvisories(
                kind = kind,
                conditionLabel = conditionLabel,
                tempC = tempC,
                windKmh = windKmh,
                gustsKmh = gustsKmh,
                precipMm = precipMm,
                visibilityM = visibilityM
            )

            val now = System.currentTimeMillis()
            val snapshot = WorldPulseWeatherSnapshot(
                iata = code.ifEmpty { "---" },
                city = city,
                country = country,
                airportName = airportName,
                temperatureC = tempC,
                apparentTemperatureC = apparentC,
                humidityPercent = humidity,
                windSpeedKmh = windKmh,
                windGustsKmh = gustsKmh,
                precipitationMm = precipMm,
                visibilityMeters = visibilityM,
                weatherCode = weatherCode,
                weatherKind = kind,
                conditionLabel = conditionLabel,
                severity = advisoryResult.severity,
                travelStatusHeadline = advisoryResult.headline,
                travelStatusDetail = advisoryResult.detail,
                advisories = advisoryResult.items,
                updatedAtMillis = now,
                timeZoneId = tzId
            )

            if (code.isNotEmpty()) {
                cache[code] = CacheEntry(snapshot, now)
            }
            WorldPulseWeatherState.Live(snapshot)
        } catch (_: Exception) {
            WorldPulseWeatherState.Unavailable(
                iata = code.ifEmpty { "---" },
                city = city,
                reason = "Live weather temporarily unavailable"
            )
        } finally {
            conn?.disconnect()
        }
    }

    private data class AdvisorySummary(
        val severity: WorldPulseSeverity,
        val headline: String,
        val detail: String,
        val items: List<String>
    )

    private fun deriveTravelAdvisories(
        kind: WorldPulseWeatherKind,
        conditionLabel: String,
        tempC: Double,
        windKmh: Double,
        gustsKmh: Double,
        precipMm: Double,
        visibilityM: Double?
    ): AdvisorySummary {
        val items = mutableListOf<String>()
        var severity = WorldPulseSeverity.NORMAL

        if (kind == WorldPulseWeatherKind.STORM) {
            severity = WorldPulseSeverity.DISRUPTION
            items += "Active thunderstorm conditions reported; expect possible ground stops or holding delays."
        }
        if (gustsKmh >= 65.0 || windKmh >= 48.0) {
            severity = WorldPulseSeverity.DISRUPTION
            items += "Strong surface winds (${windKmh.roundToInt()} km/h, gusts ${gustsKmh.roundToInt()} km/h) may affect approach timing."
        } else if (gustsKmh >= 42.0 || windKmh >= 30.0) {
            if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
            items += "Moderate crosswinds or gusts (${gustsKmh.roundToInt()} km/h) around the airport corridor."
        }

        if (visibilityM != null) {
            when {
                visibilityM < 800.0 -> {
                    severity = WorldPulseSeverity.DISRUPTION
                    items += "Very low visibility (${visibilityM.roundToInt()} m); low-visibility procedures likely."
                }
                visibilityM < 3000.0 -> {
                    if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
                    items += "Reduced visibility (${String.format(Locale.US, "%.1f", visibilityM / 1000.0)} km) reported."
                }
            }
        } else if (kind == WorldPulseWeatherKind.FOG) {
            if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
            items += "Fog or mist reported at destination; check live gate status before departure."
        }

        if (kind == WorldPulseWeatherKind.SNOW) {
            severity = if (precipMm >= 2.0) WorldPulseSeverity.DISRUPTION else WorldPulseSeverity.ADVISORY
            items += "Snowfall reported ($conditionLabel); allow extra buffer for de-icing and transit."
        } else if (kind == WorldPulseWeatherKind.RAIN && precipMm >= 5.0) {
            if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
            items += "Heavy rainfall (${String.format(Locale.US, "%.1f", precipMm)} mm/h) may slow ground operations."
        } else if (kind == WorldPulseWeatherKind.RAIN) {
            if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
            items += "Light to moderate precipitation ($conditionLabel) in the destination area."
        }

        if (tempC >= 42.0) {
            if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
            items += "Extreme heat (${tempC.roundToInt()}°C); stay hydrated and expect warm tarmac conditions."
        } else if (tempC <= -8.0) {
            if (severity == WorldPulseSeverity.NORMAL) severity = WorldPulseSeverity.ADVISORY
            items += "Sub-freezing conditions (${tempC.roundToInt()}°C); dress warmly for arrival transit."
        }

        if (items.isEmpty()) {
            items += "Current live weather observations show favorable visibility and wind conditions for arrivals."
            return AdvisorySummary(
                severity = WorldPulseSeverity.NORMAL,
                headline = "All systems normal",
                detail = "Clear travel weather",
                items = items
            )
        }

        val headline = when (severity) {
            WorldPulseSeverity.DISRUPTION -> "Airport disruption"
            WorldPulseSeverity.ADVISORY -> "Weather advisory"
            else -> "All systems normal"
        }
        val detail = when (severity) {
            WorldPulseSeverity.DISRUPTION -> "Monitor live alerts"
            WorldPulseSeverity.ADVISORY -> "Check route buffer"
            else -> "Destination overview"
        }

        return AdvisorySummary(
            severity = severity,
            headline = headline,
            detail = detail,
            items = items
        )
    }

    private fun mapWmoWeatherCode(code: Int): Pair<WorldPulseWeatherKind, String> = when (code) {
        0 -> WorldPulseWeatherKind.CLEAR to "Clear skies"
        1 -> WorldPulseWeatherKind.CLEAR to "Mostly clear"
        2 -> WorldPulseWeatherKind.PARTLY_CLOUDY to "Partly cloudy"
        3 -> WorldPulseWeatherKind.CLOUDY to "Overcast"
        45, 48 -> WorldPulseWeatherKind.FOG to "Foggy"
        51, 53, 55 -> WorldPulseWeatherKind.RAIN to "Drizzle"
        56, 57 -> WorldPulseWeatherKind.RAIN to "Freezing drizzle"
        61 -> WorldPulseWeatherKind.RAIN to "Light rain"
        63 -> WorldPulseWeatherKind.RAIN to "Moderate rain"
        65 -> WorldPulseWeatherKind.RAIN to "Heavy rain"
        66, 67 -> WorldPulseWeatherKind.RAIN to "Freezing rain"
        71, 73, 75, 77 -> WorldPulseWeatherKind.SNOW to "Snowfall"
        80, 81 -> WorldPulseWeatherKind.RAIN to "Rain showers"
        82 -> WorldPulseWeatherKind.RAIN to "Heavy showers"
        85, 86 -> WorldPulseWeatherKind.SNOW to "Snow showers"
        95 -> WorldPulseWeatherKind.STORM to "Thunderstorm"
        96, 99 -> WorldPulseWeatherKind.STORM to "Severe storm"
        else -> WorldPulseWeatherKind.UNKNOWN to "Conditions N/A"
    }
}
