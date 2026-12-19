# Building & Downloading GGD Autonomous AI Agent

## Automated Builds (GitHub Actions)

Every push to `main`, every pull request targeting `main`, and any manual run from the **Actions** tab executes `.github/workflows/android-build.yml`:

1. Sets up JDK 17 (Temurin) and Android SDK.
2. Runs `./gradlew :app:testDebugUnitTest`.
3. Builds `./gradlew :app:assembleDebug`.
4. Uploads `app/build/outputs/apk/debug/app-debug.apk` as artifact `ggd-autonomous-ai-agent-debug-apk` (30-day retention).

### How to Download & Install the APK

1. Open your GitHub repository: `ggd-autonomous-ai-agent`.
2. Go to **Actions** → select the latest green **Android CI Build** run.
3. Scroll to **Artifacts** and download **ggd-autonomous-ai-agent-debug-apk**.
4. Extract the `.zip` archive to get `app-debug.apk`.
5. Transfer it to your Android phone (or open GitHub directly on the phone) and tap the APK to install.

## Local Build

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Expected debug APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Signed Release Procedure (Later)

Never commit signing keystores or passwords to GitHub. When ready to publish a signed release:

1. Generate an upload keystore locally using `keytool`.
2. Store the base64-encoded keystore and passwords in **GitHub Repository Secrets**:
   - `KEYSTORE_PATH` (written by workflow from secret)
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`
3. Add a separate release workflow triggered on version tags (`v*`) that reads those secrets from environment variables and executes `./gradlew :app:bundleRelease` or `./gradlew :app:assembleRelease`.
