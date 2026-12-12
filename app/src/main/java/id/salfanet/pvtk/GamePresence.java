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
    static String status(Context context) {
        if (!installed(context)) return "NOT INSTALLED";
        if (!hasUsageAccess(context)) return "USAGE ACCESS REQUIRED";
        UsageStatsManager manager = context.getSystemService(UsageStatsManager.class);
        if (manager == null) return "UNKNOWN";
        try {
            long now = System.currentTimeMillis();
            UsageEvents events = manager.queryEvents(now - 3600000L, now);
            if (events == null) return "UNKNOWN";
            UsageEvents.Event event = new UsageEvents.Event();
            boolean seen = false;
            boolean targetForeground = false;
            while (events.hasNextEvent()) {
                events.getNextEvent(event);
                if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    seen = true;
                    targetForeground = PACKAGE.equals(event.getPackageName());
                } else if (event.getEventType() == UsageEvents.Event.MOVE_TO_BACKGROUND
                    && PACKAGE.equals(event.getPackageName())) {
                    seen = true;
                    targetForeground = false;
                }
            }
            if (!seen) return "INSTALLED / FOREGROUND UNKNOWN";
            android.os.PowerManager power = context.getSystemService(android.os.PowerManager.class);
            if (power != null && !power.isInteractive()) return "SCREEN OFF";
            return targetForeground ? "DETECTED / FOREGROUND" : "NOT IN FOREGROUND";
        } catch (RuntimeException ex) { return "UNKNOWN"; }
    }
}
