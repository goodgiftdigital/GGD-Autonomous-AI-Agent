package com.goodgiftdigital.agent.automation

import com.goodgiftdigital.agent.accessibility.ActionResult
import com.goodgiftdigital.agent.accessibility.AppLauncher
import com.goodgiftdigital.agent.accessibility.ElementLocator
import com.goodgiftdigital.agent.accessibility.GestureController
import com.goodgiftdigital.agent.accessibility.LocatorResult
import com.goodgiftdigital.agent.accessibility.ScreenReader
import com.goodgiftdigital.agent.accessibility.ScreenSnapshot
import com.goodgiftdigital.agent.accessibility.TextInputController
import com.goodgiftdigital.agent.data.ActivityRepository
import com.goodgiftdigital.agent.data.ExecutionLogEntity
import com.goodgiftdigital.agent.security.CommandValidator
import com.goodgiftdigital.agent.security.PendingConfirmation
import com.goodgiftdigital.agent.security.SafetyGuard
import com.goodgiftdigital.agent.security.ValidationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Real-time execution status exposed to the dashboard and floating assistant.
 */
data class EngineStatus(
    val assistantActive: Boolean = false,
    val isExecuting: Boolean = false,
    val currentTaskLabel: String = "Idle",
    val lastResultMessage: String = "Ready for commands.",
    val lastSnapshot: ScreenSnapshot = ScreenSnapshot()
)

/**
 * Coordinates reading, locating, validating, executing, and logging automation commands.
 */
