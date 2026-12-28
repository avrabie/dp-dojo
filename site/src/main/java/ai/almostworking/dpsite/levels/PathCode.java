package ai.almostworking.dpsite.levels;

/** The Minimum Path Sum program that students complete on the page, and what it looks like after each step. */
public final class PathCode {
    public static final String CLASS_NAME = "Solution";
    public static final int STEPS = 3;

    /** The grid of the lesson comes first. Run also asks f directly about it. */
    static final int[][][] CASES = {{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}, {{5}}, {{1, 2, 3}}, {{1}, {2}}, {{1, 2, 3}, {4, 5, 6}}, {{0, 0}, {0, 0}}};
    /** The size of a grid that is too large without a memo. */
    static final int MANY = 20;

    private static final String PROGRAM = """
            import java.util.*;

            class Solution {

                public static void main(String[] args) {
                    int[][] grid = {
                            {1, 3, 1},
                            {1, 5, 1},
                            {4, 2, 1}
                    };
                    System.out.println("cheapest: " + new Solution().minPathSum(grid));
                }

                public int minPathSum(int[][] grid) {
            #start
                }

                // The cheapest walk from cell (i, j) to the goal
                public int f(#parameters) {
            #f
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "minimum-path-sum"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "Minimum Path Sum"; }
        @Override public String signature() { return "public int minPathSum(int[][] grid)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return PathCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return PathCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return PathCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return PathCode.beforeStep(step); }
        @Override public String checkElsewhere() { return "To check it, submit it on LeetCode."; }
        @Override public Picture picture(RunCheck.Report r) { return null; }
    };

    private PathCode() { }

    /** The program with the first steps solved: 0 is the starter, 3 is the finished program. */
    public static String solvedUpTo(int steps) {
        boolean memo = steps >= 3;
        String start = memo ? "        int[][] memo = new int[grid.length][grid[0].length];\n        for (int[] row : memo) Arrays.fill(row, -1);\n        return f(grid, 0, 0, memo);"
                : "        // TODO step 2: create memo, fill it with -1, and give it to f\n        return f(grid, 0, 0);";
        String pass = memo ? ", memo)" : ")";
        StringBuilder f = new StringBuilder();
        f.append(steps < 1 ? "        // TODO step 0: when do we stop?\n"
                : "        if (i == grid.length - 1 && j == grid[0].length - 1) return grid[i][j];\n"
                + "        if (i >= grid.length || j >= grid[0].length) return 1_000_000;\n");
        f.append(memo ? "        if (memo[i][j] != -1) return memo[i][j];\n" : "        // TODO step 2: read the memo\n");
        if (steps < 2) {
            f.append("        // TODO step 1: go down, or right\n        return 0;   // for now");
        } else {
            f.append("        int down = f(grid, i + 1, j").append(pass).append(" + grid[i][j];\n");
            f.append("        int right = f(grid, i, j + 1").append(pass).append(" + grid[i][j];\n");
            f.append(memo ? "        return memo[i][j] = Math.min(down, right);" : "        return Math.min(down, right);   // TODO step 2: store it in the memo");
        }
        return PROGRAM.replace("#start", start).replace("#parameters", "int[][] grid, int i, int j" + (memo ? ", int[][] memo" : "")).replace("#f", f.toString());
    }

    static String beforeStep(int step) {
        return switch (step) {
            case 1 -> "`f` stops on the goal, and outside the grid. ";
            case 2 -> "Every answer is right. But a grid of " + MANY + " by " + MANY + " has 35 billion walks, and this code tries them all. ";
            default -> "";
        };
    }

    /** The prices of the large grid. The Run class works them out in the same way. */
    static int[][] large() {
        int[][] g = new int[MANY][MANY];
        for (int r = 0; r < MANY; r++) for (int c = 0; c < MANY; c++) g[r][c] = (r * 7 + c * 3) % 10 + 1;
        return g;
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = RunMarks.flat(source);
        String start = ".*intf\\(int\\[\\]\\[\\]\\w+,int\\w+,int\\w+";
        boolean withMemo = flat.matches(start + ",int\\[\\]\\[\\]\\w+\\)\\{.*");
        boolean hidden = flat.matches(".*private(static)?intf\\(.*");
        boolean asksF = !hidden && (withMemo || flat.matches(start + "\\)\\{.*"));
        StringBuilder body = new StringBuilder();
        String lesson = grid(CASES[0]);
        // Run asks f directly for the goal and for a cell below and right of the grid, so a missing stop shows first.
        if (asksF) {
            int[][] cells = {{2, 2}, {3, 1}, {1, 3}};
            for (int[] c : cells) {
                String at = c[0] + "," + c[1] + " ";
                body.append(RunMarks.attempt("\"@f " + at + "\" + new Solution().f(" + lesson + ", " + c[0] + ", " + c[1] + (withMemo ? ", memo()" : "") + ")", "@ferror " + at));
            }
        }
        for (int k = 0; k < CASES.length; k++) body.append(RunMarks.attempt("\"@cost " + k + " \" + new Solution().minPathSum(" + grid(CASES[k]) + ")", "@error " + k + " "));
        // The page shows the student's memo for the grid of the lesson.
        if (asksF && withMemo) {
            body.append("        int[][] memo = memo();\n")
                    .append(RunMarks.attempt("\"@memo \" + new Solution().f(" + lesson + ", 0, 0, memo) + \" \" + java.util.Arrays.deepToString(memo)", "@memoerror "));
        }
        if (PathCheck.triesMemo(source)) {
            body.append("        int[][] large = new int[" + MANY + "][" + MANY + "];\n        System.out.println(\"@many\");\n")
                    .append("        for (int r = 0; r < " + MANY + "; r++) for (int c = 0; c < " + MANY + "; c++) large[r][c] = (r * 7 + c * 3) % 10 + 1;\n")
                    .append(RunMarks.attempt("\"@large \" + new Solution().minPathSum(large)", "@largeerror "))
                    // When every price is 0, a memo that uses 0 for "not solved yet" doesn't help.
                    .append(RunMarks.attempt("\"@zeros \" + new Solution().minPathSum(new int[" + MANY + "][" + MANY + "])", "@zeroserror "));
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
                + "        int[][] memo = new int[3][3];\n"
                + (RunMarks.fillsMinusOne(flat) ? "        for (int[] row : memo) java.util.Arrays.fill(row, -1);\n" : "")
                + "        return memo;\n"
                + "    }\n"
                + "}\n";
    }

    private static String grid(int[][] g) {
        StringBuilder s = new StringBuilder("new int[][] {");
        for (int[] row : g) s.append(s.toString().endsWith("}") ? ", " : "").append(HrCode.literal(row));
        return s.append("}").toString();
    }
}
