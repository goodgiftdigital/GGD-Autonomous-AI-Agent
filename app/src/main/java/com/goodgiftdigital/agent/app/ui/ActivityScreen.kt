package com.goodgiftdigital.agent.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.goodgiftdigital.agent.app.AgentUiState
import com.goodgiftdigital.agent.design.SectionHeader

@Composable
fun ActivityScreen(
    uiState: AgentUiState,
    onFilterChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearConfirm by remember { mutableStateOf(false) }

    val filters = listOf("ALL", "SUCCESS", "BLOCKED", "FAILED")
    val filteredLogs = remember(uiState.logs, uiState.activityFilter, uiState.activitySearch) {
        uiState.logs.filter { entry ->
            val statusMatches = uiState.activityFilter == "ALL" || entry.status == uiState.activityFilter
            val term = uiState.activitySearch.trim().lowercase()
            val queryMatches = term.isEmpty() ||
                entry.target.lowercase().contains(term) ||
                entry.message.lowercase().contains(term) ||
                entry.commandType.lowercase().contains(term)
            statusMatches && queryMatches
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Clear execution history?") },
            text = { Text("All locally saved Room automation logs will be permanently removed.") },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearConfirm = false },
                    modifier = Modifier.height(48.dp)
                ) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearHistory()
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_clear_logs")
                ) { Text("Clear") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("activity_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Automation Activity",
                subtitle = "${uiState.logs.size} recorded event(s) stored on-device.",
                trailing = {
                    if (uiState.logs.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clear_logs_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
        }

        item {
            OutlinedTextField(
                value = uiState.activitySearch,
                onValueChange = onSearchChange,
                placeholder = { Text("Filter by command, target, or message") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { statusKey ->
                    FilterChip(
                        selected = uiState.activityFilter == statusKey,
                        onClick = { onFilterChange(statusKey) },
                        label = { Text(statusKey) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("activity_filter_${statusKey.lowercase()}")
                    )
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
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
            items(filteredLogs, key = { it.id }) { entry ->
                ActivityLogCard(entry = entry)
            }
        }
    }
}
