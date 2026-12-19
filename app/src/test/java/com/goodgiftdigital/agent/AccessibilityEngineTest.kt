package com.goodgiftdigital.agent

import com.goodgiftdigital.agent.accessibility.ActionResult
import com.goodgiftdigital.agent.accessibility.ElementLocator
import com.goodgiftdigital.agent.accessibility.ElementQuery
import com.goodgiftdigital.agent.accessibility.GestureController
import com.goodgiftdigital.agent.accessibility.LocatorResult
import com.goodgiftdigital.agent.accessibility.ScreenReader
import com.goodgiftdigital.agent.accessibility.ScrollDirection
import com.goodgiftdigital.agent.accessibility.TextInputController
import com.goodgiftdigital.agent.automation.CommandParser
import com.goodgiftdigital.agent.automation.InteractiveSandboxRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityEngineTest {

    private val screenReader = ScreenReader()
    private val elementLocator = ElementLocator()

    @Test
    fun `screen reader traverses nodes and redacts password fields`() {
        val registry = InteractiveSandboxRegistry()
        val snapshot = screenReader.readNodeTree(registry.snapshotTree())

        assertTrue(snapshot.isScreenAccessible)
        assertTrue(snapshot.totalNodeCount > 10)
        assertTrue(snapshot.clickableCount >= 4)
        assertTrue(snapshot.editableCount >= 2)
        assertTrue(snapshot.scrollableCount >= 1)
        assertTrue(snapshot.redactedSensitiveCount >= 1)

        val passwordNode = snapshot.nodes.first { it.id == InteractiveSandboxRegistry.ID_PASSWORD_FIELD }
        assertNull(passwordNode.text)
        assertTrue(passwordNode.isPassword)
        assertEquals("[REDACTED PASSWORD FIELD]", passwordNode.displayLabel)
    }

    @Test
    fun `element locator supports case-insensitive partial matching and handles missing elements`() {
        val registry = InteractiveSandboxRegistry()
        val snapshot = screenReader.readNodeTree(registry.snapshotTree())

        val found = elementLocator.findClickable(snapshot, "counter")
        assertTrue(found is LocatorResult.Found)
        assertEquals(InteractiveSandboxRegistry.ID_COUNTER_BTN, (found as LocatorResult.Found).node.id)

        val missing = elementLocator.findClickable(snapshot, "nonexistent_button_xyz")
        assertTrue(missing is LocatorResult.NotFound)
    }

    @Test
    fun `element locator reports ambiguous results safely`() {
        val registry = InteractiveSandboxRegistry()
        val snapshot = screenReader.readNodeTree(registry.snapshotTree())

        val result = elementLocator.locate(snapshot, ElementQuery(editableOnly = true))
        assertTrue(result is LocatorResult.Ambiguous)
        assertTrue((result as LocatorResult.Ambiguous).candidates.size >= 2)
    }

    @Test
    fun `gesture and text controllers update sandbox state and block password input`() {
        val registry = InteractiveSandboxRegistry()
        val gestureController = GestureController(registry)
        val textController = TextInputController(elementLocator, registry)
        val snapshot = screenReader.readNodeTree(registry.snapshotTree())

        val counterNode = (elementLocator.findClickable(snapshot, "counter") as LocatorResult.Found).node
        val tapResult = gestureController.tap(counterNode)
        assertTrue(tapResult is ActionResult.Success)
        assertEquals(1, registry.state.value.tapCounter)

        val scrollResult = gestureController.scroll(ScrollDirection.DOWN)
        assertTrue(scrollResult is ActionResult.Success)
        assertTrue(registry.state.value.scrollIndex > 0)

        val typeResult = textController.setText(snapshot, "note", "Goodgift test")
        assertTrue(typeResult is ActionResult.Success)
        assertEquals("Goodgift test", registry.state.value.noteInput)

        val passwordNode = snapshot.nodes.first { it.id == InteractiveSandboxRegistry.ID_PASSWORD_FIELD }
        val blockedResult = textController.applyToNode(passwordNode, "secret123")
        assertTrue(blockedResult is ActionResult.Blocked)
    }

    @Test
    fun `command parser parses valid structured commands cleanly`() {
        assertNotNull(CommandParser.parse("inspect"))
        assertNotNull(CommandParser.parse("tap Counter"))
        assertNotNull(CommandParser.parse("type Hello World in note"))
        assertNotNull(CommandParser.parse("scroll down"))
        assertNotNull(CommandParser.parse("open settings"))
        assertNull(CommandParser.parse("   "))
    }
}
