package ai.almostworking.dpdojo.dp.level1;

import java.util.Arrays;

public class HouseRobber {
    static void main() {
        int[] nums = {2, 7, 9, 3, 1};
        System.out.println("Max amount that can be robbed: " + rob(nums));
    }

    private static int rob(int[] nums) {
        int[] dp = new int[nums.length];
        Arrays.fill(dp, -1);
        return f(nums, 0, dp);
    }

    private static int f(int[] nums, int i, int[] dp) {
        if (i >= nums.length) return 0;
        if (dp[i] != -1) return dp[i];
        int rob = nums[i] + f(nums, i + 2, dp);
        int skip = f(nums, i + 1, dp);
        return dp[i] = Math.max(rob, skip);
    }
}
