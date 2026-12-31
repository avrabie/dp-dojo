# Dynamic programming in Java: 10 levels

We solve a bigger problem `f(x)` with the answer to a smaller one, such as `f(x - 1)`, until we reach a problem so small that we can stop. This is thinking by induction, and it usually makes a problem easier. Every level below is that one idea. Making it fast comes after.

## The kernel

Answer five questions, in this order, and the code writes itself:

1. **State.** What is the least I must know to describe a smaller problem? Say it as a full sentence: “rob(i) is the most money I can take from house i to the end of the street.”
2. **Choice.** What can I do now, if the smaller problems are already solved?
3. **Recurrence.** For each choice, which smaller answer do I need, and how do I combine them (max, min, +, OR)?
4. **Base case.** Which problems are so small that the answer is known?
5. **Order.** In what order do I fill the table so that every value I read is already there?

Most failed attempts fail at question 1. If you cannot write the recurrence, the state is usually missing something.

DP works when two things hold. The best answer is built from best answers to smaller problems, and those smaller problems repeat. If they do not repeat, plain recursion is enough.

### One step at a time

Add the numbers from 1 to `x`. Don't think about all of them. Suppose somebody already knows the sum up to `x - 1`. Then one step is left: add `x`.

```java
int f(int x) {
    if (x == 0) return 0;       // stop: nothing left to add
    return f(x - 1) + x;        // the smaller problem, and one step
}
```

So `f(4)` asks `f(3)`, which asks `f(2)`, then `f(1)`, then `f(0)`. There we stop, and the answers come back: 0, 1, 3, 6, 10.

The smaller problem doesn't have to be `x - 1`. When we walk down a street, it is the rest of the street, `f(i + 1)`. What matters is that it is smaller, and that we stop somewhere.

### To rob, or not to rob

**The problem.** Houses stand in a row, and each one has some money. A robber walks down the street and wants to take as much as possible. But neighbours share an alarm: rob two houses next to each other, and the police come. What is the most money the robber can take?

For the houses 2, 7, 9, 3, 1 the answer is 12: rob 2, 9 and 1.

**The question.** The robber stands in front of the first house. To rob, or not to rob: that is the question. (Hamlet had it easy, with only one castle.)

We don't know which choice is better, so we try both. Each one leaves a smaller problem:

- **Not to rob:** ask the same question at the next house, `i+1`.
- **To rob:** take the money. The next house is now forbidden, so go on at `i+2`.

No more houses, no more money: there the answer is 0.

**First, make it right.** The same story in Java:

```java
int rob(int[] nums, int i) {
    if (i >= nums.length) return 0;             // no more houses
    int skip = rob(nums, i + 1);                // not to rob
    int take = nums[i] + rob(nums, i + 2);      // to rob
    return Math.max(skip, take);
}
```

For 2, 7, 9, 3, 1, `rob(nums, 0)` returns 12. That is correct, but slow: you reach house 2 by skipping two houses or by robbing house 0, and each time the rest of the street is worked out again.

**Then, make it fast.** Write down each answer the first time. This memo starts filled with -1, for “not solved yet”.

```java
int rob(int[] nums, int i, int[] memo) {
    if (i >= nums.length) return 0;
    if (memo[i] != -1) return memo[i];          // already solved
    int skip = rob(nums, i + 1, memo);
    int take = nums[i] + rob(nums, i + 2, memo);
    return memo[i] = Math.max(skip, take);
}
```

**Last, drop the recursion.** The memo fills from the last house to the first, and a loop can do that too.

```java
int[] dp = new int[nums.length + 2];            // two extra zeros: no more houses
for (int i = nums.length - 1; i >= 0; i--)
    dp[i] = Math.max(dp[i + 1], nums[i] + dp[i + 2]);
return dp[0];
```

Each house reads only the two answers after it, so two variables can even replace the array.

When you are stuck on a new problem, write the first version. The others are mechanical.

### Memo or table?

Both use the same state, choice and base case. Only the order is handled differently: recursion finds it for you, while a table needs you to choose it.

