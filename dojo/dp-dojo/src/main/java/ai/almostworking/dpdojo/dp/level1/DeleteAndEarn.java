package ai.almostworking.dpdojo.dp.level1;

import java.util.Arrays;

// problem 740 https://leetcode.com/problems/delete-and-earn/
public class DeleteAndEarn {
    public static void main(String[] args) {
        int[] nums = {3, 4, 2};
        System.out.println("Max points: " + new DeleteAndEarn().deleteAndEarn(nums));
    }

    public int deleteAndEarn(int[] nums) {
        Arrays.sort(nums);
        Integer[] dp = new Integer[nums.length];
        return f(nums, 0, dp);
    }

    private int f(int[] nums, int i, Integer[] dp) {
        if(i>=nums.length) return 0;
        if(nums[i]==0) return f(nums,i+1, dp);
        if(dp[i]!=null) return dp[i];

        int notTake = f(nums, i+1, dp);
        int[] del = new int[nums.length];
        int taken = nums[i];

        for(int j=0; j<nums.length; j++) if(taken==nums[j]+1|| taken==nums[j]-1) {del[j] = nums[j]; nums[j]=0;}
        //nums[i] = 0; del[i]=taken;
        int take = 0;
        for(int j=0; j<nums.length; j++) if(nums[j]==taken) {nums[j]=0; del[j]=taken; take+=taken;}

        take += f(nums, i+1, dp);
        //probably revert
        for(int j=0; j<nums.length; j++) {
            if(del[j]==0) continue;
            if(del[j]-1==taken || del[j]+1==taken || del[j]==taken) {nums[j]=del[j]; del[j]=0;}
        }
        nums[i]=taken; del[i]=0;

        return dp[i] = Math.max(notTake, take);

    }

}
