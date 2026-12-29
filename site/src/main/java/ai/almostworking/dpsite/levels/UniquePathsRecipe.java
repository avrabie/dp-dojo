package ai.almostworking.dpsite.levels;

/** The Unique Paths lesson. */
final class UniquePathsRecipe {
    static final Recipe LESSON = new Recipe("unique-paths", "Unique Paths", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int m = 3, n = 7;
                    System.out.println("Unique Paths: " + new Solution().uniquePaths(m, n));
                }

                public int uniquePaths(int m, int n) {
            todo2|        // TODO step 2: create the memo, and give it to f
            todo2|        return f(m, n, 0, 0);
            done2|        int[][] dp = new int[m][n];
            done2|        for (int[] row : dp) Arrays.fill(row, -1);
            done2|        return f(m, n, 0, 0, dp);
                }

                // The number of walks from row i, column j to the goal
            todo2|    public int f(int m, int n, int i, int j) {
            done2|    public int f(int m, int n, int i, int j, int[][] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i >= m || j >= n) return 0;
            done1|        if (i == m - 1 && j == n - 1) return 1;
            done2|        if (dp[i][j] != -1) return dp[i][j];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo2|        // TODO step 2: remember the answer
            done0 todo2|        return f(m, n, i, j + 1) + f(m, n, i + 1, j);
            done2|        return dp[i][j] = f(m, n, i, j + 1, dp) + f(m, n, i + 1, j, dp);
                }
            }
            """)
            .trust(0, "f(3, 7, 0, 0)", 28, "`f` asks two cells: the one to the right and the one below. What did you do with their answers in your formula?", "f(3, 7, 0, 1)", 21, "f(3, 7, 1, 0)", 7)
            .probe(1, "f(3, 7, 2, 6)", 1, "On the goal", "The robot has arrived. How many walks did it just finish?")
            .probe(1, "f(3, 7, 3, 6)", 0, "Below the grid", "No walk goes through a place outside the grid. The last row is `m - 1`.")
            .probe(1, "f(3, 7, 2, 7)", 0, "Right of the grid", "No walk goes through a place outside the grid. The last column is `n - 1`.")
            .solves("uniquePaths(3, 7)", 28)
            .solves("uniquePaths(2, 3)", 3)
            .solves("uniquePaths(3, 2)", 3)
            .solves("uniquePaths(1, 5)", 1)
            .solves("uniquePaths(1, 1)", 1)
            .otherwise("Ask both neighbours, the one to the right and the one below. Every walk starts with one of these two moves.")
            .before(1, "`f` asks the right two cells and adds their answers. But it never stops asking.")
            .before(2, "You count every walk.")
            .memo("new int[3][7]", "f(3, 7, 0, 0)")
            .large("uniquePaths(17, 18)", 1166803110, "a grid of 17 by 18", "")
            .mistake(1, "i >= m || j >= n", "i >= n || j >= m", "i>=n|j>=m", "Rows and columns are mixed up. `i` is a row and there are `m` rows. `j` is a column and there are `n` columns.")
            .mistake(1, "i >= m || j >= n", "i >= m && j >= n", "i>=m&&j>=n", "One step too far is enough to be outside: below the grid or right of it.")
            .mistake(1, "j == n - 1) return 1", "j == n - 1) return 0", "n-1\\)\\{?return0", "The robot moves no more, but it did arrive. That is one finished walk. With 0 here, there is nothing to count anywhere.")
            .mistake(1, "i == m - 1 && j == n - 1", "i == m && j == n", "i==m&&j==n", "We count from 0, so the goal is in row `m - 1` and column `n - 1`.")
            .mistake(0, "f(m, n, i, j + 1) + f(m, n, i + 1, j)", "f(m, n, i + 1, j + 1)", "i\\+1,j\\+1", "Right and down at once are two moves. Change only one of `i` and `j` in each call.")
            .mistake(0, "f(m, n, i, j + 1) + f(m, n, i + 1, j)", "Math.max(f(m, n, i, j + 1), f(m, n, i + 1, j))", "Math\\.(max|min)", "You keep one of the two answers. But we don't look for the best walk, we count all of them.")
            .mistake(0, "return f(m, n, i, j + 1)", "return 1 + f(m, n, i, j + 1)", "return1\\+|\\)\\+1;", "You count the steps too. A step is not a new walk. Only an arrival counts.");

    private UniquePathsRecipe() { }
}
