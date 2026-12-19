package com.goodgiftdigital.agent.accessibility

/**
 * Criteria used to search for UI elements within a [ScreenSnapshot].
 */
data class ElementQuery(
    val text: String? = null,
    val contentDescription: String? = null,
    val clickableOnly: Boolean = false,
    val editableOnly: Boolean = false,
    val scrollableOnly: Boolean = false,
    val exactMatch: Boolean = false,
    val ignoreCase: Boolean = true
)

/**
 * Explicit lookup outcome to handle missing and ambiguous matches safely.
 */
sealed class LocatorResult {
    data class Found(val node: UiNode, val matchStrategy: String) : LocatorResult()
    data class Ambiguous(val candidates: List<UiNode>, val queryLabel: String) : LocatorResult()
    data class NotFound(val queryLabel: String, val reason: String) : LocatorResult()
}

/**
 * Locates accessible elements inside a [ScreenSnapshot] with deterministic matching priority.
 */
class ElementLocator {

    /**
     * Finds a single element matching [query]. Exact matches take precedence over partial matches.
     */
    fun locate(snapshot: ScreenSnapshot, query: ElementQuery): LocatorResult {
        val label = query.text ?: query.contentDescription ?: when {
            query.editableOnly -> "editable field"
            query.clickableOnly -> "clickable button"
            query.scrollableOnly -> "scrollable container"
            else -> "element"
        }

        if (snapshot.nodes.isEmpty()) {
            return LocatorResult.NotFound(label, "Current screen snapshot has no accessible nodes.")
        }

        val typeFiltered = snapshot.nodes.filter { node ->
            node.isEnabled &&
                (!query.clickableOnly || node.isClickable) &&
                (!query.editableOnly || node.isEditable) &&
                (!query.scrollableOnly || node.isScrollable)
        }

        if (typeFiltered.isEmpty()) {
            return LocatorResult.NotFound(label, "No enabled elements match the required control type.")
        }

        val textTerm = query.text?.trim()?.takeIf { it.isNotEmpty() }
        val descTerm = query.contentDescription?.trim()?.takeIf { it.isNotEmpty() }

        if (textTerm == null && descTerm == null) {
            return when (typeFiltered.size) {
                1 -> LocatorResult.Found(typeFiltered.first(), "unique_type_match")
                else -> LocatorResult.Ambiguous(typeFiltered, label)
            }
        }

        // First try exact matches for highest precision.
        val exactMatches = typeFiltered.filter { node ->
            matches(node, textTerm, descTerm, exact = true, ignoreCase = query.ignoreCase)
        }
        if (exactMatches.size == 1) {
            return LocatorResult.Found(exactMatches.first(), "exact_match")
        }
        if (exactMatches.size > 1) {
            return LocatorResult.Ambiguous(exactMatches, label)
        }

        if (query.exactMatch) {
            return LocatorResult.NotFound(label, "No exact match found for \"$label\".")
        }

        // Fall back to partial / case-insensitive matching.
        val partialMatches = typeFiltered.filter { node ->
            matches(node, textTerm, descTerm, exact = false, ignoreCase = query.ignoreCase)
        }
        return when (partialMatches.size) {
            0 -> LocatorResult.NotFound(label, "No visible element matched \"$label\".")
            1 -> LocatorResult.Found(partialMatches.first(), "partial_match")
            else -> LocatorResult.Ambiguous(partialMatches, label)
        }
    }

    /**
     * Convenience lookup for clickable controls by text or content description.
     */
    fun findClickable(snapshot: ScreenSnapshot, term: String): LocatorResult =
        locate(
            snapshot,
            ElementQuery(text = term, clickableOnly = true, exactMatch = false, ignoreCase = true)
        ).let { result ->
            if (result is LocatorResult.NotFound) {
                locate(
                    snapshot,
                    ElementQuery(
                        contentDescription = term,
                        clickableOnly = true,
                        exactMatch = false,
                        ignoreCase = true
                    )
                )
            } else {
                result
            }
        }

    /**
     * Convenience lookup for editable input fields.
     */
    fun findEditableField(snapshot: ScreenSnapshot, hintOrLabel: String? = null): LocatorResult =
        locate(
            snapshot,
            ElementQuery(
                text = hintOrLabel,
                contentDescription = hintOrLabel,
                editableOnly = true,
                exactMatch = false,
                ignoreCase = true
            )
        )

    /**
     * Returns all matching nodes for inspection and search highlighting.
     */
    fun findAllMatching(snapshot: ScreenSnapshot, query: String): List<UiNode> {
        val term = query.trim()
        if (term.isEmpty()) return snapshot.nodes
        return snapshot.nodes.filter { node ->
            matches(node, textTerm = term, descTerm = term, exact = false, ignoreCase = true)
        }
    }

    private fun matches(
        node: UiNode,
        textTerm: String?,
        descTerm: String?,
        exact: Boolean,
        ignoreCase: Boolean
    ): Boolean {
        val nodeText = if (node.isPassword) null else node.text
        val nodeDesc = node.contentDescription
        val nodeId = node.id

        val textHit = textTerm != null && (
            compareStrings(nodeText, textTerm, exact, ignoreCase) ||
                compareStrings(nodeDesc, textTerm, exact, ignoreCase) ||
                compareStrings(nodeId, textTerm, exact, ignoreCase)
            )
        val descHit = descTerm != null && (
            compareStrings(nodeDesc, descTerm, exact, ignoreCase) ||
                compareStrings(nodeText, descTerm, exact, ignoreCase)
            )
        return textHit || descHit
    }

    private fun compareStrings(
        candidate: String?,
        target: String,
        exact: Boolean,
        ignoreCase: Boolean
    ): Boolean {
        if (candidate.isNullOrBlank()) return false
        return if (exact) {
            candidate.equals(target, ignoreCase = ignoreCase)
        } else {
            candidate.contains(target, ignoreCase = ignoreCase)
        }
    }
}
