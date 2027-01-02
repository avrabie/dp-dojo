package ai.almostworking.dpsite.levels;

/** Coin Change again, bottom up: one box for every amount, filled from 0 up. There is no recursion and so no memo. */
final class CoinChangeBottomUpRecipe {
    private static final int[] COINS = {1, 2, 5};
    private static final int AMOUNT = 11;
    /** More coins than anybody needs for 11. Every box says this at first. */
    private static final int BIG = AMOUNT + 1;

    static final Recipe LESSON = new Recipe("coin-change-bottom-up", "Coin Change Bottom Up", 3, """
            import java.util.*;

            class Solution {
                // More coins than anybody needs. You choose the number in step 2
                public static int BIG;

                public static void main(String[] args) {
                    int[] coins = {1, 2, 5};
                    int amount = 11;
                    System.out.println("Coin Change: " + new Solution().coinChange(coins, amount));
                }

                public int coinChange(int[] coins, int amount) {
            todo2|        // TODO step 2: make the boxes, write the first numbers, and call fewest
            todo2|        return -1;   // for now
            done2|        BIG = amount + 1;
            done2|        int[] dp = new int[BIG];
            done2|        dp[0] = 0;
            done2|        for (int i = 1; i < dp.length; i++) dp[i] = BIG;
            done2|        return fewest(coins, amount, dp);
                }

                // Makes the boxes 1 to a better, and answers with box a
                public int fewest(int[] coins, int a, int[] dp) {
            todo0|        // TODO step 0: your formula, for every box and every coin
            todo0|        return -1;   // for now
            done0|        for (int i = 1; i <= a; i++) {
            done0|            for (int coin : coins) {
            done0 todo1|                // TODO step 1: what if the coin is too large?
            done0 todo1|                dp[i] = Math.min(dp[i], dp[i - coin] + 1);
            done1|                if (i >= coin) {
            done1|                    dp[i] = Math.min(dp[i], dp[i - coin] + 1);
            done1|                }
            done0|            }
            done0|        }
            done0 todo2|        // TODO step 2: what if nobody can pay a?
            done2|        if (dp[a] == BIG) return -1;
            done0|        return dp[a];
                }
            }
            """)
            .formula(new FormulaMaker(1, 12)
                    .board((row, column) -> "" + column)
                    .at(0, 6, "i", "dp[i]", "You want the number for box 6, so `i = 6`. `dp[i]` is the fewest coins that pay `i`. You pay one coin now: a 1, a 2 or a 5. Which amounts can be left? Click their boxes.")
                    .possibility(0, 5, "1", 1, "dp[i - 1] + 1", "You pay with the coin 1, and 5 is left.")
                    .possibility(0, 4, "2", 2, "dp[i - 2] + 1", "You pay with the coin 2, and 4 is left.")
                    .possibility(0, 1, "5", 1, "dp[i - 5] + 1", "You pay with the coin 5, and 1 is left.")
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
                    .asks("The boxes are not empty at the start. Every coin can only make the number in a box smaller. So what do you write in the boxes before you try the first coin?")
                    .stop("Box 0, nothing to pay:", "dp[0]", 0, 0, 1)
                    .stop("Every other box, before the first coin:", "dp[1] to dp[11]", BIG, -1, 0, BIG)
                    .fills(CoinChangeBottomUpRecipe::fill)
                    .wrongStops((stops, values) -> stops[1] < BIG ? "Every box still says " + stops[1] + ". Your coins found real ways to pay, but `min` keeps the smaller number. No way to pay can beat " + stops[1] + "."
                            : "Box 1 says " + values[0][1] + ". But one coin pays 1. Which coin is the second one?")
                    .done("The last box, box 11, says 3: that is 5 + 5 + 1. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Each box says the fewest coins that pay its amount. The boxes are 0 to 11, and the last one is the answer."))
            .probe(0, "fewest(new int[] {1}, 3, new int[] {0, 1, 9, 9})", 3, "With only the coin 1", "Go through the boxes from 1 to `a`. In every box, compare the number that is there with the new way, and keep the smaller one.")
            .probe(0, "fewest(new int[] {1}, 3, new int[] {0, 9, 1, 9})", 2, "When box 2 already says 1", "Another coin already paid 2 with one coin. The coin 1 is worse there, so box 2 must keep its 1.")
            .probe(1, "fewest(new int[] {1, 2, 5}, 3, new int[] {0, 9, 9, 9})", 2, "For box 3", "You can’t pay 3 with the coin 5. There is no box -2. Use a coin only when it is not too large.")
            .probe(1, "fewest(new int[] {1, 2, 5}, 5, new int[] {0, 9, 9, 9, 9, 9})", 1, "For box 5", "The coin 5 pays 5 exactly. It is not too large.")
            .solves("coinChange(new int[] {1, 2, 5}, 11)", 3)
            .solves("coinChange(new int[] {1, 3, 4}, 6)", 2)
            .solves("coinChange(new int[] {5, 2, 1}, 11)", 3)
            .solves("coinChange(new int[] {2}, 3)", -1)
            .solves("coinChange(new int[] {2}, 1)", -1)
            .solves("coinChange(new int[] {1}, 0)", 0)
            .solves("coinChange(new int[] {1}, 5)", 5)
            .otherwise("Look at the boxes before `fewest` starts. Does box 0 say 0, and does every other box say `BIG`?")
            .before(1, "Every box gets better with the coin 1. But what does box 1 do with the coin 5?")
            .before(2, "`fewest` makes every box as small as possible. But nobody has made the boxes yet.")
            .mistake(0, "Math.min(", "Math.max(", "Math\\.max", "`Math.max` keeps the way with more coins. You want as few as possible.")
            .mistake(0, "dp[i - coin] + 1", "dp[i - coin]", "Math\\.min\\(dp\\[i\\],dp\\[i-coin\\]\\)", "You paid with a coin, but you didn’t count it.")
            .mistake(0, "Math.min(dp[i], dp[i - coin] + 1)", "dp[i - coin] + 1", "dp\\[i\\]=(dp\\[i-coin\\]\\+1|1\\+dp\\[i-coin\\]);", "You write over the number in the box, also when it was better. Compare the two first.")
            .mistake(0, "int i = 1; i <= a; i++", "int i = a; i >= 1; i--", "for\\(inti=a;", "You start with the largest box. It reads the boxes before it, but nobody has made those better yet. Which box can you finish first?")
            .mistake(0, "i <= a", "i < a", "i<a;", "Your loop ends one box too early. The last box is the answer, and no coin has touched it.")
            .mistake(1, "i >= coin", "i > coin", "(i>coin|coin<i)\\)", "You also leave out the coin that pays everything at once. What is left then? Box 0 knows.")
            .mistake(2, "BIG = amount + 1", "BIG = amount", "BIG=amount;|newint\\[amount\\]", "The boxes start at 0. With `amount` boxes, the last one is `amount - 1`. You need one more.")
            .mistake(2, "BIG = amount + 1;\n        int[] dp = new int[BIG];", "BIG = Integer.MAX_VALUE;\n        int[] dp = new int[amount + 1];", "=Integer\\.MAX_VALUE;", "`fewest` adds 1 to a box. `Integer.MAX_VALUE + 1` doesn’t fit in an int and becomes a huge negative number, and then `Math.min` chooses it. You don’t need such a large number. How many coins can 11 need at most?")
            .mistake(2, "        for (int i = 1; i < dp.length; i++) dp[i] = BIG;\n", "", "^(?![\\s\\S]*(\\]=(BIG|amount\\+1);|fill\\())", "A new box in Java says 0, and no way to pay is smaller than 0. So no coin can ever make it better. What must a box say at first?")
            .mistake(2, "        if (dp[a] == BIG) return -1;\n", "", "^(?![\\s\\S]*(return-1|\\?-1|:-1))", "A box can still say `BIG` at the end. Then no coins pay that amount. What should the answer be?");

    /** The student's formula for the boxes 0 to 11, filled from left to right. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[1][AMOUNT + 1];
        f[0][0] = stops[0];
        for (int i = 1; i <= AMOUNT; i++) {
            int best = stops[1];
            for (int coin : COINS) if (i >= coin) best = Math.min(best, f[0][i - coin] + 1);
            f[0][i] = best;
        }
        return f;
    }

    private CoinChangeBottomUpRecipe() { }
}
