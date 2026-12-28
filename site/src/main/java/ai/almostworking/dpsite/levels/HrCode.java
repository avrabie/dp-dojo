package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.home.Calls;

/** The House Robber program that students complete on the page, and what it looks like after each step. */
public final class HrCode {
    public static final String CLASS_NAME = "HouseRobber";
    public static final int STEPS = 4;

    /**
     * Inputs that the student's method is tried on. The second one breaks "rob every second house", the third has a
     * single house, and the fourth is all zeros, where 0 can't mean "not solved yet".
     */
    static final int[][] CASES = {{2, 7, 9, 3, 1}, {2, 1, 1, 2}, {5}, {0, 0, 0}, {6, 1, 2, 7, 3, 1, 8, 4}};

    /** The size that shows how slow plain recursion is. */
    static final int MANY = 30;

    private static final String PROGRAM = """
            import java.util.*;

            public class HouseRobber {

                public static void main(String[] args) {
                    int[] nums = {2, 7, 9, 3, 1};
                    System.out.println("answer: " + rob(nums));
                }

                static int rob(int[] nums) {
                    int[] dp = new int[nums.length];
            #fill
                    int answer = f(nums, 0, dp);
                    show("nums", nums);
                    show("dp", dp);
                    return answer;
                }

                // The most money you can take from house i to the end
                static int f(int[] nums, int i, int[] dp) {
            #f
                }

                static void show(String name, int[] row) {
                    System.out.println(name + ": " + Arrays.toString(row));
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "house-robber"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "House Robber"; }
        @Override public String signature() { return "static int rob(int[] nums)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return HrCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return HrCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return HrCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return HrCode.beforeStep(step); }
        @Override public Picture picture(RunCheck.Report r) { return HrCode.picture(r); }
    };

    private HrCode() { }

    /** The program with the first steps solved: 0 is the starter, 4 is the finished program. */
    public static String solvedUpTo(int steps) {
        String fill = steps < 4 ? "        // TODO step 3: fill dp with -1, the mark for \"not solved yet\"" : "        Arrays.fill(dp, -1);";
        StringBuilder f = new StringBuilder();
        f.append(steps < 1 ? "        // TODO step 0: the base case\n" : "        if (i >= nums.length) return 0;\n");
        f.append(steps < 4 ? "        // TODO step 3: read the memo\n" : "        if (dp[i] != -1) return dp[i];\n");
        f.append(steps < 2 ? "        // TODO step 1: rob house i\n" : "        int rob = nums[i] + f(nums, i + 2, dp);\n");
        if (steps < 3) {
            f.append("        // TODO step 2: skip house i, and return the larger\n");
            f.append(steps < 2 ? "        return nums[i];   // for now: only the money of house i" : "        return rob;");
        } else {
            f.append("        int skip = f(nums, i + 1, dp);\n");
            f.append(steps < 4 ? "        return Math.max(rob, skip);   // TODO step 3: store it in dp[i]" : "        return dp[i] = Math.max(rob, skip);");
        }
        return PROGRAM.replace("#fill", fill).replace("#f", f.toString());
    }

    static String beforeStep(int step) {
        return switch (step) {
            case 1 -> "`f` returns 0 past the last house. ";
            case 2 -> "For 2, 7, 9, 3, 1 the answer 12 is right, but for 2, 1, 1, 2 it is 3, and 4 is possible. Robbing every second house isn't always best. ";
            case 3 -> "Every answer is right. But `dp` is still empty, so `f` solves the same houses again and again: for "
                    + MANY + " houses it makes " + grouped(Calls.plain(MANY)) + " calls. ";
            default -> "";
        };
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = source.replaceAll("\\s+", "");
        StringBuilder cases = new StringBuilder();
        for (int[] c : CASES) cases.append(cases.length() == 0 ? "" : ", ").append(literal(c));
        // Run asks f directly for the houses past the end, so a missing base case shows before anything else.
        String past = flat.matches(".*staticintf\\(int\\[\\]\\w+,int\\w+,int\\[\\]\\w+\\)\\{.*")
                ? "            for (int p = 0; p < 2; p++) {\n"
                + "                try {\n"
                + "                    System.out.println(\"@past \" + (n + p) + \" \" + " + CLASS_NAME + ".f(cases[k], n + p, new int[n]));\n"
                + "                } catch (RuntimeException e) {\n"
                + "                    System.out.println(\"@pasterror \" + (n + p) + \" \" + e);\n"
                + "                }\n"
                + "            }\n" : "";
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n"
                + "    public static void main(String[] args) {\n"
                + "        int[][] cases = {" + cases + "};\n"
                + "        for (int k = 0; k < cases.length; k++) {\n"
                + "            System.out.println(\"@case \" + k);\n"
                + "            int n = cases[k].length;\n"
                + past
                + "            try {\n"
                + "                System.out.println(\"answer: \" + " + CLASS_NAME + ".rob(cases[k].clone()));\n"
                + "            } catch (RuntimeException e) {\n"
                + "                System.out.println(\"@error \" + e);\n"
                + "            }\n"
                + "        }\n"
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            " + CLASS_NAME + "." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n"
                + "}\n";
    }

    /** Draws nums and the student's dp. The wrong cell is red, and when it is solved the robbed houses are green. */
    static CodeLesson.Picture picture(RunCheck.Report r) {
        int[] nums = r.rows()[0];
        if (nums == null || nums.length != r.input().length) return null;
        int n = nums.length;
        int[] theirs = r.rows()[1];
        int[] dp = new int[n];
        for (int c = 0; c < n; c++) dp[c] = theirs != null && theirs.length == n ? theirs[c] : Scene.UNKNOWN;
        Scene s = new Scene(nums, dp);
        s.filled = n;
        s.showArrows = false;
        s.wrongRow = 0;
        s.wrongColumn = r.column();
        if (r.step() == STEPS) {
            boolean[] robbed = robbed(new HouseRobber(nums).dp(), nums);
            System.arraycopy(robbed, 0, s.chain, 0, n);
        }
        StringBuilder input = new StringBuilder();
        for (int x : r.input()) input.append(input.length() == 0 ? "" : ", ").append(x);
        String answer = r.answer() != null && r.answer().length == 1 ? " Your answer: " + r.answer()[0] + "." : "";
        return new CodeLesson.Picture(s, -1, false, new String[] {"dp"}, "Your arrays for the houses " + input + "." + answer
                + (r.step() == STEPS ? " The green houses are the ones to rob." : ""));
    }

    /** Walks the full memo from house 0: rob i when that is at least as good as skipping it. */
    public static boolean[] robbed(int[] dp, int[] nums) {
        boolean[] robbed = new boolean[nums.length];
        int i = 0;
        while (i < nums.length) {
            int rob = nums[i] + (i + 2 < nums.length ? dp[i + 2] : 0);
            if (rob == dp[i] && nums[i] > 0) {
                robbed[i] = true;
                i += 2;
            } else {
                i++;
            }
        }
        return robbed;
    }

    /** 2692537 becomes "2,692,537". String.format isn't in the browser. */
    static String grouped(long x) {
        String digits = Long.toString(x);
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < digits.length(); k++) {
            if (k > 0 && (digits.length() - k) % 3 == 0) s.append(',');
            s.append(digits.charAt(k));
        }
        return s.toString();
    }

    static String literal(int[] a) {
        StringBuilder s = new StringBuilder("{");
        for (int x : a) s.append(s.length() == 1 ? "" : ", ").append(x);
        return s.append("}").toString();
    }
}
