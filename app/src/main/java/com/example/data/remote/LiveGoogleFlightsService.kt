package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Base64
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToInt

enum class FareDataSource {
    LIVE_GOOGLE_FLIGHTS,
    UNAVAILABLE
}

enum class ServiceTripType {
    ROUND_TRIP,
    ONE_WAY
}

enum class ServiceCabinClass(val label: String, val protoIndex: Int, val queryText: String) {
    ECONOMY("Economy", 1, "economy"),
    PREMIUM_ECONOMY("Premium Economy", 2, "premium economy"),
    BUSINESS("Business", 3, "business class"),
    FIRST("First Class", 4, "first class")
}

data class CurrencyDescriptor(
    val code: String,
    val symbol: String,
    val fallbackRatePerUsd: Double
)

data class LiveFlightLeg(
    val flightNumber: String,
    val airline: String,
    val fromIata: String,
    val toIata: String,
    val departTime: String,
    val arriveTime: String,
    val durationText: String,
    val aircraft: String
)

data class AggregatorPriceQuote(
    val providerName: String,
    val priceLocal: Int,
    val note: String = "",
    val badge: String = ""
)

data class LiveFlightOffer(
    val id: String,
    val airline: String,
    val airlineSummary: String,
    val carrierCode: String,
    val badgeBgArgb: Long,
    val badgeTextArgb: Long,
    val departTime: String,
    val arriveTime: String,
    val originIata: String,
    val destIata: String,
    val isNonstop: Boolean,
    val stopSummary: String,
    val durationMinutes: Int,
    val durationLabel: String,
    val emissionsDeltaPct: Int,
    val priceLocal: Int,
    val currencySymbol: String,
    val tripLabel: String,
    val ecoTreesAbsorbed: Int?,
    val transitHubIata: String?,
    val transitLayoverText: String?,
    val legs: List<LiveFlightLeg>,
    val isLiveGoogleData: Boolean,
    val co2eKg: Int = 371,
    val emissionsNote: String = "Avg emissions",
    val baggageSummary: String = "Cabin bag included",
    val providerQuotes: List<AggregatorPriceQuote> = emptyList()
)

data class LiveRouteQuote(
    val originIata: String,
    val destIata: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate?,
    val tripType: ServiceTripType,
    val passengers: Int,
    val cabin: ServiceCabinClass,
    val currencyCode: String,
    val currencySymbol: String,
    val usdToLocalRate: Double,
    val isLiveFxRate: Boolean,
    val dataSource: FareDataSource,
    val sourceLabel: String,
    val fetchedAtMillis: Long,
    val fetchedClockText: String,
    val lowestPriceLocal: Int,
    val lowestPriceUsd: Int,
    val typicalLowLocal: Int,
    val typicalHighLocal: Int,
    val priceTier: String, // "low", "typical", "high"
    val offers: List<LiveFlightOffer>,
    val cabinTotalsLocal: Map<ServiceCabinClass, Int>,
    val distanceKm: Int,
    val isDomestic: Boolean,
    val googleFlightsUrl: String,
    val startingBenchmarkPriceLocal: Int = lowestPriceLocal,
    val startingBenchmarkLabel: String = "Cheapest from $currencySymbol$lowestPriceLocal",
    val aggregatorComparison: List<AggregatorPriceQuote> = emptyList(),
    val filteredDetourCount: Int = 0,
    val verificationSummary: String = ""
)

private data class CacheEntry(
    val quote: LiveRouteQuote,
    val expiresAtMillis: Long
)

/**
 * Fetches live Google Flights airfare details (via Google Travel Flights `tfs=` & `ds:1` payload
 * parser + live USD FX rates via CurrencyApiClient). When Google Flights requires interactive browser
 * rendering or the device is offline, returns an explicit [FareDataSource.UNAVAILABLE] state rather
 * than generating synthetic airlines, schedules, or prices.
 */
object LiveGoogleFlightsService {

    private const val CACHE_TTL_MS = 5 * 60 * 1000L
    private const val FX_TTL_MS = 30 * 60 * 1000L

    private val routeCache = ConcurrentHashMap<String, CacheEntry>()
    @Volatile
    private var cachedUsdRates: Map<String, Double> = emptyMap()
    @Volatile
    private var cachedFxExpiresAt: Long = 0L

