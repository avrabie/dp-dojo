package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real Climbing Stairs programs, runs them, and checks what the page would say. */
class StairsCheckTest {
    private static final String PLAIN = StairsCode.solvedUpTo(2);
    private static final String DONE = StairsCode.solvedUpTo(3);

    @TempDir
    Path dir;

    private void expect(String source, int step, String part) throws Exception {
        said(Programs.run(StairsCode.LESSON, source, dir), step, part);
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
        for (int k = 0; k <= StairsCode.STEPS; k++) {
            Report r = Programs.run(StairsCode.LESSON, StairsCode.solvedUpTo(k), dir);
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            if (k < StairsCode.STEPS) assertTrue(StairsCode.solvedUpTo(k).contains("TODO step " + k));
        }
    }

    @Test
    void theFinishedProgramShowsTheMemo() throws Exception {
        Report r = Programs.run(StairsCode.LESSON, DONE, dir);
        assertEquals("ways: 8\n", r.console());
        assertTrue(r.message().contains("[8, 5, 3, 2, 1]"), r.message());
    }

    @Test
    void mistakesWithTheEnd() throws Exception {
        expect(change(PLAIN, "        if (n == i) return 1;\n        if (i > n) return 0;\n", ""), 0, "keeps climbing");
        expect(change(PLAIN, "        if (i > n) return 0;\n", ""), 0, "jump over the top");
        expect(change(PLAIN, "if (n == i) return 1;", "if (n == i) return 0;"), 0, "must return 1");
        expect(change(PLAIN, "        if (n == i) return 1;\n        if (i > n) return 0;\n", "        if (i >= n) return 1;\n"), 0, "too far");
    }

    @Test
    void halfOfStepZeroIsNotEnough() throws Exception {
        expect(change(StairsCode.solvedUpTo(1), "        if (i > n) return 0;\n", ""), 0, "past it");
    }

    @Test
    void mistakesInTheChoice() throws Exception {
        expect(change(PLAIN, "f(n, i + 1) + f(n, i + 2)", "f(n, i + 1)"), 1, "also take 2 steps");
        expect(change(PLAIN, "f(n, i + 1) + f(n, i + 2)", "f(n, i + 2)"), 1, "also take 1 step");
        expect(change(PLAIN, "f(n, i + 1) + f(n, i + 2)", "Math.max(f(n, i + 1), f(n, i + 2))"), 1, "with `+`");
        expect(change(PLAIN, "f(n, i + 1) + f(n, i + 2)", "f(n, i + 1) + f(n, i + 2) + 1"), 1, "Add nothing else");
        expect(change(PLAIN, "f(n, i + 1) + f(n, i + 2)", "f(n, i)"), 1, "must move up");
    }

    @Test
    void mistakesWithTheMemo() throws Exception {
        expect(change(DONE, "        Arrays.fill(dp, -1);\n", ""), 2, "Fill `dp` with -1");
        expect(change(DONE, "        if (n == i) return 1;\n        if (i > n) return 0;\n        if (dp[i] != -1) return dp[i];\n",
                "        if (dp[i] != -1) return dp[i];\n        if (n == i) return 1;\n        if (i > n) return 0;\n"), 2, "after that");
        expect(change(DONE, "if (dp[i] != -1)", "if (dp[i] == -1)"), 2, "still -1");
    }

    /** These programs are too slow to wait for, so the test says what they print until Run stops them. */
    @Test
    void aMemoThatDoesNotHelp() {
        String output = "@f 5 1\n@f 6 0\n@ways 1 1\n@ways 2 2\n@ways 3 3\n@ways 5 8\n@ways 10 89\n@many\n";
        said(StairsCheck.check(change(DONE, "return dp[i] = f(", "return f("), output, Ending.TOO_SLOW), 2, "never writes");
        said(StairsCheck.check(change(DONE, "        if (dp[i] != -1) return dp[i];\n", ""), output, Ending.TOO_SLOW), 2, "doesn't use them");
    }

    @Test
    void otherGoodProgramsPass() throws Exception {
        String zeros = change(change(DONE, "        Arrays.fill(dp, -1);\n", ""), "dp[i] != -1", "dp[i] != 0");
        expect(zeros, StairsCode.STEPS, "[8, 5, 3, 2, 1]");
        String field = change(change(change(change(DONE, "        int[] dp = new int[n];\n", "        dp = new int[n];\n"), ", int[] dp)", ")"), ", dp)", ")"),
                "    public int climbStairs", "    int[] dp;\n\n    public int climbStairs");
        expect(field, StairsCode.STEPS, "Every step is right");
        expect(DONE.replace("public int f(", "private int f("), StairsCode.STEPS, "Every step is right");
    }
}
