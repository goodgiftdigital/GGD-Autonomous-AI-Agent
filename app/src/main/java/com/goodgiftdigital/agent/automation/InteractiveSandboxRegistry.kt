package com.goodgiftdigital.agent.automation

import com.goodgiftdigital.agent.accessibility.ActionResult
import com.goodgiftdigital.agent.accessibility.GestureTargetBridge
import com.goodgiftdigital.agent.accessibility.NodeBounds
import com.goodgiftdigital.agent.accessibility.ScrollDirection
import com.goodgiftdigital.agent.accessibility.TextInputBridge
import com.goodgiftdigital.agent.accessibility.UiNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Real interactive UI state rendered on the Assistant screen's Accessibility Sandbox.
 * Every engine command operates directly on these live Compose nodes.
 */
data class SandboxState(
    val noteInput: String = "",
    val searchInput: String = "",
    val tapCounter: Int = 0,
    val wifiToggleOn: Boolean = true,
    val scrollIndex: Int = 0,
    val highlightedNodeId: String? = null,
    val lastActionFeedback: String = "Sandbox ready. Run a command or tap Inspect Screen.",
    val checklistItems: List<String> = listOf(
        "Accessibility Node Traversal",
        "Case-Insensitive Element Locator",
        "Safe Tap & Long-Press Bridge",
        "Scrollable Container Control",
        "Protected Field Redaction",
        "Emergency STOP Kill-Switch",
        "Targeted App Launch Intents",
        "Room Execution History Log",
        "Samsung Galaxy A16 Guide"
    )
)

/**
 * Bridges real Jetpack Compose controls inside the app to [GestureTargetBridge] and
 * [TextInputBridge] so every Phase 1 automation capability runs live and visibly.
 */
