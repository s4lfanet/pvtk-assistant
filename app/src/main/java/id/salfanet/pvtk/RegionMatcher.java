package id.salfanet.pvtk;

/**
 * Cheap pixel-region comparison used to check whether the screen reacted to a tap.
 * A change is evidence that something happened at that spot, not proof that the intended
 * game action succeeded; callers must word results accordingly.
 */
public final class RegionMatcher {
    private RegionMatcher() {}

    /** Average a w*h ARGB region down to gx*gy cells (row-major). Returns null if the input is unusable. */
    public static int[] downsample(int[] px, int w, int h, int gx, int gy) {
        if (px == null || w < gx || h < gy || px.length < w * h || gx < 1 || gy < 1) return null;
        int[] out = new int[gx * gy];
        for (int cy = 0; cy < gy; cy++) {
            int y0 = cy * h / gy, y1 = Math.max(y0 + 1, (cy + 1) * h / gy);
            for (int cx = 0; cx < gx; cx++) {
                int x0 = cx * w / gx, x1 = Math.max(x0 + 1, (cx + 1) * w / gx);
                long r = 0, g = 0, b = 0; int n = 0;
                for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++) {
                    int p = px[y * w + x];
                    r += (p >> 16) & 255; g += (p >> 8) & 255; b += p & 255; n++;
                }
                out[cy * gx + cx] = 0xFF000000 | ((int) (r / n) << 16) | ((int) (g / n) << 8) | (int) (b / n);
            }
        }
        return out;
    }

    /** Mean absolute channel difference, 0..1. Negative if the regions are not comparable. */
    public static double difference(int[] a, int[] b) {
        if (a == null || b == null || a.length != b.length || a.length == 0) return -1;
        long sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += Math.abs(((a[i] >> 16) & 255) - ((b[i] >> 16) & 255))
                 + Math.abs(((a[i] >> 8) & 255) - ((b[i] >> 8) & 255))
                 + Math.abs((a[i] & 255) - (b[i] & 255));
        }
        return sum / (3.0 * 255.0 * a.length);
    }

    public static boolean changed(int[] before, int[] after, double threshold) {
        double d = difference(before, after);
        return d >= 0 && d >= threshold;
    }
}
