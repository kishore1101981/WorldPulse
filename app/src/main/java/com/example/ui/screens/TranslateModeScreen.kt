package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.LanguageOption
import com.example.engine.OfflinePackInfo
import com.example.ui.components.AnimatedRightPopupDialog
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.OfflineLanguagePacksDialog

/**
 * Translate Mode: Split-card live text & press-and-hold voice translator powered by
 * multi-engine translation (ML Kit Neural, Global NMT, and Offline Spoken/Phonetic packs),
 * TextToSpeech playback, and Fullscreen Speak & Translate mode.
 */
@Composable
fun TranslateModeScreen(
    sourceLang: String,
    targetLang: String,
    inputText: String,
    translatedOutput: String,
    translatedTransliteration: String = "",
    translationEngineLabel: String = "",
    isTranslating: Boolean,
    isSourceModelReady: Boolean,
    isDownloadingModel: Boolean,
    installedPacks: Map<String, OfflinePackInfo> = emptyMap(),
    downloadingPackProgress: Map<String, Int> = emptyMap(),
    isOfflinePacksVisible: Boolean = false,
    isListeningVoice: Boolean,
    isFullscreenVisible: Boolean,
    onInputChange: (String) -> Unit,
    onSelectLanguages: (source: String, target: String) -> Unit,
    onSwapLanguages: () -> Unit,
    onDownloadPack: () -> Unit,
    onDownloadLanguagePack: (String) -> Unit = {},
    onDeleteLanguagePack: (String) -> Unit = {},
    onSetOfflinePacksVisible: (Boolean) -> Unit = {},
    onStartVoiceInput: (holdMode: Boolean, fromTargetSpeaker: Boolean) -> Unit = { _, _ -> },
    onFinishVoiceInput: () -> Unit,
    onSpeak: (text: String, langCode: String) -> Unit,
    onSetFullscreenVisible: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var pickingSource by remember { mutableStateOf(false) }
    var pickingTarget by remember { mutableStateOf(false) }
    var isConversationMode by remember { mutableStateOf(false) }
    var pendingFromTargetSpeaker by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceInput(false, pendingFromTargetSpeaker)
    }

    fun hasMicPermission(): Boolean = ContextCompat.checkSelfPermission(
        context, Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    if (pickingSource) {
        LanguagePickerDialog(
            title = "Translate From",
            selectedCode = sourceLang,
            downloadedCodes = installedPacks.keys,
            onSelect = { onSelectLanguages(it, targetLang) },
            onDismiss = { pickingSource = false }
        )
    }
    if (pickingTarget) {
        LanguagePickerDialog(
            title = "Translate To",
            selectedCode = targetLang,
            downloadedCodes = installedPacks.keys,
            onSelect = { onSelectLanguages(sourceLang, it) },
            onDismiss = { pickingTarget = false }
        )
    }
    if (isOfflinePacksVisible) {
        OfflineLanguagePacksDialog(
            installedPacks = installedPacks,
            downloadingProgress = downloadingPackProgress,
            activeSourceCode = sourceLang,
            activeTargetCode = targetLang,
            onDownloadPack = onDownloadLanguagePack,
            onDeletePack = onDeleteLanguagePack,
            onDismiss = { onSetOfflinePacksVisible(false) }
        )
    }

    val srcMeta = LanguageOption.byCode(sourceLang)
    val dstMeta = LanguageOption.byCode(targetLang)
    val isPairOfflineReady = (srcMeta.code in installedPacks || isSourceModelReady) &&
        (dstMeta.code in installedPacks)

    val conversationHistory = remember { mutableStateListOf<ConversationTurn>() }

    LaunchedEffect(inputText, translatedOutput) {
        if (inputText.isNotBlank() && translatedOutput.isNotBlank()) {
            val last = conversationHistory.lastOrNull()
            if (last == null || last.spokenText != inputText || last.translatedText != translatedOutput) {
                conversationHistory.add(
                    ConversationTurn(
                        isSource = true,
                        speakerLangShort = srcMeta.shortCode,
                        spokenText = inputText,
                        translatedText = translatedOutput,
                        transliteration = translatedTransliteration
                    )
                )
            }
        }
    }

    if (isFullscreenVisible) {
        FullscreenSpeakAndTranslateDialog(
            sourceLabel = srcMeta.label,
            sourceShort = srcMeta.shortCode,
            targetLabel = dstMeta.label,
            targetShort = dstMeta.shortCode,
            inputText = inputText,
            translatedOutput = translatedOutput,
            translatedTransliteration = translatedTransliteration,
            isTranslating = isTranslating,
            isListeningVoice = isListeningVoice,
            onInputChange = onInputChange,
            onSwapLanguages = onSwapLanguages,
            onPickSource = { pickingSource = true },
            onPickTarget = { pickingTarget = true },
            onPressSpeak = { holdMode ->
                if (hasMicPermission()) {
                    onStartVoiceInput(holdMode, false)
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onReleaseSpeak = onFinishVoiceInput,
            onSpeakSource = { onSpeak(inputText, sourceLang) },
            onSpeakTarget = {
                val speakText = if (dstMeta.isOralOrPhonetic && translatedTransliteration.isNotBlank() && dstMeta.nmtTag == null) {
                    translatedTransliteration
                } else {
                    translatedOutput
                }
                onSpeak(speakText, targetLang)
            },
            onDismiss = {
                if (isListeningVoice) onFinishVoiceInput()
                onSetFullscreenVisible(false)
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 540.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .padding(horizontal = 16.dp)
                .padding(bottom = if (isLandscapeCompact) 10.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(if (isLandscapeCompact) 8.dp else 12.dp)
        ) {
        // Quick-swap language pills with Hello greeting tooltips
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            @OptIn(ExperimentalMaterial3Api::class)
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltip {
                        Text("Hello in ${srcMeta.label}: ${srcMeta.helloGreeting}")
                    }
                },
                state = rememberTooltipState(),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSource = true
                        }
                        .testTag("translate_source_lang_pill")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = srcMeta.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "“${srcMeta.helloGreeting}”",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwapLanguages()
                },
                modifier = Modifier.testTag("translate_swap_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = stringResource(R.string.translate_swap_desc),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            @OptIn(ExperimentalMaterial3Api::class)
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltip {
                        Text("Hello in ${dstMeta.label}: ${dstMeta.helloGreeting}")
                    }
                },
                state = rememberTooltipState(),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingTarget = true
                        }
                        .testTag("translate_target_lang_pill")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dstMeta.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "“${dstMeta.helloGreeting}”",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Real-time Conversation Mode / Split View mode toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(percent = 50))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = if (!isConversationMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isConversationMode = false
                    }
                    .testTag("translate_tab_split")
            ) {
                Text(
                    text = "Split Cards",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (!isConversationMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = if (isConversationMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isConversationMode = true
                    }
                    .testTag("translate_tab_conversation")
            ) {
                Text(
                    text = "💬 Live Conversation",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isConversationMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        // Offline package status & Offline Language Packs manager trigger
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isPairOfflineReady) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                    contentDescription = null,
                    tint = if (isPairOfflineReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isPairOfflineReady -> "${srcMeta.shortCode} ↔ ${dstMeta.shortCode} ready offline"
                        dstMeta.isOralOrPhonetic -> "${dstMeta.label} · ${dstMeta.scriptNote}"
                        else -> "${dstMeta.label} offline pack available"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isPairOfflineReady) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDownloadPack()
                        },
                        enabled = !isDownloadingModel,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("translate_download_pack_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isDownloadingModel) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.translate_download_model),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSetOfflinePacksVisible(true)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("translate_manage_packs_button")
                ) {
                    Text(
                        text = "Packs (${installedPacks.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        @Composable
        fun SourceCard(cardModifier: Modifier) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = cardModifier
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isLandscapeCompact) 10.dp else 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        placeholder = {
                            Text(
                                stringResource(R.string.translate_placeholder),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("translate_input_field")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PressAndSpeakPillButton(
                            isListening = isListeningVoice,
                            idleLabel = if (isLandscapeCompact) "Speak" else "Tap or Hold to Speak",
                            listeningLabel = "Listening…",
                            onPressStart = { holdMode ->
                                if (hasMicPermission()) {
                                    onStartVoiceInput(holdMode, false)
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            onPressEnd = onFinishVoiceInput,
                            modifier = Modifier.testTag("translate_mic_button")
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (inputText.isNotEmpty()) {
                                IconButton(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSpeak(inputText, sourceLang)
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = stringResource(R.string.translate_speak_desc),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInputChange("")
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear text",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        @Composable
        fun TargetCard(cardModifier: Modifier) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = cardModifier.animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isLandscapeCompact) 12.dp else 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isTranslating) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Translating…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = translatedOutput,
                                style = if (isLandscapeCompact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (translatedTransliteration.isNotBlank() &&
                                translatedOutput.isNotBlank() &&
                                !translatedTransliteration.equals(translatedOutput, ignoreCase = true)
                            ) {
                                Text(
                                    text = "Phonetic: $translatedTransliteration",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val badgeText = buildString {
                            append(dstMeta.shortCode)
                            if (translationEngineLabel.isNotBlank()) {
                                append(" · ")
                                append(translationEngineLabel)
                            } else if (dstMeta.scriptNote.isNotBlank()) {
                                append(" · ")
                                append(dstMeta.scriptNote)
                            }
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val speakText = if (dstMeta.isOralOrPhonetic && translatedTransliteration.isNotBlank() && dstMeta.nmtTag == null) {
                                    translatedTransliteration
                                } else {
                                    translatedOutput
                                }
                                onSpeak(speakText, targetLang)
                            },
                            enabled = translatedOutput.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Speak translated phrase",
                                tint = if (translatedOutput.isNotBlank()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        if (isConversationMode) {
            ConversationModeView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                srcMeta = srcMeta,
                dstMeta = dstMeta,
                conversationHistory = conversationHistory,
                isListeningVoice = isListeningVoice,
                isTranslating = isTranslating,
                onStartMic = { fromTarget ->
                    pendingFromTargetSpeaker = fromTarget
                    if (hasMicPermission()) {
                        onStartVoiceInput(false, fromTarget)
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onFinishMic = onFinishVoiceInput,
                onSpeak = onSpeak,
                onClear = { conversationHistory.clear() }
            )
        } else if (isLandscapeCompact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SourceCard(Modifier.weight(1f).fillMaxHeight())
                TargetCard(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            SourceCard(Modifier.fillMaxWidth().weight(1f))
            TargetCard(Modifier.fillMaxWidth().weight(1f))
        }

        // High-contrast "Fullscreen Speak & Translate" CTA button (always accessible)
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onSetFullscreenVisible(true)
            },
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isLandscapeCompact) 48.dp else 54.dp)
                .padding(bottom = 2.dp)
                .testTag("translate_fullscreen_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Fullscreen Speak & Translate")
        }
    }
    }
}

/**
 * Tactile Press-and-Hold Speak button.
 * Supports holding continuously for multi-sentence dictation (releasing finalizes speech),
 * plus quick tap-to-toggle fallback for accessibility.
 */
@Composable
fun PressAndSpeakPillButton(
    isListening: Boolean,
    idleLabel: String,
    listeningLabel: String,
    onPressStart: (holdMode: Boolean) -> Unit,
    onPressEnd: () -> Unit,
    modifier: Modifier = Modifier,
    containerColorOverride: Color? = null,
    contentColorOverride: Color? = null
) {
    val haptic = LocalHapticFeedback.current
    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isListening) {
            MaterialTheme.colorScheme.error
        } else {
            containerColorOverride ?: MaterialTheme.colorScheme.primary
        },
        label = "mic_bg"
    )
    val fgColor = if (isListening) {
        MaterialTheme.colorScheme.onError
    } else {
        contentColorOverride ?: MaterialTheme.colorScheme.onPrimary
    }

    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = bgColor,
        shadowElevation = if (isListening) 8.dp else 2.dp,
        modifier = modifier
            .scale(pulseScale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(percent = 50))
            .pointerInput(isListening) {
                detectTapGestures(
                    onPress = {
                        if (isListening) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPressEnd()
                            tryAwaitRelease()
                            return@detectTapGestures
                        }
                        val pressedAt = System.currentTimeMillis()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        // Start with auto-stop end-of-speech enabled so quick tap automatically
                        // translates and speaks out the target language once the user stops talking.
                        onPressStart(false)
                        val released = tryAwaitRelease()
                        val heldMs = System.currentTimeMillis() - pressedAt
                        if (released && heldMs >= 260L) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPressEnd()
                        }
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                contentDescription = idleLabel,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isListening) listeningLabel else idleLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = fgColor
            )
        }
    }
}

/**
 * Interactive Fullscreen Speak & Translate mode allowing live voice dictation,
 * instant language swap, editable input, and loud speech playback on a high-contrast stage.
 */
@Composable
private fun FullscreenSpeakAndTranslateDialog(
    sourceLabel: String,
    sourceShort: String,
    targetLabel: String,
    targetShort: String,
    inputText: String,
    translatedOutput: String,
    translatedTransliteration: String = "",
    isTranslating: Boolean,
    isListeningVoice: Boolean,
    onInputChange: (String) -> Unit,
    onSwapLanguages: () -> Unit,
    onPickSource: () -> Unit,
    onPickTarget: () -> Unit,
    onPressSpeak: (holdMode: Boolean) -> Unit,
    onReleaseSpeak: () -> Unit,
    onSpeakSource: () -> Unit,
    onSpeakTarget: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val bgColor = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val onBg = MaterialTheme.colorScheme.onBackground
    val primary = MaterialTheme.colorScheme.primary

    AnimatedRightPopupDialog(
        onDismiss = onDismiss,
        fullScreen = true
    ) { requestDismiss ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Language Switcher + Close Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = cardColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPickSource()
                            }
                    ) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = onBg,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwapLanguages()
                        },
                        modifier = Modifier.testTag("fullscreen_swap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap languages",
                            tint = primary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPickTarget()
                            }
                    ) {
                        Text(
                            text = targetLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        requestDismiss()
                    },
                    modifier = Modifier.testTag("fullscreen_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close fullscreen",
                        tint = onBg,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Middle Interactive Source + Large Placard Output Stage
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Editable & Speakable Source Strip
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cardColor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "YOU ($sourceShort)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row {
                                if (inputText.isNotBlank()) {
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSpeakSource()
                                    }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Speak source phrase",
                                            tint = primary
                                        )
                                    }
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onInputChange("")
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear phrase",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        TextField(
                            value = inputText,
                            onValueChange = onInputChange,
                            placeholder = {
                                Text(
                                    text = "Hold Speak below or type in $sourceLabel…",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            },
                            textStyle = MaterialTheme.typography.titleMedium.copy(color = onBg),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Giant High-Contrast Translated Placard
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.5.dp, primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = targetLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = primary
                        )
                        HorizontalDivider(color = primary.copy(alpha = 0.25f))

                        if (isTranslating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 24.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Text(
                                    text = "Translating…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primary
                                )
                            }
                        } else {
                            Text(
                                text = translatedOutput,
                                color = onBg,
                                fontSize = if (translatedOutput.length > 60) 28.sp else 38.sp,
                                lineHeight = if (translatedOutput.length > 60) 36.sp else 46.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                            if (translatedTransliteration.isNotBlank() &&
                                translatedOutput.isNotBlank() &&
                                !translatedTransliteration.equals(translatedOutput, ignoreCase = true)
                            ) {
                                Text(
                                    text = translatedTransliteration,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar: Press & Hold Speak + Speak Translation + Reply Swap
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PressAndSpeakPillButton(
                        isListening = isListeningVoice,
                        idleLabel = "Speak ($sourceShort)",
                        listeningLabel = "Listening…",
                        onPressStart = onPressSpeak,
                        onPressEnd = onReleaseSpeak,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fullscreen_hold_speak_button")
                    )

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSpeakTarget()
                        },
                        enabled = translatedOutput.isNotBlank(),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("fullscreen_speak_aloud_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak aloud")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Speak ($targetShort)")
                    }
                }

                // Quick conversation reverse button
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwapLanguages()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Switch to $targetLabel ($targetShort) to reply",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

data class ConversationTurn(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isSource: Boolean,
    val speakerLangShort: String,
    val spokenText: String,
    val translatedText: String,
    val transliteration: String = ""
)

@Composable
private fun ConversationModeView(
    modifier: Modifier = Modifier,
    srcMeta: LanguageOption,
    dstMeta: LanguageOption,
    conversationHistory: List<ConversationTurn>,
    isListeningVoice: Boolean,
    isTranslating: Boolean,
    onStartMic: (fromTarget: Boolean) -> Unit,
    onFinishMic: () -> Unit,
    onSpeak: (String, String) -> Unit,
    onClear: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    LaunchedEffect(conversationHistory.size) {
        if (conversationHistory.isNotEmpty()) {
            listState.animateScrollToItem(conversationHistory.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Conversation History Header + Clear Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = "Live Dialogue (${conversationHistory.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (conversationHistory.isNotEmpty()) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClear()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear conversation",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Scrollable Chat Stream
        if (conversationHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Real-Time Natural Conversation",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Speak complete sentences in ${srcMeta.label} or ${dstMeta.label}. Translates naturally in real-time preserving full context and grammar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(conversationHistory, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (item.isSource) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (item.isSource) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (item.isSource) "${srcMeta.label} (${item.speakerLangShort})"
                                    else "${dstMeta.label} (${item.speakerLangShort})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (item.isSource) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.secondary
                                )
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val targetLangCode = if (item.isSource) dstMeta.code else srcMeta.code
                                        onSpeak(item.translatedText, targetLangCode)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Speak translation",
                                        tint = if (item.isSource) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Original Spoken Sentence
                            Text(
                                text = item.spokenText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            HorizontalDivider(
                                color = if (item.isSource) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                            )

                            // Complete Natural Translated Sentence
                            Text(
                                text = item.translatedText,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (item.isSource) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondary
                            )

                            if (item.transliteration.isNotBlank() &&
                                !item.transliteration.equals(item.translatedText, ignoreCase = true)
                            ) {
                                Text(
                                    text = "Phonetic: ${item.transliteration}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isTranslating) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                Text(
                    text = "Translating sentence naturally…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Bottom Dual-Mic Deck
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mic 1: Person A (Source)
            PressAndSpeakPillButton(
                isListening = isListeningVoice,
                idleLabel = "Speak ${srcMeta.shortCode}",
                listeningLabel = "Listening…",
                onPressStart = { _ -> onStartMic(false) },
                onPressEnd = onFinishMic,
                modifier = Modifier.weight(1f)
            )

            // Mic 2: Person B (Target)
            PressAndSpeakPillButton(
                isListening = isListeningVoice,
                idleLabel = "Speak ${dstMeta.shortCode}",
                listeningLabel = "Listening…",
                onPressStart = { _ -> onStartMic(true) },
                onPressEnd = onFinishMic,
                containerColorOverride = MaterialTheme.colorScheme.secondary,
                contentColorOverride = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

