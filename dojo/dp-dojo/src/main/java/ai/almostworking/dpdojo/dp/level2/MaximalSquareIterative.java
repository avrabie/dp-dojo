package ai.almostworking.dpdojo.dp.level2;

import java.util.Arrays;

// https://leetcode.com/problems/maximal-square/description/
// Given an m x n binary matrix filled with 0's and 1's, find the largest square containing only 1's and return its area.

public class MaximalSquareIterative {
    static void main() {
        char[][] matrix = {
                {'1', '0', '1', '0', '0'},
                {'1', '0', '1', '1', '1'},
                {'1', '1', '1', '1', '1'},
                {'1', '0', '0', '1', '0'}
        };
        System.out.println("Maximal Square: " + new MaximalSquareIterative().maximalSquare(matrix));
    }

    public int maximalSquare(char[][] matrix) {
        int[][] dp = new int[matrix.length][matrix[0].length];
        // base cases
        int maxSize = 0;
        for (int i = matrix.length - 1; i >= 0; i--) {
            if(matrix[i][matrix[0].length - 1]=='1'){
                dp[i][matrix[0].length - 1]=1;
                maxSize=1;
            }
        }
        for (int j = matrix[0].length - 1; j >= 0; j--) {
            if(matrix[matrix.length - 1][j] == '1'){
                dp[matrix.length - 1][j] = 1;
                maxSize=1;
            }
        }

        maxSize = Math.max(maxSize, fillDP(matrix, dp));

        return maxSize * maxSize;
    }

    private int maxSize(int[][] dp) {
        int max = 0;
        for (int[] row : dp) {
            for (int cell : row) {
                max = Math.max(max, cell);
            }
        }
        return max;
    }



    private int fillDP(char[][] matrix, int[][] dp) {
        int max = 0;
        for (int i = matrix.length - 2; i >= 0; i--) {
            for (int j = matrix[0].length - 2; j >= 0; j--) {
                if (matrix[i][j] == '1') {
                    dp[i][j] = 1 + Math.min(dp[i + 1][j], Math.min(dp[i][j + 1], dp[i + 1][j + 1]));
                    max = Math.max(max, dp[i][j]);
                } else {
                    dp[i][j] = 0;
                }
            }
        }
        return max;
    }

    private void printMatrix(int[][] dp) {
        for (int[] row : dp) {
            System.out.println(Arrays.toString(row));
        }
    }
}
