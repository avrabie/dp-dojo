import java.util.Arrays;

/** Level 10. State: a SET of used items, stored in the bits of an int. Only for n up to about 20. */
class Level10Bitmask {

    /** Travelling Salesman. dp[mask][last] = cheapest route from city 0 that visits exactly mask and ends at last. */
    static int tsp(int[][] d) {
        int n = d.length, full = (1 << n) - 1, inf = Integer.MAX_VALUE / 2;
        int[][] dp = new int[1 << n][n];
        for (int[] row : dp) Arrays.fill(row, inf);
        dp[1][0] = 0;                                              // only city 0 visited
        for (int mask = 1; mask <= full; mask++) {
            for (int last = 0; last < n; last++) {
                if (dp[mask][last] == inf) continue;
                for (int next = 0; next < n; next++) {
                    if ((mask & (1 << next)) != 0) continue;       // already visited
                    int bigger = mask | (1 << next);
                    dp[bigger][next] = Math.min(dp[bigger][next], dp[mask][last] + d[last][next]);
                }
            }
        }
        int best = inf;
        for (int last = 0; last < n; last++) best = Math.min(best, dp[full][last] + d[last][0]);
        return best;
    }

    /** Top-down: finish(mask, last) = cheapest way to visit the remaining cities and return to city 0. */
    static int tspMemo(int[][] d) {
        return finish(d, 1, 0, new Integer[1 << d.length][d.length]);
    }
    private static int finish(int[][] d, int mask, int last, Integer[][] memo) {
        int n = d.length;
        if (mask == (1 << n) - 1) return d[last][0];               // all visited, go home
        if (memo[mask][last] != null) return memo[mask][last];
        int best = Integer.MAX_VALUE;
        for (int next = 0; next < n; next++)
            if ((mask & (1 << next)) == 0)                         // not visited yet
                best = Math.min(best, d[last][next] + finish(d, mask | (1 << next), next, memo));
        return memo[mask][last] = best;
    }

    // ---- Variants ----

    /** Assignment: worker number = how many bits are set, so "last" is not needed. */
    static int minAssignmentCost(int[][] cost) {
        int n = cost.length;
        int[] dp = new int[1 << n];
        Arrays.fill(dp, Integer.MAX_VALUE / 2);
        dp[0] = 0;
        for (int mask = 0; mask < (1 << n) - 1; mask++) {
            int worker = Integer.bitCount(mask);
            for (int job = 0; job < n; job++)
                if ((mask & (1 << job)) == 0)
                    dp[mask | (1 << job)] = Math.min(dp[mask | (1 << job)], dp[mask] + cost[worker][job]);
        }
        return dp[(1 << n) - 1];
    }

    /** Partition to K Equal Sum Subsets: dp[mask] = how full the current bucket is, or -1 if unreachable. */
    static boolean canPartitionKSubsets(int[] a, int k) {
        int sum = 0;
        for (int x : a) sum += x;
        if (sum % k != 0) return false;
        int bucket = sum / k, n = a.length;
        int[] dp = new int[1 << n];
        Arrays.fill(dp, -1);
        dp[0] = 0;
        for (int mask = 0; mask < 1 << n; mask++) {
            if (dp[mask] == -1) continue;
            for (int i = 0; i < n; i++)
                if ((mask & (1 << i)) == 0 && dp[mask] + a[i] <= bucket)
                    dp[mask | (1 << i)] = (dp[mask] + a[i]) % bucket;
        }
        return dp[(1 << n) - 1] == 0;
    }

    /** Shortest Path Visiting All Nodes: edges cost 1, nodes may repeat, so use BFS over (mask, node). */
    static int shortestPathLength(int[][] graph) {
        int n = graph.length, full = (1 << n) - 1;
        if (n == 1) return 0;
        boolean[][] seen = new boolean[1 << n][n];
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
        for (int i = 0; i < n; i++) { queue.add(new int[] {1 << i, i, 0}); seen[1 << i][i] = true; }
        while (!queue.isEmpty()) {
            int[] s = queue.poll();
            for (int v : graph[s[1]]) {
                int mask = s[0] | (1 << v);
                if (mask == full) return s[2] + 1;
                if (!seen[mask][v]) { seen[mask][v] = true; queue.add(new int[] {mask, v, s[2] + 1}); }
            }
        }
        return -1;
    }

    /** Can I Win: a game on a set. The running total follows from the mask, so it is not part of the state. */
    static boolean canIWin(int max, int target) {
        if (target <= 0) return true;
        if (max * (max + 1) / 2 < target) return false;
        return wins(max, target, 0, new Boolean[1 << max]);
    }
    private static boolean wins(int max, int left, int used, Boolean[] memo) {
        if (memo[used] != null) return memo[used];
        for (int i = 1; i <= max; i++) {
            int bit = 1 << (i - 1);
            if ((used & bit) == 0 && (i >= left || !wins(max, left - i, used | bit, memo)))
                return memo[used] = true;
        }
        return memo[used] = false;
    }
}
