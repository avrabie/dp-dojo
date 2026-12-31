package ai.almostworking.dpsite.levels;

/** The Partition Equal Subset Sum lesson: take or skip every number, until the left group has half of the sum. */
final class PartitionEqualSubsetSumRecipe {
    private static final int[] NUMS = {3, 2, 1, 2};
    private static final int HALF = 4;

    static final Recipe LESSON = new Recipe("partition-equal-subset-sum", "Partition Equal Subset Sum", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] nums = {3, 2, 1, 2};
                    System.out.println("Can partition: " + new Solution().canPartition(nums));
                }

                public boolean canPartition(int[] nums) {
                    int sum = sum(nums);
            todo2|        // TODO step 2: which sums can never be split?
            done2|        if (sum % 2 == 1) return false;
            todo3|        // TODO step 3: create the memo, and give it to f
            todo3|        return f(nums, 0, sum, 0);
            done3|        Boolean[][] memo = new Boolean[nums.length][sum / 2];
            done3|        return f(nums, 0, sum, 0, memo);
                }

                // The left group already adds up to `left`. Can it reach sum / 2 with the numbers from i on?
            todo3|    public boolean f(int[] nums, int left, int sum, int i) {
            done3|    public boolean f(int[] nums, int left, int sum, int i, Boolean[][] memo) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (left == sum / 2) return true;
            done1|        if (i == nums.length || left > sum / 2) return false;
            done3|        if (memo[i][left] != null) return memo[i][left];
            todo0|        // TODO step 0: your formula
            todo0|        return false;   // for now
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return f(nums, left + nums[i], sum, i + 1) || f(nums, left, sum, i + 1);
            done3|        return memo[i][left] = f(nums, left + nums[i], sum, i + 1, memo) || f(nums, left, sum, i + 1, memo);
                }

                private int sum(int[] nums) {
                    int sum = 0;
                    for (int i = 0; i < nums.length; i++) sum += nums[i];
                    return sum;
                }
            }
            """)
            .formula(new FormulaMaker(5, 5)
                    .board((row, column) -> column == HALF ? "★" : "" + column)
                    .at(2, 2, "left, i", "f(left, i)", "You stand in row 2, so `i = 2` and it is the turn of the number 1. The left group already has `left = 2`. `f(left, i)` says if you can still reach a ★ from there. What are the possibilities for the number 1? Click the places where you can be after your decision.")
                    .first(1)
                    .possibility(3, 3, "take", 0, "f(left + nums[i], i + 1)", "Take it: the left group grows from 2 to 3, and the next number comes.")
                    .possibility(3, 2, "skip", 1, "f(left, i + 1)", "Don’t take it: it goes to the right group. The left group stays at 2, and the next number comes.")
                    .allFound("Take it or don’t take it. There is no third one.")
                    .otherwise((row, column) -> row == 2 && column == 2 ? "You stand here now. The number 1 still waits for your decision."
                            : row < 2 ? "Those numbers already have their group. We only go down, to the next number."
                            : row == 2 ? "In this row it is still the turn of the number 1. After your decision the next number comes. Where is that?"
                            : row == 4 ? "That is two rows down, so you decided about two numbers. Decide only about the number 1. Somebody else solves the rest."
                            : column < 2 ? "The left group never gives a number back. Its sum can’t get smaller."
                            : "The left group would grow by 2, but the number is only 1.")
                    .suppose("Suppose somebody already knows the two answers, with 1 for yes and 0 for no. After “take” the answer is no, after “skip” it is yes. What is the answer for your place?")
                    .wrongJoin("yes, if both say yes", "That gives no. But you can’t do both. You choose one, and “skip” does reach the half.")
                    .wrongJoin("the answer of “take”", "That gives no. But then you forget that you may skip the number. That way does reach the half.")
                    .join("yes, if at least one says yes", "#  ||  #", "One good way is enough. In Java, “or” is `||`.")
                    .wrongJoin("add them", "That gives 0 + 1 = 1, and it looks right. But when both say yes, you get 2. That counts the ways, and the question is only: is it possible?")
                    .asks("Your formula always asks two more places. Who can answer without asking anybody? Choose 1 for yes and 0 for no.")
                    .stop("The left group has exactly half (★):", "f(half)", 1, 0, 1)
                    .stop("No numbers left, or more than half:", "f(no way)", 0, 0, 1)
                    .fills(PartitionEqualSubsetSumRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] == 0 && stops[1] == 0 ? "Every place says 0. Even with exactly half in the left group, nobody says yes."
                            : stops[0] == 1 ? "Every place says 1. Look at the first place of the last row: the left group has 0, and no numbers are left. Did you reach the half?"
                            : "Only the ★ places say 0. But what does the left group have there?")
                    .done("The first place says 1: yes, it is possible. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "1 means yes, 0 means no. A place says yes when “take” or “skip” leads to a yes."))
            .trust(0, "f(new int[] {3, 2, 1, 2}, 2, 8, 2)", true, "You may take the number or skip it. When is one yes enough?", "f(new int[] {3, 2, 1, 2}, 3, 8, 3)", false, "f(new int[] {3, 2, 1, 2}, 2, 8, 3)", true)
            .trust(0, "f(new int[] {3, 2, 1, 2}, 3, 8, 2)", true, "You may take the number or skip it. When is one yes enough?", "f(new int[] {3, 2, 1, 2}, 4, 8, 3)", true, "f(new int[] {3, 2, 1, 2}, 3, 8, 3)", false)
            .probe(1, "f(new int[] {3, 2, 1, 2}, 4, 8, 2)", true, "With half in the left group", "All numbers together are 8, and the left group has 4. What does the right group get?")
            .probe(1, "f(new int[] {3, 2, 1, 2}, 4, 8, 4)", true, "With half after the last number", "No numbers are left, but the left group has exactly half. That is a success.")
            .probe(1, "f(new int[] {3, 2, 1, 2}, 3, 8, 4)", false, "With no numbers left", "The left group has 3 and needs 4, but nothing can be added any more.")
            .probe(1, "f(new int[] {3, 2, 1, 2}, 5, 8, 3)", false, "With more than half", "The left group has 5 and needs 4. Its sum never gets smaller.")
            .solves("canPartition(new int[] {3, 2, 1, 2})", true)
            .solves("canPartition(new int[] {1, 5, 11, 5})", true)
            .solves("canPartition(new int[] {1, 2, 4})", false)
            .solves("canPartition(new int[] {1, 2, 3, 5})", false)
            .solves("canPartition(new int[] {2, 2, 2})", false)
            .solves("canPartition(new int[] {1, 1})", true)
            .solves("canPartition(new int[] {1})", false)
            .otherwise("Look at the sum of all numbers. In Java, `7 / 2` is 3. Can 7 be split into two equal halves?")
            .before(1, "`f` takes or skips, and one yes is enough. But it never stops asking.")
            .before(2, "`f` stops at the right places. But one kind of input still gets a wrong yes.")
            .before(3, "Every answer is right.")
            .memo("new Boolean[4][4]", "f(new int[] {3, 2, 1, 2}, 0, 8, 0)")
            .large("canPartition(new int[] {" + "100, ".repeat(34) + "99, 97})", false, "36 numbers", "")
            .mistake(0, ") || f(", ") && f(", "\\)&&f\\(", "With `&&` both ways must reach the half. But you choose only one of them, so one yes is enough.")
            .mistake(0, " || f(nums, left, sum, i + 1)", "", "returnf\\(nums,left\\+nums\\[i\\],sum,i\\+1\\);", "You always take the number. What if it belongs to the right group?")
            .mistake(0, "left + nums[i], sum, i + 1", "left + nums[i], sum - nums[i], i + 1", "sum-nums\\[i\\]", "`sum` is the sum of all numbers, and it never changes. Only `left` grows.")
            .mistake(0, "left + nums[i], sum, i + 1", "left + nums[i], sum, i", "left\\+nums\\[i\\],sum,i\\)", "You take the number, but it stays in front of you. Then you can take it again and again. Go on to `i + 1`.")
            .mistake(1, "if (left == sum / 2) return true;\n        if (i == nums.length || left > sum / 2) return false;", "if (i == nums.length || left > sum / 2) return false;\n        if (left == sum / 2) return true;",
                    "i==nums\\.length[\\s\\S]*returnfalse;[\\s\\S]*left==sum/2", "The order matters. When the last number fills the left group to exactly half, both stops fit. Ask about the half first.")
            .mistake(1, "left == sum / 2", "left == sum", "left==sum\\)", "`sum` is everything. The left group needs only half of it, and the other half goes to the right.")
            .mistake(1, "i == nums.length || left", "i == nums.length && left", "i==nums\\.length&&left>", "One of the two is enough to stop: no numbers left, or already more than half.")
            .mistake(2, "sum % 2 == 1", "sum % 2 == 0", "sum%2==0\\)\\{?returnfalse", "`sum % 2` is what remains after dividing by 2. For an even sum that is 0, and an even sum may still work.");

    /** The student's formula for every place, with 1 for yes: row i, column left. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[5][5];
        for (int i = 4; i >= 0; i--) {
            for (int left = 4; left >= 0; left--) {
                if (left == HALF) f[i][left] = stops[0];
                else if (i == 4) f[i][left] = stops[1];
                else f[i][left] = Math.max(left + NUMS[i] > HALF ? stops[1] : f[i + 1][left + NUMS[i]], f[i + 1][left]);
            }
        }
        return f;
    }

    private PartitionEqualSubsetSumRecipe() { }
}
