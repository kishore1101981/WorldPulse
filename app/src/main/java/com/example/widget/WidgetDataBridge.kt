package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import java.util.Locale

/**
 * Lightweight SharedPreferences bridge syncing live FX rates and pinned flight info
 * into the Flight, Currency Converter, and World Time home-screen AppWidgets.
 */
object WidgetDataBridge {
    private const val PREFS_NAME = "worldpulse_widget_bridge"
    private const val KEY_HOME_CURRENCY = "home_currency"
    private const val KEY_FOREIGN_CURRENCY = "foreign_currency"
    private const val KEY_UNIT_RATE = "unit_rate"
    private const val KEY_RATE_SOURCE = "rate_source"
    private const val KEY_FLIGHT_TITLE = "flight_title"
    private const val KEY_FLIGHT_SUBTITLE = "flight_subtitle"
    private const val KEY_FLIGHT_BADGE = "flight_badge"
    private const val KEY_OVERHEAD_TITLE = "overhead_title"
    private const val KEY_OVERHEAD_ROUTE = "overhead_route"
    private const val KEY_OVERHEAD_TELEMETRY = "overhead_telemetry"
    private const val KEY_OVERHEAD_UPDATED_MS = "overhead_updated_ms"
    private const val KEY_FLIGHT_DEP_TIME = "flight_dep_time"
    private const val KEY_FLIGHT_ARR_TIME = "flight_arr_time"
    private const val KEY_FLIGHT_DEP_AIRPORT = "flight_dep_airport"
    private const val KEY_FLIGHT_ARR_AIRPORT = "flight_arr_airport"
    private const val KEY_FLIGHT_SCHEDULE = "flight_schedule"
    private const val KEY_OVERHEAD_DEP_TIME = "overhead_dep_time"
    private const val KEY_OVERHEAD_ARR_TIME = "overhead_arr_time"
    private const val KEY_OVERHEAD_SCHEDULE = "overhead_schedule"

    data class CurrencyWidgetSnapshot(
        val foreignCode: String,
        val homeCode: String,
        val rateText: String,
        val subtitle: String
    )

    data class FlightWidgetSnapshot(
        val title: String,
        val subtitle: String,
        val badge: String,
        val departureTime: String = "",
        val arrivalTime: String = "",
        val departureAirport: String = "",
        val arrivalAirport: String = "",
        val scheduleLabel: String = ""
    )

    data class OverheadWidgetSnapshot(
        val title: String,
        val route: String,
        val telemetry: String,
        val updatedAtMillis: Long,
        val departureTime: String = "",
        val arrivalTime: String = "",
        val departureAirport: String = "",
        val arrivalAirport: String = "",
        val scheduleLabel: String = ""
    )

