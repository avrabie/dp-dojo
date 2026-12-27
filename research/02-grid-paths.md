# 2. Grid / 2D Path DP

[← back to master](../master-dp.md)

## Idea
You move through a grid with restricted moves (typically **right** or **down**). Every cell can only be reached from a few neighbours, so its answer is a combination of **their** answers.

## How to recognize it
- A matrix + "count paths" / "minimum cost path" / "max gold collected".
- Moves only go "forward" (right/down) → no cycles → DP works.

## Example A — Unique Paths
> Grid `R × C`, start top-left, move only right or down. How many paths to bottom-right?

- **State:** `paths(r, c)` = number of paths from `(0,0)` to `(r,c)`.
- **Recurrence:** you arrive from above or from the left:
  `paths(r, c) = paths(r-1, c) + paths(r, c-1)`
- **Base:** `paths(0, c) = paths(r, 0) = 1` (only one straight line). Out of grid → 0.

## Example B — Minimum Path Sum
> Each cell has a cost `g[r][c]`. Min total cost from top-left to bottom-right?

- **State:** `cost(r, c)` = min cost to reach `(r,c)`.
- **Recurrence:** `cost(r, c) = g[r][c] + min(cost(r-1, c), cost(r, c-1))`
- **Base:** `cost(0,0) = g[0][0]`; out of grid → `+∞` (never chosen).

## Visual (Unique Paths, 3×4)

```
1  1  1  1
1  2  3  4
1  3  6  10   ← each cell = above + left
```

## Java

```java
import java.util.Arrays;

public class GridDP {

    // ---------- Unique Paths: top-down ----------
    static long[][] memo;

    static long paths(int r, int c) {
        if (r < 0 || c < 0) return 0;               // outside grid
        if (r == 0 && c == 0) return 1;             // start cell
        if (memo[r][c] != -1) return memo[r][c];
        return memo[r][c] = paths(r - 1, c) + paths(r, c - 1);
    }

    // ---------- Unique Paths: bottom-up ----------
    static long pathsTab(int R, int C) {
        long[][] dp = new long[R][C];
        for (int r = 0; r < R; r++) {
            for (int c = 0; c < C; c++) {
                if (r == 0 || c == 0) dp[r][c] = 1;
                else dp[r][c] = dp[r - 1][c] + dp[r][c - 1];
            }
        }
        return dp[R - 1][C - 1];
    }

    // ---------- Min Path Sum: top-down ----------
    static int[][] costMemo;

    static int cost(int[][] g, int r, int c) {
        if (r < 0 || c < 0) return Integer.MAX_VALUE;   // impossible
        if (r == 0 && c == 0) return g[0][0];
        if (costMemo[r][c] != -1) return costMemo[r][c];
        int best = Math.min(cost(g, r - 1, c), cost(g, r, c - 1));
        return costMemo[r][c] = g[r][c] + best;
    }

    // ---------- Min Path Sum: bottom-up ----------
    static int costTab(int[][] g) {
        int R = g.length, C = g[0].length;
        int[][] dp = new int[R][C];
        for (int r = 0; r < R; r++) {
            for (int c = 0; c < C; c++) {
                if (r == 0 && c == 0) dp[r][c] = g[0][0];
                else if (r == 0) dp[r][c] = g[r][c] + dp[r][c - 1];
                else if (c == 0) dp[r][c] = g[r][c] + dp[r - 1][c];
                else dp[r][c] = g[r][c] + Math.min(dp[r - 1][c], dp[r][c - 1]);
            }
        }
        return dp[R - 1][C - 1];
    }

    public static void main(String[] args) {
        int R = 3, C = 7;
        memo = new long[R][C];
        for (long[] row : memo) Arrays.fill(row, -1);
        System.out.println("Unique paths 3x7 memo = " + paths(R - 1, C - 1)); // 28
        System.out.println("Unique paths 3x7 tab  = " + pathsTab(R, C));      // 28

        int[][] g = {
            {1, 3, 1},
            {1, 5, 1},
            {4, 2, 1}
        };
        costMemo = new int[3][3];
        for (int[] row : costMemo) Arrays.fill(row, -1);
        System.out.println("Min path sum memo = " + cost(g, 2, 2)); // 7 (1→3→1→1→1)
        System.out.println("Min path sum tab  = " + costTab(g));    // 7
    }
}
```

## Complexity
Time **O(R·C)**, space **O(R·C)** (can be reduced to **O(C)** by keeping one row).

## Practice next
Unique Paths II (obstacles) · Triangle · Minimum Falling Path Sum · Maximal Square
