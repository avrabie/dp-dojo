package ai.almostworking.dpdojo.dp.level3;

import java.util.Arrays;

public class Knapsack {
    static void main() {
        int[] weights = {4, 2, 5, 1, 3, 6};
        int[] values = {7, 4, 9, 2, 6, 12};
        int capacity = 10;
        System.out.println("Max value in Knapsack: " + new Knapsack().knapsack(weights, values, capacity));
    }

    public int knapsack(int[] weight, int[] value, int capacity) {
        int[][] dp = new int[weight.length+1][capacity+1];
        for(int[] arr: dp) Arrays.fill(arr, -1);
        return f(weight, value, 0, capacity, dp);
    }

    // The most value from item i on, with this much room left in the bag
    public int f(int[] weight, int[] value, int i, int room, int[][] dp) {
        if(room==0) return 0;
        if(i>=weight.length) return 0;
        if(dp[i][room] != -1) return dp[i][room];
        int skip = f(weight, value, i+1, room, dp);
        int take = 0;
        if(room>=weight[i]){
            take = value[i]+f(weight, value, i+1, room-weight[i], dp);
        }

        return dp[i][room]=Math.max(skip,take);
    }


}
