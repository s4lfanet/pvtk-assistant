import id.salfanet.pvtk.*;

public class BarReaderTest {
    static void check(boolean ok, String s) { if (!ok) throw new AssertionError(s); System.out.println("PASS: " + s); }
    static final int RED = 0xFFD02020, DARK = 0xFF202020, HI = 0xFFE86060;

    static int[] bar(int n, int filled, int fill, int empty) {
        int[] r = new int[n];
        for (int i = 0; i < n; i++) r[i] = i < filled ? fill : empty;
        return r;
    }

    public static void main(String[] a) {
        int[][] rows = { bar(100, 60, RED, DARK), bar(100, 60, RED, DARK), bar(100, 60, RED, DARK) };
        Reading<Integer> r = BarReader.percent(rows, RED, 60);
        check(r.available && r.value == 60, "60% bar reads 60");
        check(BarReader.percent(new int[][]{bar(100, 100, RED, DARK)}, RED, 60).value == 100, "full bar reads 100");
        check(BarReader.percent(new int[][]{bar(100, 5, RED, DARK)}, RED, 60).value == 5, "nearly empty bar reads 5");
        // glossy highlight row: another row matches where the middle row does not
        int[] mid = bar(100, 80, RED, DARK); for (int i = 10; i < 14; i++) mid[i] = HI;
        check(BarReader.percent(new int[][]{mid, bar(100, 80, RED, DARK)}, RED, 60).value == 80, "highlight gap tolerated");
        check(!BarReader.percent(new int[][]{bar(100, 0, RED, DARK)}, RED, 60).available, "empty/left end missing -> unavailable");
        check(!BarReader.percent(new int[][]{bar(100, 100, 0xFF808080, 0xFF808080)}, RED, 60).available, "covered by panel -> unavailable");
        check(!BarReader.percent(new int[][]{bar(10, 10, RED, DARK)}, RED, 60).available, "tiny region -> unavailable");
        check(!BarReader.percent(new int[][]{bar(100, 100, RED, RED)}, RED, 60).value.equals(0) , "solid colour reads");
        int[] amb = bar(100, 30, RED, DARK); for (int i = 70; i < 100; i++) amb[i] = RED;
        check(!BarReader.percent(new int[][]{amb}, RED, 60).available, "colour also in background -> unavailable");
        check(!BarReader.percent(null, RED, 60).available, "null rows -> unavailable");
        check(BarReader.percent(new int[][]{bar(100, 60, RED, DARK)}, RED, 60).display().equals("60"), "display of value");
        check(BarReader.percent(new int[][]{bar(100, 0, RED, DARK)}, RED, 60).display().equals("N/A"), "display of unavailable is N/A");
    }
}
