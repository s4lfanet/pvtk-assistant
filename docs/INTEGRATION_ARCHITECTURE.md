# Integration architecture

```
UI (OverlayService, MainActivity)  --reads-->  four status axes (Status)
        |                                           ^
        v                                           |
 Engine (Lab FSM today) --uses--> GameAdapter <-- ConnectionManager (Integration axis)
                                   |  |
                    MockGameAdapter   AccessibilityGameAdapter
                    (LAB, simulation) (GAME, all data UNAVAILABLE)
 PresenceTracker  <-- GamePresence.observe()   StateLog <-- all transitions
```

Rules enforced in code and tests:
- `Reading<T>`: a value is either real or UNAVAILABLE (`N/A`). No fallback to mock in GAME mode.
- `GameAction.Outcome`: only `VERIFIED` is success; a delivered gesture is `DELIVERED_UNVERIFIED`.
- `ConnectionManager`: READY requires an adapter with HEARTBEAT or CHARACTER_VITALS and a positive heartbeat while the game is reachable. UI-only adapters are DEGRADED. Retries are bounded (default 5) with exponential backoff (1 s up to 30 s); after reconnect `needsRecheck()` is true until acknowledged.
- `PresenceTracker.canAct()` uses the raw observation; the 8 s RECHECKING grace is display only.
- Emergency Stop: header STOP button and notification action call `emergency()`, which bumps `actionEpoch`, cancels pending taps and calls `Engine.stop`.

Not yet built from the requested list: `GameStateRepository`, `GameStateObserver`, `GameActionExecutor`, `GameTelemetryProvider`, `GameCapabilityRegistry` (capabilities are currently a `Set<Capability>` on each adapter), `AuthorizedTestGameAdapter` (needs the test client's interface from you).
