package ai.almostworking.dpsite.levels;

/** The Longest Common Subsequence program that students complete on the page, and what it looks like after each step. */
public final class WordsCode {
    public static final String CLASS_NAME = "Solution";
    public static final int STEPS = 4;

    /** The first cases need only the step for the same letter. The words of the lesson come right after them. */
    static final String[][] CASES = {{"one", "one"}, {"a", "a"}, {"longest", "stone"}, {"ab", "b"}, {"b", "ab"}, {"abc", "def"}, {"abcde", "ace"}, {"bl", "yby"}, {"abcba", "abcbcba"}};
    static final int SAME = 2;
    static final int LESSON_CASE = 2;

    /** Two long words, which take far too long without a memo, and two that share no letter at all. */
    static final String[] LARGE = {times("abcde"), times("fghia")};
    static final String[] NOTHING = {times("abcde"), times("fghij")};

    private static final String PROGRAM = """
            import java.util.*;

            class Solution {

                public static void main(String[] args) {
                    System.out.println("longest: " + new Solution().longestCommonSubsequence("longest", "stone"));
                }

                public int longestCommonSubsequence(String text1, String text2) {
            #start
                }

                // The longest word that text1 from letter i on and text2 from letter j on share
                public int f(#parameters) {
            #f
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "longest-common-subsequence"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "Longest Common Subsequence"; }
        @Override public String signature() { return "public int longestCommonSubsequence(String text1, String text2)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return WordsCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return WordsCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return WordsCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return WordsCode.beforeStep(step); }
        @Override public String checkElsewhere() { return "To check it, submit it on LeetCode."; }
        @Override public Picture picture(RunCheck.Report r) { return null; }
    };

    private WordsCode() { }

    private static String times(String part) {
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < 8; k++) s.append(part);
        return s.toString();
    }

    /** The program with the first steps solved: 0 is the starter, 4 is the finished program. */
    public static String solvedUpTo(int steps) {
        boolean memo = steps >= 4;
        String pass = memo ? ", memo)" : ")";
        String start = memo ? "        int[][] memo = new int[text1.length()][text2.length()];\n        for (int[] row : memo) Arrays.fill(row, -1);\n        return f(text1, text2, 0, 0, memo);"
                : "        // TODO step 3: create memo, fill it with -1, and give it to f\n        return f(text1, text2, 0, 0);";
        StringBuilder f = new StringBuilder();
        f.append(steps < 1 ? "        // TODO step 0: when do we stop?\n" : "        if (i == text1.length() || j == text2.length()) return 0;\n");
        f.append(memo ? "        if (memo[i][j] != -1) return memo[i][j];\n" : "        // TODO step 3: read the memo\n");
        if (steps < 2) f.append("        // TODO step 1: the two letters are the same\n");
        else f.append("        if (text1.charAt(i) == text2.charAt(j)) {\n            return 1 + f(text1, text2, i + 1, j + 1").append(pass).append(";\n        }\n");
        if (steps < 3) {
            f.append("        // TODO step 2: they are different, so skip one of them\n        return -1;   // for now");
        } else {
            f.append("        int skip1 = f(text1, text2, i + 1, j").append(pass).append(";\n");
            f.append("        int skip2 = f(text1, text2, i, j + 1").append(pass).append(";\n");
            f.append(memo ? "        return memo[i][j] = Math.max(skip1, skip2);" : "        return Math.max(skip1, skip2);   // TODO step 3: store it in the memo");
        }
        return PROGRAM.replace("#start", start).replace("#parameters", "String text1, String text2, int i, int j" + (memo ? ", int[][] memo" : "")).replace("#f", f.toString());
    }

    static String beforeStep(int step) {
        return switch (step) {
            case 1 -> "`f` stops when one word is at its end. ";
            case 2 -> "`f` counts equal letters. ";
            case 3 -> "Every answer is right. But two words of 20 letters can already need more than 100 billion calls. ";
            default -> "";
        };
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = RunMarks.flat(source);
        String start = ".*intf\\(String\\w+,String\\w+,int\\w+,int\\w+";
        boolean withMemo = flat.matches(start + ",int\\[\\]\\[\\]\\w+\\)\\{.*");
        boolean asksF = !flat.matches(".*private(static)?intf\\(.*") && (withMemo || flat.matches(start + "\\)\\{.*"));
        StringBuilder body = new StringBuilder();
        String lesson = words(CASES[LESSON_CASE]);
        // Run asks f directly about the end of each word, so a missing stop shows first.
        if (asksF) {
            for (String at : new String[] {"7, 2", "3, 5"}) {
                String mark = at.replace(", ", ",") + " ";
                body.append(RunMarks.attempt("\"@f " + mark + "\" + new Solution().f(" + lesson + ", " + at + (withMemo ? ", memo()" : "") + ")", "@ferror " + mark));
            }
        }
        for (int k = 0; k < CASES.length; k++) {
            body.append(RunMarks.attempt("\"@length " + k + " \" + new Solution().longestCommonSubsequence(" + words(CASES[k]) + ")", "@error " + k + " "));
        }
        // The page counts the answers in the student's memo for the words of the lesson.
        if (asksF && withMemo) {
            body.append("        int[][] memo = memo();\n")
                    .append(RunMarks.attempt("\"@memo \" + new Solution().f(" + lesson + ", 0, 0, memo) + \" \" + java.util.Arrays.deepToString(memo)", "@memoerror "));
        }
        if (WordsCheck.triesMemo(source)) {
            body.append("        System.out.println(\"@many\");\n")
                    .append(RunMarks.attempt("\"@large \" + new Solution().longestCommonSubsequence(" + words(LARGE) + ")", "@largeerror "))
                    // When no letter is shared, a memo that uses 0 for "not solved yet" doesn't help.
                    .append(RunMarks.attempt("\"@zeros \" + new Solution().longestCommonSubsequence(" + words(NOTHING) + ")", "@zeroserror "));
        }
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n"
                + "    public static void main(String[] args) {\n"
                + body
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            Solution." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n\n"
                + "    static int[][] memo() {\n"
                + "        int[][] memo = new int[8][6];\n"
                + (RunMarks.fillsMinusOne(flat) ? "        for (int[] row : memo) java.util.Arrays.fill(row, -1);\n" : "")
                + "        return memo;\n"
                + "    }\n"
                + "}\n";
    }

    private static String words(String[] w) {
        return "\"" + w[0] + "\", \"" + w[1] + "\"";
    }
}
