---
sessionId: session-261007-175342-wldb
---

# Intuition

### Where you are now
`OptimizeProfit.optimizeProfit` tries every take/skip choice for each item, which is 2^n calls. It also keeps the best answer in the globals `globalMaxProfit` and `globalUsedItems`. This is the **0/1 knapsack** problem: each item can be taken at most once.

### Step 1: Put the data in an `Item`
Instead of three parallel arrays (`costs`, `benefits`, `used`), use:
```java
record Item(int id, int cost, int benefit) {}
```
The `used` flag doesn't need to be stored on the item. Whether an item is "used" depends on the budget, so that information belongs in the DP table. That's where your `used` array really lives.

### Step 2: Sort by cost, ascending
`items.sort(Comparator.comparingInt(Item::cost))`. Sorting isn't needed for the answer to be correct, but it helps in two ways:
- Once an item costs more than the budget `c`, every later item does too, so you can stop early.
- The trace is easier to read by hand.

### Step 3: The meaning of `DP[c]`
> `DP[c]` = the best list of items whose total cost is **at most `c`**, using only the items processed so far.

The value of `DP[c]` is the total benefit of that list. Your final answer is `DP[budget]`.

**What happens when you add item `i`:** for every budget `c`, you have two choices:
- **skip** item `i`: keep `DP[c]`
- **take** item `i`: `DP[c - i.cost]` plus item `i`, but only if `c >= i.cost`

Keep whichever has more benefit. This is the same take/skip choice as your recursive version. The difference is that each sub-answer `DP[c - cost]` is computed once and reused, so you don't recompute it.

### The one trap: loop over `c` from high to low
If you loop `c` upward, `DP[c - cost]` may *already contain item i*. Item `i` then gets taken twice, which turns the problem into unbounded knapsack. Looping `c` from `budget` down to `cost` means you only ever read values from before item `i` was added.

```
for item in items:                 // sorted by cost
  for c = budget down to item.cost:
    take = benefit(DP[c - item.cost]) + item.benefit
    if take > benefit(DP[c]):
      DP[c] = copy(DP[c - item.cost]) + item
```
Cost: O(n * budget) time, instead of 2^n.

### Tiny trace (items cost/benefit 5/3 and 9/7, budget 14)
- After item 5/3: `DP[5..14]` = [5/3], benefit 3.
- After item 9/7, going from c=14 down: `DP[14]` = `DP[5]` + 9/7 = 10. `DP[9..13]` = [9/7], benefit 7.

### Storing lists vs. backtracking
You asked for `DP[c]` to hold a list of items. That works and is easy to understand, but every update copies a list. The textbook alternative stores only the benefit numbers in a 2D `dp[i][c]` table. You then rebuild the chosen items afterwards by walking back through the table. This plan uses the list version as you asked. The backtracking version could be a follow-up exercise.

# Technical Design

### Proposed Changes in `src/main/java/ai/almostworking/dpdojo/dp/OptimizeProfit.java`
- Add a nested `record Item(int id, int cost, int benefit)`. `id` is the item's original position, so the printed output stays "Item k".
- Add a nested `record Selection(List<Item> items, int totalBenefit)` to use as the DP cell.
- Add `static Selection optimizeProfitDP(List<Item> items, int budget)`:
  1. Sort a copy of the items by cost.
  2. Fill `Selection[] dp` of size `budget+1` with empty selections.
  3. Run the loop over items, then over `c` from high to low, as described in Intuition.
  4. Return `dp[budget]`.
- Update `main`:
  - Build the `Item` list from the existing arrays.
  - Print both the old recursive result and the new DP result so you can compare them. With budget 39 the expected best benefit is 30, e.g. items 17/13 + 20/15 = 28? (The run will confirm the actual value.)
- Leave the old recursive method in place as a reference.

# Testing

### Validation Approach
- Run `main` and check that the DP benefit equals the recursive benefit.
- Add a JUnit test, `OptimizeProfitTest`, with these cases:
  - The sample data: the DP result should match the recursive result.
  - A budget of 0 should give an empty list.
  - A single item that costs more than the budget should give an empty list.
  - A test that each item is taken at most once. This is what the high-to-low loop guarantees.

# Delivery Steps

### ✓ Step 1: Introduce Item model and sorting
Items are stored as `Item` records and sorted by cost.
- Add `Item` and `Selection` records to `OptimizeProfit`
- Build the item list in `main` and sort it by cost

### ✓ Step 2: Implement DP[cost] solver
`optimizeProfitDP` returns the item list with the highest benefit for the budget.
- Use a 1D `Selection[]` table, looping budgets from high to low
- Print the result next to the recursive result in `main`
- Add `OptimizeProfitTest` with the cases listed in Testing