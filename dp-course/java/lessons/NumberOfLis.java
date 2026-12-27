/** LeetCode 673. dp[i][0] = length of the longest chain ending at i, dp[i][1] = how many chains have that length. */
public class NumberOfLis {

    public static void main(String[] args) {
        int[][] tests = {{1, 3, 5, 4, 7}, {2, 2, 2, 2, 2}, {2, 1, 3, 4}, {1, 2, 4, 3, 5, 4, 7, 2}, {1, 1, 1, 2, 2, 2, 3, 3, 3}};
        int[] expected = {2, 5, 2, 3, 27};
        for (int t = 0; t < tests.length; t++)
            System.out.println("got " + findNumberOfLIS(tests[t]) + ", expected " + expected[t]);
    }

    static int findNumberOfLIS(int[] nums) {
        int[][] dp = new int[nums.length][2];
        for (int i = 0; i < nums.length; i++) f(nums, i, dp);

        int best = 0, total = 0;
        for (int i = 0; i < nums.length; i++) {
            if (dp[i][0] > best) { best = dp[i][0]; total = dp[i][1]; }   // longer: start over
            else if (dp[i][0] == best) total += dp[i][1];                 // tie: add
        }
        return total;
    }

    static void f(int[] nums, int i, int[][] dp) {
        int best = 1, total = 1;
        for (int j = 0; j < i; j++) {
            if (nums[i] > nums[j]) {
                if (dp[j][0] + 1 > best) { best = dp[j][0] + 1; total = dp[j][1]; }   // take all of j's chains
                else if (dp[j][0] + 1 == best) total += dp[j][1];                     // add all of j's chains
            }
        }
        dp[i][0] = best;
        dp[i][1] = total;
    }
}
