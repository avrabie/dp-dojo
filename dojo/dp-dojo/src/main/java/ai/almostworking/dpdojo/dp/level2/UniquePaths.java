package ai.almostworking.dpdojo.dp.level2;

import java.util.Arrays;

public class UniquePaths {

    static void main() {
        int m = 3, n = 7;
        System.out.println("Unique Paths: " + new UniquePaths().uniquePaths(m, n));
    }

    public int uniquePaths(int m, int n) {
        int dp[][] = new int[m][n];
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }
        return f(m, n, 0, 0, dp);

    }

    public int f(int m, int n, int i, int j, int[][] dp) {
        if (i >= m || j >= n) return 0;
        if (i == m - 1 && j == n - 1) return 1;
        if (dp[i][j] != -1) return dp[i][j];

        return dp[i][j] = f(m, n, i, j + 1, dp) + f(m, n, i + 1, j, dp);

    }

}
