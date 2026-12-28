import java.util.*;

/** House Robber, LeetCode 198. f(i) is the most money you can take from house i to the end. */
public class HouseRobberSolution {

    public static void main(String[] args) {
        int[] nums = {2, 7, 9, 3, 1};
        System.out.println("answer: " + rob(nums));
    }

    static int rob(int[] nums) {
        int[] dp = new int[nums.length];
        Arrays.fill(dp, -1);
        int answer = f(nums, 0, dp);
        show("nums", nums);
        show("dp", dp);
        return answer;
    }

    // The most money you can take from house i to the end
    static int f(int[] nums, int i, int[] dp) {
        if (i >= nums.length) return 0;
        if (dp[i] != -1) return dp[i];
        int rob = nums[i] + f(nums, i + 2, dp);
        int skip = f(nums, i + 1, dp);
        return dp[i] = Math.max(rob, skip);
    }

    static void show(String name, int[] row) {
        System.out.println(name + ": " + Arrays.toString(row));
    }
}
