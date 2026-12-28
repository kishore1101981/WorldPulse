package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.camera.core.ImageProxy
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppMode
import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.GroupEntity
import com.example.data.model.LanguageOption
import com.example.data.model.MemberContact
import com.example.data.model.RateSnapshot
import com.example.data.model.ScannedItem
import com.example.data.model.SettlementTransfer
import com.example.data.repository.QuickPocketRepository
import com.example.data.settlement.SettlementCalculator
import com.example.engine.OfflineLanguagePackManager
import com.example.engine.OfflinePackInfo
import com.example.engine.OnDeviceTranslatorEngine
import com.example.engine.PriceParser
import com.example.engine.SmartScannerPipeline
import com.example.engine.VoiceSpeechHelper
import com.example.export.MonthEndReportScheduler
import com.example.export.ReportExporter
import com.example.ui.components.BrandLogoModel
import com.example.ui.screens.AppUpdateStage
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.AppearanceMode
import com.example.update.AppUpdateNotifier
import com.example.update.DeveloperPreferences
import com.example.update.EasterEggAnimOption
import com.example.update.EasterEggSoundOption
import com.example.update.OverheadFlightAlertManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Immutable UI state for QuickPocket's unified ColorOS 17 glass workspace.
 */
data class QuickPocketUiState(
    val activeMode: AppMode = AppMode.FLIGHTS,
    val groups: List<GroupEntity> = emptyList(),
    val activeGroupId: Long = 0L,
    val expenses: List<ExpenseEntity> = emptyList(),
    val allExpenses: List<ExpenseEntity> = emptyList(),
    val dailyTotal: Double = 0.0,
    val homeCurrency: String = CurrencyMeta.DEFAULT_HOME_CURRENCY,
    val foreignCurrency: String = CurrencyMeta.DEFAULT_FOREIGN_CURRENCY,
    val rateSnapshot: RateSnapshot = RateSnapshot(
        ratesFromUsd = CurrencyMeta.defaultRatesFromUsd,
        updatedAtMillis = 0L,
        isLive = false,
        sourceLabel = "Offline fallback"
    ),
    val isSyncingRates: Boolean = false,
    // Convert mode state
    val calculatorInput: String = "100",
    val convertSplitEnabled: Boolean = false,
    // Translate mode state
    val sourceLang: String = "hi",
    val targetLang: String = "en",
    val translateInput: String = "",
    val translatedOutput: String = "",
    val translatedTransliteration: String = "",
    val translationEngineLabel: String = "",
    val isTranslating: Boolean = false,
    val isSourceModelReady: Boolean = false,
    val isDownloadingModel: Boolean = false,
    val installedLanguagePacks: Map<String, OfflinePackInfo> = emptyMap(),
    val downloadingPackProgress: Map<String, Int> = emptyMap(),
    val isOfflinePacksDialogVisible: Boolean = false,
    val isFullscreenTranslationVisible: Boolean = false,
    val isListeningVoice: Boolean = false,
    // Scan mode state
    val isScanFrozen: Boolean = false,
    val isScanningFrame: Boolean = false,
    val scannedItems: List<ScannedItem> = emptyList(),
    val scanStatusMessage: String? = null,
    // Sheets & dialogs
    val isSettlementSheetVisible: Boolean = false,
    val isSettingsDialogVisible: Boolean = false,
    val isAddExpenseDialogVisible: Boolean = false,
    val isCreateGroupDialogVisible: Boolean = false,
    val isJoinGroupDialogVisible: Boolean = false,
    val selectedTheme: AppThemeOption = AppThemeOption.MATERIAL_YOU,
    val selectedFont: AppFontOption = AppFontOption.DEFAULT_THEME,
    val appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    val selectedLogoModel: BrandLogoModel = BrandLogoModel.MODEL_4_KINETIC_HALO,
    val isSecretThemeUnlocked: Boolean = false,
    val logoTapCount: Int = 0,
    val logoTapTarget: Int = 3,
    val isDeveloperOptionsUnlocked: Boolean = false,
    val isDeveloperOptionsVisible: Boolean = false,
    val easterEggSound: EasterEggSoundOption = EasterEggSoundOption.SILENT,
    val easterEggAnim: EasterEggAnimOption = EasterEggAnimOption.ALTERNATING_HORIZON,
    val isEvolutionEasterEggVisible: Boolean = false,
    val monthEndAutoEnabled: Boolean = true,
    val nextMonthEndLabel: String = MonthEndReportScheduler.formatNextTriggerLabel(),
    val isExportingReport: Boolean = false,
    val splitTargetExpense: ExpenseEntity? = null,
    val lastArchivedExpenseId: Long? = null,
    // In-app update experience
    val availableRelease: AppUpdateNotifier.ReleaseInfo? = null,
    val isUpdateScreenVisible: Boolean = false,
    val updateStage: AppUpdateStage = AppUpdateStage.Ready,
    val isCheckingUpdates: Boolean = false,
    val updateStatusHint: String? = null,
    val autoUpdateEnabled: Boolean = true,
    val lastUpdateCheckMillis: Long = 0L,
    val prefillJoinInput: String = ""
) {
    val activeGroup: GroupEntity?
        get() = groups.firstOrNull { it.id == activeGroupId } ?: groups.firstOrNull()

    val effectiveGroupMembers: List<String>
        get() = activeGroup?.members ?: listOf("You")

    val effectiveMemberContacts: List<MemberContact>
        get() = activeGroup?.memberContacts ?: listOf(MemberContact(name = "You"))

    val isCurrentTrackerPersonal: Boolean
        get() = activeGroup?.isPersonal == true

    /** Active non-archived expenses scoped to the currently selected tracker/group. */
    val activeGroupExpenses: List<ExpenseEntity>
        get() {
            val targetId = activeGroup?.id ?: return expenses
            return expenses.filter { it.groupId == targetId }
        }

    /** All expenses (incl. archived) for accurate balance settlement of the active group. */
    val activeGroupAllExpenses: List<ExpenseEntity>
        get() {
            val targetId = activeGroup?.id ?: return allExpenses
            return allExpenses.filter { it.groupId == targetId }
        }

    val activeGroupTotalSpend: Double
        get() = activeGroupAllExpenses.sumOf { it.homeAmount }

    val calculatorForeignAmount: Double
        get() = calculatorInput.toDoubleOrNull() ?: 0.0

    val calculatorConvertedHome: Double
        get() = QuickPocketRepository.convert(
            amount = calculatorForeignAmount,
            fromCurrency = foreignCurrency,
            toCurrency = homeCurrency,
            ratesFromUsd = rateSnapshot.ratesFromUsd
        )

    val unitExchangeRate: Double
        get() = QuickPocketRepository.convert(
            amount = 1.0,
            fromCurrency = foreignCurrency,
            toCurrency = homeCurrency,
            ratesFromUsd = rateSnapshot.ratesFromUsd
        )

    val settlementTransfers: List<SettlementTransfer>
        get() {
            val group = activeGroup ?: return emptyList()
            if (group.isPersonal) return emptyList()
            return SettlementCalculator.computeTransfers(
                expenses = activeGroupAllExpenses,
                defaultGroup = group.members,
                homeCurrency = homeCurrency
            )
        }

    val totalSplitSpend: Double
        get() = activeGroupAllExpenses.filter { it.isSplit }.sumOf { it.homeAmount }

    val settlementSummaryText: String
        get() {
            val title = activeGroup?.name ?: "Trip Split"
            val base = SettlementCalculator.formatSummaryText(
                transfers = settlementTransfers,
                totalSplitSpend = totalSplitSpend,
                homeCurrency = homeCurrency
            )
            return "$title\n$base"
        }

    fun groupBalanceForYou(group: GroupEntity): Double {
        if (group.isPersonal) return 0.0
        val groupExp = allExpenses.filter { it.groupId == group.id }
        val balances = SettlementCalculator.computeBalances(groupExp, group.members)
        return balances["You"] ?: 0.0
    }

    fun groupTotalSpend(groupId: Long): Double =
        allExpenses.filter { it.groupId == groupId }.sumOf { it.homeAmount }

    fun groupExpenseCount(groupId: Long): Int =
        allExpenses.count { it.groupId == groupId }
}

