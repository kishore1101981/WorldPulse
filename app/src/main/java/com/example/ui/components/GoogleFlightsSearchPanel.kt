package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlightLand
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.R
import com.example.data.remote.AirportMeta
import com.example.data.remote.FareDataSource
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveGoogleFlightsService
import com.example.data.remote.LiveRouteQuote
import com.example.data.remote.ServiceCabinClass
import com.example.data.remote.ServiceTripType
import com.example.data.remote.LiveRadarSession
import com.example.ui.theme.tabular
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class FlightTripType(val label: String, val queryText: String) {
    ROUND_TRIP("Round Trip", "round trip"),
    ONE_WAY("One Way", "one way")
}

private data class FlightSearchSnapshot(
    val tripType: FlightTripType = FlightTripType.ROUND_TRIP,
    val passengers: Int = 1,
    val cabin: FlightCabinClass = FlightCabinClass.ECONOMY,
    val source: AirportMeta? = null,
    val destination: AirportMeta? = null,
    val sourceOverridden: Boolean = false,
    val departure: LocalDate = LocalDate.now().plusDays(1),
    val returning: LocalDate = LocalDate.now().plusDays(6),
    val showResultsOpen: Boolean = false,
    val showPricesOpen: Boolean = false
)
private object FlightSearchSession {
    var snapshot = FlightSearchSnapshot()
    var lastConsumedPrefillNonce: Long = 0L
}

