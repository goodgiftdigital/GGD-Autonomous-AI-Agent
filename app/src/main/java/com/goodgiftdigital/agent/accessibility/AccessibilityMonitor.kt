package com.goodgiftdigital.agent.accessibility

import android.content.Context
import android.view.accessibility.AccessibilityManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Snapshot of accessibility engine health and system accessibility transparency status.
 */
data class AccessibilityHealth(
    val inAppEngineReady: Boolean = true,
    val systemAccessibilityEnabled: Boolean = false,
    val compliantModeActive: Boolean = true,
    val connectedWindowName: String = "In-App Accessibility Sandbox",
    val lastCheckTimestampMs: Long = System.currentTimeMillis(),
    val disconnectedReason: String? = null,
    val troubleshootingTips: List<String> = emptyList()
)

/**
 * Monitors readiness of the in-app accessibility engine and reads general system
 * AccessibilityManager state without binding any AccessibilityService.
 */
class AccessibilityMonitor(private val context: Context) {

    private val _health = MutableStateFlow(evaluateHealth())
    val health: StateFlow<AccessibilityHealth> = _health.asStateFlow()

    fun refresh(connectedWindowName: String = _health.value.connectedWindowName): AccessibilityHealth {
        val updated = evaluateHealth(connectedWindowName)
        _health.value = updated
        return updated
    }

    fun reportDisconnection(reason: String) {
        _health.value = _health.value.copy(
            inAppEngineReady = false,
            disconnectedReason = reason,
            lastCheckTimestampMs = System.currentTimeMillis(),
            troubleshootingTips = defaultTroubleshootingTips()
        )
    }

    fun restoreConnection(windowName: String = "In-App Accessibility Sandbox") {
        _health.value = evaluateHealth(windowName)
    }

    private fun evaluateHealth(
        connectedWindowName: String = "In-App Accessibility Sandbox"
    ): AccessibilityHealth {
        val accessibilityManager =
            context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val systemEnabled = accessibilityManager?.isEnabled == true

        return AccessibilityHealth(
            inAppEngineReady = true,
            systemAccessibilityEnabled = systemEnabled,
            compliantModeActive = true,
            connectedWindowName = connectedWindowName,
            lastCheckTimestampMs = System.currentTimeMillis(),
            disconnectedReason = null,
            troubleshootingTips = defaultTroubleshootingTips()
        )
    }

    private fun defaultTroubleshootingTips(): List<String> = listOf(
        "On Samsung Galaxy A16 (One UI): open Settings > Accessibility > Installed apps to review system accessibility services.",
        "If Android restricts a sideloaded app's settings, go to Settings > Apps > GGD AI Agent > More (⋮) > Allow restricted settings.",
        "This build runs in Google Play Creator Compliant Mode (in-app UI inspection and in-app floating assistant) with zero privileged service permissions.",
        "Keep Emergency STOP visible before running automated UI commands so execution halts immediately."
    )
}
