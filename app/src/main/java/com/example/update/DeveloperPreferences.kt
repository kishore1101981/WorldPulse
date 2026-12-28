package com.example.update

import android.content.Context
import java.io.File

enum class EasterEggSoundOption(
    val id: String,
    val label: String,
    val isContinuousTrack: Boolean = false
) {
    TIMELINE_ZOOM("timeline_zoom", "Timeline Zoom (Default)"),
    SONIC_WARP("sonic_warp", "Sonic Hyper-Warp"),
    SONAR_PING("sonar_ping", "ATC Radar Ping"),
    DOPPLER_JET("doppler_jet", "Doppler Jet Flyby"),
    GLASS_CHIME("glass_chime", "Crystal Chime"),
    TELEMETRY_BLIP("telemetry_blip", "Cockpit Telemetry"),
    FILM_SHUTTER("film_shutter", "Editorial Shutter"),
    TYPEWRITER_BELL("typewriter_bell", "Typewriter Bell"),
    SYNTH_PLUCK("synth_pluck", "Synth Arp Pluck"),
    TAIKO_IMPACT("taiko_impact", "Cinema Taiko Boom"),
    LIQUID_DROP("liquid_drop", "Liquid Drop"),
    TRUMPET_FANFARE("trumpet_fanfare", "Movie Trumpet Fanfare", isContinuousTrack = true),
    MI_KEYBOARD("mi_keyboard", "Spy 5/4 Synth Track", isContinuousTrack = true),
    SILENT("silent", "Muted / Silent");

    companion object {
        fun fromId(id: String?): EasterEggSoundOption =
            entries.firstOrNull { it.id == id } ?: TIMELINE_ZOOM
    }
}

enum class EasterEggAnimOption(
    val id: String,
    val label: String,
    val badge: String
) {
    ALTERNATING_HORIZON("alternating_horizon", "Editorial Horizon (Default)", "Default"),
    ZOOM_BURST("zoom_burst", "Zoom Burst Pop", "Scale"),
    CAROUSEL_3D("carousel_3d", "3D Stage Coverflow", "3D"),
    SINUSOIDAL_WAVE("sinusoidal_wave", "Oceanic Sine Wave", "Wave"),
    ELASTIC_BOUNCE("elastic_bounce", "Elastic Spring Bounce", "Bounce"),
    WARP_TUNNEL("warp_tunnel", "Starfield Warp Streaks", "Warp"),
    FLIP_DECK("flip_deck", "3D Flip Card Tilt", "Tilt"),
    PARALLAX_GLIDE("parallax_glide", "Parallax Depth Glide", "Depth"),
    HOLOGRAM_PULSE("hologram_pulse", "Hologram Scan Glow", "Holo"),
    HELIX_TWIST("helix_twist", "Helix Roll Twist", "Twist"),
    ACCORDION_FAN("accordion_fan", "Accordion Fold Fan", "Fold"),
    DOMINO_CASCADE("domino_cascade", "Domino Cascade Step", "Step"),
    RADAR_LOCK("radar_lock", "ATC Radar Reticle Lock", "Radar"),
    PRISM_SHIMMER("prism_shimmer", "Prism Spectrum Halo", "Prism");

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
            .getString(KEY_EASTER_EGG_SOUND, EasterEggSoundOption.TIMELINE_ZOOM.id)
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
