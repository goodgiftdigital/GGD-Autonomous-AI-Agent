package com.goodgiftdigital.agent.automation

import com.goodgiftdigital.agent.accessibility.ScrollDirection

/**
 * Transparent local rule-based command parser.
 * Converts structured user commands into [AgentCommand] instances without any cloud LLM call.
 */
object CommandParser {

    fun parse(rawInput: String): AgentCommand? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase()

        return when {
            lower == "inspect" || lower == "scan" || lower == "read screen" || lower == "inspect screen" ->
                AgentCommand.InspectScreen

            lower == "back" || lower == "go back" || lower == "navigate back" ->
                AgentCommand.NavigateBack

            lower.startsWith("scroll ") -> {
                val dir = parseDirection(lower.removePrefix("scroll ").trim()) ?: ScrollDirection.DOWN
                AgentCommand.ScrollScreen(dir)
            }

            lower.startsWith("swipe ") -> {
                val dir = parseDirection(lower.removePrefix("swipe ").trim()) ?: ScrollDirection.UP
                AgentCommand.SwipeScreen(dir)
            }

            lower.startsWith("find ") -> {
                val q = stripQuotes(trimmed.substring(5).trim())
                if (q.isNotEmpty()) AgentCommand.FindElement(q) else null
            }

            lower.startsWith("tap ") || lower.startsWith("click ") || lower.startsWith("press ") -> {
                val prefixLength = when {
                    lower.startsWith("tap ") -> 4
                    lower.startsWith("click ") -> 6
                    else -> 6
                }
                val target = stripQuotes(trimmed.substring(prefixLength).trim())
                if (target.isNotEmpty()) AgentCommand.TapElement(target) else null
            }

            lower.startsWith("long press ") -> {
                val target = stripQuotes(trimmed.substring(11).trim())
                if (target.isNotEmpty()) AgentCommand.LongPressElement(target) else null
            }

            lower.startsWith("open ") || lower.startsWith("launch ") -> {
                val prefixLength = if (lower.startsWith("open ")) 5 else 7
                val app = stripQuotes(trimmed.substring(prefixLength).trim())
                if (app.isNotEmpty()) AgentCommand.LaunchApp(app) else null
            }

            lower.startsWith("type ") || lower.startsWith("enter ") || lower.startsWith("input ") -> {
                val prefixLength = when {
                    lower.startsWith("type ") -> 5
                    lower.startsWith("enter ") -> 6
                    else -> 6
                }
                parseInputCommand(trimmed.substring(prefixLength).trim())
            }

            else -> null
        }
    }

    private fun parseInputCommand(body: String): AgentCommand.InputText? {
        if (body.isEmpty()) return null
        val inRegex = Regex("^(.+?)\\s+(?:in|into)\\s+(.+)$", RegexOption.IGNORE_CASE)
        val match = inRegex.find(body)
        return if (match != null) {
            val value = stripQuotes(match.groupValues[1].trim())
            val field = stripQuotes(match.groupValues[2].trim())
            if (value.isNotEmpty()) AgentCommand.InputText(field, value) else null
        } else {
            val value = stripQuotes(body)
            if (value.isNotEmpty()) AgentCommand.InputText(fieldHint = null, value = value) else null
        }
    }

    private fun parseDirection(token: String): ScrollDirection? = when (token) {
        "up" -> ScrollDirection.UP
        "down" -> ScrollDirection.DOWN
        "left" -> ScrollDirection.LEFT
        "right" -> ScrollDirection.RIGHT
        else -> null
    }

    private fun stripQuotes(value: String): String =
        value.removeSurrounding("\"").removeSurrounding("'").trim()
}
