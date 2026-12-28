package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real House Robber programs, runs them, and checks what the page would say. */
class HrCheckTest {
    private static final String DONE = HrCode.solvedUpTo(HrCode.STEPS);

    @TempDir
    Path dir;

    private Report run(String source) throws Exception {
        return Programs.run(HrCode.LESSON, source, dir);
    }

    private void expect(String source, int step, String part) throws Exception {
        Report r = run(source);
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
        for (int k = 0; k <= HrCode.STEPS; k++) {
            Report r = run(HrCode.solvedUpTo(k));
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            // The page says "Step k-1 is right, now do step k" only while the TODO of step k is still there.
            if (k < HrCode.STEPS) assertTrue(HrCode.solvedUpTo(k).contains("TODO step " + k));
        }
    }

    @Test
    void theFinishedProgramIsTheDojoSolution() throws Exception {
        String dojo = Files.readString(Path.of("../dojo/dp-dojo/src/main/java/ai/almostworking/dpdojo/dp/level1/HouseRobber.java"));
        String body = dojo.substring(dojo.indexOf("private static int f("));
        body = body.substring(body.indexOf('{') + 1, body.indexOf("\n    }"));
        for (String line : body.strip().split("\n")) {
            String code = line.strip().replace("f(nums, ", "f(nums, ");
            assertTrue(DONE.contains(code), code);
        }
        assertTrue(DONE.contains("Arrays.fill(dp, -1);"));
    }

    @Test
    void theFinishedProgramPrintsThePicture() throws Exception {
        Report r = run(DONE);
        assertEquals(HrCode.STEPS, r.step(), r.message());
        assertTrue(r.console().endsWith("nums: [2, 7, 9, 3, 1]\ndp: [12, 10, 10, 3, 1]\nanswer: 12\n"), r.console());
        assertTrue(HrCode.picture(r) != null);
    }

    @Test
    void mistakesWithTheBaseCase() throws Exception {
        expect(change("        if (i >= nums.length) return 0;\n", ""), 0, "base case");
        expect(change("if (i >= nums.length) return 0;", "if (i == nums.length) return 0;"), 0, "i >= nums.length");
        expect(change("if (i >= nums.length) return 0;", "if (i >= nums.length) return 1;"), 0, "no money left");
        expect(change("        if (i >= nums.length) return 0;\n        if (dp[i] != -1) return dp[i];\n",
                "        if (dp[i] != -1) return dp[i];\n        if (i >= nums.length) return 0;\n"), 0, "before the base case");
    }

    @Test
    void mistakesInTheChoice() throws Exception {
        expect(change("f(nums, i + 2, dp)", "f(nums, i + 1, dp)"), 1, "i + 2");
        expect(change("Math.max(rob, skip)", "Math.min(rob, skip)"), 2, "Math.max");
        expect(HrCode.solvedUpTo(2).replace("        // TODO step 2: skip house i, and return the larger\n", ""), 2, "skip");
    }

    @Test
    void mistakesWithTheMemo() throws Exception {
        expect(change("return dp[i] = Math.max(rob, skip);", "return Math.max(rob, skip);"), 3, "never stores");
        expect(change("        Arrays.fill(dp, -1);\n", ""), 3, "Fill `dp` with -1");
        expect(change("        Arrays.fill(dp, -1);\n", "").replace("dp[i] != -1", "dp[i] != 0"), 3, "uses 0 to mean");
        expect(change("return dp[i] = Math.max(rob, skip);", "dp[i] = rob; return Math.max(rob, skip);"), 3, "same value that you return");
    }

    @Test
    void stepThreeSaysWhyItIsSlow() {
        assertTrue(HrCode.beforeStep(3).contains("4,356,617"), HrCode.beforeStep(3));
    }

    @Test
    void theDownloadsFollowTheSameSteps() throws Exception {
        String starter = Files.readString(Path.of("src/main/web/files/HouseRobberStarter.java")).replace("HouseRobberStarter", HrCode.CLASS_NAME);
        String solution = Files.readString(Path.of("src/main/web/files/HouseRobberSolution.java")).replace("HouseRobberSolution", HrCode.CLASS_NAME);
        assertEquals(0, run(starter).step());
        assertEquals(HrCode.STEPS, run(solution).step());
    }

    @Test
    void aPastedOutput() {
        assertTrue(HrCheck.pasted("nums: [2, 7, 9, 3, 1]\ndp: [12, 10, 10, 3, 1]\nanswer: 12").stream().allMatch(OutputCheck.Finding::ok));
        assertTrue(HrCheck.pasted("nums: [2, 1, 1, 2]\ndp: [0, 0, 0, 0]\nanswer: 3").get(0).full().contains("skip"));
        assertTrue(HrCheck.pasted("nums: [2, 7, 9, 3, 1]\ndp: [0, 0, 0, 0, 0]\nanswer: 12").get(1).full().contains("remembers nothing"));
    }
}
