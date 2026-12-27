# Largest Divisible Subset, one small step at a time

In this lesson you write the whole solution yourself. Each step adds one piece, tells you exactly what your program should print, and helps you when it prints something else.

- **Problem:** [LeetCode 368, Largest Divisible Subset](https://leetcode.com/problems/largest-divisible-subset/)
- **You need:** Java, and the idea behind [Longest Increasing Subsequence](01-longest-increasing-subsequence.md)
- **Starter code:** [LargestDivisibleSubsetStarter.java](../java/lessons/LargestDivisibleSubsetStarter.java)

**How to use the hints.** They are hidden. Try first, open one hint, then try again. Open the solution of a step only when your own version works, or when you have been stuck for ten minutes.

## The problem

You get an array of different positive numbers. Find the largest group in which, for **every pair**, one number divides the other.

For `[4, 8, 1, 9, 2, 3]` the answer is `[1, 2, 4, 8]`. Take any two of them, such as 2 and 8, and one divides the other. You can't add 3, because 3 and 4 don't divide each other. The order of the answer doesn't matter.

## The picture

These three rows are the whole solution. You will build them one at a time, and print them after every change.

```
index:     0   1   2   3   4   5
nums:      1   2   3   4   8   9
len:       1   2   2   3   4   3
parent:   -1   0   0   1   3   2
```

- **nums** is the input, sorted.
- **len** says how long the best chain is that ends at each number.
- **parent** says which index each number follows in that chain. -1 means nobody.

Before you write any code, use the picture by hand. Find the largest `len`. It is 4, at index 4, which is the number 8. Now follow the parents: index 4 → 3 → 1 → 0 → stop. Read the numbers on the way: 8, 4, 2, 1. That is the answer.

If you can do this with your finger, you already understand the algorithm. The rest is teaching it to Java.

## Two questions to think about first

**Question 1.** Does the order of the input matter?

<details>
<summary>Answer</summary>

No. We are looking for a group, and a group has no order. So we may rearrange the numbers in any way that helps us. After sorting, a number can only be divisible by numbers **before** it.

</details>

**Question 2.** The rule is about every pair. When 8 wants to join the sorted chain 1, 2, 4, must it check all three numbers?

<details>
<summary>Answer</summary>

No, only the last one. 8 is divisible by 4. And 4 is divisible by 2 and by 1, because it was allowed to join earlier. So 8 is divisible by all of them.

This is the key idea of the problem. "Every pair" becomes "only the number just before me", and that is a chain, like in Longest Increasing Subsequence.

</details>

## The skeleton

The solution is four moves: **sort, fill, find the end, walk back.**

```java
static List<Integer> largestDivisibleSubset(int[] nums) {
    // step 0: sort

    int[] len = new int[nums.length];
    int[] parent = new int[nums.length];
    for (int i = 0; i < nums.length; i++) f(nums, i, len, parent);   // steps 1 and 2

    show("nums", nums);
    show("len", len);
    show("parent", parent);

    int index = indexOfBest(len);                                    // step 3
    return walkBack(nums, parent, index);                            // step 4
}
```

The starter file has all of this, plus `show`, which prints a row with its columns lined up. Run it now. It works, but the rows are empty:

```
nums:      4   8   1   9   2   3
len:       0   0   0   0   0   0
parent:    0   0   0   0   0   0
answer: []
```

## Step 0: sort

Add one line at the top of `largestDivisibleSubset`.

**You should see**

```
nums:      1   2   3   4   8   9
```

<details>
<summary>Solution</summary>

```java
Arrays.sort(nums);
```

</details>

## Step 1: fill `len`

Write the part of `f` that fills `len[i]`. Leave `parent` alone for now.

Imagine that each number is a person in a line. Person i asks everyone before them: "May I follow you? And how long is your chain?" They take the best offer and add 1 for themselves.

**You should see** (ignore the `parent` row for now)

```
len:       1   2   2   3   4   3
```

<details>
<summary>Hint 1: the shape</summary>

It is the same `f` as in Longest Increasing Subsequence: j goes from 0 up to, but not including, i. Only the question inside the `if` changes.

</details>

<details>
<summary>Hint 2: the question</summary>

i may follow j when `nums[i]` is divisible by `nums[j]`, so the division leaves no remainder. In Java, `%` gives the remainder: `8 % 4` is 0, and `9 % 4` is 1.

</details>

<details>
<summary>Hint 3: how 8 finds its answer</summary>

| nums[j] | May 8 follow? | len[j] + 1 | Best so far |
| --- | --- | --- | --- |
| start | | | 1 |
| 1 | yes | 2 | 2 |
| 2 | yes | 3 | 3 |
| 3 | no | | 3 |
| 4 | yes | 4 | 4 |

</details>

**If you see something else**

| `len` row | What is probably wrong |
| --- | --- |
| `0 0 0 0 0 0` | Your best starts at 0, so everyone copies a zero. A number alone is already a chain of length 1 |
| `0 1 1 2 3 2` | Again, your best starts at 0. Every answer is one too small |
| `1 1 1 1 1 1` | You compare `len[j]` but store `len[j] + 1`. Compare the same value that you store. Or you wrote `nums[j] % nums[i]`, the wrong way round |
| `1 2 1 2 2 2` | The array isn't sorted |

<details>
<summary>Solution</summary>

```java
static void f(int[] nums, int i, int[] len, int[] parent) {
    int maxLen = 1;
    for (int j = 0; j < i; j++) {
        if (nums[i] % nums[j] == 0) {
            if (len[j] + 1 > maxLen) {
                maxLen = len[j] + 1;
            }
        }
    }
    len[i] = maxLen;
}
```

</details>

## Step 2: fill `parent`

Now 8 knows that its chain has length 4, but it has forgotten that it followed 4. Save the **index** of the number you follow in `parent[i]`, or -1 if you follow nobody. It takes two small lines.

**You should see**

```
nums:      1   2   3   4   8   9
len:       1   2   2   3   4   3
parent:   -1   0   0   1   3   2
```

Then change the input to `{1, 2, 4, 5, 20}` and check this one too:

```
nums:      1   2   4   5  20
len:       1   2   3   2   4
parent:   -1   0   1   0   2
```

<details>
<summary>Hint 1</summary>

Before the loop, i hasn't followed anybody yet. What should `parent[i]` be?

</details>

<details>
<summary>Hint 2</summary>

There is exactly one moment when i finds a better number to follow: when `maxLen` changes. Update `parent[i]` at that same moment.

</details>

**If you see something else**

| `parent` row | What is probably wrong |
| --- | --- |
| `0 0 0 1 3 2` | You never set -1, so 1 seems to follow itself. Step 4 will then run forever |
| `-1 1 1 2 4 3` | You saved the value `nums[j]`. Save the index `j` |
| Second input gives `-1 0 1 0 3` | You update `parent` for every number that divides, not only for a better one. Check your `{ }`: without them, an `if` controls only one line |

The last mistake doesn't show with the first input. That is why there are two.

<details>
<summary>Solution</summary>

```java
static void f(int[] nums, int i, int[] len, int[] parent) {
    int maxLen = 1;
    parent[i] = -1;
    for (int j = 0; j < i; j++) {
        if (nums[i] % nums[j] == 0) {
            if (len[j] + 1 > maxLen) {
                maxLen = len[j] + 1;
                parent[i] = j;
            }
        }
    }
    len[i] = maxLen;
}
```

</details>

## Step 3: find where the longest chain ends

Change the input back to `{4, 8, 1, 9, 2, 3}`. Write `indexOfBest`, which returns the **index** of the largest value in `len`.

Print the index to check it. **You should see** `4`.

<details>
<summary>Hint</summary>

Keep two variables: the largest length so far, and the index where you saw it. Change them together.

</details>

<details>
<summary>Why not just use the last index?</summary>

The longest chain can end anywhere. Here the last number is 9, and its chain has length 3. The longest one ends at 8.

</details>

<details>
<summary>Solution</summary>

```java
static int indexOfBest(int[] len) {
    int maxLen = 0;
    int maxIndex = 0;
    for (int i = 0; i < len.length; i++) {
        if (len[i] > maxLen) {
            maxLen = len[i];
            maxIndex = i;
        }
    }
    return maxIndex;
}
```

</details>

## Step 4: walk back

Now teach Java what your finger did at the start: begin at `index`, collect the number, go to its parent, and stop at -1.

**You should see**

```
answer: [1, 2, 4, 8]
```

`[8, 4, 2, 1]` is correct too, because any order is accepted.

<details>
<summary>Hint 1: with a loop</summary>

While `index` is not -1: add `nums[index]` to the list, then set `index` to `parent[index]`.

</details>

<details>
<summary>Hint 2: with recursion</summary>

The chain that ends at `index` is the chain that ends at `parent[index]`, plus `nums[index]`. What is the chain when `index` is -1?

</details>

**If you get a StackOverflowError or an endless loop**, look at your `parent` row. The first value must be -1, and all the others must be smaller than their own index.

<details>
<summary>Solution with a loop</summary>

```java
static List<Integer> walkBack(int[] nums, int[] parent, int index) {
    List<Integer> result = new ArrayList<>();
    while (index != -1) {
        result.add(nums[index]);
        index = parent[index];
    }
    return result;
}
```

</details>

<details>
<summary>Solution with recursion</summary>

```java
static List<Integer> walkBack(int[] nums, int[] parent, int index) {
    if (index == -1) return new ArrayList<>();
    List<Integer> result = walkBack(nums, parent, parent[index]);
    result.add(nums[index]);
    return result;
}
```

This version adds each number after the recursive call returns, so the list comes out from small to large.

</details>

## Test yourself on paper

Fill in the two rows for this input without running anything. Then check with your program.

```
index:     0   1   2   3   4   5   6   7
nums:      2   3   4   8   9  12  27  81
len:       ?   ?   ?   ?   ?   ?   ?   ?
parent:    ?   ?   ?   ?   ?   ?   ?   ?
```

<details>
<summary>Answer</summary>

```
len:       1   1   2   3   2   3   3   4
parent:   -1  -1   0   2   1   2   4   6
```

The longest chain ends at 81, and the answer is `[3, 9, 27, 81]`. There is no 1 this time, so both 2 and 3 start a chain of their own.

</details>

## Submit it

LeetCode calls the method `public List<Integer> largestDivisibleSubset(int[] nums)`. Keep the sort inside that method, not in `main`, and remove the `show` lines.

The cost is O(n²) time, because each number looks at every number before it, and O(n) extra memory.

## What to take with you

1. **Look for a chain.** Sorting turned "every pair" into "only the number before me".
2. **The state is "the best chain that ends at i".** It is the same as in Longest Increasing Subsequence.
3. **To return the solution and not only its size, remember your choices.** A `parent` array and a walk back work in many other DP problems.
4. **Print your arrays.** The rows show you where the idea and the code are different.

**Try next:** use the same `parent` array to print the actual sequence in [Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/), not just its length.

## For teachers

- Start with the picture and let students find the answer by hand before they see code. The code then has a purpose.
- Let students run the starter first, so that everyone begins with a program that works.
- Expect the most trouble in step 1: starting at 0, and comparing `len[j]` while storing `len[j] + 1`.
- Ask students to say what they expect to see before each run. A wrong guess teaches more than a right output.
