# Number of Longest Increasing Subsequence: count the chains

- **Problem:** [LeetCode 673, Number of Longest Increasing Subsequence](https://leetcode.com/problems/number-of-longest-increasing-subsequence/)
- **Before this:** [Longest Increasing Subsequence](01-longest-increasing-subsequence.md)
- **Finished code:** [NumberOfLis.java](../java/lessons/NumberOfLis.java)

## Two questions per person

It is the same line of people, but now each one answers two questions:

1. How long is the longest chain that ends with me? (**length**)
2. How many chains of that length end with me? (**count**)

For `[1, 3, 5, 4, 7]`:

| Number | Length | Count | Why |
| --- | --- | --- | --- |
| 1 | 1 | 1 | nobody before it |
| 3 | 2 | 1 | follows 1 |
| 5 | 3 | 1 | follows 3 |
| 4 | 3 | 1 | follows 3 (5 is bigger) |
| 7 | 4 | 2 | follows 5 or 4 |

The two chains are `1, 3, 5, 7` and `1, 3, 4, 7`, so the answer is 2.

## The one new idea

When j offers you a chain:

- **Longer than what you had:** forget your count and take j's count.
- **The same length:** add j's count to yours.
- **Shorter:** ignore it.

Why j's count, and not 1? If 2 chains end at j and you put yourself at the end of both, there are still 2 chains. When you extend a smaller answer, you take **all** of its ways.

## The code

```java
static void f(int[] nums, int i, int[][] dp) {       // dp[i] = {length, count}
    int best = 1, total = 1;
    for (int j = 0; j < i; j++) {
        if (nums[i] > nums[j]) {
            if (dp[j][0] + 1 > best) { best = dp[j][0] + 1; total = dp[j][1]; }
            else if (dp[j][0] + 1 == best) total += dp[j][1];
        }
    }
    dp[i][0] = best;
    dp[i][1] = total;
}
```

At the end, use the same rule on the whole array, because several numbers can tie for the longest chain:

```java
int best = 0, total = 0;
for (int i = 0; i < nums.length; i++) {
    if (dp[i][0] > best) { best = dp[i][0]; total = dp[i][1]; }   // longer: start over
    else if (dp[i][0] == best) total += dp[i][1];                 // tie: add
}
return total;
```

## Tests that catch the usual mistakes

| Input | Correct | The mistake it catches |
| --- | --- | --- |
| `[2,2,2,2,2]` | 5 | Returning the count of one number instead of adding up the ties |
| `[2,1,3,4]` | 2 | `count = 1` where it should take j's count |
| `[1,2,4,3,5,4,7,2]` | 3 | The same `count = 1` mistake, hidden deeper in the array |
| `[1,1,1,2,2,2,3,3,3]` | 27 | `count++` in `f` (gives 15), or `total++` in the final loop (gives 11), instead of adding the whole count |

**Next:** [Largest Divisible Subset](03-largest-divisible-subset.md)
