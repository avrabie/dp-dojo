package ai.almostworking.dpdojo.dp.level4;

public class CoinChange {

    static void main() {
        int[] coins = {1, 2, 5};
        int amount = 11;
        System.out.println("Coin Change: " + new CoinChange().coinChange(coins, amount));
    }

        public int coinChange(int[] coins, int amount) {
            Integer[][] dp = new Integer[coins.length][amount+1];
            //Arrays.sort(coins);
            int result = f(coins, amount, 0, dp);
            if(result==Integer.MAX_VALUE-1) return -1;
            return result;
        }

        public int f(int[] coins, int amount, int i, Integer[][] dp){
            if(amount==0) return dp[i][amount]=0;
            if(i>=coins.length) return Integer.MAX_VALUE-1;
            if(dp[i][amount]!=null) return dp[i][amount];


            int skip = f(coins, amount, i+1, dp);
            int take = Integer.MAX_VALUE-1;
            if(coins[i]<=amount) {
                take = 1+f(coins, amount-coins[i], i, dp);
            }

            return dp[i][amount] = Math.min(skip, take);

        }

}
