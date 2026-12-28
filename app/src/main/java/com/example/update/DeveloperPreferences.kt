package com.example.update

import android.content.Context
import java.io.File

enum class EasterEggSoundOption(
    val id: String,
    val label: String,
    val isContinuousTrack: Boolean = false,
    val durationSec: Int = 34
) {
    AIRPORT_CONCOURSE("airport_concourse", "International Terminal Ambience (34s)", isContinuousTrack = true, durationSec = 34),
    TERMINAL_BOARDING_PA("terminal_boarding_pa", "Gate Boarding PA Announcements (34s)", isContinuousTrack = true, durationSec = 34),
    FLIGHT_TAKEOFF_RUNWAY("flight_takeoff_runway", "Widebody Jet Takeoff & Climb (34s)", isContinuousTrack = true, durationSec = 34),
    FLIGHT_LANDING_TOUCHDOWN("flight_landing_touchdown", "Approach, Touchdown & Reverse Thrust (34s)", isContinuousTrack = true, durationSec = 34),
    BAGGAGE_CLAIM_CAROUSEL("baggage_claim_carousel", "Baggage Claim Belt & Hall (34s)", isContinuousTrack = true, durationSec = 34),
    SECURITY_CHECKPOINT("security_checkpoint", "Airport Security & X-Ray Scanners (34s)", isContinuousTrack = true, durationSec = 34),
    ATC_TOWER_RADIO("atc_tower_radio", "Control Tower ATC & Radio Squelch (34s)", isContinuousTrack = true, durationSec = 34),
    SKYBRIDGE_BOARDING("skybridge_boarding", "Jetbridge Walk & Cabin Door Chimes (34s)", isContinuousTrack = true, durationSec = 34),
    TAXIWAY_APRON_GROUND("taxiway_apron_ground", "Tarmac Engine Start & Pushback (34s)", isContinuousTrack = true, durationSec = 34),
    LOUNGE_PA_CAFE("lounge_pa_cafe", "Departure Lounge & Boarding Calls (34s)", isContinuousTrack = true, durationSec = 34),
    CUSTOMS_PASSPORT_HALL("customs_passport_hall", "Arrivals Immigration & E-Gates (34s)", isContinuousTrack = true, durationSec = 34),
    RUNWAY_ALL_TRAFFIC("runway_all_traffic", "Spotter Deck: Landing & Takeoff (34s)", isContinuousTrack = true, durationSec = 34),
    NIGHT_RED_EYE_TERMINAL("night_red_eye_terminal", "Midnight Terminal & Final Call PA (34s)", isContinuousTrack = true, durationSec = 34),
    SILENT("silent", "Muted / Silent", isContinuousTrack = false, durationSec = 0);

    companion object {
        fun fromId(id: String?): EasterEggSoundOption =
            entries.firstOrNull { it.id == id } ?: AIRPORT_CONCOURSE
    }
}

enum class EasterEggAnimOption(
    val id: String,
    val label: String,
    val badge: String
) {
    ALTERNATING_HORIZON("alternating_horizon", "3D Runway Horizon (Default)", "3D"),
    ZOOM_BURST("zoom_burst", "3D Dolly Camera Zoom", "3D Zoom"),
    CAROUSEL_3D("carousel_3d", "3D Cylindrical Coverflow", "3D Arc"),
    SINUSOIDAL_WAVE("sinusoidal_wave", "3D Oceanic Pitch Wave", "3D Wave"),
    ELASTIC_BOUNCE("elastic_bounce", "3D Physics Spring Drop", "3D Drop"),
    WARP_TUNNEL("warp_tunnel", "3D Mach Flight Banking", "3D Mach"),
    FLIP_DECK("flip_deck", "3D Isometric Card Flip", "3D Flip"),
    PARALLAX_GLIDE("parallax_glide", "3D Multi-Plane Parallax", "3D Depth"),
    HOLOGRAM_PULSE("hologram_pulse", "3D Gyroscope Holo Deck", "3D Holo"),
    HELIX_TWIST("helix_twist", "3D Orbital DNA Helix", "3D Helix"),
    ACCORDION_FAN("accordion_fan", "3D Origami Wing Fold", "3D Fold"),
    DOMINO_CASCADE("domino_cascade", "3D Waterfall Domino", "3D Stack"),
    RADAR_LOCK("radar_lock", "3D Volumetric ATC Radar", "3D Radar"),
    PRISM_SHIMMER("prism_shimmer", "3D Hologram Glass Prism", "3D Glass");

    companion object {
        fun fromId(id: String?): EasterEggAnimOption =
            entries.firstOrNull { it.id == id } ?: ALTERNATING_HORIZON
    }
}

