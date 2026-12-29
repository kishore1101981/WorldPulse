package com.example.ui.screens

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.WorldTimeDirectory
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.tabular
import com.example.util.DetectedTimeZoneInfo
import com.example.util.LocationTimeZoneResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CountryZone(
    val country: String,
    val flag: String,
    val primaryCity: String,
    val zoneIdString: String,
    val abbreviation: String,
    val region: String
)

// Countries & cities are served by WorldTimeDirectory with automatic same-timezone grouping.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldTimeScreen(
    modifier: Modifier = Modifier,
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    var isPullRefreshing by remember { mutableStateOf(false) }
    var expandedZoneKey by remember { mutableStateOf<String?>(null) }

    var systemZoneInfo by remember { mutableStateOf(LocationTimeZoneResolver.fromSystemDefault()) }
    var gpsZoneInfo by remember { mutableStateOf<DetectedTimeZoneInfo?>(null) }
    var preferGpsZone by remember { mutableStateOf(true) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    // Listen for live system timezone changes (e.g. user traveling or toggling clock settings)
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                systemZoneInfo = LocationTimeZoneResolver.fromSystemDefault()
            }
        }
        val filter = IntentFilter(Intent.ACTION_TIMEZONE_CHANGED)
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun resolveFromLocation(lat: Double, lon: Double) {
        var cityHint: String? = null
        var countryCode: String? = null
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    val addr = addresses.firstOrNull()
                    val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                    gpsZoneInfo = LocationTimeZoneResolver.fromCoordinates(
                        lat = lat,
                        lon = lon,
                        cityHint = city,
                        countryCode = addr?.countryCode
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                cityHint = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                countryCode = addr?.countryCode
            }
        } catch (_: Exception) {
            // Fall back to pure lat/lon lookup
        }
        gpsZoneInfo = LocationTimeZoneResolver.fromCoordinates(lat, lon, cityHint, countryCode)
    }

    // Resolve current timezone from active GPS / network location when permitted
    DisposableEffect(hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                resolveFromLocation(loc.latitude, loc.longitude)
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        if (hasLocationPermission && locationManager != null) {
            try {
                val best = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                if (best != null) {
                    resolveFromLocation(best.latitude, best.longitude)
                }
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 15_000L, 500f, listener)
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 15_000L, 500f, listener)
                }
            } catch (_: SecurityException) {
                // Keep device system clock fallback
            }
        }

        onDispose {
            runCatching { locationManager?.removeUpdates(listener) }
        }
    }

    val activeZoneInfo = if (preferGpsZone && gpsZoneInfo != null) {
        gpsZoneInfo!!
    } else {
        systemZoneInfo
    }
    val localZoneId = activeZoneInfo.zoneId

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isLiveClock by remember { mutableStateOf(true) }
    var hourOffsetSlider by remember { mutableFloatStateOf(0f) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var showAllZones by remember { mutableStateOf(false) }
    var is24HourFormat by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val imeBottomPx = WindowInsets.ime.getBottom(LocalDensity.current)
    val isSearchModeActive = isSearchFocused || searchQuery.isNotBlank() || imeBottomPx > 0

    LaunchedEffect(isLiveClock) {
        while (isLiveClock) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val simulatedMillis = if (isLiveClock) {
        currentTimeMillis
    } else {
        currentTimeMillis + (hourOffsetSlider * 3600 * 1000).toLong()
    }

    val currentInstant = Instant.ofEpochMilli(simulatedMillis)
    val localZoned = currentInstant.atZone(localZoneId)

    val timeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm:ss" else "hh:mm:ss a", Locale.ENGLISH)
    }
    val shortTimeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "hh:mm a", Locale.ENGLISH)
    }
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)
    }

    val localOffsetSeconds = localZoned.offset.totalSeconds
    val normalizedLocalZone = remember(localZoneId) {
        if (localZoneId.id == "Asia/Calcutta") "Asia/Kolkata" else localZoneId.id
    }

    val filteredZones = remember(searchQuery, normalizedLocalZone, localOffsetSeconds, currentInstant) {
        WorldTimeDirectory.filterAndGroup(
            query = searchQuery,
            normalizedLocalZone = normalizedLocalZone,
            localOffsetSeconds = localOffsetSeconds,
            currentInstant = currentInstant
        )
    }

    @Composable
    fun LocalTimeBannerContent() {
        Column(modifier = Modifier.fillMaxWidth()) {
            val glassShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(glassShape)
                    .background(
                        Brush.verticalGradient(
                            colors = if (isLight) {
                                listOf(
                                    Color.White.copy(alpha = 0.84f),
                                    Color(0xFFEEF2FA).copy(alpha = 0.72f)
                                )
                            } else {
                                listOf(
                                    Color(0xFF1A2232).copy(alpha = 0.88f),
                                    Color(0xFF0E131D).copy(alpha = 0.94f)
                                )
                            }
                        )
                    )
                    .border(
                        width = 0.85.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isLight) 0.92f else 0.30f),
                                Color.White.copy(alpha = if (isLight) 0.28f else 0.08f)
                            )
                        ),
                        shape = glassShape
                    )
                    .testTag("local_time_banner")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (activeZoneInfo.isFromGps) Icons.Outlined.MyLocation else Icons.Outlined.Public,
                                        contentDescription = "Local Time Zone",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${activeZoneInfo.label} · ${activeZoneInfo.shortBadge}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!hasLocationPermission) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            permissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        }
                                        .testTag("detect_timezone_gps_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.GpsFixed,
                                            contentDescription = "Detect GPS timezone",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "GPS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            } else if (gpsZoneInfo != null) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = if (preferGpsZone) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            preferGpsZone = !preferGpsZone
                                        }
                                ) {
                                    Text(
                                        text = if (preferGpsZone) "GPS" else "Device",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.5.sp
                                        ),
                                        color = if (preferGpsZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary)
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        is24HourFormat = !is24HourFormat
                                    }
                            ) {
                                Text(
                                    text = if (is24HourFormat) "24H" else "12H",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = localZoned.format(timeFormatter),
                                style = MaterialTheme.typography.titleMedium.tabular().copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.2.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = localZoned.format(dateFormatter),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color(0xFFFACC15))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "UTC${localZoned.offset}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp
                                ),
                                color = Color(0xFF12161E)
                            )
                        }
                    }

                    // Slim inline scrubber row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isLiveClock) "Live" else "${if (hourOffsetSlider >= 0) "+" else ""}${hourOffsetSlider.toInt()}h",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            ),
                            color = if (isLiveClock) MaterialTheme.colorScheme.primary else Color(0xFFFACC15)
                        )
                        Slider(
                            value = hourOffsetSlider,
                            onValueChange = {
                                isLiveClock = false
                                hourOffsetSlider = it
                            },
                            valueRange = -12f..12f,
                            steps = 23,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .testTag("time_offset_slider")
                        )
                        if (!isLiveClock) {
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        isLiveClock = true
                                        hourOffsetSlider = 0f
                                    }
                            ) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    @Composable
    fun androidx.compose.foundation.layout.ColumnScope.WorldZonesSearchAndList(
        bottomContentPadding: androidx.compose.ui.unit.Dp
    ) {
        val visibleZones = remember(filteredZones, searchQuery, showAllZones) {
            if (searchQuery.isBlank() && !showAllZones) filteredZones.take(5) else filteredZones
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact search pill with full 48dp accessible touch height
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = if (isLight) Color.White.copy(alpha = 0.92f) else Color(0xFF141B29).copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.9.dp,
                    color = if (isSearchFocused) MaterialTheme.colorScheme.primary
                    else if (isLight) Color(0xFF94A3B8) else Color.White.copy(alpha = 0.24f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search time zones",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search zone…",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = if (isLight) Color(0xFF64748B) else Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = if (isLight) Color(0xFF0B1220) else Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isSearchFocused = it.isFocused }
                                .testTag("time_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty() || isSearchFocused) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = if (isLight) Color(0xFF0B1220) else Color.White,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(16.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (searchQuery.isNotEmpty()) {
                                        searchQuery = ""
                                    } else {
                                        focusManager.clearFocus()
                                    }
                                }
                                .testTag("time_search_clear_button")
                        )
                    }
                }
            }

            if (searchQuery.isBlank() && filteredZones.size > 5) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (showAllZones) 0.22f else 0.14f),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 0.8.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.36f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showAllZones = !showAllZones
                        }
                        .testTag("time_toggle_all_zones")
                ) {
                    Text(
                        text = if (showAllZones) "Top 5" else "All (${filteredZones.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (searchQuery.isBlank()) {
                    if (showAllZones) "All Zones (${filteredZones.size})" else "Showing 5 of ${filteredZones.size} Time Zones"
                } else {
                    "Matches (${filteredZones.size})"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Tap a zone for currency & language",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch {
                    isPullRefreshing = true
                    currentTimeMillis = System.currentTimeMillis()
                    systemZoneInfo = LocationTimeZoneResolver.fromSystemDefault()
                    if (hasLocationPermission) {
                        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                        try {
                            val best = lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                            if (best != null) {
                                resolveFromLocation(best.latitude, best.longitude)
                            }
                        } catch (_: SecurityException) {
                        }
                    }
                    delay(450)
                    isPullRefreshing = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = bottomContentPadding)
            ) {
                items(
                    items = visibleZones,
                    key = { zone -> "${zone.zoneIdString}_${zone.country}" }
                ) { zone ->
                    val cardKey = "${zone.zoneIdString}_${zone.country}"
                    CountryZoneCard(
                        zone = zone,
                        currentInstant = currentInstant,
                        localZoneId = localZoneId,
                        timeFormatter = shortTimeFormatter,
                        dateFormatter = dateFormatter,
                        isLight = isLight,
                        expanded = expandedZoneKey == cardKey,
                        onToggleExpand = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            expandedZoneKey = if (expandedZoneKey == cardKey) null else cardKey
                        },
                        onBranchToConvert = onBranchToConvert,
                        onBranchToTranslate = onBranchToTranslate
                    )
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 560.dp

        if (isLandscapeCompact && !isSearchModeActive) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    LocalTimeBannerContent()
                }
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                ) {
                    WorldZonesSearchAndList(bottomContentPadding = 18.dp)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                AnimatedVisibility(
                    visible = !isSearchModeActive,
                    enter = expandVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(),
                    exit = shrinkVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                    ) + fadeOut()
                ) {
                    LocalTimeBannerContent()
                }
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    WorldZonesSearchAndList(bottomContentPadding = if (isLandscapeCompact) 18.dp else 104.dp)
                }
            }
        }
    }
}

