# Feature matrix (baseline v0.7-lab)

Statuses: NOT STARTED, IN PROGRESS, IMPLEMENTED, UNIT TESTED, INTEGRATION TESTED, DEVICE VERIFIED, BLOCKED.
Nothing is DEVICE VERIFIED. "UNIT TESTED" means pure-Java tests on a PC, not Android runtime.

| Feature | Status | Note |
|---|---|---|
| Game / Lab mode separation (no mock data in GAME) | IMPLEMENTED | Android UI not compiled here; `Reading` and adapters UNIT TESTED |
| GameAdapter, Capability, Reading, GameAction | UNIT TESTED | |
| MockGameAdapter | UNIT TESTED | Lab only |
| AccessibilityGameAdapter | UNIT TESTED | All data UNAVAILABLE by design |
| Presence state machine + hysteresis + canAct | UNIT TESTED | |
| Foreground detection fix (ACTIVITY_RESUMED + a11y evidence) | IMPLEMENTED | needs device |
| Integration state machine, bounded retry, backoff | UNIT TESTED | |
| Accessibility state axis | IMPLEMENTED | CONNECTING not modelled |
| State transition log with timestamps | UNIT TESTED | in-memory, Log tab |
| Emergency Stop (header + notification) | IMPLEMENTED | existing; device test OPEN |
| Tap result check via before/after screen region | IN PROGRESS | RegionMatcher UNIT TESTED; flow compiled in CI, not device verified |
| Single exact-label click / calibrated single tap | IMPLEMENTED | existing v0.5, delivery only |
| Lab quest/battle/farm simulation | UNIT TESTED | simulation only |
| Real Auto Accept / Submit / Confirm | BLOCKED | no verified state source or result verification |
| Real Auto Navigation | BLOCKED | same |
| Real Auto Battle toggle + battle state | BLOCKED | same |
| Quest FSM with per-action verify/timeout/retry | NOT STARTED | design in IMPLEMENTATION_PLAN |
| Quest queue priority, failed counter | NOT STARTED | Lab queue exists without priority |
| HP/MP bar percentage from screen | IN PROGRESS | BarReader UNIT TESTED; screenshot + calibration compiled in CI, not device verified |
| Real EXP/Copper/bag/round via screen | NOT STARTED | needs digit/template recognition from real captures |
| Real HP/MP absolute values | BLOCKED | screen gives percent only |
| Farming statistics from real data | BLOCKED | Lab only |
| Stuck/recovery for real game | BLOCKED | needs state source |
| Supported speed control | NOT STARTED | game's own speed button not yet examined |
| Visual recognition (MediaProjection, template/OCR) | NOT STARTED | needs reference captures; user consent flow |
| Compact professional floating UI, tabs, bubble, resize, opacity, position memory | NOT STARTED | current UI is the old panel (drag, minimize, clamp only) |
| Dashboard main page | NOT STARTED | current MainActivity is a button list |
| Diagnostics export | NOT STARTED | |
| Background-thread presence polling | NOT STARTED | AUDIT #8 |
| Release signing | NOT STARTED | needs secrets |
| CI: tests, lint, APK, checksum, report upload | IMPLEMENTED | not yet run (push impossible here) |
