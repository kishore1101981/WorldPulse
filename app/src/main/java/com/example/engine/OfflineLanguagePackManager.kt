package com.example.engine

import android.content.Context
import com.example.data.model.IndianSpokenLexicon
import com.example.data.model.LanguageCatalog
import com.example.data.model.LexiconEntry
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

data class OfflinePackInfo(
    val code: String,
    val sizeBytes: Long,
    val phraseCount: Int,
    val hasMlKitModel: Boolean,
    val downloadedAtMillis: Long
)

data class NmtPhraseBatchResult(
    val translatedText: String,
    val romanization: String = ""
)

/**
 * Manages downloadable offline language packages across:
 * 1) ML Kit neural on-device translation models (~30 MB)
 * 2) Hydrated NMT + phonetic phrasebooks for all Indian & global languages (~150 KB JSON)
 * 3) Curated offline spoken/phonetic packs for oral & unwritten-script languages
 */
class OfflineLanguagePackManager(context: Context) {

    private val appContext = context.applicationContext
    private val modelManager = RemoteModelManager.getInstance()
    private val packDir: File by lazy {
        File(appContext.filesDir, "offline_lang_packs").apply { mkdirs() }
    }
    private val entryMemoryCache = ConcurrentHashMap<String, List<LexiconEntry>>()

    private fun packFile(code: String): File {
        val safe = code.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(packDir, "$safe.json")
    }

    private fun memoryFile(sourceCode: String, targetCode: String): File {
        val s = sourceCode.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val t = targetCode.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(packDir, "_mem_${s}__${t}.json")
    }

    suspend fun getInstalledPackMap(): Map<String, OfflinePackInfo> = withContext(Dispatchers.IO) {
        val result = linkedMapOf<String, OfflinePackInfo>()
        val downloadedMlModels = runCatching {
            modelManager.getDownloadedModels(TranslateRemoteModel::class.java).awaitTask()
        }.getOrDefault(emptySet()).map { it.language }.toSet()

        for (lang in LanguageCatalog.all) {
            val file = packFile(lang.code)
            val hasFile = file.exists() && file.length() > 16L
            val hasMlKit = lang.mlKitTag?.let { tag ->
                val mlCode = TranslateLanguage.fromLanguageTag(tag)
                mlCode != null && mlCode in downloadedMlModels
            } ?: false

            if (hasFile || hasMlKit) {
                val entries = if (hasFile) loadPackEntries(lang.code) else emptyList()
                val fileSize = if (hasFile) file.length() else 0L
                val totalBytes = fileSize + if (hasMlKit) 30L * 1024L * 1024L else 0L
                val phraseCount = maxOf(entries.size, IndianSpokenLexicon.builtInEntriesFor(lang.code).size)
                result[lang.code] = OfflinePackInfo(
                    code = lang.code,
                    sizeBytes = totalBytes,
                    phraseCount = phraseCount,
                    hasMlKitModel = hasMlKit,
                    downloadedAtMillis = if (hasFile) file.lastModified() else System.currentTimeMillis()
                )
            }
        }
        result
    }

    suspend fun isPackReady(code: String): Boolean {
        val lang = LanguageCatalog.byCode(code)
        val hasLocalFile = withContext(Dispatchers.IO) {
            val f = packFile(lang.code)
            f.exists() && f.length() > 16L
        }
        val mlTag = lang.mlKitTag ?: return hasLocalFile
        val mlCode = TranslateLanguage.fromLanguageTag(mlTag) ?: return hasLocalFile
        val mlReady = runCatching {
            modelManager.isModelDownloaded(TranslateRemoteModel.Builder(mlCode).build()).awaitTask()
        }.getOrDefault(false)
        return mlReady || hasLocalFile
    }

