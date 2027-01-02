package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppMode
import com.example.data.model.GroupInviteCodec
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AppUpgradeSummary
import com.example.ui.components.AppUpgradeTracker
import com.example.ui.components.BrandHeaderBar
import com.example.ui.components.DeveloperOptionsDialog
import com.example.ui.components.SettlementSheet
import com.example.ui.components.SplitPickerDialog
import com.example.ui.components.ThemeAnimatedBackdrop
import com.example.ui.components.ThumbModeRail
import com.example.ui.components.ThumbModeSwitcher
import com.example.ui.components.WhatsNewUpdatedDialog
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.data.remote.LiveRadarSession
import com.example.ui.screens.AppUpdateScreen
import com.example.ui.screens.ConvertModeScreen
import com.example.ui.screens.CreateGroupDialog
import com.example.ui.screens.FlightModeScreen
import com.example.ui.screens.HomeModeScreen
import com.example.ui.screens.JoinGroupDialog
import com.example.ui.screens.LiveMapScreen
import com.example.ui.screens.SettingsModeScreen
import com.example.ui.screens.SyncedLoadingScreen
import com.example.ui.screens.TranslateModeScreen
import com.example.ui.screens.WorldPulseSplashScreen
import com.example.ui.screens.WorldTimeScreen
import com.example.ui.theme.QuickPocketTheme
import com.example.ui.theme.ThemeLauncherIconManager
import com.example.ui.viewmodel.QuickPocketViewModel
import com.example.ui.viewmodel.UiEvent
import com.example.ui.components.DistortionWaveOutlinedButton
import com.example.ui.components.DistortionWaveTextButton

class MainActivity : ComponentActivity() {

    private val viewModel: QuickPocketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleDeepLink(intent?.data)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useLightMode = state.appearanceMode.isDarkOverride?.let { !it }
                ?: if (state.selectedTheme.isDarkPreferred) false else !systemDark
            QuickPocketTheme(
                themeOption = state.selectedTheme,
                useLightMode = useLightMode,
                appearanceMode = state.appearanceMode,
                fontOption = state.selectedFont
            ) {
                QuickPocketApp(viewModel = viewModel, useLightMode = useLightMode)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent.data)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumedForUpdate()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            viewModel.hideDeveloperOptionsOnExit()
            ThemeLauncherIconManager.applyIfNeeded(
                context = this,
                themeOption = viewModel.uiState.value.selectedTheme
            )
        }
    }
}

