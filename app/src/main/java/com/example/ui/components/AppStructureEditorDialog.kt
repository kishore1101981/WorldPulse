package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppMode
import com.example.update.DeveloperPreferences

private data class RemovableSectionSpec(
    val mode: AppMode,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val OwnerEditableSections = listOf(
    RemovableSectionSpec(
        mode = AppMode.FLIGHTS,
        title = "Flights",
        subtitle = "Flight search, status, departures & Hero route card",
        icon = Icons.Outlined.Flight
    ),
    RemovableSectionSpec(
        mode = AppMode.LIVE_MAP,
        title = "Live Radar",
        subtitle = "Open-map aircraft radar tab & Home radar card",
        icon = Icons.Outlined.Map
    ),
    RemovableSectionSpec(
        mode = AppMode.TIME,
        title = "World Time",
        subtitle = "Global time zones & Home clock waveform card",
        icon = Icons.Outlined.Schedule
    ),
    RemovableSectionSpec(
        mode = AppMode.CONVERT,
        title = "Currency & Units",
        subtitle = "Live FX & unit converter tab + Home rate card",
        icon = Icons.Outlined.CurrencyExchange
    ),
    RemovableSectionSpec(
        mode = AppMode.TRANSLATE,
        title = "Translator",
        subtitle = "Voice/text translator tab + Home translator card",
        icon = Icons.Outlined.Translate
    ),
    RemovableSectionSpec(
        mode = AppMode.COMPASS,
        title = "Live Compass",
        subtitle = "Embedded Home compass card & precision dial",
        icon = Icons.Outlined.Explore
    )
)

/**
 * Owner-only App Structure Editor gated behind a 4-digit passcode (entered twice on first setup)
 * stored as a salted SHA-256 hash inside the local owner backend cache.
 * Changes affect only this owner device — never other users.
 */
@Composable
fun AppStructureEditorDialog(
    hiddenSections: Set<String>,
    onUpdateHiddenSections: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var hasSavedPasscode by remember { mutableStateOf(DeveloperPreferences.hasOwnerPasscode(context)) }
    var isUnlocked by remember { mutableStateOf(false) }
    var isChangingPasscode by remember { mutableStateOf(false) }

    // Setup / verify states
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var verifyPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingDeleteMode by remember { mutableStateOf<RemovableSectionSpec?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .heightIn(max = 680.dp)
                .testTag("owner_structure_editor_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Outlined.Tune else Icons.Outlined.Lock,
                            contentDescription = "Owner Structure Editor",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "App Structure (Owner)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    !hasSavedPasscode || isChangingPasscode -> "Set a 4-digit passcode (enter twice)"
                                    !isUnlocked -> "Passcode required to edit sections"
                                    else -> "Owner-only · Changes stay on this device"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    DistortionWaveIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("structure_editor_close_button")
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close Structure Editor")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                when {
                    // STEP 1: Create or update 4-digit passcode (entered twice)
                    !hasSavedPasscode || isChangingPasscode -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Remove accidental or unused sections strictly on this owner device. Enter a 4-digit passcode twice to save it securely in the local backend cache.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = firstPin,
                                onValueChange = { raw ->
                                    firstPin = raw.filter { it in '0'..'9' }.take(4)
                                    errorText = null
                                },
                                label = { Text("Enter 4-digit passcode") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_passcode_first_input")
                            )

                            OutlinedTextField(
                                value = confirmPin,
                                onValueChange = { raw ->
                                    confirmPin = raw.filter { it in '0'..'9' }.take(4)
                                    errorText = null
                                },
                                label = { Text("Re-enter 4-digit passcode") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_passcode_confirm_input")
                            )

                            AnimatedVisibility(visible = errorText != null, enter = fadeIn(), exit = fadeOut()) {
                                Text(
                                    text = errorText.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                if (isChangingPasscode) {
                                    DistortionWaveTextButton(
                                        onClick = {
                                            isChangingPasscode = false
                                            firstPin = ""
                                            confirmPin = ""
                                            errorText = null
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                                DistortionWaveButton(
                                    onClick = {
                                        when {
                                            !DeveloperPreferences.isValidFourDigitPasscode(firstPin) ->
                                                errorText = "Passcode must be exactly 4 digits (0–9)."
                                            firstPin != confirmPin ->
                                                errorText = "Passcodes do not match. Re-enter both fields."
                                            DeveloperPreferences.saveOwnerPasscode(context, firstPin) -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                hasSavedPasscode = true
                                                isChangingPasscode = false
                                                isUnlocked = true
                                                firstPin = ""
                                                confirmPin = ""
                                                statusMessage = "Owner passcode saved in backend cache."
                                            }
                                            else -> errorText = "Could not save passcode. Try again."
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("owner_passcode_save_button")
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save & Unlock")
                                }
                            }
                        }
                    }

                    // STEP 2: Verify existing 4-digit passcode
                    !isUnlocked -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Enter your 4-digit owner passcode to delete or restore sections on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = verifyPin,
                                onValueChange = { raw ->
                                    verifyPin = raw.filter { it in '0'..'9' }.take(4)
                                    errorText = null
                                },
                                label = { Text("4-digit passcode") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_passcode_verify_input")
                            )
                            AnimatedVisibility(visible = errorText != null, enter = fadeIn(), exit = fadeOut()) {
                                Text(
                                    text = errorText.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                DistortionWaveButton(
                                    onClick = {
                                        if (DeveloperPreferences.verifyOwnerPasscode(context, verifyPin)) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isUnlocked = true
                                            verifyPin = ""
                                            errorText = null
                                            statusMessage = null
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            errorText = "Incorrect passcode. Please try again."
                                            verifyPin = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("owner_passcode_unlock_button")
                                ) {
                                    Text("Unlock Editor")
                                }
                            }
                        }
                    }

                    // STEP 3: Unlocked owner structure editor
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = statusMessage
                                            ?: "Hidden sections are removed only for you on this device. All other users still see the full app. Home & Settings stay protected.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            items(OwnerEditableSections, key = { it.mode.name }) { spec ->
                                val isHidden = spec.mode.name in hiddenSections
                                val isConfirmingDelete = pendingDeleteMode?.mode == spec.mode
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isHidden) {
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                                    },
                                    border = BorderStroke(
                                        0.85.dp,
                                        if (isHidden) MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = spec.icon,
                                                contentDescription = spec.title,
                                                tint = if (isHidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = spec.title,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (isHidden) "Removed on this device" else spec.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isHidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (isHidden) {
                                                DistortionWaveOutlinedButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onUpdateHiddenSections(hiddenSections - spec.mode.name)
                                                        statusMessage = "Restored ${spec.title}."
                                                    },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("restore_section_${spec.mode.name.lowercase()}")
                                                ) {
                                                    Text("Restore")
                                                }
                                            } else {
                                                Switch(
                                                    checked = true,
                                                    onCheckedChange = {
                                                        pendingDeleteMode = spec
                                                    },
                                                    modifier = Modifier.testTag("toggle_section_${spec.mode.name.lowercase()}")
                                                )
                                            }
                                        }

                                        AnimatedVisibility(visible = isConfirmingDelete) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Delete ${spec.title} from this device?",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                DistortionWaveTextButton(
                                                    onClick = { pendingDeleteMode = null },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text("Keep")
                                                }
                                                DistortionWaveButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        onUpdateHiddenSections(hiddenSections + spec.mode.name)
                                                        pendingDeleteMode = null
                                                        statusMessage = "Deleted ${spec.title} for owner view only."
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = MaterialTheme.colorScheme.error
                                                    ),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("confirm_delete_section_${spec.mode.name.lowercase()}")
                                                ) {
                                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Delete")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DistortionWaveTextButton(
                                onClick = {
                                    isChangingPasscode = true
                                    firstPin = ""
                                    confirmPin = ""
                                    errorText = null
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("owner_change_passcode_button")
                            ) {
                                Text("Change PIN")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (hiddenSections.isNotEmpty()) {
                                    DistortionWaveTextButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onUpdateHiddenSections(emptySet())
                                            statusMessage = "All sections restored."
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("owner_restore_all_sections_button")
                                    ) {
                                        Icon(Icons.Outlined.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Restore All")
                                    }
                                }
                                DistortionWaveButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("owner_structure_done_button")
                                ) {
                                    Text("Done")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