sealed interface UiEvent {
    data class Toast(val message: String, val undoExpenseId: Long? = null) : UiEvent
    data class Announce(val text: String) : UiEvent
    data object HapticConfirm : UiEvent
}

class QuickPocketViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuickPocketRepository.getInstance(application)
    private val offlinePackManager = OfflineLanguagePackManager(application)
    private val translatorEngine = OnDeviceTranslatorEngine(offlinePackManager)
    private val scannerPipeline = SmartScannerPipeline(translatorEngine)
    private val speechHelper = VoiceSpeechHelper(application)

    private val _uiState = MutableStateFlow(QuickPocketUiState())
    val uiState: StateFlow<QuickPocketUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var translateDebounceJob: Job? = null
    private var dismissedUpdateTagInSession: String? = null

    init {
        val autoEnabled = AppUpdateNotifier.isAutoUpdateEnabled(getApplication())
        val lastCheckMs = AppUpdateNotifier.getLastCheckMillis(getApplication())
        val initialTheme = AppThemeOption.fromId(repository.getSavedThemeIdSync())
        val initialMode = AppearanceMode.fromId(repository.getSavedAppearanceModeSync())
        val initialFont = AppFontOption.fromId(DeveloperPreferences.getFontId(getApplication()))
        val initialEeSound = DeveloperPreferences.getEasterEggSound(getApplication())
        val initialEeAnim = DeveloperPreferences.getEasterEggAnim(getApplication())
        _uiState.update {
            it.copy(
                selectedTheme = initialTheme,
                selectedFont = initialFont,
                appearanceMode = initialMode,
                easterEggSound = initialEeSound,
                easterEggAnim = initialEeAnim,
                autoUpdateEnabled = autoEnabled,
                lastUpdateCheckMillis = lastCheckMs
            )
        }
        viewModelScope.launch {
            repository.ensureDefaultPersonalGroup(CurrencyMeta.DEFAULT_HOME_CURRENCY)
        }
        observeLocalStreams()
        refreshRates()
        refreshOfflinePacks()
        if (autoEnabled) {
            AppUpdateNotifier.schedulePeriodicChecks(getApplication())
        }
        OverheadFlightAlertManager.schedulePeriodicChecks(getApplication())
        viewModelScope.launch {
            var newer = AppUpdateNotifier.checkAndNotify(
                getApplication(),
                forceCheck = true,
                preDownload = false
            )
            if (newer == null) {
                kotlinx.coroutines.delay(2_500L)
                newer = AppUpdateNotifier.checkAndNotify(
                    getApplication(),
                    forceCheck = true,
                    preDownload = false
                )
            }
            val checkedAt = AppUpdateNotifier.getLastCheckMillis(getApplication())
            _uiState.update { it.copy(lastUpdateCheckMillis = checkedAt) }
            if (newer != null) {
                presentDetectedUpdate(newer, showScreen = true, forceShow = true)
            }
        }
    }

    private fun observeLocalStreams() {
        viewModelScope.launch {
            combine(
                repository.groupsFlow,
                repository.activeGroupIdFlow,
                repository.activeExpensesFlow,
                repository.allExpensesFlow,
                repository.observeDailyTotal()
            ) { groups, activeId, activeExp, allExp, daily ->
                Pair(groups to activeId, Triple(activeExp, allExp, daily))
            }.collect { (groupData, expenseData) ->
                val (groups, activeId) = groupData
                val (activeExp, allExp, daily) = expenseData
                val resolvedActiveId = when {
                    groups.any { it.id == activeId } -> activeId
                    groups.isNotEmpty() -> groups.first().id
                    else -> 0L
                }
                _uiState.update {
                    it.copy(
                        groups = groups,
                        activeGroupId = resolvedActiveId,
                        expenses = activeExp,
                        allExpenses = allExp,
                        dailyTotal = daily
                    )
                }
            }
        }

        viewModelScope.launch {
            combine(
                repository.homeCurrencyFlow,
                repository.foreignCurrencyFlow,
                repository.sourceLangFlow,
                repository.targetLangFlow,
                repository.rateSnapshotFlow
            ) { home, foreign, srcLang, dstLang, rates ->
                Pair(listOf(home, foreign, srcLang, dstLang), rates)
            }.collect { (values, rates) ->
                val srcLang = values[2]
                _uiState.update {
                    it.copy(
                        homeCurrency = values[0],
                        foreignCurrency = values[1],
                        sourceLang = srcLang,
                        targetLang = values[3],
                        rateSnapshot = rates
                    )
                }
                val foreignPerUsd = rates.ratesFromUsd[values[1].uppercase()] ?: 1.0
                val homePerUsd = rates.ratesFromUsd[values[0].uppercase()] ?: 1.0
                val unitRate = if (foreignPerUsd > 0.0) homePerUsd / foreignPerUsd else 1.0
                com.example.widget.WidgetDataBridge.saveCurrencyRate(
                    context = getApplication(),
                    foreignCode = values[1],
                    homeCode = values[0],
                    unitRate = unitRate,
                    sourceLabel = rates.sourceLabel
                )
                checkTranslationModelReady(srcLang)
            }
        }

        viewModelScope.launch {
            combine(
                repository.appThemeFlow,
                repository.appearanceModeFlow,
                repository.secretUnlockedFlow,
                repository.monthEndAutoEnabledFlow
            ) { themeId, modeId, unlocked, monthEndEnabled ->
                listOf(themeId, modeId, unlocked, monthEndEnabled)
            }.collect { values ->
                val themeId = values[0] as String
                val modeId = values[1] as String
                val unlocked = values[2] as Boolean
                val monthEndEnabled = values[3] as Boolean
                _uiState.update {
                    it.copy(
                        selectedTheme = AppThemeOption.fromId(themeId),
                        appearanceMode = AppearanceMode.fromId(modeId),
                        isSecretThemeUnlocked = unlocked,
                        monthEndAutoEnabled = monthEndEnabled,
                        nextMonthEndLabel = MonthEndReportScheduler.formatNextTriggerLabel()
                    )
                }
                if (monthEndEnabled) {
                    MonthEndReportScheduler.schedule(getApplication())
                } else {
                    MonthEndReportScheduler.cancel(getApplication())
                }
            }
        }
    }

    fun selectTheme(option: AppThemeOption) {
        viewModelScope.launch {
            repository.setAppTheme(option.id)
        }
    }

    fun pickRandomTheme() {
        val randomTheme = AppThemeOption.entries.random()
        selectTheme(randomTheme)
    }

    private var lastAppNameTapMs: Long = 0L

    fun onAppNameTap() {
        val now = System.currentTimeMillis()
        val elapsed = now - lastAppNameTapMs
        lastAppNameTapMs = now

        val baseCount = if (elapsed > 2_500L) 0 else _uiState.value.logoTapCount
        val nextCount = baseCount + 1
        val target = _uiState.value.logoTapTarget

        if (nextCount >= target) {
            lastAppNameTapMs = 0L
            _uiState.update {
                it.copy(
                    logoTapCount = 0,
                    isSecretThemeUnlocked = true,
                    isDeveloperOptionsUnlocked = true,
                    isDeveloperOptionsVisible = true
                )
            }
            _events.tryEmit(UiEvent.HapticConfirm)
            viewModelScope.launch {
                repository.unlockSecretTheme()
            }
        } else {
            _uiState.update { it.copy(logoTapCount = nextCount) }
            val remaining = target - nextCount
            if (remaining == 1) {
                _events.tryEmit(
                    UiEvent.Toast("1 more tap on WorldPulse to open Developer Options")
                )
            }
        }
    }

    fun dismissDeveloperOptions() {
        lastAppNameTapMs = 0L
        _uiState.update {
            it.copy(
                logoTapCount = 0,
                isDeveloperOptionsUnlocked = false,
                isDeveloperOptionsVisible = false
            )
        }
    }

    fun hideDeveloperOptionsOnExit() {
        lastAppNameTapMs = 0L
        _uiState.update {
            it.copy(
                logoTapCount = 0,
                isDeveloperOptionsUnlocked = false,
                isDeveloperOptionsVisible = false
            )
        }
    }

    fun selectFont(option: AppFontOption) {
        DeveloperPreferences.setFontId(getApplication(), option.id)
        _uiState.update { it.copy(selectedFont = option) }
        _events.tryEmit(UiEvent.HapticConfirm)
    }

    fun selectEasterEggSound(option: EasterEggSoundOption) {
        DeveloperPreferences.setEasterEggSound(getApplication(), option)
        _uiState.update { it.copy(easterEggSound = option) }
        _events.tryEmit(UiEvent.HapticConfirm)
    }

    fun selectEasterEggAnim(option: EasterEggAnimOption) {
        DeveloperPreferences.setEasterEggAnim(getApplication(), option)
        _uiState.update { it.copy(easterEggAnim = option) }
        _events.tryEmit(UiEvent.HapticConfirm)
    }

    fun clearAppCache() {
        val freedBytes = DeveloperPreferences.clearAppCache(getApplication())
        _events.tryEmit(UiEvent.HapticConfirm)
        _events.tryEmit(
            UiEvent.Toast("Cleared cache (${DeveloperPreferences.formatBytes(freedBytes)} freed)")
        )
    }

    fun clearAuxiliaryAppData() {
        DeveloperPreferences.clearAuxiliaryAppData(getApplication())
        _uiState.update {
            it.copy(
                selectedFont = AppFontOption.DEFAULT_THEME,
                easterEggSound = EasterEggSoundOption.SILENT,
                easterEggAnim = EasterEggAnimOption.ALTERNATING_HORIZON
            )
        }
        _events.tryEmit(UiEvent.HapticConfirm)
        _events.tryEmit(UiEvent.Toast("Cleared cache & temporary app data"))
    }

    fun triggerEvolutionEasterEgg() {
        _uiState.update {
            it.copy(
                logoTapCount = 0,
                isSecretThemeUnlocked = true,
                isDeveloperOptionsUnlocked = false,
                isDeveloperOptionsVisible = false,
                isEvolutionEasterEggVisible = true
            )
        }
        _events.tryEmit(UiEvent.HapticConfirm)
        viewModelScope.launch {
            repository.unlockSecretTheme()
        }
    }

    fun dismissEvolutionEasterEgg() {
        _uiState.update { it.copy(isEvolutionEasterEggVisible = false, logoTapCount = 0) }
    }

    fun selectAppearanceMode(mode: AppearanceMode) {
        viewModelScope.launch {
            repository.setAppearanceMode(mode.id)
        }
    }

    fun onBrandLogoTap() {
        _events.tryEmit(UiEvent.HapticConfirm)
    }

    fun selectMode(mode: AppMode) {
        _uiState.update { it.copy(activeMode = mode) }
        when (mode) {
            AppMode.CONVERT -> refreshRates() // Always pull live real-time FX when opening Convert
            else -> Unit
        }
    }

    private fun prepareOcrModule() {
        viewModelScope.launch {
            val ready = scannerPipeline.ensureOcrModuleReady(getApplication())
            if (!ready) {
                _uiState.update { state ->
                    if (state.scanStatusMessage == null && state.scannedItems.isEmpty()) {
                        state.copy(scanStatusMessage = "Downloading on-device OCR module…")
                    } else state
                }
            }
        }
    }

    fun handleDeepLink(uri: Uri?) {
        if (uri == null) return
        val host = uri.host ?: return
        val path = uri.path.orEmpty()
        when {
            host.equals("mode", ignoreCase = true) -> {
                val modeKey = uri.pathSegments.firstOrNull()
                if (modeKey.equals("update", ignoreCase = true)) {
                    val autoInstall = uri.getQueryParameter("auto") == "1"
                    openUpdateScreenFromNotification(autoInstall = autoInstall)
                } else {
                    selectMode(AppMode.fromKey(modeKey))
                }
            }
            host.equals("join", ignoreCase = true) ||
                (host.equals("worldpulse.app", ignoreCase = true) && path.startsWith("/join", ignoreCase = true)) -> {
                val codeParam = uri.getQueryParameter("code").orEmpty().ifBlank { uri.toString() }
                _uiState.update {
                    it.copy(
                        activeMode = AppMode.FLIGHTS,
                        prefillJoinInput = codeParam,
                        isJoinGroupDialogVisible = true
                    )
                }
            }
        }
    }

    fun toggleAutoUpdate(enabled: Boolean) {
        AppUpdateNotifier.setAutoUpdateEnabled(getApplication(), enabled)
        _uiState.update { it.copy(autoUpdateEnabled = enabled) }
        _events.tryEmit(UiEvent.HapticConfirm)
        if (enabled) {
            _events.tryEmit(UiEvent.Toast("Auto-Update enabled — checks & pre-downloads new builds"))
            viewModelScope.launch {
                _uiState.update { it.copy(isCheckingUpdates = true) }
                val newer = AppUpdateNotifier.checkAndNotify(
                    getApplication(),
                    forceCheck = true,
                    preDownload = false
                )
                val checkedAt = AppUpdateNotifier.getLastCheckMillis(getApplication())
                _uiState.update { it.copy(isCheckingUpdates = false, lastUpdateCheckMillis = checkedAt) }
                if (newer != null) {
                    presentDetectedUpdate(newer, showScreen = true, forceShow = true)
                }
            }
        } else {
            _events.tryEmit(UiEvent.Toast("Auto-Update paused — manual check still available"))
        }
    }

    private fun resolveInitialUpdateStage(release: AppUpdateNotifier.ReleaseInfo): AppUpdateStage {
        val cachedApk = AppUpdateNotifier.getCachedApkIfValid(getApplication(), release)
        return if (cachedApk != null) {
            if (AppUpdateNotifier.canInstallPackages(getApplication())) {
                AppUpdateStage.ReadyToInstall(cachedApk)
            } else {
                AppUpdateStage.PermissionRequired(cachedApk)
            }
        } else {
            AppUpdateStage.Ready
        }
    }

    private fun presentDetectedUpdate(
        release: AppUpdateNotifier.ReleaseInfo,
        showScreen: Boolean,
        forceShow: Boolean = false
    ) {
        if (forceShow) {
            dismissedUpdateTagInSession = null
        } else if (dismissedUpdateTagInSession != null &&
            !dismissedUpdateTagInSession.equals(release.tagName, ignoreCase = true)
        ) {
            // A newer release than the dismissed one arrived — clear session dismissal and prompt.
            dismissedUpdateTagInSession = null
        }
        val isDismissed = !forceShow &&
            dismissedUpdateTagInSession.equals(release.tagName, ignoreCase = true)
        val nextStage = resolveInitialUpdateStage(release)
        _uiState.update { state ->
            val shouldOpen = state.updateStage is AppUpdateStage.Downloading ||
                state.isUpdateScreenVisible ||
                (showScreen && !isDismissed)
            state.copy(
                availableRelease = release,
                isSettingsDialogVisible = if (shouldOpen) false else state.isSettingsDialogVisible,
                isUpdateScreenVisible = shouldOpen,
                updateStage = if (state.updateStage is AppUpdateStage.Downloading) state.updateStage else nextStage
            )
        }
    }

    fun checkForUpdatesManually() {
        if (_uiState.value.isCheckingUpdates) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingUpdates = true,
                    updateStatusHint = "Checking latest release…"
                )
            }
            val newer = AppUpdateNotifier.checkAndNotify(
                getApplication(),
                forceCheck = true,
                preDownload = false
            )
            // Silently preserve any newly discovered releases in the Easter Egg timeline
            viewModelScope.launch {
                runCatching {
                    val allReleases = AppUpdateNotifier.fetchAllReleases(limit = 30)
                    com.example.ui.components.EvolutionTimelineStore.syncFromReleases(
                        getApplication(),
                        allReleases
                    )
                }
            }
            val checkedAt = AppUpdateNotifier.getLastCheckMillis(getApplication())
            _uiState.update {
                it.copy(
                    isCheckingUpdates = false,
                    lastUpdateCheckMillis = checkedAt,
                    updateStatusHint = if (newer != null) {
                        "Update ${newer.tagName} available!"
                    } else {
                        "Up to date — v${com.example.BuildConfig.VERSION_NAME}"
                    }
                )
            }
            if (newer != null) {
                presentDetectedUpdate(newer, showScreen = true, forceShow = true)
            } else {
                _events.tryEmit(UiEvent.Toast("WorldPulse v${com.example.BuildConfig.VERSION_NAME} is up to date"))
            }
        }
    }

    private fun openUpdateScreenFromNotification(autoInstall: Boolean = false) {
        dismissedUpdateTagInSession = null
        val cachedRelease = _uiState.value.availableRelease
        if (cachedRelease != null) {
            _uiState.update { it.copy(isUpdateScreenVisible = true) }
            if (autoInstall && _uiState.value.updateStage !is AppUpdateStage.Downloading) {
                startDownloadAndInstall(cachedRelease)
                return
            }
        }
        viewModelScope.launch {
            val newer = AppUpdateNotifier.checkAndNotify(
                getApplication(),
                forceCheck = true,
                preDownload = false
            )
            val checkedAt = AppUpdateNotifier.getLastCheckMillis(getApplication())
            _uiState.update { it.copy(lastUpdateCheckMillis = checkedAt) }
            if (newer != null) {
                presentDetectedUpdate(newer, showScreen = true, forceShow = true)
                if (autoInstall && _uiState.value.updateStage !is AppUpdateStage.Downloading) {
                    startDownloadAndInstall(newer)
                }
            } else if (cachedRelease == null) {
                _events.tryEmit(UiEvent.Toast("You're already on the latest version"))
            }
        }
    }

    fun onUpdatePrimaryAction() {
        val state = _uiState.value
        val release = state.availableRelease ?: return
        when (val stage = state.updateStage) {
            is AppUpdateStage.ReleasePreview -> {
                checkForUpdatesManually()
            }
            is AppUpdateStage.Ready, is AppUpdateStage.Error -> {
                startDownloadAndInstall(release)
            }
            is AppUpdateStage.PermissionRequired -> {
                if (AppUpdateNotifier.canInstallPackages(getApplication())) {
                    _uiState.update { it.copy(updateStage = AppUpdateStage.ReadyToInstall(stage.apkFile)) }
                    AppUpdateNotifier.launchApkInstaller(getApplication(), stage.apkFile)
                } else {
                    AppUpdateNotifier.openInstallPermissionSettings(getApplication())
                }
            }
            is AppUpdateStage.ReadyToInstall -> {
                if (AppUpdateNotifier.canInstallPackages(getApplication())) {
                    val launched = AppUpdateNotifier.launchApkInstaller(getApplication(), stage.apkFile)
                    if (!launched) {
                        _uiState.update {
                            it.copy(updateStage = AppUpdateStage.Error("Could not open installer — try Download in browser"))
                        }
                    }
                } else {
                    _uiState.update { it.copy(updateStage = AppUpdateStage.PermissionRequired(stage.apkFile)) }
                    AppUpdateNotifier.openInstallPermissionSettings(getApplication())
                }
            }
            is AppUpdateStage.Downloading -> Unit
        }
    }

    private fun startDownloadAndInstall(release: AppUpdateNotifier.ReleaseInfo) {
        if (!release.isDirectApk) {
            AppUpdateNotifier.openInBrowser(getApplication(), release.downloadUrl)
            return
        }
        val cachedApk = AppUpdateNotifier.getCachedApkIfValid(getApplication(), release)
        if (cachedApk != null) {
            proceedToSystemInstaller(cachedApk)
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(updateStage = AppUpdateStage.Downloading(0L, release.assetSizeBytes))
            }
            val result = AppUpdateNotifier.downloadApk(
                context = getApplication(),
                release = release,
                onProgress = { downloaded, total ->
                    _uiState.update {
                        it.copy(updateStage = AppUpdateStage.Downloading(downloaded, total))
                    }
                }
            )
            result.onSuccess { apkFile ->
                proceedToSystemInstaller(apkFile)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateStage = AppUpdateStage.Error(
                            err.localizedMessage ?: "Check your connection and retry"
                        )
                    )
                }
            }
        }
    }

    private fun proceedToSystemInstaller(apkFile: java.io.File) {
        if (AppUpdateNotifier.canInstallPackages(getApplication())) {
            _uiState.update { it.copy(updateStage = AppUpdateStage.ReadyToInstall(apkFile)) }
            val launched = AppUpdateNotifier.launchApkInstaller(getApplication(), apkFile)
            if (!launched) {
                _uiState.update {
                    it.copy(updateStage = AppUpdateStage.Error("Could not launch installer — try Download in browser"))
                }
            }
        } else {
            _uiState.update { it.copy(updateStage = AppUpdateStage.PermissionRequired(apkFile)) }
            AppUpdateNotifier.openInstallPermissionSettings(getApplication())
        }
    }

    fun onNotificationPermissionGranted() {
        viewModelScope.launch {
            val newer = AppUpdateNotifier.checkAndNotify(
                getApplication(),
                forceCheck = true,
                preDownload = false
            )
            if (newer != null) {
                presentDetectedUpdate(newer, showScreen = true, forceShow = false)
            }
            OverheadFlightAlertManager.schedulePeriodicChecks(getApplication())
            OverheadFlightAlertManager.checkOverheadNow(getApplication())
        }
    }

    fun onAppResumedForUpdate() {
        val stage = _uiState.value.updateStage
        if (stage is AppUpdateStage.PermissionRequired &&
            AppUpdateNotifier.canInstallPackages(getApplication())
        ) {
            _uiState.update { it.copy(updateStage = AppUpdateStage.ReadyToInstall(stage.apkFile)) }
            AppUpdateNotifier.launchApkInstaller(getApplication(), stage.apkFile)
            return
        }
        val existingRelease = _uiState.value.availableRelease
        if (existingRelease != null &&
            AppUpdateNotifier.isNewerVersion(existingRelease.tagName, com.example.BuildConfig.VERSION_NAME) &&
            !dismissedUpdateTagInSession.equals(existingRelease.tagName, ignoreCase = true) &&
            !_uiState.value.isUpdateScreenVisible
        ) {
            presentDetectedUpdate(existingRelease, showScreen = true, forceShow = false)
            return
        }
        if (AppUpdateNotifier.shouldRunResumeCheck(getApplication())) {
            viewModelScope.launch {
                val newer = AppUpdateNotifier.checkAndNotify(
                    getApplication(),
                    forceCheck = true,
                    preDownload = false
                )
                val checkedAt = AppUpdateNotifier.getLastCheckMillis(getApplication())
                _uiState.update { it.copy(lastUpdateCheckMillis = checkedAt) }
                if (newer != null) {
                    presentDetectedUpdate(newer, showScreen = true, forceShow = false)
                }
            }
        }
    }

    fun openUpdateInfoScreen() {
        val existingRelease = _uiState.value.availableRelease
        val infoRelease = existingRelease ?: AppUpdateNotifier.ReleaseInfo(
            tagName = "v${com.example.BuildConfig.VERSION_NAME}",
            htmlUrl = AppUpdateNotifier.RELEASES_PAGE_URL,
            downloadUrl = AppUpdateNotifier.RELEASES_PAGE_URL,
            notes = "Keyless ArcGIS & OpenStreetMap radar tiles, 13 phone ringtone Easter Egg SFX at 1× speed, realistic Upgrade takeoff/landing cinema, and 20 deduplicated themes with 8 Glass Effect packs.",
            changelogItems = listOf(
                "Keyless Live Maps: Switched radar & route map tiles to keyless ArcGIS and OpenStreetMap layers so no API key watermark ever appears.",
                "Realistic Upgrade Flight & Larger Progress Ring: Animated runway takeoff (0–50%) and flare landing (50–100%) without aircraft brand labels or takeoff/landing text inside the enlarged wavy ring.",
                "13 Phone Ringtone Easter Egg SFX: Silent default with selectable Nokia, Apple, Sony, Moto, Samsung, Oppo, Realme, Xiaomi, Vivo, iQOO, Huawei, RedMagic, and OnePlus/Pixel melodies plus larger 1× 3D key-version timeline.",
                "20 Deduplicated Themes · 8 Glass Packs: Removed the redundant High-Contrast duplicate and added 6 new translucent Glass Effect themes."
            ),
            isDirectApk = false
        )
        _uiState.update { state ->
            state.copy(
                availableRelease = infoRelease,
                updateStatusHint = null,
                updateStage = if (existingRelease != null &&
                    AppUpdateNotifier.isNewerVersion(existingRelease.tagName, com.example.BuildConfig.VERSION_NAME)
                ) {
                    resolveInitialUpdateStage(existingRelease)
                } else {
                    AppUpdateStage.ReleasePreview
                },
                isUpdateScreenVisible = true
            )
        }
    }

    fun dismissUpdateScreen() {
        val state = _uiState.value
        val currentRelease = state.availableRelease
        if (currentRelease != null && state.updateStage !is AppUpdateStage.ReleasePreview) {
            dismissedUpdateTagInSession = currentRelease.tagName
        }
        _uiState.update { it.copy(isUpdateScreenVisible = false, updateStatusHint = null) }
    }

    fun openUpdateInBrowser() {
        val release = _uiState.value.availableRelease ?: return
        AppUpdateNotifier.openInBrowser(getApplication(), release.downloadUrl)
    }

    fun refreshRates() {
        if (_uiState.value.isSyncingRates) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingRates = true) }
            repository.refreshExchangeRates()
            _uiState.update { it.copy(isSyncingRates = false) }
        }
    }

    fun manualRefreshRates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingRates = true) }
            val result = repository.refreshExchangeRates()
            _uiState.update { it.copy(isSyncingRates = false) }
            result.onSuccess {
                _events.tryEmit(UiEvent.Toast("Live rates synced (${it.sourceLabel})"))
                _events.tryEmit(UiEvent.HapticConfirm)
            }.onFailure {
                _events.tryEmit(UiEvent.Toast("Offline — using cached rates"))
            }
        }
    }

    // ---- Groups & Personal Trackers ----

    fun selectGroup(groupId: Long, openSplitMode: Boolean = false) {
        viewModelScope.launch {
            repository.setActiveGroupId(groupId)
            if (openSplitMode) {
                _uiState.update { it.copy(activeMode = AppMode.FLIGHTS) }
            }
        }
    }

    fun setCreateGroupDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isCreateGroupDialogVisible = visible) }
    }

    fun setJoinGroupDialogVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                isJoinGroupDialogVisible = visible,
                prefillJoinInput = if (visible) it.prefillJoinInput else ""
            )
        }
    }

    fun createGroup(
        name: String,
        emoji: String,
        isPersonal: Boolean,
        currency: String,
        membersInput: String
    ) {
        val members = membersInput
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        viewModelScope.launch {
            repository.createGroup(
                name = name,
                emoji = emoji,
                isPersonal = isPersonal,
                currency = currency,
                members = members
            )
            _uiState.update {
                it.copy(isCreateGroupDialogVisible = false, activeMode = AppMode.FLIGHTS)
            }
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(UiEvent.Toast(if (isPersonal) "Created personal tracker \"$name\"" else "Created group \"$name\""))
        }
    }

    fun joinGroup(inviteInput: String, memberName: String, email: String, whatsapp: String) {
        val home = _uiState.value.homeCurrency
        viewModelScope.launch {
            val result = repository.joinGroupByInvite(
                rawInput = inviteInput,
                fallbackCurrency = home,
                memberName = memberName,
                email = email,
                whatsapp = whatsapp
            )
            result.onSuccess { group ->
                _uiState.update {
                    it.copy(isJoinGroupDialogVisible = false, activeMode = AppMode.FLIGHTS)
                }
                _events.tryEmit(UiEvent.HapticConfirm)
                _events.tryEmit(UiEvent.Toast("Joined \"${group.name}\" as $memberName"))
            }.onFailure { err ->
                _events.tryEmit(UiEvent.Toast(err.localizedMessage ?: "Check invite code, email & WhatsApp number"))
            }
        }
    }

    fun deleteGroup(group: GroupEntity) {
        if (_uiState.value.groups.size <= 1) {
            _events.tryEmit(UiEvent.Toast("Keep at least one tracker active"))
            return
        }
        viewModelScope.launch {
            repository.deleteGroup(group.id)
            _events.tryEmit(UiEvent.Toast("Removed \"${group.name}\""))
        }
    }

    fun loadSampleTrip() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.loadSampleTrackers(state.homeCurrency)
            refreshWidgets()
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(UiEvent.Toast("Loaded Goa Weekend & Flatmates examples"))
        }
    }

    // ---- Split Mode Actions ----

    fun logQuickPreset(title: String, amountInHome: Double, category: ExpenseCategory) {
        val state = _uiState.value
        val activeGroup = state.activeGroup
        val groupId = activeGroup?.id ?: 1L
        val members = state.effectiveGroupMembers
        viewModelScope.launch {
            repository.addExpense(
                title = title,
                originalAmount = amountInHome,
                originalCurrency = state.homeCurrency,
                homeCurrency = state.homeCurrency,
                ratesFromUsd = state.rateSnapshot.ratesFromUsd,
                category = category,
                paidBy = members.firstOrNull() ?: "You",
                splitWith = if (activeGroup != null && !activeGroup.isPersonal && members.size >= 2) members else emptyList(),
                groupId = groupId
            )
            refreshWidgets()
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(
                UiEvent.Toast("Logged ${QuickPocketRepository.formatMoney(amountInHome, state.homeCurrency)} $title")
            )
        }
    }

    fun addCustomExpense(
        title: String,
        amount: Double,
        currency: String,
        category: ExpenseCategory,
        paidBy: String,
        splitWithGroup: Boolean
    ) {
        val state = _uiState.value
        if (amount <= 0.0) return
        val group = state.activeGroup
        val members = state.effectiveGroupMembers
        viewModelScope.launch {
            repository.addExpense(
                title = title,
                originalAmount = amount,
                originalCurrency = currency,
                homeCurrency = state.homeCurrency,
                ratesFromUsd = state.rateSnapshot.ratesFromUsd,
                category = category,
                paidBy = paidBy,
                splitWith = if (splitWithGroup && group?.isPersonal != true) members else emptyList(),
                groupId = group?.id ?: 1L
            )
            refreshWidgets()
            _uiState.update { it.copy(isAddExpenseDialogVisible = false) }
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(UiEvent.Toast("Added $title"))
        }
    }

    fun swipeRightToSplit(expense: ExpenseEntity) {
        val state = _uiState.value
        val group = state.activeGroup
        if (group?.isPersonal == true || state.effectiveGroupMembers.size < 2) {
            _events.tryEmit(UiEvent.Toast("Switch to a Friends group to split"))
            return
        }
        viewModelScope.launch {
            repository.updateSplit(expense.id, state.effectiveGroupMembers)
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(
                UiEvent.Toast("Split \"${expense.title}\" across ${state.effectiveGroupMembers.size} people")
            )
        }
    }

    fun swipeLeftToArchive(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.setArchived(expense.id, true)
            _uiState.update { it.copy(lastArchivedExpenseId = expense.id) }
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(
                UiEvent.Toast("Archived \"${expense.title}\"", undoExpenseId = expense.id)
            )
        }
    }

    fun undoArchive(expenseId: Long) {
        viewModelScope.launch {
            repository.setArchived(expenseId, false)
            _uiState.update { it.copy(lastArchivedExpenseId = null) }
            _events.tryEmit(UiEvent.Toast("Restored expense"))
        }
    }

    fun toggleSplitParticipantDialog(expense: ExpenseEntity?) {
        _uiState.update { it.copy(splitTargetExpense = expense) }
    }

    fun saveCustomSplit(expense: ExpenseEntity, selectedParticipants: List<String>) {
        viewModelScope.launch {
            repository.updateSplit(expense.id, selectedParticipants)
            _uiState.update { it.copy(splitTargetExpense = null) }
            _events.tryEmit(UiEvent.HapticConfirm)
        }
    }

    fun startVoiceExpenseLog() {
        val state = _uiState.value
        val locale = LanguageOption.byCode(state.targetLang).bcp47
        speechHelper.startListening(
            bcp47Locale = locale,
            onListeningStateChanged = { listening ->
                _uiState.update { it.copy(isListeningVoice = listening) }
            },
            onResult = { transcript ->
                val parsed = PriceParser.parseVoiceExpense(transcript, state.homeCurrency)
                if (parsed != null) {
                    viewModelScope.launch {
                        repository.addExpense(
                            title = parsed.label,
                            originalAmount = parsed.amount,
                            originalCurrency = parsed.currencyCode,
                            homeCurrency = state.homeCurrency,
                            ratesFromUsd = state.rateSnapshot.ratesFromUsd,
                            category = ExpenseCategory.OTHER,
                            paidBy = "You",
                            groupId = state.activeGroup?.id ?: 1L
                        )
                        refreshWidgets()
                        _events.tryEmit(UiEvent.HapticConfirm)
                        _events.tryEmit(
                            UiEvent.Toast(
                                "Voice logged: ${parsed.label} (${QuickPocketRepository.formatMoney(parsed.amount, parsed.currencyCode)})"
                            )
                        )
                    }
                } else {
                    _events.tryEmit(UiEvent.Toast("Heard \"$transcript\" — include an amount"))
                }
            },
            onError = { msg -> _events.tryEmit(UiEvent.Toast(msg)) }
        )
    }

    fun stopVoiceListening() {
        speechHelper.stopListening()
        _uiState.update { it.copy(isListeningVoice = false) }
    }

    // ---- Convert Mode Actions ----

    fun onKeypadTap(key: String) {
        _uiState.update { state ->
            val current = state.calculatorInput
            val maxIntegerDigits = 15 // supports up to 999 trillion
            val maxTotalLength = 18 // 15 integer + '.' + 2 decimal digits
            val updated = when (key) {
                "C" -> "0"
                "⌫" -> if (current.length <= 1) "0" else current.dropLast(1)
                "." -> if (current.contains(".")) current else "$current."
                "00" -> {
                    if (current == "0") "0"
                    else {
                        val candidate = current + "00"
                        val parts = candidate.split(".")
                        when {
                            parts.size == 2 && parts[1].length > 2 -> current
                            parts[0].length > maxIntegerDigits -> current
                            else -> candidate.take(maxTotalLength)
                        }
                    }
                }
                else -> {
                    val next = if (current == "0") key else current + key
                    val parts = next.split(".")
                    when {
                        parts.size == 2 && parts[1].length > 2 -> current
                        parts[0].length > maxIntegerDigits -> current
                        else -> next.take(maxTotalLength)
                    }
                }
            }
            state.copy(calculatorInput = updated)
        }
    }

    fun swapCurrencies() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.setHomeCurrency(state.foreignCurrency)
            repository.setForeignCurrency(state.homeCurrency)
            _events.tryEmit(UiEvent.HapticConfirm)
        }
    }

    fun setHomeCurrency(code: String) {
        viewModelScope.launch {
            repository.setHomeCurrency(code)
            _uiState.value.activeGroup?.let { group ->
                repository.updateGroupCurrency(group.id, code)
            }
            refreshWidgets()
        }
    }

    fun setForeignCurrency(code: String) {
        viewModelScope.launch { repository.setForeignCurrency(code) }
    }

    fun toggleConvertSplit(enabled: Boolean) {
        _uiState.update { it.copy(convertSplitEnabled = enabled) }
    }

    fun logConvertedExpense() {
        val state = _uiState.value
        val foreignAmount = state.calculatorForeignAmount
        if (foreignAmount <= 0.0) {
            _events.tryEmit(UiEvent.Toast("Enter an amount first"))
            return
        }
        val group = state.activeGroup
        viewModelScope.launch {
            repository.addExpense(
                title = "${state.foreignCurrency} spend",
                originalAmount = foreignAmount,
                originalCurrency = state.foreignCurrency,
                homeCurrency = state.homeCurrency,
                ratesFromUsd = state.rateSnapshot.ratesFromUsd,
                category = ExpenseCategory.SHOPPING,
                paidBy = "You",
                splitWith = if (state.convertSplitEnabled && group?.isPersonal != true) state.effectiveGroupMembers else emptyList(),
                groupId = group?.id ?: 1L
            )
            refreshWidgets()
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(
                UiEvent.Toast(
                    "Logged ${QuickPocketRepository.formatMoney(state.calculatorConvertedHome, state.homeCurrency)}"
                )
            )
            _uiState.update { it.copy(calculatorInput = "0") }
        }
    }

    // ---- Translate Mode Actions ----

    private var translateRequestId: Long = 0L

    fun onTranslateInputChange(newText: String) {
        _uiState.update { it.copy(translateInput = newText) }
        translateDebounceJob?.cancel()
        if (newText.isBlank()) {
            translateRequestId++
            _uiState.update {
                it.copy(
                    translatedOutput = "",
                    translatedTransliteration = "",
                    translationEngineLabel = "",
                    isTranslating = false
                )
            }
            return
        }
        translateDebounceJob = viewModelScope.launch {
            delay(320)
            val current = _uiState.value
            runTranslation(
                text = newText,
                sourceLang = current.sourceLang,
                targetLang = current.targetLang,
                speakAfter = false
            )
        }
    }

    private suspend fun runTranslation(
        text: String,
        sourceLang: String,
        targetLang: String,
        speakAfter: Boolean
    ) {
        val requestId = ++translateRequestId
        _uiState.update { it.copy(isTranslating = true) }
        val result = translatorEngine.translateRich(
            text = text,
            sourceLang = sourceLang,
            targetLang = targetLang,
            allowDownload = true
        )
        if (requestId != translateRequestId) return
        result.onSuccess { res ->
            _uiState.update {
                it.copy(
                    translatedOutput = res.translatedText,
                    translatedTransliteration = res.transliteration,
                    translationEngineLabel = res.engineLabel,
                    isTranslating = false
                )
            }
            if (speakAfter && res.translatedText.isNotBlank()) {
                val dstMeta = LanguageOption.byCode(targetLang)
                val speakText = if (dstMeta.isOralOrPhonetic && res.transliteration.isNotBlank() && dstMeta.nmtTag == null) {
                    res.transliteration
                } else {
                    res.translatedText
                }
                speakTranslation(speakText, targetLang)
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    isTranslating = false,
                    translatedTransliteration = "",
                    translationEngineLabel = "",
                    translatedOutput = it.translatedOutput.ifBlank {
                        "Connect once or download the ${LanguageOption.byCode(targetLang).label} offline pack."
                    }
                )
            }
            _events.tryEmit(UiEvent.Toast(err.localizedMessage ?: "Translation unavailable offline"))
        }
    }

    fun setLanguages(source: String, target: String) {
        val current = _uiState.value
        val sourceChanged = source != current.sourceLang
        val targetChanged = target != current.targetLang
        translateDebounceJob?.cancel()
        translateRequestId++

        // Changing source language (e.g., Hindi -> Spanish) clears old source & translated text.
        // Changing only target language keeps the source text and re-translates into the new target.
        if (sourceChanged) {
            _uiState.update {
                it.copy(
                    sourceLang = source,
                    targetLang = target,
                    translateInput = "",
                    translatedOutput = "",
                    translatedTransliteration = "",
                    translationEngineLabel = "",
                    isTranslating = false
                )
            }
        } else if (targetChanged) {
            _uiState.update {
                it.copy(
                    sourceLang = source,
                    targetLang = target,
                    translatedOutput = "",
                    translatedTransliteration = "",
                    translationEngineLabel = ""
                )
            }
        }

        viewModelScope.launch {
            repository.setLanguages(source, target)
            checkTranslationModelReady(source)
            if (!sourceChanged && targetChanged && current.translateInput.isNotBlank()) {
                runTranslation(
                    text = current.translateInput,
                    sourceLang = source,
                    targetLang = target,
                    speakAfter = false
                )
            }
        }
    }

    fun swapLanguages() {
        val state = _uiState.value
        val newSource = state.targetLang
        val newTarget = state.sourceLang
        val hasTranslated = state.translatedOutput.isNotBlank()
        val movedInput = if (hasTranslated) state.translatedOutput else state.translateInput
        val movedOutput = if (hasTranslated) state.translateInput else ""

        translateDebounceJob?.cancel()
        translateRequestId++

        _uiState.update {
            it.copy(
                sourceLang = newSource,
                targetLang = newTarget,
                translateInput = movedInput,
                translatedOutput = movedOutput,
                translatedTransliteration = "",
                translationEngineLabel = "",
                isTranslating = false
            )
        }
        viewModelScope.launch {
            repository.setLanguages(newSource, newTarget)
            checkTranslationModelReady(newSource)
            _events.tryEmit(UiEvent.HapticConfirm)
            if (movedInput.isNotBlank()) {
                runTranslation(
                    text = movedInput,
                    sourceLang = newSource,
                    targetLang = newTarget,
                    speakAfter = false
                )
            }
        }
    }

    fun downloadCurrentLanguagePack() {
        val state = _uiState.value
        val toDownload = listOf(state.sourceLang, state.targetLang).distinct()
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingModel = true) }
            var allOk = true
            for (code in toDownload) {
                if (code !in _uiState.value.installedLanguagePacks) {
                    val res = downloadLanguagePackInternal(code)
                    if (res.isFailure) allOk = false
                }
            }
            val packs = offlinePackManager.getInstalledPackMap()
            _uiState.update {
                it.copy(
                    isDownloadingModel = false,
                    installedLanguagePacks = packs,
                    isSourceModelReady = state.sourceLang in packs
                )
            }
            if (allOk) {
                _events.tryEmit(UiEvent.HapticConfirm)
                _events.tryEmit(UiEvent.Toast("Offline packs ready"))
            } else {
                _events.tryEmit(UiEvent.Toast("Connect to internet to finish pack download"))
            }
        }
    }

    fun downloadLanguagePack(code: String) {
        viewModelScope.launch {
            val result = downloadLanguagePackInternal(code)
            val packs = offlinePackManager.getInstalledPackMap()
            _uiState.update {
                it.copy(
                    installedLanguagePacks = packs,
                    isSourceModelReady = it.sourceLang in packs
                )
            }
            result.onSuccess {
                _events.tryEmit(UiEvent.HapticConfirm)
                _events.tryEmit(UiEvent.Toast("${LanguageOption.byCode(code).label} offline pack ready"))
            }.onFailure { err ->
                _events.tryEmit(UiEvent.Toast(err.localizedMessage ?: "Download needs internet connection"))
            }
        }
    }

    private suspend fun downloadLanguagePackInternal(code: String): Result<OfflinePackInfo> {
        _uiState.update {
            it.copy(downloadingPackProgress = it.downloadingPackProgress + (code to 5))
        }
        val result = offlinePackManager.downloadPack(code) { pct ->
            _uiState.update {
                it.copy(downloadingPackProgress = it.downloadingPackProgress + (code to pct))
            }
        }
        _uiState.update {
            it.copy(downloadingPackProgress = it.downloadingPackProgress - code)
        }
        return result
    }

    fun deleteLanguagePack(code: String) {
        viewModelScope.launch {
            offlinePackManager.deletePack(code)
            val packs = offlinePackManager.getInstalledPackMap()
            _uiState.update {
                it.copy(
                    installedLanguagePacks = packs,
                    isSourceModelReady = it.sourceLang in packs
                )
            }
            _events.tryEmit(UiEvent.Toast("${LanguageOption.byCode(code).label} pack removed"))
        }
    }

    fun setOfflinePacksDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isOfflinePacksDialogVisible = visible) }
        if (visible) refreshOfflinePacks()
    }

    private fun refreshOfflinePacks() {
        viewModelScope.launch {
            val packs = offlinePackManager.getInstalledPackMap()
            _uiState.update {
                it.copy(
                    installedLanguagePacks = packs,
                    isSourceModelReady = it.sourceLang in packs
                )
            }
        }
    }

    private fun checkTranslationModelReady(langCode: String) {
        viewModelScope.launch {
            val ready = translatorEngine.isModelDownloaded(langCode)
            val packs = offlinePackManager.getInstalledPackMap()
            _uiState.update {
                it.copy(
                    isSourceModelReady = ready,
                    installedLanguagePacks = packs
                )
            }
        }
    }

    fun startVoiceTranslateInput(holdMode: Boolean = false, fromTargetSpeaker: Boolean = false) {
        val state = _uiState.value
        val srcCode = if (fromTargetSpeaker) state.targetLang else state.sourceLang
        val dstCode = if (fromTargetSpeaker) state.sourceLang else state.targetLang
        val locale = LanguageOption.byCode(srcCode).bcp47
        speechHelper.startListening(
            bcp47Locale = locale,
            holdMode = holdMode,
            onListeningStateChanged = { listening ->
                _uiState.update { it.copy(isListeningVoice = listening) }
            },
            onResult = { partialTranscript ->
                if (!fromTargetSpeaker) {
                    onTranslateInputChange(partialTranscript)
                }
            },
            onFinalResult = { finalTranscript ->
                translateDebounceJob?.cancel()
                if (fromTargetSpeaker) {
                    viewModelScope.launch {
                        _uiState.update { it.copy(isTranslating = true) }
                        val res = translatorEngine.translateRich(finalTranscript, srcCode, dstCode, true)
                        res.onSuccess { translated ->
                            _uiState.update {
                                it.copy(
                                    translateInput = translated.translatedText,
                                    translatedOutput = finalTranscript,
                                    translatedTransliteration = translated.transliteration,
                                    isTranslating = false
                                )
                            }
                            speakTranslation(translated.translatedText, dstCode)
                        }.onFailure {
                            _uiState.update { s -> s.copy(isTranslating = false) }
                        }
                    }
                } else {
                    _uiState.update { it.copy(translateInput = finalTranscript) }
                    val latest = _uiState.value
                    viewModelScope.launch {
                        runTranslation(
                            text = finalTranscript,
                            sourceLang = latest.sourceLang,
                            targetLang = latest.targetLang,
                            speakAfter = true
                        )
                    }
                }
            },
            onError = { msg -> _events.tryEmit(UiEvent.Toast(msg)) }
        )
    }

    fun finishVoiceTranslateInput() {
        speechHelper.finishListening()
        _uiState.update { it.copy(isListeningVoice = false) }
    }

    fun speakTranslation(text: String, languageCode: String) {
        val locale = LanguageOption.byCode(languageCode).bcp47
        speechHelper.speak(text, locale)
    }

    fun setFullscreenTranslationVisible(visible: Boolean) {
        _uiState.update { it.copy(isFullscreenTranslationVisible = visible) }
    }

    // ---- Scan Mode Actions ----

    fun scanCameraFrame(imageProxy: ImageProxy) {
        val state = _uiState.value
        if (state.isScanningFrame) {
            imageProxy.close()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningFrame = true, isScanFrozen = true) }
            val result = try {
                scannerPipeline.analyzeImageProxy(
                    imageProxy = imageProxy,
                    fallbackForeignCurrency = state.foreignCurrency,
                    homeCurrency = state.homeCurrency,
                    sourceLang = state.sourceLang,
                    targetLang = state.targetLang,
                    ratesFromUsd = state.rateSnapshot.ratesFromUsd
                )
            } finally {
                imageProxy.close()
            }
            handleScanResult(result)
        }
    }

    fun scanPhotoUri(uri: Uri) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningFrame = true, isScanFrozen = true) }
            val result = scannerPipeline.analyzeUri(
                context = getApplication(),
                uri = uri,
                fallbackForeignCurrency = state.foreignCurrency,
                homeCurrency = state.homeCurrency,
                sourceLang = state.sourceLang,
                targetLang = state.targetLang,
                ratesFromUsd = state.rateSnapshot.ratesFromUsd
            )
            handleScanResult(result)
        }
    }

    private fun handleScanResult(result: Result<SmartScannerPipeline.ScanOutput>) {
        result.onSuccess { output ->
            val msg = when {
                output.items.isEmpty() -> "No prices detected — move closer or adjust angle"
                output.usedTranslationFallback ->
                    "Found ${output.items.size} items (download language pack for auto-translate)"
                else -> "Found ${output.items.size} menu items"
            }
            _uiState.update {
                it.copy(
                    isScanningFrame = false,
                    scannedItems = output.items,
                    scanStatusMessage = msg
                )
            }
            _events.tryEmit(UiEvent.HapticConfirm)
            _events.tryEmit(UiEvent.Announce(msg))
        }.onFailure { err ->
            val friendlyMessage = if (scannerPipeline.isModuleDownloadingError(err)) {
                "Downloading on-device OCR module — try again shortly"
            } else {
                "Scan failed: ${err.localizedMessage ?: "try again"}"
            }
            _uiState.update {
                it.copy(
                    isScanningFrame = false,
                    scanStatusMessage = friendlyMessage
                )
            }
        }
    }

    fun resumeLiveScan() {
        _uiState.update { it.copy(isScanFrozen = false, scanStatusMessage = null) }
    }

    fun logScannedItem(item: ScannedItem, splitWithGroup: Boolean) {
        val state = _uiState.value
        val group = state.activeGroup
        viewModelScope.launch {
            repository.addExpense(
                title = item.translatedText,
                originalAmount = item.detectedPrice,
                originalCurrency = item.detectedCurrency,
                homeCurrency = state.homeCurrency,
                ratesFromUsd = state.rateSnapshot.ratesFromUsd,
                category = ExpenseCategory.FOOD,
                paidBy = "You",
                splitWith = if (splitWithGroup && group?.isPersonal != true) state.effectiveGroupMembers else emptyList(),
                groupId = group?.id ?: 1L
            )
            refreshWidgets()
            _uiState.update { current ->
                current.copy(
                    scannedItems = current.scannedItems.map {
                        if (it.id == item.id) it.copy(logged = true) else it
                    }
                )
            }
            _events.tryEmit(UiEvent.HapticConfirm)
            val action = if (splitWithGroup) "Split" else "Logged"
            _events.tryEmit(
                UiEvent.Toast(
                    "$action ${item.translatedText} (${QuickPocketRepository.formatMoney(item.convertedHomePrice, item.homeCurrency)})"
                )
            )
        }
    }

    // ---- Settlement & Group Members ----

    fun setSettlementSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(isSettlementSheetVisible = visible) }
    }

    fun setSettingsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isSettingsDialogVisible = visible) }
    }

    fun setAddExpenseDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isAddExpenseDialogVisible = visible) }
    }

    fun addGroupMember(name: String, email: String, whatsapp: String) {
        val group = _uiState.value.activeGroup ?: return
        if (group.isPersonal) return
        viewModelScope.launch {
            val result = repository.addMemberContact(
                group = group,
                contact = MemberContact(name = name, email = email, whatsapp = whatsapp)
            )
            result.onSuccess {
                _events.tryEmit(UiEvent.HapticConfirm)
                _events.tryEmit(UiEvent.Toast("Added ${name.trim()} with Email & WhatsApp"))
            }.onFailure { err ->
                _events.tryEmit(UiEvent.Toast(err.localizedMessage ?: "Enter name, valid email & WhatsApp"))
            }
        }
    }

    fun removeGroupMember(name: String) {
        val group = _uiState.value.activeGroup ?: return
        val current = group.members
        if (current.size <= 1 || name.equals("You", ignoreCase = true)) return
        viewModelScope.launch {
            repository.removeMemberContact(group, name)
        }
    }

    // ---- PDF / Excel Export, Email & WhatsApp, Month-End Scheduler ----

    fun toggleMonthEndSchedule(enabled: Boolean) {
        viewModelScope.launch {
            repository.setMonthEndAutoEnabled(enabled)
            val label = MonthEndReportScheduler.formatNextTriggerLabel()
            if (enabled) {
                MonthEndReportScheduler.schedule(getApplication())
                _events.tryEmit(UiEvent.HapticConfirm)
                _events.tryEmit(UiEvent.Toast("Auto month-end report scheduled ($label)"))
            } else {
                MonthEndReportScheduler.cancel(getApplication())
                _events.tryEmit(UiEvent.Toast("Month-end auto report paused"))
            }
        }
    }

    fun exportActiveGroupPdf(groupOverride: GroupEntity? = null) {
        val state = _uiState.value
        val group = groupOverride ?: state.activeGroup ?: return
        val groupExpenses = state.allExpenses.filter { it.groupId == group.id }
        val transfers = if (group.isPersonal) emptyList() else {
            SettlementCalculator.computeTransfers(groupExpenses, group.members, state.homeCurrency)
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingReport = true) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    ReportExporter.exportToPdf(
                        context = getApplication(),
                        group = group,
                        expenses = groupExpenses,
                        transfers = transfers,
                        homeCurrency = state.homeCurrency
                    )
                }
            }
            _uiState.update { it.copy(isExportingReport = false) }
            result.onSuccess { file ->
                _events.tryEmit(UiEvent.HapticConfirm)
                ReportExporter.shareSingleFile(
                    context = getApplication(),
                    file = file,
                    mimeType = "application/pdf",
                    chooserTitle = "Share ${group.name} PDF Report"
                )
            }.onFailure { err ->
                _events.tryEmit(UiEvent.Toast("PDF export failed: ${err.localizedMessage ?: "error"}"))
            }
        }
    }

    fun exportActiveGroupExcel(groupOverride: GroupEntity? = null) {
        val state = _uiState.value
        val group = groupOverride ?: state.activeGroup ?: return
        val groupExpenses = state.allExpenses.filter { it.groupId == group.id }
        val transfers = if (group.isPersonal) emptyList() else {
            SettlementCalculator.computeTransfers(groupExpenses, group.members, state.homeCurrency)
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingReport = true) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    ReportExporter.exportToExcel(
                        context = getApplication(),
                        group = group,
                        expenses = groupExpenses,
                        transfers = transfers,
                        homeCurrency = state.homeCurrency
                    )
                }
            }
            _uiState.update { it.copy(isExportingReport = false) }
            result.onSuccess { file ->
                _events.tryEmit(UiEvent.HapticConfirm)
                ReportExporter.shareSingleFile(
                    context = getApplication(),
                    file = file,
                    mimeType = "application/vnd.ms-excel",
                    chooserTitle = "Share ${group.name} Excel Report"
                )
            }.onFailure { err ->
                _events.tryEmit(UiEvent.Toast("Excel export failed: ${err.localizedMessage ?: "error"}"))
            }
        }
    }

    fun sendMonthlyReportEmail(groupOverride: GroupEntity? = null) {
        val state = _uiState.value
        val group = groupOverride ?: state.activeGroup ?: return
        val groupExpenses = state.allExpenses.filter { it.groupId == group.id }
        val transfers = if (group.isPersonal) emptyList() else {
            SettlementCalculator.computeTransfers(groupExpenses, group.members, state.homeCurrency)
        }
        val recipients = group.memberContacts.map { it.email }.filter { it.isNotBlank() }
        val monthLabel = ReportExporter.currentMonthLabel()
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingReport = true) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val pdf = ReportExporter.exportToPdf(getApplication(), group, groupExpenses, transfers, state.homeCurrency, monthLabel)
                    val xls = ReportExporter.exportToExcel(getApplication(), group, groupExpenses, transfers, state.homeCurrency, monthLabel)
                    listOf(pdf, xls)
                }
            }
            _uiState.update { it.copy(isExportingReport = false) }
            result.onSuccess { files ->
                val subject = "WorldPulse Monthly Report — ${group.name} ($monthLabel)"
                val body = ReportExporter.buildSummaryMessage(
                    group = group,
                    transfers = transfers,
                    totalSpend = groupExpenses.sumOf { it.homeAmount },
                    homeCurrency = state.homeCurrency,
                    monthLabel = monthLabel
                )
                if (recipients.isEmpty()) {
                    _events.tryEmit(UiEvent.Toast("Add member emails to pre-fill recipients"))
                }
                ReportExporter.shareReportViaEmail(getApplication(), files, recipients, subject, body)
            }.onFailure { err ->
                _events.tryEmit(UiEvent.Toast("Report failed: ${err.localizedMessage ?: "error"}"))
            }
        }
    }

    fun sendMemberWhatsApp(contact: MemberContact, groupOverride: GroupEntity? = null) {
        val state = _uiState.value
        val group = groupOverride ?: state.activeGroup ?: return
        val groupExpenses = state.allExpenses.filter { it.groupId == group.id }
        val transfers = if (group.isPersonal) emptyList() else {
            SettlementCalculator.computeTransfers(groupExpenses, group.members, state.homeCurrency)
        }
        val message = "Vanakkam ${contact.name}!\n" + ReportExporter.buildSummaryMessage(
            group = group,
            transfers = transfers,
            totalSpend = groupExpenses.sumOf { it.homeAmount },
            homeCurrency = state.homeCurrency
        )
        val launched = ReportExporter.openWhatsAppForMember(getApplication(), contact.whatsapp, message)
        if (!launched) {
            _events.tryEmit(UiEvent.Toast("Add a valid WhatsApp number for ${contact.name}"))
        }
    }

    private fun refreshWidgets() {
        // Home-screen Flight, Currency & World Time widgets sync via WidgetDataBridge.
    }

    override fun onCleared() {
        super.onCleared()
        scannerPipeline.close()
        translatorEngine.close()
        speechHelper.release()
    }
}
