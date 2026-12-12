# Changelog
## 0.7-lab
- Added GameAdapter boundary (Reading, Capability, GameAction), MockGameAdapter, AccessibilityGameAdapter.
- Added four status axes, PresenceTracker, ConnectionManager (bounded retry, backoff), StateLog.
- GAME mode never shows mock data (N/A); LAB mode is explicit and labelled.
- Fixed foreground detection root cause (activity switches); accessibility state tracking.
- Workflow: test, APK, lint, checksum, report uploads.
- Docs added under docs/. Android code not compiled by the author; see KNOWN_ISSUES.
