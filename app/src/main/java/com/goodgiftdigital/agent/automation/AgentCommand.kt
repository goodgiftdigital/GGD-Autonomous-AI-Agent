package com.goodgiftdigital.agent.automation

import com.goodgiftdigital.agent.accessibility.ScrollDirection

/**
 * Strongly typed automation commands supported by the local execution engine.
 */
sealed class AgentCommand {
    abstract val label: String

    data object InspectScreen : AgentCommand() {
        override val label: String = "Inspect Screen"
    }

    data class FindElement(val query: String) : AgentCommand() {
        override val label: String = "Find \"$query\""
    }

    data class TapElement(val target: String) : AgentCommand() {
        override val label: String = "Tap \"$target\""
    }

    data class LongPressElement(val target: String) : AgentCommand() {
        override val label: String = "Long Press \"$target\""
    }

    data class ScrollScreen(val direction: ScrollDirection) : AgentCommand() {
        override val label: String = "Scroll ${direction.name.lowercase()}"
    }

    data class SwipeScreen(val direction: ScrollDirection) : AgentCommand() {
        override val label: String = "Swipe ${direction.name.lowercase()}"
    }

    data class InputText(val fieldHint: String?, val value: String) : AgentCommand() {
        override val label: String = if (fieldHint.isNullOrBlank()) {
            "Type \"$value\""
        } else {
            "Type \"$value\" in \"$fieldHint\""
        }
    }

    data object NavigateBack : AgentCommand() {
        override val label: String = "Navigate Back"
    }

    data class LaunchApp(val appQuery: String) : AgentCommand() {
        override val label: String = "Open \"$appQuery\""
    }
}
