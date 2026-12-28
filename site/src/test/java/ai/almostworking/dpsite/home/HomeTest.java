package ai.almostworking.dpsite.home;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HomeTest {
    private static int calls;

    private static int rob(int[] a, int i, Integer[] memo) {
        calls++;
        if (i < 0) return 0;
        if (memo != null && memo[i] != null) return memo[i];
        int best = Math.max(rob(a, i - 1, memo), rob(a, i - 2, memo) + a[i]);
        if (memo != null) memo[i] = best;
        return best;
    }

    @Test
    void callsMatchTheRealRecursion() {
        for (int n = 0; n <= 20; n++) {
            calls = 0;
            rob(new int[n], n - 1, null);
            assertEquals(calls, Calls.plain(n), n + " houses");
            calls = 0;
            rob(new int[n], n - 1, new Integer[n]);
            assertEquals(calls, Calls.withMemo(n), n + " houses with a memo");
        }
    }

    @Test
    void theStreetIsSolvedFromTheEnd() {
        java.util.Random random = new java.util.Random(1);
        for (int round = 0; round < 500; round++) {
            Street s = new Street(random.ints(1 + random.nextInt(8), 1, 10).toArray());
            assertEquals(rob(s.money, s.money.length - 1, null), s.best(0));
            int sum = 0;
            boolean[] plan = s.plan();
            for (int i = 0; i < plan.length; i++) {
                if (plan[i]) sum += s.money[i];
                assertTrue(i == 0 || !plan[i] || !plan[i - 1], "neighbours");
            }
            assertEquals(s.best(0), sum);
        }
    }

    @Test
    void theRouteCollectsWhatTheTableSays() {
        Mountain m = new Mountain(13, 7);
        for (int r = 0; r < m.size; r++) {
            for (int c = 0; c < m.size; c++) {
                int sum = 0;
                int[][] route = m.route(r, c);
                for (int k = 0; k < route.length; k++) {
                    sum += m.gold[route[k][0]][route[k][1]];
                    if (k > 0) assertEquals(1, route[k][0] - route[k - 1][0] + route[k][1] - route[k - 1][1]);
                }
                assertEquals(m.best[r][c], sum);
                assertTrue(m.explain(r, c).contains("" + m.best[r][c]));
            }
        }
        assertEquals(search(m, 12, 12, new int[13][13]), m.best[12][12]);
    }

    private static int search(Mountain m, int r, int c, int[][] seen) {
        if (r < 0 || c < 0) return -1000;
        if (r + c == 0) return m.gold[0][0];
        if (seen[r][c] != 0) return seen[r][c];
        return seen[r][c] = m.gold[r][c] + Math.max(search(m, r - 1, c, seen), search(m, r, c - 1, seen));
    }
}
