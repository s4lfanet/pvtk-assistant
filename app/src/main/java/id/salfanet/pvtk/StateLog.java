package id.salfanet.pvtk;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/** Bounded, thread-safe structured log of state transitions and stop reasons. */
public final class StateLog {
    public static final class Entry {
        public final long time; public final String axis, from, to, reason;
        Entry(long time, String axis, String from, String to, String reason) {
            this.time = time; this.axis = axis; this.from = from; this.to = to; this.reason = reason;
        }
        @Override public String toString() {
            return String.format(Locale.US, "%d %s %s->%s %s", time, axis, from, to, reason);
        }
    }
    private final Deque<Entry> entries = new ArrayDeque<>();
    private final int max;
    public StateLog(int max) { this.max = Math.max(10, max); }
    public synchronized void transition(long now, String axis, Object from, Object to, String reason) {
        entries.addFirst(new Entry(now, axis, String.valueOf(from), String.valueOf(to), reason == null ? "" : reason));
        while (entries.size() > max) entries.removeLast();
    }
    public synchronized List<Entry> snapshot() { return new ArrayList<>(entries); }
    public synchronized void clear() { entries.clear(); }
}
