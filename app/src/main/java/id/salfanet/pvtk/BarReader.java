package id.salfanet.pvtk;

/**
 * Estimates how full a horizontal HUD bar is from screen pixels. Pure Java so it can be unit tested.
 * The fill colour is learned from the bar itself at calibration time (bar full), so no colour is hardcoded.
 * If the bar cannot be recognised (covered, different screen, wrong place) the result is UNAVAILABLE,
 * never a guess.
 */
public final class BarReader {
    private BarReader() {}
    private static final int MIN_WIDTH = 20, MAX_GAP = 4;

    private static boolean near(int a, int b, int tol) {
        return Math.abs(((a >> 16) & 255) - ((b >> 16) & 255)) <= tol
            && Math.abs(((a >> 8) & 255) - ((b >> 8) & 255)) <= tol
            && Math.abs((a & 255) - (b & 255)) <= tol;
    }

    /**
     * @param rows  a few adjacent pixel rows (ARGB) running left to right along the bar
     * @param ref   fill colour learned at calibration
     * @param tol   per-channel tolerance
     * @return filled percentage 0..100, or unavailable with the reason
     */
    public static Reading<Integer> percent(int[][] rows, int ref, int tol) {
        if (rows == null || rows.length == 0 || rows[0].length < MIN_WIDTH) return Reading.unavailable("Bar region too small");
        int n = rows[0].length;
        boolean[] hit = new boolean[n];
        for (int[] row : rows) {
            if (row.length != n) return Reading.unavailable("Bad bar sample");
            for (int i = 0; i < n; i++) if (near(row[i], ref, tol)) hit[i] = true;
        }
        int lead = 0;
        while (lead < Math.min(n, 4) && hit[lead]) lead++;
        if (lead < 3) return Reading.unavailable("Bar not recognised (covered or moved?)");
        int last = lead - 1, gap = 0;
        for (int i = lead; i < n; i++) {
            if (hit[i]) { last = i; gap = 0; } else if (++gap > MAX_GAP) break;
        }
        // Any matching pixels far beyond the first gap would mean the colour also appears in the background.
        int stray = 0;
        for (int i = last + MAX_GAP + 2; i < n; i++) if (hit[i]) stray++;
        if (stray > n / 10) return Reading.unavailable("Bar colour ambiguous with background");
        return Reading.of(Math.min(100, (last + 1) * 100 / n));
    }
}
