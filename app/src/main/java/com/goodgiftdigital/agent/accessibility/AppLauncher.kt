package com.goodgiftdigital.agent.accessibility

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings

/**
 * Supported safe launch targets resolved via zero-permission Android intents and targeted <queries>.
 */
data class LaunchableTarget(
    val id: String,
    val label: String,
    val aliases: List<String>,
    val description: String
)

/**
 * Launches Android system screens and installed apps via supported intents without QUERY_ALL_PACKAGES.
 */
class AppLauncher(private val context: Context) {

    fun launchByNameOrAlias(query: String): ActionResult {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) {
            return ActionResult.Failure("App launch failed.", "No app or target name was provided.")
        }

        val intent = when {
            normalized in listOf("settings", "android settings", "device settings") ->
                Intent(Settings.ACTION_SETTINGS)
            normalized in listOf("accessibility", "accessibility settings") ->
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            normalized in listOf("overlay", "display over apps", "overlay settings") ->
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
            normalized in listOf("app info", "application settings") ->
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
            normalized in listOf("dialer", "phone", "call") ->
                Intent(Intent.ACTION_DIAL)
            normalized in listOf("clock", "alarms", "alarm") ->
                Intent(AlarmClock.ACTION_SHOW_ALARMS)
            normalized in listOf("browser", "web", "chrome") ->
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.android.com"))
            else -> findLauncherIntentByLabel(normalized)
        }

        if (intent == null) {
            return ActionResult.Failure(
                message = "Application \"$query\" is unavailable.",
                reason = "No matching launchable intent was found under declared <queries> rules."
            )
        }

        return startSafely(intent, query)
    }

    fun openAndroidAccessibilitySettings(): ActionResult =
        startSafely(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), "Accessibility Settings")

    fun openAppDetailsSettings(): ActionResult =
        startSafely(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ),
            "App Info Settings"
        )

    private fun findLauncherIntentByLabel(normalizedQuery: String): Intent? {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val matches = pm.queryIntentActivities(mainIntent, 0)
        val resolved = matches.firstOrNull { info ->
            val label = info.loadLabel(pm).toString().lowercase()
            val pkg = info.activityInfo.packageName.lowercase()
            label == normalizedQuery || label.contains(normalizedQuery) || pkg == normalizedQuery
        } ?: return null

        return pm.getLaunchIntentForPackage(resolved.activityInfo.packageName)
    }

    private fun startSafely(intent: Intent, label: String): ActionResult {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            ActionResult.Success(
                message = "Opened $label.",
                details = intent.action ?: intent.component?.flattenToShortString()
            )
        } catch (_: ActivityNotFoundException) {
            ActionResult.Failure(
                message = "Unable to open $label.",
                reason = "No compatible app or settings screen is installed on this device."
            )
        } catch (ex: SecurityException) {
            ActionResult.Failure(
                message = "Android denied opening $label.",
                reason = ex.localizedMessage ?: "Security restriction prevented launch."
            )
        }
    }

    companion object {
        val BUILT_IN_TARGETS = listOf(
            LaunchableTarget("settings", "Settings", listOf("settings", "device settings"), "Android system settings"),
            LaunchableTarget("accessibility", "Accessibility", listOf("accessibility"), "Device accessibility panel"),
            LaunchableTarget("dialer", "Dialer", listOf("dialer", "phone"), "System phone dialer (no auto-call)"),
            LaunchableTarget("clock", "Alarms", listOf("clock", "alarms"), "System clock and alarms"),
            LaunchableTarget("browser", "Browser", listOf("browser", "web"), "Default web browser")
        )
    }
}
