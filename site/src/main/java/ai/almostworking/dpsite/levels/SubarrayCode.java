package ai.almostworking.dpsite.levels;

/** The Maximum Subarray program that students complete on the page, and what it looks like after each step. */
public final class SubarrayCode {
    public static final String CLASS_NAME = "Solution";
    public static final int STEPS = 4;

    /** The numbers on the page come first. The others catch one mistake each: a hole, no way to stop, and no positive number. */
    static final int[][] CASES = {{2, -5, 4, -1, 3}, {2, -5, 3}, {5, -3}, {-1}, {-3, -2, -4}, {4, -1, 2}, {-2, 1, -3, 4, -1, 2, 1, -5, 4}};
    /** Without a memo, one long list is still fast enough in the browser. So Run solves it many times. */
    static final int LONG = 2000;
    static final int TIMES = 1500;

    private static final String PROGRAM = """
            class Solution {

                public static void main(String[] args) {
                    int[] nums = {2, -5, 4, -1, 3};
                    System.out.println("best sum: " + new Solution().maxSubArray(nums));
                }

                public int maxSubArray(int[] nums) {
            #start
                }

                // The best run that starts at i or later. Here you may skip.
                public int f(int[] nums, int i#parameter) {
            #f
                }

                // The best run that starts exactly at i. Here you may never skip.
                public int solve(int[] nums, int i#parameter) {
            #solve
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "maximum-subarray"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "Maximum Subarray"; }
        @Override public String signature() { return "public int maxSubArray(int[] nums)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return SubarrayCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return SubarrayCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return SubarrayCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return SubarrayCode.beforeStep(step); }
        @Override public String checkElsewhere() { return "To check it, run it in your own editor. It must print `best sum: 6`."; }
        @Override public Picture picture(RunCheck.Report r) { return null; }
    };

    private SubarrayCode() { }

    /** The program with the first steps solved: 0 is the starter, 4 is the finished program. */
    public static String solvedUpTo(int steps) {
        boolean memo = steps >= 4;
        String pass = memo ? ", memo)" : ")";
        String start = memo ? "        Integer[] memo = new Integer[nums.length];\n        return f(nums, 0, memo);"
                : "        // TODO step 3: create the memo, and pass it on\n        return f(nums, 0);";
        String f = steps < 3 ? "        // TODO step 2: when do we stop? Then skip, or start here\n        return -1;   // for now"
                : "        if (i == nums.length) return Integer.MIN_VALUE;\n"
                + "        int skip = f(nums, i + 1" + pass + ";\n"
                + "        int start = solve(nums, i" + pass + ";\n"
                + "        return Math.max(skip, start);";
        String solve = (steps < 1 ? "        // TODO step 0: when do we stop?\n" : "        if (i == nums.length - 1) return nums[i];\n")
                + (memo ? "        if (memo[i] != null) return memo[i];\n" : "")
                + (steps < 2 ? "        // TODO step 1: end the run here, or go on\n        return -1;   // for now"
                : "        int stop = nums[i];\n"
                + "        int goOn = nums[i] + solve(nums, i + 1" + pass + ";\n"
                + (memo ? "        return memo[i] = Math.max(stop, goOn);" : "        return Math.max(stop, goOn);   // TODO step 3: remember it"));
        return PROGRAM.replace("#start", start).replace("#parameter", memo ? ", Integer[] memo" : "").replace("#f", f).replace("#solve", solve);
    }

    static String beforeStep(int step) {
        return switch (step) {
            case 1 -> "At the last number, `solve` can answer at once. ";
            case 2 -> "`solve` finds the best run from every start. ";
            case 3 -> "Every answer is right, even when all numbers are negative. But for a long list, this code works out the same runs again and again. ";
            default -> "";
        };
    }

    /** True when Run can call the student's solve directly, without a memo. */
    static boolean asksSolve(String flat) {
        return flat.matches(".*intsolve\\(int\\[\\]\\w+,int\\w+\\)\\{.*") && !flat.matches(".*private(static)?intsolve\\(.*");
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = RunMarks.flat(source);
        StringBuilder body = new StringBuilder();
        // Run asks solve first, from its last number, so the first wrong step shows before the others.
        if (asksSolve(flat)) {
            body.append(RunMarks.attempt("\"@last \" + new Solution().solve(" + array(CASES[0]) + ", " + (CASES[0].length - 1) + ")", "@lasterror "));
            for (int k = 0; k < CASES.length; k++) {
                for (int i = CASES[k].length - 1; i >= 0; i--) {
                    String mark = k + "." + i + " ";
                    body.append(RunMarks.attempt("\"@solve " + mark + "\" + new Solution().solve(" + array(CASES[k]) + ", " + i + ")", "@solveerror " + mark));
                }
            }
        }
        for (int k = 0; k < CASES.length; k++) {
            body.append(RunMarks.attempt("\"@best " + k + " \" + new Solution().maxSubArray(" + array(CASES[k]) + ")", "@error " + k + " "));
        }
        if (SubarrayCheck.triesFast(flat)) {
            body.append("        int[] nums = new int[" + LONG + "];\n")
                    .append("        for (int i = 0; i < nums.length; i++) nums[i] = i * 7 % 11 - 5;\n")
                    .append(RunMarks.attempt("\"@long \" + many(nums)", "@longerror "))
                    // With only -1, every answer is -1. A memo that uses -1 for "not solved yet" doesn't help then. The same goes for 0.
                    .append("        java.util.Arrays.fill(nums, -1);\n").append(RunMarks.attempt("\"@ones \" + many(nums)", "@oneserror "))
                    .append("        java.util.Arrays.fill(nums, 0);\n").append(RunMarks.attempt("\"@zeros \" + many(nums)", "@zeroserror "));
        }
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n"
                + "    public static void main(String[] args) {\n"
                + body
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            Solution." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n\n"
                + "    static int many(int[] nums) {\n"
                + "        int best = 0;\n"
                + "        for (int k = 0; k < " + TIMES + "; k++) best = new Solution().maxSubArray(nums);\n"
                + "        return best;\n"
                + "    }\n"
                + "}\n";
    }

    private static String array(int[] nums) {
        return "new int[] {" + SumCode.list(nums) + "}";
    }
}
