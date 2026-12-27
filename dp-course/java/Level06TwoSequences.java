/** Level 6. State: (prefix of a, prefix of b). Compare the two LAST characters. */
class Level06TwoSequences {

    /** Longest Common Subsequence. dp[i][j] = answer for the first i chars of a and first j chars of b. */
    static int longestCommonSubsequence(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];                  // row 0 and column 0: empty prefix, answer 0
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1] + 1;
                else dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
        return dp[m][n];
    }

    /** Top-down: lcs(i, j) = answer for the first i chars of a and the first j chars of b. */
    static int longestCommonSubsequenceMemo(String a, String b) {
        return lcs(a, b, a.length(), b.length(), new Integer[a.length() + 1][b.length() + 1]);
    }
    private static int lcs(String a, String b, int i, int j, Integer[][] memo) {
        if (i == 0 || j == 0) return 0;                            // one prefix is empty
        if (memo[i][j] != null) return memo[i][j];
        if (a.charAt(i - 1) == b.charAt(j - 1))
            return memo[i][j] = lcs(a, b, i - 1, j - 1, memo) + 1;
        return memo[i][j] = Math.max(lcs(a, b, i - 1, j, memo), lcs(a, b, i, j - 1, memo));
    }

    // ---- Variants ----

    /** Edit Distance: three moves on a mismatch, and an empty prefix now has a cost. */
    static int minDistance(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;           // delete everything
        for (int j = 0; j <= n; j++) dp[0][j] = j;           // insert everything
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1];
                else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],               // replace
                                    Math.min(dp[i - 1][j], dp[i][j - 1]));   // delete, insert
            }
        return dp[m][n];
    }

    /** Longest common SUBSTRING: a mismatch breaks the run, so reset to 0; the answer is the best cell anywhere. */
    static int longestCommonSubstring(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        int best = 0;
        for (int i = 1; i <= a.length(); i++)
            for (int j = 1; j <= b.length(); j++)
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                    best = Math.max(best, dp[i][j]);
                }
        return best;
    }

    /** Distinct Subsequences: in how many ways does t appear inside s? */
    static int numDistinct(String s, String t) {
        int m = s.length(), n = t.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = 1;           // the empty t appears once
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++) {
                dp[i][j] = dp[i - 1][j];                     // ignore this char of s
                if (s.charAt(i - 1) == t.charAt(j - 1)) dp[i][j] += dp[i - 1][j - 1];
            }
        return dp[m][n];
    }

    /** Regular Expression Matching with '.' and '*'. */
    static boolean isMatch(String s, String p) {
        int m = s.length(), n = p.length();
        boolean[][] dp = new boolean[m + 1][n + 1];
        dp[0][0] = true;
        for (int i = 0; i <= m; i++)
            for (int j = 1; j <= n; j++) {
                if (p.charAt(j - 1) == '*') {
                    dp[i][j] = dp[i][j - 2]                                  // use "x*" zero times
                            || (i > 0 && fits(s, i, p, j - 1) && dp[i - 1][j]); // or once more
                } else {
                    dp[i][j] = i > 0 && fits(s, i, p, j) && dp[i - 1][j - 1];
                }
            }
        return dp[m][n];
    }
    private static boolean fits(String s, int i, String p, int j) {
        return p.charAt(j - 1) == '.' || p.charAt(j - 1) == s.charAt(i - 1);
    }
}
