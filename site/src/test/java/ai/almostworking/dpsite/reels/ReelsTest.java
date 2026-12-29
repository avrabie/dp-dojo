package ai.almostworking.dpsite.reels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The last caption of a reel holds the answer. The expected answers come from a brute-force search in dp-course/java or by hand. */
class ReelsTest {
    @Test
    void answers() {
        assertEnd(1, "The sum of all numbers is 22.");
        assertEquals("The best plan robs 2, 9 and 5. Together that is 16.", Reels.houseRobber().last().caption());
        assertEnd(3, "Take the items of 3 kg and 4 kg. Their value is 10.");
        assertEnd(4, "Pay 8 with 4 and 4. Taking the largest coin first would need more.");
        assertEnd(6, "They share ONE, which is 3 letters long.");
        assertEnd(8, "In the order 1, 5, 3 and 8 you get 167 coins.");
    }

    @Test
    void grid() {
        int[][] cost = {{1, 3, 1, 5, 2}, {2, 1, 4, 1, 3}, {5, 2, 1, 6, 1}, {1, 4, 2, 1, 2}};
        assertEnd(2, "The cheapest walk costs " + walk(cost, 0, 0) + ".");
    }

    private static int walk(int[][] cost, int r, int c) {
        if (r == cost.length || c == cost[0].length) return 1000;
        if (r == cost.length - 1 && c == cost[0].length - 1) return cost[r][c];
        return cost[r][c] + Math.min(walk(cost, r + 1, c), walk(cost, r, c + 1));
    }

    @Test
    void increasing() {
        int[] a = {3, 1, 4, 2, 6, 5, 8};
        int longest = 0;
        for (int set = 0; set < 1 << a.length; set++) {
            int last = 0;
            boolean grows = true;
            for (int k = 0; k < a.length; k++) {
                if ((set & 1 << k) == 0) continue;
                grows &= a[k] > last;
                last = a[k];
            }
            if (grows) longest = Math.max(longest, Integer.bitCount(set));
        }
        int commas = Reels.of(5).last().caption().split(", | and ").length;
        assertEquals(longest, commas);
    }

    @Test
    void stocks() {
        int[] price = {2, 5, 1, 3, 8, 4};
        String caption = Reels.of(7).last().caption();
        assertTrue(caption.endsWith("You earn " + trade(price, 0, false) + "."), caption);
    }

    private static int trade(int[] p, int day, boolean own) {
        if (day >= p.length) return 0;
        int wait = trade(p, day + 1, own);
        return Math.max(wait, own ? p[day] + trade(p, day + 2, false) : trade(p, day + 1, true) - p[day]);
    }

    @Test
    void tree() {
        int[] value = {4, 9, 3, 2, 5, 6, 7};
        int best = 0;
        for (int set = 0; set < 1 << value.length; set++) {
            int sum = 0;
            for (int k = 0; k < value.length; k++) {
                if ((set & 1 << k) == 0) continue;
                sum += k > 0 && (set & 1 << (k - 1) / 2) != 0 ? -1000 : value[k];
            }
            best = Math.max(best, sum);
        }
        String caption = Reels.of(9).last().caption();
        assertTrue(caption.endsWith("Together that is " + best + "."), caption);
    }

    @Test
    void cities() {
        int[][] at = {{60, 200}, {130, 40}, {300, 70}, {390, 180}, {225, 235}};
        long best = Math.round(tour(at, 1, 0));
        assertEnd(10, "The shortest round trip is " + best + " long. All switches on is the number 31.");
    }

    private static double tour(int[][] at, int mask, int last) {
        if (mask == (1 << at.length) - 1) return Math.hypot(at[last][0] - at[0][0], at[last][1] - at[0][1]);
        double best = 1e9;
        for (int k = 0; k < at.length; k++) {
            if ((mask & 1 << k) == 0) best = Math.min(best, Math.hypot(at[last][0] - at[k][0], at[last][1] - at[k][1]) + tour(at, mask | 1 << k, k));
        }
        return best;
    }

    @Test
    void everyFrameIsComplete() {
        for (int level = 0; level <= 10; level++) {
            Reel r = level == 0 ? Reels.houseRobber() : Reels.of(level);
            for (Reel.Frame f : r.frames) {
                assertEquals(r.shapes.size(), f.css().length);
                assertFalse(f.caption().isBlank());
                assertTrue(f.caption().length() <= 112, level + ": " + f.caption());
                assertFalse(String.join(" ", f.text()).contains("" + Integer.MIN_VALUE / 2));
            }
            for (Reel.Shape s : r.shapes) {
                assertTrue(s.x() >= 0 && s.x() + (s.kind() == Reel.Kind.BOX ? s.w() : 0) <= r.width, "level " + level + " " + s);
                assertTrue(s.y() >= 0 && s.y() + s.h() <= r.height, "level " + level + " " + s);
            }
        }
    }

    private static void assertEnd(int level, String caption) {
        assertEquals(caption, Reels.of(level).last().caption());
    }
}
