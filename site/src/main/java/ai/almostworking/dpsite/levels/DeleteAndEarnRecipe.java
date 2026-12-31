package ai.almostworking.dpsite.levels;

/** The Delete and Earn lesson: take a number or not, delete its neighbours, and put them back. The memo needs a sorted list. */
final class DeleteAndEarnRecipe {
    private static final int[] NUMS = {3, 4, 2};

    static final Recipe LESSON = new Recipe("delete-and-earn", "Delete and Earn", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] nums = {3, 4, 2};
                    System.out.println("Max points: " + new Solution().deleteAndEarn(nums));
                }

                public int deleteAndEarn(int[] nums) {
            todo3|        // TODO step 3: sort nums, create the memo, and give it to f
            todo3|        return f(nums, 0);
            done3|        Arrays.sort(nums);
            done3|        Integer[] dp = new Integer[nums.length];
            done3|        return f(nums, 0, dp);
                }

                // The most points when you decide from place i on. A 0 in nums is a deleted number
            todo3|    public int f(int[] nums, int i) {
            done3|    public int f(int[] nums, int i, Integer[] dp) {
            todo1|        // TODO step 1: when do we stop? And what if nums[i] is deleted?
            done1|        if (i >= nums.length) return 0;
            done1 todo3|        if (nums[i] == 0) return f(nums, i + 1);
            done3|        if (nums[i] == 0) return f(nums, i + 1, dp);
            done3|        if (dp[i] != null) return dp[i];

            todo0|        // TODO step 0: the best when you don't take nums[i]
            todo0|        int notTake = 0;   // for now
            done0 todo3|        int notTake = f(nums, i + 1);
            done3|        int notTake = f(nums, i + 1, dp);

                    // Take nums[i] and all its copies. Delete them and their neighbours, and keep them in del
                    int taken = nums[i];
                    int take = 0;
                    int[] del = new int[nums.length];
                    for (int j = 0; j < nums.length; j++) {
                        if (nums[j] == taken) take += taken;
                        if (Math.abs(nums[j] - taken) <= 1) {
                            del[j] = nums[j];
                            nums[j] = 0;
                        }
                    }
            todo0|        // TODO step 0: add the best of the numbers that are left
            done0 todo3|        take += f(nums, i + 1);
            done3|        take += f(nums, i + 1, dp);
            todo2|        // TODO step 2: put the deleted numbers back
            done2|        for (int j = 0; j < nums.length; j++) if (del[j] != 0) nums[j] = del[j];

            todo0|        // TODO step 0: which one do you return?
            todo0|        return -1;   // for now
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return Math.max(notTake, take);
            done3|        return dp[i] = Math.max(notTake, take);
                }
            }
            """)
            .formula(new FormulaMaker(2, 4)
                    .board((row, column) -> column == 3 ? "end" : row == 0 ? "" + NUMS[column] : "✗")
                    .at(0, 0, "i", "f(nums, i)", "You stand on the 3. The top row is the list as it is now. The bottom row is the same list after you take the 3: the 3 is used, and its neighbours 2 and 4 are deleted (✗). `f(nums, i)` is the most points from here on. Where can you be after your decision about the 3? Click the places.")
                    .possibility(0, 1, "not take", 6, "f(nums, i + 1)", "Don’t take it: nothing is deleted, and you go on to the 4.")
                    .possibility(1, 1, "take", 0, "points + f(fewer nums, i + 1)", "Take it: you get 3 points, and you go on in the list with the deleted numbers.")
                    .allFound("Take it or don’t take it, there is no third one. Both ways go on at the next place. Only the list is different.")
                    .otherwise((row, column) -> column == 0 ? (row == 0 ? "You stand here now. The 3 still waits for your decision." : "The 3 is used now. Which place comes after it?")
                            : row == 0 ? "That jumps over the 4. But you didn’t decide about the 4 yet. Go only one place on."
                            : "That is more than one place on. `f` finds out by itself that the next number is deleted. Go only one place on.")
                    .suppose("Suppose somebody already knows the two answers. If you don’t take the 3, the rest gives 6. If you take it, you have 3 points, and the rest gives 0. What is the most you can get?")
                    .wrongJoin("add them", "That gives 6 + 3 + 0 = 9, all the numbers together. But you can’t take the 3 and also not take it.")
                    .wrongJoin("always take", "That gives 3 + 0 = 3. But then the 4 and the 2 are gone, and they give 6.")
                    .join("the larger one", "max(#, #)", "6 is more than 3 + 0. So leave the 3 alone. We don’t know this before we try both.")
                    .wrongJoin("the smaller one", "That gives 3. But we want the most points, not the fewest.")
                    .asks("Your formula always asks about the next place. Who can answer without asking anybody? How many points are left there?")
                    .stop("After the last number:", "f(end)", 0, 0, 1)
                    .fills(DeleteAndEarnRecipe::fill)
                    .wrongStops((stops, values) -> "The first place says " + values[0][0] + ". But 4 + 2 is only 6. And the end of the list says 1. Who gives you a point there?")
                    .done("The first place says 6. You made the whole formula: the possibilities, how they come together, and the stop.",
                            "The top row is the list with every number. In the bottom row all is deleted, so nothing is left to earn."))
            .trust(0, "f(new int[] {2, 3, 4}, 0)", 6, "When you take the 2, you get its points and the best of the rest. When you don’t, you get only the best of the rest. Which one do you keep?", "f(new int[] {2, 3, 4}, 1)", 4)
            .probe(1, "f(new int[] {2, 3, 4}, 3)", 0, "After the last number", "No numbers are left there. How many points can you still get?")
            .probe(1, "f(new int[] {0, 0, 4}, 0)", 4, "On a deleted number", "The first two numbers are deleted. You can’t take them, but the 4 is still there.")
            .solves("deleteAndEarn(new int[] {3, 4, 2})", 6)
            .solves("deleteAndEarn(new int[] {2, 2, 3, 3, 3, 4})", 9)
            .solves("deleteAndEarn(new int[] {1, 3, 1})", 5)
            .solves("deleteAndEarn(new int[] {3, 1, 2})", 4)
            .solves("deleteAndEarn(new int[] {5, 5})", 10)
            .solves("deleteAndEarn(new int[] {1})", 1)
            .otherwise("Look at `nums` before and after a call of `f`. Is it the same list again?")
            .before(1, "`f` tries both and keeps the better one. But it never stops asking.")
            .before(2, "`f` stops at the right places. But it deletes numbers and never puts them back.")
            .before(3, "Every answer is right.")
            .memo("new Integer[3]", "f(new int[] {2, 3, 4}, 0)")
            .large("deleteAndEarn(new int[] {" + oneTo(50) + "})", 650, "the numbers from 1 to 50", "")
            .mistake(0, "Math.max(notTake, take)", "notTake + take", "notTake\\+take", "You can’t take a number and also not take it. Keep only one of the two.")
            .mistake(0, "Math.max(notTake, take)", "Math.min(notTake, take)", "Math\\.min", "We want the most points, not the fewest.")
            .mistake(0, "take += f(nums, i + 1)", "take += f(nums, i + 2)", "f\\(nums,i\\+2", "In House Robber you jump over the neighbour. Here the loop already deleted the neighbours, and it can be one number, many or none. So go only one place on.")
            .mistake(0, "take += f(nums, i + 1)", "take = f(nums, i + 1)", "take=f\\(", "`take` already has the points of the numbers that you took. Add the rest to it, or these points are lost.")
            .mistake(1, "if (nums[i] == 0) return f(nums, i + 1)", "if (nums[i] == 0) return 0", "nums\\[i\\]==0\\)\\{?return0", "A deleted number gives no points, but it is not the end of the list. Go on to the next place.")
            .mistake(1, "i >= nums.length", "i > nums.length", "i>nums\\.length", "We count from 0, so the last number is at `nums.length - 1`. At `nums.length` nothing is left.")
            .mistake(2, "        take += f(nums, i + 1);\n        for (int j = 0; j < nums.length; j++) if (del[j] != 0) nums[j] = del[j];",
                    "        for (int j = 0; j < nums.length; j++) if (del[j] != 0) nums[j] = del[j];\n        take += f(nums, i + 1);",
                    "nums\\[j\\]=del\\[j\\];\\}*take\\+=f", "You put the numbers back too early. The rest must be solved while they are deleted, or you take the neighbours too.")
            .mistake(2, "if (del[j] != 0) nums[j] = del[j]", "nums[j] = del[j]", "j\\+\\+\\)\\{?nums\\[j\\]=del\\[j\\]", "`del` is 0 for every number that you did not delete. When you copy that 0 too, you delete a number that should stay.")
            .mistake(2, "        for (int j = 0; j < nums.length; j++) if (del[j] != 0) nums[j] = del[j];\n", "", "^(?!.*nums\\[j\\]=del\\[j\\])", "All calls share one list. When a call returns, the numbers that it deleted are still missing for the others. Put them back.")
            .mistake(3, "        if (nums[i] == 0) return f(nums, i + 1, dp);\n        if (dp[i] != null) return dp[i];", "        if (dp[i] != null) return dp[i];\n        if (nums[i] == 0) return f(nums, i + 1, dp);",
                    "dp\\[i\\]!=null\\)\\{?returndp\\[i\\];\\}?if\\(nums\\[i\\]==0", "The memo knows the answer for the number at `i` when it is still there. Now it is deleted, so that answer is wrong. Look for a deleted number first, and read the memo after it.")
            .mistake(3, "        if (nums[i] == 0) return f(nums, i + 1, dp);\n", "", "^(?!.*nums\\[i\\][!=]=0)", "A deleted number must not use the memo. The answer there is for the number when it is still in the list. Go on to the next place before you read the memo.")
            .mistake(3, "        Arrays.sort(nums);\n", "", "^(?!.*sort\\()", "The memo knows only `i`. But in a list that isn’t sorted, a number after `i` can be deleted or not, so one place has more than one answer. Sort the list first.");

    /** The student's formula for both lists: all the numbers in the first row, and after taking the 3 in the second. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[2][4];
        for (int i = 0; i < 4; i++) {
            f[0][i] = best(NUMS.clone(), i, stops[0]);
            f[1][i] = best(new int[3], i, stops[0]);
        }
        return f;
    }

    private static int best(int[] nums, int i, int end) {
        if (i == nums.length) return end;
        if (nums[i] == 0) return best(nums, i + 1, end);
        int points = 0;
        int[] left = nums.clone();
        for (int j = 0; j < nums.length; j++) {
            if (nums[j] == nums[i]) points += nums[j];
            if (Math.abs(nums[j] - nums[i]) <= 1) left[j] = 0;
        }
        return Math.max(best(nums, i + 1, end), points + best(left, i + 1, end));
    }

    private static String oneTo(int n) {
        StringBuilder s = new StringBuilder("1");
        for (int k = 2; k <= n; k++) s.append(", ").append(k);
        return s.toString();
    }

    private DeleteAndEarnRecipe() { }
}
