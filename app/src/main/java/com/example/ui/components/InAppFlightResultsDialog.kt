package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConnectingAirports
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AirportMeta
import com.example.data.remote.FareDataSource
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveGoogleFlightsService
import com.example.data.remote.LiveRouteQuote
import com.example.ui.theme.tabular
import com.example.util.LocationTimeZoneResolver
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ResultsSortMode(val label: String) {
    TOP("Top flights"),
    CHEAPEST("Cheapest"),
    FASTEST("Fastest")
}

private enum class ResultsStopFilter(val label: String) {
    ALL("All"),
    NONSTOP("Nonstop"),
    ONE_STOP("1 Stop Transit"),
    LOW_EMISSIONS("Low CO2e")
}

data class FlightLegSummary(
    val flightNumber: String,
    val airline: String,
    val fromIata: String,
    val toIata: String,
    val departTime: String,
    val arriveTime: String,
    val durationText: String,
    val aircraft: String
)

data class InAppFlightItinerary(
    val id: String,
    val airline: String,
    val airlineSummary: String,
    val carrierCode: String,
    val badgeBg: Color,
    val badgeText: Color,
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
    val legs: List<FlightLegSummary>
)

/**
 * Built-in Google-Flights-style window rendered completely inside WorldPulse:
 * - Price advisory card ("Prices are unlikely to drop below ...", "Prices are currently low/typical/high")
 * - Filter chips (All / Nonstop / 1 Stop Transit / Low CO2e) + Sort toggle
 * - Ranked "Top departing flights" cards with Nonstop + 1-stop transit connections,
 *   carrier badges, CO2e tree savings callout, and expandable leg/layover timelines.
 */
