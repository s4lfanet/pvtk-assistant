# Test report

| Type | Evidence | Result |
|---|---|---|
| Pure-Java unit tests (`bash tests/run.sh`): Engine (10), PresenceDisplay (6), State/Presence/Connection/Adapter (28) | Run on Linux, JDK 17, output 44 PASS lines | PASS (44/44) |
| Android compile, lint, APK build | Not run (no SDK access; push to GitHub not possible: invalid token) | NOT RUN |
| Device tests (presence, overlay, accessibility, 30 min / 1 h / 4 h stability, ANR, CPU, battery) | Not run | NOT RUN |
| Integration tests against a game or test client | Not run | NOT RUN |

Unit tests of the mock engine do not prove real-game behaviour.
