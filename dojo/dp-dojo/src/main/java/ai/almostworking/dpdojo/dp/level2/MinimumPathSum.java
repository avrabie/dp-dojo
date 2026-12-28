package ai.almostworking.dpdojo.dp.level2;

public class MinimumPathSum {
    // Leetcode 64. Minimum Path Sum
    // https://leetcode.com/problems/minimum-path-sum/
    public static void main(String[] args) {
        int[][] grid = {
                {1, 3, 1},
                {1, 5, 1},
                {4, 2, 1}
        };
        System.out.println("Minimum Path Sum: " + new MinimumPathSum().minPathSum(grid));
    }

    public int minPathSum(int[][] grid) {
        int[][] memo = new int[grid.length][grid[0].length];
        return f(grid, 0, 0, memo);

    }

    public int f(int[][] grid, int i, int j, int[][] memo) {
        if (i == grid.length - 1 && j == grid[0].length - 1) {
            return grid[i][j];
        }
        if (i >= grid.length || j >= grid[0].length) return 1_000_000;
        if (memo[i][j] != 0) return memo[i][j];
        int down = f(grid, i + 1, j, memo) + grid[i][j];
        int right = f(grid, i, j + 1, memo) + grid[i][j];
        return memo[i][j] = Math.min(down, right);
    }

}
