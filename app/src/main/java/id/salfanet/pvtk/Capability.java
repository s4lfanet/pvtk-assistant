package id.salfanet.pvtk;

/** Things an adapter can truthfully do. An adapter lists only what it has verified. */
public enum Capability {
    HEARTBEAT, CHARACTER_VITALS, CHARACTER_PROGRESS, INVENTORY, CURRENT_MAP,
    QUEST_READ, QUEST_ACCEPT, QUEST_SUBMIT, NAVIGATE, BATTLE_STATE, BATTLE_AUTO_TOGGLE,
    UI_TAP_EXACT, UI_TAP_CALIBRATED
}
