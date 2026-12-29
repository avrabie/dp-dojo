import java.util.Arrays;

/** Level 1. State: one index. Each answer reads a FIXED number of earlier answers. */
class Level01FixedLookback {

    // ---- Sum of an array: one step, no choice, and nothing is asked twice. ----

    /** The sum of the numbers from i to the end. */
    static int sum(int[] a, int i) {
        if (i == a.length) return 0;
        return a[i] + sum(a, i + 1);
    }

    // ---- House Robber, four ways. This is the path you walk for every DP. ----

    /** Step 1: plain recursion. best(i) = most money from houses 0..i. Exponential. */
    static int robRecursive(int[] a, int i) {
        if (i < 0) return 0;
        return Math.max(robRecursive(a, i - 1), robRecursive(a, i - 2) + a[i]);
    }

    /** Step 2: same recursion, but remember each answer. O(n). */
    static int robMemo(int[] a) {
        int[] memo = new int[a.length];
        Arrays.fill(memo, -1);
        return robMemo(a, a.length - 1, memo);
    }
    private static int robMemo(int[] a, int i, int[] memo) {
        if (i < 0) return 0;
        if (memo[i] != -1) return memo[i];
        return memo[i] = Math.max(robMemo(a, i - 1, memo), robMemo(a, i - 2, memo) + a[i]);
    }

    /** Step 3: fill the table from small to large. dp[i] = best using the first i houses. */
    static int robTable(int[] a) {
        int n = a.length;
        int[] dp = new int[n + 1];
        if (n > 0) dp[1] = a[0];
        for (int i = 2; i <= n; i++) dp[i] = Math.max(dp[i - 1], dp[i - 2] + a[i - 1]);
        return dp[n];
    }

    /** Step 4: only two cells are ever read, so keep only two. O(1) memory. */
    static int rob(int[] a) {
        int prev2 = 0, prev1 = 0;
        for (int x : a) {
            int cur = Math.max(prev1, prev2 + x);
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    // ---- Variants ----

    /** Climbing Stairs: count instead of maximise, so max becomes +. */
    static int climbStairs(int n) {
        int prev2 = 1, prev1 = 1;
        for (int i = 2; i <= n; i++) {
            int cur = prev1 + prev2;
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    /** Min Cost Climbing Stairs: minimise, and the goal is one step past the end. */
    static int minCostClimbingStairs(int[] cost) {
        int prev2 = 0, prev1 = 0;
        for (int i = 2; i <= cost.length; i++) {
            int cur = Math.min(prev1 + cost[i - 1], prev2 + cost[i - 2]);
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    /** House Robber II: houses in a circle. Solve twice, leaving out one end each time. */
    static int robCircle(int[] a) {
        if (a.length == 1) return a[0];
        return Math.max(rob(Arrays.copyOfRange(a, 0, a.length - 1)),
                        rob(Arrays.copyOfRange(a, 1, a.length)));
    }

    /** Decode Ways: Climbing Stairs where each step is only allowed under a condition. */
    static int numDecodings(String s) {
        int prev2 = 1, prev1 = s.charAt(0) == '0' ? 0 : 1;
        for (int i = 2; i <= s.length(); i++) {
            int cur = 0;
            if (s.charAt(i - 1) != '0') cur += prev1;
            int two = Integer.parseInt(s.substring(i - 2, i));
            if (two >= 10 && two <= 26) cur += prev2;
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    /** Maximum Subarray (Kadane): dp[i] = best run ENDING at i; the answer is the best over all i. */
    static int maxSubArray(int[] a) {
        int endingHere = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            endingHere = Math.max(a[i], endingHere + a[i]);
            best = Math.max(best, endingHere);
        }
        return best;
    }
}
