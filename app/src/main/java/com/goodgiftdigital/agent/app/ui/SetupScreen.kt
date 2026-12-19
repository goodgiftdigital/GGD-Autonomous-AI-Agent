package com.goodgiftdigital.agent.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.goodgiftdigital.agent.app.AgentUiState
import com.goodgiftdigital.agent.design.CompliantModeBanner
import com.goodgiftdigital.agent.design.GgdOrangeAccent
import com.goodgiftdigital.agent.design.GgdSuccess
import com.goodgiftdigital.agent.design.SectionHeader
import com.goodgiftdigital.agent.design.StatusPill

@Composable
fun SetupScreen(
    uiState: AgentUiState,
    onRefreshDiagnostics: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onCaptureLiveViewTree: (android.view.View?) -> Unit,
    modifier: Modifier = Modifier
) {
    val rootView = LocalView.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("setup_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Accessibility Setup",
                subtitle = "Monitor engine health, test native ViewTree capture, and review Android settings.",
                trailing = {
                    OutlinedButton(
                        onClick = onRefreshDiagnostics,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("setup_refresh_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Check")
                    }
                }
            )
        }

        item {
            CompliantModeBanner()
        }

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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                imageVector = Icons.Rounded.AccessibilityNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Live Accessibility Monitor",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        StatusPill(
                            label = if (uiState.health.inAppEngineReady) "Connected" else "Offline",
                            active = uiState.health.inAppEngineReady,
                            color = if (uiState.health.inAppEngineReady) GgdSuccess else GgdOrangeAccent
                        )
                    }
                    Text(
                        text = "Active Window: ${uiState.health.connectedWindowName}\n" +
                            "Android System Accessibility: ${if (uiState.health.systemAccessibilityEnabled) "Enabled" else "Off"}\n" +
                            "Device Profile: ${uiState.settings.deviceProfile}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCaptureLiveViewTree(rootView) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("setup_scan_viewtree_button")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan App ViewTree")
                        }
                        OutlinedButton(
                            onClick = onOpenAccessibilitySettings,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("setup_open_android_accessibility")
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("System Panel")
                        }
                    }
                }
            }
        }

        if (uiState.lastViewTreeOutline != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "CAPTURED NATIVE VIEW HIERARCHY",
                            style = MaterialTheme.typography.labelSmall,
                            color = GgdOrangeAccent
                        )
                        Text(
                            text = uiState.lastViewTreeOutline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Onboarding & Troubleshooting",
                subtitle = "Guidance for Samsung Galaxy A16 (One UI) and Android 8+ devices."
            )
        }

        itemsIndexed(uiState.health.troubleshootingTips) { index, tip ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GgdOrangeAccent
                        )
                    }
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
