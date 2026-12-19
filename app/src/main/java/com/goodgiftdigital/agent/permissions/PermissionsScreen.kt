package com.goodgiftdigital.agent.permissions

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.goodgiftdigital.agent.design.CompliantModeBanner
import com.goodgiftdigital.agent.design.GgdInfo
import com.goodgiftdigital.agent.design.GgdInfoContainer
import com.goodgiftdigital.agent.design.GgdOrangeAccent
import com.goodgiftdigital.agent.design.GgdSuccess
import com.goodgiftdigital.agent.design.GgdWarningContainer
import com.goodgiftdigital.agent.design.SectionHeader
import com.goodgiftdigital.agent.design.StatusPill

@Composable
fun PermissionsScreen(
    permissions: List<PermissionItem>,
    onOpenSystemSetting: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("permissions_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Permissions & Privacy",
                subtitle = "Zero hidden privileges. Every safeguard stays visible and user-controlled.",
                trailing = {
                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("permissions_refresh_button")
                    ) {
                        Text("Refresh")
                    }
                }
            )
        }

        item {
            CompliantModeBanner()
        }

        items(permissions, key = { it.id }) { item ->
            val (color, bg, active) = when (item.status) {
                PermissionCategoryStatus.ACTIVE -> Triple(GgdSuccess, MaterialTheme.colorScheme.tertiaryContainer, true)
                PermissionCategoryStatus.NOT_REQUIRED -> Triple(GgdInfo, GgdInfoContainer, true)
                PermissionCategoryStatus.OPTIONAL_SYSTEM -> Triple(GgdOrangeAccent, GgdWarningContainer, false)
                PermissionCategoryStatus.DEFERRED_PHASE_3 -> Triple(
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    false
                )
            }
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill(
                            label = item.statusLabel,
                            active = active,
                            color = color,
                            containerColor = bg
                        )
                    }
                    Text(
                        text = item.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.androidSettingAction != null) {
                        OutlinedButton(
                            onClick = { onOpenSystemSetting(item.androidSettingAction) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_setting_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Review Android Settings")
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Hard Safety Boundaries",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    SafetyBullet(Icons.Rounded.Lock, "Never reads or types into password, PIN, OTP, CVV, or payment fields.")
                    SafetyBullet(Icons.Rounded.PrivacyTip, "Never executes shell commands, root access, or dynamic code loading.")
                    SafetyBullet(Icons.Rounded.Shield, "Sensitive actions pause for explicit user approval when confirmation is enabled.")
                    SafetyBullet(Icons.Rounded.Lock, "All execution history stays strictly on-device in Room local storage.")
                }
            }
        }
    }
}

@Composable
private fun SafetyBullet(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