@Composable
fun InAppFlightResultsDialog(
    origin: AirportMeta,
    destination: AirportMeta,
    departureDate: LocalDate,
    returnDate: LocalDate?,
    tripType: FlightTripType,
    passengers: Int,
    cabinClass: FlightCabinClass,
    initialQuote: LiveRouteQuote? = null,
    onQuoteUpdated: (LiveRouteQuote) -> Unit = {},
    onChangeDestination: (AirportMeta) -> Unit = {},
    onDismiss: () -> Unit,
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH) }
    val effectiveReturnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate else null

    val distanceKm = remember(origin.iata, destination.iata) {
        LiveFlightRadarService.haversineKm(origin.lat, origin.lon, destination.lat, destination.lon).roundToInt()
            .coerceAtLeast(180)
    }
    val isDomestic = remember(origin.country, destination.country) {
        origin.country.equals(destination.country, ignoreCase = true)
    }
    val sameCityAlternatives = remember(destination.iata, destination.city, origin.iata) {
        LiveFlightRadarService.knownAirports.filter {
            it.city.equals(destination.city, ignoreCase = true) &&
                !it.iata.equals(destination.iata, ignoreCase = true) &&
                !it.iata.equals(origin.iata, ignoreCase = true)
        }
    }

    var refreshNonce by remember { mutableIntStateOf(0) }
    var webRefreshNonce by remember { mutableIntStateOf(0) }
    var isRefreshing by remember { mutableStateOf(false) }
    var quote by remember(
        origin.iata,
        destination.iata,
        departureDate,
        effectiveReturnDate,
        tripType,
        passengers,
        cabinClass
    ) {
        val matchingInitial = initialQuote?.takeIf {
            it.originIata == origin.iata &&
                it.destIata == destination.iata &&
                it.departureDate == departureDate &&
                it.returnDate == effectiveReturnDate &&
                it.tripType == tripType.toServiceType() &&
                it.passengers == passengers &&
                it.cabin == cabinClass.toServiceCabin()
        }
        mutableStateOf<LiveRouteQuote?>(matchingInitial)
    }

    LaunchedEffect(
        origin.iata,
        destination.iata,
        departureDate,
        effectiveReturnDate,
        tripType,
        passengers,
        cabinClass,
        refreshNonce
    ) {
        val alreadyLiveMatches = refreshNonce == 0 &&
            quote?.dataSource == FareDataSource.LIVE_GOOGLE_FLIGHTS &&
            quote?.originIata == origin.iata &&
            quote?.destIata == destination.iata &&
            quote?.departureDate == departureDate &&
            quote?.returnDate == effectiveReturnDate &&
            quote?.passengers == passengers &&
            quote?.cabin == cabinClass.toServiceCabin()

        if (!alreadyLiveMatches) {
            isRefreshing = true
            try {
                val updated = LiveGoogleFlightsService.fetchRouteQuote(
                    origin = origin,
                    dest = destination,
                    departureDate = departureDate,
                    returnDate = effectiveReturnDate,
                    tripType = tripType.toServiceType(),
                    passengers = passengers,
                    cabin = cabinClass.toServiceCabin(),
                    forceRefresh = refreshNonce > 0
                )
                quote = updated
                onQuoteUpdated(updated)
            } finally {
                isRefreshing = false
            }
        }
    }

    val defaultCurrency = remember(origin.country) {
        LiveGoogleFlightsService.currencyForCountry(origin.country)
    }
    val currencyMeta = remember(quote?.currencySymbol, quote?.usdToLocalRate, defaultCurrency) {
        FlightCurrencyInfo(
            symbol = quote?.currencySymbol ?: defaultCurrency.symbol,
            ratePerUsd = quote?.usdToLocalRate ?: defaultCurrency.fallbackRatePerUsd
        )
    }

    val isLiveGoogleData = quote?.dataSource == FareDataSource.LIVE_GOOGLE_FLIGHTS
    val itineraries = remember(quote) {
        val activeQuote = quote
        if (activeQuote == null || activeQuote.dataSource != FareDataSource.LIVE_GOOGLE_FLIGHTS) {
            emptyList()
        } else {
            activeQuote.offers.map { offer ->
                InAppFlightItinerary(
                    id = offer.id,
                    airline = offer.airline,
                    airlineSummary = offer.airlineSummary,
                    carrierCode = offer.carrierCode,
                    badgeBg = Color(offer.badgeBgArgb),
                    badgeText = Color(offer.badgeTextArgb),
                    departTime = offer.departTime,
                    arriveTime = offer.arriveTime,
                    originIata = offer.originIata,
                    destIata = offer.destIata,
                    isNonstop = offer.isNonstop,
                    stopSummary = offer.stopSummary,
                    durationMinutes = offer.durationMinutes,
                    durationLabel = offer.durationLabel,
                    emissionsDeltaPct = offer.emissionsDeltaPct,
                    priceLocal = offer.priceLocal,
                    currencySymbol = offer.currencySymbol,
                    tripLabel = offer.tripLabel,
                    ecoTreesAbsorbed = offer.ecoTreesAbsorbed,
                    transitHubIata = offer.transitHubIata,
                    transitLayoverText = offer.transitLayoverText,
                    legs = offer.legs.map { leg ->
                        FlightLegSummary(
                            flightNumber = leg.flightNumber,
                            airline = leg.airline,
                            fromIata = leg.fromIata,
                            toIata = leg.toIata,
                            departTime = leg.departTime,
                            arriveTime = leg.arriveTime,
                            durationText = leg.durationText,
                            aircraft = leg.aircraft
                        )
                    }
                )
            }
        }
    }

    val lowestPrice = if (isLiveGoogleData) (quote?.lowestPriceLocal ?: 0) else 0
    val highestPrice = remember(itineraries, lowestPrice) { itineraries.maxOfOrNull { it.priceLocal } ?: lowestPrice }
    val typicalFloor = if (isLiveGoogleData) (quote?.typicalLowLocal ?: 0) else 0
    val typicalCeil = if (isLiveGoogleData) (quote?.typicalHighLocal ?: 0) else 0
    val priceTier = quote?.priceTier ?: "unavailable"

    var sortModeName by rememberSaveable { mutableStateOf(ResultsSortMode.TOP.name) }
    var stopFilterName by rememberSaveable { mutableStateOf(ResultsStopFilter.ALL.name) }
    val sortMode = runCatching { ResultsSortMode.valueOf(sortModeName) }.getOrDefault(ResultsSortMode.TOP)
    val stopFilter = runCatching { ResultsStopFilter.valueOf(stopFilterName) }.getOrDefault(ResultsStopFilter.ALL)
    var expandedFlightId by rememberSaveable { mutableStateOf<String?>(null) }
    var showPriceBreakdown by rememberSaveable { mutableStateOf(false) }
    var selectedSectionTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Flights, 1 = Prices & Stops

    val visibleFlights = remember(itineraries, sortMode, stopFilter) {
        val base = when (stopFilter) {
            ResultsStopFilter.ALL -> itineraries
            ResultsStopFilter.NONSTOP -> itineraries.filter { it.isNonstop }
            ResultsStopFilter.ONE_STOP -> itineraries.filter { !it.isNonstop }
            ResultsStopFilter.LOW_EMISSIONS -> itineraries.filter { it.emissionsDeltaPct <= 0 }
        }
        when (sortMode) {
            ResultsSortMode.TOP -> base
            ResultsSortMode.CHEAPEST -> base.sortedBy { it.priceLocal }
            ResultsSortMode.FASTEST -> base.sortedBy { it.durationMinutes }
        }
    }

    AnimatedRightPopupDialog(
        onDismiss = onDismiss,
        fullScreen = true
    ) { requestDismiss ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f))
                .statusBarsPadding()
        ) {
            val isLandscape = maxWidth > maxHeight
            val containerMaxWidth = if (isLandscape) 920.dp else 620.dp

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = containerMaxWidth)
                        .fillMaxSize()
                        .testTag("in_app_flight_results_window")
                ) {
                    // Top header bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        requestDismiss()
                                    }
                                    .testTag("flight_results_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Flight Search",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${origin.city} (${origin.iata}) → ${destination.city} (${destination.iata})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val dateSpan = if (tripType == FlightTripType.ROUND_TRIP && returnDate != null) {
                                    "${departureDate.format(shortDateFmt)} – ${returnDate.format(shortDateFmt)}"
                                } else {
                                    departureDate.format(shortDateFmt)
                                }
                                Text(
                                    text = "$dateSpan · $passengers ${if (passengers == 1) "Adult" else "Adults"} · ${cabinClass.label} · ~$distanceKm km",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                refreshNonce++
                                webRefreshNonce++
                            },
                            enabled = !isRefreshing,
                            modifier = Modifier.testTag("flight_results_refresh_button")
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh Google Flights fares",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Top Google-style underline tabs (Google Flights | Route & Transit Guide)
                    val firstTabLabel = if (isLiveGoogleData && itineraries.isNotEmpty()) {
                        "Flights (${visibleFlights.size})"
                    } else {
                        "Google Flights (Live)"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        listOf(firstTabLabel, "Route & Transit Guide").forEachIndexed { idx, label ->
                            val selected = selectedSectionTab == idx
                            Column(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSectionTab = idx
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (selected) 88.dp else 0.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                )
                            }
                        }
                    }
                    if (isRefreshing && isLiveGoogleData) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    }

                    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
                    val liveServiceUrl = remember(
                        quote?.googleFlightsUrl,
                        origin.iata,
                        destination.iata,
                        departureDate,
                        effectiveReturnDate,
                        tripType,
                        passengers,
                        cabinClass
                    ) {
                        quote?.googleFlightsUrl ?: LiveGoogleFlightsService.buildGoogleFlightsSearchUrl(
                            origin = origin,
                            dest = destination,
                            departureDate = departureDate,
                            returnDate = effectiveReturnDate,
                            tripType = tripType.toServiceType(),
                            passengers = passengers,
                            cabin = cabinClass.toServiceCabin(),
                            currencyCode = defaultCurrency.code
                        )
                    }

                    if (selectedSectionTab == 0 && (!isLiveGoogleData || itineraries.isEmpty())) {
                        LiveGoogleFlightsWebContainer(
                            targetUrl = liveServiceUrl,
                            distanceKm = distanceKm,
                            currencyCode = quote?.currencyCode ?: defaultCurrency.code,
                            isDomestic = isDomestic,
                            isLight = isLightTheme,
                            sameCityAlt = sameCityAlternatives.firstOrNull(),
                            refreshTrigger = webRefreshNonce,
                            onChangeDestination = { alt ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChangeDestination(alt)
                            },
                            onOpenExternal = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                openExternalGoogleFlights(
                                    context = context,
                                    origin = origin,
                                    destination = destination,
                                    departureDate = departureDate.format(isoFmt),
                                    returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate?.format(isoFmt) else null,
                                    tripType = tripType,
                                    passengers = passengers,
                                    cabinClass = cabinClass
                                )
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedSectionTab == 1) {
                            item(key = "route_transit_guide") {
                                val distMiles = (distanceKm * 0.621371).roundToInt()
                                val originZone = remember(origin.iata) {
                                    LocationTimeZoneResolver.fromCoordinates(origin.lat, origin.lon, origin.city)
                                }
                                val destZone = remember(destination.iata) {
                                    LocationTimeZoneResolver.fromCoordinates(destination.lat, destination.lon, destination.city)
                                }
                                val timeDiffText = remember(originZone.zoneId, destZone.zoneId) {
                                    val now = Instant.now()
                                    val oOff = originZone.zoneId.rules.getOffset(now).totalSeconds
                                    val dOff = destZone.zoneId.rules.getOffset(now).totalSeconds
                                    val diffMins = (dOff - oOff) / 60
                                    val sign = if (diffMins >= 0) "+" else "-"
                                    val absM = abs(diffMins)
                                    val h = absM / 60
                                    val m = absM % 60
                                    if (m == 0) "$sign${h}h vs ${origin.iata}" else "$sign${h}h ${m}m vs ${origin.iata}"
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isDomestic) "Domestic Corridor Overview" else "International Corridor Facts",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${origin.name} (${origin.state.ifBlank { origin.country }}) → ${destination.name} (${destination.state.ifBlank { destination.country }})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Great-circle distance: ~$distanceKm km (~$distMiles mi) · Time zone: $timeDiffText",
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val transitStops = itineraries.mapNotNull { it.transitHubIata }.distinct()
                                        if (transitStops.isNotEmpty()) {
                                            Text(
                                                text = "Live Google Flights transit hubs: ${transitStops.joinToString(" · ")}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (isLiveGoogleData && lowestPrice > 0) {
                                            Text(
                                                text = "Verified range: ${formatMoney(lowestPrice, currencyMeta.symbol)} – ${formatMoney(highestPrice, currencyMeta.symbol)} (${tripType.label.lowercase()})",
                                                style = MaterialTheme.typography.bodySmall.tabular(),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        } else {
                                            Text(
                                                text = "Live Google Flights itinerary index loads in the Google Flights tab, or open directly in browser below.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selectedSectionTab = 0
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                ) {
                                                    Text(
                                                        text = "View Google Flights",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        openExternalGoogleFlights(
                                                            context = context,
                                                            origin = origin,
                                                            destination = destination,
                                                            departureDate = departureDate.format(isoFmt),
                                                            returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate?.format(isoFmt) else null,
                                                            tripType = tripType,
                                                            passengers = passengers,
                                                            cabinClass = cabinClass
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                ) {
                                                    Text(
                                                        text = "Open Link",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        maxLines = 1
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                        DestinationBranchConnectorCard(
                                            queryNodeLabel = "Trip Tools: ${destination.city}, ${destination.country}",
                                            countryName = destination.country,
                                            cityName = destination.city,
                                            onConvertCurrency = {
                                                requestDismiss()
                                                onBranchToConvert(it)
                                            },
                                            onTranslateLocally = {
                                                requestDismiss()
                                                onBranchToTranslate(it)
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            // 1. Live Google Flights Price Card
                            item(key = "price_advisory_card") {
                                val activeQuote = quote!!
                                val hasTypicalRange = typicalFloor > 0 && typicalCeil > typicalFloor
                                val tierColor = when (priceTier) {
                                    "low" -> Color(0xFF34C759)
                                    "typical" -> Color(0xFFFACC15)
                                    "high" -> Color(0xFFFF7A59)
                                    else -> Color(0xFF34C759)
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.80f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showPriceBreakdown = !showPriceBreakdown
                                        }
                                        .testTag("flight_price_advisory_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = when {
                                                        !hasTypicalRange -> "Lowest verified fare from ${formatMoney(lowestPrice, currencyMeta.symbol)}"
                                                        priceTier == "low" -> "Prices are unlikely to drop below ${formatMoney(lowestPrice, currencyMeta.symbol)}"
                                                        priceTier == "typical" -> "Typical fares hover between ${formatMoney(typicalFloor, currencyMeta.symbol)}–${formatMoney(typicalCeil, currencyMeta.symbol)}"
                                                        else -> "Fares from ${formatMoney(lowestPrice, currencyMeta.symbol)} (above typical ${formatMoney(typicalFloor, currencyMeta.symbol)}–${formatMoney(typicalCeil, currencyMeta.symbol)})"
                                                    },
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Icon(
                                                imageVector = if (showPriceBreakdown) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = "Toggle price insight",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (hasTypicalRange) {
                                                    PriceStatusGauge(
                                                        tier = priceTier,
                                                        dotColor = tierColor,
                                                        modifier = Modifier.size(width = 30.dp, height = 10.dp)
                                                    )
                                                    Text(
                                                        text = "Prices are currently $priceTier",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                } else {
                                                    Text(
                                                        text = "Live Google Flights itinerary index",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF34C759).copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "Online · Google Live · ${activeQuote.fetchedClockText}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = Color(0xFF22C55E),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        if (activeQuote.verificationSummary.isNotBlank()) {
                                            Text(
                                                text = activeQuote.verificationSummary,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        AnimatedVisibility(visible = showPriceBreakdown) {
                                            val breakdownText = if (hasTypicalRange) {
                                                "Google Flights reports typical ${if (isDomestic) "domestic" else "international"} fares for ${origin.iata}–${destination.iata} between ${formatMoney(typicalFloor, currencyMeta.symbol)} and ${formatMoney(typicalCeil, currencyMeta.symbol)} (${activeQuote.currencyCode})."
                                            } else {
                                                "Verified live online via Google Flights HTML for ${origin.iata}–${destination.iata} in ${activeQuote.currencyCode}. Open Google Flights below to view full carrier fare rules and baggage."
                                            }
                                            Text(
                                                text = breakdownText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Filter chips (All / Nonstop / 1 Stop Transit / Low CO2e)
                            item(key = "stop_filter_row") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ResultsStopFilter.entries.forEach { filter ->
                                        val selected = stopFilter == filter
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .border(
                                                    1.dp,
                                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                    RoundedCornerShape(50)
                                                )
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    stopFilterName = filter.name
                                                }
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = filter.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Top departing flights header + sort control
                            item(key = "top_departing_header") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Top departing flights",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Ranked based on price and convenience",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                sortModeName = when (sortMode) {
                                                    ResultsSortMode.TOP -> ResultsSortMode.CHEAPEST.name
                                                    ResultsSortMode.CHEAPEST -> ResultsSortMode.FASTEST.name
                                                    ResultsSortMode.FASTEST -> ResultsSortMode.TOP.name
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = sortMode.label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.SwapVert,
                                                contentDescription = "Change flight ranking",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Ranked Flight Cards (Nonstop + 1-stop Transit)
                            if (visibleFlights.isEmpty()) {
                                item(key = "no_matching_filter") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "No flights match this filter",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            OutlinedButton(onClick = { stopFilterName = ResultsStopFilter.ALL.name }) {
                                                Text("Show All Departing Flights")
                                            }
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(visibleFlights, key = { _, it -> it.id }) { index, flight ->
                                    val isExpanded = expandedFlightId == flight.id
                                    InAppFlightOptionCard(
                                        flight = flight,
                                        isBestEcoRow = index == 0 && flight.ecoTreesAbsorbed != null,
                                        isExpanded = isExpanded,
                                        onToggleExpand = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            expandedFlightId = if (isExpanded) null else flight.id
                                        },
                                        onOpenGoogleExternal = {
                                            openExternalGoogleFlights(
                                                context = context,
                                                origin = origin,
                                                destination = destination,
                                                departureDate = departureDate.format(isoFmt),
                                                returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate?.format(isoFmt) else null,
                                                tripType = tripType,
                                                passengers = passengers,
                                                cabinClass = cabinClass
                                            )
                                        }
                                    )
                                }
                            }

                            if (sameCityAlternatives.isNotEmpty()) {
                                item(key = "same_city_airport_switcher") {
                                    val alt = sameCityAlternatives.first()
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                                RoundedCornerShape(16.dp)
                                            )
                                            .testTag("flight_results_alt_airport_card")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Looking for more ${destination.city} airlines?",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Check ${alt.name} (${alt.iata}) for additional carriers serving ${destination.city}.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onChangeDestination(alt)
                                                },
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("flight_results_switch_alt_airport")
                                            ) {
                                                Text(
                                                    text = "Check ${alt.iata}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Optional Live Web Check footer button
                            item(key = "external_fare_footer") {
                                OutlinedButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        openExternalGoogleFlights(
                                            context = context,
                                            origin = origin,
                                            destination = destination,
                                            departureDate = departureDate.format(isoFmt),
                                            returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate?.format(isoFmt) else null,
                                            tripType = tripType,
                                            passengers = passengers,
                                            cabinClass = cabinClass
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Open Google Flights Service")
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveGoogleFlightsWebContainer(
    targetUrl: String,
    distanceKm: Int,
    currencyCode: String,
    isDomestic: Boolean,
    isLight: Boolean,
    sameCityAlt: AirportMeta?,
    refreshTrigger: Int,
    onChangeDestination: (AirportMeta) -> Unit,
    onOpenExternal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val distMiles = remember(distanceKm) { (distanceKm * 0.621371).roundToInt() }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loadProgress by remember { mutableIntStateOf(10) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    LaunchedEffect(targetUrl, refreshTrigger) {
        loadError = null
        isLoading = true
        loadProgress = 12
        webViewRef?.let { view ->
            if (refreshTrigger > 0 && view.url == targetUrl) {
                view.reload()
            } else if (view.url != targetUrl) {
                view.loadUrl(targetUrl)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.stopLoading()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Verified Route Header + Service Link
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
            modifier = Modifier
                .fillMaxWidth()
                .border(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .testTag("flight_live_webview_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canGoBack) {
                    IconButton(
                        onClick = { webViewRef?.goBack() },
                        modifier = Modifier.testTag("flight_webview_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back inside Google Flights",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (loadError == null) Color(0xFF34C759) else Color(0xFFFF7A59))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (isLoading) "Loading Google Flights…" else "Google Flights · Live In-App",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "~$distanceKm km (~$distMiles mi) · ${if (isDomestic) "Domestic" else "International"} · $currencyCode",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenExternal,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("flight_open_external_google_button")
                ) {
                    Text(
                        text = "Open Link",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open Google Flights in external browser",
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (sameCityAlt != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .testTag("flight_results_alt_airport_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Alt airport: ${sameCityAlt.name} (${sameCityAlt.iata})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { onChangeDestination(sameCityAlt) },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("flight_results_switch_alt_airport")
                    ) {
                        Text(
                            text = "Switch ${sameCityAlt.iata}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Embedded Interactive Google Flights WebView
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                        cm.setCookie(
                            "https://www.google.com",
                            "CONSENT=YES+cb.20260101-00-p0.en+FX+001; Domain=.google.com; Path=/"
                        )
                        cm.setCookie(
                            "https://www.google.com",
                            "SOCS=CAESHAgBEhJnd3NfMjAyNDEwMTAtMF9SQzIaAmVuIAEaBgiA_LyaBg; Domain=.google.com; Path=/"
                        )
                        cm.flush()

                        setBackgroundColor(
                            if (isLight) android.graphics.Color.WHITE
                            else android.graphics.Color.parseColor("#0B111E")
                        )
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            @Suppress("DEPRECATION")
                            databaseEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            userAgentString =
                                "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                isAlgorithmicDarkeningAllowed = !isLight
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                                if (newProgress >= 92) {
                                    isLoading = false
                                }
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return false
                                val scheme = uri.scheme?.lowercase(Locale.ROOT).orEmpty()
                                if (scheme == "http" || scheme == "https") {
                                    return false
                                }
                                runCatching {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }
                                return true
                            }

                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: android.graphics.Bitmap?
                            ) {
                                isLoading = true
                                loadError = null
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    loadError = error?.description?.toString()?.takeIf { it.isNotBlank() }
                                        ?: "Unable to reach Google Flights right now."
                                }
                            }
                        }

                        webViewRef = this
                        loadUrl(targetUrl)
                    }
                },
                update = { view ->
                    webViewRef = view
                    canGoBack = view.canGoBack()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("flight_live_google_webview")
            )

            if (isLoading && loadError == null) {
                LinearProgressIndicator(
                    progress = { (loadProgress / 100f).coerceIn(0.08f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter)
                )
            }

            if (loadError != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(18.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Could not load Google Flights in-app",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = loadError ?: "Check your internet connection and retry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    loadError = null
                                    isLoading = true
                                    webViewRef?.loadUrl(targetUrl)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Retry")
                            }
                            Button(
                                onClick = onOpenExternal,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Open Link")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceStatusGauge(
    tier: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val barH = 3.5.dp.toPx()
        drawLine(
            color = Color(0xFF34C759).copy(alpha = 0.7f),
            start = Offset(0f, midY),
            end = Offset(size.width * 0.34f, midY),
            strokeWidth = barH,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFFACC15).copy(alpha = 0.75f),
            start = Offset(size.width * 0.36f, midY),
            end = Offset(size.width * 0.68f, midY),
            strokeWidth = barH
        )
        drawLine(
            color = Color(0xFFFF7A59).copy(alpha = 0.75f),
            start = Offset(size.width * 0.70f, midY),
            end = Offset(size.width, midY),
            strokeWidth = barH,
            cap = StrokeCap.Round
        )
        val dotX = when (tier) {
            "low" -> size.width * 0.18f
            "typical" -> size.width * 0.52f
            else -> size.width * 0.84f
        }
        drawCircle(color = dotColor, radius = 4.2.dp.toPx(), center = Offset(dotX, midY))
    }
}

@Composable
private fun InAppFlightOptionCard(
    flight: InAppFlightItinerary,
    isBestEcoRow: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenGoogleExternal: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val greenAccent = Color(0xFF34C759)
    val greenSurface = Color(0xFF2E5C3A)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("in_app_flight_card_${flight.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Times + Price row (matches screenshot layout)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = flight.departTime,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = flight.arriveTime,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (flight.transitHubIata != null) {
                            "${flight.originIata} → ${flight.transitHubIata} → ${flight.destIata}"
                        } else {
                            "${flight.originIata}                    ${flight.destIata}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatMoney(flight.priceLocal, flight.currencySymbol),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                        color = if (flight.emissionsDeltaPct < 0) greenAccent else primary
                    )
                    Text(
                        text = flight.tripLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Carrier Badge + Nonstop / 1 Stop Transit + CO2e Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = flight.badgeBg,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = flight.carrierCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = flight.badgeText
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${flight.stopSummary} · ${flight.durationLabel}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!flight.isNonstop && flight.transitLayoverText != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = flight.transitLayoverText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = flight.airlineSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        val isLowEm = flight.emissionsDeltaPct < 0
                        if (flight.emissionsDeltaPct != 0) {
                            val emText = if (isLowEm) "${flight.emissionsDeltaPct}% emissions" else "+${flight.emissionsDeltaPct}% emissions"
                            if (isLowEm) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = greenAccent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = emText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp),
                                        color = Color(0xFF7BE495),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "· $emText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Expanded Leg & Transit Layover Timeline
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    flight.legs.forEachIndexed { idx, leg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flight,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        text = "${leg.fromIata} ${leg.departTime} → ${leg.toIata} ${leg.arriveTime}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold).tabular(),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${leg.airline} ${leg.flightNumber} · ${leg.aircraft} · ${leg.durationText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (idx == 0 && flight.legs.size > 1 && flight.transitLayoverText != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ConnectingAirports,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Transit Connection · ${flight.transitLayoverText} · Bag transfer included",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onOpenGoogleExternal,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Book / Live Web Fare", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Green Eco Banner footer matching Google Flights screenshot
        if (isBestEcoRow && flight.ecoTreesAbsorbed != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(greenSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = Color(0xFFA7F3D0),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Avoids as much CO2e as ${flight.ecoTreesAbsorbed} trees absorb in a day",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFFECFDF5),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFFA7F3D0),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

internal data class FlightCurrencyInfo(
    val symbol: String,
    val ratePerUsd: Double
)

private fun formatMoney(amount: Int, symbol: String): String {
    val formatted = java.text.NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "$symbol$formatted"
}

private fun openExternalGoogleFlights(
    context: Context,
    origin: AirportMeta,
    destination: AirportMeta,
    departureDate: String,
    returnDate: String?,
    tripType: FlightTripType,
    passengers: Int,
    cabinClass: FlightCabinClass
) {
    val currency = LiveGoogleFlightsService.currencyForCountry(origin.country)
    val depLocal = runCatching { LocalDate.parse(departureDate) }.getOrDefault(LocalDate.now().plusDays(1))
    val retLocal = returnDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val url = LiveGoogleFlightsService.buildGoogleFlightsSearchUrl(
        origin = origin,
        dest = destination,
        departureDate = depLocal,
        returnDate = if (tripType == FlightTripType.ROUND_TRIP) retLocal else null,
        tripType = tripType.toServiceType(),
        passengers = passengers,
        cabin = cabinClass.toServiceCabin(),
        currencyCode = currency.code
    )
    launchExternalUrlInTask(context, url)
}
