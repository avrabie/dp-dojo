package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real Maximum Subarray programs, runs them, and checks what the page would say. */
class SubarrayCheckTest {
    private static final String PLAIN = SubarrayCode.solvedUpTo(3);
    private static final String DONE = SubarrayCode.solvedUpTo(4);
    private static final String LAST = "        if (i == nums.length - 1) return nums[i];\n";
    private static final String NONE = "        if (i == nums.length) return Integer.MIN_VALUE;\n";
    private static final String GO_ON = "nums[i] + solve(nums, i + 1)";

    /** A program with these two methods, like the ones people send to LeetCode. */
    private static final String FRAME = """
            import java.util.*;
            class Solution {
                public int maxSubArray(int[] nums) {
                    return f(nums, 0);
                }
            %s
            }
            """;

    @TempDir
    Path dir;

    private void expect(String source, int step, String part) throws Exception {
        said(Programs.run(SubarrayCode.LESSON, source, dir), step, part);
    }

    private static void said(Report r, int step, String part) {
        String said = r.message() + " " + r.why();
        assertEquals(step, r.step(), said);
        assertTrue(said.contains(part), said);
    }

    private static String change(String program, String from, String to) {
        assertTrue(program.contains(from), from);
        return program.replace(from, to);
    }

    @Test
    void everyCheckpointStopsAtTheNextStep() throws Exception {
        for (int k = 0; k <= SubarrayCode.STEPS; k++) {
            Report r = Programs.run(SubarrayCode.LESSON, SubarrayCode.solvedUpTo(k), dir);
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            if (k < SubarrayCode.STEPS) assertTrue(SubarrayCode.solvedUpTo(k).contains("TODO step " + k));
        }
        assertEquals("best sum: 6\n", Programs.run(SubarrayCode.LESSON, DONE, dir).console());
    }

    @Test
    void mistakesInSolve() throws Exception {
        expect(change(PLAIN, LAST, ""), 0, "Nothing comes after the last number");
        expect(change(PLAIN, LAST, LAST.replace("nums[i]", "0")), 0, "returns 0");
        expect(change(PLAIN, GO_ON, "nums[i] + f(nums, i + 1)"), 1, "hole inside your run");
        expect(change(PLAIN, GO_ON, "solve(nums, i + 1)"), 1, "keeps its own number");
        expect(change(PLAIN, "Math.max(stop, goOn)", "goOn"), 1, "allowed to stop");
        expect(change(PLAIN, "Math.max(stop, goOn)", "Math.min(stop, goOn)"), 1, "Math.max");
        expect(change(PLAIN, GO_ON, "nums[i]"), 1, "can also go on");
        expect(change(PLAIN, GO_ON, "nums[i] + solve(nums, i)"), 1, "move on to the neighbour");
        expect(change(PLAIN, LAST, NONE), 1, "never add to it");
    }

    @Test
    void mistakesInF() throws Exception {
        expect(change(PLAIN, NONE, ""), 2, "never stops");
        expect(change(change(PLAIN, NONE, ""), "int skip = f(nums, i + 1);\n        int start = solve(nums, i);", "int start = solve(nums, i);\n        int skip = f(nums, i + 1);"), 2, "moved past the last number");
        expect(change(PLAIN, "Integer.MIN_VALUE", "0"), 2, "0 is the sum of no numbers");
        expect(change(PLAIN, "Math.max(skip, start)", "Math.min(skip, start)"), 2, "Math.max");
        expect(change(PLAIN, "int skip = f(nums, i + 1);\n        ", "").replace("Math.max(skip, start)", "start"), 2, "may start later");
        expect(change(PLAIN, "int start = solve(nums, i);", "int start = nums[i];"), 2, "never starts a run");
        expect(change(PLAIN, "int start = solve(nums, i);", "int start = nums[i] + f(nums, i + 1);"), 2, "hole between the two");
    }

    /** Adrian's own tries, in the order in which they came. */
    @Test
    void theFirstTriesWithOneFunction() throws Exception {
        expect(FRAME.formatted("""
                public int f(int[] nums, int i) {
                    if (i == nums.length) return 0;
                    int take = Math.max(nums[i], nums[i] + f(nums, i + 1));
                    int skip = f(nums, i + 1);
                    return Math.max(take, skip);
                }"""), 2, "your answer is 9, but the best sum is 6. You add `nums[i]` to the answer of `f`");
        expect(FRAME.formatted("""
                public int f(int[] nums, int i) {
                    if (i == nums.length - 1) return nums[i];
                    int skip = f(nums, i + 1);
                    int take = nums[i] + f(nums, i + 1);
                    return Math.max(take, skip);
                }"""), 2, "hole between the two");
    }

