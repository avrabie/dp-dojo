package ai.almostworking.dpdojo.dp.level3;

public class PartitionEqualSubsetSum {
    // 416. Partition Equal Subset Sum
    // https://leetcode.com/problems/partition-equal-subset-sum/
    public static void main(String[] args) {
        int[] nums = {1, 5, 11, 5};
        System.out.println("Can partition: " + new PartitionEqualSubsetSum().canPartition(nums));
    }
    public boolean canPartition(int[] nums) {
        int sum = sum(nums);
        if(sum%2==1) return false;
        Boolean[][] memo = new Boolean[nums.length+1][sum+1];
        return f(nums,0,sum,0,memo);

    }
    private boolean f(int[] nums, int left, int sum, int i, Boolean[][] memo){
        if(left==sum/2) return true;
        if(i==nums.length || left>(sum/2)) return false;
        if(memo[i][left]!=null) return memo[i][left];

        return memo[i][left] =
                f(nums, left+nums[i], sum, i+1, memo) ||
                        f(nums, left, sum, i+1,memo);
    }
    private int sum(int[] nums){
        int sum =0;
        for(int i=0;i<nums.length;i++){sum+=nums[i];}
        return sum;
    }
}
