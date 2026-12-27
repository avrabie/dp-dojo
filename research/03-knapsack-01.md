# 3. 0/1 Knapsack

[← back to master](../master-dp.md)

## Idea
You have items with a **weight** and a **value** and a bag of limited **capacity**. For each item you make a binary choice: **take it (once)** or **skip it**. The state needs two things: *which item we're on* and *how much capacity is left*.

## How to recognize it
- A list of items + a budget/limit/target sum.
- Each item can be used **at most once**.
- "Max value under a limit", "can we reach exactly sum S?", "split into two equal halves?"

## Example A — Classic Knapsack
> Weights `w[]`, values `v[]`, capacity `W`. Max total value?

- **State:** `best(i, cap)` = max value using items `i..n-1` with capacity `cap` left.
- **Recurrence:**
  ```
  skip = best(i+1, cap)
  take = v[i] + best(i+1, cap - w[i])     // only if w[i] <= cap
  best(i, cap) = max(skip, take)
  ```
- **Base:** `best(n, cap) = 0` (no items left).

## Example B — Subset Sum (yes/no version)
> Can some subset of `nums` add up to `target`?

- **State:** `can(i, t)` = can items `i..n-1` make sum `t`?
- **Recurrence:** `can(i, t) = can(i+1, t) || can(i+1, t - nums[i])`
- **Base:** `can(_, 0) = true`, `can(n, t>0) = false`.

> Partition Equal Subset Sum = Subset Sum with `target = total / 2`.

## Key detail: "i+1" in both branches
After deciding on item `i` (taken or not) we **move to `i+1`** — that's what makes it *0/1* (each item used at most once). Compare with [Unbounded Knapsack](04-unbounded-knapsack.md), where taking an item keeps you on the same item.

## Java

```java
import java.util.Arrays;

public class Knapsack01 {

    // ---------- Classic Knapsack: top-down ----------
    static int[] w, v;
    static int[][] memo;

    static int best(int i, int cap) {
        if (i == w.length) return 0;                    // no items left
        if (memo[i][cap] != -1) return memo[i][cap];
        int skip = best(i + 1, cap);
        int take = 0;
        if (w[i] <= cap) take = v[i] + best(i + 1, cap - w[i]);
        return memo[i][cap] = Math.max(skip, take);
    }

    // ---------- Classic Knapsack: bottom-up, 1D array ----------
    static int bestTab(int[] w, int[] v, int W) {
        int[] dp = new int[W + 1];                       // dp[cap] = best value
        for (int i = 0; i < w.length; i++) {
            // iterate capacity DOWNWARDS so item i is used at most once
            for (int cap = W; cap >= w[i]; cap--) {
                dp[cap] = Math.max(dp[cap], v[i] + dp[cap - w[i]]);
            }
        }
        return dp[W];
    }

    // ---------- Subset Sum: top-down ----------
    static Boolean[][] canMemo;

    static boolean can(int[] nums, int i, int t) {
        if (t == 0) return true;
        if (i == nums.length || t < 0) return false;
        if (canMemo[i][t] != null) return canMemo[i][t];
        boolean res = can(nums, i + 1, t) || can(nums, i + 1, t - nums[i]);
        return canMemo[i][t] = res;
    }

    public static void main(String[] args) {
        w = new int[]{1, 3, 4, 5};
        v = new int[]{1, 4, 5, 7};
        int W = 7;
        memo = new int[w.length][W + 1];
        for (int[] row : memo) Arrays.fill(row, -1);
        System.out.println("Knapsack memo = " + best(0, W));        // 9 (items w=3 + w=4)
        System.out.println("Knapsack tab  = " + bestTab(w, v, W));  // 9

        int[] nums = {3, 34, 4, 12, 5, 2};
        int target = 9;
        canMemo = new Boolean[nums.length][target + 1];
        System.out.println("Subset sum 9? " + can(nums, 0, target)); // true (4 + 5)
    }
}
```

## Complexity
Time **O(n·W)**, space **O(n·W)** (memo) or **O(W)** (1D table, iterate capacity backwards).

## Practice next
Partition Equal Subset Sum · Target Sum · Last Stone Weight II · Ones and Zeroes