    @Test
    void theMemo() throws Exception {
        expect(change(DONE, "new Integer[nums.length]", "null"), 3, "never created");
        expect(change(DONE, LAST + "        if (memo[i] != null) return memo[i];\n", "        if (memo[i] != null) return memo[i];\n").replace("i == nums.length)", "i > nums.length)"), 3, "stop first");
        String ints = DONE.replace("Integer[]", "int[]").replace("new Integer[", "new int[").replace("!= null", "!= -1");
        expect(ints, 3, "starts with zeros");
    }

    /** These programs are too slow to wait for, so the test says what they print until Run stops them. */
    @Test
    void aMemoThatDoesNotHelp() {
        StringBuilder output = new StringBuilder();
        for (int k = 0; k < SubarrayCode.CASES.length; k++) output.append("@best ").append(k).append(' ').append(SubarrayCheck.best(SubarrayCode.CASES[k])).append('\n');
        said(SubarrayCheck.check(change(DONE, "return memo[i] = ", "return "), output.toString(), Ending.TOO_SLOW), 3, "never write");
        said(SubarrayCheck.check(change(DONE, "if (memo[i] != null) return memo[i];", ""), output.toString(), Ending.TOO_SLOW), 3, "don't use them");
        output.append("@long 9\n");
        said(SubarrayCheck.check(DONE, output.toString(), Ending.TOO_SLOW), 3, "-1 is also a real answer");
        output.append("@ones -1\n");
        said(SubarrayCheck.check(DONE, output.toString(), Ending.TOO_SLOW), 3, "0 can also be a real answer");
    }

    @Test
    void otherGoodProgramsPass() throws Exception {
        // solve may also stop one number later, with nothing left.
        String later = LAST.replace("nums.length - 1) return nums[i]", "nums.length) return 0");
        expect(change(PLAIN, LAST, later), 3, "Every answer is right");
        expect(change(SubarrayCode.solvedUpTo(1), LAST, later), 1, "");
        // f may stop at the last number.
        expect(change(PLAIN, NONE, LAST), 3, "Every answer is right");
        // Adrian's solution, with null instead of -1.
        String two = FRAME.replace("return f(nums, 0);", "return f(nums, 0, new Integer[nums.length][2]);").formatted("""
                public int f(int[] nums, int i, Integer[][] dp) {
                    if (i == nums.length) return Integer.MIN_VALUE;
                    if (dp[i][0] != null) return dp[i][0];
                    int current = solve(nums, i, dp);
                    int skip = f(nums, i + 1, dp);
                    return dp[i][0] = Math.max(current, skip);
                }
                public int solve(int[] nums, int i, Integer[][] dp) {
                    if (i == nums.length - 1) return nums[i];
                    if (dp[i][1] != null) return dp[i][1];
                    return dp[i][1] = Math.max(nums[i], nums[i] + solve(nums, i + 1, dp));
                }""");
        expect(two, SubarrayCode.STEPS, "Every step is right");
        // The loop that remembers two numbers needs no memo.
        expect(FRAME.replace("return f(nums, 0);", "int run = nums[0], best = run;\n for (int i = 1; i < nums.length; i++) { run = Math.max(nums[i], nums[i] + run); best = Math.max(best, run); }\n return best;").formatted(""),
                SubarrayCode.STEPS, "Every step is right");
    }

    /** Students should find the lines themselves, so only the hints may show them. */
    @Test
    void onlyTheHintsShowTheSolution() throws Exception {
        String page = Files.readString(Path.of("src/pages/problems/maximum-subarray.html"));
        for (String line : (PLAIN.substring(PLAIN.indexOf("// The best")) + DONE.substring(DONE.indexOf("Integer[] memo"))).split("\n")) {
            String code = line.replaceAll("//.*", "").strip();
            if (code.isEmpty() || code.equals("}") || code.startsWith("public")) continue;
            if (!code.equals("return f(nums, 0);")) assertTrue(page.contains(code), code);
        }
        String text = page.replaceAll("(?s)<div class=\"hint\">.*?</div>", "");
        for (String part : new String[] {"MIN_VALUE", "nums.length - 1", "solve(nums, i", "null"}) assertFalse(text.contains(part), part);
    }
}
