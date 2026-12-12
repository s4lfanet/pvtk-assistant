# Implementation plan

Done in this pass (P0 foundation): adapter boundary, status axes, presence tracker, connection manager, state log, GAME/LAB split, foreground fix, workflow. See FEATURE_MATRIX.

Next, in order:
1. **Run CI and fix compile/lint errors** in the Android files changed here (not compiled locally). Then test on device: presence stays stable across activity switches, notification shade, screen off.
2. **Device dump** (`adb shell uiautomator dump` while in game, and `adb logcat`): decide if any state is visible as nodes. Result decides the adapter path.
3. **Pick a real state source.** Options: (a) your authorized test client/server exposing state, implemented as `AuthorizedTestGameAdapter` (needs its interface from you); (b) MediaProjection + template matching with user-calibrated regions. Without one, P1/P2 features stay BLOCKED.
4. **Quest FSM** on top of `GameAdapter`: states IDLE, READ, ACCEPT, VERIFY_ACCEPT, NAVIGATE, VERIFY_LOCATION, BATTLE, CHECK_PROGRESS, SUBMIT, VERIFY_SUBMIT; each with precondition, timeout, retry limit, failure reason; counts only on `VERIFIED`. Unit test with `MockGameAdapter` first.
5. Move presence polling to a worker; cache volatile.
6. UI: compact translucent panel, tabs from the master prompt, bubble, resize, opacity, saved position, dashboard activity.
7. Signing via GitHub secrets, release assemble, SHA-256 in release notes.
