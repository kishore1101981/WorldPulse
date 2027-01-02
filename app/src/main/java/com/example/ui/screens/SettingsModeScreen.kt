package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.Color
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.BuildConfig
import com.example.data.model.CurrencyMeta
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot
import com.example.ui.components.CollapsibleSectionCard
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.ThemePickerPreviewSection
import com.example.update.AppApkSharer
import com.example.update.FlightLiveAlertNotifier
import kotlinx.coroutines.launch
import com.example.ui.components.DistortionWaveButton
import com.example.ui.components.DistortionWaveOutlinedButton
import com.example.ui.components.DistortionWaveTextButton

/**
 * Permanent Settings hub for WorldPulse.
 * Holds the app's sole 7-theme Travel Design System switcher + live miniature preview,
 * update checker, currency preferences, and feature guide.
 */
@Composable
fun SettingsModeScreen(
    homeCurrency: String,
    foreignCurrency: String,
    rateSnapshot: RateSnapshot,
    selectedTheme: AppTheme,
    appearanceMode: AppearanceMode,
    isCheckingUpdates: Boolean,
    autoUpdateEnabled: Boolean,
    lastUpdateCheckMillis: Long,
    isSyncingRates: Boolean,
    onSelectHome: (String) -> Unit,
    onSelectForeign: (String) -> Unit,
    onSelectTheme: (AppTheme) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateInfo: () -> Unit,
    onRefreshRates: () -> Unit,
    hapticsEnabled: Boolean = true,
    onToggleHaptics: (Boolean) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val flowPhase = rememberLivingShimmerPhase(durationMillis = 6400)
    val tokens = LocalTravelThemeTokens.current

    var isSharingApk by remember { mutableStateOf(false) }
    val installedApkSize = remember(context) { AppApkSharer.installedApkSizeLabel(context) }

    // Settings accordion states — ALL collapsed by default, single-open accordion behavior
    var expandThemes by remember { mutableStateOf(false) }
    var expandUpdates by remember { mutableStateOf(false) }
    var expandFeatures by remember { mutableStateOf(false) }
    var expandChangelog by remember { mutableStateOf(false) }
    var expandFeedback by remember { mutableStateOf(false) }
    var expandDeveloper by remember { mutableStateOf(false) }
    var feedbackCategory by remember { mutableStateOf("Improvement") }
    var feedbackMessage by remember { mutableStateOf("") }
    var feedbackError by remember { mutableStateOf<String?>(null) }
    val allSettingsExpanded = expandThemes && expandUpdates && expandFeatures &&
        expandChangelog && expandFeedback && expandDeveloper

    fun toggleSettingsSection(key: String) {
        val nextThemes = if (key == "themes") !expandThemes else false
        val nextUpdates = if (key == "updates") !expandUpdates else false
        val nextFeatures = if (key == "features") !expandFeatures else false
        val nextChangelog = if (key == "changelog") !expandChangelog else false
        val nextFeedback = if (key == "feedback") !expandFeedback else false
        val nextDeveloper = if (key == "developer") !expandDeveloper else false
        expandThemes = nextThemes
        expandUpdates = nextUpdates
        expandFeatures = nextFeatures
        expandChangelog = nextChangelog
        expandFeedback = nextFeedback
        expandDeveloper = nextDeveloper
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp)
            .testTag("settings_mode_screen")
    ) {
        // 0. Pinned Settings header bar (glowing back button stays visible at all times while scrolling)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp)
                .livingFluidGlass(
                    shape = tokens.cardShape,
                    isLight = isLight,
                    accent = MaterialTheme.colorScheme.primary,
                    interiorAlpha = if (isLight) 0.88f else 0.78f,
                    shimmerPhase = flowPhase
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
                val backGlowTransition = rememberInfiniteTransition(label = "settings_back_glow")
                val backGlowPulse by backGlowTransition.animateFloat(
                    initialValue = 0.45f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "settings_back_glow_pulse"
                )
                val primaryGlowColor = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .drawBehind {
                            val haloRadius = size.minDimension * (0.68f + 0.16f * backGlowPulse)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primaryGlowColor.copy(alpha = (if (isLight) 0.42f else 0.58f) * backGlowPulse),
                                        primaryGlowColor.copy(alpha = (if (isLight) 0.18f else 0.26f) * backGlowPulse),
                                        primaryGlowColor.copy(alpha = 0f)
                                    ),
                                    center = center,
                                    radius = haloRadius
                                ),
                                radius = haloRadius,
                                center = center
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = primaryGlowColor.copy(
                            alpha = (if (isLight) 0.14f else 0.24f) + 0.08f * backGlowPulse
                        ),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = (1.1f + 0.5f * backGlowPulse).dp,
                                color = primaryGlowColor.copy(alpha = 0.55f + 0.40f * backGlowPulse),
                                shape = CircleShape
                            )
                            .testTag("settings_back_button")
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Home",
                                tint = primaryGlowColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Themes, updates & app guide",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .border(
                            0.8.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            RoundedCornerShape(percent = 50)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val target = !allSettingsExpanded
                            expandThemes = target
                            expandUpdates = target
                            expandFeatures = target
                            expandChangelog = target
                            expandFeedback = target
                            expandDeveloper = target
                        }
                        .testTag("settings_toggle_all_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (allSettingsExpanded) Icons.Outlined.UnfoldLess else Icons.Outlined.UnfoldMore,
                            contentDescription = if (allSettingsExpanded) "Collapse all settings" else "Expand all settings",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (allSettingsExpanded) "Collapse" else "Expand All",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 2.dp, bottom = 28.dp)
        ) {

        // 0. Quick Haptic Feedback Toggle (always visible)
        item(key = "settings_haptics") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isLight) 0.85f else 0.78f),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 0.85.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable {
                        val next = !hapticsEnabled
                        onToggleHaptics(next)
                        if (next) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    .testTag("settings_haptics_toggle_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Vibration,
                            contentDescription = "Haptic feedback",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Haptic Feedback",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hapticsEnabled) "Subtle vibration when switching sections"
                                else "Section vibrations turned off",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = { next ->
                            onToggleHaptics(next)
                            if (next) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        modifier = Modifier.testTag("settings_haptics_switch")
                    )
                }
            }
        }

        // 1. Theme Switcher & Live Preview
        item(key = "settings_themes") {
            CollapsibleSectionCard(
                title = "Appearance & Themes",
                subtitle = "${selectedTheme.displayName} · Tap to customize",
                icon = Icons.Outlined.Palette,
                expanded = expandThemes,
                onToggleExpand = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("themes")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_themes"
            ) {
                ThemePickerPreviewSection(
                    selectedTheme = selectedTheme,
                    appearanceMode = appearanceMode,
                    onSelectTheme = onSelectTheme,
                    onPickRandomTheme = onPickRandomTheme,
                    onSelectAppearanceMode = onSelectAppearanceMode
                )
            }
        }

        // 2. Updates & Live Alerts
        item(key = "settings_updates") {
            CollapsibleSectionCard(
                title = "Updates & Live Alerts",
                subtitle = "v${BuildConfig.VERSION_NAME} · Auto-check ${if (autoUpdateEnabled) "ON" else "OFF"}",
                icon = Icons.Outlined.SystemUpdate,
                expanded = expandUpdates,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("updates")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_updates"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = "Updates",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "App Updates & Live Status",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (FlightLiveAlertNotifier.supportsNativeLiveUpdates()) {
                            "Live Flight Alerts active — tap Pin Live on any flight to track in status bar."
                        } else {
                            "Ongoing Flight Notifications active — tap Pin Live on any flight."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Automatic Updates Toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLight) 0.78f else 0.56f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAutoUpdate(!autoUpdateEnabled)
                        }
                        .testTag("settings_auto_update_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Automatic Updates",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (autoUpdateEnabled) {
                                    "Auto-checks every 15 min & pre-downloads new APKs (Android asks 1-tap to install)."
                                } else {
                                    "Paused — tap Check for Updates & Notes anytime."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoUpdateEnabled,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAutoUpdate(it)
                            },
                            modifier = Modifier.testTag("settings_auto_update_switch")
                        )
                    }
                }

                Text(
                    text = "Last update check: ${formatLastCheckedLabel(lastUpdateCheckMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DistortionWaveButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenUpdateInfo()
                        onCheckUpdates()
                    },
                    enabled = !isCheckingUpdates,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_check_updates_button")
                ) {
                    if (isCheckingUpdates) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Checking for updates…")
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for Updates & Notes")
                    }
                }

                DistortionWaveOutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!isSharingApk) {
                            isSharingApk = true
                            scope.launch {
                                val res = AppApkSharer.shareInstalledApk(context)
                                isSharingApk = false
                                res.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.localizedMessage ?: "Unable to export APK right now",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    },
                    enabled = !isSharingApk,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_share_apk_button")
                ) {
                    if (isSharingApk) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Preparing APK to share…")
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share APK",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (installedApkSize.isNotBlank()) {
                                "Share App APK ($installedApkSize)"
                            } else {
                                "Share App APK"
                            }
                        )
                    }
                }
            }
            }
        }

        // 3. App Features Guide (Comprehensive, always up to date)
        item(key = "settings_features") {
            CollapsibleSectionCard(
                title = "Features Guide",
                subtitle = "Home, flights, radar, compass, time, FX, translator & tools",
                icon = Icons.Outlined.Info,
                expanded = expandFeatures,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("features")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_features"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "App Features",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "WorldPulse Features",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FeatureGuideRow(
                    icon = Icons.Outlined.Home,
                    title = "Home Cockpit",
                    description = "Search airports, currencies, cities, languages, or compass headings with live status tiles at a glance."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Flight,
                    title = "Flights & Route Search",
                    description = "Search routes directly, compare nearby airports, and inspect departures, arrivals, and booking links."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Map,
                    title = "Live Flight Radar",
                    description = "Real-time aircraft positions on a dark open map with airport search and overhead alerts."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Explore,
                    title = "Live Compass",
                    description = "Sensor-fused heading on Home (tap for full view) with True/Magnetic North, bubble level, and bearing lock."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Schedule,
                    title = "World Time",
                    description = "Track global cities with GPS local time, ±12 hr time scrubber, and quick links to currency and language."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.CurrencyExchange,
                    title = "Unit & FX Converter",
                    description = "Convert live currencies plus everyday length, weight, temperature, speed, and number bases."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Translate,
                    title = "Voice Translator",
                    description = "Speak, type, translate, and listen across ${LanguageOption.supported.size} languages with greeting hints built into the input box."
                )
            }
            }
        }

        // 5. Version History & What's New (major versions from v1.0 to current, no sub-versions)
        item(key = "settings_changelog") {
            CollapsibleSectionCard(
                title = "Version History & What's New",
                subtitle = "Release notes from v1.0 to v${BuildConfig.VERSION_NAME}",
                icon = Icons.Outlined.Schedule,
                expanded = expandChangelog,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("changelog")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_changelog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = "Version History",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "What's New & Version History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                ChangelogVersionRow(
                    version = "v${BuildConfig.VERSION_NAME} (Current)",
                    date = "Glowing Sync Ring, Section Haptics & Concise Features Guide",
                    highlights = listOf(
                        "Redesigned the App Update screen to match the ColourOS smoked-glass Reels Easter egg with stacked glass cards, dotted dividers, bokeh aurora, and smooth ambient sound.",
                        "Wrapped the App Update icon in a download-synced glowing circular progress ring hugging its outer edge.",
                        "Added subtle section-switching haptic feedback with a persisted Haptic Feedback on/off switch at the top of Settings.",
                        "Streamlined the Features Guide to show only WorldPulse's core features."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.40",
                    date = "ColourOS Glass, Reels Easter Egg, Centered Icon & 10 MB Storage Diet",
                    highlights = listOf(
                        "Added the new ColourOS smoked-glass theme featuring obsidian translucent cards, specular rims, sky-blue/amber status accents, dotted dividers, and a lavender-peach aurora backdrop.",
                        "Filtered the theme picker and theme randomizer to 9 calm, eye-safe glass effect themes with ColourOS as the default.",
                        "Removed the pill-shaped capsule behind the WorldPulse header title across all themes and rebuilt the Version Timeline Easter Egg as vertical snap-scrolling Reels with smooth synthesized ambient sound.",
                        "Re-centered the adaptive launcher icon inside the safe zone so it renders cleanly without clipping on ColorOS and other launchers.",
                        "Shrunk bundled media down to 1.7 MB (splash video 4.1 MB → 719 KB plus optimized drawables/mipmaps) and added silent launch cache trimming (1.5 MB cache cap + 30-entry saved history cap)."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.39",
                    date = "Saved Version Log, Feedback Box, Owner Controls & Inline Hello Hints",
                    highlights = listOf(
                        "Added permanent on-device version history recording inside the Easter Egg, expanded the Features Guide to include Live Precision Compass, moved Hello greeting hints inside the Translate input box, added category-tagged Feedback & Improvements, owner 4-digit PIN structure editor, and silent install cache cleanup."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.38",
                    date = "Live Precision Compass, Glowing Icon, Stacked Header, Flight Search Fix & Hello Tooltips",
                    highlights = listOf(
                        "Added a new sensor-fused Live Compass section with smooth shortest-arc animation, True/Magnetic North declination (GeomagneticField), display-rotation axis remapping, 2-axis bubble level, magnetic interference (µT) monitor, bearing lock, and figure-8 calibration guide.",
                        "Removed the embedded Live Flight Radar from the Flights page since Live Radar already has its own dedicated tab.",
                        "Fixed Home-to-Flight Search prefill so selecting a searched destination (e.g., Thailand) carries directly into the Flight Search route fields.",
                        "Compacted World Time to show 5 time zones by default with a slimmer current time zone header and search pill, plus staggered spring animations for Currency & Language branch cards.",
                        "Aligned Widgets and Settings vertically sharing equal space on the top right of the header bar, and animated the WorldPulse app icon with a continuous breathing glow and rotating luminous ring.",
                        "Added authentic \"Hello\" greeting tooltips (e.g., German \"Guten Morgen\") for all 45 supported translation languages."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.37",
                    date = "2x Opening Animation, Monochrome Default Theme & Compact Single-Screen Home",
                    highlights = listOf(
                        "Doubled the app opening splash video playback speed to 2.0× for a faster, snappier entrance.",
                        "Set Monochrome as the default app theme for a clean, distraction-free aesthetic.",
                        "Compacted the Home cockpit dashboard layout so all search, flights, radar, clock, currency, and translator tiles fit seamlessly on a single screen without vertical overflow."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.36",
                    date = "Centered App Icon & Pure-Canvas 0%–100% Download Effects",
                    highlights = listOf(
                        "Centered the WorldPulse golden-orbit app icon across launcher adaptive safe zones (66dp), legacy/round mipmaps, update notifications, in-app header bar, and update dialogs.",
                        "Removed video playback from the Automatic Update section and layered rich 0%–100% download visual effects: orbital radar sweeps, expanding sonar ripples, inward telemetry data streams, multi-harmonic aurora ribbons, flight trajectory jet, and 100% completion burst."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.35",
                    date = "Orbit HUD Home Cockpit & Media3 Progress-Synced Video",
                    highlights = listOf(
                        "Launched the new Orbit HUD Home dashboard with unified instant search across airports, currencies, time zones, and languages, alongside an orbital world route hero map and interactive Flights, Live Radar dual clocks, World Clocks, Currency, and Translator cards.",
                        "Upgraded the Automatic Update animation window and added a dedicated 9:16 SyncedLoadingScreen backed by Media3 ExoPlayer and ProgressSyncedVideoController for automatic 0.2×–2.5× download pacing, stall pausing, and pitch-safe speed muting."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.34",
                    date = "Live Route Detour Filtering, Metro Hub Switch & Orbit HUD",
                    highlights = listOf(
                        "Filtered extreme backward hub detours (such as India → DXB → DMK codeshares) out of live Google Flights online results while preserving corridor-aligned global routes.",
                        "Resolved exact 2-letter IATA carrier codes on live Google Flights badges, added clearer Online Google Live verification summaries, and added 1-tap same-city airport comparison (e.g. DMK ↔ BKK).",
                        "Added Orbit HUD as the default aerospace theme, upgraded the top WorldPulse emblem & title, added a vertical theme list scrollbar, and restored the Opening Page inside the Easter Egg."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.28",
                    date = "Keyless Maps, 13 Phone Ringtones, Realistic Flight Upgrade & 8 Glass Themes",
                    highlights = listOf(
                        "Fixed Live Flight Radar & Route Maps so world, dark, satellite, and topo map tiles load directly via keyless ArcGIS and OpenStreetMap sources with zero API-key watermarks.",
                        "Set Easter Egg default audio to Silent and replaced the 13 sound effects with iconic smartphone ringtone motifs (Nokia, Apple, Sony, Moto, Samsung, Oppo, Realme, Xiaomi, Vivo, iQOO, Huawei, RedMagic, OnePlus & Pixel), paired with larger 1× normal-speed key-version 3D animations.",
                        "Upgraded the App Update screen with realistic animated runway takeoff (0–50%) and flare landing (50–100%) physics, removed aircraft model text and takeoff/landing words inside the progress ring, and enlarged the wavy progress circle so text never collides.",
                        "Deduplicated the theme list to 20 unique styles and added 6 new translucent Glass Effect packs (Crystal Ice, Obsidian Smoke, Ocean Abyss, Rose Quartz, Emerald Aurora, Sunset Amber)."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.27",
                    date = "4K Airliner Upgrade Cinema & Terminal Soundscapes",
                    highlights = listOf(
                        "Upgraded the App Update page with a 4K-upscaled Takeoff (0–50%) to Landing (50–100%) cinema video stage, live HUD flight telemetry, PAPI runway approach lighting, touchdown vapor, and a smooth 100% arrival seal.",
                        "Synchronized real-time twin-turbofan spool-up, runway centerline thumps, hydraulic gear retraction/extension, main-gear tire touchdown chirp, reverse thrust roar, and completion chime directly to upgrade progress."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.26",
                    date = "Readable Map Cities, 34s Flight Audio & 3D Easter Egg",
                    highlights = listOf(
                        "Upgraded Live Radar & Route Maps with Retina @2x dark tiles, density-aware tile zoom scaling, 1–10 km scale steps, and crisp high-contrast city labels that remain clear and easy to read even when zoomed into 10 km.",
                        "Added realistic 34-second aviation and travel soundscapes to the Easter Egg engine and Developer Preview.",
                        "Re-engineered all 14 Easter Egg animations and the Developer Preview stage with realistic 3D perspective runway depth, orbital wireframe rings, banking afterburner jet contrails, Z-sorted cards, and metallic specular light glints."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.25",
                    date = "3-Tap Dev Preview, Randomizer Cards & Realistic Splash",
                    highlights = listOf(
                        "Reduced the Developer Options unlock gesture from 7 taps to 3 taps on \"WorldPulse\" and added a randomized entrance animation every time the menu opens.",
                        "Added an interactive live Easter Egg preview stage directly inside Developer Options with play/pause, Random FX + Sound, and fullscreen launch controls.",
                        "Added a Sound Effects randomizer matching the Animation Effects randomizer, and updated all Developer Options sections with expand/collapse headers collapsed by default.",
                        "Removed 3D splash text effects on app launch in favor of layered realistic aviation and Earth photography while preserving the WorldPulse title and motto."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.24",
                    date = "Developer Options, 2× Zoom Easter Egg & Overhead Radar Card",
                    highlights = listOf(
                        "Tap \"WorldPulse\" 7 times to unlock a hidden Developer Options menu with App Font picker (11 fonts), Clear Cache, Clear Temp App Data, Live Diagnostics, 14 Easter Egg Sound Effects, and 14 random Animation styles (auto-hides on menu or app exit).",
                        "Updated the Version Evolution Easter egg to default 2× speed with crisp Timeline Zoom SFX on milestone transitions and no default background music.",
                        "Restored detailed overhead flight telemetry (callsign, route, altitude, speed, heading, radius) inside the WorldPulse Overhead widget alongside an animated OVERHEAD label and compact flight pass-through corridor strip.",
                        "Added the Overhead Flight Alerts card directly at the bottom of the Live Radar tab (Live Map) and expanded the Flights radar section by default."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.23",
                    date = "Full-Card Radar Widget, 3D Splash & Trumpet Fanfare",
                    highlights = listOf(
                        "Converted the WorldPulse Overhead home-screen widget into a full-bleed animated radar scope where the entire card animates with a sweeping beam, pulsing beacon, and soaring jet (no text clutter).",
                        "Moved Overhead Flight Alerts out of the Widgets icon menu and Settings menu into the bottom section of the Live Flight Radar map card.",
                        "Enlarged the WorldPulse header title, matched Widgets and Settings icons to equal 24dp size aligned on the right, and placed the version pill at the very bottom-right of the title bar.",
                        "Extended the launch animation to ~4.6 seconds with a readable app purpose card and animated 3D-extruded WorldPulse background typography.",
                        "Curated the Easter egg to key version milestones with a movie-opening brass/trumpet fanfare ending in crowd applause and crackling firecrackers."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.22",
                    date = "0.5× Timeline Speed & Live Overhead Flight Animation",
                    highlights = listOf(
                        "Lowered the Version Evolution Easter egg default animation speed to 0.5× while preserving normal 1.0× keyboard Mission: Impossible theme audio.",
                        "Added a real-time flight pass-through animation to the WorldPulse Overhead home-screen widget showing a glowing jet flying along a dashed corridor over your pulsing beacon.",
                        "Embedded a smooth 60/120 FPS live radar pass-through strip inside the in-app Widgets section that activates whenever Overhead Flight Alerts are enabled."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.21",
                    date = "Keyboard MI Theme, 1× Default & Motto Finale",
                    highlights = listOf(
                        "Removed the on-screen piano keyboard to give the alternating left-to-right version timeline more breathing room.",
                        "Switched audio to a keyboard-played Mission: Impossible-style 5/4 theme starting at normal 1.0× sound with default 1× screen animation speed (46s total) and real-time volume slider.",
                        "Added a grand ending screen featuring the WorldPulse logo, app name, motto, and full evolution message from v1.0 to current."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.20",
                    date = "Piano Keyboard & Alternating Timeline Easter Egg",
                    highlights = listOf(
                        "Redesigned the Version Evolution Easter egg with an alternating horizontal timeline scrolling left to right across every version (45 seconds at default 2× speed, adjustable from 0.5× to 8×).",
                        "Added an interactive 3-octave (36-key) piano keyboard with polyphonic grand-piano key presses traveling left to right and ending cleanly on the final B5 key chord.",
                        "Added a real-time volume slider alongside mute, tap-to-flip card details, active NEW/BETTER/FIXED summary strip, glowing timeline pills, and Previous/Pause/Next/Speed controls."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.19",
                    date = "Overhead Flight Widget & Widgets Section Controls",
                    highlights = listOf(
                        "Added the new WorldPulse Overhead home-screen widget displaying alert status, configured radius, and the latest flight detected flying above you.",
                        "Brought Overhead Flight Alerts directly into the top-bar Widgets dialog with a 2×2 pin grid (Flight, Overhead, FX, Time), on/off toggle, 10/25/50 km radius chips, latest flight readout, and a notification permission shortcut.",
                        "Synced toggle and radius settings live between the Widgets section, Settings → App Updates & Live Status, and the home-screen widget."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.18",
                    date = "Overhead Flight Alerts on Radar",
                    highlights = listOf(
                        "Automatically sends a rich notification whenever an airborne flight flies above your current location on radar, showing callsign, airline, route, altitude, speed, heading, distance, and aircraft type.",
                        "Added an Overhead Flight Alerts toggle with selectable 10 km, 25 km, or 50 km detection radius inside Settings, backed by periodic checks and a 45-minute per-aircraft cooldown.",
                        "Tapping an overhead flight alert jumps straight into Live Flight Radar without affecting your pinned ongoing Live Flight chip."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.17",
                    date = "8× Speed Scaling & 2× Normal-Audio Start",
                    highlights = listOf(
                        "The Version Evolution Easter egg now starts at 2× speed with normal 1× sound effects and soundtrack, and scales cleanly up to 8× (0.5×, 1×, 1.5×, 2×, 3×, 4×, 6×, 8×) with real-time tempo, pitch lift, and resampled SFX.",
                        "Movement-synced 5/4 soundtrack evolves harmonically across eras and resolves to a major key during the WorldPulse logo & fireworks finale.",
                        "Focused Translator strictly on 45 major international and major Indian languages with full-sentence neural translation and Live Conversation mode."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.12",
                    date = "Synchronized Full-Timeline Version History",
                    highlights = listOf(
                        "Brought in all 15 historical versions (v1.0 through current) into the Easter Egg timeline, perfectly synchronized with the exact duration and beats of the real Avengers audio (26.0s)."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.1",
                    date = "3-Tap UI Evolution Cinema Easter Egg",
                    highlights = listOf(
                        "Tap the WorldPulse title 3 times to launch a 60 FPS Marvel/Avengers-style animated cinema reel featuring a 3D UI flipbook montage from v1.0 to Current, extruded 3D title pullback, and Assemble shockwave reel."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.13.0",
                    date = "115+ Languages, Indian Priority & Offline Packs",
                    highlights = listOf(
                        "Expanded Voice & Text Translator to 115+ worldwide languages, prioritizing all 22 Scheduled Indian languages and oral/phonetic tongues (Saurashtra, Tulu, Maithili, Meitei, Odia, Bengali, Santali, Kodava, Gondi, Khasi, Mizo, and more) with pronunciation guides.",
                        "Added an Offline Language Packs manager with search, filters, live download progress, and pack deletion for offline travel use."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.12.4",
                    date = "Zero-Key Open Radar & 135+ Wrapped World Timezones",
                    highlights = listOf(
                        "Removed Google Maps SDK and API key dependencies completely so Flight Radar and Live Map run directly on free public Open Map tiles and open ADS-B live feeds.",
                        "Expanded the World Time directory to 135+ countries across 37 global UTC timezones and enabled full multi-line country & city wrapping."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.12.3",
                    date = "Nothing OS Dark Open-Map Radar & Auto-Update",
                    highlights = listOf(
                        "Nothing OS dark Open-Map styling with 1-second live aircraft motion, automatic GitHub update prompts on launch, and a streamlined Features Guide."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.12.2",
                    date = "App-Theme Adaptive Radar & Release Sync",
                    highlights = listOf(
                        "Flight Radar (inline & fullscreen) and Live Map adapted dynamically to app themes and display modes alongside radar presets."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.12.1",
                    date = "Flight Radar Map Themes & Live Visuals",
                    highlights = listOf(
                        "Added selectable Flight Radar & Live Map themes: Auto, Dark Radar, Cyan Night, Monochrome, Amber HUD, ATC Green, Day Chart, Satellite, Terrain, and Street.",
                        "Synchronized your chosen radar theme across the inline Flight Radar map, fullscreen radar dialog, and the dedicated Live Map tab."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.12.0",
                    date = "Dark Radar, Crash Fix, Pricing & Compact Time",
                    highlights = listOf(
                        "Realistic dark Live Flight Radar with crisp white, heading-oriented aircraft icons and 1-second live position updates.",
                        "Fixed fast downward scrolling crash by deduplicating airport and flight list keys, and cleared tooltip text from 'Where to?'.",
                        "Calibrated regional and distance-based flight fare tiers across the Search panel and Results window.",
                        "Compacted the World Time banner and zone rows so 5+ world clocks appear together on one screen.",
                        "Restores your last selected theme and display mode immediately on launch, themes the Update Screen & Notes page, merges Check for Updates & Notes into one button, and removes the duplicate Widgets card."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.11.0",
                    date = "Search, Themes, Widgets & Fare Labels",
                    highlights = listOf(
                        "Redesigned theme picker with compact typography & color previews, Random Theme button, and expanded display modes.",
                        "Streamlined Settings, concise Features Guide, top-bar icon-only Widgets shortcut, and dot-matrix route radar.",
                        "Expanded global destinations including Antarctica, Greenland, Changzhou, and Wuxi with nearest-airport suggestions."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.6",
                    date = "Spring Morphs, Branch Connectors & Haptics",
                    highlights = listOf(
                        "Animated state changes across pages and cards using smooth bouncy spring transitions and size morphing instead of hard cuts.",
                        "Added subtle curved node-to-node Bézier connector lines branching from flight/radar/time destination queries directly into Convert Currency and Translate Locally cards.",
                        "Added tactile haptic feedback cues on button presses, voice activation, flight radar refreshes, and live currency FX syncs."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.5",
                    date = "UI Revamp & Live Open Map",
                    highlights = listOf(
                        "Revamped Flight Search with world map route arc, Round Trip/One Way switcher, stacked FROM/TO cards with vertical swap, 2x2 Depart/Return/Passengers/Class grid, 14-day dotted forecast chart, and Active Live Activity progress.",
                        "Added dedicated Live Map tab with Terrain, Satellite, and Street layers, aircraft radar overlays, and search.",
                        "Added smooth fade-in from right and fade-out to right animations across all popups, and cleaned up Settings theme headers."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.4",
                    date = "Streamlined Navigation",
                    highlights = listOf(
                        "Removed the redundant Settings tab from the bottom bar—Settings stays hidden and opens exclusively via the top-right Settings icon.",
                        "Added a top Back button inside Settings (plus top-icon toggle) to return directly to the Flights home page and hide Settings."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.3",
                    date = "Flights Search, 55 Currencies & Themes",
                    highlights = listOf(
                        "Route search in Flights with GPS-detected Source, Destination combo box, and Economy / Premium / Business / First Class fare estimates.",
                        "55 global currencies with searchable picker, FX markup estimator, quick conversion table, multi-currency compare, and central bank/banknote facts.",
                        "Curated visual themes plus bouncy tab transitions & zero sound effects.",
                        "Home-screen widgets for Flights, Currency Converter, and World Time, plus year-round global seasonal animations in the app title."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.2",
                    date = "Wavy Update, Flights & Translator",
                    highlights = listOf(
                        "Theme-adaptive wavy sinusoidal update progress screen with automatic update prompts.",
                        "Separate International & Domestic flight tabs, direct app booking launches, and lighter 10–15 MB release APK.",
                        "Smart Translate switching with auto-translate & speak when speech ends, plus Developer details in Settings."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.0",
                    date = "Bookings, Radar & Updates",
                    highlights = listOf(
                        "Dynamic location-aware Hotel, Cab & Food booking buttons adapting to your phone location.",
                        "UTC offset time zone grouping, unobstructed World Time search, and airport terminal & lounge details.",
                        "Hero jet left-to-right launch animation, automatic update checks with What's New popup, and one-tap APK sharing."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v2.0",
                    date = "Global Travel Hub",
                    highlights = listOf(
                        "Live Flight Radar map with telemetry, route progress, and Pin Live notifications.",
                        "GPS-detected timezone resolver and 10-category unit & currency converter hub.",
                        "Voice & fullscreen translator across 55+ languages with 14 frosted Liquid Glass themes."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v1.0",
                    date = "Initial Release",
                    highlights = listOf(
                        "Offline-first FX currency converter and Material 3 travel interface.",
                        "Lightweight local caching and zero-ads architecture."
                    )
                )
            }
            }
        }

        // Feedback & Improvements Card with Star Rating, Cache Storage & Owner Email Draft Popup
        item(key = "settings_feedback") {
            CollapsibleSectionCard(
                title = "Feedback & Improvements",
                subtitle = "Rate app, send ideas or bugs to developer",
                icon = Icons.Outlined.Feedback,
                expanded = expandFeedback,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("feedback")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_feedback_card"
            ) {
                val categories = listOf("Improvement", "Bug", "Idea")
                var starRating by remember { mutableStateOf(5) }
                var showEmailPopupDraft by remember { mutableStateOf(false) }
                var savedSuccessNotice by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Star Rating Picker
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Rate your WorldPulse experience:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (star in 1..5) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (star <= starRating) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            starRating = star
                                        }
                                        .testTag("feedback_star_$star"),
                                    contentColor = if (star <= starRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = androidx.compose.material.icons.Icons.Rounded.Star,
                                            contentDescription = "$star star rating",
                                            modifier = Modifier.size(20.dp),
                                            tint = if (star <= starRating) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$starRating / 5 Stars",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = feedbackCategory == cat,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    feedbackCategory = cat
                                },
                                label = { Text(cat, maxLines = 1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("feedback_chip_${cat.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = feedbackMessage,
                        onValueChange = { raw ->
                            feedbackMessage = raw.take(1000)
                            feedbackError = null
                            savedSuccessNotice = false
                        },
                        label = { Text("Share feedback or improvement ideas") },
                        placeholder = { Text("Describe what could be better or what feature you want next…") },
                        minLines = 3,
                        maxLines = 6,
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = feedbackError ?: if (savedSuccessNotice) "Saved to backend cache & ready!" else "To: kishore1101981@gmail.com",
                                    color = if (feedbackError != null) MaterialTheme.colorScheme.error else if (savedSuccessNotice) Color(0xFF4ADE80) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("${feedbackMessage.length}/1000")
                            }
                        },
                        isError = feedbackError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_feedback_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DistortionWaveOutlinedButton(
                            onClick = {
                                val trimmed = feedbackMessage.trim()
                                if (trimmed.isEmpty()) {
                                    feedbackError = "Enter feedback before copying."
                                } else {
                                    val cm = context.getSystemService(ClipboardManager::class.java)
                                    val fullText = "[$feedbackCategory] Rating: $starRating/5 Stars\nWorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})\n\n$trimmed"
                                    cm?.setPrimaryClip(ClipData.newPlainText("WorldPulse Feedback", fullText))
                                    Toast.makeText(context, "Feedback copied to clipboard", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_feedback_copy_button")
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy feedback", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }

                        DistortionWaveButton(
                            onClick = {
                                val trimmed = feedbackMessage.trim()
                                if (trimmed.length < 3) {
                                    feedbackError = "Please enter at least 3 characters."
                                    return@DistortionWaveButton
                                }
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                // Save feedback data in cache backend via DeveloperPreferences
                                com.example.update.DeveloperPreferences.saveFeedbackCache(
                                    context,
                                    starRating,
                                    feedbackCategory,
                                    trimmed
                                )
                                savedSuccessNotice = true
                                showEmailPopupDraft = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_feedback_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save & Email Owner")
                        }
                    }
                }

                // Owner Email Popup Draft Dialog
                if (showEmailPopupDraft) {
                    AlertDialog(
                        onDismissRequest = { showEmailPopupDraft = false },
                        title = {
                            Text(
                                text = "App Owner Email Popup Draft",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "To: kishore1101981@gmail.com",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                );
                                Text(
                                    text = "Subject: WorldPulse [$feedbackCategory] Feedback ($starRating/5 Stars)",
                                    style = MaterialTheme.typography.bodySmall
                                );
                                HorizontalDivider()
                                Text(
                                    text = buildString {
                                        append("Rating: $starRating / 5 Stars\n")
                                        append("Category: $feedbackCategory\n\n")
                                        append(feedbackMessage.trim())
                                        append("\n\n---\n")
                                        append("App: WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})\n")
                                        append("Developer: Kishore Kumar <kishore1101981@gmail.com>")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        confirmButton = {
                            DistortionWaveButton(
                                onClick = {
                                    showEmailPopupDraft = false
                                    val subject = "WorldPulse [$feedbackCategory] Feedback ($starRating/5 Stars)"
                                    val body = buildString {
                                        append("Rating: $starRating / 5 Stars\n")
                                        append("Category: $feedbackCategory\n\n")
                                        append(feedbackMessage.trim())
                                        append("\n\n---\n")
                                        append("App: WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                                    }
                                    val mailUri = Uri.parse(
                                        "mailto:kishore1101981@gmail.com" +
                                            "?subject=${Uri.encode(subject)}" +
                                            "&body=${Uri.encode(body)}"
                                    )
                                    val mailIntent = Intent(Intent.ACTION_SENDTO, mailUri)
                                    runCatching {
                                        context.startActivity(Intent.createChooser(mailIntent, "Send Owner Email Draft"))
                                    }.onFailure {
                                        Toast.makeText(context, "Draft cached successfully", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.testTag("owner_email_popup_send")
                            ) {
                                Text("Open in Gmail")
                            }
                        },
                        dismissButton = {
                            DistortionWaveTextButton(
                                onClick = { showEmailPopupDraft = false },
                                modifier = Modifier.testTag("owner_email_popup_dismiss")
                            ) {
                                Text("Close")
                            }
                        }
                    )
                }
            }
        }

        // Developer Details Card
        item(key = "settings_developer_details") {
            CollapsibleSectionCard(
                title = "Developer Details",
                subtitle = "Repository, contact & build info",
                icon = Icons.Outlined.Code,
                expanded = expandDeveloper,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("developer")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_developer_card"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "App developer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "App Developer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Built & maintained for WorldPulse",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                FeatureGuideRow(
                    icon = Icons.Outlined.Person,
                    title = "Kishore Kumar",
                    description = "Creator & Developer · WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            runCatching {
                                val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:kishore1101981@gmail.com"))
                                context.startActivity(mailIntent)
                            }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("developer_email_row"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = "Developer email",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Email",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "kishore1101981@gmail.com",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            runCatching {
                                val ghIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/kishore1101981/WorldPulse"))
                                context.startActivity(ghIntent)
                            }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("developer_github_row"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Code,
                        contentDescription = "Developer GitHub repository",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "GitHub Repository",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "github.com/kishore1101981/WorldPulse",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            }
        }
    }
    }
}

@Composable
private fun ChangelogVersionRow(
    version: String,
    date: String,
    highlights: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = version,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        highlights.forEach { bullet ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = bullet,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun FeatureGuideRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
        }
    }
}

private fun formatLastCheckedLabel(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Not checked yet"
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1L -> "Just now"
        mins < 60L -> "$mins min ago"
        mins < 1_440L -> "${mins / 60L} hr ago"
        else -> "${mins / 1_440L} day(s) ago"
    }
}
