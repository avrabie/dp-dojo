package ai.almostworking.dpdojo.dp.level2;

import java.util.Arrays;


public class MaximumSquareFill {
    static void main() {
        char[][] matrix = {
                {'1', '0', '1', '0', '0'},
                {'1', '0', '1', '1', '1'},
                {'1', '1', '1', '1', '1'},
                {'1', '0', '1', '1', '1'}
        };

        System.out.println("Maximal Square: " + new MaximumSquareFill().maximalSquare(matrix));

    }

    public int maximalSquare(char[][] matrix) {
        int dp[][] = new int[matrix.length ][matrix[0].length];
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }
        int size = f(matrix, 0, 0, dp);

        printMatrix(dp);
        int maxSize = maxSize(dp);
        return maxSize * maxSize;
    }

    private int maxSize(int[][] dp) {
        int max = 0;
        for(int[] arr : dp) {
            for(int val : arr) {
                max = Math.max(max, val);
            }
        }
        return max;
    }

    private int f(char[][] matrix, int i, int j, int[][] dp) {
        if (i >= matrix.length || j >= matrix[0].length) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        int down = f(matrix, i + 1, j, dp);
        int right = f(matrix, i, j + 1, dp);
        int diagonal = f(matrix, i + 1, j + 1, dp);
        if (matrix[i][j] == '0') { return dp[i][j] = 0; }
        return dp[i][j] = 1 + Math.min(down, Math.min(right, diagonal));
    }

    private void printMatrix(int[][] dp) {
        for (int[] row : dp) {
            System.out.println(Arrays.toString(row));
        }
    }
}
