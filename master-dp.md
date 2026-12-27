# Master DP — The 5 Core Patterns

## The universal recipe (applies to every pattern)

1. **Define the state**: `dp(i, ...)` = the answer to a *smaller* version of the problem.
2. **Write the recurrence**: how `dp(state)` is built from smaller states (usually *"choose / skip"* or *"try every option"*).
3. **Base cases**: the smallest states whose answer is obvious.
4. **Memoize** (top-down): write the plain recursion, then cache results in a `memo[]` so each state is computed once.
5. **Tabulate** (bottom-up, optional): fill a `dp[]` table in the order the recurrence needs, smallest states first.

> **Signal that a problem is DP:** it asks for a *count*, *min/max*, or *yes/no*, and a brute-force recursion would recompute the same sub-problems (overlapping subproblems) whose best answers combine into the overall best answer (optimal substructure).

---

## Pattern summary

| # | Pattern | Classic problems | State | Recurrence | Time |
|---|---------|------------------|-------|------------|------|
| 1 | [Linear 1D DP](research/01-linear-1d.md) | Climbing Stairs, Fibonacci, House Robber | `dp(i)` = answer for the first `i` items / step `i` | `dp(i) = dp(i-1) + dp(i-2)` (stairs)  <br> `dp(i) = max(dp(i-1), dp(i-2) + a[i])` (robber) | O(n) |
| 2 | [Grid / 2D Path DP](research/02-grid-paths.md) | Unique Paths, Min Path Sum | `dp(r, c)` = answer for reaching cell `(r, c)` | `dp(r,c) = dp(r-1,c) + dp(r,c-1)` (count)  <br> `dp(r,c) = g[r][c] + min(dp(r-1,c), dp(r,c-1))` (min cost) | O(R·C) |
| 3 | [0/1 Knapsack](research/03-knapsack-01.md) | Knapsack, Subset Sum, Partition Equal Subset | `dp(i, cap)` = best using items `i..n-1` with capacity `cap` | `dp(i,cap) = max(dp(i+1,cap), v[i] + dp(i+1, cap-w[i]))` — each item **used at most once** | O(n·W) |
| 4 | [Unbounded Knapsack](research/04-unbounded-knapsack.md) | Coin Change (min coins), Coin Change II (ways) | `dp(amt)` = best way to form amount `amt` | `dp(amt) = 1 + min over coins c of dp(amt - c)` — each item **reusable** | O(n·A) |
| 5 | [Two-Sequence DP (LCS)](research/05-two-sequences-lcs.md) | Longest Common Subsequence, Edit Distance | `dp(i, j)` = answer for `s1[i..]` and `s2[j..]` | `s1[i]==s2[j] ? 1 + dp(i+1,j+1) : max(dp(i+1,j), dp(i,j+1))` | O(n·m) |

---

## One-line mental model per pattern

1. **Linear 1D** — *"What's the answer at step `i` if I already know it for the previous one or two steps?"*
2. **Grid paths** — *"I can only arrive at a cell from above or from the left; combine those two."*
3. **0/1 Knapsack** — *"For each item: take it (once) or skip it, then move to the next item."*
4. **Unbounded Knapsack** — *"For the remaining amount: try every item, it stays available afterwards."*
5. **Two sequences** — *"Compare the current characters: if they match, advance both; otherwise, try advancing each one."*

## Memoization template (Java)

```java
long[] memo;            // or long[][] for 2 state variables
long solve(int i) {
    if (/* base case */) return /* value */;
    if (memo[i] != -1) return memo[i];     // already computed
    long ans = /* recurrence using solve(smaller states) */;
    return memo[i] = ans;                   // cache, then return
}
// call: memo = new long[n + 1]; Arrays.fill(memo, -1); solve(n);
```
