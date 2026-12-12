package id.salfanet.pvtk;

import java.util.EnumSet;
import java.util.Set;

/** Lab-only adapter over {@link MockGame}. Always reports isSimulation()=true. */
public final class MockGameAdapter implements GameAdapter {
    private final MockGame game;
    private Engine.Quest quest;
    public MockGameAdapter(MockGame game) { this.game = game; }
    public MockGame game() { return game; }
    @Override public String id() { return "mock-lab"; }
    @Override public boolean isSimulation() { return true; }
    @Override public Set<Capability> capabilities() {
        return EnumSet.of(Capability.HEARTBEAT, Capability.CHARACTER_VITALS, Capability.CHARACTER_PROGRESS,
            Capability.INVENTORY, Capability.QUEST_ACCEPT, Capability.QUEST_SUBMIT, Capability.NAVIGATE, Capability.BATTLE_STATE);
    }
    @Override public Reading<Boolean> heartbeat() { return Reading.of(game.online); }
    @Override public Reading<Integer> hp() { return Reading.of(game.hp()); }
    @Override public Reading<Integer> maxHp() { return Reading.of(1547); }
    @Override public Reading<Integer> mp() { return Reading.of(game.mp()); }
    @Override public Reading<Integer> maxMp() { return Reading.of(1375); }
    @Override public Reading<Long> exp() { return Reading.of(game.exp()); }
    @Override public Reading<Long> copper() { return Reading.of(game.copper()); }
    @Override public Reading<Integer> bagUsed() { return Reading.of(game.bag()); }
    @Override public Reading<Integer> bagCapacity() { return Reading.of(game.capacity()); }
    @Override public Reading<Boolean> inBattle() { return Reading.of(false); }
    public void setQuest(Engine.Quest q) { quest = q; }
    @Override public GameAction.Result execute(GameAction.Type type) {
        boolean ok;
        switch (type) {
            case ACCEPT_QUEST: ok = quest != null && game.accept(quest); break;
            case NAVIGATE_TO_QUEST: ok = game.navigate(); break;
            case SUBMIT_QUEST: ok = game.submit(); break;
            default: return GameAction.Result.unsupported(type + " not simulated");
        }
        return new GameAction.Result(ok ? GameAction.Outcome.VERIFIED : GameAction.Outcome.REJECTED, ok ? "simulated" : "simulation refused");
    }
    @Override public void cancel() { game.cancel(); }
}
