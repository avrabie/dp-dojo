import java.util.Arrays;
import java.util.List;

/** Level 4. State: the budget. Each item may be used ANY number of times. */
class Level04UnboundedKnapsack {

    /** Coin Change: fewest coins that make the amount, or -1. */
    static int coinChange(int[] coins, int amount) {
        int unreachable = amount + 1;                 // larger than any real answer
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, unreachable);
        dp[0] = 0;
        for (int coin : coins)
            for (int s = coin; s <= amount; s++)      // going UP: this coin may be reused
                dp[s] = Math.min(dp[s], dp[s - coin] + 1);
        return dp[amount] == unreachable ? -1 : dp[amount];
    }

    /** Top-down: fewest(s) = fewest coins that make s. */
    static int coinChangeMemo(int[] coins, int amount) {
        int best = fewest(coins, amount, new Integer[amount + 1]);
        return best == IMPOSSIBLE ? -1 : best;
    }
    private static final int IMPOSSIBLE = Integer.MAX_VALUE;
    private static int fewest(int[] coins, int s, Integer[] memo) {
        if (s == 0) return 0;
        if (memo[s] != null) return memo[s];
        int best = IMPOSSIBLE;
        for (int coin : coins) {
            if (coin > s) continue;
            int rest = fewest(coins, s - coin, memo);              // every coin is still available
            if (rest != IMPOSSIBLE) best = Math.min(best, rest + 1);
        }
        return memo[s] = best;
    }

    // ---- Variants ----

    /** Coin Change II: count COMBINATIONS. Coins outside, so 1+2 and 2+1 are the same. */
    static int change(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;
        for (int coin : coins)
            for (int s = coin; s <= amount; s++) dp[s] += dp[s - coin];
        return dp[amount];
    }

    /** Combination Sum IV: count ORDERINGS. Amount outside, so 1+2 and 2+1 are different. */
    static int combinationSum4(int[] a, int target) {
        int[] dp = new int[target + 1];
        dp[0] = 1;
        for (int s = 1; s <= target; s++)
            for (int x : a)
                if (s >= x) dp[s] += dp[s - x];
        return dp[target];
    }

    /** Perfect Squares: Coin Change where the coins are 1, 4, 9, 16... */
    static int numSquares(int n) {
        int[] dp = new int[n + 1];
        Arrays.fill(dp, n + 1);
        dp[0] = 0;
        for (int r = 1; r * r <= n; r++)
            for (int s = r * r; s <= n; s++) dp[s] = Math.min(dp[s], dp[s - r * r] + 1);
        return dp[n];
    }

    /** Word Break: the words are the coins, the string length is the amount. Order matters, so length outside. */
    static boolean wordBreak(String s, List<String> words) {
        boolean[] dp = new boolean[s.length() + 1];
        dp[0] = true;
        for (int end = 1; end <= s.length(); end++)
            for (String w : words)
                if (end >= w.length() && dp[end - w.length()] && s.startsWith(w, end - w.length())) {
                    dp[end] = true;
                    break;
                }
        return dp[s.length()];
    }
}
