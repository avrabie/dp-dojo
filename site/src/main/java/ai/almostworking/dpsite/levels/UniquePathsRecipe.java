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
            .formula(new FormulaMaker(3, 7)
                    .board((row, column) -> row == 2 && column == 6 ? "★" : "")
                    .at(1, 3, "i, j", "f(i, j)", "The robot stands on row `i`, column `j`. `f(i, j)` is the number of walks from there to the goal ★. What are the possibilities for the next move? Click the cells.")
                    .possibility(1, 4, "→", 3, "f(i, j + 1)", "Right: the row stays `i`, and the column becomes `j + 1`.")
                    .possibility(2, 3, "↓", 1, "f(i + 1, j)", "Down: the row becomes `i + 1`, and the column stays `j`.")
                    .allFound("Both can reach the goal, and there is no third one.")
                    .otherwise((row, column) -> row == 1 && column == 3 ? "The robot stands here now. Where can it be after one move?"
                            : row < 1 ? "The robot never goes up. It moves only right or down."
                            : column < 3 ? "The robot never goes left. It moves only right or down."
                            : row == 2 && column == 4 ? "That takes two moves. Which cell comes first on the way?"
                            : "That is more than one move away. Think only about the next move. Somebody else solves the rest.")
                    .suppose("Suppose somebody already counted: 3 walks go on from the right cell, and 1 from the cell below. How do you get the number for the robot’s cell?")
                    .wrongJoin("the larger one", "That gives 3. But then you forget the walk that starts with a move down. It reaches the goal too.")
                    .join("add them", "#  +  #", "3 + 1 = 4. Every walk starts with a move right or a move down, never with both. So you count each walk once.")
                    .wrongJoin("add them, plus 1 for my move", "That gives 5. But a move is not a new walk. It only makes each of these walks one step longer.")
                    .wrongJoin("the smaller one", "That gives 1. But then you forget the 3 walks that start with a move to the right. They reach the goal too.")
                    .asks("Your formula always asks two more cells. Who can answer without asking anybody? These two places. How many walks go on from each?")
                    .stop("On the goal:", "f(goal)", 1, 0, 1)
                    .stop("Outside the grid:", "f(outside)", 0, 0, 1)
                    .fills(UniquePathsRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] == 0 && stops[1] == 0 ? "Every cell says 0. The robot arrives, but nobody counts it."
                            : stops[0] == 1 ? "The start says " + values[0][0] + ". Look at the cell left of the goal. It says 2, but there is only one walk from there. Where does the other one go?"
                            : "The goal says 0. Now it counts the robots that fell out of the grid, not the ones that arrived.")
                    .done("The start says 28. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "The formula works for every cell. Each number is the one to its right plus the one below it."))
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

    /** The student's formula for every cell, with their answers on the goal and outside the grid. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[3][7];
        for (int i = 2; i >= 0; i--) {
            for (int j = 6; j >= 0; j--) {
                f[i][j] = i == 2 && j == 6 ? stops[0] : (j < 6 ? f[i][j + 1] : stops[1]) + (i < 2 ? f[i + 1][j] : stops[1]);
            }
        }
        return f;
    }

    private UniquePathsRecipe() { }
}
