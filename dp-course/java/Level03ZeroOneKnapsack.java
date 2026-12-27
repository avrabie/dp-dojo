/** Level 3. State: (items considered, budget left). Each item is used at most ONCE. */
class Level03ZeroOneKnapsack {

    /** dp[i][w] = best value using the first i items with capacity w. */
    static int knapsackTable(int[] weight, int[] value, int capacity) {
        int n = weight.length;
        int[][] dp = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w];                                  // skip item i
                if (w >= weight[i - 1])                                   // take item i
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - weight[i - 1]] + value[i - 1]);
            }
        }
        return dp[n][capacity];
    }

    /** One row. Going DOWN keeps dp[w - weight] at its old value, from before this item. */
    static int knapsack(int[] weight, int[] value, int capacity) {
        int[] dp = new int[capacity + 1];
        for (int i = 0; i < weight.length; i++)
            for (int w = capacity; w >= weight[i]; w--)
                dp[w] = Math.max(dp[w], dp[w - weight[i]] + value[i]);
        return dp[capacity];
    }

    /** Top-down: best(i, w) = best value using the first i items with capacity w. */
    static int knapsackMemo(int[] weight, int[] value, int capacity) {
        return best(weight, value, weight.length, capacity, new Integer[weight.length + 1][capacity + 1]);
    }
    private static int best(int[] weight, int[] value, int i, int w, Integer[][] memo) {
        if (i == 0) return 0;                                      // no items left
        if (memo[i][w] != null) return memo[i][w];
        int result = best(weight, value, i - 1, w, memo);          // skip item i
        if (w >= weight[i - 1])                                    // take item i, move on to i - 1
            result = Math.max(result, best(weight, value, i - 1, w - weight[i - 1], memo) + value[i - 1]);
        return memo[i][w] = result;
    }

    // ---- Variants ----

    /** Partition Equal Subset Sum: "can I hit exactly half?" max becomes OR. */
    static boolean canPartition(int[] a) {
        int sum = 0;
        for (int x : a) sum += x;
        if (sum % 2 != 0) return false;
        boolean[] dp = new boolean[sum / 2 + 1];
        dp[0] = true;
        for (int x : a)
            for (int s = sum / 2; s >= x; s--) dp[s] |= dp[s - x];
        return dp[sum / 2];
    }

    /** Target Sum: plus-set P and minus-set N. P - N = target and P + N = sum, so P = (sum + target) / 2. Count subsets. */
    static int findTargetSumWays(int[] a, int target) {
        int sum = 0;
        for (int x : a) sum += x;
        if (Math.abs(target) > sum || (sum + target) % 2 != 0) return 0;
        int goal = (sum + target) / 2;
        int[] dp = new int[goal + 1];
        dp[0] = 1;
        for (int x : a)
            for (int s = goal; s >= x; s--) dp[s] += dp[s - x];
        return dp[goal];
    }

    /** Last Stone Weight II: split into two piles as evenly as possible. */
    static int lastStoneWeightII(int[] a) {
        int sum = 0;
        for (int x : a) sum += x;
        int half = sum / 2;
        int[] dp = new int[half + 1];
        for (int x : a)
            for (int s = half; s >= x; s--) dp[s] = Math.max(dp[s], dp[s - x] + x);
        return sum - 2 * dp[half];
    }

    /** Ones and Zeroes: two budgets, so two capacity dimensions, both going down. */
    static int findMaxForm(String[] strs, int m, int n) {
        int[][] dp = new int[m + 1][n + 1];
        for (String s : strs) {
            int ones = (int) s.chars().filter(ch -> ch == '1').count(), zeros = s.length() - ones;
            for (int i = m; i >= zeros; i--)
                for (int j = n; j >= ones; j--)
                    dp[i][j] = Math.max(dp[i][j], dp[i - zeros][j - ones] + 1);
        }
        return dp[m][n];
    }
}
