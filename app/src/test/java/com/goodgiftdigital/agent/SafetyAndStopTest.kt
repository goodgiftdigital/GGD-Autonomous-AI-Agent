package com.goodgiftdigital.agent

import com.goodgiftdigital.agent.automation.AgentCommand
import com.goodgiftdigital.agent.security.CommandValidator
import com.goodgiftdigital.agent.security.PendingConfirmation
import com.goodgiftdigital.agent.security.SafetyGuard
import com.goodgiftdigital.agent.security.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyAndStopTest {

    private val validator = CommandValidator()

    @Test
    fun `validator blocks shell commands and sensitive credential inputs`() {
        val shellResult = validator.validate(
            command = AgentCommand.InputText("note", "rm -rf /"),
            isEmergencyStopped = false,
            confirmSensitiveActions = false
        )
        assertTrue(shellResult is ValidationResult.Denied)

        val otpResult = validator.validate(
            command = AgentCommand.InputText("OTP code", "482910"),
            isEmergencyStopped = false,
            confirmSensitiveActions = false
        )
        assertTrue(otpResult is ValidationResult.Denied)

        val passwordResult = validator.validate(
            command = AgentCommand.InputText("password field", "hunter2"),
            isEmergencyStopped = false,
            confirmSensitiveActions = false
        )
        assertTrue(passwordResult is ValidationResult.Denied)
    }

    @Test
    fun `validator requires confirmation for external launches and sensitive actions when enabled`() {
        val launchResult = validator.validate(
            command = AgentCommand.LaunchApp("settings"),
            isEmergencyStopped = false,
            confirmSensitiveActions = true
        )
        assertTrue(launchResult is ValidationResult.RequiresConfirmation)

        val payTapResult = validator.validate(
            command = AgentCommand.TapElement("Pay Now"),
            isEmergencyStopped = false,
            confirmSensitiveActions = true
        )
        assertTrue(payTapResult is ValidationResult.RequiresConfirmation)
    }

    @Test
    fun `emergency stop immediately blocks commands, clears confirmations, and notifies listeners`() {
        val guard = SafetyGuard()
        var stopListenerFired = 0
        guard.registerStopListener { stopListenerFired++ }

        guard.requestConfirmation(
            PendingConfirmation(
                command = AgentCommand.LaunchApp("settings"),
                rawInput = "open settings",
                reason = "Test confirmation"
            )
        )
        guard.triggerEmergencyStop()

        assertTrue(guard.isEmergencyStopped.value)
        assertNull(guard.pendingConfirmation.value)
        assertEquals(1, stopListenerFired)

        val blocked = validator.validate(
            command = AgentCommand.InspectScreen,
            isEmergencyStopped = guard.isEmergencyStopped.value,
            confirmSensitiveActions = false
        )
        assertTrue(blocked is ValidationResult.Denied)

        guard.resetEmergencyStop()
        assertFalse(guard.isEmergencyStopped.value)
        val allowed = validator.validate(
            command = AgentCommand.InspectScreen,
            isEmergencyStopped = guard.isEmergencyStopped.value,
            confirmSensitiveActions = false
        )
        assertTrue(allowed is ValidationResult.Allowed)
    }
}
