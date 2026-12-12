# Audit Report: PVTK Assistant (baseline v0.6-lab, commit 049900c)

Method: manual read of every source file (about 300 lines of Java), manifest, accessibility config, Gradle, workflow and tests. Not run on a device. Android sources could not be compiled in the audit environment (no SDK access); compile status comes only from GitHub Actions.

Severity: C = critical, H = high, M = medium, L = low. Status: FIXED (code changed, unit tested only where pure Java), PARTIAL, OPEN.

| # | Finding | Root cause | Files | Sev | Status |
|---|---------|-----------|-------|-----|--------|
| 1 | Foreground flips to "not in foreground" while game runs | `GamePresence.status` used the last `MOVE_TO_FOREGROUND/BACKGROUND` event of any type. A game-internal activity switch emits BACKGROUND for the old activity, so the last event can be BACKGROUND while the game is visible. Window was 1 h, so a long session with no events gave "FOREGROUND UNKNOWN". Display hysteresis (6 s) only masked it. | GamePresence, PresenceDisplay | H | FIXED: foreground = package of last `ACTIVITY_RESUMED`; accessibility event from game window in last 3 s is positive evidence; `PresenceTracker` adds 8 s grace and a separate `canAct()` that uses the raw reading only. Device verification OPEN. |
| 2 | Engine shows STOPPED unexpectedly | `Engine.tick` stops on `!game.connected()`, manual flag, HP/bag, 30 s no-progress. In Lab these are mock toggles and `lastProgress` only advances on kill count, so slow phases (navigate needs 3 ticks, accept retried each tick) stall at 30 s. Stop reason is a free string. | Engine, MockGame | M | PARTIAL: reasons are now logged to `StateLog`; Engine rewrite to FSM per phase timeouts is OPEN (P1). |
| 3 | HP/MP/EXP/Copper/bag are fake | `OverlayService.render` read `MockGame` directly and hardcoded `1547/1375/60` max values. | OverlayService, MockGame | C | FIXED: Game mode reads `AccessibilityGameAdapter`, which returns UNAVAILABLE and shows N/A. Mock data only in LAB mode and labelled simulation. |
| 4 | "Engine: SIMULATION / NOT INTEGRATED" was the only integration signal | No integration status model | OverlayService | H | FIXED: four independent axes (`Status`), `ConnectionManager` derives Integration from adapter capabilities and heartbeat only. UI-only adapter is DEGRADED, never READY. |
| 5 | Auto Quest / Battle not real | No adapter boundary; `Engine.Adapter` is a mock-shaped interface of ints | Engine | C | PARTIAL: `GameAdapter` boundary created; real adapter refuses unverifiable actions (UNSUPPORTED). No verified source exists, see GAME_ARCHITECTURE.md. |
| 6 | Gesture delivered treated like a result | UI test strings only, but no type distinguished delivery from success | GameUiService, OverlayService | M | FIXED at model level: `GameAction.Outcome.DELIVERED_UNVERIFIED` is never `success()`. |
| 7 | Accessibility state not modelled | Only `instance != null` | GameUiService | M | FIXED: `Status.Accessibility` (READY / INTERRUPTED / DISCONNECTED), reset in `onUnbind`/`onDestroy`. CONNECTING and DISABLED-vs-revoked distinction OPEN. |
| 8 | UsageStats query on UI thread every 2 s | `render()` -> `GamePresence.status` | OverlayService | M | OPEN: move to a worker thread with cached result. |
| 9 | One-line, 40-method god class, UI built in code with hardcoded sizes | OverlayService | OverlayService | M | OPEN (P3 UI redesign). |
| 10 | Overlay too large | Fixed 360 dp panel, buttons 48 dp, 3 progress bars | OverlayService | L | OPEN. |
| 11 | Handler/leak review | Handler uses main Looper, `removeCallbacksAndMessages(null)` in `onDestroy`, calibration view removed. Static `instance` in `GameUiService` cleared on unbind/destroy. No leak found by reading; not profiled. | OverlayService, GameUiService | L | No change |
| 12 | Foreground service type | `specialUse` with a property; valid on API 34+. Notification has Emergency stop action. On API 33+ POST_NOTIFICATIONS is requested but start continues if denied. | Manifest, MainActivity | L | No change |
| 13 | Battery/OEM guidance missing | none | MainActivity | L | OPEN |
| 14 | Dead code | `PresenceDisplay` now unused in the app (kept for its test) | PresenceDisplay | L | OPEN |
| 15 | Workflow ran lint after upload and skipped test/lint upload on failure | android.yml | android.yml | L | FIXED |
| 16 | targetSdk 34 | Android 15/16 behaviour not covered | app/build.gradle | L | OPEN |
| 17 | No signing config | debug-signed APK only; update-over-install across machines would fail | app/build.gradle | M | OPEN (needs secrets in Actions) |

Race conditions: `Engine` is single-threaded on the main Handler; no race found while all work stays on main. Moving presence polling to a worker (item 8) requires making the cached presence volatile.
