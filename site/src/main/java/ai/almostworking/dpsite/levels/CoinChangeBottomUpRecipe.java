package ai.almostworking.dpsite.levels;

/** Coin Change again, bottom up: one box for every amount, filled from 0 up. There is no recursion and so no memo. */
final class CoinChangeBottomUpRecipe {
    private static final int[] COINS = {1, 2, 5};
    private static final int AMOUNT = 11;
    /** Stands for "not possible" on the board. */
    private static final int NO_WAY = 99;

    static final Recipe LESSON = new Recipe("coin-change-bottom-up", "Coin Change Bottom Up", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] coins = {1, 2, 5};
                    int amount = 11;
                    System.out.println("Coin Change: " + new Solution().coinChange(coins, amount));
                }

                public int coinChange(int[] coins, int amount) {
            todo2|        // TODO step 2: create the boxes, fill them in the right order, and read the answer
            todo2|        return -1;   // for now
            done2|        int[] dp = new int[amount + 1];
            done2|        dp[0] = 0;
            done2|        for (int a = 1; a <= amount; a++) {
            done2|            dp[a] = fewest(coins, a, dp);
            done2|        }
            done2|        if (dp[amount] == Integer.MAX_VALUE - 1) return -1;
            done2|        return dp[amount];
                }

                // The number for box a. All the boxes before it are already full
                public int fewest(int[] coins, int a, int[] dp) {
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0|        int best = Integer.MAX_VALUE - 1;
            done0|        for (int coin : coins) {
            done0 todo1|            // TODO step 1: what if the coin is too large?
            done1|            if (coin > a) continue;
            done0|            best = Math.min(best, 1 + dp[a - coin]);
            done0|        }
            done0|        return best;
                }
            }
            """)
            .formula(new FormulaMaker(1, 12)
                    .board((row, column) -> "" + column)
                    .at(0, 6, "a", "dp[a]", "You want the number for box 6, so `a = 6`. `dp[a]` is the fewest coins that pay `a`. You pay one coin now: a 1, a 2 or a 5. Which amounts can be left? Click their boxes.")
                    .possibility(0, 5, "1", 1, "1 + dp[a - 1]", "You pay with the coin 1, and 5 is left.")
                    .possibility(0, 4, "2", 2, "1 + dp[a - 2]", "You pay with the coin 2, and 4 is left.")
                    .possibility(0, 1, "5", 1, "1 + dp[a - 5]", "You pay with the coin 5, and 1 is left.")
                    .allFound("Three coins, three possibilities. And all three boxes stand before yours.")
                    .first(0)
                    .otherwise((row, column) -> column == 6 ? "This is the box that you want to fill. How much is left after one coin?"
                            : column > 6 ? "You pay, so less is left, never more."
                            : "From 6 to " + column + " you pay " + (6 - column) + ". Is there a coin " + (6 - column) + "? Pay only one coin now. The boxes know the rest.")
                    .suppose("These boxes are already full. Box 5 says 1, box 4 says 2, and box 1 says 1. What do you write in box 6?")
                    .wrongJoin("the largest one", "The coin 2 costs 1 + 2 = 3 coins. That gives 3. But you want as few coins as possible.")
                    .wrongJoin("add them", "That gives 2 + 3 + 2 = 7. But you don’t pay three times. You choose one coin to start with.")
                    .wrongJoin("the smallest one, and my own coin is free", "That gives 1. But no single coin pays 6. The coin that you just paid counts too.")
                    .join("the smallest one", "min(#, #, #)", "With your own coin, the three ways cost 2, 3 and 2. The smallest is 2: one 5 and one 1.")
                    .asks("Every box reads boxes before it. Two places can’t do that. What do they say? The answer 99 plays the role of “far too many coins”.")
                    .stop("Box 0, nothing to pay:", "dp[0]", 0, 0, 1)
                    .stop("Before box 0, the coin is too large:", "dp[before 0]", NO_WAY, -1, 0, NO_WAY)
                    .fills(CoinChangeBottomUpRecipe::fill)
                    .wrongStops((stops, values) -> stops[1] == 0 ? "Box 4 says 1, but there is no coin 4. Somebody paid 4 with the coin 5 and called it done."
                            : stops[1] == -1 ? "Box 1 says 0: you pay 1 with no coins at all! The coin 2 is too large for it, but -1 makes it look wonderfully cheap."
                            : "Box 1 says " + values[0][1] + ". But one coin pays 1. Which coin is the second one?")
                    .done("The last box, box 11, says 3: that is 5 + 5 + 1. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Each box says the fewest coins that pay its amount. The boxes are 0 to 11, and the last one is the answer."))
            .probe(0, "fewest(new int[] {1, 2, 5}, 6, new int[] {0, 1, 1, 2, 2, 1, 0})", 2, "For box 6", "Try every coin. Each one costs 1, plus the number in the box that is left. Keep the smallest.")
            .probe(0, "fewest(new int[] {1, 3, 4}, 6, new int[] {0, 1, 2, 1, 1, 2, 0})", 2, "With the coins 1, 3 and 4", "Two coins 3 pay 6. Try every coin, not only the first or the largest one.")
            .probe(1, "fewest(new int[] {1, 2, 5}, 3, new int[] {0, 1, 1, 0})", 2, "For box 3", "You can’t pay 3 with the coin 5. There is no box -2. Leave out a coin that is too large.")
            .probe(1, "fewest(new int[] {1, 2, 5}, 5, new int[] {0, 1, 1, 2, 2, 0})", 1, "For box 5", "The coin 5 pays 5 exactly. It is not too large.")
            .probe(1, "fewest(new int[] {2}, 1, new int[] {0, 0})", Integer.MAX_VALUE - 1, "When every coin is too large", "Nobody can pay 1 with the coin 2. Answer `Integer.MAX_VALUE - 1`, for “not possible”.")
            .solves("coinChange(new int[] {1, 2, 5}, 11)", 3)
            .solves("coinChange(new int[] {1, 3, 4}, 6)", 2)
            .solves("coinChange(new int[] {5, 2, 1}, 11)", 3)
            .solves("coinChange(new int[] {2}, 3)", -1)
            .solves("coinChange(new int[] {2}, 1)", -1)
            .solves("coinChange(new int[] {1}, 0)", 0)
            .solves("coinChange(new int[] {1}, 5)", 5)
            .otherwise("Is every box full before somebody reads it? Write the first one yourself, and then call `fewest` for one box after the other.")
            .before(1, "`fewest` tries every coin and keeps the smallest. But some coins are too large.")
            .before(2, "`fewest` finds the number for one box, when the boxes before it are full. But nobody fills them yet.")
            .mistake(0, "1 + dp[a - coin]", "1 + fewest(coins, a - coin, dp)", "1\\+fewest\\(", "You ask `fewest` again, and that is top down. Here nobody has to ask. The number is already in its box, so just read it.")
            .mistake(0, "1 + dp[a - coin]", "dp[a - coin]", "Math\\.min\\(best,dp\\[", "You paid with a coin, but you didn’t count it.")
            .mistake(0, "Math.min(", "Math.max(", "Math\\.max", "`Math.max` keeps the way with more coins. You want as few as possible.")
            .mistake(0, "best = Integer.MAX_VALUE - 1", "best = 0", "best=0;", "No way is cheaper than 0 coins, so `Math.min` always keeps your first value. Start with “not possible”, and let every real way win.")
            .mistake(1, "coin > a", "coin >= a", "(coin|coins\\[\\w+\\])(>=|<)a\\b", "You also leave out the coin that pays everything at once. What is left then? Box 0 knows.")
            .mistake(1, "best = Integer.MAX_VALUE - 1", "best = Integer.MAX_VALUE", "=Integer\\.MAX_VALUE;", "A later box adds 1 to this answer. `Integer.MAX_VALUE + 1` doesn’t fit in an int and becomes a huge negative number, and then `Math.min` chooses it. Leave room for the 1.")
            .mistake(2, "int a = 1; a <= amount; a++", "int a = amount; a >= 1; a--", "for\\(int(\\w+)=amount;", "You start with the largest box. It reads the boxes before it, but they are still empty, and an empty box says 0. Which box can you fill first?")
            .mistake(2, "int a = 1;", "int a = 0;", "for\\(int(\\w+)=0;\\1<=?amount", "Your loop writes in box 0 too. No coin is small enough for the amount 0, so `fewest` says “not possible” there, and then no box after it is possible. Box 0 is a stop. Where does the loop start?")
            .mistake(2, "a <= amount", "a < amount", "<amount;", "Your loop ends one box too early. The last box is the answer, and it is still empty.")
            .mistake(2, "new int[amount + 1]", "new int[amount]", "newint\\[amount\\]", "The boxes start at 0. With `amount` boxes, the last one is `amount - 1`. You need one more.")
            .mistake(2, "        if (dp[amount] == Integer.MAX_VALUE - 1) return -1;\n", "", "^(?![\\s\\S]*(return-1|\\?-1|:-1))", "The last box can say “not possible”. What should `coinChange` answer then?");

    /** The student's formula for the boxes 0 to 11, filled from left to right. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[1][AMOUNT + 1];
        f[0][0] = stops[0];
        for (int a = 1; a <= AMOUNT; a++) {
            int best = NO_WAY;
            for (int coin : COINS) best = Math.min(best, 1 + (coin > a ? stops[1] : f[0][a - coin]));
            f[0][a] = best;
        }
        return f;
    }

    private CoinChangeBottomUpRecipe() { }
}
