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

    /** Tries all signs, and compares the number of ways with the answer and with the ways that the reel shows. */
    @Test
    void signs() {
        int ways = 0;
        for (int signs = 0; signs < 1 << 5; signs++) {
            int sum = 0;
            for (int i = 0; i < 5; i++) sum += (signs & 1 << i) == 0 ? -1 : 1;
            if (sum == 3) ways++;
        }
        Reel r = Reels.signs();
        assertEquals("There are " + ways + " ways, and the first place knew it.", r.last().caption());
        var shown = r.frames.stream().map(Reel.Frame::caption).filter(c -> c.startsWith("Way ")).map(c -> c.substring(7)).toList();
        assertEquals(ways, shown.size());
        assertEquals(ways, shown.stream().distinct().count());
        for (String way : shown) {
            int sum = 0;
            for (String number : way.substring(0, way.indexOf(" =")).replace("− ", "-").replace("−", "-").replace("+ ", "").split(" ")) sum += Integer.parseInt(number);
            assertEquals(3, sum, way);
        }
    }

    /** Tries every start health on every walk, room by room, without the formula. */
    @Test
    void dungeon() {
        int[][] room = {{-3, 3, -4, -4}, {3, -6, -3, 6}, {-5, -1, -5, 2}, {-4, 8, -2, -4}};
        int health = 1;
        while (!survives(room, 0, 0, health)) health++;
        assertEquals("So " + health + " is the smallest health to start with, and the first door knew it.", Reels.dungeon().last().caption());
        String told = String.join(" ", Reels.dungeon().frames.stream().map(Reel.Frame::caption).toList());
        assertTrue(told.contains("2 - 1 = 1. That was close!"), told);
        assertTrue(told.contains("1 - 1 = 0. No health is left."), told);
    }

    private static boolean survives(int[][] room, int r, int c, int health) {
        if (r == room.length || c == room[0].length) return false;
        int left = health + room[r][c];
        if (left < 1) return false;
        return r == room.length - 1 && c == room[0].length - 1 || survives(room, r + 1, c, left) || survives(room, r, c + 1, left);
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
        for (int level = -2; level <= 10; level++) {
            Reel r = level == -2 ? Reels.signs() : level == -1 ? Reels.dungeon() : level == 0 ? Reels.houseRobber() : Reels.of(level);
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
