package id.salfanet.pvtk;

import java.util.EnumSet;
import java.util.Set;

/**
 * Real-game adapter that can only use what the user can see and tap through Android Accessibility.
 * PVTK appears to draw on a canvas (J2ME port), so no telemetry is exposed: every reading is
 * UNAVAILABLE and every game action is UNSUPPORTED until a verified visual-recognition or
 * permitted test-client source exists. This is deliberate: nothing here may fabricate data.
 */
public final class AccessibilityGameAdapter implements GameAdapter {
    private final java.util.function.BooleanSupplier uiReady;
    public AccessibilityGameAdapter(java.util.function.BooleanSupplier uiReady) { this.uiReady = uiReady; }
    private static final String NO_SOURCE = "No verified data source (canvas UI exposes no nodes)";
    @Override public String id() { return "accessibility-ui"; }
    @Override public boolean isSimulation() { return false; }
    @Override public Set<Capability> capabilities() {
        return uiReady.getAsBoolean() ? EnumSet.of(Capability.UI_TAP_CALIBRATED) : EnumSet.noneOf(Capability.class);
    }
    @Override public Reading<Boolean> heartbeat() { return Reading.unavailable("No heartbeat source"); }
    @Override public Reading<Integer> hp() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Integer> maxHp() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Integer> mp() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Integer> maxMp() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Long> exp() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Long> copper() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Integer> bagUsed() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Integer> bagCapacity() { return Reading.unavailable(NO_SOURCE); }
    @Override public Reading<Boolean> inBattle() { return Reading.unavailable(NO_SOURCE); }
    @Override public GameAction.Result execute(GameAction.Type type) {
        return GameAction.Result.unsupported(type + ": cannot verify result without a state source");
    }
    @Override public void cancel() { }
}
