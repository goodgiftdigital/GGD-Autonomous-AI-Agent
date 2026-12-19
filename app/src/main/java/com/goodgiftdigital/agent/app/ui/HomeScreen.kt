package com.goodgiftdigital.agent.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.goodgiftdigital.agent.accessibility.AppLauncher
import com.goodgiftdigital.agent.app.AgentUiState
import com.goodgiftdigital.agent.data.ExecutionLogEntity
import com.goodgiftdigital.agent.design.GgdDanger
import com.goodgiftdigital.agent.design.GgdDangerContainer
import com.goodgiftdigital.agent.design.GgdOrange
import com.goodgiftdigital.agent.design.GgdOrangeAccent
import com.goodgiftdigital.agent.design.GgdSuccess
import com.goodgiftdigital.agent.design.GgdSuccessContainer
import com.goodgiftdigital.agent.design.GgdWarningContainer
import com.goodgiftdigital.agent.design.MetricTile
import com.goodgiftdigital.agent.design.SectionHeader
import com.goodgiftdigital.agent.design.StatusPill
import com.goodgiftdigital.agent.design.formatTimestamp

@Composable
fun HomeScreen(
    uiState: AgentUiState,
    onStartAssistant: () -> Unit,
    onStopAssistant: () -> Unit,
    onInspectScreen: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenLogs: () -> Unit,
    onLaunchTarget: (String) -> Unit,
    onResetEmergencyStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.engineStatus.lastSnapshot

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AnimatedVisibility(visible = uiState.isEmergencyStopped) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = GgdDangerContainer,
                    border = BorderStroke(1.dp, GgdDanger)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = GgdDanger
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Emergency STOP Active",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "All automation commands are blocked until reset.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onResetEmergencyStop,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_reset_stop_button")
                        ) {
                            Text("RESET", color = GgdOrangeAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Branded Hero Banner Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GgdOrange.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ggd_hero_banner),
                        contentDescription = stringResource(R.string.hero_banner_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xEE111111),
                                        Color(0xB8111111),
                                        Color(0x33111111)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = when {
                                    uiState.isEmergencyStopped -> "STOPPED"
                                    uiState.engineStatus.assistantActive -> "ACTIVE"
                                    else -> "READY"
                                },
                                active = uiState.engineStatus.assistantActive && !uiState.isEmergencyStopped,
                                color = when {
                                    uiState.isEmergencyStopped -> GgdDanger
                                    uiState.engineStatus.assistantActive -> GgdSuccess
                                    else -> GgdOrangeAccent
                                },
                                containerColor = when {
                                    uiState.isEmergencyStopped -> GgdDangerContainer
                                    uiState.engineStatus.assistantActive -> GgdSuccessContainer
                                    else -> GgdWarningContainer
                                }
                            )
                            StatusPill(
                                label = "IN-APP ENGINE",
                                active = true,
                                color = GgdOrangeAccent,
                                containerColor = Color(0xCC1C1C1C)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "GOODGIFT DIGITAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = GgdOrangeAccent
                            )
                            Text(
                                text = "GGD Autonomous\nAI Agent",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                maxLines = 2
                            )
                            Text(
                                text = uiState.engineStatus.lastResultMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Primary Start / Stop Assistant Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartAssistant,
                    enabled = !uiState.engineStatus.assistantActive,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("home_start_assistant_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_start_assistant))
                }

                OutlinedButton(
                    onClick = onStopAssistant,
                    enabled = uiState.engineStatus.assistantActive,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("home_stop_assistant_button"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_stop_assistant))
                }
            }
        }

        // Live Engine Metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Nodes Read",
                    value = snapshot.totalNodeCount.toString(),
                    icon = Icons.Rounded.AccessibilityNew,
                    accent = GgdOrangeAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Clickable",
                    value = snapshot.clickableCount.toString(),
                    icon = Icons.Rounded.TouchApp,
                    accent = GgdSuccess,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Overlay",
                    value = if (uiState.settings.floatingAssistantVisible) "On" else "Off",
                    icon = Icons.Rounded.Layers,
                    accent = GgdOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // System Status Matrix
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "System Status",
                        trailing = {
                            TextButton(
                                onClick = onOpenSetup,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Setup Guide")
                            }
                        }
                    )
                    StatusRowItem(
                        title = "Accessibility Engine",
                        subtitle = uiState.health.connectedWindowName,
                        badge = if (uiState.health.inAppEngineReady) "Ready" else "Offline",
                        active = uiState.health.inAppEngineReady
                    )
                    StatusRowItem(
                        title = "Floating Assistant",
                        subtitle = "Movable in-app overlay (no system overlay risk)",
                        badge = if (uiState.settings.floatingAssistantVisible) "Visible" else "Hidden",
                        active = uiState.settings.floatingAssistantVisible
                    )
                    StatusRowItem(
                        title = "Assistant Task",
                        subtitle = uiState.engineStatus.currentTaskLabel,
                        badge = if (uiState.engineStatus.assistantActive) "Running" else "Standby",
                        active = uiState.engineStatus.assistantActive
                    )
                }
            }
        }

        // Quick Engine & Intent Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Quick Actions")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChip(
                            onClick = onInspectScreen,
                            label = { Text("Inspect Screen") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("quick_inspect_chip")
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenAssistant,
                            label = { Text("Open Sandbox") },
                            leadingIcon = {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("quick_sandbox_chip")
                        )
                    }
                    items(AppLauncher.BUILT_IN_TARGETS, key = { it.id }) { target ->
                        AssistChip(
                            onClick = { onLaunchTarget(target.id) },
                            label = { Text("Open ${target.label}") },
                            leadingIcon = {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("quick_launch_${target.id}")
                        )
                    }
                }
            }
        }

        // Recent Activity Feed
        item {
            SectionHeader(
                title = "Recent Activity",
                trailing = {
                    TextButton(
                        onClick = onOpenLogs,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_view_all_logs")
                    ) {
                        Text("View All")
                    }
                }
            )
        }

        if (uiState.logs.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GgdOrangeAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = stringResource(R.string.empty_activity_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.empty_activity_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.logs.take(5), key = { it.id }) { entry ->
                ActivityLogCard(entry = entry)
            }
        }
    }
}

@Composable
private fun StatusRowItem(
    title: String,
    subtitle: String,
    badge: String,
    active: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusPill(label = badge, active = active)
    }
}

@Composable
fun ActivityLogCard(entry: ExecutionLogEntity, modifier: Modifier = Modifier) {
    val (accent, container, icon) = when (entry.status) {
        "SUCCESS" -> Triple(GgdSuccess, GgdSuccessContainer, Icons.Rounded.CheckCircle)
        "BLOCKED" -> Triple(GgdOrangeAccent, GgdWarningContainer, Icons.Rounded.Warning)
        else -> Triple(GgdDanger, GgdDangerContainer, Icons.Rounded.ErrorOutline)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.commandType,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatTimestamp(entry.timestampMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = entry.target,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