data class AppStorageDiagnostics(
    val cacheBytes: Long,
    val dataBytes: Long,
    val sharedPrefsBytes: Long,
    val databaseBytes: Long,
    val apkBytes: Long
) {
    val totalAppBytes: Long get() = cacheBytes + dataBytes + sharedPrefsBytes + databaseBytes
}

object DeveloperPreferences {
    private const val PREFS_NAME = "worldpulse_developer_options"
    private const val KEY_FONT_ID = "selected_font_id"
    private const val KEY_EASTER_EGG_SOUND = "easter_egg_sound_id"
    private const val KEY_EASTER_EGG_ANIM = "easter_egg_anim_id"

    fun getFontId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_FONT_ID, "default_theme") ?: "default_theme"
    }

    fun setFontId(context: Context, fontId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FONT_ID, fontId)
            .apply()
    }

    fun getEasterEggSound(context: Context): EasterEggSoundOption {
        val id = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EASTER_EGG_SOUND, EasterEggSoundOption.AIRPORT_CONCOURSE.id)
        return EasterEggSoundOption.fromId(id)
    }

    fun setEasterEggSound(context: Context, option: EasterEggSoundOption) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EASTER_EGG_SOUND, option.id)
            .apply()
    }

    fun getEasterEggAnim(context: Context): EasterEggAnimOption {
        val id = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EASTER_EGG_ANIM, EasterEggAnimOption.ALTERNATING_HORIZON.id)
        return EasterEggAnimOption.fromId(id)
    }

    fun setEasterEggAnim(context: Context, option: EasterEggAnimOption) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EASTER_EGG_ANIM, option.id)
            .apply()
    }

    fun computeStorageDiagnostics(context: Context): AppStorageDiagnostics {
        val appContext = context.applicationContext
        val dataRoot = appContext.filesDir?.parentFile
        val cacheBytes = dirSize(appContext.cacheDir) +
            dirSize(appContext.codeCacheDir) +
            (appContext.externalCacheDir?.let { dirSize(it) } ?: 0L)
        val prefsDir = dataRoot?.let { File(it, "shared_prefs") }
        val dbDir = dataRoot?.let { File(it, "databases") }
        val filesBytes = dirSize(appContext.filesDir)
        val sharedPrefsBytes = dirSize(prefsDir)
        val databaseBytes = dirSize(dbDir)
        val apkBytes = runCatching {
            val path = appContext.applicationInfo?.sourceDir
            if (path != null) File(path).length() else 0L
        }.getOrDefault(0L)

        return AppStorageDiagnostics(
            cacheBytes = cacheBytes,
            dataBytes = filesBytes,
            sharedPrefsBytes = sharedPrefsBytes,
            databaseBytes = databaseBytes,
            apkBytes = apkBytes
        )
    }

    fun clearAppCache(context: Context): Long {
        val appContext = context.applicationContext
        val before = dirSize(appContext.cacheDir) +
            dirSize(appContext.codeCacheDir) +
            (appContext.externalCacheDir?.let { dirSize(it) } ?: 0L)
        deleteChildren(appContext.cacheDir)
        deleteChildren(appContext.codeCacheDir)
        appContext.externalCacheDir?.let { deleteChildren(it) }
        return before
    }

    fun clearAuxiliaryAppData(context: Context) {
        val appContext = context.applicationContext
        clearAppCache(appContext)
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
        appContext.getSharedPreferences("worldpulse_evolution_cache", Context.MODE_PRIVATE).edit().clear().apply()
        appContext.getSharedPreferences("worldpulse_widget_bridge", Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun formatBytes(bytes: Long): String {
        val b = bytes.coerceAtLeast(0L)
        return when {
            b < 1024L -> "$b B"
            b < 1024L * 1024L -> String.format(java.util.Locale.US, "%.1f KB", b / 1024.0)
            else -> String.format(java.util.Locale.US, "%.2f MB", b / (1024.0 * 1024.0))
        }
    }

    private fun dirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        val children = dir.listFiles() ?: return 0L
        var sum = 0L
        for (child in children) {
            sum += dirSize(child)
        }
        return sum
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        val children = dir.listFiles() ?: return
        for (child in children) {
            child.deleteRecursively()
        }
    }
}
