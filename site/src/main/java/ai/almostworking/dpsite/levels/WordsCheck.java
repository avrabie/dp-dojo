package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;

/**
 * Looks at what the student's Longest Common Subsequence printed in the browser, and finds the first step that isn't
 * right yet. Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 */
public final class WordsCheck {
    private record Problem(int step, String message, String why) { }

    private WordsCheck() { }

    public static Report check(String source, String output, Ending ending) {
        String console;
        int main = output.indexOf("@main\n");
        if (main >= 0) {
            console = output.substring(main + 6);
            output = output.substring(0, main);
            ending = Ending.FINISHED;
        } else {
            console = output.replaceAll("(?m)^@.*\n?", "");
        }
        Problem p = problem(source, output, ending);
        int[][] rows = {};
        if (p != null) return new Report(p.step, p.message, p.why, new int[0], rows, -1, null, console);
        String memo = RunMarks.after(output, "@memo ");
        String shown = "";
        if (memo != null && RunMarks.fillsMinusOne(RunMarks.flat(source))) {
            int solved = 0;
            for (String cell : memo.substring(memo.indexOf('[')).split(",")) if (!cell.contains("-1")) solved++;
            shown = " For `longest` and `stone`, `f` wrote down " + solved + " answers in the memo.";
        }
        return new Report(WordsCode.STEPS, "Every step is right, even for two words of 40 letters." + shown, "", new int[0], rows, -1, null, console);
    }

    private static Problem problem(String source, String output, Ending ending) {
        String flat = RunMarks.flat(source);
        boolean memo = triesMemo(source);
        int wrong = 0;
        while (wrong < WordsCode.CASES.length && ("" + longest(WordsCode.CASES[wrong])).equals(RunMarks.after(output, "@length " + wrong + " "))) wrong++;
        if (wrong < WordsCode.CASES.length) {
            Problem stop = stop(output, memo);
            return stop != null ? stop : answer(flat, output, ending, memo, wrong);
        }

        if (!memo) return new Problem(3, "Every answer is right, but `f` solves the same two endings again and again.", "");
        String large = RunMarks.after(output, "@large ");
        if (large == null) {
            String why = !flat.matches(".*\\w\\[\\w+\\]\\[\\w+\\]=[^=].*") ? "`f` never writes in the memo. Store the result before you return it: `return memo[i][j] = Math.max(skip1, skip2);`"
                    : "`f` stores answers but doesn't use them. Check `if (memo[i][j] != -1) return memo[i][j];` right after the stop, and pass the same memo to every call.";
            return new Problem(3, "The short words are right, but two words of 40 letters take too long. The memo doesn't help yet.", why);
        }
        int right = longest(WordsCode.LARGE);
        if (!large.equals("" + right)) {
            return new Problem(3, "The short words are right, but for two words of 40 letters you return " + large + " instead of " + right + ".", "Store in `memo[i][j]` the same value that you return.");
        }
        if (RunMarks.after(output, "@zeros ") == null) {
            return new Problem(3, "Your memo works, but not when the words share no letter. Then two words of 40 letters take too long.",
                    "You use 0 for “not solved yet”, but 0 can also be a real answer. `f` can't see that the cell was solved, and solves it again. Fill the memo with -1, and check for -1.");
        }
        return null;
    }

    /** Step 0: when one word is at its end, no pair is left. */
    private static Problem stop(String output, boolean memo) {
        for (String at : new String[] {"7,2", "3,5"}) {
            boolean first = at.startsWith("7");
            String where = "When `" + (first ? "text1" : "text2") + "` is at its end, `f` ";
            String test = first ? "`i == text1.length()`" : "`j == text2.length()`";
            String error = RunMarks.after(output, "@ferror " + at + " ");
            if (error != null) {
                String message = where + "stopped with `" + RunMarks.name(error) + "`.";
                return memo ? new Problem(3, message, "Check for the end of both words first, and read `memo[i][j]` after that.")
                        : new Problem(0, message, "There is no letter there. When " + test + ", return 0 at once, before you compare letters.");
            }
            String value = RunMarks.after(output, "@f " + at + " ");
            if (value == null) {
                if (output.contains("@length ") || output.contains("@error ")) return null;
                return first || output.contains("@f 7,2 ") ? new Problem(0, where + "doesn't stop.", "When " + test + ", return 0, without calling `f` again.") : null;
            }
            if (!value.equals("0")) return new Problem(0, where + "returns " + value + ", but no pair of letters is left.", "When " + test + ", return 0.");
        }
        return null;
    }

