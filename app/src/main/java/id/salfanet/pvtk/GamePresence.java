package id.salfanet.pvtk;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Process;

/** Local, read-only foreground detection. Never implies a game-engine connection. */
final class GamePresence {
    static final String PACKAGE = "cmn.phongvan.truyenky.en";
    static boolean hasUsageAccess(Context context) {
        AppOpsManager ops = context.getSystemService(AppOpsManager.class);
        if (ops == null) return false;
        try {
            int mode = Build.VERSION.SDK_INT >= 29
                ? ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.getPackageName())
                : ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.getPackageName());
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (RuntimeException ex) { return false; }
    }
    static boolean installed(Context context) {
        try { context.getPackageManager().getPackageInfo(PACKAGE, 0); return true; }
        catch (PackageManager.NameNotFoundException ex) { return false; }
    }
    /** Map to the legacy labels still used by gesture-test gating. Only FOREGROUND is "DETECTED / FOREGROUND". */
    static String label(Status.Presence p) {
        switch (p) {
            case NOT_INSTALLED: return "NOT INSTALLED";
            case SCREEN_OFF: return "SCREEN OFF";
            case FOREGROUND: return "DETECTED / FOREGROUND";
            case BACKGROUND: return "NOT IN FOREGROUND";
            case INSTALLED: return "INSTALLED / FOREGROUND UNKNOWN";
            case RECHECKING: return "RECHECKING";
            default: return "UNKNOWN";
        }
    }
    static String status(Context context) { return label(observe(context)); }

    /**
     * Raw observation, no hysteresis (PresenceTracker does that). Root cause of the old flicker:
     * the last MOVE_TO_FOREGROUND/BACKGROUND event was used, but PVTK switching between its own
     * activities emits a BACKGROUND for the old one, so the game briefly looked "not foreground".
     * Now the foreground app is the package of the most recent ACTIVITY_RESUMED event, and
     * a recent accessibility event from the game window counts as positive evidence.
     */
    static Status.Presence observe(Context context) {
        if (!installed(context)) return Status.Presence.NOT_INSTALLED;
        android.os.PowerManager power = context.getSystemService(android.os.PowerManager.class);
        if (power != null && !power.isInteractive()) return Status.Presence.SCREEN_OFF;
        if (GameUiService.recentGameEvent(3000L)) return Status.Presence.FOREGROUND;
        if (!hasUsageAccess(context)) return Status.Presence.UNKNOWN;
        UsageStatsManager manager = context.getSystemService(UsageStatsManager.class);
        if (manager == null) return Status.Presence.UNKNOWN;
        try {
            long now = System.currentTimeMillis();
            UsageEvents events = manager.queryEvents(now - WINDOW_MS, now);
            if (events == null) return Status.Presence.UNKNOWN;
            UsageEvents.Event event = new UsageEvents.Event();
            String lastForegroundPackage = null;
            while (events.hasNextEvent()) {
                events.getNextEvent(event);
                int type = event.getEventType();
                boolean resumed = Build.VERSION.SDK_INT >= 29
                    ? type == UsageEvents.Event.ACTIVITY_RESUMED
                    : type == UsageEvents.Event.MOVE_TO_FOREGROUND;
                if (resumed) lastForegroundPackage = event.getPackageName();
            }
            if (lastForegroundPackage == null) return Status.Presence.INSTALLED;
            return PACKAGE.equals(lastForegroundPackage) ? Status.Presence.FOREGROUND : Status.Presence.BACKGROUND;
        } catch (RuntimeException ex) { return Status.Presence.UNKNOWN; }
    }
    private static final long WINDOW_MS = 2L * 3600000L;
}
