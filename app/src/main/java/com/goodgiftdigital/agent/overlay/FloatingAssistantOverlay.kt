package com.goodgiftdigital.agent.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.goodgiftdigital.agent.automation.EngineStatus
import com.goodgiftdigital.agent.design.GgdDanger
import com.goodgiftdigital.agent.design.GgdOrange
import com.goodgiftdigital.agent.design.GgdOrangeAccent
import com.goodgiftdigital.agent.design.GgdSuccess
import com.goodgiftdigital.agent.design.StatusPill
import kotlin.math.roundToInt

/**
 * Movable in-app floating assistant bubble & expandable control panel.
 *
 * Runs strictly inside the app window (no SYSTEM_ALERT_WINDOW permission required),
 * staying compliant with Google Play Creator Program guidelines.
 */
@Composable
fun FloatingAssistantOverlay(
    status: EngineStatus,
    isEmergencyStopped: Boolean,
    inAppEngineReady: Boolean,
    maxWidthPx: Float,
    maxHeightPx: Float,
    onStartAssistant: () -> Unit,
    onStopAssistant: () -> Unit,
    onInspect: () -> Unit,
    onEmergencyStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val bubbleSizePx = with(density) { 56.dp.toPx() }
    val marginPx = with(density) { 16.dp.toPx() }
    val bottomSafePx = with(density) { 104.dp.toPx() }
    val topSafePx = with(density) { 80.dp.toPx() }

    var expanded by remember { mutableStateOf(false) }
    var offsetX by remember(maxWidthPx) {
        mutableFloatStateOf((maxWidthPx - bubbleSizePx - marginPx).coerceAtLeast(marginPx))
    }
    var offsetY by remember(maxHeightPx) {
        mutableFloatStateOf((maxHeightPx - bubbleSizePx - bottomSafePx).coerceAtLeast(topSafePx))
    }

    val floatingCd = stringResource(R.string.floating_assistant_cd)

    Box(modifier = modifier) {
        // Expandable assistant control panel anchored near bottom-center
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 92.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, MaterialTheme.shapes.large)
                    .testTag("floating_assistant_panel"),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, GgdOrange.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GgdOrangeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Floating Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { expanded = false },
                            modifier = Modifier.testTag("floating_panel_close")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close assistant panel",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = if (inAppEngineReady) "Engine Ready" else "Disconnected",
                            active = inAppEngineReady && !isEmergencyStopped,
                            color = when {
                                isEmergencyStopped -> GgdDanger
                                inAppEngineReady -> GgdSuccess
                                else -> GgdOrangeAccent
                            }
                        )
                        StatusPill(
                            label = "In-App Overlay",
                            active = true,
                            color = GgdOrangeAccent,
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "CURRENT TASK",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = status.currentTaskLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = status.lastResultMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (status.assistantActive) onStopAssistant() else onStartAssistant()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("floating_toggle_assistant"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status.assistantActive) {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        ) {
                            Icon(
                                imageVector = if (status.assistantActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (status.assistantActive) "Stop" else "Start")
                        }

                        OutlinedButton(
                            onClick = onInspect,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("floating_inspect_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Scan")
                        }
                    }

                    Button(
                        onClick = onEmergencyStop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("floating_emergency_stop"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GgdDanger,
                            contentColor = androidx.compose.ui.graphics.Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StopCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEmergencyStopped) "RESET EMERGENCY STOP" else "EMERGENCY STOP",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Draggable floating bubble
        Surface(
            onClick = { expanded = !expanded },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(
                width = 2.dp,
                color = when {
                    isEmergencyStopped -> GgdDanger
                    status.assistantActive -> GgdSuccess
                    else -> GgdOrange
                }
            ),
            shadowElevation = 10.dp,
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .size(56.dp)
                .pointerInput(maxWidthPx, maxHeightPx) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val upperX = (maxWidthPx - bubbleSizePx - marginPx).coerceAtLeast(marginPx)
                        val upperY = (maxHeightPx - bubbleSizePx - bottomSafePx).coerceAtLeast(topSafePx)
                        offsetX = (offsetX + dragAmount.x).coerceIn(marginPx, upperX)
                        offsetY = (offsetY + dragAmount.y).coerceIn(topSafePx, upperY)
                    }
                }
                .testTag("floating_assistant_bubble")
                .semantics { contentDescription = floatingCd }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = when {
                        isEmergencyStopped -> GgdDanger
                        status.assistantActive -> GgdSuccess
                        else -> GgdOrangeAccent
                    },
                    modifier = Modifier.size(24.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isEmergencyStopped -> GgdDanger
                                status.assistantActive -> GgdSuccess
                                else -> GgdOrange
                            }
                        )
                )
            }
        }
    }
}
