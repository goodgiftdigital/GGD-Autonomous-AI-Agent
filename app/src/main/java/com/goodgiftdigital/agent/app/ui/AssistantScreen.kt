package com.goodgiftdigital.agent.app.ui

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.goodgiftdigital.agent.accessibility.ScrollDirection
import com.goodgiftdigital.agent.app.AgentUiState
import com.goodgiftdigital.agent.automation.InteractiveSandboxRegistry
import com.goodgiftdigital.agent.design.GgdOrange
import com.goodgiftdigital.agent.design.GgdOrangeAccent
import com.goodgiftdigital.agent.design.GgdSuccess
import com.goodgiftdigital.agent.design.SectionHeader
import com.goodgiftdigital.agent.design.StatusPill

@Composable
fun AssistantScreen(
    uiState: AgentUiState,
    onCommandInputChange: (String) -> Unit,
    onRunCommand: () -> Unit,
    onQuickCommand: (String) -> Unit,
    onInspectScreen: () -> Unit,
    onScrollDirection: (ScrollDirection) -> Unit,
    onSandboxNoteChange: (String) -> Unit,
    onSandboxSearchChange: (String) -> Unit,
    onSandboxCounterClick: () -> Unit,
    onSandboxBeaconToggle: () -> Unit,
    onSandboxSubmitClick: () -> Unit,
    onSandboxResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sandbox = uiState.sandboxState
    val snapshot = uiState.engineStatus.lastSnapshot
    val quickCommands = listOf(
        "inspect",
        "tap Counter",
        "tap Beacon",
        "type Hello GGD in note",
        "tap Submit Note",
        "scroll down",
        "find Checklist",
        "type 1234 in password",
        "open settings"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("assistant_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Assistant & Live Sandbox",
                subtitle = "Run real deterministic commands against live Compose UI nodes."
            )
        }

        // Command Bar
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.commandInput,
                            onValueChange = onCommandInputChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("command_input_field"),
                            placeholder = {
                                Text(
                                    "e.g. tap Counter, type Hi in note",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { onRunCommand() })
                        )
                        Button(
                            onClick = onRunCommand,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("run_command_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Run command",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = uiState.engineStatus.lastResultMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = GgdOrangeAccent
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickCommands) { cmd ->
                            AssistChip(
                                onClick = { onQuickCommand(cmd) },
                                label = { Text(cmd) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }
        }

        // Live Interactive Sandbox Target Surface
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GgdOrange.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Interactive Target Window",
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusPill(label = "Live Nodes", active = true)
                    }

                    Text(
                        text = sandbox.lastActionFeedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = sandbox.noteInput,
                        onValueChange = onSandboxNoteChange,
                        label = { Text("Command note field") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sandbox_note_input"),
                        supportingText = if (sandbox.highlightedNodeId == InteractiveSandboxRegistry.ID_NOTE_FIELD) {
                            { Text("Matched by ElementLocator", color = GgdSuccess) }
                        } else null
                    )

                    OutlinedTextField(
                        value = sandbox.searchInput,
                        onValueChange = onSandboxSearchChange,
                        label = { Text("Search element field") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sandbox_search_input")
                    )

                    OutlinedTextField(
                        value = "demo-secret",
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Protected password demo field") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        supportingText = {
                            Text("Always redacted & blocked from agent text input.")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sandbox_password_demo")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSandboxCounterClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sandbox_counter_button")
                        ) {
                            Text("Counter (${sandbox.tapCounter})")
                        }
                        OutlinedButton(
                            onClick = onSandboxBeaconToggle,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sandbox_beacon_toggle")
                        ) {
                            Text(if (sandbox.wifiToggleOn) "Beacon: ON" else "Beacon: OFF")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSandboxSubmitClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sandbox_submit_button")
                        ) {
                            Text("Submit Note")
                        }
                        OutlinedButton(
                            onClick = onSandboxResetClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sandbox_reset_button")
                        ) {
                            Text("Reset")
                        }
                    }

                    // Scrollable checklist preview controlled by GestureController.scroll()
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (sandbox.highlightedNodeId == InteractiveSandboxRegistry.ID_CHECKLIST_SCROLL) {
                                GgdSuccess
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Scrollable Checklist (${sandbox.scrollIndex + 1}/${sandbox.checklistItems.size})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row {
                                    IconButton(
                                        onClick = { onScrollDirection(ScrollDirection.UP) },
                                        modifier = Modifier.testTag("sandbox_scroll_up")
                                    ) {
                                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Scroll up", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { onScrollDirection(ScrollDirection.DOWN) },
                                        modifier = Modifier.testTag("sandbox_scroll_down")
                                    ) {
                                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Scroll down", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            val windowItems = sandbox.checklistItems
                                .drop(sandbox.scrollIndex)
                                .take(3)
                            windowItems.forEach { itemLabel ->
                                Text(
                                    text = "• $itemLabel",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Structured Screen Tree Inspector Output
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Structured Screen Tree",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedButton(
                            onClick = onInspectScreen,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("inspector_rescan_button")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rescan")
                        }
                    }
                    Text(
                        text = snapshot.toStructuredOutline(maxLines = 40),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
