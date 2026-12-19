package com.goodgiftdigital.agent.app

import android.app.Application
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.goodgiftdigital.agent.accessibility.AccessibilityHealth
import com.goodgiftdigital.agent.accessibility.ActionResult
import com.goodgiftdigital.agent.accessibility.ScreenSnapshot
import com.goodgiftdigital.agent.accessibility.ScrollDirection
import com.goodgiftdigital.agent.automation.AgentCommand
import com.goodgiftdigital.agent.automation.EngineStatus
import com.goodgiftdigital.agent.automation.SandboxState
import com.goodgiftdigital.agent.data.AgentSettings
import com.goodgiftdigital.agent.data.ExecutionLogEntity
import com.goodgiftdigital.agent.permissions.PermissionItem
import com.goodgiftdigital.agent.permissions.PermissionStateInspector
import com.goodgiftdigital.agent.security.PendingConfirmation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AgentUiState(
    val engineStatus: EngineStatus = EngineStatus(),
    val sandboxState: SandboxState = SandboxState(),
    val health: AccessibilityHealth = AccessibilityHealth(),
    val settings: AgentSettings = AgentSettings(),
    val logs: List<ExecutionLogEntity> = emptyList(),
    val permissions: List<PermissionItem> = emptyList(),
    val isEmergencyStopped: Boolean = false,
    val pendingConfirmation: PendingConfirmation? = null,
    val commandInput: String = "",
    val activityFilter: String = "ALL",
    val activitySearch: String = "",
    val lastViewTreeOutline: String? = null
)

class AgentViewModel(application: Application) : AndroidViewModel(application) {
    private val container: AppContainer = (application as GgdAgentApplication).container

    private val _permissions = MutableStateFlow(PermissionStateInspector.inspect(application))
    private val _commandInput = MutableStateFlow("")
    private val _activityFilter = MutableStateFlow("ALL")
    private val _activitySearch = MutableStateFlow("")
    private val _lastViewTreeOutline = MutableStateFlow<String?>(null)

    private val localUiFlow = combine(
        _permissions,
        _commandInput,
        _activityFilter,
        _activitySearch,
        _lastViewTreeOutline
    ) { perms, input, filter, search, outline ->
        LocalUiBundle(perms, input, filter, search, outline)
    }

    private val coreFlow = combine(
        container.automationEngine.status,
        container.sandboxRegistry.state,
        container.accessibilityMonitor.health,
        container.settingsPreferences.settings,
        container.activityRepository.recentLogs
    ) { status, sandbox, health, settings, logs ->
        CoreBundle(status, sandbox, health, settings, logs)
    }

