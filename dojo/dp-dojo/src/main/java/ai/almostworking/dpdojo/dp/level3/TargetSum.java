package ai.almostworking.dpdojo.dp.level3;

public class TargetSum {

    public static void main(String[] args) {
        int[] nums = {1, 1, 1, 1, 1};
        int target = 3;
        System.out.println("Target Sum Ways: " + new TargetSum().findTargetSumWays(nums, target));
    }

    public int findTargetSumWays(int[] nums, int target) {
        int sum = sum(nums);
        if (target > sum || target < -sum) return 0;

        Integer[][] dp = new Integer[nums.length][sum * 2 + 1];
        return f(nums, target, 0, 0, dp, sum);
    }

    private int f(int[] nums, int target, int i, int sum, Integer[][] dp, int totalSum) {
        if (i == nums.length) {
            if (sum == target) return 1;
            return 0;
        }
        if (dp[i][sum + totalSum] != null) return dp[i][sum + totalSum];
        int plus = f(nums, target, i + 1, sum + nums[i], dp, totalSum);
        int minus = f(nums, target, i + 1, sum - nums[i], dp, totalSum);
        return dp[i][sum + totalSum] = plus + minus;

    }

    private int sum(int[] nums) {
        int sum = 0;
        for (int num : nums) {
            sum += num;
        }
        return sum;
    }


}
