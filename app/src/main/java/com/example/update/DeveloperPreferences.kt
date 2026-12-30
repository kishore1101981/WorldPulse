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
    private const val KEY_HAPTICS_ENABLED = "section_haptics_enabled"
    const val MAX_TOTAL_STORAGE_BYTES: Long = 10L * 1024L * 1024L // 10 MB combined budget target
    const val MAX_CACHE_BYTES: Long = 1536L * 1024L             // 1.5 MB transient cache cap
    private const val MAX_SAVED_VERSION_ENTRIES: Int = 30
    private const val STALE_TEMP_FILE_MAX_AGE_MS: Long = 60L * 60L * 1000L // 1 hour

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

    fun isHapticsEnabled(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HAPTICS_ENABLED, true)
    }

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAPTICS_ENABLED, enabled)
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

    // --- Silent Install / Update Cache Maintenance ---
    private const val INSTALL_PREFS_NAME = "worldpulse_install_maintenance"
    private const val KEY_LAST_CACHE_CLEAR_VERSION = "last_cache_clear_version_code"

    /**
     * Silently clears transient app cache directories on fresh install or after an APK upgrade.
     * Preserves all Room databases, DataStore preferences, and owner structure/passcode settings.
     * Returns freed bytes if a clear ran, or null if this version was already cleaned.
     */
    fun runSilentCacheClearOnInstallIfNeeded(context: Context, currentVersionCode: Int): Long? {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(INSTALL_PREFS_NAME, Context.MODE_PRIVATE)
        val lastVersion = prefs.getInt(KEY_LAST_CACHE_CLEAR_VERSION, -1)
        if (lastVersion == currentVersionCode) return null
        val freed = clearAppCache(appContext)
        prefs.edit().putInt(KEY_LAST_CACHE_CLEAR_VERSION, currentVersionCode).apply()
        return freed
    }

    /**
     * Silently keeps transient app cache and temporary downloads strictly compact
     * so total app + app data remains well within the 10 MB target.
     * Never deletes Room databases, DataStore user settings, or owner PIN configuration.
     */
    fun enforceStorageBudgetSilently(context: Context): Long {
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        var freed = 0L

        // 1. Purge stale temporary APK downloads and exported CSV/PDF files (>1 hr old)
        listOf("updates", "exports").forEach { sub ->
            val dir = File(appContext.cacheDir, sub)
            dir.listFiles()?.forEach { file ->
                if (now - file.lastModified() > STALE_TEMP_FILE_MAX_AGE_MS) {
                    val sz = dirSize(file)
                    if (file.deleteRecursively()) freed += sz
                }
            }
        }

        // 2. If total cache still exceeds 1.5 MB, delete oldest cache entries until under cap
        val cacheDirs = listOfNotNull(appContext.cacheDir, appContext.codeCacheDir, appContext.externalCacheDir)
        var totalCache = cacheDirs.sumOf { dirSize(it) }
        if (totalCache > MAX_CACHE_BYTES) {
            val allFiles = cacheDirs
                .flatMap { collectFiles(it) }
                .sortedBy { it.lastModified() }
            for (file in allFiles) {
                if (totalCache <= MAX_CACHE_BYTES) break
                val sz = file.length()
                if (file.delete()) {
                    totalCache -= sz
                    freed += sz
                }
            }
        }
        return freed
    }

    private fun collectFiles(dir: File?): List<File> {
        if (dir == null || !dir.exists()) return emptyList()
        if (dir.isFile) return listOf(dir)
        val out = mutableListOf<File>()
        dir.listFiles()?.forEach { child ->
            if (child.isFile) out += child else out += collectFiles(child)
        }
        return out
    }

    // --- Persistent App Update Version History (saved permanently for Easter Egg timeline) ---
    private const val VERSION_HISTORY_PREFS = "worldpulse_version_history_store"
    private const val KEY_VERSION_HISTORY_JSON = "saved_version_history_json"

    data class SavedVersionEntry(
        val versionName: String,
        val versionCode: Int,
        val recordedAtMillis: Long
    )

    fun recordCurrentVersionIfNeeded(context: Context, versionName: String, versionCode: Int) {
        val prefs = context.applicationContext.getSharedPreferences(VERSION_HISTORY_PREFS, Context.MODE_PRIVATE)
        val existingJson = prefs.getString(KEY_VERSION_HISTORY_JSON, "[]") ?: "[]"
        val array = runCatching { org.json.JSONArray(existingJson) }.getOrElse { org.json.JSONArray() }
        var alreadyRecorded = false
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optString("versionName") == versionName && obj.optInt("versionCode") == versionCode) {
                alreadyRecorded = true
                break
            }
        }
        if (!alreadyRecorded) {
            val entry = org.json.JSONObject()
                .put("versionName", versionName)
                .put("versionCode", versionCode)
                .put("recordedAtMillis", System.currentTimeMillis())
            array.put(entry)
            // Keep saved history compact (latest 30 entries) to prevent unbounded preference growth
            val trimmed = if (array.length() > MAX_SAVED_VERSION_ENTRIES) {
                val out = org.json.JSONArray()
                val startIdx = array.length() - MAX_SAVED_VERSION_ENTRIES
                for (i in startIdx until array.length()) {
                    out.put(array.get(i))
                }
                out
            } else {
                array
            }
            prefs.edit().putString(KEY_VERSION_HISTORY_JSON, trimmed.toString()).apply()
        }
    }

    fun getSavedVersionHistory(context: Context): List<SavedVersionEntry> {
        val prefs = context.applicationContext.getSharedPreferences(VERSION_HISTORY_PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_VERSION_HISTORY_JSON, "[]") ?: "[]"
        val array = runCatching { org.json.JSONArray(raw) }.getOrElse { return emptyList() }
        val result = mutableListOf<SavedVersionEntry>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("versionName").trim()
            val code = obj.optInt("versionCode", 0)
            val ts = obj.optLong("recordedAtMillis", 0L)
            if (name.isNotEmpty()) {
                result += SavedVersionEntry(name, code, ts)
            }
        }
        return result.sortedWith(compareByDescending<SavedVersionEntry> { it.versionCode }.thenByDescending { it.recordedAtMillis })
    }

    // --- Owner-Only App Structure & 4-Digit Passcode Backend Cache ---
    private const val OWNER_PREFS_NAME = "worldpulse_owner_structure_cache"
    private const val KEY_OWNER_PASSCODE_SALT = "owner_passcode_salt_b64"
    private const val KEY_OWNER_PASSCODE_HASH = "owner_passcode_hash_b64"
    private const val KEY_HIDDEN_SECTIONS = "owner_hidden_sections"

    fun hasOwnerPasscode(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(OWNER_PREFS_NAME, Context.MODE_PRIVATE)
        val salt = prefs.getString(KEY_OWNER_PASSCODE_SALT, null)
        val hash = prefs.getString(KEY_OWNER_PASSCODE_HASH, null)
        return !salt.isNullOrBlank() && !hash.isNullOrBlank()
    }

    fun isValidFourDigitPasscode(code: String): Boolean =
        code.length == 4 && code.all { it in '0'..'9' }

    fun saveOwnerPasscode(context: Context, passcode: String): Boolean {
        if (!isValidFourDigitPasscode(passcode)) return false
        val salt = ByteArray(16)
        java.security.SecureRandom().nextBytes(salt)
        val hash = hashPasscode(passcode, salt)
        val saltB64 = android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP)
        val hashB64 = android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)
        context.applicationContext.getSharedPreferences(OWNER_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OWNER_PASSCODE_SALT, saltB64)
            .putString(KEY_OWNER_PASSCODE_HASH, hashB64)
            .apply()
        return true
    }

    fun verifyOwnerPasscode(context: Context, passcode: String): Boolean {
        if (!isValidFourDigitPasscode(passcode)) return false
        val prefs = context.applicationContext.getSharedPreferences(OWNER_PREFS_NAME, Context.MODE_PRIVATE)
        val saltB64 = prefs.getString(KEY_OWNER_PASSCODE_SALT, null) ?: return false
        val expectedB64 = prefs.getString(KEY_OWNER_PASSCODE_HASH, null) ?: return false
        return runCatching {
            val salt = android.util.Base64.decode(saltB64, android.util.Base64.NO_WRAP)
            val expected = android.util.Base64.decode(expectedB64, android.util.Base64.NO_WRAP)
            val actual = hashPasscode(passcode, salt)
            java.security.MessageDigest.isEqual(expected, actual)
        }.getOrDefault(false)
    }

    fun getHiddenSections(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(OWNER_PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_HIDDEN_SECTIONS, emptySet())?.toSet() ?: emptySet()
    }

    fun setHiddenSections(context: Context, hiddenIds: Set<String>) {
        context.applicationContext.getSharedPreferences(OWNER_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_HIDDEN_SECTIONS, hiddenIds.toSet())
            .apply()
    }

    private fun hashPasscode(passcode: String, salt: ByteArray): ByteArray {
        val md = java.security.MessageDigest.getInstance("SHA-256")
        md.update(salt)
        md.update(passcode.toByteArray(Charsets.UTF_8))
        var digest = md.digest()
        // Simple key stretching rounds so offline guessing is slowed down
        repeat(1024) {
            md.reset()
            md.update(salt)
            md.update(digest)
            digest = md.digest()
        }
        return digest
    }

    private const val FEEDBACK_CACHE_PREFS = "worldpulse_feedback_cache"
    private const val KEY_FEEDBACK_JSON = "saved_feedback_entries_json"

    fun saveFeedbackCache(context: Context, rating: Int, category: String, message: String) {
        val prefs = context.applicationContext.getSharedPreferences(FEEDBACK_CACHE_PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_FEEDBACK_JSON, "[]") ?: "[]"
        val array = runCatching { org.json.JSONArray(existing) }.getOrElse { org.json.JSONArray() }
        val obj = org.json.JSONObject()
            .put("rating", rating)
            .put("category", category)
            .put("message", message)
            .put("timestamp", System.currentTimeMillis())
        array.put(obj)
        prefs.edit().putString(KEY_FEEDBACK_JSON, array.toString()).apply()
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