class AutomationEngine(
    private val screenReader: ScreenReader,
    private val elementLocator: ElementLocator,
    private val gestureController: GestureController,
    private val textInputController: TextInputController,
    private val appLauncher: AppLauncher,
    private val commandValidator: CommandValidator,
    private val safetyGuard: SafetyGuard,
    private val sandboxRegistry: InteractiveSandboxRegistry,
    private val activityRepository: ActivityRepository? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeJob: Job? = null

    private val _status = MutableStateFlow(EngineStatus())
    val status: StateFlow<EngineStatus> = _status.asStateFlow()

    init {
        safetyGuard.registerStopListener {
            activeJob?.cancel(CancellationException("Emergency STOP triggered"))
            activeJob = null
            _status.value = _status.value.copy(
                assistantActive = false,
                isExecuting = false,
                currentTaskLabel = "Emergency STOPPED",
                lastResultMessage = "All automation halted immediately."
            )
            logAsync("EMERGENCY_STOP", "All automation", "BLOCKED", "Emergency STOP triggered by user.")
        }
    }

    fun startAssistant() {
        if (safetyGuard.isEmergencyStopped.value) {
            safetyGuard.resetEmergencyStop()
        }
        val snapshot = inspectCurrentScreen(logResult = false)
        _status.value = _status.value.copy(
            assistantActive = true,
            currentTaskLabel = "Monitoring in-app UI",
            lastResultMessage = "Assistant active • ${snapshot.totalNodeCount} nodes ready."
        )
        logAsync("ASSISTANT_START", "In-App Engine", "SUCCESS", "Assistant activated.")
    }

    fun stopAssistant() {
        activeJob?.cancel()
        activeJob = null
        _status.value = _status.value.copy(
            assistantActive = false,
            isExecuting = false,
            currentTaskLabel = "Stopped",
            lastResultMessage = "Assistant paused."
        )
        logAsync("ASSISTANT_STOP", "In-App Engine", "SUCCESS", "Assistant stopped by user.")
    }

    fun inspectCurrentScreen(logResult: Boolean = true): ScreenSnapshot {
        val snapshot = screenReader.readNodeTree(
            root = sandboxRegistry.snapshotTree(),
            sourceName = "In-App Accessibility Sandbox"
        )
        _status.value = _status.value.copy(
            lastSnapshot = snapshot,
            lastResultMessage = "Inspected ${snapshot.totalNodeCount} nodes (${snapshot.clickableCount} clickable, ${snapshot.editableCount} editable, ${snapshot.redactedSensitiveCount} redacted)."
        )
        if (logResult) {
            logAsync(
                commandType = "INSPECT",
                target = snapshot.sourceName,
                status = "SUCCESS",
                message = "Captured ${snapshot.totalNodeCount} accessible nodes (${snapshot.redactedSensitiveCount} redacted)."
            )
        }
        return snapshot
    }

    fun submitRawCommand(rawInput: String, confirmSensitiveActions: Boolean): ActionResult {
        val parsed = CommandParser.parse(rawInput)
        if (parsed == null) {
            val failure = ActionResult.Failure(
                message = "Could not parse \"$rawInput\".",
                reason = "Try: inspect, tap Counter, type Hello in note, scroll down, find Submit, open settings, back."
            )
            _status.value = _status.value.copy(lastResultMessage = failure.message)
            logAsync("PARSE", rawInput, "FAILED", "${failure.message} ${failure.reason}")
            return failure
        }
        return submitCommand(parsed, rawInput, confirmSensitiveActions)
    }

    fun submitCommand(
        command: AgentCommand,
        rawInput: String = command.label,
        confirmSensitiveActions: Boolean = true,
        bypassConfirmation: Boolean = false
    ): ActionResult {
        if (!bypassConfirmation) {
            when (
                val validation = commandValidator.validate(
                    command = command,
                    isEmergencyStopped = safetyGuard.isEmergencyStopped.value,
                    confirmSensitiveActions = confirmSensitiveActions
                )
            ) {
                is ValidationResult.Denied -> {
                    val blocked = ActionResult.Blocked(
                        message = "Command blocked.",
                        policyReason = validation.reason
                    )
                    _status.value = _status.value.copy(
                        currentTaskLabel = "Blocked",
                        lastResultMessage = validation.reason
                    )
                    logAsync("POLICY", rawInput, "BLOCKED", validation.reason)
                    return blocked
                }
                is ValidationResult.RequiresConfirmation -> {
                    safetyGuard.requestConfirmation(
                        PendingConfirmation(command = command, rawInput = rawInput, reason = validation.reason)
                    )
                    val pending = ActionResult.Blocked(
                        message = "Awaiting user approval.",
                        policyReason = validation.reason
                    )
                    _status.value = _status.value.copy(
                        currentTaskLabel = "Awaiting approval",
                        lastResultMessage = validation.reason
                    )
                    logAsync("CONFIRMATION", rawInput, "BLOCKED", "Paused for approval: ${validation.reason}")
                    return pending
                }
                ValidationResult.Allowed -> Unit
            }
        } else if (safetyGuard.isEmergencyStopped.value) {
            return ActionResult.Blocked(
                message = "Command blocked.",
                policyReason = "Emergency STOP is active."
            )
        }

        _status.value = _status.value.copy(
            isExecuting = true,
            currentTaskLabel = command.label
        )

        val result = executeNow(command)

        val updatedSnapshot = screenReader.readNodeTree(
            root = sandboxRegistry.snapshotTree(),
            sourceName = "In-App Accessibility Sandbox"
        )

        val logStatus = when (result) {
            is ActionResult.Success -> "SUCCESS"
            is ActionResult.Failure -> "FAILED"
            is ActionResult.Blocked -> "BLOCKED"
        }

        _status.value = _status.value.copy(
            isExecuting = false,
            currentTaskLabel = if (_status.value.assistantActive) "Monitoring in-app UI" else "Idle",
            lastResultMessage = when (result) {
                is ActionResult.Success -> result.message
                is ActionResult.Failure -> "${result.message} ${result.reason.orEmpty()}".trim()
                is ActionResult.Blocked -> "${result.message} ${result.policyReason}"
            },
            lastSnapshot = updatedSnapshot
        )

        logAsync(
            commandType = command::class.simpleName.orEmpty().uppercase(),
            target = rawInput,
            status = logStatus,
            message = when (result) {
                is ActionResult.Success -> listOfNotNull(result.message, result.details).joinToString(" • ")
                is ActionResult.Failure -> listOfNotNull(result.message, result.reason).joinToString(" • ")
                is ActionResult.Blocked -> "${result.message} • ${result.policyReason}"
            }
        )

        return result
    }

    fun approvePendingConfirmation() {
        val pending = safetyGuard.consumeConfirmation() ?: return
        submitCommand(
            command = pending.command,
            rawInput = pending.rawInput,
            confirmSensitiveActions = false,
            bypassConfirmation = true
        )
    }

    fun cancelPendingConfirmation() {
        val pending = safetyGuard.consumeConfirmation() ?: return
        _status.value = _status.value.copy(
            currentTaskLabel = "Cancelled",
            lastResultMessage = "User cancelled \"${pending.rawInput}\"."
        )
        logAsync("CONFIRMATION", pending.rawInput, "BLOCKED", "Cancelled by user.")
    }

    private fun executeNow(command: AgentCommand): ActionResult {
        val snapshot = screenReader.readNodeTree(
            root = sandboxRegistry.snapshotTree(),
            sourceName = "In-App Accessibility Sandbox"
        )

        return when (command) {
            AgentCommand.InspectScreen -> {
                sandboxRegistry.highlightNode(null)
                ActionResult.Success(
                    message = "Inspected ${snapshot.totalNodeCount} nodes.",
                    details = "${snapshot.clickableCount} clickable, ${snapshot.editableCount} editable, ${snapshot.scrollableCount} scrollable, ${snapshot.redactedSensitiveCount} redacted."
                )
            }
            is AgentCommand.FindElement -> {
                val matches = elementLocator.findAllMatching(snapshot, command.query)
                if (matches.isEmpty()) {
                    sandboxRegistry.highlightNode(null)
                    ActionResult.Failure(
                        message = "No element matched \"${command.query}\".",
                        reason = "Try searching for Counter, Beacon, Note, Submit, or Checklist."
                    )
                } else {
                    sandboxRegistry.highlightNode(matches.first().id)
                    ActionResult.Success(
                        message = "Found ${matches.size} match(es) for \"${command.query}\".",
                        details = matches.take(3).joinToString { "${it.displayLabel} ${it.bounds.toShortString()}" },
                        targetId = matches.first().id
                    )
                }
            }
            is AgentCommand.TapElement -> {
                when (val found = elementLocator.findClickable(snapshot, command.target)) {
                    is LocatorResult.Found -> gestureController.tap(found.node)
                    is LocatorResult.Ambiguous -> ActionResult.Failure(
                        message = "Ambiguous target \"${command.target}\".",
                        reason = "Candidates: ${found.candidates.joinToString { it.displayLabel }}."
                    )
                    is LocatorResult.NotFound -> ActionResult.Failure(
                        message = "Element \"${command.target}\" not found.",
                        reason = found.reason
                    )
                }
            }
            is AgentCommand.LongPressElement -> {
                when (val found = elementLocator.findClickable(snapshot, command.target)) {
                    is LocatorResult.Found -> gestureController.longPress(found.node)
                    is LocatorResult.Ambiguous -> ActionResult.Failure(
                        message = "Ambiguous target \"${command.target}\".",
                        reason = "Candidates: ${found.candidates.joinToString { it.displayLabel }}."
                    )
                    is LocatorResult.NotFound -> ActionResult.Failure(
                        message = "Element \"${command.target}\" not found.",
                        reason = found.reason
                    )
                }
            }
            is AgentCommand.ScrollScreen -> gestureController.scroll(command.direction)
            is AgentCommand.SwipeScreen -> gestureController.swipe(command.direction)
            is AgentCommand.InputText -> textInputController.setText(snapshot, command.fieldHint, command.value)
            AgentCommand.NavigateBack -> gestureController.navigateBack()
            is AgentCommand.LaunchApp -> appLauncher.launchByNameOrAlias(command.appQuery)
        }
    }

    private fun logAsync(commandType: String, target: String, status: String, message: String) {
        val repo = activityRepository ?: return
        activeJob = scope.launch {
            repo.record(
                ExecutionLogEntity(
                    commandType = commandType,
                    target = target.take(120),
                    status = status,
                    message = message.take(360)
                )
            )
        }
    }
}
