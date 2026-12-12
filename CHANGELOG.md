# Changelog
## 0.8.1-lab
- With Screen read ON, every single-tap test (Auto, Accept, Speed) compares the area around the button before and after the tap and reports "screen REACTED" or "NO screen change". This is evidence, not proof the game action worked.
- Bar polling pauses while a tap test runs (screenshot rate limit).
## 0.8.0-lab
- Screen read (opt-in, Set tab): HP/MP bar fill is estimated from in-memory accessibility screenshots (Android 11+). Bar colour is learned at calibration (two taps, bar full). Result is a percentage only, labelled "(screen)", and N/A whenever the bar cannot be recognised. Screenshots are never stored or sent.
- Accessibility config now declares canTakeScreenshot; re-enable the service after updating.
- BarReader unit tests.
## 0.7.2-lab
- Battle tab: "Press Speed" taps the game's own speed button (calibrated point, one tap, result not verifiable). No speed multiplier is added by the Assistant.
- Log shows relative times; smaller panel text.
## 0.7.1-lab
- Battle/Quest tabs: one "Press Auto/Accept" button (calibrates on first use, then sends one tap), point status shown, clear points. Removed label-only test that cannot work on a canvas UI.
- Smaller floating panel.
## 0.7-lab
- Added GameAdapter boundary (Reading, Capability, GameAction), MockGameAdapter, AccessibilityGameAdapter.
- Added four status axes, PresenceTracker, ConnectionManager (bounded retry, backoff), StateLog.
- GAME mode never shows mock data (N/A); LAB mode is explicit and labelled.
- Fixed foreground detection root cause (activity switches); accessibility state tracking.
- Workflow: test, APK, lint, checksum, report uploads.
- Docs added under docs/. Android code not compiled by the author; see KNOWN_ISSUES.
