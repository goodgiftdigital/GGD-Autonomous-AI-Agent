package com.goodgiftdigital.agent.accessibility

/**
 * Scroll directions supported by [GestureController].
 */
enum class ScrollDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT
}

/**
 * Target bridge implemented by the in-app Compose sandbox or Activity View hierarchy.
 * Allows real tap, long-press, swipe, and scroll execution without cross-app injection.
 */
interface GestureTargetBridge {
    fun performTap(node: UiNode): ActionResult
    fun performLongPress(node: UiNode): ActionResult
    fun performScroll(direction: ScrollDirection): ActionResult
    fun performSwipe(direction: ScrollDirection): ActionResult
    fun performNavigateBack(): ActionResult
}

/**
 * Dispatches supported gesture actions safely inside the application's own UI hierarchy.
 */
class GestureController(
    private val targetBridge: GestureTargetBridge
) {

    fun tap(node: UiNode): ActionResult {
        if (!node.isEnabled) {
            return ActionResult.Failure(
                message = "Tap failed for \"${node.displayLabel}\".",
                reason = "Target element is disabled."
            )
        }
        if (!node.isClickable) {
            return ActionResult.Failure(
                message = "Cannot tap \"${node.displayLabel}\".",
                reason = "Element is not marked clickable."
            )
        }
        return targetBridge.performTap(node)
    }

    fun longPress(node: UiNode): ActionResult {
        if (!node.isEnabled) {
            return ActionResult.Failure(
                message = "Long press failed for \"${node.displayLabel}\".",
                reason = "Target element is disabled."
            )
        }
        if (!node.isLongClickable && !node.isClickable) {
            return ActionResult.Failure(
                message = "Long press is not supported on \"${node.displayLabel}\".",
                reason = "Element does not advertise click or long-click support."
            )
        }
        return targetBridge.performLongPress(node)
    }

    fun scroll(direction: ScrollDirection): ActionResult =
        targetBridge.performScroll(direction)

    fun swipe(direction: ScrollDirection): ActionResult =
        targetBridge.performSwipe(direction)

    fun navigateBack(): ActionResult =
        targetBridge.performNavigateBack()
}
