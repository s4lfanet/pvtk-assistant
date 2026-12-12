# Build guide
Requirements: JDK 17, Gradle 8.9, Android SDK platform 35 and build-tools 35.0.0.
1. `bash tests/run.sh` (pure-Java tests).
2. `gradle :app:assembleDebug` then `gradle :app:lintDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.
3. CI: `.github/workflows/android.yml` does the same, uploads APK + SHA-256, test report and lint report. Do not commit signing keys; use Actions secrets when release signing is added.
Do not commit the original game APK (`*.apk` is git-ignored).
