# Development

## Build

Use JDK 17, Android SDK Platform 34 and the checked-in Gradle wrapper. Place your Firebase Android configuration at `app/google-services.json`. Do not commit that file. Branches and pull requests use an offline placeholder client for lint, tests and APK compilation. Their artifacts are labelled `offline-ci-apk` and are never published as releases. Tag builds require the real `GOOGLE_SERVICES_JSON` repository secret.

```sh
./gradlew --no-daemon assembleDebug
```

For the local verification and unsigned release build

```sh
./gradlew --no-daemon lint test assembleDebug assembleRelease
```

Release signing requires a separate configuration.

## Local records

The app uses Android preferences for settings and SQLite for local scores. Use the settings screen to import or export backups. Remote score upload is not implemented.

## Offline smoke check

Build the debug APK and start a fresh, disposable API 34 AOSP emulator named with the `math-smoke-` prefix. Set `ANDROID_HOME` to the SDK or place `adb` on `PATH`. Replace the example serial and AVD name with those of the disposable emulator.

```sh
python3 tools/smoke-menu.py --serial emulator-5556 --avd math-smoke-local --apk app/build/outputs/apk/debug/app-debug.apk
```

The check requires a fresh install, enables airplane mode before installation, opens the menu and verifies that the first question and timer appear.
