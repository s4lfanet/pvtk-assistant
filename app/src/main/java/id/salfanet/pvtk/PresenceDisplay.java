package id.salfanet.pvtk;

/** Display hysteresis only. Never used to authorize a UI action. */
public final class PresenceDisplay {
    private String confirmed = "CHECKING", candidate = "";
    private long candidateSince;
    public String update(String raw, long now) {
        if ("DETECTED / FOREGROUND".equals(raw) || "SCREEN OFF".equals(raw)
                || "NOT INSTALLED".equals(raw) || "USAGE ACCESS REQUIRED".equals(raw)) {
            confirmed = raw; candidate = ""; return confirmed;
        }
        if (raw.equals(confirmed)) { candidate = ""; return confirmed; }
        if (!raw.equals(candidate)) { candidate = raw; candidateSince = now; }
        if (now - candidateSince >= 6000L) { confirmed = raw; candidate = ""; return confirmed; }
        return confirmed.equals("DETECTED / FOREGROUND")
            ? "RECHECKING (last seen active)" : "CHECKING: " + raw;
    }
}
