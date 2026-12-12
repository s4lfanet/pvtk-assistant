package id.salfanet.pvtk;

/**
 * A value that is either really read from a source or explicitly UNAVAILABLE.
 * Production (Game mode) code must never substitute a simulated value for an unavailable one.
 */
public final class Reading<T> {
    public final T value;
    public final boolean available;
    public final String reason;
    private Reading(T value, boolean available, String reason) {
        this.value = value; this.available = available; this.reason = reason;
    }
    public static <T> Reading<T> of(T value) { return new Reading<>(value, true, ""); }
    public static <T> Reading<T> unavailable(String reason) { return new Reading<>(null, false, reason); }
    public String display() { return available ? String.valueOf(value) : "N/A"; }
}
