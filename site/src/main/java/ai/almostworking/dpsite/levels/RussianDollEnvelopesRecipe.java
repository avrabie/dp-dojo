package ai.almostworking.dpsite.levels;

/** The Russian Doll Envelopes lesson. */
final class RussianDollEnvelopesRecipe {
    private static final int[][] ENVELOPES = {{1, 8}, {2, 3}, {2, 5}, {5, 4}, {6, 4}, {6, 7}};
    private static final String SORTED = "new int[][] {{1, 8}, {2, 3}, {2, 5}, {5, 4}, {6, 4}, {6, 7}}";
    private static final String MIXED = "new int[][] {{6, 4}, {5, 4}, {6, 7}, {2, 3}, {1, 8}, {2, 5}}";
    private static final String TIE = "new int[][] {{2, 3}, {2, 5}, {3, 6}}";

    static final Recipe LESSON = new Recipe("russian-doll-envelopes", "Russian Doll Envelopes", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[][] envelopes = {{6, 4}, {5, 4}, {6, 7}, {2, 3}, {1, 8}, {2, 5}};
                    System.out.println("Russian Doll Envelopes: " + new Solution().maxEnvelopes(envelopes));
                }

                public int maxEnvelopes(int[][] envelopes) {
            done2|        Arrays.sort(envelopes, Comparator.comparingInt(a -> a[0]));
            todo2|        // TODO step 2: a good order, and every start
            todo2|        return f(envelopes, 0);   // for now, only the first envelope
            done2 todo3|        // TODO step 3: create the memo, and give it to f
            done3|        int[] dp = new int[envelopes.length];
            done3|        Arrays.fill(dp, -1);
            done2|        int max = 0;
            done2|        for (int i = 0; i < envelopes.length; i++) {
            done2 todo3|            max = Math.max(max, f(envelopes, i));
            done3|            max = Math.max(max, f(envelopes, i, dp));
            done2|        }
            done2|        return max;
                }

