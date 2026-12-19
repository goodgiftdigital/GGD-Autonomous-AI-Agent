package com.goodgiftdigital.agent.accessibility

/**
 * Axis-aligned screen bounds in pixels for an inspected UI element.
 */
data class NodeBounds(
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0
) {
    val width: Int get() = (right - left).coerceAtLeast(0)
    val height: Int get() = (bottom - top).coerceAtLeast(0)
    val centerX: Int get() = left + width / 2
    val centerY: Int get() = top + height / 2
    fun isEmpty(): Boolean = width == 0 || height == 0
    fun toShortString(): String = "[$left,$top - $right,$bottom]"
}

/**
 * Structured, platform-safe representation of an accessible UI node.
 */
data class UiNode(
    val id: String,
    val text: String? = null,
    val contentDescription: String? = null,
    val className: String = "View",
    val bounds: NodeBounds = NodeBounds(),
    val isClickable: Boolean = false,
    val isLongClickable: Boolean = false,
    val isEditable: Boolean = false,
    val isScrollable: Boolean = false,
    val isPassword: Boolean = false,
    val isEnabled: Boolean = true,
    val isVisibleToUser: Boolean = true,
    val depth: Int = 0,
    val children: List<UiNode> = emptyList()
) {
    /**
     * Best human-readable label for matching and display, automatically redacting passwords.
     */
    val displayLabel: String
        get() = when {
            isPassword -> "[REDACTED PASSWORD FIELD]"
            !text.isNullOrBlank() -> text
            !contentDescription.isNullOrBlank() -> contentDescription
            else -> className.substringAfterLast('.')
        }

    fun flatten(): List<UiNode> {
        val result = mutableListOf(this)
        children.forEach { result.addAll(it.flatten()) }
        return result
    }
}

/**
 * Immutable snapshot of the currently inspected screen hierarchy.
 */
data class ScreenSnapshot(
    val timestampMs: Long = System.currentTimeMillis(),
    val sourceName: String = "In-App Accessibility Engine",
    val root: UiNode? = null,
    val nodes: List<UiNode> = emptyList(),
    val totalNodeCount: Int = 0,
    val clickableCount: Int = 0,
    val editableCount: Int = 0,
    val scrollableCount: Int = 0,
    val redactedSensitiveCount: Int = 0,
    val isScreenAccessible: Boolean = false,
    val note: String? = null
) {
    fun toStructuredOutline(maxLines: Int = 80): String {
        if (nodes.isEmpty()) {
            return note ?: "No accessible UI elements detected."
        }
        return nodes.take(maxLines).joinToString(separator = "\n") { node ->
            val indent = "  ".repeat(node.depth.coerceIn(0, 6))
            val flags = buildList {
                if (node.isClickable) add("clickable")
                if (node.isEditable) add("editable")
                if (node.isScrollable) add("scrollable")
                if (node.isPassword) add("redacted")
            }.joinToString(",")
            val flagPart = if (flags.isNotEmpty()) " {$flags}" else ""
            "$indent• ${node.displayLabel}$flagPart ${node.bounds.toShortString()}"
        }
    }
}

/**
 * Explicit outcome returned by every automation controller action.
 */
sealed class ActionResult {
    abstract val message: String

    data class Success(
        override val message: String,
        val details: String? = null,
        val targetId: String? = null
    ) : ActionResult()

    data class Failure(
        override val message: String,
        val reason: String? = null
    ) : ActionResult()

    data class Blocked(
        override val message: String,
        val policyReason: String
    ) : ActionResult()
}
