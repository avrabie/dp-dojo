package ai.almostworking.dpdojo.dp.level5;

import java.util.stream.IntStream;

public class LongestIncreasingSubsequence {
    static void main() {
        int[] arr = {10, 22, 9, 33, 21, 50, 41, 60, 80};
        System.out.println("Longest Increasing Subsequence: " + longestIncreasingSubsequence(arr));
    }

    private static int longestIncreasingSubsequence(int[] arr) {
        int[] dp = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
         f(arr, i, dp);
        }
        return IntStream.of(dp).max().orElse(0);
    }

    private static int f(int[] arr, int i, int[] dp) {
        if (dp[i] != 0) {
            return dp[i];
        }
        dp[i] = 1;
        for (int j = 0; j < i; j++) {
            if (arr[i] > arr[j]) {
                dp[i] = Math.max(dp[i], f(arr, j, dp) + 1);
            }
        }
        return dp[i];
    }

}
