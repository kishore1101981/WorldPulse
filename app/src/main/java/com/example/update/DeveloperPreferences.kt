package com.example.update

import android.content.Context
import java.io.File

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
