# Changelog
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
