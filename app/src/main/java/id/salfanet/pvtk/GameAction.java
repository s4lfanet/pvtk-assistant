package id.salfanet.pvtk;

/** Actions an engine may request from an adapter, and the honest result of each. */
public final class GameAction {
    public enum Type { ACCEPT_QUEST, SUBMIT_QUEST, NAVIGATE_TO_QUEST, TOGGLE_AUTO_BATTLE }

    /** Only VERIFIED counts as success. DELIVERED means a gesture/click left us, nothing more. */
    public enum Outcome { VERIFIED, DELIVERED_UNVERIFIED, REJECTED, UNSUPPORTED, TIMEOUT }

    public static final class Result {
        public final Outcome outcome; public final String reason;
        public Result(Outcome outcome, String reason) { this.outcome = outcome; this.reason = reason; }
        public boolean success() { return outcome == Outcome.VERIFIED; }
        public static Result unsupported(String why) { return new Result(Outcome.UNSUPPORTED, why); }
    }
}
