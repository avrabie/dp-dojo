package ai.almostworking.dpsite.levels;

/** The Longest Increasing Subsequence lesson. */
final class LongestIncreasingSubsequenceRecipe {
    private static final int[] NUMBERS = {10, 9, 2, 5, 3, 7, 101, 18};
    private static final String ROW = "new int[] {10, 9, 2, 5, 3, 7, 101, 18}";

    static final Recipe LESSON = new Recipe("longest-increasing-subsequence", "Longest Increasing Subsequence", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] arr = {10, 9, 2, 5, 3, 7, 101, 18};
                    System.out.println("Longest Increasing Subsequence: " + new Solution().longestIncreasingSubsequence(arr));
                }

                public int longestIncreasingSubsequence(int[] arr) {
            todo2|        // TODO step 2: try every start
            todo2|        return f(arr, 0);   // for now, only the first number
            done2 todo3|        // TODO step 3: create the memo, and give it to f
            done3|        int[] dp = new int[arr.length];
            done2|        int max = 0;
            done2|        for (int i = 0; i < arr.length; i++) {
            done2 todo3|            max = Math.max(max, f(arr, i));
            done3|            max = Math.max(max, f(arr, i, dp));
            done2|        }
            done2|        return max;
                }

                // The length of the longest chain that starts with arr[i]
            todo3|    public int f(int[] arr, int i) {
            done3|    public int f(int[] arr, int i, int[] dp) {
            done3|        if (dp[i] != 0) return dp[i];
            todo1|        // TODO step 1: when do we stop?
            todo1|        int longest = 0;
            done1|        int longest = 1;
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0|        for (int j = i + 1; j < arr.length; j++) {
            done0 todo3|            if (arr[j] > arr[i]) longest = Math.max(longest, f(arr, j) + 1);
            done3|            if (arr[j] > arr[i]) longest = Math.max(longest, f(arr, j, dp) + 1);
            done0|        }
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return longest;
            done3|        return dp[i] = longest;
                }
            }
            """)
            .formula(new FormulaMaker(1, 8)
                    .board((row, column) -> "" + NUMBERS[column])
                    .at(0, 3, "i", "f(i)", "You stand on the 5, and it is in your chain. `f(i)` is the length of the longest chain that starts with your number. Which number can come next in the chain? Click every possibility.")
                    .first(2)
                    .possibility(0, 5, "→", 2, "f(i + 2)", "The 7 comes later and is bigger. So it can be the next one.")
                    .possibility(0, 6, "→", 1, "f(i + 3)", "The 101 is bigger too. You may jump over as many numbers as you like.")
                    .possibility(0, 7, "→", 1, "f(i + 4)", "The 18 is bigger than 5. That it is smaller than 101 doesn’t matter, because you jump over the 101.")
                    .allFound("Every later number that is bigger can be the next one. This time there are three. For another number there can be more, or none.")
                    .otherwise((row, column) -> column == 3 ? "You stand here now. Which number can come after this one?"
                            : column < 3 ? "This number stands before you. The chain only goes on to the right."
                            : "The 3 comes later, but it is smaller than 5. A chain must go up.")
                    .suppose("They answer: the longest chain from the 7 has 2 numbers, from the 101 it has 1, and from the 18 it has 1. How long is your longest chain?")
                    .wrongJoin("the longest one", "That gives 2. But that chain starts with the 7. You stand in front of it, and you are in the chain too.")
                    .wrongJoin("add them, plus 1", "That gives 5. But only one number can be the next one. You can’t follow three chains at once.")
                    .join("the longest one, plus 1", "1 + max(#, #, #)", "1 + 2 = 3, for example 5, 7, 101. You choose the best next number, and you count yourself.")
                    .wrongJoin("the shortest one, plus 1", "That gives 2. But you want the longest chain, and you may choose. Why take a short one?")
                    .asks("Your formula asks every bigger number that comes later. Who can answer without asking anybody? How long is the longest chain that starts there?")
                    .stop("No bigger number comes later:", "f(18)", 1, 0, 1)
                    .fills(LongestIncreasingSubsequenceRecipe::fill)
                    .wrongStops((stops, values) -> "The 18 says " + values[0][7] + ", and the 7 says " + values[0][5] + ". But 7, 18 is a chain. How many numbers does it have? Somebody forgot to count one.")
                    .done("The biggest number is 4, for example 2, 5, 7, 101. You made the whole formula.",
                            "Every number is the length of the longest chain that starts there. The first one says only 2. So where is the answer?"))
            .trust(0, "f(" + ROW + ", 3)", 3, "Ask every later number that is bigger than `arr[i]`. Keep the longest answer, and count yourself.",
                    "f(" + ROW + ", 4)", 3, "f(" + ROW + ", 5)", 2, "f(" + ROW + ", 6)", 1, "f(" + ROW + ", 7)", 1)
            .trust(0, "f(new int[] {2, 2, 3}, 0)", 2, "The second 2 is not bigger than the first one. So it can’t be the next number.",
                    "f(new int[] {2, 2, 3}, 1)", 2, "f(new int[] {2, 2, 3}, 2)", 1)
            .probe(1, "f(" + ROW + ", 7)", 1, "On the last number", "Nobody comes after the 18. But the 18 itself is a chain. How many numbers does it have?")
            .probe(1, "f(" + ROW + ", 6)", 1, "On the 101", "No bigger number comes after the 101. But the 101 itself is a chain. How many numbers does it have?")
            .solves("longestIncreasingSubsequence(" + ROW + ")", 4)
            .solves("longestIncreasingSubsequence(new int[] {10, 22, 9, 33, 21, 50, 41, 60, 80})", 6)
            .solves("longestIncreasingSubsequence(new int[] {3, 1, 4, 2, 5})", 3)
            .solves("longestIncreasingSubsequence(new int[] {7, 7, 7})", 1)
            .solves("longestIncreasingSubsequence(new int[] {5, 6, 1})", 2)
            .solves("longestIncreasingSubsequence(new int[] {4})", 1)
            .otherwise("`f` knows only the chains that start with one number. The longest chain can start anywhere. So ask every number, and keep the biggest answer.")
            .before(1, "`f` asks the right numbers and keeps the longest answer. But a number with nobody after it says 0.")
            .before(2, "`f` is right for every start. But the program asks only the first number.")
            .before(3, "You find the longest chain.")
            .memo("new int[8]", "f(" + ROW + ", 0)")
            .large("longestIncreasingSubsequence(java.util.stream.IntStream.range(0, 40).toArray())", 40, "40 numbers that only go up", "")
            .mistake(0, "return longest;", "return longest + 1;", "intlongest=1;.*return(longest\\+1|1\\+longest);", "You count yourself twice: once at the start, and once at the end.")
            .mistake(0, "int j = i + 1", "int j = 0", "intj=0", "The chain only goes on to the right. Where is the first number after `arr[i]`?")
            .mistake(0, "if (arr[j] > arr[i]) ", "", "^(?!.*if\\(arr)", "You ask every later number, also the smaller ones. Who can really come next in the chain?")
            .mistake(0, "arr[j] > arr[i]", "arr[j] >= arr[i]", "arr\\[j\\]>=arr\\[i\\]|arr\\[i\\]<=arr\\[j\\]", "An equal number is not bigger. The chain must go up at every step.")
            .mistake(0, "arr[j] > arr[i]", "arr[j] < arr[i]", "arr\\[j\\]<arr\\[i\\]|arr\\[i\\]>arr\\[j\\]", "Now your chain goes down. The next number must be bigger than `arr[i]`.")
            .mistake(0, "f(arr, j) + 1", "f(arr, j)", "Math\\.max\\(longest,f\\(arr,j\\)\\)(?!.*return(longest\\+1|1\\+longest);)", "The chain from `arr[j]` doesn’t count you. You stand in front of it, so it is one longer.")
            .mistake(2, "max = Math.max(max, f(arr, i))", "max = f(arr, i)", "max=f\\(arr,i\\)", "You keep only the last answer. Keep the biggest one.");

    /** The student's formula for every number, with their answer where no bigger number comes later. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[1][8];
        for (int i = 7; i >= 0; i--) {
            int best = -1;
            for (int j = i + 1; j < 8; j++) if (NUMBERS[j] > NUMBERS[i]) best = Math.max(best, f[0][j]);
            f[0][i] = best == -1 ? stops[0] : 1 + best;
        }
        return f;
    }

    private LongestIncreasingSubsequenceRecipe() { }
}
