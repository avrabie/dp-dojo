package ai.almostworking.dpsite.levels;

/** The Coin Change lesson: pay with a coin and stay at it, or go on to the next coin with the same amount. */
final class CoinChangeRecipe {
    private static final int[] COINS = {1, 2, 5};
    private static final int AMOUNT = 11;
    /** Stands for "not possible" on the board. */
    private static final int NO_WAY = 99;

    static final Recipe LESSON = new Recipe("coin-change", "Coin Change", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] coins = {1, 2, 5};
                    int amount = 11;
                    System.out.println("Coin Change: " + new Solution().coinChange(coins, amount));
                }

                public int coinChange(int[] coins, int amount) {
            todo3|        // TODO step 3: create the memo, and give it to f
            todo3|        int result = f(coins, amount, 0);
            done3|        Integer[][] dp = new Integer[coins.length][amount + 1];
            done3|        int result = f(coins, amount, 0, dp);
            todo2|        // TODO step 2: what if nobody can pay this amount?
            done2|        if (result == Integer.MAX_VALUE - 1) return -1;
                    return result;
                }

                // The fewest coins that pay the amount, with the coins from i on
            todo3|    public int f(int[] coins, int amount, int i) {
            done3|    public int f(int[] coins, int amount, int i, Integer[][] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (amount == 0) return 0;
            done1|        if (amount < 0 || i >= coins.length) return Integer.MAX_VALUE - 1;
            done3|        if (dp[i][amount] != null) return dp[i][amount];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo3|        int skip = f(coins, amount, i + 1);
            done0 todo3|        int take = 1 + f(coins, amount - coins[i], i);
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return Math.min(skip, take);
            done3|        int skip = f(coins, amount, i + 1, dp);
            done3|        int take = 1 + f(coins, amount - coins[i], i, dp);
            done3|        return dp[i][amount] = Math.min(skip, take);
                }
            }
            """)
            .formula(new FormulaMaker(4, 12)
                    .board((row, column) -> column == AMOUNT ? "★" : "" + (AMOUNT - column))
                    .at(0, 5, "6, i", "f(amount, i)", "You still have to pay 6, and you stand at the coin 1, so `amount = 6` and `i = 0`. `f(amount, i)` is the fewest coins that pay the rest, with the coins from `i` on. What are the possibilities for the coin 1? Click the places where you can be after your decision.")
                    .possibility(1, 5, "skip", 3, "f(amount, i + 1)", "Skip: you are done with the coin 1 and go on to the next coin. You paid nothing, so the amount stays 6.")
                    .possibility(0, 6, "take", 1, "1 + f(amount - coins[i], i)", "Take: you pay one coin, and that is the 1 in front. The amount goes down to 5. But `i` stays, because you may want the same coin again.")
                    .allFound("One way makes the amount smaller. The other way leaves fewer coins to choose from. So both questions are smaller than yours.")
                    .otherwise((row, column) -> row == 0 && column == 5 ? "You stand here now. The coin 1 still waits for your decision."
                            : row == 1 && column == 6 ? "Here you paid with the coin 1, and then you put it away. But you have as many of each coin as you like. What if you want to use it again?"
                            : column < 5 ? "The amount that you still have to pay never grows."
                            : row > 1 ? "That is more than one row down, so you decided about more than one coin. Decide only about the coin 1. Somebody else solves the rest."
                            : row == 1 ? "You went on to the next coin, so you paid nothing now. Does the amount change?"
                            : "You pay with one coin at a time, and this coin is only worth 1.")
                    .suppose("Suppose somebody already knows the two answers. After “skip” you need 3 coins: 2 + 2 + 2. After “take” the rest needs 1 coin: the 5. What is the answer for your place?")
                    .wrongJoin("the larger one", "“Take” costs 1 + 1 = 2 coins, and “skip” costs 3. So that gives 3. But you want as few coins as possible.")
                    .wrongJoin("add them", "That gives 3 + 2 = 5. But you don’t go both ways. You pay only once.")
                    .join("the smaller one", "min(#, #)", "“Skip” costs 3 coins, and “take” costs 1 + 1 = 2. You try both ways and keep the cheaper one: 1 + 5.")
                    .wrongJoin("the smaller one, and my own coin is free", "That gives 1. But no single coin pays 6. The coin that you just took counts too.")
                    .asks("Your formula always asks two more places. Who can answer without asking anybody? The answer 99 plays the role of “far too many coins”.")
                    .stop("Nothing left to pay (★):", "f(paid)", 0, 0, 1)
                    .stop("No coins left, or you paid too much:", "f(no way)", NO_WAY, -1, 0, NO_WAY)
                    .fills(CoinChangeRecipe::fill)
                    .wrongStops((stops, values) -> stops[1] == 0 ? "The first place says 0: you pay 11 with no coins at all! The smaller answer wins, and a dead end looks wonderfully cheap."
                            : stops[1] == -1 ? "The first place says -1. The smaller answer wins, and nothing here is smaller than -1. So the dead ends win everywhere."
                            : "The first place says " + values[0][0] + ". Now look at the place left of the first ★. You have to pay 1, and it says 2 coins. Which coin is the second one?")
                    .done("The first place says 3: that is 5 + 5 + 1. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Each number is the fewest coins from that place on. 99 means that there is no way."))
            .trust(0, "f(new int[] {1, 2, 5}, 6, 0)", 2, "You may skip the coin or take it. What does each way cost, and which one do you keep?", "f(new int[] {1, 2, 5}, 6, 1)", 3, "f(new int[] {1, 2, 5}, 5, 0)", 1)
            .trust(0, "f(new int[] {1, 3, 4}, 6, 0)", 2, "You may skip the coin or take it. What does each way cost, and which one do you keep?", "f(new int[] {1, 3, 4}, 6, 1)", 2, "f(new int[] {1, 3, 4}, 5, 0)", 2)
            .probe(1, "f(new int[] {1, 2, 5}, 0, 1)", 0, "With nothing left to pay", "Everything is paid. How many more coins do you need?")
            .probe(1, "f(new int[] {1, 2, 5}, 4, 3)", Integer.MAX_VALUE - 1, "With no coins left", "You still have to pay 4, but there is no coin at index 3. Answer `Integer.MAX_VALUE - 1`, for “not possible”.")
            .probe(1, "f(new int[] {1, 2, 5}, -1, 1)", Integer.MAX_VALUE - 1, "When you paid too much", "You had to pay 1 and took the coin 2. Nobody gives you change. Answer `Integer.MAX_VALUE - 1`, for “not possible”.")
            .solves("coinChange(new int[] {1, 2, 5}, 11)", 3)
            .solves("coinChange(new int[] {1, 3, 4}, 6)", 2)
            .solves("coinChange(new int[] {5, 2, 1}, 11)", 3)
            .solves("coinChange(new int[] {2}, 3)", -1)
            .solves("coinChange(new int[] {2}, 1)", -1)
            .solves("coinChange(new int[] {1}, 0)", 0)
            .solves("coinChange(new int[] {1}, 5)", 5)
            .otherwise("Can anybody pay this amount with these coins? If not, what does `f` answer, and what should `coinChange` answer?")
            .before(1, "`f` tries both ways and keeps the cheaper one. But it never stops asking.")
            .before(2, "`f` finds the fewest coins. But what does the program say when nobody can pay?")
            .before(3, "Every answer is right.")
            .memo("new Integer[3][12]", "f(new int[] {1, 2, 5}, 11, 0)")
            .large("coinChange(new int[] {1, 2, 5, 10, 20, 50}, 600)", 12, "6 coins and the amount 600", "")
            .mistake(0, "amount - coins[i], i)", "amount - coins[i], i + 1)", "amount-coins\\[i\\],i\\+1", "You pay with the coin and then put it away, so you can use it only once. You have as many of each coin as you like. What should happen to `i`?")
            .mistake(0, "Math.min(skip, take)", "Math.max(skip, take)", "Math\\.max", "`Math.max` keeps the way with more coins. You want as few as possible.")
            .mistake(0, "1 + f(coins, amount - coins[i], i)", "f(coins, amount - coins[i], i)", "take=f\\(", "You took a coin, but you didn’t count it.")
            .mistake(1, "return Integer.MAX_VALUE - 1", "return -1", "coins\\.length\\)\\{?return-1", "-1 is smaller than every real answer, so `Math.min` always chooses it. “Not possible” must be so large that it never wins.")
            .mistake(1, "return Integer.MAX_VALUE - 1", "return Integer.MAX_VALUE", "returnInteger\\.MAX_VALUE;", "Your formula adds 1 to this answer. `Integer.MAX_VALUE + 1` doesn’t fit in an int and becomes a huge negative number, and then `Math.min` chooses it. Leave room for the 1.")
            .mistake(1, "amount < 0 || i >= coins.length", "i >= coins.length", "^(?![\\s\\S]*(amount<0|0>amount|<=amount|>amount|amount>=coins|amount<coins))[\\s\\S]*coins\\.length\\)", "What if the coin is larger than the amount? Then the amount falls below 0, and `f` takes the coin again and again.");

    /** The student's formula for every place: row i, and the amount goes from 11 down to 0. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[4][12];
        for (int i = 3; i >= 0; i--) {
            for (int column = AMOUNT; column >= 0; column--) {
                if (column == AMOUNT) f[i][column] = stops[0];
                else if (i == 3) f[i][column] = stops[1];
                else f[i][column] = Math.min(f[i + 1][column], 1 + (column + COINS[i] > AMOUNT ? stops[1] : f[i][column + COINS[i]]));
            }
        }
        return f;
    }

    private CoinChangeRecipe() { }
}
