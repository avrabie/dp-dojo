package ai.almostworking.dpdojo.dp.level4;


public class CoinChangeBottomUp {

    public static int BIG;

    static void main() {
        int[] coins = {1, 2, 5};
        int amount = 11;
        System.out.println("Coin Change Bottom Up: " + new CoinChangeBottomUp().coinChange(coins, amount));
    }

    public int coinChange(int[] coins, int amount) {
        BIG = amount + 1;
        int[] dp = new int[BIG];
        dp[0] = 0;
        for (int i = 1; i < dp.length; i++) dp[i] = BIG;
        return fewest(coins, amount, dp);
    }

    public int fewest(int[] coins, int a, int[] dp) {

        for (int i = 1; i <= a; i++) {
            for (int coin : coins) {
                if (i >= coin) {
                    dp[i] = Math.min(dp[i], dp[i - coin] + 1);
                }
            }
        }

        return dp[a] == BIG ? -1 : dp[a];
    }
}

