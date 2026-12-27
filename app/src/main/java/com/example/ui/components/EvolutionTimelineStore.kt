package com.example.ui.components

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.BuildConfig
import com.example.update.AppUpdateNotifier
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistent store that automatically incorporates every new app release
 * (from BuildConfig or GitHub Releases) into the Version Evolution timeline
 * while preserving all previous historical milestones forever.
 */
object EvolutionTimelineStore {
    private const val PREFS_NAME = "worldpulse_evolution_timeline"
    private const val KEY_DYNAMIC_ENTRIES = "dynamic_entries_json"

    private val dynamicPalette = listOf(
        Color(0xFF38BDF8),
        Color(0xFF34D399),
        Color(0xFFF59E0B),
        Color(0xFFA855F7),
        Color(0xFFF43F5E),
        Color(0xFF22D3EE)
    )

    /**
     * Persists any new or unseen releases fetched from GitHub Releases so the
     * cinematic Easter Egg timeline grows automatically with every release.
     */
    fun syncFromReleases(context: Context, releases: List<AppUpdateNotifier.ReleaseInfo>) {
        if (releases.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingByVersion = loadDynamicEntries(context).associateBy { normalizeVer(it.version) }.toMutableMap()
        val builtInVersions = AppEvolutionTimeline.entries.map { normalizeVer(it.version) }.toSet()

        var changed = false
        for (release in releases) {
            val norm = normalizeVer(release.tagName)
            if (norm.isBlank() || norm in builtInVersions || norm in existingByVersion) continue

            val items = release.changelogItems.ifEmpty {
                listOfNotNull(release.notes.takeIf { it.isNotBlank() })
            }
            val features = items.filterIndexed { i, _ -> i % 3 == 0 }.ifEmpty { listOf("New WorldPulse release update") }
            val improvements = items.filterIndexed { i, _ -> i % 3 == 1 }.ifEmpty { listOf("Refined performance and polish") }
            val fixes = items.filterIndexed { i, _ -> i % 3 == 2 }.ifEmpty { listOf("General stability improvements") }

            val entry = VersionEvolutionEntry(
                version = if (release.tagName.startsWith("v", ignoreCase = true)) release.tagName else "v${release.tagName}",
                uniqueName = "Horizon ${release.tagName.removePrefix("v")}",
                releaseDate = release.publishedDate.ifBlank { "New Release" },
                flashHighlights = items.take(3).ifEmpty { listOf("New release highlights") },
                tagline = release.notes.ifBlank { "Auto-discovered WorldPulse release" },
                newFeatures = features,
                improvements = improvements,
                fixes = fixes,
                accentColor = dynamicPalette[existingByVersion.size % dynamicPalette.size]
            )
            existingByVersion[norm] = entry
            changed = true
        }

        if (changed) {
            val arr = JSONArray()
            existingByVersion.values.forEach { e ->
                arr.put(
                    JSONObject().apply {
                        put("version", e.version)
                        put("uniqueName", e.uniqueName)
                        put("releaseDate", e.releaseDate)
                        put("tagline", e.tagline)
                        put("flashHighlights", JSONArray(e.flashHighlights))
                        put("newFeatures", JSONArray(e.newFeatures))
                        put("improvements", JSONArray(e.improvements))
                        put("fixes", JSONArray(e.fixes))
                        put("color", e.accentColor.value.toLong())
                    }
                )
            }
            prefs.edit().putString(KEY_DYNAMIC_ENTRIES, arr.toString()).apply()
        }
    }

    /**
     * Returns all historical built-in milestones plus any newly discovered releases
     * (and automatically appends the running BuildConfig version if newer).
     */
    fun mergedEntries(context: Context): List<VersionEvolutionEntry> {
        val base = AppEvolutionTimeline.entries.toMutableList()
        val seen = base.map { normalizeVer(it.version) }.toMutableSet()

        loadDynamicEntries(context).forEach { entry ->
            val norm = normalizeVer(entry.version)
            if (seen.add(norm)) {
                base.add(entry)
            }
        }

        val currentNorm = normalizeVer(BuildConfig.VERSION_NAME)
        if (currentNorm !in seen) {
            base.add(
                VersionEvolutionEntry(
                    version = "v${BuildConfig.VERSION_NAME}",
                    uniqueName = "Latest Build",
                    releaseDate = "Current",
                    flashHighlights = listOf("Latest installed WorldPulse build"),
                    tagline = "Automatically incorporated current release",
                    newFeatures = listOf("WorldPulse v${BuildConfig.VERSION_NAME} live build"),
                    improvements = listOf("Continuously preserved timeline"),
                    fixes = listOf("Latest stability updates"),
                    accentColor = Color(0xFF34D399)
                )
            )
        }

        return base.sortedWith { a, b -> compareVersions(a.version, b.version) }
    }

    private fun loadDynamicEntries(context: Context): List<VersionEvolutionEntry> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_DYNAMIC_ENTRIES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val version = o.optString("version").takeIf { it.isNotBlank() } ?: continue
                    add(
                        VersionEvolutionEntry(
                            version = version,
                            uniqueName = o.optString("uniqueName", version),
                            releaseDate = o.optString("releaseDate", "Release"),
                            tagline = o.optString("tagline", ""),
                            flashHighlights = readStringList(o.optJSONArray("flashHighlights")),
                            newFeatures = readStringList(o.optJSONArray("newFeatures")),
                            improvements = readStringList(o.optJSONArray("improvements")),
                            fixes = readStringList(o.optJSONArray("fixes")),
                            accentColor = dynamicPalette[i % dynamicPalette.size]
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun readStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }

    private fun normalizeVer(v: String): String =
        v.trim().removePrefix("v").removePrefix("V").lowercase()

    private fun compareVersions(a: String, b: String): Int {
        val pa = normalizeVer(a).split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val pb = normalizeVer(b).split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val max = maxOf(pa.size, pb.size)
        for (i in 0 until max) {
            val d = pa.getOrElse(i) { 0 }.compareTo(pb.getOrElse(i) { 0 })
            if (d != 0) return d
        }
        return 0
    }
}
