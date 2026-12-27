package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated Footer Trigger at the bottom of the app:
 * - Label: v[Current Version] • Made with ☕ & code
 * - 5 rapid taps within 2 seconds unlocks the version timeline.
 * - Progressive Micro-Animations:
 *   - Taps 1-2: Subtle scale bounce (0.95 -> 1.05)
 *   - Taps 3-4: Gentle horizontal shake/wiggle + floating hint: "2 more taps to unlock time-travel..."
 *   - Tap 5: Glitch-flash celebratory unlock into timeline view
 */
@Composable
fun AnimatedVersionFooterTrigger(
    modifier: Modifier = Modifier,
    onUnlock: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var tapCount by remember { mutableIntStateOf(0) }
    var firstTapTimeMs by remember { mutableLongStateOf(0L) }
    var hintMessage by remember { mutableStateOf<String?>(null) }
    var isFlashUnlocked by remember { mutableStateOf(false) }

    val scaleAnim = remember { Animatable(1f) }
    val shakeAnim = remember { Animatable(0f) }

    fun handleTap() {
        val now = System.currentTimeMillis()
        if (now - firstTapTimeMs > 2000L) {
            tapCount = 1
            firstTapTimeMs = now
        } else {
            tapCount += 1
        }

        when (tapCount) {
            1, 2 -> {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                hintMessage = null
                scope.launch {
                    scaleAnim.animateTo(0.95f, animationSpec = tween(70))
                    scaleAnim.animateTo(1.05f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    scaleAnim.animateTo(1f, animationSpec = tween(100))
                }
            }
            3, 4 -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val remaining = 5 - tapCount
                hintMessage = "$remaining more tap${if (remaining > 1) "s" else ""} to unlock time-travel..."
                scope.launch {
                    // Gentle horizontal shake / wiggle
                    shakeAnim.animateTo(-8f, animationSpec = tween(50))
                    shakeAnim.animateTo(8f, animationSpec = tween(50))
                    shakeAnim.animateTo(-6f, animationSpec = tween(50))
                    shakeAnim.animateTo(6f, animationSpec = tween(50))
                    shakeAnim.animateTo(0f, animationSpec = tween(50))
                }
            }
            5 -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                hintMessage = "🚀 Time-travel unlocked!"
                isFlashUnlocked = true
                tapCount = 0
                firstTapTimeMs = 0L
                scope.launch {
                    scaleAnim.animateTo(1.15f, animationSpec = tween(120, easing = FastOutSlowInEasing))
                    scaleAnim.animateTo(1f, animationSpec = tween(120))
                    delay(180)
                    isFlashUnlocked = false
                    onUnlock()
                }
            }
            else -> {
                tapCount = 1
                firstTapTimeMs = now
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating tooltip/toast for taps 3-4
        AnimatedVisibility(
            visible = hintMessage != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(250))
        ) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                shadowElevation = 6.dp,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = hintMessage.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Subtle footer label: v[Current Version] • Made with ☕ & code
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isFlashUnlocked) {
                Color(0xFF38BDF8).copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isFlashUnlocked) Color(0xFF38BDF8) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .scale(scaleAnim.value)
                .graphicsLayer { translationX = shakeAnim.value }
                .clickable { handleTap() }
                .testTag("animated_version_footer_trigger")
        ) {
            Box(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME} • Made with ☕ & code",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
