# Longest Increasing Subsequence: the intuition

- **Problem:** [LeetCode 300, Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/)
- **Tested code:** [Level05Lis.java](../java/Level05Lis.java)

## The problem

2, 4, 7, 9 is an increasing sequence. In this problem it is hidden inside a longer array. You may skip numbers, but you can't reorder them.

`[2, 8, 4, 7, 1, 9]` → skip 8 and 1 → `2, 4, 7, 9`, so the answer is 4.

## People in a line

Imagine that each number is a person in a line, and each one can answer only one question: *"How long is the longest increasing chain that ends with me?"*

Ask the last person, 9. They think: "I am the end of the chain. Who could stand just before me? Anyone earlier who is smaller. I'll ask each of them the same question, take the best answer, and add 1 for myself."

That is the whole recursion:

| Number | Whom can I follow? | Answer |
| --- | --- | --- |
| 2 | nobody | 1 |
| 8 | 2 | 1 + 1 = 2 |
| 4 | 2 (not 8, it is bigger) | 1 + 1 = 2 |
| 7 | 2 or 4, and 4 is better | 2 + 1 = 3 |
| 1 | nobody before it is smaller | 1 |
| 9 | anyone, and 7 is the best | 3 + 1 = 4 |

## The recursion in Java

```java
int endingAt(int[] a, int i) {
    int best = 1;                          // just me, alone
    for (int j = 0; j < i; j++)            // everyone before me
        if (a[j] < a[i])                   // smaller, so I can follow them
            best = Math.max(best, endingAt(a, j) + 1);
    return best;
}
```

Don't try to follow every call in your head. Trust that `endingAt(a, j)` is right for j, and check only the "+ 1 for me" step. It always stops, because j is always before i.

The longest chain might not end at the last number, so ask everyone and keep the biggest answer.

## Add the memo

7 and 9 both ask 4 the same question. With a memo, 4 writes its answer down the first time.

```java
int lengthOfLIS(int[] a) {
    Integer[] memo = new Integer[a.length];
    int best = 0;
    for (int i = 0; i < a.length; i++) best = Math.max(best, endingAt(a, i, memo));
    return best;
}

int endingAt(int[] a, int i, Integer[] memo) {
    if (memo[i] != null) return memo[i];
    int best = 1;
    for (int j = 0; j < i; j++)
        if (a[j] < a[i]) best = Math.max(best, endingAt(a, j, memo) + 1);
    return memo[i] = best;
}
```

## Try it

What does each number answer in `[3, 1, 5, 2, 6]`?

<details>
<summary>Answer</summary>

`1, 1, 2, 2, 3`. The longest chains have length 3, for example `3, 5, 6`.

</details>

**Next:** [Number of Longest Increasing Subsequence](02-number-of-lis.md)
