# Dynamic programming in Java

A course in 10 levels, plus step-by-step lessons to teach from.

## Lessons (level 5)

1. [Longest Increasing Subsequence: the intuition](lessons/01-longest-increasing-subsequence.md)
2. [Number of Longest Increasing Subsequence: count the chains](lessons/02-number-of-lis.md)
3. [Largest Divisible Subset, one small step at a time](lessons/03-largest-divisible-subset.md), with a starter file, hints and expected output for every step

## The course

[guide.md](guide.md) covers all 10 levels: the core idea, recursion with memo, the table, what got harder, and the usual variants.

## The Java

- `java/` has one file per level. `Check.java` compares every solution with a slow brute-force search:

  ```bash
  cd java && javac *.java && java Check
  ```

- `java/lessons/` has the starter and finished code for the lessons:

  ```bash
  cd java/lessons && java LargestDivisibleSubsetStarter.java
  ```

The files have no `package` line, so students can run them without a build tool.
