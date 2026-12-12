import id.salfanet.pvtk.*;

public class RegionMatcherTest {
    static void check(boolean ok, String s) { if (!ok) throw new AssertionError(s); System.out.println("PASS: " + s); }
    static int[] fill(int w, int h, int c) { int[] a = new int[w * h]; java.util.Arrays.fill(a, c); return a; }

    public static void main(String[] x) {
        int[] a = RegionMatcher.downsample(fill(48, 48, 0xFF204060), 48, 48, 8, 8);
        check(a != null && a.length == 64, "downsample size");
        check(RegionMatcher.difference(a, a) == 0, "identical regions differ by 0");
        check(!RegionMatcher.changed(a, a, 0.04), "same region is not a change");
        int[] px = fill(48, 48, 0xFF204060);
        for (int y = 10; y < 38; y++) for (int i = 10; i < 38; i++) px[y * 48 + i] = 0xFFE0E040;
        int[] b = RegionMatcher.downsample(px, 48, 48, 8, 8);
        check(RegionMatcher.changed(a, b, 0.04), "icon change detected");
        int[] px2 = fill(48, 48, 0xFF204060); px2[0] = 0xFF214060;
        check(!RegionMatcher.changed(a, RegionMatcher.downsample(px2, 48, 48, 8, 8), 0.04), "1-level noise ignored");
        check(RegionMatcher.difference(a, null) < 0 && !RegionMatcher.changed(null, b, 0.04), "missing screenshot is never a change");
        check(RegionMatcher.downsample(new int[4], 2, 2, 8, 8) == null, "region too small -> null");
        check(RegionMatcher.difference(new int[4], new int[8]) < 0, "size mismatch not comparable");
    }
}
