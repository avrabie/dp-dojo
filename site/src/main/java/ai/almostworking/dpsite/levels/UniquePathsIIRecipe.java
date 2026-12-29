package ai.almostworking.dpsite.levels;

/** The Unique Paths II lesson. */
final class UniquePathsIIRecipe {
    private static final String GRID = "new int[][]{{0, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 0, 0}}";

    static final Recipe LESSON = new Recipe("unique-paths-ii", "Unique Paths II", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[][] obstacleGrid = {
                            {0, 0, 0, 0},
                            {0, 1, 0, 0},
                            {0, 0, 0, 0}
                    };
                    System.out.println("Unique Paths II: " + new Solution().uniquePathsWithObstacles(obstacleGrid));
                }

                public int uniquePathsWithObstacles(int[][] obstacleGrid) {
            todo2|        // TODO step 2: create the memo, and give it to f
            todo2|        return f(obstacleGrid, 0, 0);
            done2|        int[][] dp = new int[obstacleGrid.length][obstacleGrid[0].length];
            done2|        for (int[] row : dp) Arrays.fill(row, -1);
            done2|        return f(obstacleGrid, 0, 0, dp);
                }

                // The number of walks from row i, column j to the goal
            todo2|    public int f(int[][] grid, int i, int j) {
            done2|    public int f(int[][] grid, int i, int j, int[][] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i >= grid.length || j >= grid[0].length) return 0;
            done1|        if (grid[i][j] == 1) return 0;
            done1|        if (i == grid.length - 1 && j == grid[0].length - 1) return 1;
            done2|        if (dp[i][j] != -1) return dp[i][j];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo2|        // TODO step 2: remember the answer
            done0 todo2|        return f(grid, i + 1, j) + f(grid, i, j + 1);
            done2|        return dp[i][j] = f(grid, i + 1, j, dp) + f(grid, i, j + 1, dp);
                }
            }
            """)
            .formula(new FormulaMaker(3, 4)
                    .board((row, column) -> row == 2 && column == 3 ? "★" : row == 1 && column == 1 ? "✕" : "")
                    .at(0, 0, "i, j", "f(i, j)", "The robot stands on row `i`, column `j`. `f(i, j)` is the number of walks from there to the goal ★. There is a rock on ✕. What are the possibilities for the next move? Click the cells.")
                    .possibility(1, 0, "↓", 1, "f(i + 1, j)", "Down: the row becomes `i + 1`, and the column stays `j`.")
                    .possibility(0, 1, "→", 3, "f(i, j + 1)", "Right: the row stays `i`, and the column becomes `j + 1`.")
                    .allFound("Both cells are free, and there is no third move.")
                    .otherwise((row, column) -> row == 0 && column == 0 ? "The robot stands here now. Where can it be after one move?"
                            : row == 1 && column == 1 ? "That takes two moves, and there is a rock. Think only about the next move."
                            : "That is more than one move away. Think only about the next move. Somebody else solves the rest.")
                    .suppose("Suppose somebody already counted: 1 walk goes on from the cell below, and 3 from the right cell. How do you get the number for the robot’s cell?")
                    .wrongJoin("the larger one", "That gives 3. But then you forget the walk that starts with a move down. It reaches the goal too.")
                    .wrongJoin("add them, minus 1 for the rock", "That gives 3. But nobody counted a walk through the rock. The 1 and the 3 are only walks that arrive.")
                    .join("add them", "#  +  #", "1 + 3 = 4. Every walk starts with a move down or a move right, never with both. The rock changes nothing here.")
                    .wrongJoin("the smaller one", "That gives 1. But then you forget the 3 walks that start with a move to the right. They reach the goal too.")
                    .asks("Your formula always asks two more cells. Who can answer without asking anybody? A place outside the grid says 0, because no walk goes on from there. What do these two cells say?")
                    .stop("On the goal:", "f(goal)", 1, 0, 1)
                    .stop("On the rock:", "f(rock)", 0, 0, 1)
                    .fills(UniquePathsIIRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] == 0 && stops[1] == 0 ? "Every cell says 0. The robot arrives, but nobody counts it."
                            : stops[0] == 1 ? "The start says " + values[0][0] + ". Look at the cell left of the rock. It says " + values[1][0] + ", but there is only one walk from there. Where does the other one go?"
                            : "The goal says 0 and the rock says 1. Now it counts the robots that hit the rock, not the ones that arrived.")
                    .done("The start says 4. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Every free cell is the one below it plus the one to its right. The rock doesn’t ask anybody."))
            .trust(0, "f(" + GRID + ", 0, 0)", 4, "`f` asks two cells: the one below and the one to the right. What did you do with their answers in your formula?",
                    "f(" + GRID + ", 1, 0)", 1, "f(" + GRID + ", 0, 1)", 3)
            .probe(1, "f(" + GRID + ", 2, 3)", 1, "On the goal", "The robot has arrived. How many walks did it just finish?")
            .probe(1, "f(" + GRID + ", 1, 1)", 0, "On the rock", "The robot can’t stand here, so no walk goes on. A rock is a 1 in the grid.")
            .probe(1, "f(" + GRID + ", 3, 3)", 0, "Below the grid", "No walk goes through a place outside the grid. The last row is `grid.length - 1`.")
            .probe(1, "f(" + GRID + ", 2, 4)", 0, "Right of the grid", "No walk goes through a place outside the grid. The last column is `grid[0].length - 1`.")
            .solves("uniquePathsWithObstacles(" + GRID + ")", 4)
            .solves("uniquePathsWithObstacles(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}})", 2)
            .solves("uniquePathsWithObstacles(new int[][]{{0, 1}, {0, 0}})", 1)
            .solves("uniquePathsWithObstacles(new int[][]{{0, 0, 1, 0}})", 0)
            .solves("uniquePathsWithObstacles(new int[][]{{0, 0}, {0, 1}})", 0)
            .solves("uniquePathsWithObstacles(new int[][]{{1}})", 0)
            .solves("uniquePathsWithObstacles(new int[][]{{0}})", 1)
            .otherwise("Ask both neighbours, the one below and the one to the right. A place outside the grid and a rock both say 0.")
            .before(1, "`f` asks the right two cells and adds their answers. But it never stops asking.")
            .before(2, "You count every walk, and no robot hits a rock.")
            .memo("new int[3][4]", "f(" + GRID + ", 0, 0)")
            .large("uniquePathsWithObstacles(new int[17][18])", 1166803110, "a grid of 17 by 18 without rocks", "")
            .large("uniquePathsWithObstacles(" + rockOnTheGoal(30, 30) + ")", 0, "a grid of 30 by 30 with a rock on the goal",
                    "Here every cell has 0 walks. So 0 is a real answer, and it can’t also mean “not solved yet”.")
            .mistake(1, "if (grid[i][j] == 1) return 0;\n        if (i == grid.length - 1 && j == grid[0].length - 1) return 1;",
                    "if (i == grid.length - 1 && j == grid[0].length - 1) return 1;\n        if (grid[i][j] == 1) return 0;",
                    "return1;\\}?if\\(grid\\[i\\]\\[j\\]==1", "The rock can lie on the goal. Then nobody arrives. So which question comes first: is it a rock, or is it the goal?")
            .mistake(1, "if (i >= grid.length || j >= grid[0].length) return 0;\n        if (grid[i][j] == 1) return 0;",
                    "if (grid[i][j] == 1) return 0;\n        if (i >= grid.length || j >= grid[0].length) return 0;",
                    "grid\\[i\\]\\[j\\]==1.*i>=grid\\.length", "You look for a rock outside the grid, and there is no cell to look at. First ask if the place is in the grid.")
            .mistake(0, "grid[i][j] == 1) return 0", "grid[i][j] == 0) return 0", "grid\\[i\\]\\[j\\]==0\\)\\{?return0", "In this grid 0 is a free cell and 1 is a rock. You stop on the free ones.")
            .mistake(1, "i >= grid.length || j >= grid[0].length", "i >= grid[0].length || j >= grid.length", "i>=grid\\[0\\]\\.length|j>=grid\\.length", "Rows and columns are mixed up. `i` is a row, and `grid.length` is the number of rows. `j` is a column, and `grid[0].length` is the number of columns.")
            .mistake(1, "j == grid[0].length - 1) return 1", "j == grid[0].length - 1) return 0", "length-1\\)\\{?return0", "The robot moves no more, but it did arrive. That is one finished walk. With 0 here, there is nothing to count anywhere.")
            .mistake(0, "f(grid, i + 1, j) + f(grid, i, j + 1)", "Math.max(f(grid, i + 1, j), f(grid, i, j + 1))", "Math\\.(max|min)", "You keep one of the two answers. But we don't look for the best walk, we count all of them.");

    /** The student's formula for every cell, with their answers on the goal and on the rock. Outside is 0. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[3][4];
        for (int i = 2; i >= 0; i--) {
            for (int j = 3; j >= 0; j--) {
                f[i][j] = i == 2 && j == 3 ? stops[0]
                        : i == 1 && j == 1 ? stops[1]
                        : (i < 2 ? f[i + 1][j] : 0) + (j < 3 ? f[i][j + 1] : 0);
            }
        }
        return f;
    }

    /** The Java code of a grid whose only rock is on the goal, so every answer in it is 0. */
    private static String rockOnTheGoal(int rows, int columns) {
        int[][] grid = new int[rows][columns];
        grid[rows - 1][columns - 1] = 1;
        return "new int[][]" + java.util.Arrays.deepToString(grid).replace('[', '{').replace(']', '}');
    }

    private UniquePathsIIRecipe() { }
}