|  | Recursion with memo (top-down) | Table (bottom-up) |
| --- | --- | --- |
| Starts from | The full problem, and asks for smaller ones | The base cases, and builds up |
| Fill order | Automatic | You must get it right |
| Solves | Only the states it needs | Usually every state |
| Memory | Memo plus the call stack | Can often shrink to one row |
| Main risk | StackOverflowError on deep inputs | Wrong loop order |

For the stack risk: with default Java settings, a simple one-index recursion ran at depth 5,000 but overflowed at 10,000. The exact limit depends on your machine.

A memo needs a mark for “not solved yet”. We fill it with -1 when no answer can be negative. Otherwise an `Integer` array is safer, where `null` is the mark.

## The ladder

| Level | Pattern | State | The one new idea |
| --- | --- | --- | --- |
| 1 | Look forward | index | Take one step, and leave the rest to the smaller problem |
| 2 | Grid | row, column | Two coordinates |
| 3 | 0/1 knapsack | item, budget left | A resource that runs out |
| 4 | Unlimited knapsack | budget | Items can repeat, so loop order matters |
| 5 | Longest increasing subsequence | chain starting at i | Look at every later index |
| 6 | Two sequences | position in a, position in b | Two inputs move at different speeds |
| 7 | State machine | day, mode | Past decisions limit the next one |
| 8 | Interval | range i to j | The split point is in the middle |
| 9 | Tree | node, mode | The table becomes a tree |
| 10 | Bitmask | set of used items | Remember a whole set |

![Each level reads its earlier answers from a different place](images/what-each-level-reads.png)

Whichever cells a level reads must be filled first. That is all “order” means.

## Level 1: look forward

**The problem.** You get a list of numbers. Add them all up, without a loop. For 2, 7, 9, 3, 1 the answer is 22. This is Sum of an array, and it is only one step: take the first number, and suppose somebody already added up the rest.

