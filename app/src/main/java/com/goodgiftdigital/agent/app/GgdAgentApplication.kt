package com.goodgiftdigital.agent.app

import android.app.Application
import com.goodgiftdigital.agent.accessibility.AccessibilityMonitor
import com.goodgiftdigital.agent.accessibility.AppLauncher
import com.goodgiftdigital.agent.accessibility.ElementLocator
import com.goodgiftdigital.agent.accessibility.GestureController
import com.goodgiftdigital.agent.accessibility.ScreenReader
import com.goodgiftdigital.agent.accessibility.TextInputController
import com.goodgiftdigital.agent.automation.AutomationEngine
import com.goodgiftdigital.agent.automation.InteractiveSandboxRegistry
import com.goodgiftdigital.agent.data.ActivityRepository
import com.goodgiftdigital.agent.data.GgdDatabase
import com.goodgiftdigital.agent.data.SettingsPreferences
import com.goodgiftdigital.agent.security.CommandValidator
import com.goodgiftdigital.agent.security.SafetyGuard

/**
 * Simple manual dependency container wiring local persistence, safety controls,
 * and the in-app accessibility engine.
 */
class AppContainer(application: Application) {
    val database: GgdDatabase = GgdDatabase.getInstance(application)
    val activityRepository: ActivityRepository = ActivityRepository(database.executionLogDao())
    val settingsPreferences: SettingsPreferences = SettingsPreferences(application)
    val safetyGuard: SafetyGuard = SafetyGuard()
    val accessibilityMonitor: AccessibilityMonitor = AccessibilityMonitor(application)
    val screenReader: ScreenReader = ScreenReader()
    val elementLocator: ElementLocator = ElementLocator()
    val appLauncher: AppLauncher = AppLauncher(application)
    val commandValidator: CommandValidator = CommandValidator()
    var onNavigateBackCallback: () -> Unit = {}

    val sandboxRegistry: InteractiveSandboxRegistry = InteractiveSandboxRegistry(
        onNavigateBackRequest = { onNavigateBackCallback() }
    )
    val gestureController: GestureController = GestureController(sandboxRegistry)
    val textInputController: TextInputController = TextInputController(elementLocator, sandboxRegistry)

    val automationEngine: AutomationEngine = AutomationEngine(
        screenReader = screenReader,
        elementLocator = elementLocator,
        gestureController = gestureController,
        textInputController = textInputController,
        appLauncher = appLauncher,
        commandValidator = commandValidator,
        safetyGuard = safetyGuard,
        sandboxRegistry = sandboxRegistry,
        activityRepository = activityRepository
    )
}

class GgdAgentApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
