package id.salfanet.pvtk;

/** The four independent status axes. They must never be collapsed into one label. */
public final class Status {
    private Status() {}
    public enum Presence { NOT_INSTALLED, INSTALLED, FOREGROUND, BACKGROUND, RECHECKING, UNKNOWN, SCREEN_OFF }
    public enum Integration { NOT_AVAILABLE, INITIALIZING, READY, DEGRADED, DISCONNECTED, RECONNECTING }
    public enum Automation { IDLE, STARTING, RUNNING, PAUSED, RECOVERING, COMPLETED, STOPPED, ERROR }
    public enum Accessibility { DISABLED, CONNECTING, READY, INTERRUPTED, DISCONNECTED }
}
