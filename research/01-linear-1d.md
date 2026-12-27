# 1. Linear 1D DP

[← back to master](../master-dp.md)

## Idea
The problem is a line of steps/items. The answer at position `i` depends only on a **few previous positions** (usually `i-1` and `i-2`).

## How to recognize it
- A single index moves forward: steps, houses, days, characters.
- "How many ways to reach step n?", "Max sum without taking adjacent elements?"

## Example A — Climbing Stairs
> You climb `n` stairs, taking 1 or 2 steps at a time. How many distinct ways?

- **State:** `ways(i)` = number of ways to reach stair `i`.
- **Recurrence:** the last move was either a 1-step (from `i-1`) or a 2-step (from `i-2`):
  `ways(i) = ways(i-1) + ways(i-2)`
- **Base:** `ways(0) = 1` (standing still is one way), `ways(1) = 1`.

## Example B — House Robber
> Houses in a row with money `a[i]`. You can't rob two adjacent houses. Max money?

- **State:** `rob(i)` = max money from houses `0..i`.
- **Recurrence:** skip house `i`, or rob it and skip `i-1`:
  `rob(i) = max(rob(i-1), rob(i-2) + a[i])`
- **Base:** `rob(-1) = 0`, `rob(0) = a[0]`.

## Why memoization matters
Plain recursion for `ways(n)` calls `ways(n-2)` twice, `ways(n-3)` three times… → **O(2ⁿ)**.
With a memo each `i` is computed once → **O(n)**.

```
ways(5)
├── ways(4)
│   ├── ways(3)  ← computed here
│   └── ways(2)
└── ways(3)      ← memo hit, no recomputation
```

## Java

```java
import java.util.Arrays;

public class LinearDP {

    // ---------- Climbing Stairs: top-down (memoization) ----------
    static long[] memo;

    static long ways(int i) {
        if (i <= 1) return 1;                       // base cases
        if (memo[i] != -1) return memo[i];          // cached?
        return memo[i] = ways(i - 1) + ways(i - 2); // recurrence + cache
    }

    // ---------- Climbing Stairs: bottom-up (tabulation) ----------
    static long waysTab(int n) {
        long[] dp = new long[n + 1];
        dp[0] = 1;
        if (n >= 1) dp[1] = 1;
        for (int i = 2; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2];
        return dp[n];
    }

    // ---------- House Robber: top-down ----------
    static int[] robMemo;

    static int rob(int[] a, int i) {
        if (i < 0) return 0;                         // no houses left
        if (robMemo[i] != -1) return robMemo[i];
        int skip = rob(a, i - 1);
        int take = rob(a, i - 2) + a[i];
        return robMemo[i] = Math.max(skip, take);
    }

    // ---------- House Robber: bottom-up with O(1) space ----------
    static int robTab(int[] a) {
        int prev2 = 0, prev1 = 0;                    // rob(i-2), rob(i-1)
        for (int x : a) {
            int cur = Math.max(prev1, prev2 + x);
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    public static void main(String[] args) {
        int n = 10;
        memo = new long[n + 1];
        Arrays.fill(memo, -1);
        System.out.println("Stairs(10) memo = " + ways(n));    // 89
        System.out.println("Stairs(10) tab  = " + waysTab(n)); // 89

        int[] houses = {2, 7, 9, 3, 1};
        robMemo = new int[houses.length];
        Arrays.fill(robMemo, -1);
        System.out.println("Robber memo = " + rob(houses, houses.length - 1)); // 12
        System.out.println("Robber tab  = " + robTab(houses));                 // 12
    }
}
```

## Complexity
Time **O(n)**, space **O(n)** (memo) or **O(1)** (keep only the last two values).

## Practice next
Min Cost Climbing Stairs · Decode Ways · House Robber II (circular) · Tribonacci