                // The most envelopes in one doll, when envelopes[i] is the smallest one
            todo3|    public int f(int[][] envelopes, int i) {
            done3|    public int f(int[][] envelopes, int i, int[] dp) {
            done3|        if (dp[i] != -1) return dp[i];
            todo1|        // TODO step 1: when do we stop?
            todo1|        int best = 0;
            done1|        int best = 1;
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0|        for (int j = i + 1; j < envelopes.length; j++) {
            done0 todo3|            if (isSmaller(envelopes[i], envelopes[j])) best = Math.max(best, f(envelopes, j) + 1);
            done3|            if (isSmaller(envelopes[i], envelopes[j])) best = Math.max(best, f(envelopes, j, dp) + 1);
            done0|        }
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return best;
            done3|        return dp[i] = best;
                }

                // Does a fit inside b?
                private boolean isSmaller(int[] a, int[] b) {
                    return (a[0] < b[0]) && (a[1] < b[1]);
                }
            }
            """)
            .formula(new FormulaMaker(1, 6)
                    .board((row, column) -> ENVELOPES[column][0] + "×" + ENVELOPES[column][1])
                    .at(0, 1, "i", "f(i)", "The envelopes are sorted by width. You are the 2×3: width 2, height 3. `f(i)` is the most envelopes in one doll when you are the smallest one in it. Which envelope can come directly around you? Click every possibility.")
                    .first(1)
                    .possibility(0, 3, "→", 2, "f(i + 2)", "The 5×4 is wider and higher than you. So you fit inside.")
                    .possibility(0, 4, "→", 1, "f(i + 3)", "The 6×4 is wider and higher too. You may skip as many envelopes as you like.")
                    .possibility(0, 5, "→", 1, "f(i + 4)", "The 6×7 is wider and higher too. There is a lot of air around you, but that is allowed.")
                    .allFound("Every later envelope that is wider and higher can come around you. This time there are three. For another envelope there can be more, or none.")
                    .otherwise((row, column) -> column == 1 ? "This is you. Which envelope can come around you?"
                            : column == 0 ? "The 1×8 is higher, but it is narrower than you. You don’t fit inside."
                            : "The 2×5 is higher, but it has the same width as you. The same width is not enough. It must be wider and higher.")
                    .suppose("They answer: the doll that starts with the 5×4 has 2 envelopes, with the 6×4 it has 1, and with the 6×7 it has 1. How many envelopes has your biggest doll?")
                    .wrongJoin("the biggest one", "That gives 2. But that doll starts with the 5×4. You are inside it, so you count too.")
                    .wrongJoin("add them, plus 1", "That gives 5. But only one envelope can come directly around you. You can’t be inside three dolls at once.")
                    .join("the biggest one, plus 1", "1 + max(#, #, #)", "1 + 2 = 3: the 2×3 goes into the 5×4, and that goes into the 6×7. You choose the best next envelope, and you count yourself.")
                    .wrongJoin("the smallest one, plus 1", "That gives 2. But you want the most envelopes, and you may choose. Why take a small doll?")
                    .asks("Your formula asks every later envelope that you fit into. Who can answer without asking anybody? How many envelopes has a doll that starts there?")
                    .stop("You fit into no later envelope:", "f(6×7)", 1, 0, 1)
                    .fills(RussianDollEnvelopesRecipe::fill)
                    .wrongStops((stops, values) -> "The 6×7 says " + values[0][5] + ", and the 5×4 says " + values[0][3] + ". But the 5×4 fits into the 6×7. How many envelopes are that? Somebody forgot to count one.")
                    .done("The biggest number is 3: the 2×3, the 5×4 and the 6×7. You made the whole formula.",
                            "Every number is the biggest doll that starts with this envelope. The first one says only 1. So where is the answer?"))
            .trust(0, "f(" + SORTED + ", 1)", 3, "Ask every later envelope that `envelopes[i]` fits into. Keep the best answer, and count yourself.",
                    "f(" + SORTED + ", 2)", 2, "f(" + SORTED + ", 3)", 2, "f(" + SORTED + ", 4)", 1, "f(" + SORTED + ", 5)", 1)
            .trust(0, "f(" + TIE + ", 0)", 2, "The 2×3 doesn’t fit into the 2×5, because they have the same width. So it can’t come next.",
                    "f(" + TIE + ", 1)", 2, "f(" + TIE + ", 2)", 1)
            .probe(1, "f(" + SORTED + ", 5)", 1, "On the last envelope", "Nobody comes after the 6×7. But the 6×7 itself is there. How many envelopes is that?")
            .probe(1, "f(" + SORTED + ", 0)", 1, "On the 1×8", "Nobody is higher than the 1×8. But the 1×8 itself is there. How many envelopes is that?")
            .solves("maxEnvelopes(" + MIXED + ")", 3)
            .solves("maxEnvelopes(new int[][] {{5, 4}, {6, 4}, {6, 7}, {2, 3}})", 3)
            .solves("maxEnvelopes(new int[][] {{4, 5}, {4, 6}, {6, 7}, {2, 3}, {1, 1}})", 4)
            .solves("maxEnvelopes(new int[][] {{1, 1}, {1, 1}, {1, 1}})", 1)
            .solves("maxEnvelopes(new int[][] {{3, 1}, {2, 2}, {1, 3}})", 1)
            .solves("maxEnvelopes(new int[][] {{7, 9}})", 1)
            .otherwise("`f` knows only the dolls that start with one envelope, and it looks only at later ones. So sort first, then ask every envelope, and keep the biggest answer.")
            .before(1, "`f` asks the right envelopes and keeps the best answer. But an envelope with nobody around it says 0.")
            .before(2, "`f` is right for every start. But the program asks only the first envelope, and the envelopes stand in any order.")
            .before(3, "You find the biggest doll.")
            .memo("new int[] {-1, -1, -1, -1, -1, -1}", "f(" + SORTED + ", 1)")
            .large("maxEnvelopes(java.util.stream.IntStream.range(1, 41).mapToObj(k -> new int[] {k, k}).toArray(int[][]::new))", 40, "40 envelopes that all fit into each other", "")
            .mistake(0, "return best;", "return best + 1;", "intbest=1;.*return(best\\+1|1\\+best);", "You count yourself twice: once at the start, and once at the end.")
            .mistake(0, "isSmaller(envelopes[i], envelopes[j])", "isSmaller(envelopes[j], envelopes[i])", "isSmaller\\(envelopes\\[j\\],envelopes\\[i\\]\\)", "You ask who fits inside you. But `f` goes from the small envelope to the big ones. Who can come around you?")
            .mistake(0, "if (isSmaller(envelopes[i], envelopes[j])) ", "", "^(?!.*envelopes\\[i\\])", "You ask every later envelope. But do you fit into all of them? `isSmaller` can tell you.")
            .mistake(0, "f(envelopes, j) + 1", "f(envelopes, j)", "Math\\.max\\(best,f\\(envelopes,j\\)\\)(?!.*return(best\\+1|1\\+best);)", "The doll from `envelopes[j]` doesn’t count you. You are inside it, so it has one more.")
            .mistake(2, "max = Math.max(max, f(envelopes, i))", "max = f(envelopes, i)", "max=f\\(envelopes,i\\)", "You keep only the last answer. Keep the biggest one.")
            .mistake(2, "        Arrays.sort(envelopes, Comparator.comparingInt(a -> a[0]));\n", "", "^(?!.*sort).*Math\\.max\\(max,", "You ask every envelope. But `f` looks only at later ones, and these stand in any order. How must they stand, so that the envelope around you always comes later?")
            .mistake(2, "a -> a[0]", "a -> -a[0]", "->-a\\[0\\]|b\\[0\\]-a\\[0\\]|reverse", "Now the widest envelope stands first. But `f` starts with a small envelope and looks for bigger ones after it.");

    /** The student's formula for every envelope, with their answer where no later envelope fits around. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[1][6];
        for (int i = 5; i >= 0; i--) {
            int best = -1;
            for (int j = i + 1; j < 6; j++) {
                if (ENVELOPES[i][0] < ENVELOPES[j][0] && ENVELOPES[i][1] < ENVELOPES[j][1]) best = Math.max(best, f[0][j]);
            }
            f[0][i] = best == -1 ? stops[0] : 1 + best;
        }
        return f;
    }

    private RussianDollEnvelopesRecipe() { }
}
