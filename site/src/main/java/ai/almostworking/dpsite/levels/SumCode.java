package ai.almostworking.dpsite.levels;

/** The Sum of an Array program that students complete on the page, and what it looks like after each step. */
public final class SumCode {
    public static final String CLASS_NAME = "Solution";
    public static final int STEPS = 2;

    /** The list on the page. Run asks f for every position in it. */
    static final int[] SHOWN = {2, 7, 9, 3, 1};
    /** The lists that the student's method is tried on. */
    static final int[][] CASES = {{}, {5}, {2, 7}, SHOWN, {4, -4, 6}};

    private static final String PROGRAM = """
            class Solution {

                public static void main(String[] args) {
                    int[] nums = {2, 7, 9, 3, 1};
                    System.out.println("sum: " + new Solution().sum(nums));
                }

                public int sum(int[] nums) {
                    return f(nums, 0);
                }

                // The sum of the numbers from position i to the end
                public int f(int[] nums, int i) {
            #f
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "sum-of-an-array"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "Sum of an array"; }
        @Override public String signature() { return "public int sum(int[] nums)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return SumCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return SumCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return SumCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return step == 1 ? "With no numbers left, `f` returns 0. " : ""; }
        @Override public String checkElsewhere() { return "To check it, run it in your own editor. It must print `sum: 22`."; }
        @Override public Picture picture(RunCheck.Report r) { return null; }
    };

    private SumCode() { }

    /** The program with the first steps solved: 0 is the starter, 2 is the finished program. */
    public static String solvedUpTo(int steps) {
        // The starter returns -1, so that Run can see whether the stop is there.
        return PROGRAM.replace("#f", (steps < 1 ? "        // TODO step 0: when do we finish?\n" : "        if (i == nums.length) return 0;\n")
                + (steps < 2 ? "        // TODO step 1: this number, and the rest\n        return -1;   // for now" : "        return nums[i] + f(nums, i + 1);"));
    }

    /** True when Run can call the student's f directly. */
    static boolean canAsk(String flat) {
        return flat.matches(".*intf\\(int\\[\\]\\w+,int\\w+\\)\\{.*") && !flat.matches(".*private(static)?intf\\(.*");
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = RunMarks.flat(source);
        StringBuilder calls = new StringBuilder();
        // Run asks f for the end first, so a missing stop shows before anything else.
        if (canAsk(flat)) {
            calls.append(RunMarks.attempt("\"@end \" + new Solution().f(" + array(SHOWN) + ", " + SHOWN.length + ")", "@enderror "));
        }
        for (int k = 0; k < CASES.length; k++) {
            calls.append(RunMarks.attempt("\"@sum " + k + " \" + new Solution().sum(" + array(CASES[k]) + ")", "@error " + k + " "));
        }
        if (canAsk(flat)) {
            StringBuilder all = new StringBuilder("\"@all [\"");
            for (int i = 0; i <= SHOWN.length; i++) {
                all.append(i == 0 ? "" : " + \", \"").append(" + new Solution().f(").append(array(SHOWN)).append(", ").append(i).append(")");
            }
            calls.append(RunMarks.attempt(all + " + \"]\"", "@allerror "));
        }
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n"
                + "    public static void main(String[] args) {\n"
                + calls
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            Solution." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n"
                + "}\n";
    }

    private static String array(int[] nums) {
        return "new int[] {" + list(nums) + "}";
    }

    static String list(int[] nums) {
        StringBuilder s = new StringBuilder();
        for (int x : nums) s.append(s.length() == 0 ? "" : ", ").append(x);
        return s.toString();
    }
}
