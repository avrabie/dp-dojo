package ai.almostworking.dpdojo.dp.level5;

public class NumberOfLongestIncreasingSubsequence {
    // Implementation for finding the number of longest increasing subsequences
    static void main() {
        int[] arr = {1, 3, 5, 4, 7};
        System.out.println("Number of Longest Increasing Subsequences: " + findNumberOfLIS(arr));
    }

    private static int findNumberOfLIS(int[] arr) {
        int[] dp = new int[arr.length];
        int[] count = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            f(arr, i, dp, count);
        }
        int maxLength = 0;
        for (int length : dp) {
            maxLength = Math.max(maxLength, length);
        }
        int totalCount = 0;
        for (int i = 0; i < arr.length; i++) {
            if (dp[i] == maxLength) {
                totalCount += count[i];
            }
        }
        return totalCount;
    }

    private static int f(int[] arr, int i, int[] dp, int[] count) {
        if (dp[i] != 0) {
            return dp[i];
        }
        dp[i] = 1;
        count[i] = 1;
        for (int j = 0; j < i; j++) {
            if (arr[i] > arr[j]) {
                if (dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1;
                    count[i] = count[j];
                } else if (dp[j] + 1 == dp[i]) {
                    count[i] += count[j];
                }
            }
        }
        return dp[i];
    }
}
