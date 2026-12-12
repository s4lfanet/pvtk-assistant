package id.salfanet.pvtk;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.function.Consumer;

/** Explicitly enabled, package-scoped UI testing. No game memory or network access. */
public final class GameUiService extends AccessibilityService {
    private static GameUiService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static volatile long lastGameEventAt = -1;
    private static volatile Status.Accessibility state = Status.Accessibility.DISABLED;
    static boolean ready() { return instance != null; }
    static Status.Accessibility state() { return state; }
    /** True if the PVTK window itself produced an accessibility event within the last windowMs. */
    static boolean recentGameEvent(long windowMs) {
        long t = lastGameEventAt;
        return t >= 0 && android.os.SystemClock.elapsedRealtime() - t <= windowMs;
    }
    @Override protected void onServiceConnected() { instance = this; state = Status.Accessibility.READY; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        // Service is package-scoped in XML; re-check anyway. Only a timestamp is kept; no content is read or stored.
        if (event != null && GamePresence.PACKAGE.contentEquals(event.getPackageName() == null ? "" : event.getPackageName()))
            lastGameEventAt = android.os.SystemClock.elapsedRealtime();
    }
    @Override public void onInterrupt() { state = Status.Accessibility.INTERRUPTED; }
    @Override public boolean onUnbind(android.content.Intent intent) {
        if (instance == this) { instance = null; state = Status.Accessibility.DISCONNECTED; lastGameEventAt = -1; }
        return super.onUnbind(intent);
    }
    @Override public void onDestroy() {
        if (instance == this) { instance = null; state = Status.Accessibility.DISCONNECTED; lastGameEventAt = -1; }
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
    /**
     * One screenshot, kept in memory only, delivered on the main thread (null on failure or Android < 11).
     * Never stored or sent anywhere. Caller must recycle the bitmap.
     */
    static void screenshot(Consumer<android.graphics.Bitmap> done) {
        GameUiService service = instance;
        if (service == null || android.os.Build.VERSION.SDK_INT < 30 || !GamePresence.PACKAGE.equals(activePackage(service))) { done.accept(null); return; }
        service.shoot(done);
    }
    private static String activePackage(GameUiService service) {
        AccessibilityNodeInfo root = service.gameRoot();
        if (root == null) return null;
        try { return String.valueOf(root.getPackageName()); } finally { root.recycle(); }
    }
    @android.annotation.TargetApi(30)
    private void shoot(Consumer<android.graphics.Bitmap> done) {
        try {
            takeScreenshot(android.view.Display.DEFAULT_DISPLAY, getMainExecutor(), new TakeScreenshotCallback() {
                @Override public void onSuccess(ScreenshotResult result) {
                    android.graphics.Bitmap hw = null, sw = null;
                    try {
                        hw = android.graphics.Bitmap.wrapHardwareBuffer(result.getHardwareBuffer(), result.getColorSpace());
                        if (hw != null) sw = hw.copy(android.graphics.Bitmap.Config.ARGB_8888, false);
                    } finally {
                        if (hw != null) hw.recycle();
                        result.getHardwareBuffer().close();
                    }
                    done.accept(sw);
                }
                @Override public void onFailure(int errorCode) { done.accept(null); }
            });
        } catch (RuntimeException ex) { done.accept(null); }
    }
    private AccessibilityNodeInfo gameRoot() {
        PowerManager power = getSystemService(PowerManager.class);
        if (power == null || !power.isInteractive()) return null;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return null;
        if (!GamePresence.PACKAGE.contentEquals(root.getPackageName() == null ? "" : root.getPackageName())) {
            root.recycle(); return null;
        }
        return root;
    }
    static String inspect() {
        if (instance == null) return "ACCESSIBILITY OFF";
        AccessibilityNodeInfo root = instance.gameRoot();
        if (root == null) return "PVTK window unavailable";
        ArrayDeque<AccessibilityNodeInfo> queue = new ArrayDeque<>();
        queue.add(root);
        int visited = 0, labels = 0;
        try {
            while (!queue.isEmpty() && visited < 400) {
                AccessibilityNodeInfo n = queue.remove();
                visited++;
                try {
                    if (n.isVisibleToUser() && (!label(n.getText()).isEmpty() || !label(n.getContentDescription()).isEmpty())) labels++;
                    for (int i=0;i<n.getChildCount() && queue.size()<400;i++) {
                        AccessibilityNodeInfo child=n.getChild(i); if(child!=null)queue.add(child);
                    }
                } finally { n.recycle(); }
            }
        } finally { while(!queue.isEmpty())queue.remove().recycle(); }
        return "PVTK window OK; labeled nodes: " + labels;
    }
    private static String label(CharSequence text) {
        return text==null ? "" : text.toString().trim().toLowerCase(Locale.ROOT);
    }
    private static boolean matches(AccessibilityNodeInfo n, String[] labels) {
        if (!n.isVisibleToUser() || !n.isEnabled()) return false;
        for(String s:labels) if(s.equals(label(n.getText())) || s.equals(label(n.getContentDescription())))return true;
        return false;
    }
    // One exact, unambiguous visible accessibility control. No fuzzy matches.
    static String clickLabel(String... labels) {
        if(instance==null)return "Enable Accessibility first";
        AccessibilityNodeInfo root=instance.gameRoot();
        if(root==null)return "PVTK window unavailable";
        ArrayDeque<AccessibilityNodeInfo> queue=new ArrayDeque<>();
        queue.add(root);
        AccessibilityNodeInfo target=null;
        int count=0, visited=0;
        boolean truncated=false;
        try {
            while(!queue.isEmpty() && visited++<400){
                AccessibilityNodeInfo n=queue.remove();
                try{
                    if(matches(n,labels)){
                        count++;
                        if(target==null && n.isClickable())target=AccessibilityNodeInfo.obtain(n);
                    }
                    for(int i=0;i<n.getChildCount();i++){
                        if(queue.size()>=400){truncated=true;break;}
                        AccessibilityNodeInfo child=n.getChild(i);if(child!=null)queue.add(child);
                    }
                }finally{n.recycle();}
            }
            if(!queue.isEmpty() || truncated)return "UI too large to verify target";
            if(count!=1 || target==null)return count>1?"Ambiguous control; no tap":"Control not exposed; calibrate single tap";
            return target.performAction(AccessibilityNodeInfo.ACTION_CLICK)?"Click dispatched; confirm in game":"Click rejected";
        }finally{
            if(target!=null)target.recycle();
            while(!queue.isEmpty())queue.remove().recycle();
        }
    }
    static void tap(float x,float y,Consumer<String> result) {
        if(instance==null){result.accept("Enable Accessibility first");return;}
        GameUiService service=instance;
        AccessibilityNodeInfo root=service.gameRoot();
        if(root==null){result.accept("PVTK window unavailable; no tap");return;}
        android.graphics.Rect bounds=new android.graphics.Rect();
        root.getBoundsInScreen(bounds);root.recycle();
        if(!bounds.contains((int)x,(int)y)){result.accept("Point outside PVTK window");return;}
        Path path=new Path();path.moveTo(x,y);
        GestureDescription gesture=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,70)).build();
        boolean sent=service.dispatchGesture(gesture,new GestureResultCallback(){
            @Override public void onCompleted(GestureDescription g){result.accept("Tap delivered; confirm game response");}
            @Override public void onCancelled(GestureDescription g){result.accept("Tap cancelled");}
        },service.handler);
        if(!sent)result.accept("Gesture rejected");
    }
}