@Composable
private fun QuickPocketApp(
    viewModel: QuickPocketViewModel,
    useLightMode: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val context = LocalContext.current
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var showSyncedLoadingDemo by rememberSaveable { mutableStateOf(false) }
    var showWidgetsDialog by rememberSaveable { mutableStateOf(false) }
    var hapticsEnabled by remember {
        mutableStateOf(com.example.update.DeveloperPreferences.isHapticsEnabled(context))
    }
    val selectModeWithHaptic: (AppMode) -> Unit = { targetMode ->
        if (hapticsEnabled && targetMode != state.activeMode) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        viewModel.selectMode(targetMode)
    }
    var recentUpgradeSummary by remember {
        mutableStateOf<AppUpgradeSummary?>(AppUpgradeTracker.checkForRecentUpgrade(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onNotificationPermissionGranted()
        }
    }

    LaunchedEffect(Unit) {
        // Silently clear stale cache on fresh install or upgrade & permanently record this version for the Easter Egg timeline
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                com.example.update.DeveloperPreferences.runSilentCacheClearOnInstallIfNeeded(
                    context = context,
                    currentVersionCode = com.example.BuildConfig.VERSION_CODE
                )
                com.example.update.DeveloperPreferences.enforceStorageBudgetSilently(context = context)
                com.example.update.DeveloperPreferences.recordCurrentVersionIfNeeded(
                    context = context,
                    versionName = com.example.BuildConfig.VERSION_NAME,
                    versionCode = com.example.BuildConfig.VERSION_CODE
                )
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    BackHandler(enabled = state.activeMode != AppMode.HOME) {
        viewModel.selectMode(AppMode.HOME)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.HapticConfirm -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                is UiEvent.Announce -> view.announceForAccessibility(event.text)
                is UiEvent.Toast -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.undoExpenseId != null) "Undo" else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoExpenseId != null) {
                        viewModel.undoArchive(event.undoExpenseId)
                    }
                }
            }
        }
    }

    val themeOption = state.selectedTheme
    val toastFlowPhase = rememberLivingShimmerPhase(durationMillis = 5200)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 560.dp

        ThemeAnimatedBackdrop(
            themeOption = themeOption,
            isLightOverride = useLightMode
        )
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    val pillShape = RoundedCornerShape(percent = 50)
                    val primary = MaterialTheme.colorScheme.primary
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .widthIn(max = 460.dp)
                            .shadow(14.dp, pillShape, ambientColor = primary.copy(alpha = 0.28f), spotColor = primary.copy(alpha = 0.35f))
                            .livingFluidGlass(
                                shape = pillShape,
                                isLight = useLightMode,
                                accent = primary,
                                interiorAlpha = if (useLightMode) 0.72f else 0.56f,
                                borderWidth = 1.dp,
                                shimmerPhase = toastFlowPhase,
                                highlightBorder = true
                            )
                            .padding(
                                start = 14.dp,
                                end = if (data.visuals.actionLabel != null) 8.dp else 16.dp,
                                top = 10.dp,
                                bottom = 10.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(primary.copy(alpha = 0.18f))
                                .border(0.75.dp, primary.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        data.visuals.actionLabel?.let { actionLabel ->
                            DistortionWaveTextButton(onClick = { data.performAction() }) {
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = primary
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = state.activeMode != AppMode.SETTINGS && !isLandscapeCompact,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f),
                    exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.96f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ThumbModeSwitcher(
                            activeMode = state.activeMode,
                            onSelectMode = selectModeWithHaptic,
                            hiddenSections = state.hiddenSections,
                            modifier = Modifier.widthIn(max = 580.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            val maxContentWidth = if (isLandscapeCompact) 1040.dp else 600.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .then(
                        if (isLandscapeCompact) Modifier.navigationBarsPadding()
                        else Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                    )
            ) {
                AnimatedVisibility(
                    visible = isLandscapeCompact && state.activeMode != AppMode.SETTINGS,
                    enter = fadeIn(tween(180)) + slideInHorizontally { -it / 2 },
                    exit = fadeOut(tween(140)) + slideOutHorizontally { -it / 2 }
                ) {
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        ThumbModeRail(
                            activeMode = state.activeMode,
                            onSelectMode = selectModeWithHaptic,
                            hiddenSections = state.hiddenSections
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BrandHeaderBar(
                        themeOption = state.selectedTheme,
                        isLight = useLightMode,
                        isSettingsOpen = state.activeMode == AppMode.SETTINGS,
                        compactLandscape = isLandscapeCompact,
                        onOpenWidgets = { showWidgetsDialog = true },
                        onOpenSettings = {
                            if (state.activeMode == AppMode.SETTINGS) {
                                selectModeWithHaptic(AppMode.HOME)
                            } else {
                                selectModeWithHaptic(AppMode.SETTINGS)
                            }
                        },
                        onAppNameTap = viewModel::onAppNameTap,
                        onAppIconTripleTap = {
                            showSplash = true
                            selectModeWithHaptic(AppMode.HOME)
                        },
                        onVersionBadgeTap = viewModel::triggerOpeningEasterEgg,
                        modifier = Modifier.widthIn(max = maxContentWidth)
                    )

                val branchToConvert: (String) -> Unit = { code ->
                    viewModel.setForeignCurrency(code)
                    viewModel.selectMode(AppMode.CONVERT)
                }
                val branchToTranslate: (String) -> Unit = { targetCode ->
                    val src = if (state.sourceLang.equals(targetCode, ignoreCase = true) && !targetCode.equals("en", ignoreCase = true)) {
                        "en"
                    } else {
                        state.sourceLang
                    }
                    viewModel.setLanguages(src, targetCode)
                    viewModel.selectMode(AppMode.TRANSLATE)
                }

                val syncRouteTravelContext: (String, String, String) -> Unit = { currencyCode, src, tgt ->
                    if (currencyCode.isNotBlank()) {
                        viewModel.setForeignCurrency(currencyCode)
                    }
                    if (tgt.isNotBlank()) {
                        val effectiveSrc = if (src.isNotBlank() && !src.equals(tgt, ignoreCase = true)) {
                            src
                        } else if (state.sourceLang.equals(tgt, ignoreCase = true) && !tgt.equals("en", ignoreCase = true)) {
                            "en"
                        } else {
                            state.sourceLang
                        }
                        viewModel.setLanguages(effectiveSrc, tgt)
                    }
                }

                AnimatedContent(
                    targetState = state.activeMode,
                    transitionSpec = {
                        val movingRight = targetState.ordinal >= initialState.ordinal
                        val enterSlide = slideInHorizontally(
                            animationSpec = tween(durationMillis = 280, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) { width -> if (movingRight) (width * 0.24f).toInt() else -(width * 0.24f).toInt() }
                        val exitSlide = slideOutHorizontally(
                            animationSpec = tween(durationMillis = 220, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) { width -> if (movingRight) -(width * 0.16f).toInt() else (width * 0.16f).toInt() }
                        val enterScale = scaleIn(
                            initialScale = 0.94f,
                            animationSpec = tween(durationMillis = 280, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        )
                        val exitScale = scaleOut(
                            targetScale = 0.96f,
                            animationSpec = tween(durationMillis = 190)
                        )
                        ((enterSlide + enterScale + fadeIn(tween(240))) togetherWith
                            (exitSlide + exitScale + fadeOut(tween(170)))) using SizeTransform(
                            clip = true,
                            sizeAnimationSpec = { _, _ ->
                                tween(durationMillis = 240, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                            }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    label = "mode_canvas_smooth_shared_axis"
                ) { mode ->
                    when (mode) {
                        AppMode.HOME -> HomeModeScreen(
                            homeCurrency = state.homeCurrency,
                            foreignCurrency = state.foreignCurrency,
                            unitExchangeRate = state.unitExchangeRate,
                            rateSnapshot = state.rateSnapshot,
                            isSyncingRates = state.isSyncingRates,
                            sourceLang = state.sourceLang,
                            targetLang = state.targetLang,
                            onSelectMode = selectModeWithHaptic,
                            onSwapCurrencies = viewModel::swapCurrencies,
                            onRefreshRates = viewModel::manualRefreshRates,
                            onOpenCurrency = branchToConvert,
                            onOpenTranslate = branchToTranslate,
                            onOpenFlightSearchWithQuery = { originIata, destIata ->
                                LiveRadarSession.update { snap ->
                                    snap.copy(
                                        searchOriginIata = originIata ?: snap.searchOriginIata,
                                        searchDestIata = destIata ?: snap.searchDestIata,
                                        searchPrefillNonce = System.currentTimeMillis(),
                                        expandSearchSection = true,
                                        expandFlightDetailsSection = false,
                                        expandArrivalsSection = false,
                                        expandIntlDeparturesSection = false,
                                        expandBookingsSection = false,
                                        expandAirportGuideSection = false
                                    )
                                }
                                viewModel.selectMode(AppMode.FLIGHTS)
                            },
                            hiddenSections = state.hiddenSections
                        )

                        AppMode.FLIGHTS -> FlightModeScreen(
                            activeTheme = state.selectedTheme,
                            onOpenLiveMap = { viewModel.selectMode(AppMode.LIVE_MAP) },
                            onBranchToConvert = branchToConvert,
                            onBranchToTranslate = branchToTranslate,
                            onSyncRouteContext = syncRouteTravelContext
                        )

                        AppMode.LIVE_MAP -> LiveMapScreen(
                            onBranchToConvert = branchToConvert,
                            onBranchToTranslate = branchToTranslate
                        )

                        AppMode.COMPASS -> {
                            androidx.activity.compose.BackHandler {
                                viewModel.selectMode(AppMode.HOME)
                            }
                            com.example.ui.screens.CompassModeScreen()
                        }

                        AppMode.TIME -> WorldTimeScreen(
                            onBranchToConvert = branchToConvert,
                            onBranchToTranslate = branchToTranslate
                        )

                        AppMode.CONVERT -> ConvertModeScreen(
                            inputText = state.calculatorInput,
                            foreignCurrency = state.foreignCurrency,
                            homeCurrency = state.homeCurrency,
                            convertedHomeAmount = state.calculatorConvertedHome,
                            unitRate = state.unitExchangeRate,
                            rateSnapshot = state.rateSnapshot,
                            isSyncing = state.isSyncingRates,
                            splitEnabled = state.convertSplitEnabled,
                            onKeypadTap = viewModel::onKeypadTap,
                            onSwapCurrencies = viewModel::swapCurrencies,
                            onSelectForeignCurrency = viewModel::setForeignCurrency,
                            onSelectHomeCurrency = viewModel::setHomeCurrency,
                            onRefreshRates = viewModel::manualRefreshRates,
                            onToggleSplit = viewModel::toggleConvertSplit,
                            onLogAsExpense = viewModel::logConvertedExpense
                        )

                        AppMode.TRANSLATE -> TranslateModeScreen(
                            sourceLang = state.sourceLang,
                            targetLang = state.targetLang,
                            inputText = state.translateInput,
                            translatedOutput = state.translatedOutput,
                            translatedTransliteration = state.translatedTransliteration,
                            translationEngineLabel = state.translationEngineLabel,
                            isTranslating = state.isTranslating,
                            isSourceModelReady = state.isSourceModelReady,
                            isDownloadingModel = state.isDownloadingModel,
                            installedPacks = state.installedLanguagePacks,
                            downloadingPackProgress = state.downloadingPackProgress,
                            isOfflinePacksVisible = state.isOfflinePacksDialogVisible,
                            isListeningVoice = state.isListeningVoice,
                            isFullscreenVisible = state.isFullscreenTranslationVisible,
                            onInputChange = viewModel::onTranslateInputChange,
                            onSelectLanguages = viewModel::setLanguages,
                            onSwapLanguages = viewModel::swapLanguages,
                            onDownloadPack = viewModel::downloadCurrentLanguagePack,
                            onDownloadLanguagePack = viewModel::downloadLanguagePack,
                            onDeleteLanguagePack = viewModel::deleteLanguagePack,
                            onStartVoiceInput = { holdMode, fromTargetSpeaker -> viewModel.startVoiceTranslateInput(holdMode, fromTargetSpeaker) },
                            onFinishVoiceInput = viewModel::finishVoiceTranslateInput,
                            onSpeak = viewModel::speakTranslation,
                            onSetFullscreenVisible = viewModel::setFullscreenTranslationVisible,
                            modifier = Modifier.padding(top = 12.dp)
                        )

                        AppMode.SETTINGS -> SettingsModeScreen(
                            homeCurrency = state.homeCurrency,
                            foreignCurrency = state.foreignCurrency,
                            rateSnapshot = state.rateSnapshot,
                            selectedTheme = state.selectedTheme,
                            appearanceMode = state.appearanceMode,
                            isCheckingUpdates = state.isCheckingUpdates,
                            autoUpdateEnabled = state.autoUpdateEnabled,
                            lastUpdateCheckMillis = state.lastUpdateCheckMillis,
                            isSyncingRates = state.isSyncingRates,
                            onSelectHome = viewModel::setHomeCurrency,
                            onSelectForeign = viewModel::setForeignCurrency,
                            onSelectTheme = viewModel::selectTheme,
                            onPickRandomTheme = viewModel::pickRandomTheme,
                            onSelectAppearanceMode = viewModel::selectAppearanceMode,
                            onToggleAutoUpdate = viewModel::toggleAutoUpdate,
                            onCheckUpdates = viewModel::checkForUpdatesManually,
                            onOpenUpdateInfo = viewModel::openUpdateInfoScreen,
                            onRefreshRates = viewModel::manualRefreshRates,
                            hapticsEnabled = hapticsEnabled,
                            onToggleHaptics = { enabled ->
                                hapticsEnabled = enabled
                                com.example.update.DeveloperPreferences.setHapticsEnabled(context, enabled)
                            },
                            onBack = { selectModeWithHaptic(AppMode.HOME) }
                        )
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(520))
        ) {
            WorldPulseSplashScreen(
                onFinish = { showSplash = false }
            )
        }

        AnimatedVisibility(
            visible = state.isOpeningEasterEggVisible,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(320))
        ) {
            com.example.ui.screens.VersionTimelineEasterEggScreen(
                onClose = viewModel::dismissOpeningEasterEgg,
                onOpenStructureEditor = viewModel::openStructureEditor,
                onGoHome = {
                    viewModel.dismissOpeningEasterEgg()
                    selectModeWithHaptic(AppMode.HOME)
                }
            )
        }
    }

    if (state.isSettlementSheetVisible) {
        val activeGroup = state.activeGroup
        val shareableLink = if (activeGroup != null && !activeGroup.isPersonal) {
            GroupInviteCodec.buildJoinLink(activeGroup)
        } else {
            ""
        }
        SettlementSheet(
            memberContacts = state.effectiveMemberContacts,
            transfers = state.settlementTransfers,
            totalSplitSpend = state.totalSplitSpend,
            homeCurrency = state.homeCurrency,
            summaryText = state.settlementSummaryText,
            monthEndAutoEnabled = state.monthEndAutoEnabled,
            nextMonthEndLabel = state.nextMonthEndLabel,
            isExporting = state.isExportingReport,
            onAddMember = viewModel::addGroupMember,
            onRemoveMember = viewModel::removeGroupMember,
            onExportPdf = { viewModel.exportActiveGroupPdf() },
            onExportExcel = { viewModel.exportActiveGroupExcel() },
            onEmailMembers = { viewModel.sendMonthlyReportEmail() },
            onSendMemberWhatsApp = { contact -> viewModel.sendMemberWhatsApp(contact) },
            onToggleMonthEnd = viewModel::toggleMonthEndSchedule,
            onDismiss = { viewModel.setSettlementSheetVisible(false) },
            groupName = activeGroup?.name ?: "Group",
            joinCode = activeGroup?.joinCode.orEmpty(),
            joinLink = shareableLink
        )
    }


    if (state.isAddExpenseDialogVisible) {
        AddExpenseDialog(
            homeCurrency = state.homeCurrency,
            foreignCurrency = state.foreignCurrency,
            groupMembers = state.effectiveGroupMembers,
            onAdd = viewModel::addCustomExpense,
            onDismiss = { viewModel.setAddExpenseDialogVisible(false) }
        )
    }

    if (state.isCreateGroupDialogVisible) {
        CreateGroupDialog(
            defaultCurrency = state.homeCurrency,
            onCreate = viewModel::createGroup,
            onDismiss = { viewModel.setCreateGroupDialogVisible(false) }
        )
    }

    if (state.isJoinGroupDialogVisible) {
        JoinGroupDialog(
            initialInput = state.prefillJoinInput,
            onJoin = viewModel::joinGroup,
            onDismiss = { viewModel.setJoinGroupDialogVisible(false) }
        )
    }

    state.splitTargetExpense?.let { target ->
        SplitPickerDialog(
            expense = target,
            allMembers = state.effectiveGroupMembers,
            onConfirm = { participants -> viewModel.saveCustomSplit(target, participants) },
            onDismiss = { viewModel.toggleSplitParticipantDialog(null) }
        )
    }

    if (state.isDeveloperOptionsVisible && state.isDeveloperOptionsUnlocked) {
        DeveloperOptionsDialog(
            selectedFont = state.selectedFont,
            onSelectFont = viewModel::selectFont,
            onClearCache = viewModel::clearAppCache,
            onClearAppData = viewModel::clearAuxiliaryAppData,
            onOpenEasterEgg = viewModel::triggerOpeningEasterEgg,
            onOpenSyncedLoadingDemo = {
                viewModel.dismissDeveloperOptions()
                showSyncedLoadingDemo = true
            },
            onOpenStructureEditor = viewModel::openStructureEditor,
            onDismiss = viewModel::dismissDeveloperOptions
        )
    }

    if (state.isStructureEditorVisible) {
        com.example.ui.components.AppStructureEditorDialog(
            hiddenSections = state.hiddenSections,
            onUpdateHiddenSections = viewModel::updateHiddenSections,
            onDismiss = viewModel::dismissStructureEditor
        )
    }

    if (showSyncedLoadingDemo) {
        BackHandler { showSyncedLoadingDemo = false }
        SyncedLoadingScreen(
            onSyncComplete = { /* Keep complete state visible until closed or replayed */ },
            onClose = { showSyncedLoadingDemo = false }
        )
    }

    if (showWidgetsDialog) {
        AlertDialog(
            onDismissRequest = { showWidgetsDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Widgets,
                    contentDescription = "Home Screen Widgets",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Home Screen Widgets",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pin a live widget to your home screen:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DistortionWaveOutlinedButton(
                            onClick = {
                                com.example.widget.WorldPulseWidgetHelper.requestPinWidget(
                                    context,
                                    com.example.widget.FlightWidgetProvider::class.java
                                )
                                showWidgetsDialog = false
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("widgets_pin_flight")
                        ) {
                            Icon(Icons.Outlined.Flight, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Flight", maxLines = 1)
                        }
                        DistortionWaveOutlinedButton(
                            onClick = {
                                com.example.widget.WorldPulseWidgetHelper.requestPinWidget(
                                    context,
                                    com.example.widget.OverheadFlightWidgetProvider::class.java
                                )
                                showWidgetsDialog = false
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("widgets_pin_overhead")
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Overhead", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DistortionWaveOutlinedButton(
                            onClick = {
                                com.example.widget.WorldPulseWidgetHelper.requestPinWidget(
                                    context,
                                    com.example.widget.CurrencyWidgetProvider::class.java
                                )
                                showWidgetsDialog = false
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("widgets_pin_fx")
                        ) {
                            Icon(Icons.Outlined.CurrencyExchange, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("FX", maxLines = 1)
                        }
                        DistortionWaveOutlinedButton(
                            onClick = {
                                com.example.widget.WorldPulseWidgetHelper.requestPinWidget(
                                    context,
                                    com.example.widget.WorldTimeWidgetProvider::class.java
                                )
                                showWidgetsDialog = false
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("widgets_pin_time")
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Time", maxLines = 1)
                        }
                    }
                }
            },
            confirmButton = {
                DistortionWaveTextButton(onClick = { showWidgetsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    val pendingRelease = state.availableRelease
    val isShowingUpdatePrompt = !showSplash && state.isUpdateScreenVisible && pendingRelease != null
    if (isShowingUpdatePrompt) {
        AppUpdateScreen(
            release = pendingRelease,
            stage = state.updateStage,
            themeOption = state.selectedTheme,
            isCheckingUpdates = state.isCheckingUpdates,
            statusHint = state.updateStatusHint,
            onPrimaryAction = viewModel::onUpdatePrimaryAction,
            onDismiss = viewModel::dismissUpdateScreen,
            onDownloadInBrowser = viewModel::openUpdateInBrowser,
            onGoHome = {
                viewModel.dismissUpdateScreen()
                selectModeWithHaptic(AppMode.HOME)
            }
        )
    }

    val upgradeSummary = recentUpgradeSummary
    if (!showSplash && !isShowingUpdatePrompt && upgradeSummary != null) {
        WhatsNewUpdatedDialog(
            summary = upgradeSummary,
            onClose = {
                AppUpgradeTracker.markCurrentVersionSeen(context)
                recentUpgradeSummary = null
            }
        )
    }
}
