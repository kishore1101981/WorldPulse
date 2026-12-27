package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LanguageCatalog
import com.example.data.model.LanguageOption
import com.example.engine.OfflineLanguagePackManager
import com.example.engine.OfflinePackInfo

private enum class PackFilterTab(val label: String) {
    INDIAN("Indian Priority"),
    DOWNLOADED("Downloaded"),
    ORAL("Oral / Phonetic"),
    ALL("All Worldwide")
}

@Composable
fun OfflineLanguagePacksDialog(
    installedPacks: Map<String, OfflinePackInfo>,
    downloadingProgress: Map<String, Int>,
    activeSourceCode: String,
    activeTargetCode: String,
    onDownloadPack: (String) -> Unit,
    onDeletePack: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf(PackFilterTab.INDIAN) }

    val filteredLanguages = remember(query, filterTab, installedPacks) {
        val base = LanguageCatalog.search(
            query = query,
            onlyIndian = filterTab == PackFilterTab.INDIAN,
            onlyOral = filterTab == PackFilterTab.ORAL
        )
        val filtered = if (filterTab == PackFilterTab.DOWNLOADED) {
            base.filter { it.code in installedPacks }
        } else {
            base
        }
        // Surface currently selected source/target and downloaded packs neatly while preserving Indian priority
        filtered.sortedBy { lang ->
            when {
                lang.code == activeSourceCode || lang.code == activeTargetCode -> 0
                lang.isIndianPriority -> 1
                else -> 2
            }
        }
    }

    val totalBytes = remember(installedPacks) {
        installedPacks.values.sumOf { it.sizeBytes }
    }

    AnimatedRightPopupDialog(
        onDismiss = onDismiss,
        fullScreen = true
    ) { requestDismiss ->
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("offline_packs_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline Language Packs",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${installedPacks.size} installed (${OfflineLanguagePackManager.formatSize(totalBytes)}) · ${LanguageCatalog.all.size} languages",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            requestDismiss()
                        },
                        modifier = Modifier.testTag("offline_packs_close")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close offline packs",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null
                        )
                    },
                    placeholder = { Text("Search Saurashtra, Tulu, Maithili, Odia, Hindi…") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offline_packs_search")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PackFilterTab.entries.forEach { tab ->
                        val countLabel = when (tab) {
                            PackFilterTab.INDIAN -> "${tab.label} (${LanguageCatalog.indianCount})"
                            PackFilterTab.DOWNLOADED -> "${tab.label} (${installedPacks.size})"
                            PackFilterTab.ORAL -> tab.label
                            PackFilterTab.ALL -> "${tab.label} (${LanguageCatalog.all.size})"
                        }
                        FilterChip(
                            selected = filterTab == tab,
                            onClick = { filterTab = tab },
                            label = { Text(countLabel) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                if (filteredLanguages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (filterTab == PackFilterTab.DOWNLOADED) {
                                "No downloaded language packages yet. Switch to Indian Priority or All Worldwide to download."
                            } else {
                                "No matching languages found."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredLanguages, key = { it.code }) { lang ->
                            OfflinePackRow(
                                lang = lang,
                                packInfo = installedPacks[lang.code],
                                progress = downloadingProgress[lang.code],
                                isActivePair = lang.code == activeSourceCode || lang.code == activeTargetCode,
                                onDownload = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDownloadPack(lang.code)
                                },
                                onDelete = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDeletePack(lang.code)
                                }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflinePackRow(
    lang: LanguageOption,
    packInfo: OfflinePackInfo?,
    progress: Int?,
    isActivePair: Boolean,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    val isDownloading = progress != null
    val isDownloaded = packInfo != null
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDownloaded) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isActivePair) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = lang.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (lang.nativeName != lang.label) {
                        Text(
                            text = lang.nativeName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (lang.isOralOrPhonetic) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "Oral / Phonetic",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isDownloaded && packInfo != null) {
                            val size = OfflineLanguagePackManager.formatSize(packInfo.sizeBytes)
                            val countText = if (packInfo.phraseCount > 0) " · ${packInfo.phraseCount} phrases" else ""
                            "Ready offline · $size$countText"
                        } else {
                            lang.packTypeLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDownloaded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                if (lang.scriptNote.isNotBlank()) {
                    Text(
                        text = lang.scriptNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                isDownloading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${progress ?: 0}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                isDownloaded -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = "${lang.label} offline ready",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_pack_${lang.code}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove ${lang.label} offline pack",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                else -> {
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier.testTag("download_pack_${lang.code}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = "Download ${lang.label} offline pack",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
