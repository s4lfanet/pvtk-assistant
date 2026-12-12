# PVTK Assistant Lab (v0.7)
Android Java local simulation only. No actual game integration, speed modification or bundled original APK. MockGame supplies sample quest and telemetry data.
Build: JDK 17, Gradle 8.9, Android SDK 35. Run bash tests/run.sh then gradle :app:assembleDebug. APK output: app/build/outputs/apk/debug/app-debug.apk.
Device test: grant overlay permission, open panel, drag/minimize/restore, start simulation, test emergency stop and simulated disconnect/manual/stall. Android runtime not yet verified.

## v0.4: Read-only game detection
Grant Usage Access in Android settings, then launch PVTK English. Foreground detection is local and does not send or retain usage history. The game engine and telemetry remain simulated, not integrated. No game inputs are sent.

## v0.5: Opt-in UI interaction tests
Only for authorized testing. Enable PVTK Lab UI Test in Accessibility settings. The service is package-scoped. Quest/Battle tabs can test an exact accessible control; if the canvas exposes none, calibrate a visible Accept Quest or Auto button, then manually initiate a single tap while that same screen is visible. The overlay temporarily hides. No repeated blind taps. A delivered tap is not proof of game action success. Full auto quest, live telemetry and navigation remain unimplemented. Simulation is separate. Emergency STOP cancels pending tests (an already dispatched tap cannot be undone).

## v0.6: status stability and diagnostics
Display-only foreground hysteresis labels temporary loss as RECHECKING, not connected. Raw detection still gates calibrated gesture tests. Screen off and revoked permissions are immediate. The panel distinguishes LAB IDLE/RUNNING from PVTK presence. Exact UI tests hide the overlay temporarily and recover after a callback timeout. Lab faults can be reset separately; simulation still does not control real game quests. No claim of runtime validation.

## v0.7: adapter boundary and honest status
GAME mode shows N/A for anything without a verified source and refuses to start automation; LAB mode is the simulator. See docs/ (AUDIT_REPORT, GAME_ARCHITECTURE, FEATURE_MATRIX, KNOWN_ISSUES). Not yet run on a device.
