package id.salfanet.pvtk;

import java.util.Set;

/** Boundary between the automation engine and any way of talking to a game (or a simulator). */
public interface GameAdapter {
    String id();
    /** True for simulators. The UI must label simulated data as such and never show it in Game mode. */
    boolean isSimulation();
    Set<Capability> capabilities();
    /** Heartbeat from a permitted source, or unavailable when the adapter has none. */
    Reading<Boolean> heartbeat();
    Reading<Integer> hp();
    Reading<Integer> maxHp();
    Reading<Integer> mp();
    Reading<Integer> maxMp();
    Reading<Long> exp();
    Reading<Long> copper();
    Reading<Integer> bagUsed();
    Reading<Integer> bagCapacity();
    Reading<Boolean> inBattle();
    /** Execute and verify one action. Must not report VERIFIED without observing the result. */
    GameAction.Result execute(GameAction.Type type);
    void cancel();
}
