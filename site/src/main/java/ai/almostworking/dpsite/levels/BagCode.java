package ai.almostworking.dpsite.levels;

/** The 0/1 Knapsack program that students complete on the page, and what it looks like after each step. */
public final class BagCode {
    public static final String CLASS_NAME = "Solution";
    public static final int STEPS = 3;

    /** The items, and how many kilos the bag holds. */
    record Bag(int[] weight, int[] value, int capacity) { }

    /** The bag of the lesson comes first. */
    static final Bag[] CASES = {
            new Bag(new int[] {4, 2, 5, 1, 3, 6}, new int[] {7, 4, 9, 2, 6, 12}, 10),
            new Bag(new int[] {5}, new int[] {10}, 5),
            new Bag(new int[] {5}, new int[] {10}, 4),
            new Bag(new int[] {1}, new int[] {1}, 3),
            new Bag(new int[] {2, 2, 3}, new int[] {3, 3, 5}, 4),
            new Bag(new int[] {4, 3, 2, 1}, new int[] {5, 4, 3, 1}, 6)};
    /** This many items are too many without a memo. */
    static final int MANY = 40;
    static final int ROOM = 200;

    private static final String PROGRAM = """
            import java.util.*;

            class Solution {

                public static void main(String[] args) {
                    int[] weight = {4, 2, 5, 1, 3, 6};
                    int[] value  = {7, 4, 9, 2, 6, 12};
                    System.out.println("best value: " + new Solution().knapsack(weight, value, 10));
                }

                public int knapsack(int[] weight, int[] value, int capacity) {
            #start
                }

                // The most value from item i on, with this much room left in the bag
                public int f(#parameters) {
            #f
                }
            }
            """;

    /** The lesson for the code panel. */
    public static final CodeLesson LESSON = new CodeLesson() {
        @Override public String key() { return "0-1-knapsack"; }
        @Override public String className() { return CLASS_NAME; }
        @Override public String title() { return "0/1 Knapsack"; }
        @Override public String signature() { return "public int knapsack(int[] weight, int[] value, int capacity)"; }
        @Override public int steps() { return STEPS; }
        @Override public String solvedUpTo(int steps) { return BagCode.solvedUpTo(steps); }
        @Override public String runner(String source) { return BagCode.runner(source); }
        @Override public RunCheck.Report check(String source, String output, RunCheck.Ending ending) { return BagCheck.check(source, output, ending); }
        @Override public String beforeStep(int step) { return BagCode.beforeStep(step); }
        @Override public String checkElsewhere() { return "To check it, run it in your own editor: the example must print 20."; }
        @Override public Picture picture(RunCheck.Report r) { return null; }
    };

    private BagCode() { }

    /** The program with the first steps solved: 0 is the starter, 3 is the finished program. */
    public static String solvedUpTo(int steps) {
        boolean memo = steps >= 3;
        String pass = memo ? ", memo)" : ")";
        String start = memo ? "        int[][] memo = new int[weight.length][capacity + 1];\n        for (int[] row : memo) Arrays.fill(row, -1);\n        return f(weight, value, 0, capacity, memo);"
                : "        // TODO step 2: create memo, fill it with -1, and give it to f\n        return f(weight, value, 0, capacity);";
        StringBuilder f = new StringBuilder();
        f.append(steps < 1 ? "        // TODO step 0: when do we stop?\n" : "        if (i == weight.length || room == 0) return 0;\n");
        f.append(memo ? "        if (memo[i][room] != -1) return memo[i][room];\n" : "        // TODO step 2: read the memo\n");
        if (steps < 2) {
            f.append("        // TODO step 1: skip item i, or take it\n        return -1;   // for now");
        } else {
            f.append("        int skip = f(weight, value, i + 1, room").append(pass).append(";\n");
            f.append("        int take = 0;\n");
            f.append("        if (weight[i] <= room) {\n            take = value[i] + f(weight, value, i + 1, room - weight[i]").append(pass).append(";\n        }\n");
            f.append(memo ? "        return memo[i][room] = Math.max(skip, take);" : "        return Math.max(skip, take);   // TODO step 2: store it in the memo");
        }
        return PROGRAM.replace("#start", start).replace("#parameters", "int[] weight, int[] value, int i, int room" + (memo ? ", int[][] memo" : "")).replace("#f", f.toString());
    }

    static String beforeStep(int step) {
        return switch (step) {
            case 1 -> "`f` stops when nothing more can be taken. ";
            case 2 -> "Every answer is right. But " + MANY + " items can be packed in about a trillion ways, and this code tries far too many of them. ";
            default -> "";
        };
    }

    /** The bag that is too large without a memo. The Run class works it out in the same way. */
    static Bag large() {
        int[] weight = new int[MANY];
        int[] value = new int[MANY];
        for (int i = 0; i < MANY; i++) {
            weight[i] = i * 7 % 10 + 5;
            value[i] = i * 11 % 13 + 1;
        }
        return new Bag(weight, value, ROOM);
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = RunMarks.flat(source);
        String start = ".*intf\\(int\\[\\]\\w+,int\\[\\]\\w+,int\\w+,int\\w+";
        boolean withMemo = flat.matches(start + ",int\\[\\]\\[\\]\\w+\\)\\{.*");
        boolean asksF = !flat.matches(".*private(static)?intf\\(.*") && (withMemo || flat.matches(start + "\\)\\{.*"));
        StringBuilder body = new StringBuilder();
        String lesson = arrays(CASES[0]);
        // Run asks f directly what is left after the last item, so a missing stop shows first.
        if (asksF) body.append(RunMarks.attempt("\"@f \" + new Solution().f(" + lesson + ", 6, 10" + (withMemo ? ", memo()" : "") + ")", "@ferror "));
        for (int k = 0; k < CASES.length; k++) {
            body.append(RunMarks.attempt("\"@best " + k + " \" + new Solution().knapsack(" + arrays(CASES[k]) + ", " + CASES[k].capacity + ")", "@error " + k + " "));
        }
        // The page counts the answers in the student's memo for the bag of the lesson.
        if (asksF && withMemo) {
            body.append("        int[][] memo = memo();\n")
                    .append(RunMarks.attempt("\"@memo \" + new Solution().f(" + lesson + ", 0, 10, memo) + \" \" + java.util.Arrays.deepToString(memo)", "@memoerror "));
        }
        if (BagCheck.triesMemo(source)) {
            body.append("        int[] weight = new int[" + MANY + "];\n        int[] value = new int[" + MANY + "];\n        System.out.println(\"@many\");\n")
                    .append("        for (int i = 0; i < " + MANY + "; i++) {\n            weight[i] = i * 7 % 10 + 5;\n            value[i] = i * 11 % 13 + 1;\n        }\n")
                    .append(RunMarks.attempt("\"@large \" + new Solution().knapsack(weight, value, " + ROOM + ")", "@largeerror "))
                    // When every value is 0, a memo that uses 0 for "not solved yet" doesn't help.
                    .append(RunMarks.attempt("\"@zeros \" + new Solution().knapsack(weight, new int[" + MANY + "], " + ROOM + ")", "@zeroserror "));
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
                + "        int[][] memo = new int[6][11];\n"
                + (RunMarks.fillsMinusOne(flat) ? "        for (int[] row : memo) java.util.Arrays.fill(row, -1);\n" : "")
                + "        return memo;\n"
                + "    }\n"
                + "}\n";
    }

    private static String arrays(Bag b) {
        return "new int[] " + HrCode.literal(b.weight) + ", new int[] " + HrCode.literal(b.value);
    }
}
