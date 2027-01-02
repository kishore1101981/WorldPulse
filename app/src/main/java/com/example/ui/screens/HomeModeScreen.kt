package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppMode
import com.example.data.model.CurrencyMeta
import com.example.data.model.LanguageCatalog
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot
import com.example.data.model.WorldTimeDirectory
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.data.remote.LiveRadarSession
import com.example.data.remote.WorldPulseSeverity
import com.example.data.remote.WorldPulseWeatherService
import com.example.data.remote.WorldPulseWeatherState
import com.example.ui.components.FlightHudTone
import com.example.ui.components.FlightProgressHudCard
import com.example.ui.components.WorldPulseDetailDialog
import com.example.ui.components.WorldPulseStrip
import com.example.ui.theme.tabular
import com.example.util.LocationTimeZoneResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.components.DistortionWaveIconButton

private data class HomeQuickJump(
    val label: String,
    val detail: String,
    val targetMode: AppMode,
    val action: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeModeScreen(
    homeCurrency: String,
    foreignCurrency: String,
    unitExchangeRate: Double,
    rateSnapshot: RateSnapshot,
    isSyncingRates: Boolean,
    sourceLang: String,
    targetLang: String,
    onSelectMode: (AppMode) -> Unit,
    onSwapCurrencies: () -> Unit,
    onRefreshRates: () -> Unit,
    onOpenCurrency: (String) -> Unit,
    onOpenTranslate: (String) -> Unit,
    onOpenFlightSearchWithQuery: (originIata: String?, destIata: String?) -> Unit,
    hiddenSections: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val radarSnap by LiveRadarSession.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val isLight = scheme.background.luminance() > 0.5f

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val hudCyan = if (isLight) scheme.primary else Color(0xFF5B9BFF)
    val hudGold = if (isLight) scheme.secondary else Color(0xFFFB923C)
    val cardBg = if (isLight) {
        scheme.surface.copy(alpha = 0.86f)
    } else {
        Color(0xFF141A28).copy(alpha = 0.78f)
    }
    val cardBorder = if (isLight) {
        scheme.outlineVariant.copy(alpha = 0.65f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }

    val quickJumps = remember(searchQuery, radarSnap.nearestAirport.iata, hiddenSections) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            val hits = mutableListOf<HomeQuickJump>()
            val matchedAirports = LiveFlightRadarService.knownAirports.filter {
                it.iata.contains(q, ignoreCase = true) ||
                    it.city.contains(q, ignoreCase = true) ||
                    it.country.contains(q, ignoreCase = true) ||
                    it.name.contains(q, ignoreCase = true)
            }.take(2)
            matchedAirports.forEach { ap ->
                hits += HomeQuickJump(
                    label = "Flights → ${ap.iata}",
                    detail = "${ap.city}, ${ap.country}",
                    targetMode = AppMode.FLIGHTS,
                    action = {
                        onOpenFlightSearchWithQuery(radarSnap.nearestAirport.iata, ap.iata)
                    }
                )
            }

            val matchedCurrencies = CurrencyMeta.supported.filter {
                it.code.contains(q, ignoreCase = true) ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.country.contains(q, ignoreCase = true)
            }.take(2)
            matchedCurrencies.forEach { cur ->
                hits += HomeQuickJump(
                    label = "Convert ${cur.code}",
                    detail = cur.name,
                    targetMode = AppMode.CONVERT,
                    action = { onOpenCurrency(cur.code) }
                )
            }

            val matchedCity = WorldTimeDirectory.allCitySeeds.firstOrNull {
                it.city.contains(q, ignoreCase = true) || it.country.contains(q, ignoreCase = true)
            }
            if (matchedCity != null) {
                hits += HomeQuickJump(
                    label = "Time · ${matchedCity.city}",
                    detail = matchedCity.country,
                    targetMode = AppMode.TIME,
                    action = { onSelectMode(AppMode.TIME) }
                )
            }

            val matchedLang = LanguageCatalog.all.firstOrNull {
                it.label.contains(q, ignoreCase = true) ||
                    it.shortCode.equals(q, ignoreCase = true) ||
                    it.searchAliases.contains(q, ignoreCase = true)
            }
            if (matchedLang != null) {
                hits += HomeQuickJump(
                    label = "Translate ${matchedLang.label}",
                    detail = matchedLang.nativeName,
                    targetMode = AppMode.TRANSLATE,
                    action = { onOpenTranslate(matchedLang.code) }
                )
            }

            if (q.contains("compass", ignoreCase = true) ||
                q.contains("north", ignoreCase = true) ||
                q.contains("bearing", ignoreCase = true) ||
                q.contains("heading", ignoreCase = true)
            ) {
                hits += HomeQuickJump(
                    label = "Live Compass",
                    detail = "Precision sensor heading & level",
                    targetMode = AppMode.COMPASS,
                    action = { onSelectMode(AppMode.COMPASS) }
                )
            }

            if (hits.isEmpty()) {
                hits += HomeQuickJump(
                    label = "Search Flights for \"$q\"",
                    detail = "Open live flights & radar",
                    targetMode = AppMode.FLIGHTS,
                    action = { onSelectMode(AppMode.FLIGHTS) }
                )
            }
            hits.filter { it.targetMode == AppMode.HOME || it.targetMode.name !in hiddenSections }
        }
    }

    val motionTransition = rememberInfiniteTransition(label = "orbit_hud_home_motion")
    val flightArcProgress by motionTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_flight_arc_progress"
    )
    val beaconPulse by motionTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_beacon_pulse"
    )

    val airborneCount = remember(radarSnap.flights) {
        radarSnap.flights.count { it.status == LiveFlightStatus.IN_AIR }
    }
    val featuredFlight = remember(radarSnap.flights, radarSnap.featuredCallsign) {
        radarSnap.flights.firstOrNull { it.callsign == radarSnap.featuredCallsign }
            ?: radarSnap.flights.firstOrNull()
    }
    val activeOriginIata = featuredFlight?.route?.originIata?.takeIf { it.isNotBlank() }
        ?: radarSnap.searchOriginIata
    val activeDestIata = featuredFlight?.route?.destinationIata?.takeIf { it.isNotBlank() }
        ?: radarSnap.searchDestIata
    val activeOriginAirport = remember(activeOriginIata) {
        LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(activeOriginIata, true) }
    }
    val activeDestAirport = remember(activeDestIata) {
        LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(activeDestIata, true) }
    }
    val activeDestCity = featuredFlight?.route?.destinationCity?.takeIf { it.isNotBlank() }
        ?: activeDestAirport?.city
        ?: activeDestIata

    val coroutineScope = rememberCoroutineScope()
    var worldPulseState by remember { mutableStateOf<WorldPulseWeatherState>(WorldPulseWeatherState.Loading) }
    var showWorldPulseDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(activeDestIata) {
        val cached = WorldPulseWeatherService.cached(activeDestIata)
        if (cached != null) {
            worldPulseState = WorldPulseWeatherState.Live(cached)
        } else {
            worldPulseState = WorldPulseWeatherState.Loading
        }
        worldPulseState = WorldPulseWeatherService.fetchDestinationWeather(
            iata = activeDestIata,
            fallbackLat = featuredFlight?.route?.destinationLat ?: activeDestAirport?.lat,
            fallbackLon = featuredFlight?.route?.destinationLon ?: activeDestAirport?.lon,
            fallbackCity = activeDestCity,
            fallbackCountry = featuredFlight?.route?.destinationCountry ?: activeDestAirport?.country
        )
    }

    val srcLangMeta = remember(sourceLang) { LanguageOption.byCode(sourceLang) }
    val dstLangMeta = remember(targetLang) { LanguageOption.byCode(targetLang) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_mode_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // 1. Unified Cockpit Search Bar + Quick Filters Shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search flights, currencies, cities, languages",
                            tint = hudCyan,
                            modifier = Modifier.size(19.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search airport, city, FX or language…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = scheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(hudCyan),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        quickJumps.firstOrNull()?.action?.invoke()
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_search_field")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            DistortionWaveIconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button) { onSelectMode(AppMode.SETTINGS) }
                        .testTag("home_quick_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Open Settings & Themes",
                            tint = hudCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Hero Flight Radar HUD Card (natural compact height, zero scroll)
            if (AppMode.FLIGHTS.name !in hiddenSections) {
                val activeRoute = featuredFlight?.route
                val hasLiveRoute = featuredFlight != null && activeRoute != null
                val heroOriginIata = if (hasLiveRoute) {
                    activeRoute!!.originIata.ifBlank { radarSnap.nearestAirport.iata }
                } else {
                    radarSnap.nearestAirport.iata
                }
                val heroOriginCity = if (hasLiveRoute) {
                    activeRoute!!.originCity.ifBlank { activeOriginAirport?.city ?: radarSnap.nearestAirport.city }
                } else {
                    radarSnap.nearestAirport.city
                }
                val heroDestIata = when {
                    hasLiveRoute -> activeRoute!!.destinationIata.ifBlank { "—" }
                    featuredFlight != null -> featuredFlight.iataCode.ifBlank { featuredFlight.callsign }
                    else -> "RADAR"
                }
                val heroDestCity = when {
                    hasLiveRoute -> activeRoute!!.destinationCity.ifBlank { activeDestCity }
                    featuredFlight != null -> featuredFlight.airline
                    radarSnap.isLoading -> "Scanning sky…"
                    else -> "Tap to track"
                }

                val originLat = activeRoute?.originLat ?: activeOriginAirport?.lat ?: radarSnap.nearestAirport.lat
                val originLon = activeRoute?.originLon ?: activeOriginAirport?.lon ?: radarSnap.nearestAirport.lon
                val destLat = activeRoute?.destinationLat ?: activeDestAirport?.lat ?: radarSnap.nearestAirport.lat
                val destLon = activeRoute?.destinationLon ?: activeDestAirport?.lon ?: radarSnap.nearestAirport.lon
                val originZone = remember(originLat, originLon, heroOriginCity) {
                    LocationTimeZoneResolver.fromCoordinates(originLat, originLon, heroOriginCity).zoneId
                }
                val destZone = remember(destLat, destLon, heroDestCity) {
                    LocationTimeZoneResolver.fromCoordinates(destLat, destLon, heroDestCity).zoneId
                }
                val dtFmt = remember { DateTimeFormatter.ofPattern("EEE, h:mm a", Locale.US) }
                val etaFmt = remember { DateTimeFormatter.ofPattern("h:mm a", Locale.US) }
                val instant = remember(currentMillis) { Instant.ofEpochMilli(currentMillis) }
                val originDt = remember(instant, originZone) { instant.atZone(originZone).format(dtFmt).uppercase(Locale.US) }
                val destDt = remember(instant, destZone) { instant.atZone(destZone).format(dtFmt).uppercase(Locale.US) }

                val progress = if (hasLiveRoute) featuredFlight?.routeProgress() else null
                val progressFraction = when {
                    hasLiveRoute && progress != null -> progress.fraction.coerceIn(0.08f, 0.96f)
                    hasLiveRoute && featuredFlight?.status == LiveFlightStatus.ARRIVED -> 0.96f
                    hasLiveRoute && featuredFlight?.status == LiveFlightStatus.IN_AIR -> 0.50f
                    else -> 0.08f
                }

                val scheduleTimes = remember(featuredFlight?.hex, featuredFlight?.route, currentMillis / 60_000L, radarSnap.distanceUnit) {
                    if (hasLiveRoute) {
                        featuredFlight?.computeScheduleTimes(
                            nowMillis = currentMillis,
                            fallbackAirport = radarSnap.nearestAirport,
                            distanceUnit = radarSnap.distanceUnit
                        )
                    } else null
                }

                val etaDisplay = when {
                    hasLiveRoute && scheduleTimes != null -> {
                        val compact = scheduleTimes.estimatedArrivalCompact
                            .substringBefore(" (")
                            .trim()
                        if (compact.isNotBlank() && compact != "—") "EST. $compact" else "EST. ${instant.atZone(destZone).format(etaFmt)}"
                    }
                    featuredFlight != null -> featuredFlight.altitudeFeet?.let { if (it > 0) "$it FT" else "GROUND" } ?: "ADS-B"
                    radarSnap.isLoading -> "SCANNING"
                    else -> "${radarSnap.flights.size} LIVE"
                }

                val destSubLabel = when {
                    hasLiveRoute -> "$heroDestCity Time"
                    featuredFlight != null -> "${featuredFlight.distanceKm} km away"
                    else -> "Nearby ADS-B"
                }

                val remainingCompact = remember(hasLiveRoute, scheduleTimes, featuredFlight, radarSnap.flights.size) {
                    if (!hasLiveRoute) {
                        if (featuredFlight != null) {
                            featuredFlight.groundSpeedKmh?.let { "$it KM/H" } ?: "ADS-B"
                        } else if (radarSnap.flights.isNotEmpty()) {
                            "${radarSnap.flights.size} TRACKED"
                        } else {
                            "STANDBY"
                        }
                    } else {
                        val raw = scheduleTimes?.remainingDurationLabel.orEmpty()
                        when {
                            featuredFlight?.status == LiveFlightStatus.ARRIVED -> "ARRIVED"
                            raw.contains("h") -> {
                                val h = raw.substringBefore("h").trim()
                                val m = raw.substringAfter("h").substringBefore("m").trim().padStart(2, '0')
                                "-${h}H ${m}M"
                            }
                            raw.contains("m") -> {
                                val m = raw.substringBefore("m").trim().padStart(2, '0')
                                "-0H ${m}M"
                            }
                            else -> "EST."
                        }
                    }
                }

                val liveWeatherSeverity = (worldPulseState as? WorldPulseWeatherState.Live)?.data?.severity
                val hudTone = when {
                    liveWeatherSeverity == WorldPulseSeverity.ADVISORY || liveWeatherSeverity == WorldPulseSeverity.DISRUPTION -> FlightHudTone.ORANGE
                    featuredFlight?.status == LiveFlightStatus.SCHEDULED -> FlightHudTone.ORANGE
                    else -> FlightHudTone.LIME
                }

                val statusHighlight = when {
                    liveWeatherSeverity == WorldPulseSeverity.DISRUPTION -> "WEATHER DISRUPTION"
                    liveWeatherSeverity == WorldPulseSeverity.ADVISORY -> "WEATHER ADVISORY"
                    hasLiveRoute && featuredFlight?.status == LiveFlightStatus.ARRIVED -> "LANDED · TAXIING"
                    hasLiveRoute && featuredFlight?.status == LiveFlightStatus.SCHEDULED -> "DEPARTING SOON"
                    hasLiveRoute && featuredFlight != null -> "${featuredFlight.callsign} · IN AIR"
                    featuredFlight != null -> "${featuredFlight.callsign} · ROUTE UNLISTED"
                    radarSnap.isLoading -> "SCANNING NEARBY SKIES"
                    radarSnap.flights.isEmpty() -> "TAP TO SCAN RADAR"
                    else -> "TAP TO SELECT FLIGHT"
                }

                FlightProgressHudCard(
                    originIata = heroOriginIata,
                    originCity = heroOriginCity,
                    originDateTime = originDt,
                    destIata = heroDestIata,
                    destCity = heroDestCity,
                    destDateTime = if (hasLiveRoute) destDt else radarSnap.lastUpdatedText,
                    etaLabel = etaDisplay,
                    destTimezoneLabel = destSubLabel,
                    statusHighlightText = statusHighlight,
                    remainingLabel = remainingCompact,
                    progressFraction = progressFraction,
                    tone = hudTone,
                    compact = true,
                    onClick = { onSelectMode(AppMode.FLIGHTS) },
                    modifier = Modifier.testTag("home_route_hero_card")
                )
            }

            // 3. Bento Row 1: Flights Area Telemetry Card + Live Radar Dual-Dial Card
            val showFlightsCard = AppMode.FLIGHTS.name !in hiddenSections
            val showRadarCard = AppMode.LIVE_MAP.name !in hiddenSections
            if (showFlightsCard || showRadarCard) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.06f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showFlightsCard) {
                        FlightsTelemetryBentoCard(
                            flights = radarSnap.flights,
                            airborneCount = airborneCount,
                            nearestIata = radarSnap.nearestAirport.iata,
                            lastUpdated = radarSnap.lastUpdatedText,
                            hudCyan = hudCyan,
                            hudGold = hudGold,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            onClick = { onSelectMode(AppMode.FLIGHTS) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    if (showRadarCard) {
                        LiveRadarDualClockBentoCard(
                            currentMillis = currentMillis,
                            airborneCount = airborneCount,
                            totalCount = radarSnap.flights.size,
                            nearestCity = radarSnap.nearestAirport.city,
                            hudCyan = hudCyan,
                            hudGold = hudGold,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            onClick = { onSelectMode(AppMode.LIVE_MAP) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            // 4. Bento Row 2: World Clocks Waveform Card + Live Currency Chart Card
            val showTimeCard = AppMode.TIME.name !in hiddenSections
            val showCurrencyCard = AppMode.CONVERT.name !in hiddenSections
            if (showTimeCard || showCurrencyCard) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.08f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showTimeCard) {
                        WorldClocksBentoCard(
                            currentMillis = currentMillis,
                            hudCyan = hudCyan,
                            hudGold = hudGold,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            onClick = { onSelectMode(AppMode.TIME) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    if (showCurrencyCard) {
                        CurrencyPulseBentoCard(
                            foreignCurrency = foreignCurrency,
                            homeCurrency = homeCurrency,
                            unitRate = unitExchangeRate,
                            isLive = rateSnapshot.isLive,
                            isSyncing = isSyncingRates,
                            hudCyan = hudCyan,
                            hudGold = hudGold,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            onSwap = onSwapCurrencies,
                            onRefresh = onRefreshRates,
                            onClick = { onSelectMode(AppMode.CONVERT) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            // 5. Bento Row 3: Live Animated Compass + Compact Translator
            val showCompassCard = AppMode.COMPASS.name !in hiddenSections
            val showTranslateCard = AppMode.TRANSLATE.name !in hiddenSections
            if (showCompassCard || showTranslateCard) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.86f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showCompassCard) {
                        com.example.ui.components.LiveCompassBentoCard(
                            hudCyan = hudCyan,
                            hudGold = hudGold,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            onClick = { onSelectMode(AppMode.COMPASS) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    if (showTranslateCard) {
                        CompactTranslatorHomeCard(
                            sourceLang = srcLangMeta,
                            targetLang = dstLangMeta,
                            hudCyan = hudCyan,
                            hudGold = hudGold,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            onClick = { onSelectMode(AppMode.TRANSLATE) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            // 6. Compact WORLD PULSE live destination weather & travel status strip
            WorldPulseStrip(
                destinationIata = activeDestIata,
                destinationCity = activeDestCity,
                state = worldPulseState,
                onClick = {
                    if (worldPulseState is WorldPulseWeatherState.Unavailable) {
                        worldPulseState = WorldPulseWeatherState.Loading
                        coroutineScope.launch {
                            worldPulseState = WorldPulseWeatherService.fetchDestinationWeather(
                                iata = activeDestIata,
                                fallbackLat = featuredFlight?.route?.destinationLat ?: activeDestAirport?.lat,
                                fallbackLon = featuredFlight?.route?.destinationLon ?: activeDestAirport?.lon,
                                fallbackCity = activeDestCity,
                                fallbackCountry = featuredFlight?.route?.destinationCountry ?: activeDestAirport?.country,
                                forceRefresh = true
                            )
                        }
                    }
                    showWorldPulseDialog = true
                }
            )
        }

        // Floating quick-jump suggestions overlay when typing so the dashboard never scrolls or shifts
        AnimatedVisibility(
            visible = quickJumps.isNotEmpty(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 54.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isLight) scheme.surface.copy(alpha = 0.96f) else Color(0xFF0C1422).copy(alpha = 0.96f),
                border = BorderStroke(1.dp, hudCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    quickJumps.forEach { jump ->
                        AssistChip(
                            onClick = jump.action,
                            label = {
                                Text(
                                    text = "${jump.label} · ${jump.detail}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = hudGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = cardBg,
                                labelColor = scheme.onSurface
                            ),
                            border = BorderStroke(0.9.dp, hudCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }
        }
    }

    if (showWorldPulseDialog) {
        WorldPulseDetailDialog(
            destinationIata = activeDestIata,
            destinationCity = activeDestCity,
            state = worldPulseState,
            onRefresh = {
                worldPulseState = WorldPulseWeatherState.Loading
                coroutineScope.launch {
                    worldPulseState = WorldPulseWeatherService.fetchDestinationWeather(
                        iata = activeDestIata,
                        fallbackLat = featuredFlight?.route?.destinationLat ?: activeDestAirport?.lat,
                        fallbackLon = featuredFlight?.route?.destinationLon ?: activeDestAirport?.lon,
                        fallbackCity = activeDestCity,
                        fallbackCountry = featuredFlight?.route?.destinationCountry ?: activeDestAirport?.country,
                        forceRefresh = true
                    )
                }
            },
            onDismiss = { showWorldPulseDialog = false }
        )
    }
}

@Composable
private fun HeroRouteCard(
    originIata: String,
    destIata: String,
    nearestAirportCode: String,
    nearestCity: String,
    callsign: String,
    flightsCount: Int,
    flightArcProgress: Float,
    beaconPulse: Float,
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(26.dp)

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(0.95.dp, cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_route_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
        ) {
            // Digital world map + curved orbital flight path backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle horizontal latitude & vertical longitude grid lines
                val gridColor = hudCyan.copy(alpha = 0.08f)
                for (i in 1..4) {
                    val y = h * (i / 5f)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }
                for (i in 1..6) {
                    val x = w * (i / 7f)
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                }

                // Stylized digital landmass dot/continent silhouettes in the right 62% of the card
                val landColor = hudCyan.copy(alpha = 0.16f)
                val clusters = listOf(
                    Offset(0.46f, 0.34f) to 0.09f,
                    Offset(0.55f, 0.42f) to 0.11f,
                    Offset(0.52f, 0.68f) to 0.08f,
                    Offset(0.68f, 0.36f) to 0.13f,
                    Offset(0.80f, 0.42f) to 0.12f,
                    Offset(0.76f, 0.62f) to 0.07f,
                    Offset(0.88f, 0.72f) to 0.09f
                )
                clusters.forEach { (centerRel, radiusRel) ->
                    drawCircle(
                        color = landColor,
                        radius = h * radiusRel * 1.4f,
                        center = Offset(w * centerRel.x, h * centerRel.y)
                    )
                }

                // Glowing curved orbital route arc
                val p0 = Offset(w * 0.43f, h * 0.74f)
                val p1 = Offset(w * 0.64f, h * 0.16f)
                val p2 = Offset(w * 0.91f, h * 0.48f)

                val arcPath = Path().apply {
                    moveTo(p0.x, p0.y)
                    quadraticTo(p1.x, p1.y, p2.x, p2.y)
                }
                drawPath(
                    path = arcPath,
                    brush = Brush.horizontalGradient(listOf(hudGold, hudCyan, Color.White)),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )

                // Waypoint beacon node (hub)
                drawCircle(
                    color = hudGold.copy(alpha = 0.25f * beaconPulse),
                    radius = 12.dp.toPx(),
                    center = Offset(w * 0.57f, h * 0.46f)
                )
                drawCircle(
                    color = hudGold,
                    radius = 4.dp.toPx(),
                    center = Offset(w * 0.57f, h * 0.46f)
                )

                // Animated aircraft position along quadratic Bézier
                val t = flightArcProgress
                val inv = 1f - t
                val bx = inv * inv * p0.x + 2 * inv * t * p1.x + t * t * p2.x
                val by = inv * inv * p0.y + 2 * inv * t * p1.y + t * t * p2.y
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = 9.dp.toPx(),
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = hudCyan,
                    radius = 4.5.dp.toPx(),
                    center = Offset(bx, by)
                )
            }

            // Left foreground route summary
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = hudCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, hudGold.copy(alpha = 0.55f)),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = "Active Flight Corridor",
                            tint = hudGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Route",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = hudCyan
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = hudGold.copy(alpha = 0.18f),
                            border = BorderStroke(0.8.dp, hudGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = callsign,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ).tabular(),
                                color = hudGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "$originIata → $destIata",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp
                        ).tabular(),
                        color = scheme.onSurface,
                        maxLines = 1
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    ) {
                        drawLine(
                            color = scheme.onSurface.copy(alpha = 0.20f),
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 12f), 0f)
                        )
                    }

                    Text(
                        text = if (flightsCount > 0) {
                            "$nearestAirportCode ($nearestCity) · $flightsCount live flights"
                        } else {
                            "Nearest hub $nearestAirportCode ($nearestCity)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FlightsTelemetryBentoCard(
    flights: List<LiveAircraftFlight>,
    airborneCount: Int,
    nearestIata: String,
    lastUpdated: String,
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val chartPoints = remember(flights) {
        flights.take(10)
            .mapNotNull { it.altitudeFeet?.let { alt -> (alt.coerceIn(0, 45_000) / 45_000f).coerceIn(0.12f, 0.96f) } }
    }

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(0.95.dp, cardBorder),
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_card_flights")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Flights",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (flights.isNotEmpty()) hudGold else hudCyan.copy(alpha = 0.20f)
                ) {
                    Text(
                        text = if (flights.isNotEmpty()) "LIVE" else "SCAN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = if (flights.isNotEmpty()) Color(0xFF090D16) else hudCyan,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Real ADS-B altitude telemetry curve when flights are tracked; flat baseline otherwise
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 24.dp)
            ) {
                val w = size.width
                val h = size.height
                if (chartPoints.size < 2) {
                    val midY = h * 0.55f
                    drawLine(
                        color = hudCyan.copy(alpha = 0.45f),
                        start = Offset(0f, midY),
                        end = Offset(w, midY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                } else {
                    val stepX = w / (chartPoints.size - 1).coerceAtLeast(1)

                    val linePath = Path()
                    val fillPath = Path()
                    chartPoints.forEachIndexed { idx, value ->
                        val x = idx * stepX
                        val y = h - (value * h * 0.82f) - h * 0.08f
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            fillPath.moveTo(x, h)
                            fillPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        if (idx == chartPoints.lastIndex) {
                            fillPath.lineTo(x, h)
                            fillPath.close()
                        }
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(hudGold.copy(alpha = 0.42f), hudCyan.copy(alpha = 0.04f))
                        )
                    )
                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(listOf(hudGold, hudCyan)),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    val peakIdx = chartPoints.indices.maxByOrNull { chartPoints[it] } ?: 0
                    drawCircle(
                        color = hudGold,
                        radius = 4.dp.toPx(),
                        center = Offset(peakIdx * stepX, h - (chartPoints[peakIdx] * h * 0.82f) - h * 0.08f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (flights.isNotEmpty()) "$airborneCount airborne" else "$nearestIata hub",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                    color = hudCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.Flight,
                    contentDescription = null,
                    tint = hudGold,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = lastUpdated,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LiveRadarDualClockBentoCard(
    currentMillis: Long,
    airborneCount: Int,
    totalCount: Int,
    nearestCity: String,
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val instant = remember(currentMillis) { Instant.ofEpochMilli(currentMillis) }
    val localZdt = remember(instant) { instant.atZone(ZoneId.systemDefault()) }
    val utcZdt = remember(instant) { instant.atZone(ZoneId.of("UTC")) }
    val fmt = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(0.95.dp, cardBorder),
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_card_live_radar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Radar",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.Radar,
                    contentDescription = null,
                    tint = hudCyan,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnalogHudDial(
                        hour = localZdt.hour,
                        minute = localZdt.minute,
                        second = localZdt.second,
                        ringColor = hudCyan,
                        handColor = Color.White,
                        secondColor = hudGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = localZdt.format(fmt),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp).tabular(),
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Local",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = scheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnalogHudDial(
                        hour = utcZdt.hour,
                        minute = utcZdt.minute,
                        second = utcZdt.second,
                        ringColor = hudGold.copy(alpha = 0.78f),
                        handColor = Color.White,
                        secondColor = hudCyan,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = utcZdt.format(fmt),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp).tabular(),
                        color = scheme.onSurface
                    )
                    Text(
                        text = "UTC",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (totalCount > 0) "$airborneCount/$totalCount near $nearestCity" else "Open Sky Radar · $nearestCity",
                style = MaterialTheme.typography.labelSmall,
                color = hudCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnalogHudDial(
    hour: Int,
    minute: Int,
    second: Int,
    ringColor: Color,
    handColor: Color,
    secondColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = ringColor.copy(alpha = 0.14f),
            radius = radius,
            center = center
        )
        drawCircle(
            color = ringColor,
            radius = radius - 1.5.dp.toPx(),
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Cardinal tick marks
        for (i in 0 until 12) {
            val angle = (i * 30.0) * PI / 180.0
            val innerR = radius * if (i % 3 == 0) 0.72f else 0.82f
            val outerR = radius * 0.90f
            drawLine(
                color = ringColor.copy(alpha = 0.7f),
                start = Offset(
                    center.x + (innerR * sin(angle)).toFloat(),
                    center.y - (innerR * cos(angle)).toFloat()
                ),
                end = Offset(
                    center.x + (outerR * sin(angle)).toFloat(),
                    center.y - (outerR * cos(angle)).toFloat()
                ),
                strokeWidth = if (i % 3 == 0) 1.6f else 1f
            )
        }

        val hourAngle = ((hour % 12) + minute / 60f) * 30f * (PI / 180f).toFloat()
        val minAngle = (minute + second / 60f) * 6f * (PI / 180f).toFloat()
        val secAngle = second * 6f * (PI / 180f).toFloat()

        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + radius * 0.48f * sin(hourAngle),
                center.y - radius * 0.48f * cos(hourAngle)
            ),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + radius * 0.68f * sin(minAngle),
                center.y - radius * 0.68f * cos(minAngle)
            ),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = secondColor,
            start = center,
            end = Offset(
                center.x + radius * 0.74f * sin(secAngle),
                center.y - radius * 0.74f * cos(secAngle)
            ),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = secondColor, radius = 2.2.dp.toPx(), center = center)
    }
}

@Composable
private fun WorldClocksBentoCard(
    currentMillis: Long,
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val instant = remember(currentMillis) { Instant.ofEpochMilli(currentMillis) }
    val fmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val londonTime = remember(instant) { instant.atZone(ZoneId.of("Europe/London")).format(fmt) }
    val tokyoTime = remember(instant) { instant.atZone(ZoneId.of("Asia/Tokyo")).format(fmt) }
    val nyTime = remember(instant) { instant.atZone(ZoneId.of("America/New_York")).format(fmt) }

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(0.95.dp, cardBorder),
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_card_world_clocks")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "World Clocks",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = hudCyan,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Live UTC 24h global solar phase curve across UTC-12..UTC+12
            val utcZdt = remember(instant) { instant.atZone(ZoneId.of("UTC")) }
            val utcHour = utcZdt.hour + utcZdt.minute / 60f
            val wave = remember(utcHour) {
                (0..12).map { step ->
                    val offsetHours = -12f + step * 2f
                    val localSolarHour = ((utcHour + offsetHours) % 24f + 24f) % 24f
                    val angle = ((localSolarHour - 6f) / 24f) * (2f * PI.toFloat())
                    (0.5f + 0.40f * sin(angle)).coerceIn(0.10f, 0.92f)
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 20.dp)
            ) {
                val w = size.width
                val h = size.height
                val step = w / (wave.size - 1)
                val line = Path()
                val fill = Path()
                wave.forEachIndexed { i, v ->
                    val x = i * step
                    val y = h - (v * h * 0.82f) - h * 0.08f
                    if (i == 0) {
                        line.moveTo(x, y)
                        fill.moveTo(x, h)
                        fill.lineTo(x, y)
                    } else {
                        line.lineTo(x, y)
                        fill.lineTo(x, y)
                    }
                    if (i == wave.lastIndex) {
                        fill.lineTo(x, h)
                        fill.close()
                    }
                }
                drawPath(
                    path = fill,
                    brush = Brush.verticalGradient(listOf(hudCyan.copy(alpha = 0.36f), Color.Transparent))
                )
                drawPath(
                    path = line,
                    color = hudCyan,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                WorldClockMiniRow(city = "LDN", time = londonTime, accent = hudCyan)
                WorldClockMiniRow(city = "TYO", time = tokyoTime, accent = hudGold)
                WorldClockMiniRow(city = "NYC", time = nyTime, accent = scheme.onSurface)
            }
        }
    }
}

@Composable
private fun WorldClockMiniRow(city: String, time: String, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = city,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular(),
            color = accent
        )
    }
}

@Composable
private fun CurrencyPulseBentoCard(
    foreignCurrency: String,
    homeCurrency: String,
    unitRate: Double,
    isLive: Boolean,
    isSyncing: Boolean,
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onSwap: () -> Unit,
    onRefresh: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val rateStr = remember(unitRate) {
        if (unitRate >= 100.0) String.format(Locale.US, "%.2f", unitRate)
        else String.format(Locale.US, "%.3f", unitRate)
    }
    val inverseStr = remember(unitRate) {
        val inv = if (unitRate > 0.0001) 1.0 / unitRate else 0.0
        when {
            inv >= 100.0 -> String.format(Locale.US, "%.2f", inv)
            inv >= 1.0 -> String.format(Locale.US, "%.3f", inv)
            else -> String.format(Locale.US, "%.4f", inv)
        }
    }

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(0.95.dp, cardBorder),
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_card_currency")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Currency",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (isSyncing) "SYNC" else if (isLive) "LIVE" else "CACHED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = if (isLive) Color(0xFF4ADE80) else hudGold
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = "1 $foreignCurrency → $homeCurrency",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = rateStr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ).tabular(),
                    color = hudGold,
                    maxLines = 1
                )
                Text(
                    text = "1 $homeCurrency = $inverseStr $foreignCurrency",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp).tabular(),
                    color = hudCyan.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 44.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp)
                ) {
                    val w = size.width
                    val midY = size.height * 0.45f
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(hudCyan.copy(alpha = 0.45f), hudGold.copy(alpha = 0.45f))),
                        start = Offset(0f, midY),
                        end = Offset(w, midY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }

                DistortionWaveIconButton(
                    onClick = onSwap,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .minimumInteractiveComponentSize()
                        .testTag("home_currency_swap_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = cardBg.copy(alpha = 0.86f),
                        border = BorderStroke(0.7.dp, hudCyan.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap currencies",
                            tint = hudCyan,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp)
                        )
                    }
                }

                DistortionWaveIconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .minimumInteractiveComponentSize()
                        .testTag("home_currency_refresh_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = cardBg.copy(alpha = 0.86f),
                        border = BorderStroke(0.7.dp, hudGold.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh exchange rates",
                            tint = hudGold,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTranslatorHomeCard(
    sourceLang: LanguageOption,
    targetLang: LanguageOption,
    hudCyan: Color,
    hudGold: Color,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)

    Surface(
        shape = shape,
        color = cardBg,
        border = BorderStroke(0.95.dp, cardBorder),
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_card_translator")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Translator",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = "${sourceLang.shortCode}→${targetLang.shortCode}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = hudCyan
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = hudGold.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, hudGold.copy(alpha = 0.4f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Live Translator",
                            tint = hudGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${sourceLang.label} ↔ ${targetLang.label}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "“${targetLang.helloGreeting}”",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = hudCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Voice & Phrasebook",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

