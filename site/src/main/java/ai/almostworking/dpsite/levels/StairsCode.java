package ai.almostworking.dpsite.levels;

/** The Climbing Stairs program that students complete on the page, and what it looks like after each step. */
public final class StairsCode {
    public static final String CLASS_NAME = "Solution";
    public static final int STEPS = 3;

    /** The staircase that Run looks at closely, and the ones that the student's method is tried on. */
    static final int CLOSE = 5;
    static final int[] CASES = {1, 2, 3, CLOSE, 10};
    /** The largest staircase on LeetCode. Plain recursion needs almost 6 billion calls for it. */
    static final int MANY = 45;

    private static final String PROGRAM = """
            import java.util.*;

            class Solution {

                public static void main(String[] args) {
                    System.out.println("ways: " + new Solution().climbStairs(5));
                }

                public int climbStairs(int n) {
            #start
                }

                // In how many ways can you climb from step i to step n?
                public int f(#parameters) {
            #f
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "climbing-stairs"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "Climbing Stairs"; }
        @Override public String signature() { return "public int climbStairs(int n)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return StairsCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return StairsCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return StairsCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return StairsCode.beforeStep(step); }
        @Override public String checkElsewhere() { return "To check it, submit it on LeetCode."; }
        @Override public Picture picture(RunCheck.Report r) { return null; }
    };

    private StairsCode() { }

    /** The program with the first steps solved: 0 is the starter, 3 is the finished program. */
    public static String solvedUpTo(int steps) {
        boolean memo = steps >= 3;
        String start = memo ? "        int[] dp = new int[n];\n        Arrays.fill(dp, -1);\n        return f(n, 0, dp);"
                : "        // TODO step 2: create dp, fill it with -1, and give it to f\n        return f(n, 0);";
        StringBuilder f = new StringBuilder();
        f.append(steps < 1 ? "        // TODO step 0: when do we finish?\n" : "        if (n == i) return 1;\n        if (i > n) return 0;\n");
        f.append(memo ? "        if (dp[i] != -1) return dp[i];\n" : "        // TODO step 2: read dp[i]\n");
        if (steps < 2) f.append("        // TODO step 1: take 1 step, or 2\n        return 0;   // for now");
        else if (memo) f.append("        return dp[i] = f(n, i + 1, dp) + f(n, i + 2, dp);");
        else f.append("        return f(n, i + 1) + f(n, i + 2);   // TODO step 2: store it in dp[i]");
        return PROGRAM.replace("#start", start).replace("#parameters", memo ? "int n, int i, int[] dp" : "int n, int i").replace("#f", f.toString());
    }

    static String beforeStep(int step) {
        return switch (step) {
            case 1 -> "On the top `f` returns 1, and past it 0. ";
            case 2 -> "Every answer is right. But for " + MANY + " steps, this code makes almost 6 billion calls. ";
            default -> "";
        };
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = StairsCheck.flat(source);
        boolean withMemo = flat.matches(".*intf\\(int\\w+,int\\w+,int\\[\\]\\w+\\)\\{.*");
        boolean hidden = flat.matches(".*private(static)?intf\\(.*");
        StringBuilder probes = new StringBuilder();
        // Run asks f directly for the top and one step past it, so a missing stop shows before anything else.
        if (!hidden && (withMemo || flat.matches(".*intf\\(int\\w+,int\\w+\\)\\{.*"))) {
            for (int i = CLOSE; i <= CLOSE + 1; i++) {
                probes.append(attempt("\"@f " + i + " \" + new Solution().f(" + CLOSE + ", " + i + (withMemo ? ", new int[" + CLOSE + "]" : "") + ")", "@ferror " + i + " "));
            }
        }
        StringBuilder cases = new StringBuilder();
        for (int n : CASES) cases.append(attempt("\"@ways " + n + " \" + new Solution().climbStairs(" + n + ")", "@error " + n + " "));
        // The page shows the student's memo for a small staircase.
        String memo = !hidden && withMemo ? "        int[] dp = new int[" + CLOSE + "];\n"
                + (StairsCheck.fillsMinusOne(flat) ? "        java.util.Arrays.fill(dp, -1);\n" : "")
                + attempt("\"@memo \" + new Solution().f(" + CLOSE + ", 0, dp) + \" \" + java.util.Arrays.toString(dp)", "@memoerror ") : "";
        String many = StairsCheck.triesMemo(source) ? "        System.out.println(\"@many\");\n"
                + attempt("\"@ways " + MANY + " \" + new Solution().climbStairs(" + MANY + ")", "@error " + MANY + " ") : "";
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n"
                + "    public static void main(String[] args) {\n"
                + probes + cases + memo + many
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            Solution." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n"
                + "}\n";
    }

    private static String attempt(String print, String error) {
        return "        try {\n            System.out.println(" + print + ");\n"
                + "        } catch (RuntimeException e) {\n            System.out.println(\"" + error + "\" + e);\n        }\n";
    }
}
