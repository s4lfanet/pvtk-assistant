# PVTK Assistant Lab v0.3
Android Java local simulation only. No actual game integration, speed modification or bundled original APK. MockGame supplies sample quest and telemetry data.
Build: JDK 17, Gradle 8.9, Android SDK 35. Run bash tests/run.sh then gradle :app:assembleDebug. APK output: app/build/outputs/apk/debug/app-debug.apk.
Device test: grant overlay permission, open panel, drag/minimize/restore, start simulation, test emergency stop and simulated disconnect/manual/stall. Android runtime not yet verified.

## v0.4: Read-only game detection
Grant Usage Access in Android settings, then launch PVTK English. Foreground detection is local and does not send or retain usage history. The game engine and telemetry remain simulated, not integrated. No game inputs are sent.