enum class FlightCabinClass(val label: String, val queryText: String) {
    ECONOMY("Economy", "economy"),
    PREMIUM_ECONOMY("Premium Economy", "premium economy"),
    BUSINESS("Business", "business class"),
    FIRST("First Class", "first class")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoogleFlightsSearchPanel(
    nearestAirport: AirportMeta,
    liveFlights: List<LiveAircraftFlight>,
    detectedCountryName: String,
    hasLocationPermission: Boolean,
    onRequestLocation: () -> Unit,
    onSelectLiveFlight: (LiveAircraftFlight) -> Unit,
    isLight: Boolean,
    flowPhase: Float,
    modifier: Modifier = Modifier,
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {},
    expanded: Boolean = true,
    onToggleExpand: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val airports = remember { LiveFlightRadarService.knownAirports }

    val savedSearch = remember { FlightSearchSession.snapshot }
    var tripTypeSaved by rememberSaveable { mutableStateOf(savedSearch.tripType.name) }
    var paxSaved by rememberSaveable { mutableIntStateOf(savedSearch.passengers) }
    var cabinSaved by rememberSaveable { mutableStateOf(savedSearch.cabin.name) }
    var srcOverrideSaved by rememberSaveable { mutableStateOf(savedSearch.sourceOverridden) }
    var sourceIataSaved by rememberSaveable { mutableStateOf(savedSearch.source?.iata) }
    var destIataSaved by rememberSaveable { mutableStateOf(savedSearch.destination?.iata) }
    var depIsoSaved by rememberSaveable { mutableStateOf(savedSearch.departure.toString()) }
    var retIsoSaved by rememberSaveable { mutableStateOf(savedSearch.returning.toString()) }

    var tripType by remember {
        mutableStateOf(runCatching { FlightTripType.valueOf(tripTypeSaved) }.getOrDefault(savedSearch.tripType))
    }
    var passengerCount by remember { mutableIntStateOf(paxSaved.coerceIn(1, 9)) }
    var cabinClass by remember {
        mutableStateOf(runCatching { FlightCabinClass.valueOf(cabinSaved) }.getOrDefault(savedSearch.cabin))
    }
    val radarSession by LiveRadarSession.state.collectAsStateWithLifecycle()
    val pendingOriginIata = if (radarSession.searchPrefillNonce > 0L && radarSession.searchPrefillNonce != FlightSearchSession.lastConsumedPrefillNonce) {
        radarSession.searchOriginIata
    } else null
    val pendingDestIata = if (radarSession.searchPrefillNonce > 0L && radarSession.searchPrefillNonce != FlightSearchSession.lastConsumedPrefillNonce) {
        radarSession.searchDestIata
    } else null

    var userOverrodeSource by remember { mutableStateOf(srcOverrideSaved || pendingOriginIata != null) }
    var sourceAirport by remember {
        mutableStateOf(
            pendingOriginIata?.let { code -> airports.firstOrNull { it.iata.equals(code, ignoreCase = true) } }
                ?: sourceIataSaved?.let { code -> airports.firstOrNull { it.iata.equals(code, ignoreCase = true) } }
                ?: savedSearch.source
                ?: nearestAirport
        )
    }
    var destinationAirport by remember {
        mutableStateOf(
            pendingDestIata?.let { code -> airports.firstOrNull { it.iata.equals(code, ignoreCase = true) } }
                ?: destIataSaved?.let { code -> airports.firstOrNull { it.iata.equals(code, ignoreCase = true) } }
                ?: savedSearch.destination
        )
    }

    LaunchedEffect(radarSession.searchPrefillNonce) {
        val nonce = radarSession.searchPrefillNonce
        if (nonce > 0L && nonce != FlightSearchSession.lastConsumedPrefillNonce) {
            FlightSearchSession.lastConsumedPrefillNonce = nonce
            airports.firstOrNull { it.iata.equals(radarSession.searchOriginIata, ignoreCase = true) }?.let { orig ->
                sourceAirport = orig
                sourceIataSaved = orig.iata
                userOverrodeSource = true
                srcOverrideSaved = true
            }
            airports.firstOrNull { it.iata.equals(radarSession.searchDestIata, ignoreCase = true) }?.let { dest ->
                destinationAirport = dest
                destIataSaved = dest.iata
            }
            FlightSearchSession.snapshot = FlightSearchSession.snapshot.copy(
                source = sourceAirport,
                destination = destinationAirport,
                sourceOverridden = userOverrodeSource
            )
        }
    }

    LaunchedEffect(nearestAirport.iata) {
        if (!userOverrodeSource) {
            sourceAirport = nearestAirport
        }
    }

    var departureDate by remember {
        mutableStateOf(runCatching { LocalDate.parse(depIsoSaved) }.getOrDefault(savedSearch.departure))
    }
    var returnDate by remember {
        mutableStateOf(runCatching { LocalDate.parse(retIsoSaved) }.getOrDefault(savedSearch.returning))
    }

    var showPassengerMenu by remember { mutableStateOf(false) }
    var showCabinMenu by remember { mutableStateOf(false) }

    var pickingSource by remember { mutableStateOf(false) }
    var pickingDestination by remember { mutableStateOf(false) }
    var pickingDepartureDate by remember { mutableStateOf(false) }
    var pickingReturnDate by remember { mutableStateOf(false) }
    var showPricesAndForecast by rememberSaveable { mutableStateOf(savedSearch.showPricesOpen) }
    var showInAppResults by rememberSaveable { mutableStateOf(savedSearch.showResultsOpen) }
    androidx.compose.runtime.SideEffect {
        sourceIataSaved = sourceAirport.iata
        destIataSaved = destinationAirport?.iata
        tripTypeSaved = tripType.name
        paxSaved = passengerCount
        cabinSaved = cabinClass.name
        depIsoSaved = departureDate.toString()
        retIsoSaved = returnDate.toString()
        srcOverrideSaved = userOverrodeSource
        FlightSearchSession.snapshot = FlightSearchSnapshot(
            tripType, passengerCount, cabinClass, sourceAirport, destinationAirport,
            userOverrodeSource, departureDate, returnDate, showInAppResults, showPricesAndForecast
        )
    }
    var pendingOpenResultsAfterPick by remember { mutableStateOf(false) }
    var autoChainDateSearch by remember { mutableStateOf(false) }
    var swapTurn by remember { mutableFloatStateOf(0f) }
    var fareRefreshNonce by remember { mutableIntStateOf(0) }
    var liveQuote by remember { mutableStateOf<LiveRouteQuote?>(null) }
    var isFetchingFares by remember { mutableStateOf(false) }

    LaunchedEffect(
        sourceAirport.iata,
        destinationAirport?.iata,
        departureDate,
        returnDate,
        tripType,
        passengerCount,
        cabinClass,
        fareRefreshNonce
    ) {
        val dst = destinationAirport
        if (dst == null) {
            liveQuote = null
            isFetchingFares = false
            return@LaunchedEffect
        }
        isFetchingFares = true
        try {
            liveQuote = LiveGoogleFlightsService.fetchRouteQuote(
                origin = sourceAirport,
                dest = dst,
                departureDate = departureDate,
                returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate else null,
                tripType = tripType.toServiceType(),
                passengers = passengerCount,
                cabin = cabinClass.toServiceCabin(),
                forceRefresh = fareRefreshNonce > 0
            )
        } finally {
            isFetchingFares = false
        }
    }

    val swapRotation by animateFloatAsState(
        targetValue = swapTurn,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "flight_swap_rotation"
    )

    val longDateFmt = remember { DateTimeFormatter.ofPattern("dd MMMM", Locale.ENGLISH) }
    val isoDateFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    val matchingLiveFlights = remember(liveFlights, sourceAirport.iata, destinationAirport?.iata) {
        val dst = destinationAirport
        if (dst == null) {
            liveFlights.filter {
                val r = it.route ?: return@filter false
                r.originIata.equals(sourceAirport.iata, ignoreCase = true) ||
                    r.destinationIata.equals(sourceAirport.iata, ignoreCase = true)
            }.take(5)
        } else {
            liveFlights.filter {
                val r = it.route ?: return@filter false
                (r.originIata.equals(sourceAirport.iata, ignoreCase = true) &&
                    r.destinationIata.equals(dst.iata, ignoreCase = true)) ||
                    (r.originIata.equals(dst.iata, ignoreCase = true) &&
                        r.destinationIata.equals(sourceAirport.iata, ignoreCase = true))
            }
        }
    }

    val routeDistanceKm = remember(sourceAirport.iata, destinationAirport?.iata) {
        destinationAirport?.let { dst ->
            LiveFlightRadarService.haversineKm(
                sourceAirport.lat, sourceAirport.lon, dst.lat, dst.lon
            ).roundToInt()
        }
    }

    val countryAirports = remember(detectedCountryName, airports) {
        val local = airports.filter { it.country.equals(detectedCountryName, ignoreCase = true) }
        val hubs = listOf("SIN", "DXB", "BKK", "LHR", "NRT", "JFK")
        val extras = airports.filter { it.iata in hubs && it !in local }
        (local.take(4) + extras).take(6)
    }

    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val surface = MaterialTheme.colorScheme.surface
    val surfaceContainer = MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .livingFluidGlass(
                shape = RoundedCornerShape(24.dp),
                isLight = isLight,
                accent = primary,
                shimmerPhase = flowPhase
            )
            .padding(bottom = if (expanded) 10.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (expanded) 6.dp else 0.dp)
    ) {
        // Collapsible Section Header matching Airport Details & Food Guide
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(enabled = onToggleExpand != null) { onToggleExpand?.invoke() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = primary.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Flight search",
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Flight Search",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (destinationAirport != null) {
                            "${sourceAirport.iata} → ${destinationAirport!!.iata} · ${cabinClass.label}"
                        } else {
                            "Near ${nearestAirport.city} (${nearestAirport.iata}) · Fares & trends"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onToggleExpand != null) {
                val chevronAngle by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "flight_search_chevron"
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse flight search" else "Expand flight search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronAngle)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        // 1. Compact Aviation Route Strip (keeps entire Search form + button inside one screen)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isLight) primary.copy(alpha = 0.08f) else Color(0xFF0A0F17))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_flight_search_hero_1798222577363),
                contentDescription = "Commercial jetliner ascending above sunlit clouds",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xFF070C14).copy(alpha = 0.88f),
                            0.6f to Color(0xFF070C14).copy(alpha = 0.60f),
                            1.0f to Color(0xFF070C14).copy(alpha = 0.78f)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (destinationAirport != null) {
                            "${sourceAirport.iata} → ${destinationAirport!!.iata}"
                        } else {
                            "FLIGHT SEARCH"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Near ${nearestAirport.city} (${nearestAirport.iata})",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF09111E).copy(alpha = 0.72f),
                    modifier = Modifier.border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = "Global + Transit",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // 2. Round Trip | One Way Segmented Pill Track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(surfaceContainer.copy(alpha = if (isLight) 0.75f else 0.85f))
                    .border(0.75.dp, outline.copy(alpha = 0.7f), RoundedCornerShape(50))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlightTripType.entries.forEach { option ->
                    val selected = tripType == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) surface.copy(alpha = if (isLight) 0.96f else 0.92f)
                                else Color.Transparent
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                tripType = option
                            }
                            .padding(vertical = 6.dp)
                            .testTag("flight_trip_${option.name.lowercase(Locale.ROOT)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Stacked FROM & TO Cards with Floating Circular Vertical Swap Button
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StackedAirportCard(
                        caption = "FROM",
                        value = "${sourceAirport.city}, ${sourceAirport.country} [${sourceAirport.iata}]",
                        subLabel = if (!userOverrodeSource) "GPS Auto" else sourceAirport.name,
                        leadingIcon = Icons.Outlined.FlightTakeoff,
                        isHighlighted = false,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.62f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSource = true
                        },
                        modifier = Modifier.testTag("flight_source_combobox")
                    )

