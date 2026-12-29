import java.util.Arrays;

/** Level 7. State: (day, MODE). The mode records what past decisions allow you to do now. */
class Level07StateMachine {

    /** Best Time to Buy and Sell Stock with Cooldown. Three modes, one variable each. */
    static int maxProfitCooldown(int[] prices) {
        int hold = Integer.MIN_VALUE / 2;    // owning a share
        int sold = Integer.MIN_VALUE / 2;    // sold today, so tomorrow is blocked
        int free = 0;                        // no share, allowed to buy
        for (int p : prices) {
            int nextHold = Math.max(hold, free - p);
            int nextSold = hold + p;
            int nextFree = Math.max(free, sold);
            hold = nextHold; sold = nextSold; free = nextFree;
        }
        return Math.max(sold, free);
    }

    /** Top-down: best(day, holding) = most profit from this day to the end. */
    static int maxProfitCooldownMemo(int[] prices) {
        return best(prices, 0, 0, new Integer[prices.length][2]);
    }
    private static int best(int[] prices, int day, int holding, Integer[][] memo) {
        if (day >= prices.length) return 0;
        if (memo[day][holding] != null) return memo[day][holding];
        int wait = best(prices, day + 1, holding, memo);
        int act = holding == 1
                ? prices[day] + best(prices, day + 2, 0, memo)     // sell, then skip the cooldown day
                : -prices[day] + best(prices, day + 1, 1, memo);   // buy
        return memo[day][holding] = Math.max(wait, act);
    }

    // ---- Variants ----

    /** Stock I: one trade only, so buying always starts from 0 profit. */
    static int maxProfitOneTrade(int[] prices) {
        int hold = Integer.MIN_VALUE / 2, free = 0;
        for (int p : prices) {
            free = Math.max(free, hold + p);
            hold = Math.max(hold, -p);
        }
        return free;
    }

    /** Stock II: unlimited trades. Two modes. */
    static int maxProfitUnlimited(int[] prices) { return maxProfitWithFee(prices, 0); }

    /** Stock with Transaction Fee: pay the fee on the sell edge. */
    static int maxProfitWithFee(int[] prices, int fee) {
        int hold = Integer.MIN_VALUE / 2, free = 0;
        for (int p : prices) {
            int nextHold = Math.max(hold, free - p);
            int nextFree = Math.max(free, hold + p - fee);
            hold = nextHold; free = nextFree;
        }
        return free;
    }

    /** Stock III and IV: at most k trades. The mode is now (trade number, holding or not). */
    static int maxProfitKTrades(int k, int[] prices) {
        int[] hold = new int[k + 1], free = new int[k + 1];
        Arrays.fill(hold, Integer.MIN_VALUE / 2);
        for (int p : prices)
            for (int t = k; t >= 1; t--) {
                free[t] = Math.max(free[t], hold[t] + p);
                hold[t] = Math.max(hold[t], free[t - 1] - p);
            }
        return free[k];
    }

    /** Maximum Subarray: two modes. run = the best run that starts exactly at i, best = the best that starts at i or later. */
    static int maxSubArray(int[] a) {
        int run = a[a.length - 1], best = run;
        for (int i = a.length - 2; i >= 0; i--) {
            run = Math.max(a[i], a[i] + run);     // inside the run: stop, or go on
            best = Math.max(best, run);           // before the run: skip, or start here
        }
        return best;
    }
}
