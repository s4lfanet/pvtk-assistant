# PVTK Assistant Lab v0.3

Android Java prototype for local simulation only. No actual game integration, network access, speed modification or bundled original APK. MockGame supplies sample quest and telemetry data.

Build: JDK 17, Gradle 8.9, Android SDK 35. Run `bash tests/run.sh` then `gradle :app:assembleDebug :app:lintDebug`. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Device test: grant overlay permission, open panel, drag/minimize/restore, start simulation, test emergency stop and simulated disconnect/manual/stall. Android runtime not yet verified.
