package com.goodgiftdigital.agent.accessibility

/**
 * Bridge connecting [TextInputController] to live editable inputs inside the app hierarchy.
 */
interface TextInputBridge {
    fun enterText(node: UiNode, text: String): ActionResult
}

/**
 * Handles locating and entering text into editable fields while enforcing privacy protections.
 * Never reports success silently if input fails or is blocked.
 */
class TextInputController(
    private val elementLocator: ElementLocator,
    private val inputBridge: TextInputBridge
) {

    fun setText(
        snapshot: ScreenSnapshot,
        fieldQuery: String?,
        value: String
    ): ActionResult {
        if (value.isEmpty()) {
            return ActionResult.Failure(
                message = "Text input rejected.",
                reason = "Input value cannot be empty."
            )
        }

        val lookup = elementLocator.findEditableField(snapshot, fieldQuery)
        return when (lookup) {
            is LocatorResult.NotFound -> ActionResult.Failure(
                message = "Editable field not found.",
                reason = lookup.reason
            )
            is LocatorResult.Ambiguous -> ActionResult.Failure(
                message = "Multiple editable fields matched \"${lookup.queryLabel}\".",
                reason = "Specify a more precise field name (${lookup.candidates.joinToString { it.displayLabel }})."
            )
            is LocatorResult.Found -> applyToNode(lookup.node, value)
        }
    }

    fun applyToNode(node: UiNode, value: String): ActionResult {
        if (node.isPassword) {
            return ActionResult.Blocked(
                message = "Input blocked on protected field.",
                policyReason = "GGD AI Agent never reads or fills password, PIN, OTP, or payment fields."
            )
        }
        if (!node.isEditable) {
            return ActionResult.Failure(
                message = "Cannot type into \"${node.displayLabel}\".",
                reason = "Element is not an editable input field."
            )
        }
        if (!node.isEnabled) {
            return ActionResult.Failure(
                message = "Cannot type into \"${node.displayLabel}\".",
                reason = "Input field is currently disabled."
            )
        }
        return inputBridge.enterText(node, value)
    }
}
