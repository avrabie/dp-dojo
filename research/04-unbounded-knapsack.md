# 4. Unbounded Knapsack (Coin Change)

[← back to master](../master-dp.md)

## Idea
Same as 0/1 Knapsack, but each item can be used **unlimited times**. Usually the state collapses to just the **remaining amount**: at each step, try every item and recurse on what's left.

## How to recognize it
- Coins / denominations / pieces that can be **reused**.
- "Minimum number of coins to make amount A", "how many ways to make A", "cut a rod for max profit".

## Example A — Coin Change (minimum coins)
> Coins `coins[]`, target `amount`. Fewest coins to make it (or -1)?

- **State:** `minCoins(a)` = fewest coins to make amount `a`.
- **Recurrence:** try each coin as the *last* coin used:
  `minCoins(a) = 1 + min over c in coins (c <= a) of minCoins(a - c)`
- **Base:** `minCoins(0) = 0`; `a < 0` → impossible (∞).

## Example B — Coin Change II (number of ways / combinations)
> How many **combinations** of coins make `amount`?

- **State:** `ways(i, a)` = ways to make `a` using coins `i..n-1`.
- **Recurrence:** use coin `i` again (**stay on `i`**) or move on to the next coin:
  `ways(i, a) = ways(i, a - coins[i]) + ways(i+1, a)`
- **Base:** `ways(_, 0) = 1`; `a < 0` or `i == n` → 0.

> ⚠️ Why the coin index here? Without it, `1+2` and `2+1` would be counted as two different ways (permutations). Fixing the coin order counts each **combination** once.

## 0/1 vs Unbounded — the one-character difference

| | take branch | bottom-up capacity loop |
|-|-------------|-------------------------|
| 0/1 | `best(i + 1, cap - w[i])` | `cap` from W **down** to w[i] |
| Unbounded | `best(i, cap - w[i])` | `cap` from w[i] **up** to W |

## Java

```java
import java.util.Arrays;

public class CoinChange {

    static final int INF = Integer.MAX_VALUE;

    // ---------- Min coins: top-down ----------
    static int[] memo;

    static int minCoins(int[] coins, int a) {
        if (a == 0) return 0;
        if (memo[a] != -2) return memo[a];          // -2 = not computed yet
        int best = INF;
        for (int c : coins) {
            if (c <= a) {
                int sub = minCoins(coins, a - c);
                if (sub != INF) best = Math.min(best, 1 + sub);
            }
        }
        return memo[a] = best;
    }

    // ---------- Min coins: bottom-up ----------
    static int minCoinsTab(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++) {
            for (int c : coins) {
                if (c <= a && dp[a - c] != INF) {
                    dp[a] = Math.min(dp[a], 1 + dp[a - c]);
                }
            }
        }
        return dp[amount] == INF ? -1 : dp[amount];
    }

    // ---------- Number of ways (combinations): top-down ----------
    static long[][] waysMemo;

    static long ways(int[] coins, int i, int a) {
        if (a == 0) return 1;
        if (a < 0 || i == coins.length) return 0;
        if (waysMemo[i][a] != -1) return waysMemo[i][a];
        long useAgain = ways(coins, i, a - coins[i]);   // stay on coin i
        long moveOn   = ways(coins, i + 1, a);          // never use coin i again
        return waysMemo[i][a] = useAgain + moveOn;
    }

    // ---------- Number of ways: bottom-up ----------
    static long waysTab(int[] coins, int amount) {
        long[] dp = new long[amount + 1];
        dp[0] = 1;
        for (int c : coins)                       // coins in OUTER loop → combinations
            for (int a = c; a <= amount; a++)     // ascending → coin reusable
                dp[a] += dp[a - c];
        return dp[amount];
    }

    public static void main(String[] args) {
        int[] coins = {1, 2, 5};
        int amount = 11;

        memo = new int[amount + 1];
        Arrays.fill(memo, -2);
        int m = minCoins(coins, amount);
        System.out.println("Min coins memo = " + (m == INF ? -1 : m));   // 3 (5+5+1)
        System.out.println("Min coins tab  = " + minCoinsTab(coins, amount)); // 3

        int amt2 = 5;
        waysMemo = new long[coins.length][amt2 + 1];
        for (long[] row : waysMemo) Arrays.fill(row, -1);
        System.out.println("Ways memo = " + ways(coins, 0, amt2)); // 4
        System.out.println("Ways tab  = " + waysTab(coins, amt2)); // 4
    }
}
```

## Complexity
Time **O(n·A)** (n coins, A amount), space **O(A)** for min coins, **O(n·A)** for the memoized ways version (**O(A)** bottom-up).

## Practice next
Perfect Squares · Rod Cutting · Combination Sum IV (counts permutations — swap the loops!) · Minimum Cost For Tickets
