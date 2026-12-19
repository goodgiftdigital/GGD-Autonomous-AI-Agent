package com.goodgiftdigital.agent.security

import com.goodgiftdigital.agent.automation.AgentCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pending sensitive action awaiting explicit user approval.
 */
data class PendingConfirmation(
    val command: AgentCommand,
    val rawInput: String,
    val reason: String
)

/**
 * Global safety latch making Emergency STOP immediately effective across all UI and engine calls.
 */
class SafetyGuard {
    private val _isEmergencyStopped = MutableStateFlow(false)
    val isEmergencyStopped: StateFlow<Boolean> = _isEmergencyStopped.asStateFlow()

    private val _pendingConfirmation = MutableStateFlow<PendingConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingConfirmation?> = _pendingConfirmation.asStateFlow()

    private val _stopTimestampMs = MutableStateFlow<Long?>(null)
    val stopTimestampMs: StateFlow<Long?> = _stopTimestampMs.asStateFlow()

    private val stopListeners = mutableListOf<() -> Unit>()

    fun registerStopListener(listener: () -> Unit) {
        stopListeners.add(listener)
    }

    /**
     * Immediately engages emergency stop, clears pending confirmations, and notifies all listeners.
     */
    fun triggerEmergencyStop() {
        _isEmergencyStopped.value = true
        _pendingConfirmation.value = null
        _stopTimestampMs.value = System.currentTimeMillis()
        stopListeners.forEach { listener -> listener() }
    }

    /**
     * Explicitly clears emergency stop so the user can resume controlled execution.
     */
    fun resetEmergencyStop() {
        _isEmergencyStopped.value = false
    }

    fun requestConfirmation(confirmation: PendingConfirmation) {
        if (!_isEmergencyStopped.value) {
            _pendingConfirmation.value = confirmation
        }
    }

    fun consumeConfirmation(): PendingConfirmation? {
        val current = _pendingConfirmation.value
        _pendingConfirmation.value = null
        return current
    }

    fun dismissConfirmation() {
        _pendingConfirmation.value = null
    }
}