                    StackedAirportCard(
                        caption = "TO",
                        value = destinationAirport?.let { "${it.city}, ${it.country} [${it.iata}]" } ?: "Where to?",
                        subLabel = destinationAirport?.name ?: "",
                        leadingIcon = Icons.Outlined.FlightLand,
                        isHighlighted = destinationAirport == null,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.62f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingDestination = true
                        },
                        modifier = Modifier.testTag("flight_destination_combobox")
                    )
                }

                // Floating vertical swap button on the right seam between FROM and TO
                Surface(
                    shape = CircleShape,
                    color = surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, outline.copy(alpha = 0.9f), CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val dst = destinationAirport
                            if (dst != null) {
                                val prevSrc = sourceAirport
                                sourceAirport = dst
                                destinationAirport = prevSrc
                                userOverrodeSource = true
                                swapTurn += 180f
                            } else {
                                pickingDestination = true
                            }
                        }
                        .testTag("flight_swap_route_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Swap source and destination",
                            tint = primary,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(swapRotation)
                        )
                    }
                }
            }

            // 4. 2x2 Bento Grid: DEPART | RETURN and PASSENGERS | CLASS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BentoSelectorBox(
                    caption = "DEPART",
                    value = departureDate.format(longDateFmt),
                    showChevron = false,
                    outlineColor = outline,
                    containerColor = surfaceContainer.copy(alpha = 0.56f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pickingDepartureDate = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flight_departure_date_button")
                )

                BentoSelectorBox(
                    caption = "RETURN",
                    value = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(longDateFmt) else "One Way",
                    showChevron = false,
                    enabled = tripType == FlightTripType.ROUND_TRIP,
                    outlineColor = outline,
                    containerColor = surfaceContainer.copy(alpha = if (tripType == FlightTripType.ROUND_TRIP) 0.56f else 0.30f),
                    onClick = {
                        if (tripType == FlightTripType.ROUND_TRIP) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingReturnDate = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flight_return_date_button")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    BentoSelectorBox(
                        caption = "PASSENGERS",
                        value = if (passengerCount == 1) "1" else "$passengerCount Adults",
                        showChevron = true,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.56f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showPassengerMenu = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flight_passengers_dropdown")
                    )
                    DropdownMenu(
                        expanded = showPassengerMenu,
                        onDismissRequest = { showPassengerMenu = false }
                    ) {
                        (1..9).forEach { count ->
                            DropdownMenuItem(
                                text = { Text(if (count == 1) "1 passenger" else "$count passengers") },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    passengerCount = count
                                    showPassengerMenu = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    BentoSelectorBox(
                        caption = "CLASS",
                        value = cabinClass.label,
                        showChevron = true,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.56f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showCabinMenu = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flight_cabin_dropdown")
                    )
                    DropdownMenu(
                        expanded = showCabinMenu,
                        onDismissRequest = { showCabinMenu = false }
                    ) {
                        FlightCabinClass.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    cabinClass = option
                                    showCabinMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // 5. SEARCH FLIGHTS CTA + Prices & Trends Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DistortionWaveButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (destinationAirport != null) {
                            showInAppResults = true
                        } else {
                            pendingOpenResultsAfterPick = true
                            pickingDestination = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("flight_explore_google_button"),
                    primaryWaveColor = MaterialTheme.colorScheme.tertiary,
                    secondaryWaveColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoSizeSingleLineText(
                        text = if (destinationAirport == null) "SEARCH FLIGHTS" else "SEARCH ${sourceAirport.iata} → ${destinationAirport!!.iata}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = onPrimary,
                        maxFontSize = 13.sp,
                        minFontSize = 9.5.sp
                    )
                }

                DistortionWaveOutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showPricesAndForecast = !showPricesAndForecast
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("flight_toggle_available_button")
                ) {
                    AutoSizeSingleLineText(
                        text = if (showPricesAndForecast) "Hide Trends" else "Prices & Trends",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = primary,
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp
                    )
                }
            }

            // 5b. Subtle curved node-to-node connector lines branching from destination query
            // into "Convert Currency" & "Translate Locally" cards
            val activeBranchAirport = destinationAirport
            AnimatedVisibility(
                visible = activeBranchAirport != null,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = shrinkVertically() + scaleOut(targetScale = 0.95f) + fadeOut()
            ) {
                activeBranchAirport?.let { dst ->
                    DestinationBranchConnectorCard(
                        queryNodeLabel = "Destination: ${dst.city}, ${dst.country} [${dst.iata}]",
                        countryName = dst.country,
                        cityName = dst.city,
                        onConvertCurrency = onBranchToConvert,
                        onTranslateLocally = onBranchToTranslate,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // 6. PANEL 2: PRICES, 14-DAY FORECAST & AIRLINE OPTIONS
            AnimatedVisibility(
                visible = showPricesAndForecast,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + scaleIn(
                    initialScale = 0.95f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = shrinkVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                ) + scaleOut(targetScale = 0.96f) + fadeOut()
            ) {
                val dst = destinationAirport
                val effectiveReturnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate else null
                val activeQuote = liveQuote?.takeIf {
                    dst != null &&
                        it.originIata == sourceAirport.iata &&
                        it.destIata == dst.iata &&
                        it.departureDate == departureDate &&
                        it.returnDate == effectiveReturnDate &&
                        it.tripType == tripType.toServiceType() &&
                        it.passengers == passengerCount &&
                        it.cabin == cabinClass.toServiceCabin()
                }

                val currencyMeta = remember(sourceAirport.country, activeQuote?.currencySymbol, activeQuote?.usdToLocalRate) {
                    val desc = LiveGoogleFlightsService.currencyForCountry(sourceAirport.country)
                    FlightCurrencyInfo(
                        symbol = activeQuote?.currencySymbol ?: desc.symbol,
                        ratePerUsd = activeQuote?.usdToLocalRate ?: desc.fallbackRatePerUsd
                    )
                }
                val selectedTotalLocal = activeQuote?.lowestPriceLocal ?: 0
                val selectedTotalUsd = activeQuote?.lowestPriceUsd ?: 0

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
                        .background(surfaceContainer.copy(alpha = 0.58f))
                        .border(1.dp, outline.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Route Live Fares Header + Refresh Fares control
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (dst != null) {
                                "${sourceAirport.iata} → ${dst.iata} · LIVE FARES"
                            } else {
                                "${sourceAirport.iata} · PICK DESTINATION FOR FARES"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (dst == null) {
                            DistortionWaveTextButton(
                                onClick = { pickingDestination = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Choose To",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            DistortionWaveIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    fareRefreshNonce++
                                },
                                enabled = !isFetchingFares,
                                waveColor = primary,
                                modifier = Modifier.testTag("flight_panel_refresh_fares_button")
                            ) {
                                if (isFetchingFares) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp),
                                        color = primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh Google Flights fares",
                                        tint = primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (dst != null && routeDistanceKm != null) {
                        val isLiveGoogle = activeQuote?.dataSource == FareDataSource.LIVE_GOOGLE_FLIGHTS &&
                            activeQuote.offers.isNotEmpty()
                        if (isFetchingFares && !isLiveGoogle) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(surface.copy(alpha = 0.85f))
                                    .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                    color = primary
                                )
                                Text(
                                    text = "Checking live Google Flights fares for ${sourceAirport.iata} → ${dst.iata}…",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (isLiveGoogle && activeQuote != null) {
                            // Verified Live Google Flights Fare Banner
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(surface.copy(alpha = 0.85f))
                                    .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "GOOGLE FLIGHTS ${formatCurrencyAmount(selectedTotalLocal, currencyMeta.symbol)} ($${formatPlainNumber(selectedTotalUsd)})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFF34C759),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    val statusBadge = if (isFetchingFares) {
                                        "UPDATING LIVE FARES..."
                                    } else {
                                        "LIVE GOOGLE FLIGHTS · ${activeQuote.fetchedClockText}"
                                    }
                                    Text(
                                        text = "$statusBadge · ${cabinClass.label.uppercase(Locale.ROOT)} · ~$routeDistanceKm KM",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF22C55E),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Verified Live Offers parsed from Google Flights
                            activeQuote.offers.take(4).forEach { offer ->
                                val firstLegCode = offer.legs.firstOrNull()?.flightNumber ?: offer.carrierCode
                                val routeText = if (offer.transitHubIata != null) {
                                    "${offer.originIata} → ${offer.transitHubIata} → ${offer.destIata}"
                                } else {
                                    "${offer.originIata} → ${offer.destIata}"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(surface.copy(alpha = 0.88f))
                                        .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showInAppResults = true
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${offer.airlineSummary.uppercase(Locale.ROOT)} · $firstLegCode",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$routeText · ${offer.stopSummary} · ${offer.durationLabel}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${offer.departTime} – ${offer.arriveTime}${offer.transitLayoverText?.let { " · $it" } ?: ""}",
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatCurrencyAmount(offer.priceLocal, currencyMeta.symbol),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                                            color = primary
                                        )
                                        Text(
                                            text = "Google Live",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(surface.copy(alpha = 0.88f))
                                    .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Live Google Flights · ${sourceAirport.iata} → ${dst.iata}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Great-circle distance: ~$routeDistanceKm km · View live airline schedules, stops, and verified fares inside the app or open Google Flights directly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DistortionWaveButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            showInAppResults = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("flight_panel_open_in_app_google_button")
                                    ) {
                                        Text(
                                            text = "View In-App",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1
                                        )
                                    }
                                    DistortionWaveOutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            openGoogleFlights(
                                                context = context,
                                                origin = sourceAirport,
                                                destination = dst,
                                                departureDate = departureDate.format(isoDateFmt),
                                                returnDate = effectiveReturnDate?.format(isoDateFmt),
                                                tripType = tripType,
                                                passengers = passengerCount,
                                                cabinClass = cabinClass
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("flight_panel_open_external_google_button")
                                    ) {
                                        Text(
                                            text = "Google Flights",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open Google Flights in browser",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Airborne Matches (when tracked aircraft match this route)
                    if (matchingLiveFlights.isNotEmpty()) {
                        Text(
                            text = "Live Tracked Aircraft on Radar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        matchingLiveFlights.take(4).forEach { flight ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(surface.copy(alpha = 0.85f))
                                    .clickable { onSelectLiveFlight(flight) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${flight.airline} · ${flight.iataCode}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${flight.route?.codePair ?: flight.phaseDetail} · ${flight.status.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Track flight",
                                    tint = primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    DistortionWaveOutlinedButton(
                        onClick = {
                            if (dst != null) {
                                showInAppResults = true
                            } else {
                                pendingOpenResultsAfterPick = true
                                pickingDestination = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("flight_open_google_live_fares_button")
                    ) {
                        Text(
                            text = if (dst != null) {
                                "Open In-App Fares ${sourceAirport.iata} → ${dst.iata}"
                            } else {
                                "Explore In-App Fares from ${sourceAirport.city}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 7. Compact Flexible Dates Deal Finder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surfaceContainer.copy(alpha = 0.50f))
                    .border(1.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Flexible dates?",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Compare fare deals from ${sourceAirport.city}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                DistortionWaveOutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        openGoogleFlightsDeals(context = context, origin = sourceAirport)
                    },
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("flight_explore_ai_deals_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 8. Quick Departure / Destination chips
            Text(
                text = "Find cheap flights from $detectedCountryName to anywhere",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                countryAirports.forEach { airport ->
                    val isSelected = airport.iata == sourceAirport.iata
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) primary.copy(alpha = 0.16f) else surfaceContainer.copy(alpha = 0.5f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primary else outline.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isSelected) {
                                    openGoogleFlights(
                                        context = context,
                                        origin = airport,
                                        destination = null,
                                        departureDate = departureDate.format(isoDateFmt),
                                        returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(isoDateFmt) else null,
                                        tripType = tripType,
                                        passengers = passengerCount,
                                        cabinClass = cabinClass
                                    )
                                } else {
                                    sourceAirport = airport
                                    userOverrodeSource = true
                                    if (destinationAirport?.iata == airport.iata) {
                                        destinationAirport = null
                                    }
                                    showPricesAndForecast = true
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("flight_chip_${airport.iata.lowercase(Locale.ROOT)}")
                    ) {
                        Text(
                            text = airport.city,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
            }
        }
    }

    // Source airport picker dialog
    if (pickingSource) {
        AirportPickerDialog(
            title = "Select departure city",
            airports = airports,
            selectedIata = sourceAirport.iata,
            nearestAirport = nearestAirport,
            hasLocationPermission = hasLocationPermission,
            showUseCurrentLocation = true,
            onUseCurrentLocation = {
                if (!hasLocationPermission) {
                    onRequestLocation()
                }
                sourceAirport = nearestAirport
                userOverrodeSource = false
                pickingSource = false
            },
            onSelect = { chosen ->
                sourceAirport = chosen
                userOverrodeSource = true
                if (destinationAirport?.iata == chosen.iata) {
                    destinationAirport = null
                }
                pickingSource = false
            },
            onDismiss = { pickingSource = false }
        )
    }

    // Destination airport picker dialog
    if (pickingDestination) {
        AirportPickerDialog(
            title = "Where to?",
            airports = airports.filter { it.iata != sourceAirport.iata },
            selectedIata = destinationAirport?.iata,
            nearestAirport = sourceAirport,
            hasLocationPermission = hasLocationPermission,
            showUseCurrentLocation = false,
            onUseCurrentLocation = {},
            onSelect = { chosen ->
                destinationAirport = chosen
                showPricesAndForecast = true
                pickingDestination = false
                pendingOpenResultsAfterPick = false
                autoChainDateSearch = true
                pickingDepartureDate = true
            },
            onDismiss = {
                pendingOpenResultsAfterPick = false
                autoChainDateSearch = false
                pickingDestination = false
            }
        )
    }

    // In-App Google-Flights-style Search Results Window
    val activeDest = destinationAirport
    if (showInAppResults && activeDest != null) {
        InAppFlightResultsDialog(
            origin = sourceAirport,
            destination = activeDest,
            departureDate = departureDate,
            returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate else null,
            tripType = tripType,
            passengers = passengerCount,
            cabinClass = cabinClass,
            initialQuote = liveQuote,
            onQuoteUpdated = { liveQuote = it },
            onChangeDestination = { alt ->
                destinationAirport = alt
                fareRefreshNonce++
            },
            onDismiss = { showInAppResults = false },
            onBranchToConvert = onBranchToConvert,
            onBranchToTranslate = onBranchToTranslate
        )
    }

    // Departure DatePickerDialog
    if (pickingDepartureDate) {
        val todayMillis = remember {
            LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val defaultDepMillis = remember(departureDate) {
            departureDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = if (autoChainDateSearch) null else defaultDepMillis,
            initialDisplayedMonthMillis = defaultDepMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayMillis
                override fun isSelectableYear(year: Int): Boolean = year >= LocalDate.now().year
            }
        )
        val commitDeparture: (Long) -> Unit = { millis ->
            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            departureDate = picked
            if (returnDate.isBefore(picked)) {
                returnDate = picked.plusDays(3)
            }
            pickingDepartureDate = false
            if (autoChainDateSearch) {
                if (tripType == FlightTripType.ROUND_TRIP) {
                    pickingReturnDate = true
                } else {
                    autoChainDateSearch = false
                    if (destinationAirport != null) {
                        showInAppResults = true
                    }
                }
            }
        }
        if (autoChainDateSearch) {
            LaunchedEffect(state.selectedDateMillis) {
                val pickedMillis = state.selectedDateMillis ?: return@LaunchedEffect
                delay(180L)
                if (pickingDepartureDate) {
                    commitDeparture(pickedMillis)
                }
            }
        }
        DatePickerDialog(
            onDismissRequest = {
                pickingDepartureDate = false
                autoChainDateSearch = false
            },
            confirmButton = {
                DistortionWaveTextButton(onClick = {
                    commitDeparture(state.selectedDateMillis ?: defaultDepMillis)
                }) {
                    Text(
                        when {
                            !autoChainDateSearch -> "OK"
                            tripType == FlightTripType.ROUND_TRIP -> "Next"
                            else -> "Search"
                        }
                    )
                }
            },
            dismissButton = {
                DistortionWaveTextButton(onClick = {
                    pickingDepartureDate = false
                    autoChainDateSearch = false
                }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = state,
                title = {
                    Text(
                        text = if (autoChainDateSearch) "Select departure date" else "Departure date",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                    )
                }
            )
        }
    }

    // Return DatePickerDialog
    if (pickingReturnDate) {
        val depMillis = remember(departureDate) {
            departureDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val defaultRetDate = remember(departureDate, returnDate) {
            if (returnDate.isBefore(departureDate)) departureDate.plusDays(3) else returnDate
        }
        val defaultRetMillis = remember(defaultRetDate) {
            defaultRetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = if (autoChainDateSearch) null else defaultRetMillis,
            initialDisplayedMonthMillis = defaultRetMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= depMillis
                override fun isSelectableYear(year: Int): Boolean = year >= departureDate.year
            }
        )
        val commitReturn: (Long) -> Unit = { millis ->
            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            returnDate = if (picked.isBefore(departureDate)) departureDate else picked
            val shouldSearchNow = autoChainDateSearch && destinationAirport != null
            pickingReturnDate = false
            autoChainDateSearch = false
            if (shouldSearchNow) {
                showInAppResults = true
            }
        }
        if (autoChainDateSearch) {
            LaunchedEffect(state.selectedDateMillis) {
                val pickedMillis = state.selectedDateMillis ?: return@LaunchedEffect
                delay(180L)
                if (pickingReturnDate) {
                    commitReturn(pickedMillis)
                }
            }
        }
        DatePickerDialog(
            onDismissRequest = {
                pickingReturnDate = false
                autoChainDateSearch = false
            },
            confirmButton = {
                DistortionWaveTextButton(onClick = {
                    commitReturn(state.selectedDateMillis ?: defaultRetMillis)
                }) {
                    Text(if (autoChainDateSearch && destinationAirport != null) "Search" else "OK")
                }
            },
            dismissButton = {
                DistortionWaveTextButton(onClick = {
                    pickingReturnDate = false
                    autoChainDateSearch = false
                }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = state,
                title = {
                    Text(
                        text = if (autoChainDateSearch) "Select return date" else "Return date",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun StackedAirportCard(
    caption: String,
    value: String,
    subLabel: String,
    leadingIcon: ImageVector,
    isHighlighted: Boolean,
    outlineColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val borderColor = if (isHighlighted) primary else outlineColor
    val borderWidth = if (isHighlighted) 1.5.dp else 1.dp

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 48.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (isHighlighted) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = if (subLabel.isNotBlank()) "$caption · $subLabel" else caption,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isHighlighted) primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BentoSelectorBox(
    caption: String,
    value: String,
    showChevron: Boolean,
    outlineColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, outlineColor.copy(alpha = if (enabled) 0.9f else 0.45f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showChevron) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


internal fun FlightTripType.toServiceType(): ServiceTripType = when (this) {
    FlightTripType.ROUND_TRIP -> ServiceTripType.ROUND_TRIP
    FlightTripType.ONE_WAY -> ServiceTripType.ONE_WAY
}

internal fun FlightCabinClass.toServiceCabin(): ServiceCabinClass = when (this) {
    FlightCabinClass.ECONOMY -> ServiceCabinClass.ECONOMY
    FlightCabinClass.PREMIUM_ECONOMY -> ServiceCabinClass.PREMIUM_ECONOMY
    FlightCabinClass.BUSINESS -> ServiceCabinClass.BUSINESS
    FlightCabinClass.FIRST -> ServiceCabinClass.FIRST
}

@Composable
private fun AirportPickerDialog(
    title: String,
    airports: List<AirportMeta>,
    selectedIata: String?,
    nearestAirport: AirportMeta,
    hasLocationPermission: Boolean,
    showUseCurrentLocation: Boolean,
    onUseCurrentLocation: () -> Unit,
    onSelect: (AirportMeta) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var selectedCountryChip by remember { mutableStateOf<String?>(null) }

    val allCountries = remember(airports) {
        airports.map { it.country }.distinct().sortedBy { it.lowercase(Locale.ROOT) }
    }
    val quickCountryChips = remember(allCountries) {
        allCountries.map { if (it == "United Kingdom") "UK" else it }
    }

    val groupedByCountryState = remember(airports, query, selectedCountryChip) {
        val q = query.trim().lowercase(Locale.ROOT)
        val countryFilter = selectedCountryChip?.let { if (it == "UK") "United Kingdom" else it }
        val filtered = airports.filter { ap ->
            val matchesChip = countryFilter == null || ap.country.equals(countryFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                ap.country.lowercase(Locale.ROOT).contains(q) ||
                ap.state.lowercase(Locale.ROOT).contains(q) ||
                ap.city.lowercase(Locale.ROOT).contains(q) ||
                ap.name.lowercase(Locale.ROOT).contains(q) ||
                ap.iata.lowercase(Locale.ROOT).contains(q)
            matchesChip && matchesQuery
        }.distinctBy { it.iata }.sortedWith(
            compareBy<AirportMeta>(
                { it.country.lowercase(Locale.ROOT) },
                { it.state.lowercase(Locale.ROOT) },
                { it.city.lowercase(Locale.ROOT) }
            )
        )

        filtered.groupBy { ap ->
            if (ap.state.isNotBlank()) "${ap.country} · ${ap.state}" else ap.country
        }.toList()
    }

    AnimatedRightPopupDialog(
        onDismiss = onDismiss
    ) { requestDismiss ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight
            val dialogMaxW = if (isLandscape) 680.dp else 540.dp
            val dialogMaxH = (maxHeight * 0.92f).coerceAtLeast(240.dp)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .widthIn(max = dialogMaxW)
                    .fillMaxWidth()
                    .heightIn(max = dialogMaxH)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${allCountries.size} countries · ${airports.size} major cities & hubs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DistortionWaveIconButton(onClick = requestDismiss) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close picker"
                            )
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search country, territory, city, or airport") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flight_airport_search_input")
                    )

                    // Country quick chips so users can filter by Country directly
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allSelected = selectedCountryChip == null
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (allSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCountryChip = null
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "All Countries",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (allSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        quickCountryChips.forEach { chip ->
                            val selected = selectedCountryChip == chip
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCountryChip = if (selected) null else chip
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (showUseCurrentLocation) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .clickable(onClick = onUseCurrentLocation)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("flight_use_current_location_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Use current location · ${nearestAirport.city} (${nearestAirport.iata})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (hasLocationPermission) "Detected via GPS" else "Tap to grant GPS location access",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (groupedByCountryState.isEmpty() && query.isNotBlank()) {
                            val (label, suggestions) = LiveFlightRadarService.suggestNearestAirports(
                                rawQuery = query,
                                referenceLat = nearestAirport.lat,
                                referenceLon = nearestAirport.lon,
                                limit = 3
                            )
                            item(key = "nearest_airport_fallback_header") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "No direct airport for \"$label\"",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "Nearest airports with available flights:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            items(suggestions, key = { "fallback_${it.first.iata}" }) { (airport, distKm) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelect(airport)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${airport.city} · ${airport.name}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${airport.country} · Nearest option",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = airport.iata,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "~$distKm km",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }
                        }

                        groupedByCountryState.forEach { (countryStateHeader, groupAirports) ->
                            item(key = "header_$countryStateHeader") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 4.dp, start = 4.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = countryStateHeader,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.3.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            items(groupAirports, key = { it.iata }) { airport ->
                                val isSelected = airport.iata == selectedIata
                                val distKm = LiveFlightRadarService.haversineKm(
                                    nearestAirport.lat, nearestAirport.lon, airport.lat, airport.lon
                                ).roundToInt()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelect(airport)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${airport.city} · ${airport.name}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (airport.state.isNotBlank()) "${airport.state}, ${airport.country}" else airport.country,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = airport.iata,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (distKm > 5) {
                                            Text(
                                                text = "$distKm km",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openGoogleFlights(
    context: Context,
    origin: AirportMeta,
    destination: AirportMeta?,
    departureDate: String,
    returnDate: String?,
    tripType: FlightTripType,
    passengers: Int,
    cabinClass: FlightCabinClass
) {
    val currency = LiveGoogleFlightsService.currencyForCountry(origin.country)
    val url = if (destination != null) {
        val depLocal = runCatching { LocalDate.parse(departureDate) }.getOrDefault(LocalDate.now().plusDays(1))
        val retLocal = returnDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        LiveGoogleFlightsService.buildGoogleFlightsSearchUrl(
            origin = origin,
            dest = destination,
            departureDate = depLocal,
            returnDate = if (tripType == FlightTripType.ROUND_TRIP) retLocal else null,
            tripType = tripType.toServiceType(),
            passengers = passengers,
            cabin = cabinClass.toServiceCabin(),
            currencyCode = currency.code
        )
    } else {
        "https://www.google.com/travel/flights?q=${Uri.encode("cheap flights from ${origin.city} (${origin.iata})")}&curr=${currency.code}&hl=en"
    }
    launchExternalUrlInTask(context, url)
}

private fun openGoogleFlightsDeals(context: Context, origin: AirportMeta) {
    val currency = LiveGoogleFlightsService.currencyForCountry(origin.country)
    val url = "https://www.google.com/travel/flights?q=${Uri.encode("flight deals from ${origin.city} (${origin.iata}) to anywhere")}&curr=${currency.code}&hl=en"
    launchExternalUrlInTask(context, url)
}

internal fun launchExternalUrlInTask(context: Context, url: String) {
    val activity = generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
        .firstOrNull { it is android.app.Activity } as? android.app.Activity
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        if (activity == null) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    runCatching {
        (activity ?: context).startActivity(intent)
    }
}

private fun formatCurrencyAmount(amount: Int, symbol: String): String {
    val formatted = java.text.NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "$symbol$formatted"
}

private fun formatPlainNumber(amount: Int): String =
    java.text.NumberFormat.getIntegerInstance(Locale.US).format(amount)


