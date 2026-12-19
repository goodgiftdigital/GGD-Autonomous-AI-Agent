package com.goodgiftdigital.agent.security

import com.goodgiftdigital.agent.automation.AgentCommand

/**
 * Outcome of pre-execution security and policy validation.
 */
sealed class ValidationResult {
    data object Allowed : ValidationResult()
    data class RequiresConfirmation(val reason: String) : ValidationResult()
    data class Denied(val reason: String) : ValidationResult()
}

/**
 * Validates all automation commands before dispatch.
 * Blocks shell execution attempts, password/OTP interactions, and stopped-state execution.
 */
class CommandValidator {

    fun validate(
        command: AgentCommand,
        isEmergencyStopped: Boolean,
        confirmSensitiveActions: Boolean
    ): ValidationResult {
        if (isEmergencyStopped) {
            return ValidationResult.Denied(
                "Emergency STOP is active. Reset STOP before issuing new commands."
            )
        }

        val combinedText = when (command) {
            is AgentCommand.FindElement -> command.query
            is AgentCommand.TapElement -> command.target
            is AgentCommand.LongPressElement -> command.target
            is AgentCommand.InputText -> "${command.fieldHint.orEmpty()} ${command.value}"
            is AgentCommand.LaunchApp -> command.appQuery
            AgentCommand.InspectScreen,
            AgentCommand.NavigateBack,
            is AgentCommand.ScrollScreen,
            is AgentCommand.SwipeScreen -> ""
        }

        val lower = combinedText.lowercase()
        if (BLOCKED_SHELL_PATTERNS.any { lower.contains(it) }) {
            return ValidationResult.Denied(
                "Arbitrary shell commands and privileged system tools are blocked for safety."
            )
        }

        if (command is AgentCommand.InputText) {
            if (command.value.isBlank()) {
                return ValidationResult.Denied("Text input cannot be empty.")
            }
            val fieldLower = command.fieldHint.orEmpty().lowercase()
            if (SENSITIVE_CREDENTIAL_KEYWORDS.any { fieldLower.contains(it) }) {
                return ValidationResult.Denied(
                    "Interacting with password, PIN, OTP, or payment fields is strictly prohibited."
                )
            }
        }

        if (command is AgentCommand.LaunchApp && command.appQuery.isBlank()) {
            return ValidationResult.Denied("App launch target cannot be empty.")
        }

        if (confirmSensitiveActions) {
            val sensitiveReason = when (command) {
                is AgentCommand.LaunchApp -> "Opening external application \"${command.appQuery}\" leaves the GGD sandbox."
                is AgentCommand.TapElement ->
                    if (SENSITIVE_ACTION_KEYWORDS.any { command.target.lowercase().contains(it) }) {
                        "Tapping \"${command.target}\" may trigger a sensitive action."
                    } else null
                is AgentCommand.LongPressElement ->
                    if (SENSITIVE_ACTION_KEYWORDS.any { command.target.lowercase().contains(it) }) {
                        "Long-pressing \"${command.target}\" may trigger a sensitive action."
                    } else null
                else -> null
            }
            if (sensitiveReason != null) {
                return ValidationResult.RequiresConfirmation(sensitiveReason)
            }
        }

        return ValidationResult.Allowed
    }

    companion object {
        private val BLOCKED_SHELL_PATTERNS = listOf(
            "rm -rf", "sudo ", "su -c", "adb shell", "pm grant", "chmod ", "curl ", "wget ", "sh -c"
        )
        private val SENSITIVE_CREDENTIAL_KEYWORDS = listOf(
            "password", "passcode", "pin", "otp", "one-time", "cvv", "cvc", "credit card", "bank"
        )
        private val SENSITIVE_ACTION_KEYWORDS = listOf(
            "pay", "purchase", "buy", "transfer", "send money", "delete", "uninstall", "reset", "confirm"
        )
    }
}
