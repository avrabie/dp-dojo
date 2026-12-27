# 5. Two-Sequence DP (LCS / Edit Distance)

[← back to master](../master-dp.md)

## Idea
Two strings/arrays are walked with **two pointers** `i` and `j`. At each step compare `s1[i]` with `s2[j]`:
- **match** → advance both pointers;
- **no match** → try advancing one pointer or the other, keep the best.

## How to recognize it
- Two strings/arrays as input.
- "Longest common…", "minimum operations to convert A into B", "is A a subsequence of B / interleaving of…".

## Example A — Longest Common Subsequence
> Length of the longest subsequence common to `s1` and `s2`? (`"abcde"`, `"ace"` → 3)

- **State:** `lcs(i, j)` = LCS length of suffixes `s1[i..]` and `s2[j..]`.
- **Recurrence:**
  ```
  if s1[i] == s2[j]:  lcs(i, j) = 1 + lcs(i+1, j+1)
  else:               lcs(i, j) = max(lcs(i+1, j), lcs(i, j+1))
  ```
- **Base:** `lcs(n, _) = lcs(_, m) = 0` (one string is empty).

## Example B — Edit Distance
> Min insert/delete/replace operations to turn `s1` into `s2`?

- **State:** `ed(i, j)` = min ops to turn `s1[i..]` into `s2[j..]`.
- **Recurrence:**
  ```
  if s1[i] == s2[j]:  ed(i, j) = ed(i+1, j+1)                 // free
  else:               ed(i, j) = 1 + min( ed(i+1, j),          // delete s1[i]
                                           ed(i, j+1),          // insert s2[j]
                                           ed(i+1, j+1) )       // replace
  ```
- **Base:** `ed(n, j) = m - j` (insert the rest), `ed(i, m) = n - i` (delete the rest).

## Visual (LCS table for "abcde" vs "ace", bottom-up from the end)

```
        a  c  e  ""
   a    3  2  1  0
   b    2  2  1  0
   c    2  2  1  0
   d    1  1  1  0
   e    1  1  1  0
   ""   0  0  0  0
```

## Java

```java
import java.util.Arrays;

public class TwoSequences {

    // ---------- LCS: top-down ----------
    static String s1, s2;
    static int[][] memo;

    static int lcs(int i, int j) {
        if (i == s1.length() || j == s2.length()) return 0;   // one string empty
        if (memo[i][j] != -1) return memo[i][j];
        int res;
        if (s1.charAt(i) == s2.charAt(j)) res = 1 + lcs(i + 1, j + 1);
        else res = Math.max(lcs(i + 1, j), lcs(i, j + 1));
        return memo[i][j] = res;
    }

    // ---------- LCS: bottom-up ----------
    static int lcsTab(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];          // row n / column m = 0 (base)
        for (int i = n - 1; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                if (a.charAt(i) == b.charAt(j)) dp[i][j] = 1 + dp[i + 1][j + 1];
                else dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
            }
        }
        return dp[0][0];
    }

    // ---------- Edit Distance: bottom-up ----------
    static int editDistance(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][m] = n - i;   // delete rest of a
        for (int j = 0; j <= m; j++) dp[n][j] = m - j;   // insert rest of b
        for (int i = n - 1; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                if (a.charAt(i) == b.charAt(j)) dp[i][j] = dp[i + 1][j + 1];
                else dp[i][j] = 1 + Math.min(dp[i + 1][j + 1],
                                    Math.min(dp[i + 1][j], dp[i][j + 1]));
            }
        }
        return dp[0][0];
    }

    public static void main(String[] args) {
        s1 = "abcde";
        s2 = "ace";
        memo = new int[s1.length()][s2.length()];
        for (int[] row : memo) Arrays.fill(row, -1);
        System.out.println("LCS memo = " + lcs(0, 0));         // 3 ("ace")
        System.out.println("LCS tab  = " + lcsTab(s1, s2));    // 3

        System.out.println("Edit distance horse->ros = " + editDistance("horse", "ros")); // 3
    }
}
```

## Complexity
Time **O(n·m)**, space **O(n·m)** (can be reduced to **O(m)** keeping two rows).

## Practice next
Longest Palindromic Subsequence (LCS of `s` and `reverse(s)`) · Delete Operation for Two Strings · Distinct Subsequences · Shortest Common Supersequence