class InteractiveSandboxRegistry(
    private val onNavigateBackRequest: () -> Unit = {}
) : GestureTargetBridge, TextInputBridge {

    private val _state = MutableStateFlow(SandboxState())
    val state: StateFlow<SandboxState> = _state.asStateFlow()

    fun updateNoteInput(value: String) {
        _state.update { it.copy(noteInput = value) }
    }

    fun updateSearchInput(value: String) {
        _state.update { it.copy(searchInput = value) }
    }

    fun incrementCounter() {
        _state.update {
            it.copy(
                tapCounter = it.tapCounter + 1,
                highlightedNodeId = ID_COUNTER_BTN,
                lastActionFeedback = "Counter incremented to ${it.tapCounter + 1}."
            )
        }
    }

    fun toggleWifiFlag() {
        _state.update {
            val next = !it.wifiToggleOn
            it.copy(
                wifiToggleOn = next,
                highlightedNodeId = ID_SYNC_TOGGLE,
                lastActionFeedback = "Diagnostic beacon turned ${if (next) "ON" else "OFF"}."
            )
        }
    }

    fun highlightNode(nodeId: String?) {
        _state.update { it.copy(highlightedNodeId = nodeId) }
    }

    fun resetSandbox() {
        _state.value = SandboxState(lastActionFeedback = "Sandbox reset to default state.")
    }

    /**
     * Produces the live [UiNode] tree mirroring the rendered Compose sandbox elements.
     */
    fun snapshotTree(): UiNode {
        val s = _state.value
        val baseTop = 260
        return UiNode(
            id = "sandbox_root",
            text = "GGD Sandbox Window",
            className = "ComposeRoot",
            bounds = NodeBounds(0, 0, 1080, 2400),
            depth = 0,
            children = listOf(
                UiNode(
                    id = ID_NOTE_FIELD,
                    text = s.noteInput.ifBlank { null },
                    contentDescription = "Command note field",
                    className = "OutlinedTextField",
                    bounds = NodeBounds(48, baseTop, 1032, baseTop + 140),
                    isEditable = true,
                    isClickable = true
                ),
                UiNode(
                    id = ID_SEARCH_FIELD,
                    text = s.searchInput.ifBlank { null },
                    contentDescription = "Search element field",
                    className = "OutlinedTextField",
                    bounds = NodeBounds(48, baseTop + 160, 1032, baseTop + 300),
                    isEditable = true,
                    isClickable = true
                ),
                UiNode(
                    id = ID_PASSWORD_FIELD,
                    text = "••••••••",
                    contentDescription = "Protected password demo field",
                    className = "PasswordTextField",
                    bounds = NodeBounds(48, baseTop + 320, 1032, baseTop + 460),
                    isEditable = true,
                    isPassword = true
                ),
                UiNode(
                    id = ID_COUNTER_BTN,
                    text = "Increment Counter (${s.tapCounter})",
                    contentDescription = "Increment counter button",
                    className = "Button",
                    bounds = NodeBounds(48, baseTop + 490, 520, baseTop + 610),
                    isClickable = true,
                    isLongClickable = true
                ),
                UiNode(
                    id = ID_SYNC_TOGGLE,
                    text = if (s.wifiToggleOn) "Beacon: ON" else "Beacon: OFF",
                    contentDescription = "Diagnostic beacon toggle",
                    className = "ToggleButton",
                    bounds = NodeBounds(560, baseTop + 490, 1032, baseTop + 610),
                    isClickable = true
                ),
                UiNode(
                    id = ID_SUBMIT_BTN,
                    text = "Submit Note",
                    contentDescription = "Submit note action",
                    className = "Button",
                    bounds = NodeBounds(48, baseTop + 635, 520, baseTop + 755),
                    isClickable = true
                ),
                UiNode(
                    id = ID_RESET_BTN,
                    text = "Reset Sandbox",
                    contentDescription = "Reset sandbox state",
                    className = "OutlinedButton",
                    bounds = NodeBounds(560, baseTop + 635, 1032, baseTop + 755),
                    isClickable = true
                ),
                UiNode(
                    id = ID_CHECKLIST_SCROLL,
                    text = "Checklist (${s.scrollIndex + 1}/${s.checklistItems.size})",
                    contentDescription = "Scrollable capability checklist",
                    className = "LazyColumn",
                    bounds = NodeBounds(48, baseTop + 790, 1032, baseTop + 1280),
                    isScrollable = true,
                    children = s.checklistItems.mapIndexed { idx, label ->
                        UiNode(
                            id = "checklist_item_$idx",
                            text = label,
                            contentDescription = "Capability item ${idx + 1}",
                            className = "ListItem",
                            bounds = NodeBounds(64, baseTop + 810 + (idx * 90), 1016, baseTop + 890 + (idx * 90)),
                            isClickable = true
                        )
                    }
                )
            )
        )
    }

    override fun performTap(node: UiNode): ActionResult {
        return when (node.id) {
            ID_COUNTER_BTN -> {
                incrementCounter()
                ActionResult.Success(
                    message = "Tapped \"${node.displayLabel}\".",
                    details = "Counter is now ${_state.value.tapCounter}.",
                    targetId = node.id
                )
            }
            ID_SYNC_TOGGLE -> {
                toggleWifiFlag()
                ActionResult.Success(
                    message = "Toggled diagnostic beacon.",
                    details = "New state: ${if (_state.value.wifiToggleOn) "ON" else "OFF"}.",
                    targetId = node.id
                )
            }
            ID_SUBMIT_BTN -> {
                val note = _state.value.noteInput.trim()
                if (note.isEmpty()) {
                    ActionResult.Failure(
                        message = "Submit Note had no text.",
                        reason = "Type text into \"Command note field\" first."
                    )
                } else {
                    _state.update {
                        it.copy(
                            highlightedNodeId = ID_SUBMIT_BTN,
                            lastActionFeedback = "Submitted note: \"$note\"."
                        )
                    }
                    ActionResult.Success(
                        message = "Submitted note \"$note\".",
                        targetId = node.id
                    )
                }
            }
            ID_RESET_BTN -> {
                resetSandbox()
                ActionResult.Success("Sandbox reset.", targetId = node.id)
            }
            else -> {
                _state.update {
                    it.copy(
                        highlightedNodeId = node.id,
                        lastActionFeedback = "Tapped \"${node.displayLabel}\" at ${node.bounds.toShortString()}."
                    )
                }
                ActionResult.Success(
                    message = "Tapped \"${node.displayLabel}\".",
                    details = "Bounds ${node.bounds.toShortString()}",
                    targetId = node.id
                )
            }
        }
    }

    override fun performLongPress(node: UiNode): ActionResult {
        _state.update {
            it.copy(
                highlightedNodeId = node.id,
                lastActionFeedback = "Long-pressed \"${node.displayLabel}\"."
            )
        }
        return ActionResult.Success(
            message = "Long-pressed \"${node.displayLabel}\".",
            details = "Bounds ${node.bounds.toShortString()}",
            targetId = node.id
        )
    }

    override fun performScroll(direction: ScrollDirection): ActionResult {
        val maxIdx = (_state.value.checklistItems.size - 1).coerceAtLeast(0)
        val delta = when (direction) {
            ScrollDirection.DOWN, ScrollDirection.RIGHT -> 2
            ScrollDirection.UP, ScrollDirection.LEFT -> -2
        }
        val next = (_state.value.scrollIndex + delta).coerceIn(0, maxIdx)
        _state.update {
            it.copy(
                scrollIndex = next,
                highlightedNodeId = ID_CHECKLIST_SCROLL,
                lastActionFeedback = "Scrolled ${direction.name.lowercase()} to item ${next + 1}/${it.checklistItems.size}."
            )
        }
        return ActionResult.Success(
            message = "Scrolled ${direction.name.lowercase()}.",
            details = "Focused item ${next + 1}: ${_state.value.checklistItems[next]}",
            targetId = ID_CHECKLIST_SCROLL
        )
    }

    override fun performSwipe(direction: ScrollDirection): ActionResult =
        performScroll(direction).let { result ->
            if (result is ActionResult.Success) {
                result.copy(message = "Swiped ${direction.name.lowercase()}.")
            } else {
                result
            }
        }

    override fun performNavigateBack(): ActionResult {
        onNavigateBackRequest()
        return ActionResult.Success("Navigated back.")
    }

    override fun enterText(node: UiNode, text: String): ActionResult {
        return when (node.id) {
            ID_NOTE_FIELD -> {
                _state.update {
                    it.copy(
                        noteInput = text,
                        highlightedNodeId = ID_NOTE_FIELD,
                        lastActionFeedback = "Entered \"$text\" into Command Note."
                    )
                }
                ActionResult.Success(
                    message = "Entered text into Command Note.",
                    details = "Value: \"$text\"",
                    targetId = node.id
                )
            }
            ID_SEARCH_FIELD -> {
                _state.update {
                    it.copy(
                        searchInput = text,
                        highlightedNodeId = ID_SEARCH_FIELD,
                        lastActionFeedback = "Entered \"$text\" into Search Element."
                    )
                }
                ActionResult.Success(
                    message = "Entered text into Search Element.",
                    details = "Value: \"$text\"",
                    targetId = node.id
                )
            }
            else -> ActionResult.Failure(
                message = "No writable binding for \"${node.displayLabel}\".",
                reason = "Only non-sensitive editable sandbox fields accept automated input."
            )
        }
    }

    companion object {
        const val ID_NOTE_FIELD = "sandbox_note_field"
        const val ID_SEARCH_FIELD = "sandbox_search_field"
        const val ID_PASSWORD_FIELD = "sandbox_password_field"
        const val ID_COUNTER_BTN = "sandbox_counter_button"
        const val ID_SYNC_TOGGLE = "sandbox_beacon_toggle"
        const val ID_SUBMIT_BTN = "sandbox_submit_button"
        const val ID_RESET_BTN = "sandbox_reset_button"
        const val ID_CHECKLIST_SCROLL = "sandbox_checklist_scroll"
    }
}
