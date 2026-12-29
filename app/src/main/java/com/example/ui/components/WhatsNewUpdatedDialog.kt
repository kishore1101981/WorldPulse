package com.example.ui.components

import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R

data class AppUpgradeSummary(
    val previousVersionName: String?,
    val newVersionName: String,
    val newVersionCode: Int,
    val highlights: List<String>
)

object AppUpgradeTracker {
    private const val PREFS_NAME = "worldpulse_update_prefs"
    private const val KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code"
    private const val KEY_LAST_SEEN_VERSION_NAME = "last_seen_version_name"

    private val currentHighlights = listOf(
        "Centered App Icon Everywhere: Re-centered the golden orbit WorldPulse emblem across launcher icons (66dp adaptive safe zone & round mipmaps), update notifications, in-app header badge, and splash/update views.",
        "Pure-Canvas 0%–100% Download Effects Stage: Removed the update video and upgraded the Automatic Update screen with orbital radar sweeps, expanding sonar pulse waves, inward energy streams, multi-harmonic aurora ribbons, flight trajectory arc, and 100% completion starburst.",
        "Orbit HUD Home Dashboard & Live Route Sanity: Unified instant search across airports, currencies, time zones, and languages with corridor-verified Google Flights search."
    )

    /**
     * Returns an [AppUpgradeSummary] if the app was automatically updated to a newer
     * version since the user last saw this dialog; otherwise returns null.
     */
    fun checkForRecentUpgrade(context: Context): AppUpgradeSummary? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastCode = prefs.getInt(KEY_LAST_SEEN_VERSION_CODE, -1)
        val lastName = prefs.getString(KEY_LAST_SEEN_VERSION_NAME, null)
        val currentCode = BuildConfig.VERSION_CODE
        val currentName = BuildConfig.VERSION_NAME

        val isUpgradeFromSaved = lastCode in 1 until currentCode
        val isUpgradeFromPackageTimes = if (lastCode == -1) {
            runCatching {
                val pm = context.packageManager
                val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        context.packageName,
                        android.content.pm.PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(context.packageName, 0)
                }
                pkgInfo.lastUpdateTime > pkgInfo.firstInstallTime + 60_000L
            }.getOrDefault(false)
        } else {
            false
        }

        return if (isUpgradeFromSaved || isUpgradeFromPackageTimes) {
            AppUpgradeSummary(
                previousVersionName = lastName?.takeIf { it.isNotBlank() },
                newVersionName = currentName,
                newVersionCode = currentCode,
                highlights = currentHighlights
            )
        } else {
            if (lastCode == -1) {
                markCurrentVersionSeen(context)
            }
            null
        }
    }

    private const val KEY_PREVIOUS_VERSION_NAME = "previous_version_name"

    fun getPreviousVersionName(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prev = prefs.getString(KEY_PREVIOUS_VERSION_NAME, null)?.takeIf {
            it.isNotBlank() && it != BuildConfig.VERSION_NAME
        }
        return prev ?: prefs.getString(KEY_LAST_SEEN_VERSION_NAME, null)?.takeIf {
            it.isNotBlank() && it != BuildConfig.VERSION_NAME
        }
    }

    fun markCurrentVersionSeen(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastSavedName = prefs.getString(KEY_LAST_SEEN_VERSION_NAME, null)
        val editor = prefs.edit()
        if (!lastSavedName.isNullOrBlank() && lastSavedName != BuildConfig.VERSION_NAME) {
            editor.putString(KEY_PREVIOUS_VERSION_NAME, lastSavedName)
        }
        editor
            .putInt(KEY_LAST_SEEN_VERSION_CODE, BuildConfig.VERSION_CODE)
            .putString(KEY_LAST_SEEN_VERSION_NAME, BuildConfig.VERSION_NAME)
            .apply()
    }
}

@Composable
fun WhatsNewUpdatedDialog(
    summary: AppUpgradeSummary,
    onClose: () -> Unit
) {
    AnimatedRightPopupDialog(
        onDismiss = onClose
    ) { requestDismiss ->
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0C0C0F),
            contentColor = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(
                    width = 1.dp,
                    color = Color(0xFF3F3F46),
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("whats_new_updated_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF040D1A))
                                .border(
                                    width = 1.3.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFBBF24), Color(0xFF38BDF8), Color(0xFFFDE68A))
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
                                contentDescription = "WorldPulse updated icon",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = "WorldPulse Updated!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            val versionText = if (summary.previousVersionName != null) {
                                "v${summary.previousVersionName} → v${summary.newVersionName} (Build ${summary.newVersionCode})"
                            } else {
                                "Now on v${summary.newVersionName} (Build ${summary.newVersionCode})"
                            }
                            Text(
                                text = versionText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE4E4E7)
                                )
                            )
                        }
                    }
                    IconButton(
                        onClick = requestDismiss,
                        modifier = Modifier.testTag("updated_popup_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close update details",
                            tint = Color.White
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF27272A))

                Text(
                    text = "What's new in this version",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    summary.highlights.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = item,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                color = Color(0xFFF4F4F5)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = requestDismiss,
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF09090B)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("updated_popup_close_button")
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
