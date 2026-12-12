package id.salfanet.pvtk;

import java.util.EnumSet;
import java.util.Set;

/**
 * Integration status derived from adapter capabilities and heartbeat results only.
 * READY is never assigned just because the game is on screen.
 * Reconnect uses bounded retries with exponential backoff.
 */
public final class ConnectionManager {
    private final long baseBackoffMs, maxBackoffMs, heartbeatTimeoutMs;
    private final int maxAttempts;
    private final StateLog log;
    private Status.Integration status = Status.Integration.NOT_AVAILABLE;
    private int attempts;
    private long nextAttemptAt, lastHeartbeatOk = -1;
    private boolean needsRecheck;

    public ConnectionManager(StateLog log, long baseBackoffMs, long maxBackoffMs, int maxAttempts, long heartbeatTimeoutMs) {
        this.log = log; this.baseBackoffMs = baseBackoffMs; this.maxBackoffMs = maxBackoffMs;
        this.maxAttempts = maxAttempts; this.heartbeatTimeoutMs = heartbeatTimeoutMs;
    }

    public Status.Integration status() { return status; }
    public int attempts() { return attempts; }
    public long nextAttemptAt() { return nextAttemptAt; }
    /** After a reconnect the user must re-verify state before automation may resume. */
    public boolean needsRecheck() { return needsRecheck; }
    public void acknowledgeRecheck() { needsRecheck = false; }

    /** Evaluate adapter state. Call periodically from a worker, not the main thread. */
    public void evaluate(GameAdapter adapter, boolean gameReachable, long now) {
        if (adapter == null) { move(Status.Integration.NOT_AVAILABLE, "no adapter", now); return; }
        Set<Capability> caps = adapter.capabilities();
        boolean hasLink = caps.contains(Capability.HEARTBEAT) || caps.contains(Capability.CHARACTER_VITALS);
        if (!hasLink) {
            // Only UI-level control (or nothing): honest label, not READY.
            Set<Capability> ui = EnumSet.of(Capability.UI_TAP_EXACT, Capability.UI_TAP_CALIBRATED);
            boolean uiOnly = false;
            for (Capability c : ui) if (caps.contains(c)) uiOnly = true;
            move(uiOnly && gameReachable ? Status.Integration.DEGRADED : Status.Integration.NOT_AVAILABLE,
                uiOnly ? "UI control only; no telemetry/heartbeat" : "no capabilities", now);
            return;
        }
        Reading<Boolean> hb = adapter.heartbeat();
        if (hb.available && Boolean.TRUE.equals(hb.value) && gameReachable) {
            lastHeartbeatOk = now;
            if (status == Status.Integration.RECONNECTING || status == Status.Integration.DISCONNECTED) needsRecheck = true;
            attempts = 0; move(Status.Integration.READY, "heartbeat ok", now); return;
        }
        if (status == Status.Integration.NOT_AVAILABLE) { move(Status.Integration.INITIALIZING, "adapter present", now); }
        boolean timedOut = lastHeartbeatOk >= 0 && now - lastHeartbeatOk > heartbeatTimeoutMs;
        if (status == Status.Integration.READY) {
            move(timedOut ? Status.Integration.DISCONNECTED : Status.Integration.DEGRADED, "heartbeat missing", now);
        }
        if (status == Status.Integration.DEGRADED && timedOut) move(Status.Integration.DISCONNECTED, "heartbeat timeout", now);
        if (status == Status.Integration.DISCONNECTED || status == Status.Integration.RECONNECTING) {
            if (attempts >= maxAttempts) { move(Status.Integration.DISCONNECTED, "retry limit reached; manual reconnect required", now); return; }
            if (now >= nextAttemptAt) {
                attempts++;
                long wait = Math.min(maxBackoffMs, baseBackoffMs << Math.min(attempts - 1, 20));
                nextAttemptAt = now + wait;
                move(Status.Integration.RECONNECTING, "attempt " + attempts + "/" + maxAttempts, now);
            }
        }
    }

    /** User pressed reconnect after the retry limit. */
    public void manualReconnect(long now) { attempts = 0; nextAttemptAt = now; move(Status.Integration.RECONNECTING, "manual reconnect", now); }

    private void move(Status.Integration next, String why, long now) {
        if (next == status) return;
        if (log != null) log.transition(now, "integration", status, next, why);
        status = next;
    }
}
