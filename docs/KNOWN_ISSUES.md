# Known issues (v0.7-lab)

- Android sources changed in this version were never compiled or run by the author of this change; first CI run may show errors.
- Real-game quest, battle, navigation and telemetry are unavailable; GAME mode shows N/A and refuses to start automation.
- UsageStats is queried on the main thread every 2 s.
- Floating panel is still large and uses default buttons.
- Foreground fix is untested on HyperOS/MIUI/Samsung/Oppo/Vivo and Android 13-16.
- Game is canvas/SurfaceView rendered (confirmed in decompiled code); no accessibility nodes for game buttons.
- Debug-signed only.
