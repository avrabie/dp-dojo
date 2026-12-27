import java.util.Arrays;

/** Level 2. State: two coordinates (row, col). Reads the neighbour above and the neighbour on the left. */
class Level02Grid {

    /** Minimum Path Sum. dp[r][c] = cheapest way to arrive at (r, c). */
    static int minPathSum(int[][] g) {
        int m = g.length, n = g[0].length;
        int[][] dp = new int[m][n];
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                if (r == 0 && c == 0) { dp[r][c] = g[r][c]; continue; }
                int up   = r > 0 ? dp[r - 1][c] : Integer.MAX_VALUE;
                int left = c > 0 ? dp[r][c - 1] : Integer.MAX_VALUE;
                dp[r][c] = Math.min(up, left) + g[r][c];
            }
        }
        return dp[m - 1][n - 1];
    }

    /** Top-down: plain recursion plus a memo. min(r, c) = cheapest way to arrive at (r, c). */
    static int minPathSumMemo(int[][] g) {
        return min(g, g.length - 1, g[0].length - 1, new Integer[g.length][g[0].length]);
    }
    private static int min(int[][] g, int r, int c, Integer[][] memo) {
        if (r < 0 || c < 0) return Integer.MAX_VALUE;              // outside the grid
        if (r == 0 && c == 0) return g[0][0];
        if (memo[r][c] != null) return memo[r][c];
        return memo[r][c] = g[r][c] + Math.min(min(g, r - 1, c, memo), min(g, r, c - 1, memo));
    }

    // ---- Variants ----

    /** Unique Paths, in one row: dp[c] is still "up", dp[c-1] is already "left". */
    static int uniquePaths(int m, int n) {
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        for (int r = 1; r < m; r++)
            for (int c = 1; c < n; c++) dp[c] += dp[c - 1];
        return dp[n - 1];
    }

    /** Unique Paths II: a blocked cell has zero ways. */
    static int uniquePathsWithObstacles(int[][] g) {
        int n = g[0].length;
        int[] dp = new int[n];
        dp[0] = 1;
        for (int[] row : g)
            for (int c = 0; c < n; c++) {
                if (row[c] == 1) dp[c] = 0;
                else if (c > 0) dp[c] += dp[c - 1];
            }
        return dp[n - 1];
    }

    /** Maximal Square: also read the diagonal. dp = side of the largest square whose bottom-right corner is here. */
    static int maximalSquare(char[][] g) {
        int m = g.length, n = g[0].length, side = 0;
        int[][] dp = new int[m + 1][n + 1];
        for (int r = 1; r <= m; r++)
            for (int c = 1; c <= n; c++)
                if (g[r - 1][c - 1] == '1') {
                    dp[r][c] = 1 + Math.min(dp[r - 1][c - 1], Math.min(dp[r - 1][c], dp[r][c - 1]));
                    side = Math.max(side, dp[r][c]);
                }
        return side * side;
    }

    /** Dungeon Game: what you need depends on the FUTURE, so fill from the end. dp = health needed on entry. */
    static int calculateMinimumHP(int[][] g) {
        int m = g.length, n = g[0].length;
        int[][] dp = new int[m + 1][n + 1];
        for (int[] row : dp) Arrays.fill(row, Integer.MAX_VALUE);
        dp[m][n - 1] = dp[m - 1][n] = 1;
        for (int r = m - 1; r >= 0; r--)
            for (int c = n - 1; c >= 0; c--)
                dp[r][c] = Math.max(1, Math.min(dp[r + 1][c], dp[r][c + 1]) - g[r][c]);
        return dp[0][0];
    }
}