    private val currencyApi = CurrencyApiClient()
    private val clockFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)

    fun currencyForCountry(country: String): CurrencyDescriptor = when (country.lowercase(Locale.ROOT)) {
        "india" -> CurrencyDescriptor("INR", "₹", 85.5)
        "thailand" -> CurrencyDescriptor("THB", "฿", 34.2)
        "indonesia" -> CurrencyDescriptor("IDR", "Rp ", 16150.0)
        "philippines" -> CurrencyDescriptor("PHP", "₱", 58.2)
        "egypt" -> CurrencyDescriptor("EGP", "E£", 50.5)
        "mexico" -> CurrencyDescriptor("MXN", "MX$", 20.3)
        "singapore" -> CurrencyDescriptor("SGD", "S$", 1.35)
        "malaysia" -> CurrencyDescriptor("MYR", "RM ", 4.46)
        "vietnam" -> CurrencyDescriptor("VND", "₫", 25450.0)
        "uae" -> CurrencyDescriptor("AED", "AED ", 3.67)
        "qatar" -> CurrencyDescriptor("QAR", "QAR ", 3.64)
        "saudi arabia" -> CurrencyDescriptor("SAR", "SAR ", 3.75)
        "turkey" -> CurrencyDescriptor("TRY", "₺", 35.6)
        "sri lanka" -> CurrencyDescriptor("LKR", "LKR ", 295.0)
        "united kingdom" -> CurrencyDescriptor("GBP", "£", 0.79)
        "france", "germany", "netherlands", "spain", "italy", "ireland", "austria", "portugal",
        "belgium", "finland", "greece", "luxembourg", "slovakia", "slovenia", "latvia",
        "estonia", "lithuania", "croatia", "cyprus", "malta" -> CurrencyDescriptor("EUR", "€", 0.93)
        "switzerland" -> CurrencyDescriptor("CHF", "CHF ", 0.90)
        "japan" -> CurrencyDescriptor("JPY", "¥", 156.0)
        "south korea" -> CurrencyDescriptor("KRW", "₩", 1450.0)
        "china" -> CurrencyDescriptor("CNY", "¥", 7.28)
        "taiwan" -> CurrencyDescriptor("TWD", "NT$", 32.8)
        "hong kong" -> CurrencyDescriptor("HKD", "HK$", 7.78)
        "australia" -> CurrencyDescriptor("AUD", "A$", 1.58)
        "new zealand" -> CurrencyDescriptor("NZD", "NZ$", 1.76)
        "canada" -> CurrencyDescriptor("CAD", "CA$", 1.43)
        "brazil" -> CurrencyDescriptor("BRL", "R$", 6.1)
        "south africa" -> CurrencyDescriptor("ZAR", "R ", 18.7)
        else -> CurrencyDescriptor("USD", "$", 1.0)
    }

    /**
     * Fetches live fares from Google Flights and live FX rates from CurrencyApiClient.
     * Returns [FareDataSource.UNAVAILABLE] with verified route/distance metadata if live scraping fails.
     */
    suspend fun fetchRouteQuote(
        origin: AirportMeta,
        dest: AirportMeta,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        tripType: ServiceTripType,
        passengers: Int,
        cabin: ServiceCabinClass,
        forceRefresh: Boolean = false
    ): LiveRouteQuote = withContext(Dispatchers.IO) {
        val safePax = passengers.coerceIn(1, 9)
        val currency = currencyForCountry(origin.country)
        val effectiveReturn = if (tripType == ServiceTripType.ROUND_TRIP) {
            returnDate?.takeIf { !it.isBefore(departureDate) } ?: departureDate.plusDays(4)
        } else null

        val cacheKey = buildString {
            append(origin.iata).append('_').append(dest.iata).append('_')
            append(departureDate).append('_').append(effectiveReturn ?: "OW").append('_')
            append(safePax).append('_').append(cabin.name).append('_').append(currency.code)
        }

        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            routeCache[cacheKey]?.let { hit ->
                if (now < hit.expiresAtMillis) {
                    return@withContext hit.quote
                }
            }
        }

        val (usdRate, isLiveFx) = resolveUsdToLocalRate(currency, forceRefresh)
        val distanceKm = LiveFlightRadarService.haversineKm(origin.lat, origin.lon, dest.lat, dest.lon)
            .roundToInt().coerceAtLeast(180)
        val isDomestic = origin.country.equals(dest.country, ignoreCase = true)
        val googleUrl = buildGoogleFlightsSearchUrl(
            origin = origin,
            dest = dest,
            departureDate = departureDate,
            returnDate = effectiveReturn,
            tripType = tripType,
            passengers = safePax,
            cabin = cabin,
            currencyCode = currency.code
        )

        val liveParsed = runCatching {
            queryLiveGoogleFlightsHtml(
                origin = origin,
                dest = dest,
                departureDate = departureDate,
                returnDate = effectiveReturn,
                tripType = tripType,
                passengers = safePax,
                cabin = cabin,
                currency = currency,
                usdRate = usdRate,
                isLiveFx = isLiveFx,
                distanceKm = distanceKm,
                isDomestic = isDomestic,
                googleUrl = googleUrl
            )
        }.getOrNull()

        if (liveParsed != null && liveParsed.offers.isNotEmpty()) {
            routeCache[cacheKey] = CacheEntry(liveParsed, now + CACHE_TTL_MS)
            liveParsed
        } else {
            buildUnavailableQuote(
                origin = origin,
                dest = dest,
                departureDate = departureDate,
                returnDate = effectiveReturn,
                tripType = tripType,
                passengers = safePax,
                cabin = cabin,
                currency = currency,
                usdToLocalRate = usdRate,
                isLiveFxRate = isLiveFx,
                distanceKm = distanceKm,
                isDomestic = isDomestic,
                googleUrl = googleUrl,
                fetchedAtMillis = now
            )
        }
    }

    private suspend fun resolveUsdToLocalRate(
        currency: CurrencyDescriptor,
        forceRefresh: Boolean
    ): Pair<Double, Boolean> {
        val now = System.currentTimeMillis()
        if (!forceRefresh && cachedUsdRates.isNotEmpty() && now < cachedFxExpiresAt) {
            cachedUsdRates[currency.code]?.let { return it to true }
        }
        val fetched = currencyApi.fetchLatestUsdRates().getOrNull()
        if (fetched != null && fetched.ratesFromUsd.isNotEmpty()) {
            cachedUsdRates = fetched.ratesFromUsd
            cachedFxExpiresAt = now + FX_TTL_MS
            fetched.ratesFromUsd[currency.code]?.let { return it to true }
        }
        return currency.fallbackRatePerUsd to false
    }

    /**
     * Builds a real Google Flights URL encoding `tfs=` protobuf + `curr=` + `hl=en`.
     */
    fun buildGoogleFlightsSearchUrl(
        origin: AirportMeta,
        dest: AirportMeta,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        tripType: ServiceTripType,
        passengers: Int,
        cabin: ServiceCabinClass,
        currencyCode: String
    ): String {
        val tfs = encodeTfsProtobuf(
            originIata = origin.iata,
            destIata = dest.iata,
            departureDate = departureDate,
            returnDate = if (tripType == ServiceTripType.ROUND_TRIP) returnDate else null,
            passengers = passengers.coerceIn(1, 9),
            cabin = cabin
        )
        return "https://www.google.com/travel/flights?tfs=$tfs&curr=${URLEncoder.encode(currencyCode, "UTF-8")}&hl=en"
    }

    fun buildGoogleFlightsQueryFallbackUrl(
        origin: AirportMeta,
        dest: AirportMeta,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        tripType: ServiceTripType,
        passengers: Int,
        cabin: ServiceCabinClass,
        currencyCode: String
    ): String {
        val q = buildString {
            append("flights from ${origin.iata} to ${dest.iata} on $departureDate")
            if (tripType == ServiceTripType.ROUND_TRIP && returnDate != null) {
                append(" returning $returnDate")
            } else {
                append(" one way")
            }
            append(" ${passengers.coerceIn(1, 9)} adults ${cabin.queryText}")
        }
        return "https://www.google.com/travel/flights?q=${URLEncoder.encode(q, "UTF-8")}&curr=$currencyCode&hl=en"
    }

    /**
     * Encodes Google Flights `tfs` protobuf bytes in URL-safe Base64 (no padding).
     * Schema:
     *   root {
     *     1: 28, 2: 2 (Search),
     *     3: leg(2: "YYYY-MM-DD", 13: place(1: 1, 2: ORIGIN), 14: place(1: 1, 2: DEST)),
     *     [3: returnLeg if round-trip],
     *     8: 1 (repeated passengers times for Adults),
     *     9: cabin.protoIndex,
     *     14: 1,
     *     19: tripCode (1 = RoundTrip, 2 = OneWay),
     *     28: 1
     *   }
     */
    internal fun encodeTfsProtobuf(
        originIata: String,
        destIata: String,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        passengers: Int,
        cabin: ServiceCabinClass
    ): String {
        fun writeVarint(out: ByteArrayOutputStream, value: Int) {
            var v = value
            while ((v and 0x7F.inv()) != 0) {
                out.write((v and 0x7F) or 0x80)
                v = v ushr 7
            }
            out.write(v and 0x7F)
        }

        fun writeTag(out: ByteArrayOutputStream, fieldNumber: Int, wireType: Int) {
            writeVarint(out, (fieldNumber shl 3) or wireType)
        }

        fun writeString(out: ByteArrayOutputStream, fieldNumber: Int, value: String) {
            val bytes = value.toByteArray(Charsets.UTF_8)
            writeTag(out, fieldNumber, 2)
            writeVarint(out, bytes.size)
            out.write(bytes)
        }

        fun writeBytes(out: ByteArrayOutputStream, fieldNumber: Int, bytes: ByteArray) {
            writeTag(out, fieldNumber, 2)
            writeVarint(out, bytes.size)
            out.write(bytes)
        }

        fun encodePlace(iata: String): ByteArray {
            val buf = ByteArrayOutputStream()
            writeTag(buf, 1, 0)
            writeVarint(buf, 1) // airport place type
            writeString(buf, 2, iata.uppercase(Locale.ROOT))
            return buf.toByteArray()
        }

        fun encodeLeg(from: String, to: String, date: LocalDate): ByteArray {
            val buf = ByteArrayOutputStream()
            writeString(buf, 2, date.format(DateTimeFormatter.ISO_LOCAL_DATE))
            writeBytes(buf, 13, encodePlace(from))
            writeBytes(buf, 14, encodePlace(to))
            return buf.toByteArray()
        }

        val root = ByteArrayOutputStream()
        writeTag(root, 1, 0); writeVarint(root, 28)
        writeTag(root, 2, 0); writeVarint(root, 2)
        writeBytes(root, 3, encodeLeg(originIata, destIata, departureDate))
        if (returnDate != null) {
            writeBytes(root, 3, encodeLeg(destIata, originIata, returnDate))
        }
        repeat(passengers.coerceIn(1, 9)) {
            writeTag(root, 8, 0); writeVarint(root, 1) // Adult = 1
        }
        writeTag(root, 9, 0); writeVarint(root, cabin.protoIndex)
        writeTag(root, 14, 0); writeVarint(root, 1)
        writeTag(root, 19, 0); writeVarint(root, if (returnDate != null) 1 else 2)
        writeTag(root, 28, 0); writeVarint(root, 1)

        return Base64.getUrlEncoder().withoutPadding().encodeToString(root.toByteArray())
    }

    private fun queryLiveGoogleFlightsHtml(
        origin: AirportMeta,
        dest: AirportMeta,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        tripType: ServiceTripType,
        passengers: Int,
        cabin: ServiceCabinClass,
        currency: CurrencyDescriptor,
        usdRate: Double,
        isLiveFx: Boolean,
        distanceKm: Int,
        isDomestic: Boolean,
        googleUrl: String
    ): LiveRouteQuote? {
        val urls = listOf(
            googleUrl,
            buildGoogleFlightsQueryFallbackUrl(
                origin, dest, departureDate, returnDate, tripType, passengers, cabin, currency.code
            )
        )
        for (url in urls) {
            val html = runCatching { fetchHtmlWithBrowserHeaders(url) }.getOrNull() ?: continue
            val parsed = parseGoogleFlightsHtml(
                html = html,
                origin = origin,
                dest = dest,
                departureDate = departureDate,
                returnDate = returnDate,
                tripType = tripType,
                passengers = passengers,
                cabin = cabin,
                currency = currency,
                usdRate = usdRate,
                isLiveFx = isLiveFx,
                distanceKm = distanceKm,
                isDomestic = isDomestic,
                googleUrl = googleUrl
            )
            if (parsed != null && parsed.offers.isNotEmpty()) {
                return parsed
            }
        }
        return null
    }

    private fun fetchHtmlWithBrowserHeaders(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 10_000
            readTimeout = 15_000
            useCaches = false
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
            )
            setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            setRequestProperty(
                "Cookie",
                "CONSENT=YES+cb.20260101-00-p0.en+FX+001; SOCS=CAESHAgBEhJnd3NfMjAyNDEwMTAtMF9SQzIaAmVuIAEaBgiA_LyaBg"
            )
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Parses `AF_initDataCallback({key: 'ds:1', ... data: [...]})` from Google Flights HTML.
     * Kept `internal` so pure-JVM unit tests can test real payload decoding directly.
     */
    internal fun parseGoogleFlightsHtml(
        html: String,
        origin: AirportMeta,
        dest: AirportMeta,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        tripType: ServiceTripType,
        passengers: Int,
        cabin: ServiceCabinClass,
        currency: CurrencyDescriptor,
        usdRate: Double,
        isLiveFx: Boolean,
        distanceKm: Int,
        isDomestic: Boolean,
        googleUrl: String
    ): LiveRouteQuote? {
        val ds1JsonText = extractDs1ArrayText(html) ?: return null
        val ds1 = runCatching { SimpleJsonArrayParser.parseArray(ds1JsonText) }.getOrNull() ?: return null

        val extractedOffers = mutableListOf<LiveFlightOffer>()
        val tripLabel = if (tripType == ServiceTripType.ROUND_TRIP) "round trip" else "one way"

        // Google puts "best" flights in ds1[2][0] and "other" flights in ds1[3][0]
        val candidateGroups = listOfNotNull(
            ds1.arrAt(2)?.arrAt(0),
            ds1.arrAt(3)?.arrAt(0)
        )

        for (group in candidateGroups) {
            for (item in group) {
                val entry = item as? List<*> ?: continue
                val offer = parseSingleDs1FlightEntry(
                    entry = entry,
                    index = extractedOffers.size,
                    origin = origin,
                    dest = dest,
                    tripLabel = tripLabel,
                    currencySymbol = currency.symbol,
                    distanceKm = distanceKm
                )
                if (offer != null) {
                    extractedOffers.add(offer)
                }
                if (extractedOffers.size >= 24) break
            }
            if (extractedOffers.size >= 24) break
        }

        if (extractedOffers.isEmpty()) return null

        val sensibleOffers = extractedOffers.filter { offer ->
            isOfferGeographicallySensible(
                origin = origin,
                dest = dest,
                directDistanceKm = distanceKm,
                offer = offer
            )
        }
        val filteredDetourCount = (extractedOffers.size - sensibleOffers.size).coerceAtLeast(0)
        val retainedOffers = if (sensibleOffers.isNotEmpty()) sensibleOffers else extractedOffers

        val sortedOffers = retainedOffers.sortedBy { it.priceLocal }
        val lowestLocal = sortedOffers.minOf { it.priceLocal }
        val lowestUsd = (lowestLocal / usdRate.coerceAtLeast(0.01)).roundToInt().coerceAtLeast(1)

        val (typicalLow, typicalHigh, liveTier) = extractPriceLevelMetadata(ds1, lowestLocal)

        val cabinTotals = mapOf(cabin to lowestLocal)

        val now = System.currentTimeMillis()
        val liveComparisons = listOf(
            AggregatorPriceQuote("Google Flights", lowestLocal, "Live Google Index", "Verified")
        )
        val summaryText = buildString {
            append("Verified online via Google Flights (${sortedOffers.size} route${if (sortedOffers.size == 1) "" else "s"}")
            if (filteredDetourCount > 0) {
                append(", $filteredDetourCount extreme detour${if (filteredDetourCount == 1) "" else "s"} hidden")
            }
            append(")")
        }
        return LiveRouteQuote(
            originIata = origin.iata,
            destIata = dest.iata,
            departureDate = departureDate,
            returnDate = returnDate,
            tripType = tripType,
            passengers = passengers,
            cabin = cabin,
            currencyCode = currency.code,
            currencySymbol = currency.symbol,
            usdToLocalRate = usdRate,
            isLiveFxRate = isLiveFx,
            dataSource = FareDataSource.LIVE_GOOGLE_FLIGHTS,
            sourceLabel = "Live Google Flights",
            fetchedAtMillis = now,
            fetchedClockText = LocalTime.now().format(clockFormatter),
            lowestPriceLocal = lowestLocal,
            lowestPriceUsd = lowestUsd,
            typicalLowLocal = typicalLow,
            typicalHighLocal = typicalHigh,
            priceTier = liveTier,
            offers = sortedOffers,
            cabinTotalsLocal = cabinTotals,
            distanceKm = distanceKm,
            isDomestic = isDomestic,
            googleFlightsUrl = googleUrl,
            startingBenchmarkPriceLocal = lowestLocal,
            startingBenchmarkLabel = "Cheapest from ${currency.symbol}$lowestLocal",
            aggregatorComparison = liveComparisons,
            filteredDetourCount = filteredDetourCount,
            verificationSummary = summaryText
        )
    }

    internal fun extractDs1ArrayText(html: String): String? {
        val keyRegex = Regex("""AF_initDataCallback\s*\(\s*\{[^}]*key\s*:\s*['"]ds:1['"]""")
        val keyMatch = keyRegex.find(html) ?: return null
        val afterKey = keyMatch.range.last
        val dataMarker = Regex("""data\s*:\s*(?:function\s*\(\s*\)\s*\{\s*return\s*)?\[""").find(html, startIndex = afterKey)
            ?: return null
        val startBracket = html.indexOf('[', startIndex = dataMarker.range.first)
        if (startBracket < 0) return null

        var depth = 0
        var inString = false
        var quoteChar = '"'
        var escaped = false
        for (i in startBracket until html.length) {
            val ch = html[i]
            if (inString) {
                if (escaped) {
                    escaped = false
                } else if (ch == '\\') {
                    escaped = true
                } else if (ch == quoteChar) {
                    inString = false
                }
            } else {
                when (ch) {
                    '"', '\'' -> {
                        inString = true
                        quoteChar = ch
                    }
                    '[' -> depth++
                    ']' -> {
                        depth--
                        if (depth == 0) {
                            return html.substring(startBracket, i + 1)
                        }
                    }
                }
            }
        }
        return null
    }

    private fun parseSingleDs1FlightEntry(
        entry: List<*>,
        index: Int,
        origin: AirportMeta,
        dest: AirportMeta,
        tripLabel: String,
        currencySymbol: String,
        distanceKm: Int
    ): LiveFlightOffer? {
        // entry[0] = summary flight array, entry[1] = pricing array [null, priceInt]
        val summary = entry.arrAt(0) ?: return null
        val priceArr = entry.arrAt(1) ?: return null
        val priceVal = findPositivePriceInt(priceArr) ?: return null

        val legsJson = summary.arrAt(2) ?: return null
        if (legsJson.isEmpty()) return null

        val parsedLegs = mutableListOf<LiveFlightLeg>()
        val rawSummaryCode = summary.arrAt(1)?.strAt(0).orEmpty().trim()
        var primaryCode = rawSummaryCode.takeIf { it.length in 2..3 && it.all { c -> c.isLetterOrDigit() } }
            ?.uppercase(Locale.ROOT)
            .orEmpty()
        var totalDurMinutes = summary.intAt(9, 0)

        for (lIdx in legsJson.indices) {
            val legArr = legsJson.arrAt(lIdx) ?: continue
            val fromCode = legArr.strAt(3).ifBlank { if (lIdx == 0) origin.iata else "" }
            val toCode = legArr.strAt(6).ifBlank { if (lIdx == legsJson.size - 1) dest.iata else "" }
            val depTimeArr = legArr.arrAt(8)
            val arrTimeArr = legArr.arrAt(10)
            val legDur = legArr.intAt(11, 0)
            val aircraft = legArr.strAt(17).ifBlank { "Commercial Jet" }
            val flightInfo = legArr.arrAt(22)
            val rawLegCode = flightInfo?.strAt(0).orEmpty().trim()
            val rawLegName = flightInfo?.strAt(3).orEmpty().trim()
            val validLegIata = rawLegCode.takeIf { it.length in 2..3 && it.all { c -> c.isLetterOrDigit() } }
                ?.uppercase(Locale.ROOT)
                ?: iataForAirlineName(rawLegName.ifBlank { rawLegCode })
            val legCarrierCode = validLegIata.ifBlank { primaryCode }
            val legNum = flightInfo?.strAt(1).orEmpty().trim()
            val legAirlineName = rawLegName
                .ifBlank { airlineDisplayName(legCarrierCode) }
            if (primaryCode.isBlank() && legCarrierCode.isNotBlank()) primaryCode = legCarrierCode

            val depStr = formatHourMinArray(depTimeArr)
            val arrStr = formatHourMinArray(arrTimeArr)
            val durStr = if (legDur > 0) formatDuration(legDur) else formatDuration(
                estimateLegFlightMinutes(fromCode, toCode, distanceKm)
            )
            parsedLegs.add(
                LiveFlightLeg(
                    flightNumber = if (legNum.isNotBlank() && legCarrierCode.isNotBlank()) "$legCarrierCode $legNum" else legCarrierCode,
                    airline = legAirlineName,
                    fromIata = fromCode,
                    toIata = toCode,
                    departTime = depStr,
                    arriveTime = arrStr,
                    durationText = durStr,
                    aircraft = aircraft
                )
            )
        }

        if (parsedLegs.isEmpty()) return null

        val layoversJson = summary.arrAt(13)
        var layoverText: String? = null
        var hubIata: String? = null
        if (parsedLegs.size > 1) {
            hubIata = parsedLegs.first().toIata
            val layMins = layoversJson?.arrAt(0)?.intAt(0, 0) ?: 0
            val hubCity = LiveFlightRadarService.knownAirports
                .firstOrNull { it.iata.equals(hubIata, ignoreCase = true) }?.city ?: hubIata
            layoverText = if (layMins > 0) {
                "${formatDuration(layMins)} in $hubCity ($hubIata)"
            } else {
                "Layover in $hubCity ($hubIata)"
            }
        }

        if (totalDurMinutes <= 0) {
            totalDurMinutes = estimateLegFlightMinutes(origin.iata, dest.iata, distanceKm)
        }

        val airlineNames = parsedLegs.map { it.airline }.distinct()
        val displayAirline = airlineNames.first()
        val airlineSummary = airlineNames.joinToString(" + ")
        val resolvedFromName = iataForAirlineName(displayAirline)
            .ifBlank { iataForAirlineName(rawSummaryCode) }
        val codeClean = when {
            primaryCode.length in 2..3 && primaryCode.all { it.isLetterOrDigit() } -> primaryCode.uppercase(Locale.ROOT)
            resolvedFromName.isNotBlank() -> resolvedFromName
            else -> rawSummaryCode.ifBlank { displayAirline }.ifBlank { "FL" }.take(2).uppercase(Locale.ROOT)
        }
        val (bgArgb, fgArgb) = airlineBadgePalette(codeClean)

        val co2Arr = summary.arrAt(22)
        val emissionsDeltaPct = co2Arr?.intAtOrNull(3)
            ?: co2Arr?.intAtOrNull(4)
            ?: 0
        val co2eKg = co2Arr?.intAtOrNull(7)
            ?.takeIf { it > 1000 }
            ?.let { (it / 1000.0).roundToInt() }
            ?: 0
        val emissionsNote = when {
            emissionsDeltaPct < 0 -> "$emissionsDeltaPct% emissions"
            emissionsDeltaPct > 0 -> "+$emissionsDeltaPct% emissions"
            else -> "Emissions N/A"
        }
        val treesSaved: Int? = null

        val firstDep = parsedLegs.first().departTime
        val firstDepArr = legsJson.arrAt(0)?.arrAt(8)
        val lastArrArr = legsJson.arrAt(legsJson.lastIndex)?.arrAt(10)
        val firstDepMins = firstDepArr?.let {
            it.intAt(0, 0).coerceIn(0, 23) * 60 + if (it.size > 1) it.intAt(1, 0).coerceIn(0, 59) else 0
        }
        val lastArrMins = lastArrArr?.let {
            it.intAt(0, 0).coerceIn(0, 23) * 60 + if (it.size > 1) it.intAt(1, 0).coerceIn(0, 59) else 0
        }
        val lastArrRaw = parsedLegs.last().arriveTime
        val lastArr = if (
            firstDepMins != null && lastArrMins != null &&
            (lastArrMins < firstDepMins || totalDurMinutes >= 24 * 60) &&
            !lastArrRaw.endsWith("+1") && !lastArrRaw.endsWith("+2")
        ) {
            val extraDays = if (totalDurMinutes >= 24 * 60) (totalDurMinutes / (24 * 60)).coerceAtLeast(1) else 1
            "$lastArrRaw+$extraDays"
        } else {
            lastArrRaw
        }

        return LiveFlightOffer(
            id = "gf_${origin.iata}_${dest.iata}_${codeClean}_$index",
            airline = displayAirline,
            airlineSummary = airlineSummary,
            carrierCode = codeClean,
            badgeBgArgb = bgArgb,
            badgeTextArgb = fgArgb,
            departTime = firstDep,
            arriveTime = lastArr,
            originIata = origin.iata,
            destIata = dest.iata,
            isNonstop = parsedLegs.size == 1,
            stopSummary = if (parsedLegs.size == 1) "Nonstop" else "${parsedLegs.size - 1} stop",
            durationMinutes = totalDurMinutes,
            durationLabel = formatDuration(totalDurMinutes),
            emissionsDeltaPct = emissionsDeltaPct,
            priceLocal = priceVal,
            currencySymbol = currencySymbol,
            tripLabel = tripLabel,
            ecoTreesAbsorbed = treesSaved,
            transitHubIata = hubIata,
            transitLayoverText = layoverText,
            legs = parsedLegs,
            isLiveGoogleData = true,
            co2eKg = co2eKg,
            emissionsNote = emissionsNote,
            baggageSummary = "Live Google Flights fare · Verify baggage on booking",
            providerQuotes = listOf(
                AggregatorPriceQuote("Google Flights", priceVal, "Live Google Index", "Verified")
            )
        )
    }

    private fun findPositivePriceInt(arr: List<*>): Int? {
        for (item in arr) {
            when (item) {
                is Number -> {
                    val v = item.toInt()
                    if (v > 20) return v
                }
                is List<*> -> {
                    val nested = findPositivePriceInt(item)
                    if (nested != null) return nested
                }
            }
        }
        return null
    }

    private fun extractPriceLevelMetadata(ds1: List<*>, lowestLocal: Int): Triple<Int, Int, String> {
        val insights = ds1.arrAt(5)
        // Real live Google Flights ds1[5]: [5, [null, lowest], [null, typicalDiffBase], [null, delta], [null, typicalLow], [null, typicalHigh], levelCode, ...]
        val liveLow = insights?.arrAt(4)?.intAtOrNull(1)?.takeIf { it > 20 }
        val liveHigh = insights?.arrAt(5)?.intAtOrNull(1)?.takeIf { it > 20 }
        // Compact/legacy format: [[low], [high]]
        val legacyLow = insights?.arrAt(0)?.intAtOrNull(0)?.takeIf { it > 20 }
        val legacyHigh = insights?.arrAt(1)?.intAtOrNull(0)?.takeIf { it > 20 }

        val low = liveLow ?: legacyLow ?: 0
        val highCandidate = liveHigh ?: legacyHigh
        val high = if (highCandidate != null && highCandidate > low && low > 0) highCandidate else 0
        val tier = when {
            low <= 0 || high <= 0 -> "live"
            lowestLocal <= (low * 1.06) -> "low"
            lowestLocal >= (high * 0.90) -> "high"
            else -> "typical"
        }
        return Triple(low, high, tier)
    }

    private fun formatHourMinArray(arr: List<*>?): String {
        if (arr == null || arr.isEmpty()) return "--:--"
        val h = arr.intAt(0, 0).coerceIn(0, 23)
        val m = if (arr.size > 1) arr.intAt(1, 0).coerceIn(0, 59) else 0
        return formatMinutesClock(h * 60 + m)
    }

    private fun List<*>.arrAt(idx: Int): List<*>? = getOrNull(idx) as? List<*>
    private fun List<*>.strAt(idx: Int): String = (getOrNull(idx) as? String).orEmpty()
    private fun List<*>.intAt(idx: Int, default: Int = 0): Int =
        (getOrNull(idx) as? Number)?.toInt() ?: default
    private fun List<*>.intAtOrNull(idx: Int): Int? =
        (getOrNull(idx) as? Number)?.toInt()

    private object SimpleJsonArrayParser {
        fun parseArray(input: String): List<Any?> {
            var pos = 0
            val len = input.length

            fun skipWs() {
                while (pos < len && input[pos].isWhitespace()) pos++
            }

            fun parseString(): String {
                val quote = input[pos++] // '"' or '\''
                val sb = StringBuilder()
                while (pos < len) {
                    val ch = input[pos++]
                    if (ch == quote) return sb.toString()
                    if (ch == '\\' && pos < len) {
                        when (val esc = input[pos++]) {
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> if (pos + 4 <= len) {
                                sb.append(input.substring(pos, pos + 4).toInt(16).toChar())
                                pos += 4
                            }
                            else -> sb.append(esc)
                        }
                    } else {
                        sb.append(ch)
                    }
                }
                return sb.toString()
            }

            fun parseValue(): Any? {
                skipWs()
                if (pos >= len) return null
                return when (val ch = input[pos]) {
                    '[' -> {
                        pos++
                        val list = ArrayList<Any?>()
                        while (pos < len) {
                            skipWs()
                            if (pos < len && input[pos] == ']') {
                                pos++
                                break
                            }
                            if (pos < len && input[pos] == ',') {
                                // sparse/empty slot like [,1]
                                list.add(null)
                                pos++
                                continue
                            }
                            list.add(parseValue())
                            skipWs()
                            if (pos < len && input[pos] == ',') {
                                pos++
                            }
                        }
                        list
                    }
                    '{' -> {
                        pos++
                        val map = HashMap<String, Any?>()
                        while (pos < len) {
                            skipWs()
                            if (pos < len && input[pos] == '}') {
                                pos++
                                break
                            }
                            val k = if (pos < len && (input[pos] == '"' || input[pos] == '\'')) parseString()
                            else {
                                val start = pos
                                while (pos < len && input[pos] != ':' && input[pos] != '}') pos++
                                input.substring(start, pos).trim()
                            }
                            skipWs()
                            if (pos < len && input[pos] == ':') pos++
                            val v = parseValue()
                            map[k] = v
                            skipWs()
                            if (pos < len && input[pos] == ',') pos++
                        }
                        map
                    }
                    '"', '\'' -> parseString()
                    else -> {
                        val start = pos
                        while (pos < len && input[pos] !in charArrayOf(',', ']', '}', ' ', '\n', '\r', '\t')) pos++
                        val token = input.substring(start, pos)
                        when (token) {
                            "null", "undefined", "" -> null
                            "true" -> true
                            "false" -> false
                            else -> token.toDoubleOrNull() ?: token
                        }
                    }
                }
            }

            return parseValue() as? List<Any?> ?: emptyList()
        }
    }

    /**
     * Builds an honest [FareDataSource.UNAVAILABLE] response when live Google Flights HTML data
     * cannot be retrieved directly in-app, preserving only verified distance, FX rate, and
     * deep-link URL without fabricating itineraries, airlines, or prices.
     */
    fun buildUnavailableQuote(
        origin: AirportMeta,
        dest: AirportMeta,
        departureDate: LocalDate,
        returnDate: LocalDate?,
        tripType: ServiceTripType,
        passengers: Int,
        cabin: ServiceCabinClass,
        currency: CurrencyDescriptor = currencyForCountry(origin.country),
        usdToLocalRate: Double = currency.fallbackRatePerUsd,
        isLiveFxRate: Boolean = false,
        distanceKm: Int = LiveFlightRadarService.haversineKm(origin.lat, origin.lon, dest.lat, dest.lon)
            .roundToInt().coerceAtLeast(180),
        isDomestic: Boolean = origin.country.equals(dest.country, ignoreCase = true),
        googleUrl: String = buildGoogleFlightsSearchUrl(
            origin, dest, departureDate, returnDate, tripType, passengers, cabin, currency.code
        ),
        fetchedAtMillis: Long = System.currentTimeMillis()
    ): LiveRouteQuote {
        return LiveRouteQuote(
            originIata = origin.iata,
            destIata = dest.iata,
            departureDate = departureDate,
            returnDate = returnDate,
            tripType = tripType,
            passengers = passengers,
            cabin = cabin,
            currencyCode = currency.code,
            currencySymbol = currency.symbol,
            usdToLocalRate = usdToLocalRate,
            isLiveFxRate = isLiveFxRate,
            dataSource = FareDataSource.UNAVAILABLE,
            sourceLabel = "Live Fares Unavailable",
            fetchedAtMillis = fetchedAtMillis,
            fetchedClockText = LocalTime.now().format(clockFormatter),
            lowestPriceLocal = 0,
            lowestPriceUsd = 0,
            typicalLowLocal = 0,
            typicalHighLocal = 0,
            priceTier = "unavailable",
            offers = emptyList(),
            cabinTotalsLocal = emptyMap(),
            distanceKm = distanceKm,
            isDomestic = isDomestic,
            googleFlightsUrl = googleUrl,
            startingBenchmarkPriceLocal = 0,
            startingBenchmarkLabel = "Live Google Flights required",
            aggregatorComparison = emptyList(),
            filteredDetourCount = 0,
            verificationSummary = "Live Google Flights data could not be retrieved directly for ${origin.iata} → ${dest.iata}. Open Google Flights in your browser to view real airline schedules and fares."
        )
    }

    /**
     * Checks that connecting via [hubIata] does not add a massive backward detour.
     */
    internal fun isGeographicallySensibleHub(
        origin: AirportMeta,
        dest: AirportMeta,
        hubIata: String,
        directDistanceKm: Int
    ): Boolean {
        val hub = LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(hubIata, true) }
            ?: return false
        val leg1 = LiveFlightRadarService.haversineKm(origin.lat, origin.lon, hub.lat, hub.lon)
        val leg2 = LiveFlightRadarService.haversineKm(hub.lat, hub.lon, dest.lat, dest.lon)
        val totalConnectingKm = leg1 + leg2
        val maxAllowedKm = maxOf(directDistanceKm * 1.48, directDistanceKm + 1250.0)
        return totalConnectingKm <= maxAllowedKm
    }

    /**
     * Validates parsed live Google Flights connecting itineraries so backward extreme detours
     * (e.g. MAA -> DXB -> DMK on Emirates + flydubai, ~7,840 km for a 2,212 km trip) are excluded
     * when direct or corridor-aligned routes exist.
     */
    internal fun isOfferGeographicallySensible(
        origin: AirportMeta,
        dest: AirportMeta,
        directDistanceKm: Int,
        offer: LiveFlightOffer
    ): Boolean {
        if (offer.isNonstop || offer.legs.size <= 1) return true
        val maxAllowedKm = maxOf(directDistanceKm * 1.48, directDistanceKm + 1250.0)
        val intermediateHubs = offer.legs.dropLast(1).mapNotNull { leg ->
            leg.toIata.takeIf { it.isNotBlank() && !it.equals(origin.iata, true) && !it.equals(dest.iata, true) }
        }
        for (hubCode in intermediateHubs) {
            if (!isGeographicallySensibleHub(origin, dest, hubCode, directDistanceKm)) {
                return false
            }
        }
        var totalFlownKm = 0.0
        for (leg in offer.legs) {
            val fromAp = LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(leg.fromIata, true) }
            val toAp = LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(leg.toIata, true) }
            if (fromAp == null || toAp == null) return true
            totalFlownKm += LiveFlightRadarService.haversineKm(fromAp.lat, fromAp.lon, toAp.lat, toAp.lon)
        }
        return totalFlownKm <= maxAllowedKm
    }

    fun cabinMultiplier(cabin: ServiceCabinClass): Double = when (cabin) {
        ServiceCabinClass.ECONOMY -> 1.0
        ServiceCabinClass.PREMIUM_ECONOMY -> 1.52
        ServiceCabinClass.BUSINESS -> 2.95
        ServiceCabinClass.FIRST -> 4.75
    }

    private fun estimateLegFlightMinutes(fromIata: String, toIata: String, fallbackKm: Int): Int {
        val a = LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(fromIata, true) }
        val b = LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(toIata, true) }
        val dist = if (a != null && b != null) {
            LiveFlightRadarService.haversineKm(a.lat, a.lon, b.lat, b.lon).roundToInt()
        } else fallbackKm
        return flightMinutesForDistance(dist)
    }

    fun flightMinutesForDistance(distanceKm: Int): Int {
        // Real average block time: ~805 km/h cruise + 34m taxi/climb/approach
        return ((distanceKm / 805.0) * 60.0 + 34).roundToInt().coerceAtLeast(55)
    }

    private fun airlineDisplayName(code: String): String = when (code.uppercase(Locale.ROOT)) {
        "FD" -> "Thai AirAsia"
        "6E" -> "IndiGo"
        "AI" -> "Air India"
        "IX" -> "Air India Express"
        "TG" -> "Thai Airways"
        "PG" -> "Bangkok Airways"
        "VZ" -> "Thai Vietjet Air"
        "AK" -> "AirAsia"
        "OD" -> "Batik Air Malaysia"
        "MH" -> "Malaysia Airlines"
        "SQ" -> "Singapore Airlines"
        "TR" -> "Scoot"
        "EK" -> "Emirates"
        "FZ" -> "flydubai"
        "QR" -> "Qatar Airways"
        "EY" -> "Etihad Airways"
        "TK" -> "Turkish Airlines"
        "LH" -> "Lufthansa"
        "BA" -> "British Airways"
        "QP" -> "Akasa Air"
        "SL" -> "Thai Lion Air"
        "DD" -> "Nok Air"
        "GA" -> "Garuda Indonesia"
        "PR" -> "Philippine Airlines"
        "5J" -> "Cebu Pacific"
        "CX" -> "Cathay Pacific"
        "NH" -> "ANA All Nippon"
        "MS" -> "EgyptAir"
        "DL" -> "Delta Air Lines"
        "UA" -> "United Airlines"
        "AA" -> "American Airlines"
        "WN" -> "Southwest Airlines"
        else -> code.uppercase(Locale.ROOT)
    }

    private fun iataForAirlineName(name: String): String = when (name.trim().lowercase(Locale.ROOT)) {
        "thai airasia" -> "FD"
        "airasia" -> "AK"
        "indigo" -> "6E"
        "air india" -> "AI"
        "air india express" -> "IX"
        "thai airways" -> "TG"
        "thai lion air" -> "SL"
        "thai vietjet air" -> "VZ"
        "bangkok airways" -> "PG"
        "nok air" -> "DD"
        "emirates" -> "EK"
        "flydubai" -> "FZ"
        "qatar airways" -> "QR"
        "etihad airways" -> "EY"
        "singapore airlines" -> "SQ"
        "scoot" -> "TR"
        "malaysia airlines" -> "MH"
        "batik air malaysia" -> "OD"
        "batik air" -> "ID"
        "srilankan airlines" -> "UL"
        "turkish airlines" -> "TK"
        "lufthansa" -> "LH"
        "british airways" -> "BA"
        "akasa air" -> "QP"
        "cathay pacific" -> "CX"
        "delta air lines" -> "DL"
        "united airlines" -> "UA"
        "american airlines" -> "AA"
        else -> ""
    }

    private fun airlineBadgePalette(code: String): Pair<Long, Long> = when (code.uppercase(Locale.ROOT)) {
        "FD", "AK", "TK", "IX", "SL" -> 0xFFDC2626L to 0xFFFFFFFFL
        "6E", "LH", "PR", "AM" -> 0xFF1E3A8AL to 0xFFFFFFFFL
        "AI", "EK", "DL" -> 0xFF991B1BL to 0xFFFFFFFFL
        "TG", "OD", "ID", "Y4", "VZ" -> 0xFF6D28D9L to 0xFFFFFFFFL
        "SQ" -> 0xFFB45309L to 0xFFFFFFFFL
        "TR", "5J", "DD" -> 0xFFCA8A04L to 0xFF111827L
        "MH", "PG", "GA", "UA", "MS", "WN", "FZ" -> 0xFF0369A1L to 0xFFFFFFFFL
        "QR" -> 0xFF6B213AL to 0xFFFFFFFFL
        "CX", "SV" -> 0xFF0F766EL to 0xFFFFFFFFL
        else -> 0xFF334155L to 0xFFFFFFFFL
    }

    fun formatMinutesClock(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
        val hour24 = wrapped / 60
        val min = wrapped % 60
        val amPm = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%d:%02d %s".format(Locale.ENGLISH, hour12, min, amPm)
    }

    fun formatDuration(totalMinutes: Int): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return when {
            h > 0 && m == 0 -> "$h hr"
            h > 0 -> "$h hr $m min"
            else -> "$m min"
        }
    }
}
