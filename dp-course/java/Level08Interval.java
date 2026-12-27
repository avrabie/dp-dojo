/** Level 8. State: a range [i, j]. Pick a split point k INSIDE it. Fill by growing length. */
class Level08Interval {

    /** Burst Balloons. dp[i][j] = most coins from bursting everything strictly between i and j. */
    static int maxCoins(int[] nums) {
        int n = nums.length;
        int[] a = new int[n + 2];
        a[0] = a[n + 1] = 1;                                 // the two virtual balloons
        System.arraycopy(nums, 0, a, 1, n);
        int[][] dp = new int[n + 2][n + 2];
        for (int len = 2; len <= n + 1; len++) {             // short ranges first
            for (int i = 0; i + len <= n + 1; i++) {
                int j = i + len;
                for (int k = i + 1; k < j; k++)              // k = the LAST balloon burst in here
                    dp[i][j] = Math.max(dp[i][j], dp[i][k] + a[i] * a[k] * a[j] + dp[k][j]);
            }
        }
        return dp[0][n + 1];
    }

    /** Top-down: coins(i, j) = most coins from bursting everything strictly between i and j. */
    static int maxCoinsMemo(int[] nums) {
        int n = nums.length;
        int[] a = new int[n + 2];
        a[0] = a[n + 1] = 1;
        System.arraycopy(nums, 0, a, 1, n);
        return coins(a, 0, n + 1, new Integer[n + 2][n + 2]);
    }
    private static int coins(int[] a, int i, int j, Integer[][] memo) {
        if (i + 1 == j) return 0;                                  // nothing between them
        if (memo[i][j] != null) return memo[i][j];
        int best = 0;
        for (int k = i + 1; k < j; k++)                            // k = the LAST balloon burst in here
            best = Math.max(best, coins(a, i, k, memo) + a[i] * a[k] * a[j] + coins(a, k, j, memo));
        return memo[i][j] = best;
    }

    // ---- Variants ----

    /** Longest Palindromic Subsequence: no split, just look at the two ends. */
    static int longestPalindromeSubseq(String s) {
        int n = s.length();
        int[][] dp = new int[n][n];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][i] = 1;
            for (int j = i + 1; j < n; j++)
                dp[i][j] = s.charAt(i) == s.charAt(j)
                        ? dp[i + 1][j - 1] + 2
                        : Math.max(dp[i + 1][j], dp[i][j - 1]);
        }
        return dp[0][n - 1];
    }

    /** Matrix Chain Multiplication: matrix i is d[i] x d[i+1]. k = the last multiplication. */
    static int matrixChain(int[] d) {
        int n = d.length;
        int[][] dp = new int[n][n];
        for (int len = 2; len < n; len++)
            for (int i = 0; i + len < n; i++) {
                int j = i + len;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i + 1; k < j; k++)
                    dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k][j] + d[i] * d[k] * d[j]);
            }
        return dp[0][n - 1];
    }

    /** Minimum Cost to Cut a Stick: add both ends to the sorted cuts; the cost is the length of the range. */
    static int minCostToCut(int n, int[] cuts) {
        int m = cuts.length;
        int[] c = new int[m + 2];
        System.arraycopy(cuts, 0, c, 0, m);
        c[m + 1] = n;
        java.util.Arrays.sort(c);
        int[][] dp = new int[m + 2][m + 2];
        for (int len = 2; len <= m + 1; len++)
            for (int i = 0; i + len <= m + 1; i++) {
                int j = i + len;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i + 1; k < j; k++)
                    dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k][j] + c[j] - c[i]);
            }
        return dp[0][m + 1];
    }

    /** Stone Game (score difference): two players, so subtract the opponent's best. */
    static int stoneGameDifference(int[] p) {
        int n = p.length;
        int[][] dp = new int[n][n];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][i] = p[i];
            for (int j = i + 1; j < n; j++)
                dp[i][j] = Math.max(p[i] - dp[i + 1][j], p[j] - dp[i][j - 1]);
        }
        return dp[0][n - 1];
    }
}