    suspend fun downloadPack(
        code: String,
        requireWifi: Boolean = false,
        onProgress: (Int) -> Unit = {}
    ): Result<OfflinePackInfo> {
        val lang = LanguageCatalog.byCode(code)
        onProgress(5)

        var mlKitDownloaded = false
        val mlTag = lang.mlKitTag
        if (mlTag != null) {
            val mlCode = TranslateLanguage.fromLanguageTag(mlTag)
            if (mlCode != null) {
                val model = TranslateRemoteModel.Builder(mlCode).build()
                val conditions = DownloadConditions.Builder().apply {
                    if (requireWifi) requireWifi()
                }.build()
                onProgress(20)
                val mlResult = runCatching {
                    modelManager.download(model, conditions).awaitTask()
                }
                if (mlResult.isFailure) {
                    return Result.failure(
                        mlResult.exceptionOrNull()
                            ?: IllegalStateException("Could not download ${lang.label} neural model")
                    )
                }
                mlKitDownloaded = true
                onProgress(75)
            }
        }

        val combinedEntries = linkedMapOf<String, LexiconEntry>()
        for (builtIn in IndianSpokenLexicon.builtInEntriesFor(lang.code)) {
            combinedEntries[IndianSpokenLexicon.normalizeQuery(builtIn.en)] = builtIn
        }

        val nmtTag = lang.nmtTag
        if (!mlKitDownloaded && nmtTag != null && !nmtTag.equals("en", ignoreCase = true)) {
            val batches = IndianSpokenLexicon.coreSeedPhrases.chunked(25)
            var fetchedAnyBatch = false
            batches.forEachIndexed { idx, batch ->
                val basePct = 15 + ((idx * 65) / batches.size.coerceAtLeast(1))
                onProgress(basePct)
                val batchResults = fetchNmtBatch(batch, nmtTag)
                if (batchResults.size == batch.size) {
                    fetchedAnyBatch = true
                    batch.forEachIndexed { itemIdx, sourceEn ->
                        val res = batchResults[itemIdx]
                        if (res.translatedText.isNotBlank()) {
                            combinedEntries.putIfAbsent(
                                IndianSpokenLexicon.normalizeQuery(sourceEn),
                                LexiconEntry(
                                    en = sourceEn,
                                    nativeText = res.translatedText,
                                    phonetic = res.romanization
                                )
                            )
                        }
                    }
                }
            }
            if (!fetchedAnyBatch && combinedEntries.isEmpty()) {
                return Result.failure(
                    IllegalStateException("Connect to the internet to download the ${lang.label} offline pack")
                )
            }
        } else if (nmtTag.equals("en", ignoreCase = true)) {
            IndianSpokenLexicon.coreSeedPhrases.forEach { p ->
                combinedEntries[IndianSpokenLexicon.normalizeQuery(p)] = LexiconEntry(p, p, p)
            }
        }

        onProgress(92)
        val entriesList = combinedEntries.values.toList()
        val info = withContext(Dispatchers.IO) {
            writePackJson(lang.code, entriesList)
            entryMemoryCache[lang.code] = entriesList
            val f = packFile(lang.code)
            OfflinePackInfo(
                code = lang.code,
                sizeBytes = f.length() + if (mlKitDownloaded) 30L * 1024L * 1024L else 0L,
                phraseCount = entriesList.size,
                hasMlKitModel = mlKitDownloaded,
                downloadedAtMillis = f.lastModified()
            )
        }
        onProgress(100)
        return Result.success(info)
    }

    suspend fun deletePack(code: String): Result<Unit> = withContext(Dispatchers.IO) {
        val lang = LanguageCatalog.byCode(code)
        entryMemoryCache.remove(lang.code)
        runCatching { packFile(lang.code).delete() }
        val mlTag = lang.mlKitTag
        if (mlTag != null) {
            val mlCode = TranslateLanguage.fromLanguageTag(mlTag)
            if (mlCode != null) {
                runCatching {
                    val model = TranslateRemoteModel.Builder(mlCode).build()
                    modelManager.deleteDownloadedModel(model).awaitTask()
                }
            }
        }
        Result.success(Unit)
    }

