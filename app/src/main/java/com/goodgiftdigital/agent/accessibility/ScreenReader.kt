package com.goodgiftdigital.agent.accessibility

import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView

/**
 * Reads and structures accessible UI hierarchies.
 *
 * Operates strictly within the application's own UI hierarchy (View tree and registered Compose
 * sandbox nodes) to comply with Google Play Creator Program rules while preserving the full
 * tree-traversal contract.
 */
class ScreenReader(
    private val maxDepth: Int = 18,
    private val maxNodes: Int = 250,
    private val redactSensitiveFields: Boolean = true
) {

    /**
     * Traverses a structured [UiNode] tree and computes screen summary metrics.
     */
    fun readNodeTree(
        root: UiNode?,
        sourceName: String = "In-App Accessibility Sandbox"
    ): ScreenSnapshot {
        if (root == null) {
            return ScreenSnapshot(
                sourceName = sourceName,
                isScreenAccessible = false,
                note = "No active window root node is available."
            )
        }

        val collected = mutableListOf<UiNode>()
        var redactedCount = 0

        fun visit(node: UiNode, depth: Int) {
            if (collected.size >= maxNodes || depth > maxDepth) return
            if (!node.isVisibleToUser) return

            val shouldRedact = redactSensitiveFields && (node.isPassword || looksLikeSensitiveLabel(node))
            if (shouldRedact) redactedCount++

            val sanitized = node.copy(
                text = if (shouldRedact) null else node.text?.trim()?.takeIf { it.isNotEmpty() },
                contentDescription = node.contentDescription?.trim()?.takeIf { it.isNotEmpty() },
                isPassword = node.isPassword || shouldRedact,
                depth = depth,
                children = emptyList()
            )
            collected.add(sanitized)

            for (child in node.children) {
                if (collected.size >= maxNodes) break
                visit(child, depth + 1)
            }
        }

        visit(root, 0)

        return ScreenSnapshot(
            timestampMs = System.currentTimeMillis(),
            sourceName = sourceName,
            root = root,
            nodes = collected,
            totalNodeCount = collected.size,
            clickableCount = collected.count { it.isClickable },
            editableCount = collected.count { it.isEditable },
            scrollableCount = collected.count { it.isScrollable },
            redactedSensitiveCount = redactedCount,
            isScreenAccessible = collected.isNotEmpty()
        )
    }

    /**
     * Traverses a live Android [View] hierarchy inside this app's own Activity window.
     */
    fun captureViewHierarchy(
        rootView: View?,
        sourceName: String = "Active Activity ViewTree"
    ): ScreenSnapshot {
        if (rootView == null) {
            return ScreenSnapshot(
                sourceName = sourceName,
                isScreenAccessible = false,
                note = "Activity window decor view is not currently attached."
            )
        }
        val uiRoot = viewToUiNode(rootView, depth = 0, indexPath = "0")
        return readNodeTree(uiRoot, sourceName)
    }

    private fun viewToUiNode(view: View, depth: Int, indexPath: String): UiNode {
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        val bounds = NodeBounds(
            left = location[0],
            top = location[1],
            right = location[0] + view.width,
            bottom = location[1] + view.height
        )

        val isEditable = view is EditText
        val isPassword = if (view is EditText) isPasswordInputType(view.inputType) else false
        val rawText = if (view is TextView && !isPassword) view.text?.toString() else null
        val isScrollable = view is ScrollView || view is HorizontalScrollView ||
            view is AdapterView<*> || view.canScrollVertically(1) || view.canScrollVertically(-1)

        val children = if (view is ViewGroup && depth < maxDepth) {
            (0 until view.childCount).map { idx ->
                viewToUiNode(view.getChildAt(idx), depth + 1, "$indexPath.$idx")
            }
        } else {
            emptyList()
        }

        val idName = view.tag?.toString() ?: "view_$indexPath"
        return UiNode(
            id = idName,
            text = rawText,
            contentDescription = view.contentDescription?.toString(),
            className = view.javaClass.simpleName.ifBlank { "View" },
            bounds = bounds,
            isClickable = view.isClickable,
            isLongClickable = view.isLongClickable,
            isEditable = isEditable,
            isScrollable = isScrollable,
            isPassword = isPassword,
            isEnabled = view.isEnabled,
            isVisibleToUser = view.visibility == View.VISIBLE,
            depth = depth,
            children = children
        )
    }

    private fun isPasswordInputType(inputType: Int): Boolean {
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val cls = inputType and InputType.TYPE_MASK_CLASS
        return (cls == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            )) || (cls == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun looksLikeSensitiveLabel(node: UiNode): Boolean {
        if (!node.isEditable) return false
        val combined = listOfNotNull(node.text, node.contentDescription, node.id)
            .joinToString(" ")
            .lowercase()
        return SENSITIVE_FIELD_KEYWORDS.any { combined.contains(it) }
    }

    companion object {
        private val SENSITIVE_FIELD_KEYWORDS = listOf(
            "password", "passcode", "pin", "otp", "one-time", "cvv", "cvc", "card number"
        )
    }
}
