package ai.almostworking.dpdojo.dp.level2;

import java.util.Arrays;

public class UniquePathsII {
    static void main() {
        int[][] obstacleGrid = {
                {0, 0, 0},
                {0, 1, 0},
                {0, 0, 0}
        };
        System.out.println("Unique Paths II: " + new UniquePathsII().uniquePathsWithObstacles(obstacleGrid));
    }

    public int uniquePathsWithObstacles(int[][] obstacleGrid) {
        int[][] dp = new int[obstacleGrid.length][obstacleGrid[0].length];
        for (int[] arr : dp) Arrays.fill(arr, -1);
        return f(obstacleGrid, 0, 0, dp);
    }

    public int f(int[][] grid, int i, int j, int[][] dp) {
        if (i >= grid.length || j >= grid[0].length) return 0;
        if (grid[i][j] == 1) return 0;
        if (i == grid.length - 1 && j == grid[0].length - 1) return 1;
        if (dp[i][j] != -1) return dp[i][j];

        return dp[i][j] = f(grid, i + 1, j, dp) + f(grid, i, j + 1, dp);

    }

}