    fun saveCurrencyRate(
        context: Context,
        foreignCode: String,
        homeCode: String,
        unitRate: Double,
        sourceLabel: String
    ) {
        if (unitRate <= 0.0 || !unitRate.isFinite()) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FOREIGN_CURRENCY, foreignCode.uppercase(Locale.US))
            .putString(KEY_HOME_CURRENCY, homeCode.uppercase(Locale.US))
            .putFloat(KEY_UNIT_RATE, unitRate.toFloat())
            .putString(KEY_RATE_SOURCE, sourceLabel)
            .apply()
        refreshWidget(context, CurrencyWidgetProvider::class.java)
    }

    fun readCurrencySnapshot(context: Context): CurrencyWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val foreign = prefs.getString(KEY_FOREIGN_CURRENCY, "USD") ?: "USD"
        val home = prefs.getString(KEY_HOME_CURRENCY, "INR") ?: "INR"
        val rate = prefs.getFloat(KEY_UNIT_RATE, 0f).toDouble()
        val source = prefs.getString(KEY_RATE_SOURCE, "").orEmpty()
        return if (rate > 0.0) {
            val formatted = if (rate >= 100.0) {
                String.format(Locale.US, "%.2f", rate)
            } else {
                String.format(Locale.US, "%.4f", rate)
            }
            CurrencyWidgetSnapshot(
                foreignCode = foreign,
                homeCode = home,
                rateText = "1 $foreign = $formatted $home",
                subtitle = if (source.isNotBlank()) "Synced · $source · Tap to convert" else "Tap to open converter"
            )
        } else {
            CurrencyWidgetSnapshot(
                foreignCode = foreign,
                homeCode = home,
                rateText = "Open Currency Converter",
                subtitle = "Tap to sync live exchange rates"
            )
        }
    }

    fun saveFlightSnapshot(
        context: Context,
        title: String,
        subtitle: String,
        badge: String = "LIVE",
        departureTime: String = "",
        arrivalTime: String = "",
        departureAirport: String = "",
        arrivalAirport: String = "",
        scheduleLabel: String = ""
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val computedSchedule = scheduleLabel.ifBlank {
            if (departureTime.isNotBlank() && arrivalTime.isNotBlank()) {
                val depLoc = if (departureAirport.isNotBlank()) " ($departureAirport)" else ""
                val arrLoc = if (arrivalAirport.isNotBlank()) " ($arrivalAirport)" else ""
                "DEP $departureTime$depLoc ➔ ARR $arrivalTime$arrLoc"
            } else ""
        }
        val previous = runCatching {
            val array = org.json.JSONArray(prefs.getString("recent_flights", "[]"))
            (0 until array.length()).mapNotNull { array.optJSONObject(it) }
        }.getOrDefault(emptyList())
        val recent = org.json.JSONArray()
        val currentObj = org.json.JSONObject()
            .put("title", title)
            .put("subtitle", subtitle)
            .put("badge", badge)
            .put("departureTime", departureTime)
            .put("arrivalTime", arrivalTime)
            .put("departureAirport", departureAirport)
            .put("arrivalAirport", arrivalAirport)
            .put("scheduleLabel", computedSchedule)
        recent.put(currentObj)
        previous.filter { it.optString("title") != title }.take(9).forEach { recent.put(it) }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("recent_flights", recent.toString())
            .putString(KEY_FLIGHT_TITLE, title)
            .putString(KEY_FLIGHT_SUBTITLE, subtitle)
            .putString(KEY_FLIGHT_BADGE, badge)
            .putString(KEY_FLIGHT_DEP_TIME, departureTime)
            .putString(KEY_FLIGHT_ARR_TIME, arrivalTime)
            .putString(KEY_FLIGHT_DEP_AIRPORT, departureAirport)
            .putString(KEY_FLIGHT_ARR_AIRPORT, arrivalAirport)
            .putString(KEY_FLIGHT_SCHEDULE, computedSchedule)
            .apply()
        refreshWidget(context, FlightWidgetProvider::class.java)
    }

    fun readRecentFlights(context: Context): List<FlightWidgetSnapshot> = runCatching {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val array = org.json.JSONArray(prefs.getString("recent_flights", "[]"))
        (0 until array.length()).mapNotNull { index ->
            array.optJSONObject(index)?.let {
                FlightWidgetSnapshot(
                    title = it.optString("title"),
                    subtitle = it.optString("subtitle"),
                    badge = it.optString("badge"),
                    departureTime = it.optString("departureTime", ""),
                    arrivalTime = it.optString("arrivalTime", ""),
                    departureAirport = it.optString("departureAirport", ""),
                    arrivalAirport = it.optString("arrivalAirport", ""),
                    scheduleLabel = it.optString("scheduleLabel", "")
                )
            }
        }
    }.getOrDefault(emptyList())

    fun readFlightSnapshot(context: Context): FlightWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dep = prefs.getString(KEY_FLIGHT_DEP_TIME, "").orEmpty()
        val arr = prefs.getString(KEY_FLIGHT_ARR_TIME, "").orEmpty()
        val depAir = prefs.getString(KEY_FLIGHT_DEP_AIRPORT, "").orEmpty()
        val arrAir = prefs.getString(KEY_FLIGHT_ARR_AIRPORT, "").orEmpty()
        val sched = prefs.getString(KEY_FLIGHT_SCHEDULE, "").orEmpty()
        return FlightWidgetSnapshot(
            title = prefs.getString(KEY_FLIGHT_TITLE, "Live Flight Radar") ?: "Live Flight Radar",
            subtitle = prefs.getString(KEY_FLIGHT_SUBTITLE, "Tap to view arrivals & departures")
                ?: "Tap to view arrivals & departures",
            badge = prefs.getString(KEY_FLIGHT_BADGE, "RADAR") ?: "RADAR",
            departureTime = dep,
            arrivalTime = arr,
            departureAirport = depAir,
            arrivalAirport = arrAir,
            scheduleLabel = sched.ifBlank {
                if (dep.isNotBlank() && arr.isNotBlank()) "DEP $dep ➔ ARR $arr" else ""
            }
        )
    }

    fun saveOverheadFlight(
        context: Context,
        title: String,
        route: String,
        telemetry: String,
        updatedAtMillis: Long = System.currentTimeMillis(),
        departureTime: String = "",
        arrivalTime: String = "",
        departureAirport: String = "",
        arrivalAirport: String = "",
        scheduleLabel: String = ""
    ) {
        val computedSchedule = scheduleLabel.ifBlank {
            if (departureTime.isNotBlank() && arrivalTime.isNotBlank()) {
                val depLoc = if (departureAirport.isNotBlank()) " ($departureAirport)" else ""
                val arrLoc = if (arrivalAirport.isNotBlank()) " ($arrivalAirport)" else ""
                "DEP $departureTime$depLoc ➔ ARR $arrivalTime$arrLoc"
            } else ""
        }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OVERHEAD_TITLE, title)
            .putString(KEY_OVERHEAD_ROUTE, route)
            .putString(KEY_OVERHEAD_TELEMETRY, telemetry)
            .putLong(KEY_OVERHEAD_UPDATED_MS, updatedAtMillis)
            .putString(KEY_OVERHEAD_DEP_TIME, departureTime)
            .putString(KEY_OVERHEAD_ARR_TIME, arrivalTime)
            .putString(KEY_OVERHEAD_SCHEDULE, computedSchedule)
            .apply()
        refreshOverheadWidget(context)
    }

    fun readOverheadSnapshot(context: Context): OverheadWidgetSnapshot? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val title = prefs.getString(KEY_OVERHEAD_TITLE, null)?.takeIf { it.isNotBlank() } ?: return null
        val dep = prefs.getString(KEY_OVERHEAD_DEP_TIME, "").orEmpty()
        val arr = prefs.getString(KEY_OVERHEAD_ARR_TIME, "").orEmpty()
        val sched = prefs.getString(KEY_OVERHEAD_SCHEDULE, "").orEmpty()
        return OverheadWidgetSnapshot(
            title = title,
            route = prefs.getString(KEY_OVERHEAD_ROUTE, "").orEmpty(),
            telemetry = prefs.getString(KEY_OVERHEAD_TELEMETRY, "").orEmpty(),
            updatedAtMillis = prefs.getLong(KEY_OVERHEAD_UPDATED_MS, 0L),
            departureTime = dep,
            arrivalTime = arr,
            scheduleLabel = sched.ifBlank {
                if (dep.isNotBlank() && arr.isNotBlank()) "DEP $dep ➔ ARR $arr" else ""
            }
        )
    }

    fun refreshOverheadWidget(context: Context) {
        refreshWidget(context, OverheadFlightWidgetProvider::class.java)
    }

    private fun refreshWidget(context: Context, providerClass: Class<*>) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(appContext, providerClass))
        if (ids.isEmpty()) return
        when (providerClass) {
            CurrencyWidgetProvider::class.java -> ids.forEach { CurrencyWidgetProvider.updateWidget(appContext, manager, it) }
            FlightWidgetProvider::class.java -> ids.forEach { FlightWidgetProvider.updateWidget(appContext, manager, it) }
            OverheadFlightWidgetProvider::class.java -> ids.forEach { OverheadFlightWidgetProvider.updateWidget(appContext, manager, it) }
        }
    }
}
