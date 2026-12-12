package id.salfanet.pvtk;

/**
 * Foreground state machine with debounce and hysteresis.
 * A short loss of focus is RECHECKING, never "stopped". {@link #canAct()} uses the raw
 * observation only, so display hysteresis can never authorize an action on the game.
 */
public final class PresenceTracker {
    private final long graceMs;
    private final long enterDebounceMs;
    private Status.Presence confirmed = Status.Presence.UNKNOWN;
    private Status.Presence raw = Status.Presence.UNKNOWN;
    private Status.Presence candidate;
    private long candidateSince, lastForegroundSeen = -1, lastChange;

    public PresenceTracker(long graceMs, long enterDebounceMs) {
        this.graceMs = graceMs; this.enterDebounceMs = enterDebounceMs;
    }

    /** @return the display state after applying this observation. */
    public Status.Presence update(Status.Presence observed, long now) {
        raw = observed;
        switch (observed) {
            case NOT_INSTALLED: case SCREEN_OFF:
                return set(observed, now);                 // hard facts: immediate
            case FOREGROUND:
                if (confirmed == Status.Presence.FOREGROUND) { lastForegroundSeen = now; candidate = null; return confirmed; }
                if (confirmed == Status.Presence.RECHECKING && lastForegroundSeen >= 0) {
                    lastForegroundSeen = now; return set(Status.Presence.FOREGROUND, now); // quick recovery
                }
                if (candidate != Status.Presence.FOREGROUND) { candidate = Status.Presence.FOREGROUND; candidateSince = now; }
                if (now - candidateSince >= enterDebounceMs) { lastForegroundSeen = now; candidate = null; return set(Status.Presence.FOREGROUND, now); }
                return confirmed;
            default:                                        // BACKGROUND / UNKNOWN / INSTALLED
                if (confirmed == Status.Presence.FOREGROUND || confirmed == Status.Presence.RECHECKING) {
                    if (now - lastForegroundSeen < graceMs) return set(Status.Presence.RECHECKING, now);
                    return set(observed == Status.Presence.UNKNOWN ? Status.Presence.UNKNOWN : observed, now);
                }
                return set(observed, now);
        }
    }

    private Status.Presence set(Status.Presence next, long now) {
        if (next != confirmed) { confirmed = next; lastChange = now; }
        return confirmed;
    }

    public Status.Presence display() { return confirmed; }
    public long lastChange() { return lastChange; }
    /** True only when the latest raw observation is FOREGROUND. Never true while merely RECHECKING. */
    public boolean canAct() { return raw == Status.Presence.FOREGROUND; }
}
