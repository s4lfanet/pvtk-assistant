import id.salfanet.pvtk.*;

public class StateTest {
    static void check(boolean ok, String s) { if (!ok) throw new AssertionError(s); System.out.println("PASS: " + s); }

    public static void main(String[] a) {
        // --- PresenceTracker: hysteresis, debounce, canAct ---
        PresenceTracker p = new PresenceTracker(8000, 0);
        check(p.update(Status.Presence.FOREGROUND, 1000) == Status.Presence.FOREGROUND, "foreground confirmed");
        check(p.update(Status.Presence.UNKNOWN, 2000) == Status.Presence.RECHECKING && !p.canAct(), "brief loss -> RECHECKING and cannot act");
        check(p.update(Status.Presence.BACKGROUND, 5000) == Status.Presence.RECHECKING, "still within grace");
        check(p.update(Status.Presence.FOREGROUND, 6000) == Status.Presence.FOREGROUND && p.canAct(), "fast recovery");
        p.update(Status.Presence.BACKGROUND, 7000);
        check(p.update(Status.Presence.BACKGROUND, 20000) == Status.Presence.BACKGROUND, "sustained background confirmed");
        p.update(Status.Presence.FOREGROUND, 21000);
        check(p.update(Status.Presence.SCREEN_OFF, 22000) == Status.Presence.SCREEN_OFF, "screen off immediate");
        check(p.update(Status.Presence.NOT_INSTALLED, 23000) == Status.Presence.NOT_INSTALLED, "uninstall immediate");
        PresenceTracker d = new PresenceTracker(8000, 1000);
        check(d.update(Status.Presence.FOREGROUND, 0) != Status.Presence.FOREGROUND, "enter debounce delays foreground");
        check(d.update(Status.Presence.FOREGROUND, 1200) == Status.Presence.FOREGROUND, "enter debounce confirms");

        // --- ConnectionManager: never READY from presence alone ---
        StateLog log = new StateLog(50);
        ConnectionManager c = new ConnectionManager(log, 1000, 8000, 3, 5000);
        GameAdapter real = new AccessibilityGameAdapter(() -> true);
        c.evaluate(real, true, 1000);
        check(c.status() == Status.Integration.DEGRADED, "UI-only adapter is DEGRADED, never READY");
        c.evaluate(real, false, 2000);
        check(c.status() == Status.Integration.NOT_AVAILABLE, "game not reachable -> NOT_AVAILABLE");
        c.evaluate(null, true, 3000);
        check(c.status() == Status.Integration.NOT_AVAILABLE, "no adapter -> NOT_AVAILABLE");

        MockGame g = new MockGame();
        MockGameAdapter m = new MockGameAdapter(g);
        ConnectionManager c2 = new ConnectionManager(log, 1000, 8000, 3, 5000);
        c2.evaluate(m, true, 0);
        check(c2.status() == Status.Integration.READY, "heartbeat ok -> READY (sim)");
        g.online = false;
        c2.evaluate(m, true, 1000);
        check(c2.status() == Status.Integration.DEGRADED, "missing heartbeat -> DEGRADED");
        c2.evaluate(m, true, 7000);
        check(c2.status() == Status.Integration.RECONNECTING && c2.attempts() == 1, "timeout -> bounded reconnect attempt 1");
        c2.evaluate(m, true, 7500);
        check(c2.attempts() == 1, "backoff prevents immediate retry");
        c2.evaluate(m, true, 8100); check(c2.attempts() == 2, "attempt 2 after backoff");
        c2.evaluate(m, true, 10200); check(c2.attempts() == 3, "attempt 3");
        c2.evaluate(m, true, 20000);
        check(c2.status() == Status.Integration.DISCONNECTED && c2.attempts() == 3, "retry limit reached -> DISCONNECTED");
        g.online = true;
        c2.manualReconnect(21000);
        c2.evaluate(m, true, 21000);
        check(c2.status() == Status.Integration.READY && c2.needsRecheck(), "reconnect requires state recheck");
        c2.acknowledgeRecheck();
        check(!c2.needsRecheck(), "recheck acknowledged");
        check(!log.snapshot().isEmpty(), "transitions logged with timestamps");

        // --- Adapter honesty ---
        GameAdapter r = new AccessibilityGameAdapter(() -> true);
        check(!r.hp().available && r.hp().display().equals("N/A"), "real adapter HP is N/A, not simulated");
        check(!r.exp().available && !r.copper().available && !r.bagCapacity().available, "real adapter exp/copper/bag unavailable");
        check(r.execute(GameAction.Type.ACCEPT_QUEST).outcome == GameAction.Outcome.UNSUPPORTED, "real adapter refuses unverifiable action");
        check(!r.execute(GameAction.Type.ACCEPT_QUEST).success(), "UNSUPPORTED is not success");
        check(!new GameAction.Result(GameAction.Outcome.DELIVERED_UNVERIFIED, "tap").success(), "delivered gesture is not success");
        check(m.isSimulation() && !r.isSimulation(), "simulation flag separates mock from real");
    }
}
