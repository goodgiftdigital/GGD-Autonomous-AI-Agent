package com.goodgiftdigital.agent.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.goodgiftdigital.agent.data.AgentSettings
import com.goodgiftdigital.agent.design.SectionHeader
import com.goodgiftdigital.agent.design.StatusPill

@Composable
fun SettingsScreen(
    settings: AgentSettings,
    onConfirmSensitiveChange: (Boolean) -> Unit,
    onFloatingVisibleChange: (Boolean) -> Unit,
    onRedactSensitiveChange: (Boolean) -> Unit,
    onAutoInspectChange: (Boolean) -> Unit,
    onDeviceProfileChange: (String) -> Unit,
    onOpenAppDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profiles = listOf(
        "Samsung Galaxy A16 (One UI)",
        "Pixel / Stock Android",
        "Android Foldable / Tablet"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings",
                subtitle = "Stored locally via Jetpack DataStore Preferences."
            )
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Safety & Automation Controls",
                        style = MaterialTheme.typography.titleMedium
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.Security,
                        title = "Confirm sensitive actions",
                        description = "Pause before opening external apps or tapping confirm/delete/payment actions.",
                        checked = settings.confirmSensitiveActions,
                        onCheckedChange = onConfirmSensitiveChange,
                        tag = "setting_confirm_sensitive"
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = "Redact sensitive fields",
                        description = "Mask password, OTP, PIN, and card nodes during screen hierarchy inspection.",
                        checked = settings.redactSensitiveFields,
                        onCheckedChange = onRedactSensitiveChange,
                        tag = "setting_redact_sensitive"
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Floating assistant bubble",
                        description = "Show the movable in-app assistant handle for quick inspect and emergency stop.",
                        checked = settings.floatingAssistantVisible,
                        onCheckedChange = onFloatingVisibleChange,
                        tag = "setting_floating_bubble"
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.Build,
                        title = "Auto-inspect on start",
                        description = "Scan the sandbox hierarchy immediately when starting the assistant.",
                        checked = settings.autoInspectOnStart,
                        onCheckedChange = onAutoInspectChange,
                        tag = "setting_auto_inspect"
                    )
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Device Guidance Profile",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        profiles.forEach { profile ->
                            FilterChip(
                                selected = settings.deviceProfile == profile,
                                onClick = { onDeviceProfileChange(profile) },
                                label = { Text(profile) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Phase 3 Roadmap",
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusPill(label = "Planned", active = false)
                    }
                    Text(
                        text = "Deferred until Phase 1 & 2 verification completes: Voice Commands, Gemini / Local AI planning, Render backend relay, Windows desktop agent bridge, and Chrome automation.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "GGD Autonomous AI Agent",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Developer: Goodgift Digital • Version 1.0.0\nMin SDK: API 26 • Native Kotlin + Jetpack Compose + Material 3",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onOpenAppDetails,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_app_info")
                    ) {
                        Text("Open Android App Info")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
}