    val uiState: StateFlow<AgentUiState> = combine(
        coreFlow,
        localUiFlow,
        container.safetyGuard.isEmergencyStopped,
        container.safetyGuard.pendingConfirmation
    ) { core, local, stopped, pending ->
        AgentUiState(
            engineStatus = core.status,
            sandboxState = core.sandbox,
            health = core.health,
            settings = core.settings,
            logs = core.logs,
            permissions = local.permissions,
            isEmergencyStopped = stopped,
            pendingConfirmation = pending,
            commandInput = local.commandInput,
            activityFilter = local.activityFilter,
            activitySearch = local.activitySearch,
            lastViewTreeOutline = local.viewTreeOutline
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AgentUiState(permissions = _permissions.value)
    )

    init {
        container.automationEngine.inspectCurrentScreen(logResult = false)
    }

    fun registerBackNavigator(onBack: () -> Unit) {
        container.onNavigateBackCallback = onBack
    }

    fun startAssistant() {
        container.automationEngine.startAssistant()
        if (uiState.value.settings.autoInspectOnStart) {
            container.automationEngine.inspectCurrentScreen(logResult = true)
        }
    }

    fun stopAssistant() {
        container.automationEngine.stopAssistant()
    }

    fun toggleEmergencyStop() {
        if (container.safetyGuard.isEmergencyStopped.value) {
            container.safetyGuard.resetEmergencyStop()
            container.accessibilityMonitor.restoreConnection()
        } else {
            container.safetyGuard.triggerEmergencyStop()
        }
    }

    fun inspectScreen(): ScreenSnapshot =
        container.automationEngine.inspectCurrentScreen(logResult = true)

    fun captureLiveActivityDecorView(decorView: View?) {
        val snapshot = container.screenReader.captureViewHierarchy(decorView, "Live Activity Window")
        _lastViewTreeOutline.value = snapshot.toStructuredOutline(maxLines = 45)
        viewModelScope.launch {
            container.activityRepository.record(
                ExecutionLogEntity(
                    commandType = "VIEW_TREE_SCAN",
                    target = "Activity Window",
                    status = if (snapshot.isScreenAccessible) "SUCCESS" else "FAILED",
                    message = "Captured ${snapshot.totalNodeCount} native view nodes (${snapshot.clickableCount} clickable)."
                )
            )
        }
    }

    fun updateCommandInput(value: String) {
        _commandInput.value = value
    }

    fun runCommandInput() {
        val input = _commandInput.value.trim()
        if (input.isEmpty()) return
        val result = container.automationEngine.submitRawCommand(
            rawInput = input,
            confirmSensitiveActions = uiState.value.settings.confirmSensitiveActions
        )
        if (result is ActionResult.Success) {
            _commandInput.value = ""
        }
    }

    fun runQuickCommand(commandText: String) {
        _commandInput.value = commandText
        container.automationEngine.submitRawCommand(
            rawInput = commandText,
            confirmSensitiveActions = uiState.value.settings.confirmSensitiveActions
        )
    }

    fun launchTargetApp(alias: String) {
        container.automationEngine.submitCommand(
            command = AgentCommand.LaunchApp(alias),
            rawInput = "open $alias",
            confirmSensitiveActions = uiState.value.settings.confirmSensitiveActions
        )
    }

    fun scrollSandbox(direction: ScrollDirection) {
        container.automationEngine.submitCommand(
            command = AgentCommand.ScrollScreen(direction),
            rawInput = "scroll ${direction.name.lowercase()}",
            confirmSensitiveActions = false
        )
    }

    fun onSandboxNoteChanged(text: String) = container.sandboxRegistry.updateNoteInput(text)
    fun onSandboxSearchChanged(text: String) = container.sandboxRegistry.updateSearchInput(text)
    fun onSandboxCounterClicked() = container.sandboxRegistry.incrementCounter()
    fun onSandboxBeaconToggled() = container.sandboxRegistry.toggleWifiFlag()
    fun onSandboxSubmitClicked() {
        container.automationEngine.submitCommand(
            command = AgentCommand.TapElement("Submit Note"),
            rawInput = "tap Submit Note",
            confirmSensitiveActions = false
        )
    }
    fun onSandboxResetClicked() = container.sandboxRegistry.resetSandbox()

    fun approveConfirmation() = container.automationEngine.approvePendingConfirmation()
    fun cancelConfirmation() = container.automationEngine.cancelPendingConfirmation()

    fun refreshDiagnostics() {
        container.accessibilityMonitor.refresh()
        _permissions.value = PermissionStateInspector.inspect(getApplication())
    }

    fun openSystemSetting(actionKey: String) {
        when (actionKey) {
            "accessibility" -> container.appLauncher.openAndroidAccessibilitySettings()
            "app_info" -> container.appLauncher.openAppDetailsSettings()
            else -> container.appLauncher.launchByNameOrAlias("settings")
        }
    }

    fun setActivityFilter(filter: String) {
        _activityFilter.value = filter
    }

    fun setActivitySearch(query: String) {
        _activitySearch.value = query
    }

    fun clearHistory() {
        viewModelScope.launch {
            container.activityRepository.clearAll()
        }
    }

    fun setConfirmSensitiveActions(enabled: Boolean) {
        viewModelScope.launch { container.settingsPreferences.setConfirmSensitiveActions(enabled) }
    }

    fun setFloatingVisible(visible: Boolean) {
        viewModelScope.launch { container.settingsPreferences.setFloatingAssistantVisible(visible) }
    }

    fun setRedactSensitiveFields(enabled: Boolean) {
        viewModelScope.launch { container.settingsPreferences.setRedactSensitiveFields(enabled) }
    }

    fun setAutoInspectOnStart(enabled: Boolean) {
        viewModelScope.launch { container.settingsPreferences.setAutoInspectOnStart(enabled) }
    }

    fun setDeviceProfile(profile: String) {
        viewModelScope.launch { container.settingsPreferences.setDeviceProfile(profile) }
    }

    private data class CoreBundle(
        val status: EngineStatus,
        val sandbox: SandboxState,
        val health: AccessibilityHealth,
        val settings: AgentSettings,
        val logs: List<ExecutionLogEntity>
    )

    private data class LocalUiBundle(
        val permissions: List<PermissionItem>,
        val commandInput: String,
        val activityFilter: String,
        val activitySearch: String,
        val viewTreeOutline: String?
    )
}
