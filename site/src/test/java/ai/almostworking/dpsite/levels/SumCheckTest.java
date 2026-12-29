package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real Sum of an Array programs, runs them, and checks what the page would say. */
class SumCheckTest {
    private static final String DONE = SumCode.solvedUpTo(2);
    private static final String STOP = "        if (i == nums.length) return 0;\n";
    private static final String STEP = "return nums[i] + f(nums, i + 1);";

    @TempDir
    Path dir;

    private void expect(String source, int step, String part) throws Exception {
        Report r = Programs.run(SumCode.LESSON, source, dir);
        String said = r.message() + " " + r.why();
        assertEquals(step, r.step(), said);
        assertTrue(said.contains(part), said);
    }

    private static String change(String from, String to) {
        assertTrue(DONE.contains(from), from);
        return DONE.replace(from, to);
    }

    @Test
    void everyCheckpointStopsAtTheNextStep() throws Exception {
        for (int k = 0; k <= SumCode.STEPS; k++) {
            Report r = Programs.run(SumCode.LESSON, SumCode.solvedUpTo(k), dir);
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            if (k < SumCode.STEPS) assertTrue(SumCode.solvedUpTo(k).contains("TODO step " + k));
        }
    }

    @Test
    void theFinishedProgramShowsEveryAnswer() throws Exception {
        Report r = Programs.run(SumCode.LESSON, DONE, dir);
        assertEquals("sum: 22\n", r.console());
        assertTrue(r.message().contains("[22, 20, 13, 4, 1, 0]"), r.message());
    }

    /** Students should find the two lines themselves, so only the hints may show them. */
    @Test
    void onlyTheHintsShowTheSolution() throws Exception {
        String page = Files.readString(Path.of("src/pages/problems/sum-of-an-array.html"));
        assertTrue(page.contains(STOP.trim()) && page.contains(STEP));
        String text = page.replaceAll("(?s)<div class=\"hint\">.*?</div>", "");
        for (String part : new String[] {"nums.length", "nums[i]", "i + 1", "return 0"}) assertFalse(text.contains(part), part);
    }

    @Test
    void mistakesWithTheEnd() throws Exception {
        expect(change(STOP, ""), 0, "Before you read");
        expect(change(STOP, "        if (i == nums.length - 1) return nums[i];\n"), 0, "Before you read");
        expect(change("return 0;", "return 1;"), 0, "returns 1");
        expect(change(STOP, "").replace(STEP, "return f(nums, i + 1);"), 0, "never stops");
    }

    @Test
    void mistakesInTheStep() throws Exception {
        expect(change(STEP, "return nums[i];"), 1, "never asks for the rest");
        expect(change(STEP, "return f(nums, i + 1);"), 1, "never adds its own number");
        expect(change(STEP, "return i + f(nums, i + 1);"), 1, "never adds its own number");
        expect(change(STEP, "return nums[i] * f(nums, i + 1);"), 1, "add with `+`");
        expect(change(STEP, "return nums[i] + f(nums, i);"), 1, "must move one number on");
        expect(change(STEP, "return nums[i] + f(nums, i++);"), 1, "must move one number on");
        expect(change(STEP, "return nums[i] + nums[i + 1] + f(nums, i + 1);"), 1, "outside `nums`");
        expect(change(STEP, "return nums[i] + f(nums, i + 1) + 1;"), 1, "Add nothing else");
        expect(change("if (i == nums.length)", "if (i >= nums.length)").replace(STEP, "return nums[i] + f(nums, i + 2);"), 1, "jumps over");
        expect(change("if (i == nums.length)", "if (i >= nums.length)").replace("f(nums, 0)", "f(nums, 1)"), 1, "Start with the first number");
    }

    @Test
    void aLoopIsNotTheExercise() throws Exception {
        expect(change(STEP, "int s = 0;\n        for (; i < nums.length; i++) s += nums[i];\n        return s;"), 1, "a loop does the work");
    }

    @Test
    void otherGoodProgramsPass() throws Exception {
        expect(change(STEP, "int rest = f(nums, i + 1);\n        return rest + nums[i];"), SumCode.STEPS, "Every step is right");
        expect(change("public int f(", "private int f("), SumCode.STEPS, "Every step is right");
        expect(change("public int f(int[] nums, int i)", "static int f(int[] a, int k)").replace("if (i == nums.length)", "if (k == a.length)")
                .replace(STEP, "return a[k] + f(a, k + 1);"), SumCode.STEPS, "Every step is right");
    }
}