@Composable
fun CountryZoneCard(
    zone: CountryZone,
    currentInstant: Instant,
    localZoneId: ZoneId,
    timeFormatter: DateTimeFormatter,
    dateFormatter: DateTimeFormatter,
    isLight: Boolean = false,
    expanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {}
) {
    val targetZoned = remember(zone.zoneIdString, currentInstant) {
        try {
            currentInstant.atZone(ZoneId.of(zone.zoneIdString))
        } catch (_: Exception) {
            currentInstant.atZone(ZoneId.of("UTC"))
        }
    }

    val localZoned = remember(localZoneId, currentInstant) {
        currentInstant.atZone(localZoneId)
    }

    val diffMinutes = remember(targetZoned, localZoned) {
        (targetZoned.offset.totalSeconds - localZoned.offset.totalSeconds) / 60
    }

    val diffText = remember(diffMinutes) {
        if (diffMinutes == 0) {
            "Same time"
        } else {
            val isAhead = diffMinutes > 0
            val abs = kotlin.math.abs(diffMinutes)
            val hours = abs / 60
            val mins = abs % 60
            val sign = if (isAhead) "+" else "-"
            val direction = if (isAhead) "ahead" else "behind"
            if (mins == 0) "$sign${hours}h $direction" else "$sign${hours}h ${mins}m $direction"
        }
    }

    val targetHour = targetZoned.hour
    val isDaytime = targetHour in 6..18
    val isBusinessHour = targetHour in 9..17

    val dayDiffText = remember(targetZoned, localZoned) {
        val diffDays = targetZoned.toLocalDate().toEpochDay() - localZoned.toLocalDate().toEpochDay()
        when {
            diffDays > 0L -> "Tomorrow"
            diffDays < 0L -> "Yesterday"
            else -> "Today"
        }
    }

    val tokens = LocalTravelThemeTokens.current
    val cardGradient = when (targetHour) {
        in 5..7 -> tokens.sunriseGradient
        in 8..16 -> tokens.daylightGradient
        in 17..19 -> tokens.duskGradient
        else -> tokens.nightGradient
    }
    val cardShape = tokens.cardShape
    val borderColor by animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.72f) else tokens.borderColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "zone_card_border_color"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (expanded) 1.4.dp else tokens.borderWidth,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "zone_card_border_width"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "zone_card_chevron"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(cardShape)
            .background(Brush.verticalGradient(colors = cardGradient))
            .border(
                width = borderWidth,
                color = borderColor,
                shape = cardShape
            )
            .clickable(onClick = onToggleExpand)
            .testTag("zone_card_${zone.country.replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = zone.abbreviation,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = zone.flag,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = zone.country,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        softWrap = true
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDaytime) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isDaytime) "Daytime" else "Nighttime",
                            tint = if (isDaytime) tokens.timeAccent else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = targetZoned.format(timeFormatter),
                            style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = targetZoned.format(dateFormatter),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Full-width wrapped list of every country and city in this time zone
            Text(
                text = zone.primaryCity,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                softWrap = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isBusinessHour) Color(0xFF34C759) else Color(0xFF8E8E93),
                        modifier = Modifier.size(5.dp)
                    ) {}
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "$diffText · $dayDiffText" + if (isBusinessHour) " · Business hours" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        softWrap = true
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Hide currency and language" else "Show currency and language",
                    tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { -it / 4 }
            ) + scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ),
            exit = shrinkVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ) + slideOutVertically(
                targetOffsetY = { -it / 5 }
            ) + scaleOut(targetScale = 0.94f) + fadeOut()
        ) {
            com.example.ui.components.DestinationBranchConnectorCard(
                queryNodeLabel = "${zone.flag} ${zone.country} · ${zone.primaryCity}",
                countryName = zone.country,
                cityName = zone.primaryCity,
                onConvertCurrency = onBranchToConvert,
                onTranslateLocally = onBranchToTranslate,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            )
        }
    }
}