**Kernel.** The answer at i needs only a fixed number of answers after it. In the sum it is one, because there is nothing to choose. When you can choose, there is one for each choice. In [House Robber](#to-rob-or-not-to-rob) there are two: `rob(i) = max(rob(i+1), nums[i] + rob(i+2))`.

**Forward, or from the end?** Both work, so take the one that feels natural. A list starts at its first number, and the robber at the first house, so we look forward. Fibonacci is easier from the end: each number is the sum of the two before it, so start at n and go down to 0.

```java
int fib(int n) {
    if (n <= 1) return n;                       // fib(0) = 0, fib(1) = 1
    return fib(n - 1) + fib(n - 2);
}
```

It is the same idea: two smaller problems, a place to stop, and a memo to make it fast.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [198 House Robber](https://leetcode.com/problems/house-robber/) | The first choice: skip this one, or take it and jump over the next. Keep the better one, so + becomes max |
| [70 Climbing Stairs](https://leetcode.com/problems/climbing-stairs/) | Two ways to go on, and we count them: `f(i) = f(i+1) + f(i+2)` |
| [746 Min Cost Climbing Stairs](https://leetcode.com/problems/min-cost-climbing-stairs/) | Pay at every step and keep the cheaper way, so max becomes min. The goal is one step past the end |
| [213 House Robber II](https://leetcode.com/problems/house-robber-ii/) | Houses form a circle. Solve twice, once without the first house and once without the last |
| [740 Delete and Earn](https://leetcode.com/problems/delete-and-earn/) | Taking a number deletes its neighbours x-1 and x+1. Add up equal numbers first, and it is House Robber |
| [91 Decode Ways](https://leetcode.com/problems/decode-ways/) | Climbing Stairs where a step is legal only if the digits form 1 to 26 |

## Level 2: grid

**The problem.** Every cell of a grid has a price. Walk from the top left corner to the bottom right corner, only down or right, and pay for every cell you step on. What is the cheapest walk? This is [64 Minimum Path Sum](https://leetcode.com/problems/minimum-path-sum/).

**The question.** You stand on a cell. Down, or right? We don't know which one is cheaper, so we try both, and each one leaves a smaller grid.

- **On the goal:** pay for this last cell and stop.
- **Outside the grid:** not allowed. Return a price so high that `min` never takes it.

**First, make it right.** One index no longer says where you are, so `f` needs two: the row `i` and the column `j`. Start with `f(grid, 0, 0)`.

```java
int f(int[][] grid, int i, int j) {
    if (i == grid.length - 1 && j == grid[0].length - 1) return grid[i][j];     // the goal
    if (i >= grid.length || j >= grid[0].length) return 1_000_000;              // outside
    int down = f(grid, i + 1, j) + grid[i][j];
    int right = f(grid, i, j + 1) + grid[i][j];
    return Math.min(down, right);
}
```

**Then, make it fast.** Many walks cross the same cell. Remember its answer in `memo[i][j]`, filled with -1 at the start. Add one line after the two stops, and store the result:

```java
if (memo[i][j] != -1) return memo[i][j];
// down and right, as before
return memo[i][j] = Math.min(down, right);
```

**Last, drop the recursion.** Fill the table from the goal back to the start, so that down and right are always ready.

```java
for (int i = m - 1; i >= 0; i--) {
    for (int j = n - 1; j >= 0; j--) {
        if (i == m - 1 && j == n - 1) { dp[i][j] = grid[i][j]; continue; }
        int down  = i + 1 < m ? dp[i + 1][j] : 1_000_000;
        int right = j + 1 < n ? dp[i][j + 1] : 1_000_000;
        dp[i][j] = Math.min(down, right) + grid[i][j];
    }
}
return dp[0][0];
```

**What got harder than level 1.** You need two numbers to say where you are, and there are two different stops: the goal and the outside. Time grows to O(m × n), and memory can shrink to one row.

**Variants usually asked**

They go from the easiest to the most difficult. Each line says what is new, compared with the problem just before it. The first one starts from the main example.

| Problem | What changes in the kernel |
| --- | --- |
| [62 Unique Paths](https://leetcode.com/problems/unique-paths/) | The same two moves, but nobody pays. Don’t look for the best walk, count all of them. |
| [63 Unique Paths II](https://leetcode.com/problems/unique-paths-ii/) | Still counting, but now there are rocks in the way. That is one more reason to stop. |
| [221 Maximal Square](https://leetcode.com/problems/maximal-square/) | No walk and no goal this time. The biggest square can start in any cell, so measure every cell and keep the best. |
| Maximal Square, faster | The same question, but a cell doesn’t measure its own square any more. It asks three neighbours. |
| [174 Dungeon Game](https://leetcode.com/problems/dungeon-game/) | Walk down or right again, but now stay alive. The health you need depends on the rooms that still come, so work it out backwards from the goal. |

## Level 3: 0/1 knapsack

**The problem.** The robber from level 1 is back, this time with a bag. The bag holds `capacity` kilos. Every item has a weight and a value, and there is only one of each. Which items give the most value? This is the classic 0/1 knapsack: you take an item 0 times or 1 time.

**The question.** You stand in front of item `i`. Skip it, or take it?

- **Skip it:** go to the next item with the same room.
- **Take it, if it fits:** get its value, and go to the next item with less room.
- **No items left, or no room left:** the rest is worth 0.

**First, make it right.** Start with `f(weight, value, 0, capacity)`.

```java
int f(int[] weight, int[] value, int i, int room) {
    if (i == weight.length || room == 0) return 0;          // nothing more to take
    int skip = f(weight, value, i + 1, room);
    int take = 0;
    if (weight[i] <= room) take = value[i] + f(weight, value, i + 1, room - weight[i]);
    return Math.max(skip, take);
}
```

**Then, make it fast.** Different choices can leave the same room for the same items. Two numbers change, `i` and `room`, so the memo needs both: `new int[weight.length][capacity + 1]`, filled with -1.

```java
if (memo[i][room] != -1) return memo[i][room];
// skip and take, as before
return memo[i][room] = Math.max(skip, take);
```

**Last, drop the recursion.** Fill the table from the last item to the first. Row `n` stays 0, because no items are left there.

```java
for (int i = n - 1; i >= 0; i--) {
    for (int room = 0; room <= capacity; room++) {
        dp[i][room] = dp[i + 1][room];                      // skip item i
        if (weight[i] <= room)                              // take item i
            dp[i][room] = Math.max(dp[i][room], value[i] + dp[i + 1][room - weight[i]]);
    }
}
return dp[0][capacity];
```

**One row is enough.** But then the inner loop must go **down**:

```java
for (int i = 0; i < n; i++)
    for (int room = capacity; room >= weight[i]; room--)
        dp[room] = Math.max(dp[room], value[i] + dp[room - weight[i]]);
```

Try one item of weight 2 and value 3 with capacity 4. Going up sets dp\[2\] = 3, then dp\[4\] = 3 + dp\[2\] = 6, so the item was used twice. Going down reads dp\[2\] before this item touched it.

**What got harder than level 2.** The second number is not in the input. You have to invent it: the room that is left. Time is O(n × capacity), so it only works when the capacity is a reasonably small integer.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [416 Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/) | Can I reach exactly sum / 2? max becomes OR, and dp holds booleans |
| [494 Target Sum](https://leetcode.com/problems/target-sum/) | The numbers with a plus must add up to (sum + target) / 2. Count the subsets that do |
| [1049 Last Stone Weight II](https://leetcode.com/problems/last-stone-weight-ii/) | Fill half the total as fully as possible. The answer is sum - 2 × that |
| [474 Ones and Zeroes](https://leetcode.com/problems/ones-and-zeroes/) | Two budgets, so two capacity loops, both going down |

The trick in the first three is to spot the knapsack at all. “Split into two groups” nearly always means “pick a subset with a given sum”.

## Level 4: unlimited knapsack

**Kernel.** Items can be reused, so after taking a coin you may take it again. [322 Coin Change](https://leetcode.com/problems/coin-change/) asks for the fewest coins that make an amount.

**Recursion with memo.** Try every coin as the last one. Call it with `fewest(coins, amount, new Integer[amount + 1])`, and turn IMPOSSIBLE into -1 at the end.

```java
static final int IMPOSSIBLE = Integer.MAX_VALUE;

int fewest(int[] coins, int s, Integer[] memo) {
    if (s == 0) return 0;
    if (memo[s] != null) return memo[s];
    int best = IMPOSSIBLE;
    for (int coin : coins) {
        if (coin > s) continue;
        int rest = fewest(coins, s - coin, memo);           // every coin is still available
        if (rest != IMPOSSIBLE) best = Math.min(best, rest + 1);
    }
    return memo[s] = best;
}
```

Compare with level 3: there is no item index, because taking a coin does not remove it. Check for IMPOSSIBLE before adding 1, or it overflows.

**Table.**

```java
Arrays.fill(dp, amount + 1);                    // means "not reachable"
dp[0] = 0;
for (int coin : coins)
    for (int s = coin; s <= amount; s++)        // going UP: reuse is allowed
        dp[s] = Math.min(dp[s], dp[s - coin] + 1);
return dp[amount] > amount ? -1 : dp[amount];
```

The upward loop that was a bug at level 3 is exactly what you want here.

**What got harder than level 3.** Loop order now decides what you count. With coins {1, 2} and amount 3:

- **Coins outside, amount inside** counts combinations: 1+1+1 and 1+2, so 2.
- **Amount outside, coins inside** counts orderings: 1+1+1, 1+2 and 2+1, so 3.

For a min or max, either order gives the same answer.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [518 Coin Change II](https://leetcode.com/problems/coin-change-ii/) | Count combinations: coins outside, `dp[s] += dp[s - coin]` |
| [377 Combination Sum IV](https://leetcode.com/problems/combination-sum-iv/) | Count orderings: amount outside |
| [279 Perfect Squares](https://leetcode.com/problems/perfect-squares/) | Coin Change where the coins are 1, 4, 9, 16 and so on |
| [139 Word Break](https://leetcode.com/problems/word-break/) | Words are the coins, string length is the amount. Order matters, so length goes outside |

## Level 5: longest increasing subsequence

**Kernel.** To put a number in front of a chain you must know the chain’s first value. So for [300 Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/), `f(i)` is the longest chain that **starts at** i, and any later number that is bigger can come next: `f(i) = 1 + max(f(j))`.

**Recursion with memo.** The chain can start at any i, so one starting call is not enough. Loop over all i and keep the best.

```java
int lengthOfLIS(int[] a) {
    Integer[] memo = new Integer[a.length];
    int best = 0;
    for (int i = 0; i < a.length; i++) best = Math.max(best, f(a, i, memo));
    return best;
}

int f(int[] a, int i, Integer[] memo) {
    if (memo[i] != null) return memo[i];
    int best = 1;                                           // the chain that is just a[i]
    for (int j = i + 1; j < a.length; j++)
        if (a[j] > a[i]) best = Math.max(best, f(a, j, memo) + 1);
    return memo[i] = best;
}
```

All the calls share one memo. Creating a new memo for each i would throw the saved work away.

**Table.** Fill it from the last number back to the first, so that every later answer is ready.

```java
for (int i = n - 1; i >= 0; i--) {
    dp[i] = 1;                                  // the chain that is just a[i]
    for (int j = i + 1; j < n; j++)
        if (a[j] > a[i]) dp[i] = Math.max(dp[i], dp[j] + 1);
    best = Math.max(best, dp[i]);               // the answer can start anywhere
}
```

**Forward, or from the end?** Both work here too. You can also let `f(i)` be the longest chain that ends at i, and look back at every earlier number that is smaller. The lesson for Largest Divisible Subset does it that way.

**What got harder than level 4.** You no longer know which later cells to read, so you scan all of them, which costs O(n²). The answer is also not always in the first cell: for {9, 1, 2} the table is 1, 2, 1. The state “best chain from i on, wherever it starts” fails, because it does not tell you what the chain starts with.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| 300 again, in O(n log n) | Keep the smallest possible last value for each chain length, and find the place with binary search |
| [673 Number of Longest Increasing Subsequence](https://leetcode.com/problems/number-of-longest-increasing-subsequence/) | Carry a second table: how many chains have that length |
| [368 Largest Divisible Subset](https://leetcode.com/problems/largest-divisible-subset/) | Sort first, then test `a[j] % a[i] == 0` instead of `a[j] > a[i]`. LeetCode also wants the subset itself, so remember which j comes next |
| [354 Russian Doll Envelopes](https://leetcode.com/problems/russian-doll-envelopes/) | Sort by width up and, on ties, height down. Then run LIS on the heights |

## Level 6: two sequences

**The problem.** Cross out letters in two words until both show the same word. The letters keep their order. How long can that word be? From `longest` and `stone` you can keep `one`, so the answer is 3. This is [1143 Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/).

**The question.** Put one finger on the first letter of each word, `i` and `j`, and suppose the rest is already solved. Are the two letters the same?

- **The same:** count 1, and move both fingers.
- **Different:** they can't be a pair, so skip one of them. We don't know which, so we try both and keep the larger answer.
- **One word is at its end:** no pairs are left, so return 0.

**First, make it right.** Start with `f(text1, text2, 0, 0)`.

```java
int f(String text1, String text2, int i, int j) {
    if (i == text1.length() || j == text2.length()) return 0;     // one word is at its end
    if (text1.charAt(i) == text2.charAt(j)) return 1 + f(text1, text2, i + 1, j + 1);
    int skip1 = f(text1, text2, i + 1, j);
    int skip2 = f(text1, text2, i, j + 1);
    return Math.max(skip1, skip2);
}
```

Move the fingers, and don't cut the words: `substring` makes a copy every time, and two numbers are an easy key for a memo.

**Then, make it fast.** Two numbers change, `i` and `j`, so the memo has a row for every letter of `text1` and a column for every letter of `text2`, filled with -1.

```java
if (memo[i][j] != -1) return memo[i][j];
// the same letter, or skip1 and skip2, as before
return memo[i][j] = Math.max(skip1, skip2);
```

**Last, drop the recursion.** Fill the table from the ends of the words back to the start. The extra row and column stay 0: there, one word is at its end.

```java
int[][] dp = new int[m + 1][n + 1];
for (int i = m - 1; i >= 0; i--) {
    for (int j = n - 1; j >= 0; j--) {
        if (text1.charAt(i) == text2.charAt(j)) dp[i][j] = 1 + dp[i + 1][j + 1];
        else dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
    }
}
return dp[0][0];
```

**What got harder than level 5.** Two positions move, and not always together. The table looks like the grid of level 2, but no one gives you the grid: you build it from two words. The letters decide which neighbours you read. Time is O(m × n).

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [72 Edit Distance](https://leetcode.com/problems/edit-distance/) | On different letters, 1 + min of replace (move both), delete (move i) and insert (move j). When one word ends, count the letters left in the other |
| [718 Maximum Length of Repeated Subarray](https://leetcode.com/problems/maximum-length-of-repeated-subarray/) | The run must be contiguous, so a mismatch resets to 0 and the answer is the best cell anywhere. The Java file does this on strings |
| [115 Distinct Subsequences](https://leetcode.com/problems/distinct-subsequences/) | Counting: always add “skip this letter of s”, and on the same letter also add “move both” |
| [10 Regular Expression Matching](https://leetcode.com/problems/regular-expression-matching/) | Booleans. A `*` either disappears with its letter (j + 2) or takes one more character (i + 1) |

## Level 7: state machine

**Kernel.** What you may do today depends on what you did before, so add a **mode** to the state. In [309 Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/) you are in one of three modes each day. Draw the modes and the allowed moves between them, then write one line per mode.

**Start with an easier one.** In [53 Maximum Subarray](https://leetcode.com/problems/maximum-subarray/) there are only two modes. Before the run, you may skip a number or start there. Inside the run, you may stop or go on, but never skip. One function for both would let a skip hide inside the run.

**Recursion with memo.** Here best(day, holding) is the most profit from this day **to the end**. Call it with `best(prices, 0, 0, new Integer[n][2])`.

```java
int best(int[] prices, int day, int holding, Integer[][] memo) {
    if (day >= prices.length) return 0;
    if (memo[day][holding] != null) return memo[day][holding];
    int wait = best(prices, day + 1, holding, memo);
    int act = holding == 1
            ? prices[day] + best(prices, day + 2, 0, memo)      // sell, skip the cooldown day
            : -prices[day] + best(prices, day + 1, 1, memo);    // buy
    return memo[day][holding] = Math.max(wait, act);
}
```

Two modes are enough, because jumping to day + 2 takes care of the cooldown. The table version below moves one day at a time, so it needs a third mode, `sold`.

**Table, reduced to one variable per mode.**

```java
int hold = Integer.MIN_VALUE / 2;      // I own a share
int sold = Integer.MIN_VALUE / 2;      // I sold today, so I cannot buy tomorrow
int free = 0;                          // I own nothing and may buy
for (int p : prices) {
    int nextHold = Math.max(hold, free - p);
    int nextSold = hold + p;
    int nextFree = Math.max(free, sold);
    hold = nextHold; sold = nextSold; free = nextFree;
}
return Math.max(sold, free);
```

MIN\_VALUE / 2 means “impossible”. The full MIN\_VALUE would overflow as soon as you subtract a price.

**What got harder than level 6.** The code is shorter, but the second part of the state is not visible in the input at all. You find it by asking: “which fact about my past changes what I am allowed to do now?” House Robber can be written this way too, with the modes “robbed the last house” and “did not”.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [53 Maximum Subarray](https://leetcode.com/problems/maximum-subarray/) | Two modes, before the run and inside it. You may skip before the run, but not inside it, and nothing comes after the run |
| [121 Stock I](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/) | One trade, so buying always starts from 0: `hold = max(hold, -p)` |
| [122 Stock II](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/) | Unlimited trades: two modes, hold and free |
| [714 Stock with Fee](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/) | Subtract the fee when you sell |
| [123 Stock III](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/) and [188 Stock IV](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/) | At most k trades. The mode becomes (trade number, hold or free) |

## Level 8: interval

**Kernel.** The smaller problems are ranges inside your range. For [312 Burst Balloons](https://leetcode.com/problems/burst-balloons/), dp\[i\]\[j\] is the most coins from bursting everything strictly between i and j. Choose which balloon k is burst **last**.

**Recursion with memo.** Let a be nums with a virtual balloon of value 1 added at each end. Call it with `coins(a, 0, n + 1, new Integer[n + 2][n + 2])`.

```java
int coins(int[] a, int i, int j, Integer[][] memo) {
    if (i + 1 == j) return 0;                               // nothing between them
    if (memo[i][j] != null) return memo[i][j];
    int best = 0;
    for (int k = i + 1; k < j; k++)                         // k = the LAST balloon burst
        best = Math.max(best,
                coins(a, i, k, memo) + a[i] * a[k] * a[j] + coins(a, k, j, memo));
    return memo[i][j] = best;
}
```

This is the level where the memo helps most. You do not have to think about filling by range length, because the recursion always asks for shorter ranges.

**Table.**

```java
// a = nums with a virtual balloon of value 1 added at each end
for (int len = 2; len <= n + 1; len++) {            // short ranges first
    for (int i = 0; i + len <= n + 1; i++) {
        int j = i + len;
        for (int k = i + 1; k < j; k++)
            dp[i][j] = Math.max(dp[i][j],
                                dp[i][k] + a[i] * a[k] * a[j] + dp[k][j]);
    }
}
return dp[0][n + 1];
```

Why last and not first? If k goes first, its two sides become neighbours and affect each other. If k goes last, both sides are already gone, so they are independent, and k’s neighbours are exactly i and j.

**What got harder than level 7.** Until now the last step was at the end of the input. Here it is somewhere in the middle, so you try every split. Going row by row from the top also breaks: dp\[i\]\[j\] needs dp\[k\]\[j\] from a lower row. Fill by range length instead. Time is O(n³).

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [516 Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/) | No split. Equal ends give `dp[i+1][j-1] + 2`, otherwise drop one end. O(n²), and the best warm-up |
| Matrix Chain Multiplication (classic) | min instead of max. k is the last multiplication |
| [1547 Minimum Cost to Cut a Stick](https://leetcode.com/problems/minimum-cost-to-cut-a-stick/) | Sort the cuts and add both ends. The cost of a cut is the length of the range, and k is the **first** cut |
| [877 Stone Game](https://leetcode.com/problems/stone-game/) | Two players: `max(p[i] - dp[i+1][j], p[j] - dp[i][j-1])`, because the opponent plays next |

## Level 9: tree

**Kernel.** The smaller problems are the subtrees. Solve the children first, then combine them at the parent. In [337 House Robber III](https://leetcode.com/problems/house-robber-iii/), each node returns two answers: the best if it is skipped, and the best if it is robbed.

**Recursion with memo.** The key is a node, not a number, so the memo is a map, one per mode. Call it with `best(root, true, new HashMap<>(), new HashMap<>())`.

```java
int best(TreeNode node, boolean mayRob,
         Map<TreeNode, Integer> free, Map<TreeNode, Integer> blocked) {
    if (node == null) return 0;
    Map<TreeNode, Integer> memo = mayRob ? free : blocked;
    if (memo.containsKey(node)) return memo.get(node);
    int result = best(node.left, true, free, blocked)       // skip this node
               + best(node.right, true, free, blocked);
    if (mayRob)                                             // rob it, children are blocked
        result = Math.max(result, node.val
                + best(node.left, false, free, blocked)
                + best(node.right, false, free, blocked));
    memo.put(node, result);
    return result;
}
```

**Recursion without a memo.** Return the answers for both modes together. Each node is then visited once, nothing repeats, and the maps disappear. This is the version to give in an interview.

```java
int[] rob(TreeNode node) {                          // returns {skip, take}
    if (node == null) return new int[] {0, 0};
    int[] l = rob(node.left), r = rob(node.right);
    int skip = Math.max(l[0], l[1]) + Math.max(r[0], r[1]);
    int take = node.val + l[0] + r[0];              // children must be skipped
    return new int[] {skip, take};
}
```

This is level 1’s problem with level 7’s modes on a new shape.

**What got harder than level 8.** There is no index and often no table. Post-order recursion is the fill order, and each call returns its part of the table. You also combine **several** smaller answers at once. Time is O(n), so the difficulty is in the thinking, not the cost.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| [543 Diameter of Binary Tree](https://leetcode.com/problems/diameter-of-binary-tree/) | Return one arm to the parent, but record left + right as a candidate answer |
| [124 Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/) | Diameter with values. Drop an arm if it is negative |
| [968 Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/) | Three modes: covered, has a camera, still needs cover |
| [834 Sum of Distances in Tree](https://leetcode.com/problems/sum-of-distances-in-tree/) | An answer for every node as root. One pass up, then one pass down that moves the root (rerooting) |

## Level 10: bitmask

**Kernel.** Sometimes the only honest description of the past is “exactly these items are used”. Store that set in the bits of an int. In the Travelling Salesman problem, dp\[mask\]\[last\] is the cheapest route that has visited the cities in mask and stands at last.

**Recursion with memo.** Here finish(mask, last) is the cheapest way to visit the **remaining** cities and return to city 0. Call it with `finish(d, 1, 0, new Integer[1 << n][n])`.

```java
int finish(int[][] d, int mask, int last, Integer[][] memo) {
    int n = d.length;
    if (mask == (1 << n) - 1) return d[last][0];            // all visited, go home
    if (memo[mask][last] != null) return memo[mask][last];
    int best = Integer.MAX_VALUE;
    for (int next = 0; next < n; next++)
        if ((mask & (1 << next)) == 0)                      // not visited yet
            best = Math.min(best,
                    d[last][next] + finish(d, mask | (1 << next), next, memo));
    return memo[mask][last] = best;
}
```

The memo looks at the road ahead, while the table below stores the road behind. So the table still has to add the trip home at the end: the answer is the smallest `dp[full][last] + d[last][0]`.

**Table.**

```java
dp[1][0] = 0;                                       // all other cells start at "infinity"
for (int mask = 1; mask <= full; mask++)
    for (int last = 0; last < n; last++) {
        if (dp[mask][last] == inf) continue;
        for (int next = 0; next < n; next++) {
            if ((mask & (1 << next)) != 0) continue;        // already visited
            int bigger = mask | (1 << next);
            dp[bigger][next] = Math.min(dp[bigger][next],
                                        dp[mask][last] + d[last][next]);
        }
    }
```

Adding a city always makes the number larger, so counting mask upwards is a valid fill order.

**What got harder than level 9.** The state itself is exponential. With 20 cities there are about 20 million states and 400 million steps, so this works only for small n. That is still far better than trying all 19! routes. A limit such as n ≤ 15 in the problem statement is the usual hint.

**Variants usually asked**

| Problem | What changes in the kernel |
| --- | --- |
| Assignment problem (classic) | The number of set bits tells you whose turn it is, so `last` disappears |
| [698 Partition to K Equal Sum Subsets](https://leetcode.com/problems/partition-to-k-equal-sum-subsets/) | dp\[mask\] is how full the current bucket is |
| [847 Shortest Path Visiting All Nodes](https://leetcode.com/problems/shortest-path-visiting-all-nodes/) | Same state, but nodes can repeat and every edge costs 1, so use BFS |
| [464 Can I Win](https://leetcode.com/problems/can-i-win/) | A game on a set. The running total follows from the mask, so it stays out of the state |

## Which level is this problem?

| The problem says | Start with |
| --- | --- |
| Neighbours in a row, a step of 1 or 2 | Level 1 |
| Move right or down in a matrix | Level 2 |
| Pick a subset, split in two groups, each item once | Level 3 |
| Unlimited supply, fewest or how many ways to make a total | Level 4 |
| Longest chain where each item must fit the one before | Level 5 |
| Two strings, match or transform | Level 6 |
| Buy, sell, wait, or “cannot do X right after Y” | Level 7 |
| The best run of neighbours | Level 7 |
| Merge, cut, burst or remove from the middle | Level 8 |
| A binary tree, or a graph without cycles | Level 9 |
| n ≤ 20 and every item must be used or visited | Level 10 |

## How to practise

Work through one level at a time, and do not open the Java until you have tried.

1. Write the state as one full sentence.
2. Write the plain recursion and run it on a tiny input.
3. Add the memo, then turn it into a table.
4. Solve two variants and say aloud which part of the kernel changed.
5. The next day, write the level’s main solution again from an empty file.

The Java has one file per level, `Level01FixedLookback.java` to `Level10Bitmask.java`, with the main solution both ways (memo and table) and every variant above. The sum of level 1 needs no memo, so there House Robber shows both ways. `Check.java` compares each one with a slow brute-force search on random inputs. They are in the `java` folder. Run it there after you change something:

```bash
javac *.java && java Check
```