    private static Problem answer(String flat, String output, Ending ending, boolean memo, int k) {
        String[] words = WordsCode.CASES[k];
        int step = memo ? 3 : k < WordsCode.SAME ? 1 : 2;
        String where = "For `" + words[0] + "` and `" + words[1] + "`, ";
        String error = RunMarks.after(output, "@error " + k + " ");
        if (error != null) {
            return new Problem(step, where + "your program stopped with `" + RunMarks.name(error) + "`.",
                    error.contains("NullPointer") ? "`memo` was never created. Create it in `longestCommonSubsequence`, and give it to `f`."
                            : !error.contains("IndexOutOfBounds") ? ""
                            : memo ? "An index is outside its array. The memo needs a row for every letter of `text1` and a column for every letter of `text2`, and `f` must check for the end of a word before it reads the memo."
                            : "An index is outside its word. Check for the end of both words before you compare letters.");
        }
        String value = RunMarks.after(output, "@length " + k + " ");
        if (value == null) {
            return new Problem(step, RunMarks.ended(ending), ending == Ending.TOO_MUCH_OUTPUT ? "Print less inside `f`, because it is called very often."
                    : "Each call must move on: both fingers on the same letter, or one of them on different letters.");
        }
        String message = where + "your answer is " + value + ", but the right one is " + longest(words) + ".";
        if (memo && value.equals("0") && flat.contains("!=-1") && !RunMarks.fillsMinusOne(flat)) {
            return new Problem(3, message, "The memo starts with zeros, and 0 isn't -1, so `f` thinks every cell is already solved. Fill it with -1: `for (int[] row : memo) Arrays.fill(row, -1);`");
        }
        if (memo && value.equals("-1")) return new Problem(3, message, "`f` returned a cell that is still -1, the mark for “not solved yet”. Return `memo[i][j]` only when it isn't -1.");
        String why;
        if (step == 1) {
            why = !flat.contains("i+1,j+1") ? "Both letters are used, so move both fingers: `f(text1, text2, i + 1, j + 1)`."
                    : !flat.contains("1+f(") && !flat.contains("+1;") ? "Count this pair: add 1 to the answer for the rest."
                    : "When `text1.charAt(i) == text2.charAt(j)`, return `1 + f(text1, text2, i + 1, j + 1)`.";
        } else if (flat.contains("Math.min(")) {
            why = "You want the longest word, so take the larger one with `Math.max`.";
        } else if (!flat.matches(".*i\\+1,j[,)].*")) {
            why = "You can also skip the letter of `text1`, and stay in `text2`: `f(text1, text2, i + 1, j)`.";
        } else if (!flat.matches(".*,i,j\\+1.*")) {
            why = "You can also skip the letter of `text2`, and stay in `text1`: `f(text1, text2, i, j + 1)`.";
        } else {
            why = "On different letters, return the larger one of `f(text1, text2, i + 1, j)` and `f(text1, text2, i, j + 1)`. Don't add anything, because no pair was found.";
        }
        return new Problem(step, message, why);
    }

    /** True when the program looks into a table or a map. Then Run also tries long words. */
    static boolean triesMemo(String source) {
        String flat = RunMarks.flat(source);
        return !RunMarks.tables(flat).isEmpty() || RunMarks.usesMap(flat);
    }

    static int longest(String[] words) {
        int m = words[0].length();
        int n = words[1].length();
        int[][] best = new int[m + 1][n + 1];
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                best[i][j] = words[0].charAt(i) == words[1].charAt(j) ? 1 + best[i + 1][j + 1] : Math.max(best[i + 1][j], best[i][j + 1]);
            }
        }
        return best[0][0];
    }
}
