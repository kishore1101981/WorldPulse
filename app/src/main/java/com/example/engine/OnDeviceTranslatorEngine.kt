package com.example.engine

import com.example.data.model.IndianSpokenLexicon
import com.example.data.model.LanguageCatalog
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class RichTranslationResult(
    val translatedText: String,
    val transliteration: String = "",
    val engineLabel: String = ""
)

/**
 * Multi-engine translator supporting 115+ global & Indian-priority languages:
 * 1) Offline Lexicon & Downloaded Language Packs (immediate & 100% offline-safe, including oral/phonetic languages like Saurashtra & Tulu)
 * 2) ML Kit On-Device Neural Translation (~59 languages, offline once downloaded)
 * 3) Zero-key Online Neural Translation (100+ languages incl. Odia, Maithili, Meitei, Tulu, Santali, Assamese, Punjabi, Malayalam) + automatic offline cache
 */
class OnDeviceTranslatorEngine(
    private val packManager: OfflineLanguagePackManager? = null
) {

    private var cachedTranslator: Translator? = null
    private var cachedPair: Pair<String, String>? = null

    suspend fun isModelDownloaded(languageCode: String): Boolean {
        return packManager?.isPackReady(languageCode) ?: false
    }

    suspend fun ensureModelDownloaded(languageCode: String, requireWifi: Boolean = false): Result<Unit> {
        val manager = packManager
            ?: return Result.failure(IllegalStateException("Pack manager unavailable"))
        return manager.downloadPack(languageCode, requireWifi).map { }
    }

    /**
     * Backward-compatible plain string translation API (used by SmartScannerPipeline).
     */
    suspend fun translate(
        text: String,
        sourceLang: String,
        targetLang: String,
        allowDownload: Boolean = true
    ): Result<String> = translateRich(
        text = text,
        sourceLang = sourceLang,
        targetLang = targetLang,
        allowDownload = allowDownload
    ).map { it.translatedText }

    /**
     * Rich translation returning native script output, optional Romanized pronunciation,
     * and the engine source badge.
     */
    suspend fun translateRich(
        text: String,
        sourceLang: String,
        targetLang: String,
        allowDownload: Boolean = true
    ): Result<RichTranslationResult> {
        val clean = text.trim()
        if (clean.isEmpty()) return Result.success(RichTranslationResult(""))
        if (sourceLang.equals(targetLang, ignoreCase = true)) {
            return Result.success(RichTranslationResult(clean))
        }

        val srcMeta = LanguageCatalog.byCode(sourceLang)
        val dstMeta = LanguageCatalog.byCode(targetLang)

        // 1. Saurashtra (saz) full-sentence conversational translation
        if (dstMeta.code == "saz") {
            val sazSentence = SaurashtraNaturalEngine.translateEnglishSentence(clean)
            if (sazSentence != null) {
                return Result.success(
                    RichTranslationResult(
                        translatedText = sazSentence.nativeText,
                        transliteration = sazSentence.phonetic,
                        engineLabel = "Saurashtra Spoken Engine"
                    )
                )
            }
        }

        // 2. Check oral/unwritten-script curated + downloaded offline pack entries
        val hasDirectNmt = (srcMeta.nmtTag != null && dstMeta.nmtTag != null)
        val srcPackEntries = packManager?.loadPackEntries(srcMeta.code).orEmpty()
        val dstPackEntries = packManager?.loadPackEntries(dstMeta.code).orEmpty()

        val oralLexiconHit = IndianSpokenLexicon.lookupOffline(
            text = clean,
            sourceCode = srcMeta.code,
            targetCode = dstMeta.code,
            downloadedPackEntries = srcPackEntries + dstPackEntries
        )
        if (!hasDirectNmt && oralLexiconHit != null) {
            return Result.success(
                RichTranslationResult(
                    translatedText = oralLexiconHit.nativeText,
                    transliteration = oralLexiconHit.phonetic,
                    engineLabel = if (dstMeta.isOralOrPhonetic || srcMeta.isOralOrPhonetic) {
                        "Oral & Phonetic Offline Pack"
                    } else {
                        "Offline Phrase Pack"
                    }
                )
            )
        }

        // 2. If both languages have downloaded ML Kit neural models, run purely on-device neural inference
        val srcMl = srcMeta.mlKitTag?.let { TranslateLanguage.fromLanguageTag(it) }
        val dstMl = dstMeta.mlKitTag?.let { TranslateLanguage.fromLanguageTag(it) }
        if (srcMl != null && dstMl != null) {
            val bothReady = (packManager == null) ||
                (packManager.isPackReady(srcMeta.code) && packManager.isPackReady(dstMeta.code))
            if (bothReady || allowDownload) {
                val mlResult = runCatching {
                    val translator = getOrCreateTranslator(srcMl, dstMl)
                    if (!bothReady && allowDownload) {
                        translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).awaitTask()
                    }
                    translator.translate(clean).awaitTask()
                }
                if (mlResult.isSuccess) {
                    val translated = mlResult.getOrNull().orEmpty()
                    if (translated.isNotBlank()) {
                        packManager?.saveCachedMemory(srcMeta.code, dstMeta.code, clean, translated, "")
                        return Result.success(
                            RichTranslationResult(
                                translatedText = translated,
                                transliteration = oralLexiconHit?.phonetic.orEmpty(),
                                engineLabel = "On-Device Neural"
                            )
                        )
                    }
                }
            }
        }

        // 3. Check downloaded offline pack + saved translation memory BEFORE hitting network
        if (oralLexiconHit != null && (dstPackEntries.isNotEmpty() || srcPackEntries.isNotEmpty())) {
            // When online, let live NMT refine longer sentences while instant offline phrases stay fast;
            // still try NMT first if connected, and gracefully fall back to offline pack!
        }

        // 4. Online zero-key NMT for 100+ worldwide & Indian languages (with Romanized phonetic extraction)
        if (hasDirectNmt) {
            val onlineResult = translateViaPublicNmt(
                text = clean,
                sourceTag = srcMeta.nmtTag,
                targetTag = dstMeta.nmtTag
            )
            if (onlineResult != null && onlineResult.translatedText.isNotBlank()) {
                packManager?.saveCachedMemory(
                    sourceCode = srcMeta.code,
                    targetCode = dstMeta.code,
                    sourceText = clean,
                    translatedText = onlineResult.translatedText,
                    romanization = onlineResult.transliteration
                )
                return Result.success(onlineResult)
            }
        }

        // 5. Fallback to offline downloaded packs, local memory cache, or built-in oral/cognate lexicon
        packManager?.lookupCachedMemory(clean, srcMeta.code, dstMeta.code)?.let { mem ->
            return Result.success(
                RichTranslationResult(
                    translatedText = mem.translatedText,
                    transliteration = mem.romanization,
                    engineLabel = "Offline Translation Cache"
                )
            )
        }

        if (oralLexiconHit != null) {
            return Result.success(
                RichTranslationResult(
                    translatedText = oralLexiconHit.nativeText,
                    transliteration = oralLexiconHit.phonetic,
                    engineLabel = "Offline Phrasebook"
                )
            )
        }

        // 6. Cognate bridge for oral/regional languages when offline/unlisted word isn't in phrasebook
        val cognate = dstMeta.cognateCode ?: srcMeta.cognateCode
        if (cognate != null) {
            val bridgeSrc = srcMeta.nmtTag ?: "en"
            val bridgeDst = dstMeta.nmtTag ?: cognate
            val bridgeResult = translateViaPublicNmt(clean, bridgeSrc, bridgeDst)
            if (bridgeResult != null && bridgeResult.translatedText.isNotBlank()) {
                if (dstMeta.code == "saz") {
                    val adapted = SaurashtraNaturalEngine.adaptIndoAryanToSaurashtra(bridgeResult.translatedText, clean)
                    return Result.success(
                        RichTranslationResult(
                            translatedText = adapted.nativeText,
                            transliteration = adapted.phonetic,
                            engineLabel = "Saurashtra Natural Translation"
                        )
                    )
                }
                return Result.success(
                    bridgeResult.copy(
                        engineLabel = "${dstMeta.label} (${LanguageCatalog.byCode(cognate).label} cognate assist)"
                    )
                )
            }
        }

        return Result.failure(
            IllegalStateException(
                "Download the ${dstMeta.label} offline pack or connect online for full sentence translation."
            )
        )
    }

    private suspend fun translateViaPublicNmt(
        text: String,
        sourceTag: String,
        targetTag: String
    ): RichTranslationResult? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val q = URLEncoder.encode(text, "UTF-8")
            val sl = URLEncoder.encode(sourceTag, "UTF-8")
            val tl = URLEncoder.encode(targetTag, "UTF-8")
            val url =
                "https://translate.googleapis.com/translate_a/single?client=gtx&sl=$sl&tl=$tl&dt=t&dt=rm&q=$q"
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 7_000
                setRequestProperty("User-Agent", "WorldPulse/3.13.0")
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONArray(body)
            val segments = root.optJSONArray(0) ?: return@withContext null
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
            val translated = translatedBuilder.toString().trim()
            if (translated.isBlank()) return@withContext null
            val roman = romanBuilder.toString().trim()
            RichTranslationResult(
                translatedText = translated,
                transliteration = if (roman.equals(translated, ignoreCase = true)) "" else roman,
                engineLabel = "Global NMT"
            )
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun getOrCreateTranslator(src: String, dst: String): Translator {
        val pair = src to dst
        val existing = cachedTranslator
        if (existing != null && cachedPair == pair) return existing

        existing?.close()
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(src)
            .setTargetLanguage(dst)
            .build()
        return Translation.getClient(options).also {
            cachedTranslator = it
            cachedPair = pair
        }
    }

    fun close() {
        cachedTranslator?.close()
        cachedTranslator = null
        cachedPair = null
    }
}

/**
 * Tiny zero-dependency await extension for Google Play Services Task<T>.
 */
internal suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { exception ->
        if (cont.isActive) cont.resumeWithException(exception)
    }
    addOnCanceledListener {
        cont.cancel()
    }
}
