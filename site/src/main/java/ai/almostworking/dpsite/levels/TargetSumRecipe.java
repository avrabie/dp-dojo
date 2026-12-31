package ai.almostworking.dpsite.levels;

/** The Target Sum lesson: a plus or a minus for every number, and count the ways that end on the target. */
final class TargetSumRecipe {
    private static final int COUNT = 5;
    private static final int TARGET = 3;

    static final Recipe LESSON = new Recipe("target-sum", "Target Sum", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] nums = {1, 1, 1, 1, 1};
                    int target = 3;
                    System.out.println("Target Sum Ways: " + new Solution().findTargetSumWays(nums, target));
                }

                public int findTargetSumWays(int[] nums, int target) {
            todo2|        // TODO step 2: create the memo, and give it to f
            todo2|        return f(nums, target, 0, 0);
            done2|        int sum = sum(nums);
            done2|        Integer[][] dp = new Integer[nums.length][sum * 2 + 1];
            done2|        return f(nums, target, 0, 0, dp, sum);
                }

                // The numbers before i already make `sum`. In how many ways do the others bring it to the target?
            todo2|    public int f(int[] nums, int target, int i, int sum) {
            done2|    public int f(int[] nums, int target, int i, int sum, Integer[][] dp, int totalSum) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i == nums.length) {
            done1|            if (sum == target) return 1;
            done1|            return 0;
            done1|        }
            done2|        if (dp[i][sum + totalSum] != null) return dp[i][sum + totalSum];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo2|        int plus = f(nums, target, i + 1, sum + nums[i]);
            done0 todo2|        int minus = f(nums, target, i + 1, sum - nums[i]);
            done0 todo2|        // TODO step 2: remember the answer
            done0 todo2|        return plus + minus;
            done2|        int plus = f(nums, target, i + 1, sum + nums[i], dp, totalSum);
            done2|        int minus = f(nums, target, i + 1, sum - nums[i], dp, totalSum);
            done2|        return dp[i][sum + totalSum] = plus + minus;
                }

                // All numbers added up. You need it only in the last step
                private int sum(int[] nums) {
                    int sum = 0;
                    for (int num : nums) sum += num;
                    return sum;
                }
            }
            """)
            .formula(new FormulaMaker(COUNT + 1, 2 * COUNT + 1)
                    .board((row, column) -> row == COUNT && column == TARGET + COUNT ? "★" : "" + (column - COUNT))
                    .at(2, 7, "2", "f(i, sum)", "You stand on the blue place. Two numbers have their sign, so `i = 2`, and they make `sum = 2`. `f(i, sum)` is the number of ways from there to the ★. What are the possibilities for the next number, a 1? Click the places where you can be after it.")
                    .first(0)
                    .possibility(3, 8, "+", 2, "f(i + 1, sum + nums[i])", "A plus: the sum grows from 2 to 3, and the next number comes.")
                    .possibility(3, 6, "−", 1, "f(i + 1, sum - nums[i])", "A minus: the sum falls from 2 to 1, and the next number comes.")
                    .allFound("A plus or a minus. There is no third one.")
                    .otherwise((row, column) -> row == 2 && column == 7 ? "You stand here now. The number still waits for its sign."
                            : row < 2 ? "Those numbers already have their sign. We only go down, to the next number."
                            : row == 2 ? "In this row the same number still waits. After it gets its sign, the next number comes. Where is that?"
                            : row > 3 ? "That is more than one row down, so you gave a sign to more than one number. Do only the next one. Somebody else solves the rest."
                            : column == 7 ? "The sum stays 2, so you skipped the number. That is not allowed here. Every number gets a sign."
                            : "The number is 1. With a sign in front of it, how far can the sum move?")
                    .suppose("Suppose somebody already counted: 2 ways go on after the plus, and 1 way after the minus. How many ways are there from your place?")
                    .wrongJoin("the larger one", "That gives 2. But then you forget the way that goes on with a minus. It reaches the target too.")
                    .wrongJoin("add them, plus 1 for my sign", "That gives 4. But your sign is not a new way. It is only the next part of each of these ways.")
                    .join("add them", "#  +  #", "2 + 1 = 3. Every way goes on with a plus or a minus, never with both. So you count each way once.")
                    .wrongJoin("subtract, because of the minus", "That gives 1. But the minus belongs to the number, and `sum` already knows about it. Here you count ways, and the ways after a minus count too.")
                    .asks("Your formula always asks two more places. Who can answer without asking anybody? In the last row, no numbers are left. How many ways do you count there?")
                    .stop("No numbers left, on the target (★):", "f(target)", 1, 0, 1)
                    .stop("No numbers left, on another sum:", "f(another sum)", 0, 0, 1)
                    .fills(TargetSumRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] == 0 && stops[1] == 0 ? "Every place says 0. Some ways do reach the target, but nobody counts them."
                            : stops[0] == 1 ? "The start, in the middle of the top row, says " + values[0][COUNT] + ". That is every way to write the signs. Do they all end on the target?"
                            : "The start, in the middle of the top row, says " + values[0][COUNT] + ". Now it counts the ways that miss the target.")
                    .done("The start, in the middle of the top row, says 5. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Each number is the sum of two numbers in the row below: one step to the right for the plus, one step to the left for the minus. At the edge, one of them can be outside the table, so you don’t see it."))
            .trust(0, "f(new int[] {1, 1, 1, 1, 1}, 3, 2, 2)", 3, "`f` asks two places: one after a plus and one after a minus. What did you do with their answers in your formula?", "f(new int[] {1, 1, 1, 1, 1}, 3, 3, 3)", 2, "f(new int[] {1, 1, 1, 1, 1}, 3, 3, 1)", 1)
            .trust(0, "f(new int[] {4, 2, 1, 1}, 6, 1, 4)", 2, "The next number is `nums[i]`, and it isn’t always 1. Here it is 2.", "f(new int[] {4, 2, 1, 1}, 6, 2, 6)", 2, "f(new int[] {4, 2, 1, 1}, 6, 2, 2)", 0)
            .probe(1, "f(new int[] {1, 1, 1, 1, 1}, 3, 5, 3)", 1, "With no numbers left, on the target", "Every number has its sign, and the sum is right. How many ways did you just finish?")
            .probe(1, "f(new int[] {1, 1, 1, 1, 1}, 3, 5, 5)", 0, "With no numbers left, on another sum", "Every number has its sign, but the sum is 5 and not 3. This way doesn’t count.")
            .probe(1, "f(new int[] {1, 1, 1, 1, 1}, 3, 3, 3)", 2, "On the target, but with two numbers left", "The sum is 3 already, but the last two numbers still need a sign. Plus and minus, or minus and plus: both ways end on 3 again.")
            .solves("findTargetSumWays(new int[] {1, 1, 1, 1, 1}, 3)", 5)
            .solves("findTargetSumWays(new int[] {1, 1, 1, 1, 1}, -3)", 5)
            .solves("findTargetSumWays(new int[] {2, 3, 5}, 0)", 2)
            .solves("findTargetSumWays(new int[] {1}, 1)", 1)
            .solves("findTargetSumWays(new int[] {1}, 2)", 0)
            .solves("findTargetSumWays(new int[] {1, 0}, 1)", 2)
            .solves("findTargetSumWays(new int[] {0, 0, 1}, 1)", 4)
            .otherwise("Give every number a plus and a minus, also a 0. `+0` and `-0` are two different ways.")
            .before(1, "`f` tries both signs and adds the answers. But it never stops asking.")
            .before(2, "You count every way.")
            .memo("new Integer[5][11]", "f(new int[] {1, 1, 1, 1, 1}, 3, 0, 0)")
            .large("findTargetSumWays(new int[] {" + "1, ".repeat(31) + "1}, 0)", 601080390, "32 numbers", "")
            .mistake(0, "f(nums, target, i + 1, sum - nums[i])", "f(nums, target, i + 1, sum)", "i\\+1,sum\\)", "The sum stays the same, so you skip the number. That is not allowed here. Every number gets a plus or a minus.")
            .mistake(0, "return plus + minus", "return Math.max(plus, minus)", "Math\\.(max|min)", "You keep one of the two answers. But we don’t look for the best way, we count all of them.")
            .mistake(0, "return plus + minus", "return plus - minus", "returnplus-minus", "The minus belongs to the number, and `sum` already knows about it. Here you count ways. The ways after a minus count too.")
            .mistake(0, "return plus + minus", "return plus + minus + 1", "minus\\+1;|return1\\+", "Your sign is not a new way. It is only the next part of each way. Only an arrival counts.")
            .mistake(1, "if (i == nums.length) {\n            if (sum == target) return 1;\n            return 0;\n        }", "if (sum == target) return 1;\n        if (i == nums.length) return 0;",
                    "if\\(sum==target\\)\\{?return1;\\}?if\\(i", "You stop as soon as the sum is right. But the numbers that are left need a sign too, and they move the sum again. Look at the sum only when no numbers are left.")
            .mistake(1, "sum == target", "sum == 0", "sum==0", "Your `sum` starts at 0 and moves towards the target. So where must it be at the end?")
            .mistake(1, "i == nums.length", "i == nums.length - 1", "i==nums\\.length-1", "We count from 0, so the last number is at `nums.length - 1`. It still needs its sign.")
            .mistake(2, "sum + totalSum", "sum", "\\[i\\]\\[sum\\]", "Give the first number a minus. What is `sum` now? An array has no place with a negative index.")
            .mistake(2, "sum * 2 + 1", "sum + 1", "\\]\\[(sum|totalSum)\\+1\\]", "That is enough for the sums from 0 up. But the sum can also go down, just as far. How many different sums are there from the lowest to the highest?");

    /** The student's formula for every place: row i, and column 0 is the sum -5. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[COUNT + 1][2 * COUNT + 1];
        for (int i = 0; i <= COUNT; i++) for (int column = 0; column <= 2 * COUNT; column++) f[i][column] = ways(i, column - COUNT, stops);
        return f;
    }

    private static int ways(int i, int sum, int[] stops) {
        if (i == COUNT) return sum == TARGET ? stops[0] : stops[1];
        return ways(i + 1, sum + 1, stops) + ways(i + 1, sum - 1, stops);
    }

    private TargetSumRecipe() { }
}
