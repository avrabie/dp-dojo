package ai.almostworking.dpdojo.dp.level2;

import java.util.Arrays;

// https://leetcode.com/problems/maximal-square/description/
// Given an m x n binary matrix filled with 0's and 1's, find the largest square containing only 1's and return its area.

public class MaximalSquare {
    static void main() {
        char[][] matrix = {
                {'1', '0', '1', '0', '0'},
                {'1', '0', '1', '1', '1'},
                {'1', '1', '1', '1', '1'},
                {'1', '0', '0', '1', '0'}
        };
        System.out.println("Maximal Square: " + new MaximalSquare().maximalSquare(matrix));
    }

    public int maximalSquare(char[][] matrix) {
        int[][] dp = new int[matrix.length][matrix[0].length];
        for (int[] arr : dp) Arrays.fill(arr, -1);
        int maxSize = f(matrix, 0, 0, dp);
        return maxSize * maxSize;
    }

    public int f(char[][] matrix, int i, int j, int[][] dp) {
        if (i >= matrix.length || j >= matrix[0].length) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        int size = 0;
        if (matrix[i][j] == '1') size = Math.max(1, findMaxSize(matrix, i, j, 1));
        int down = f(matrix, i + 1, j, dp);
        size = Math.max(size, down);
        int right = f(matrix, i, j + 1, dp);
        size = Math.max(size, right);
        return dp[i][j] = size;
    }

    public int findMaxSize(char[][] matrix, int i, int j, int size) {
        if (i + size > matrix.length || j + size > matrix[0].length) return 0;
        for (int a = i; a < i + size; a++) {
            if (matrix[a][j + size - 1] == '0') return size - 1;
        }
        for (int b = j; b < j + size; b++) {
            if (matrix[i + size - 1][b] == '0') return size - 1;
        }
        if (matrix[i + size - 1][j + size - 1] == '0') return size - 1;

        return Math.max(size, findMaxSize(matrix, i, j, size + 1));
    }

}
