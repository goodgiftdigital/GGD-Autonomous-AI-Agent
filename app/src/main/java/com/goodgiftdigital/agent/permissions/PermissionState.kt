package com.goodgiftdigital.agent.permissions

import android.content.Context
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat

enum class PermissionCategoryStatus {
    ACTIVE,
    NOT_REQUIRED,
    OPTIONAL_SYSTEM,
    DEFERRED_PHASE_3
}

/**
 * Transparent permission & compliance item displayed in the onboarding and privacy screens.
 */
data class PermissionItem(
    val id: String,
    val title: String,
    val statusLabel: String,
    val status: PermissionCategoryStatus,
    val explanation: String,
    val androidSettingAction: String? = null
)

/**
 * Evaluates current permission posture honestly without silently enabling or bypassing anything.
 */
object PermissionStateInspector {

    fun inspect(context: Context): List<PermissionItem> {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val systemAccessibilityOn = am?.isEnabled == true
        val micGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        return listOf(
            PermissionItem(
                id = "in_app_engine",
                title = "In-App Accessibility Engine",
                statusLabel = "Active",
                status = PermissionCategoryStatus.ACTIVE,
                explanation = "Traverses and interacts with nodes inside GGD AI Agent's own UI hierarchy with zero privileged permissions."
            ),
            PermissionItem(
                id = "system_accessibility",
                title = "Android Accessibility Service",
                statusLabel = if (systemAccessibilityOn) "System On (Not Bound)" else "Not Bound",
                status = PermissionCategoryStatus.OPTIONAL_SYSTEM,
                explanation = "System-wide BIND_ACCESSIBILITY_SERVICE is intentionally omitted in this Google Play Creator Compliant build. You can review Android's Accessibility panel anytime.",
                androidSettingAction = "accessibility"
            ),
            PermissionItem(
                id = "floating_overlay",
                title = "Floating Assistant",
                statusLabel = "In-App Mode",
                status = PermissionCategoryStatus.NOT_REQUIRED,
                explanation = "Uses a draggable in-app Compose overlay instead of SYSTEM_ALERT_WINDOW so it never obstructs or impersonates other apps."
            ),
            PermissionItem(
                id = "app_launch",
                title = "Targeted App Launching",
                statusLabel = "Scoped Intents",
                status = PermissionCategoryStatus.ACTIVE,
                explanation = "Uses Android <queries> intent filters for Settings, Accessibility, Dialer, Alarms, and Browser without QUERY_ALL_PACKAGES."
            ),
            PermissionItem(
                id = "microphone",
                title = "Microphone (Voice Commands)",
                statusLabel = if (micGranted) "Granted" else "Not Requested",
                status = PermissionCategoryStatus.DEFERRED_PHASE_3,
                explanation = "Voice input belongs to Phase 3. RECORD_AUDIO is not declared or requested until voice functionality is enabled."
            )
        )
    }
}
