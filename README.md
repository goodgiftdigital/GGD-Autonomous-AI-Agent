# GGD Autonomous AI Agent

Native Android accessibility, UI inspection, and safe in-app automation workbench built by **Goodgift Digital**.

- **App Name:** GGD AI Agent (`GGD Autonomous AI Agent`)
- **Developer:** Goodgift Digital
- **Technology:** Kotlin, Native Android SDK, Jetpack Compose, Material 3, Room, DataStore, Coroutines & Flow, MVVM
- **Minimum SDK:** API 26 (Android 8.0+)
- **Brand Palette:** Primary `#E67E22`, Accent `#F39C12`, Background `#111111`, Surface `#1C1C1C`

## Current Implementation Mode (Creator Program Compliant)

This initial build defaults to **Google Play Creator Program Compliant Mode**:
- Does **not** declare `android.permission.BIND_ACCESSIBILITY_SERVICE` or subclass `AccessibilityService`.
- Does **not** declare `android.permission.SYSTEM_ALERT_WINDOW` or `android.permission.QUERY_ALL_PACKAGES`.
- Runs screen reading, element matching, gesture dispatch, text input, and a draggable floating assistant **strictly inside GGD AI Agent's own activity window and Jetpack Compose hierarchy**, with targeted `<queries>` intent filters for launching Android Settings, Accessibility Settings, Dialer, Alarms, and Browser.

## Package Architecture

```text
com.goodgiftdigital.agent
├── accessibility   # UiNode, ScreenReader, ElementLocator, GestureController, TextInputController, AppLauncher, AccessibilityMonitor
├── automation      # AgentCommand, CommandParser, AutomationEngine, InteractiveSandboxRegistry
├── security        # CommandValidator, SafetyGuard (immediate Emergency STOP)
├── data            # Room ExecutionLogEntity/DAO/GgdDatabase, ActivityRepository, DataStore SettingsPreferences
├── overlay         # Draggable in-app FloatingAssistantOverlay
├── permissions     # PermissionStateInspector, PermissionsScreen
├── design          # Goodgift Digital Material 3 dark theme, bundled fonts, reusable components
├── settings        # SettingsScreen
├── navigation      # NavRoutes, adaptive GgdAppScaffold (NavigationBar / NavigationRail)
└── app             # GgdAgentApplication, AppContainer, AgentViewModel, Home/Setup/Assistant/Activity screens
```

## Main Screens

1. **Home Dashboard:** Hero status header, engine metrics, Start/Stop assistant controls, quick launch intents, live recent activity.
2. **Accessibility Setup:** Live `AccessibilityMonitor` status, native `ViewTree` scanner, Samsung Galaxy A16 (One UI) onboarding & troubleshooting tips.
3. **Assistant & Live Sandbox:** Deterministic command bar, quick command chips, live interactive Compose targets (including password redaction demo), structured screen tree viewer.
4. **Automation Activity:** Room-backed execution history with status filters, search, and clear confirmation.
5. **Permissions & Privacy:** Transparent posture of active, scoped, and deferred permissions with hard safety boundaries.
6. **Settings:** DataStore-backed toggles for sensitive action confirmation, redaction, floating bubble visibility, auto-inspect, and device profile.

## Device Testing Steps (Samsung Galaxy A16 & Android Devices)

1. Download the generated APK (`app-debug.apk`) from GitHub Actions artifacts (see [BUILDING.md](BUILDING.md)).
2. Open the downloaded file on your Samsung Galaxy A16 and allow **Install unknown apps** for your browser/files app if prompted.
3. Launch **GGD AI Agent** from the app drawer.
4. On **Home**, confirm **Engine Ready** and **In-App Overlay** badges appear, then tap **Start Assistant**.
5. Open the **Agent** tab and tap quick commands (`inspect`, `tap Counter`, `type Hello GGD in note`, `scroll down`, `type 1234 in password`) to verify live UI control and password blocking.
6. Test **STOP** in the top bar or inside the draggable floating assistant bubble and confirm subsequent commands are blocked until reset.
7. Open **Setup** and tap **Scan App ViewTree** to inspect the live native view hierarchy, and tap **System Panel** to verify the Android Accessibility Settings intent works cleanly.
8. Open **Logs** to confirm every action and block event persists locally across screen switches and restarts.

## Repository Target

Prepared for the Goodgift Digital GitHub repository: `ggd-autonomous-ai-agent`.
No API keys, passwords, signing keys, or secrets are stored in this repository.

## License

Copyright (c) Goodgift Digital. See [LICENSE](LICENSE).
