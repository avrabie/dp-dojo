package ai.almostworking.dpsite.levels;

/** The Longest Palindromic Subsequence lesson. */
final class LongestPalindromicSubsequenceRecipe {
    private static final String WORD = "bbbab";

    static final Recipe LESSON = new Recipe("longest-palindromic-subsequence", "Longest Palindromic Subsequence", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    String s = "bbbab";
                    System.out.println("Longest Palindromic Subsequence: " + new Solution().longestPalindromeSubseq(s));
                }

                public int longestPalindromeSubseq(String s) {
            todo2|        // TODO step 2: create the memo, and give it to f
            todo2|        return f(s, 0, s.length() - 1);
            done2|        Integer[][] dp = new Integer[s.length()][s.length()];
            done2|        return f(s, 0, s.length() - 1, dp);
                }

                // The longest palindrome you can keep between index i and index j
            todo2|    public int f(String s, int i, int j) {
            done2|    public int f(String s, int i, int j, Integer[][] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i == j) return 1;
            done1|        if (i > j) return 0;
            done2|        if (dp[i][j] != null) return dp[i][j];
            todo0|        // TODO step 0: your formula, first for equal letters, then for different ones
            todo0|        return -1;   // for now
            done0 todo2|        // TODO step 2: remember the answer
            done0 todo2|        if (s.charAt(i) == s.charAt(j)) return 2 + f(s, i + 1, j - 1);
            done0 todo2|        return Math.max(f(s, i + 1, j), f(s, i, j - 1));
            done2|        if (s.charAt(i) == s.charAt(j)) return dp[i][j] = 2 + f(s, i + 1, j - 1, dp);
            done2|        return dp[i][j] = Math.max(f(s, i + 1, j, dp), f(s, i, j - 1, dp));
                }
            }
            """)
            .formula(new FormulaMaker(5, 5)
                    .board((row, column) -> row <= column ? WORD.substring(row, column + 1) : "")
                    .first(1)
                    .at(1, 3, "bba", "f(i, j)", "The row is `i`, the column is `j`, both from 0. Each cell shows the letters from `i` to `j`. You are at `bba`. Its ends `b` and `a` don’t match, so you can’t keep both. What can you try? Click the cells.")
                    .possibility(2, 3, "i →", 1, "f(i + 1, j)", "The left finger moves right: `i + 1`. You give up the `b` and keep looking in `ba`.")
                    .possibility(1, 2, "← j", 2, "f(i, j - 1)", "The right finger moves left: `j - 1`. You give up the `a` and keep looking in `bb`.")
                    .allFound("These are your two worlds. In each one, only one finger moved.")
                    .otherwise((row, column) -> row == 1 && column == 3 ? "You are here now. Which finger can you move?"
                            : row == 2 && column == 2 ? "Here both fingers moved, and both letters are gone. But one of them may still find a partner. Give up only one letter at a time."
                            : row > column ? "Here the left finger has passed the right one. No letters are left between them."
                            : row < 1 || column > 3 ? "The fingers never go back. They only move towards each other."
                            : "That is more than one move away. Move one finger by one letter. Somebody else solves the rest.")
                    .suppose("You visit both worlds and come back with two numbers. In `ba` you can keep 1 letter. In `bb` you can keep 2. What is the answer for `bba`?")
                    .wrongJoin("add them", "That gives 3, so all of `bba` would be a palindrome. It isn’t. The two worlds share the `b` in the middle, and you counted it twice. You can live in only one world.")
                    .wrongJoin("the smaller one", "That gives 1. But you were in the other world, and you saw `bb` there. Why would you throw it away?")
                    .join("the larger one", "max(#, #)", "The larger of 1 and 2 is 2. You can live in only one world, so you keep the better one.")
                    .wrongJoin("the larger one, plus 1 for my move", "That gives 3. But a move gives up a letter. It doesn’t add one to the palindrome.")
                    .asks("The fingers come closer with every move. Who can answer without asking anybody? These two places. How many letters can you keep there?")
                    .stop("Both fingers on the same letter:", "f(one letter)", 1, 0, 1, 2)
                    .stop("The fingers have passed each other:", "f(no letters)", 0, 0, 1)
                    .fills(LongestPalindromicSubsequenceRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] == 0 ? "Look at `i = 2`, `j = 3`, the letters `ba`. It says 0. Can you really keep nothing there?"
                            : stops[0] == 2 ? "Look at `i = 2`, `j = 3`, the letters `ba`. It says 2. Does `ba` read the same from both sides?"
                            : "Look at `i = 0`, `j = 1`, the letters `bb`. It says " + values[0][1] + ". How many letters does `bb` have?")
                    .done("The whole word is in the top right corner, with `i = 0` and `j = 4`. It says 4. You found the possibilities, how they come together, and the stops.",
                            "Different letters: the larger of the cell below and the cell to the left. Equal letters: both count, and the cell one down and one to the left knows the rest."))
            .trust(0, "f(\"bbbab\", 1, 3)", 2, "Here the letters are `b` and `a`. They don’t match, so `f` visits two worlds. Which of the two answers do you keep?", "f(\"bbbab\", 2, 3)", 1, "f(\"bbbab\", 1, 2)", 2)
            .trust(0, "f(\"bbbab\", 0, 4)", 4, "Here both letters are `b`. They match, so you keep both. How many letters is that, and which piece is still open?", "f(\"bbbab\", 1, 3)", 2)
            .probe(1, "f(\"bbbab\", 3, 3)", 1, "With both fingers on the same letter", "One letter reads the same from both sides. How many letters do you keep?")
            .probe(1, "f(\"bbbab\", 2, 1)", 0, "When the fingers have passed each other", "No letters are left between them, so there is nothing to keep.")
            .solves("longestPalindromeSubseq(\"bbbab\")", 4)
            .solves("longestPalindromeSubseq(\"bbabcbcab\")", 7)
            .solves("longestPalindromeSubseq(\"cbbd\")", 2)
            .solves("longestPalindromeSubseq(\"ab\")", 1)
            .solves("longestPalindromeSubseq(\"aa\")", 2)
            .solves("longestPalindromeSubseq(\"a\")", 1)
            .otherwise("Compare the letters under the two fingers. If they match, keep both and move both fingers. If not, try both worlds and keep the larger answer.")
            .before(1, "`f` knows what to do with equal letters and with different ones. But it never stops asking.")
            .before(2, "You find the longest palindrome.")
            .memo("new Integer[5][5]", "f(\"bbbab\", 0, 4)")
            .large("longestPalindromeSubseq(\"abcdefghijklmnopqrstuvwxyzabcdefgh\")", 3, "a word of 34 letters", "")
            .mistake(1, "if (i == j) return 1", "if (i == j) return 2", "i==j\\)\\{?return2", "Both fingers are on the same letter. It is one letter, so count it once.")
            .mistake(1, "if (i == j) return 1", "if (i == j) return 0", "i==j\\)\\{?return0", "One letter is left, and it reads the same from both sides. It can stand in the middle of your palindrome.")
            .mistake(1, "if (i > j) return 0", "if (i > j) return 1", "i>j\\)\\{?return1", "The fingers have passed each other. No letters are left, so there is nothing to count.")
            .mistake(0, "return 2 + f(s, i + 1, j - 1)", "return f(s, i + 1, j - 1)", "charAt\\(j\\)\\)\\{?return(dp\\[i\\]\\[j\\]=)?f\\(s,i\\+1,j-1", "The letters match and you move both fingers. But you forgot to count the two letters that you keep.")
            .mistake(0, "return 2 + f(s, i + 1, j - 1)", "return 1 + f(s, i + 1, j - 1)", "return(dp\\[i\\]\\[j\\]=)?1\\+f\\(s,i\\+1,j-1", "You keep a letter on the left and a letter on the right. How many letters is that?")
            .mistake(0, "return Math.max(f(s, i + 1, j), f(s, i, j - 1))", "return f(s, i + 1, j - 1)", "return(dp\\[i\\]\\[j\\]=)?f\\(s,i\\+1,j-1", "The letters don’t match, and you gave up both. One of them may still find a partner. Move only one finger in each world.")
            .mistake(0, "Math.max(f(s, i + 1, j), f(s, i, j - 1))", "f(s, i + 1, j) + f(s, i, j - 1)", "f\\(s,i\\+1,j\\)\\+f\\(s,i,j-1\\)", "You add the answers of the two worlds. But they share the letters in the middle, so you count those twice. You can live in only one world.");

    /** The student's formula for every cell, with their answers for one letter and for no letters. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[5][5];
        for (int i = 4; i >= 0; i--) {
            for (int j = 0; j < 5; j++) {
                f[i][j] = i == j ? stops[0] : i > j ? stops[1]
                        : WORD.charAt(i) == WORD.charAt(j) ? 2 + f[i + 1][j - 1] : Math.max(f[i + 1][j], f[i][j - 1]);
            }
        }
        return f;
    }

    private LongestPalindromicSubsequenceRecipe() { }
}