    fun loadPackEntries(code: String): List<LexiconEntry> {
        entryMemoryCache[code]?.let { return it }
        val file = packFile(code)
        if (!file.exists()) return emptyList()
        return runCatching {
            val root = JSONObject(file.readText())
            val arr = root.optJSONArray("entries") ?: return emptyList()
            val list = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val en = obj.optString("en")
                    val native = obj.optString("native")
                    val phonetic = obj.optString("phonetic")
                    if (en.isNotBlank() && native.isNotBlank()) {
                        add(LexiconEntry(en = en, nativeText = native, phonetic = phonetic))
                    }
                }
            }
            entryMemoryCache[code] = list
            list
        }.getOrDefault(emptyList())
    }

    fun lookupCachedMemory(
        text: String,
        sourceCode: String,
        targetCode: String
    ): NmtPhraseBatchResult? {
        val norm = IndianSpokenLexicon.normalizeQuery(text)
        if (norm.isBlank()) return null
        val file = memoryFile(sourceCode, targetCode)
        if (!file.exists()) return null
        return runCatching {
            val root = JSONObject(file.readText())
            val item = root.optJSONObject(norm) ?: return null
            val t = item.optString("t")
            val r = item.optString("r")
            if (t.isNotBlank()) NmtPhraseBatchResult(t, r) else null
        }.getOrNull()
    }

    fun saveCachedMemory(
        sourceCode: String,
        targetCode: String,
        sourceText: String,
        translatedText: String,
        romanization: String
    ) {
        val norm = IndianSpokenLexicon.normalizeQuery(sourceText)
        if (norm.isBlank() || translatedText.isBlank()) return
        runCatching {
            val file = memoryFile(sourceCode, targetCode)
            val root = if (file.exists()) {
                runCatching { JSONObject(file.readText()) }.getOrElse { JSONObject() }
            } else {
                JSONObject()
            }
            // Keep per-pair cache bounded cleanly at 160 recent entries
            if (root.length() >= 160) {
                val firstKey = root.keys().asSequence().firstOrNull()
                if (firstKey != null) root.remove(firstKey)
            }
            root.put(
                norm,
                JSONObject().apply {
                    put("t", translatedText)
                    put("r", romanization)
                }
            )
            file.writeText(root.toString())
        }
    }

    private fun writePackJson(code: String, entries: List<LexiconEntry>) {
        val arr = JSONArray()
        for (entry in entries) {
            arr.put(
                JSONObject().apply {
                    put("en", entry.en)
                    put("native", entry.nativeText)
                    put("phonetic", entry.phonetic)
                }
            )
        }
        val root = JSONObject().apply {
            put("code", code)
            put("downloadedAt", System.currentTimeMillis())
            put("entries", arr)
        }
        packFile(code).writeText(root.toString())
    }

    private suspend fun fetchNmtBatch(
        phrases: List<String>,
        targetNmtTag: String
    ): List<NmtPhraseBatchResult> = withContext(Dispatchers.IO) {
        if (phrases.isEmpty()) return@withContext emptyList()
        var conn: HttpURLConnection? = null
        try {
            val joined = phrases.joinToString("\n")
            val encodedQ = URLEncoder.encode(joined, "UTF-8")
            val encodedTl = URLEncoder.encode(targetNmtTag, "UTF-8")
            val endpoint =
                "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=$encodedTl&dt=t&dt=rm&q=$encodedQ"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7_000
                readTimeout = 9_000
                setRequestProperty("User-Agent", "WorldPulse/3.13.0")
            }
            if (conn.responseCode !in 200..299) return@withContext emptyList()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONArray(body)
            val segments = root.optJSONArray(0) ?: return@withContext emptyList()
            val translatedBuilder = StringBuilder()
            val romanBuilder = StringBuilder()
            for (i in 0 until segments.length()) {
                val seg = segments.optJSONArray(i) ?: continue
                val tPart = seg.optString(0, "")
                if (tPart.isNotEmpty() && tPart != "null") {
                    translatedBuilder.append(tPart)
                } else if (seg.length() >= 3) {
                    val rmPart = seg.optString(2, "")
                    if (rmPart.isNotEmpty() && rmPart != "null") {
                        romanBuilder.append(rmPart)
                    }
                }
            }
            val translatedLines = translatedBuilder.toString().lines()
            if (translatedLines.size != phrases.size) return@withContext emptyList()
            val romanLines = romanBuilder.toString().lines()
            translatedLines.mapIndexed { idx, line ->
                NmtPhraseBatchResult(
                    translatedText = line.trim(),
                    romanization = romanLines.getOrNull(idx)?.trim().orEmpty()
                )
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        fun formatSize(bytes: Long): String = when {
            bytes >= 1024L * 1024L -> "${(bytes / (1024.0 * 1024.0)).toInt().coerceAtLeast(1)} MB"
            bytes >= 1024L -> "${(bytes / 1024L).coerceAtLeast(1)} KB"
            else -> "$bytes B"
        }
    }
}
