package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real Minimum Path Sum programs, runs them, and checks what the page would say. */
class PathCheckTest {
    private static final String PLAIN = PathCode.solvedUpTo(2);
    private static final String DONE = PathCode.solvedUpTo(3);
    private static final String GOAL = "        if (i == grid.length - 1 && j == grid[0].length - 1) return grid[i][j];\n";
    private static final String OUTSIDE = "        if (i >= grid.length || j >= grid[0].length) return 1_000_000;\n";
    private static final String READ = "        if (memo[i][j] != -1) return memo[i][j];\n";
    private static final String FILL = "        for (int[] row : memo) Arrays.fill(row, -1);\n";

    @TempDir
    Path dir;

    private void expect(String source, int step, String part) throws Exception {
        said(Programs.run(PathCode.LESSON, source, dir), step, part);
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
        for (int k = 0; k <= PathCode.STEPS; k++) {
            Report r = Programs.run(PathCode.LESSON, PathCode.solvedUpTo(k), dir);
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            if (k < PathCode.STEPS) assertTrue(PathCode.solvedUpTo(k).contains("TODO step " + k));
        }
    }

    @Test
    void theFinishedProgramShowsTheMemo() throws Exception {
        Report r = Programs.run(PathCode.LESSON, DONE, dir);
        assertEquals("cheapest: 7\n", r.console());
        assertTrue(r.message().contains("`[7, 6, 3]`, `[8, 7, 2]`, `[7, 3, -1]`"), r.message());
    }

    @Test
    void mistakesWithTheStops() throws Exception {
        expect(change(PLAIN, GOAL, ""), 0, "On the goal");
        expect(change(PLAIN, OUTSIDE, ""), 0, "doesn't stop");
        expect(change(PLAIN, "return 1_000_000;", "return 0;"), 0, "walk out of the grid");
        expect(change(PLAIN, "if (i >= grid.length || j >= grid[0].length)", "if (i >= grid.length)"), 0, "Right of the last column");
        expect(change(PathCode.solvedUpTo(1), OUTSIDE, ""), 0, "Below the last row");
    }

    @Test
    void mistakesInTheChoice() throws Exception {
        expect(change(PLAIN, "Math.min(", "Math.max("), 1, "Math.min");
        expect(change(PLAIN, "return 1_000_000;", "return Integer.MAX_VALUE;"), 1, "becomes negative");
        expect(change(PLAIN, " + grid[i][j];", ";"), 1, "Pay for the cell");
        expect(change(PLAIN, "f(grid, i, j + 1)", "f(grid, i + 1, j + 1)"), 1, "not both at once");
        expect(change(PLAIN, "f(grid, i, j + 1)", "f(grid, i + 1, j)"), 1, "also go right");
    }

    @Test
    void mistakesWithTheMemo() throws Exception {
        expect(change(DONE, FILL, ""), 2, "Fill it with -1");
        expect(change(DONE, GOAL + OUTSIDE + READ, READ + GOAL + OUTSIDE), 2, "after that");
        expect(change(DONE, "if (memo[i][j] != -1)", "if (memo[i][j] == -1)"), 2, "still -1");
    }

    /** These programs are too slow to wait for, so the test says what they print until Run stops them. */
    @Test
    void aMemoThatDoesNotHelp() {
        String output = "@f 2,2 1\n@f 3,1 1000000\n@f 1,3 1000000\n@cost 0 7\n@cost 1 5\n@cost 2 6\n@cost 3 3\n@cost 4 12\n@cost 5 0\n@many\n";
        said(PathCheck.check(change(DONE, "return memo[i][j] = Math", "return Math"), output, Ending.TOO_SLOW), 2, "never writes");
        said(PathCheck.check(change(DONE, READ, ""), output, Ending.TOO_SLOW), 2, "doesn't use them");
        String zeroMark = change(change(DONE, FILL, ""), "memo[i][j] != -1", "memo[i][j] != 0");
        said(PathCheck.check(zeroMark, output + "@large " + PathCheck.cheapest(PathCode.large()) + "\n", Ending.TOO_SLOW), 2, "0 can also be a real answer");
    }

    @Test
    void onlyAMemoIsTriedOnTheLargeGrid() {
        for (int k = 0; k < PathCode.STEPS; k++) assertTrue(!PathCheck.triesMemo(PathCode.solvedUpTo(k)), "solved up to " + k);
        assertTrue(PathCheck.triesMemo(DONE));
        assertTrue(PathCheck.triesMemo(DONE.replace("[i][j]", "[r][c]")));
    }

    @Test
    void otherGoodProgramsPass() throws Exception {
        expect(DONE.replace("grid", "g"), PathCode.STEPS, "Every step is right");
        expect(change(DONE, "public int f(", "private int f("), PathCode.STEPS, "Every step is right");
        expect(PLAIN.replace("grid", "g"), 2, "same cells again");
    }

    @Test
    void thePageShowsTheSameCode() throws Exception {
        String page = Files.readString(Path.of("src/pages/problems/minimum-path-sum.html")).replace("&amp;", "&").replace("&gt;", ">");
        for (String line : PLAIN.substring(PLAIN.indexOf("public int f(")).split("\n")) {
            if (!line.contains("TODO")) assertTrue(page.contains(line.strip()), line);
        }
        for (String line : DONE.substring(DONE.indexOf("int[][] memo = new")).split("\n")) {
            if (!line.strip().startsWith("//") && !line.contains("public int f(")) assertTrue(page.contains(line.strip()), line);
        }
        // From one corner of a 20 by 20 grid to the other there are 19 steps down and 19 right, in any order.
        BigInteger walks = BigInteger.ONE;
        for (int k = 1; k <= 19; k++) walks = walks.multiply(BigInteger.valueOf(19 + k)).divide(BigInteger.valueOf(k));
        assertEquals("35345263800", walks.toString());
    }

    @Test
    void theAnswersAreRight() {
        Random random = new Random(1);
        for (int k = 0; k < 500; k++) {
            int[][] g = new int[1 + random.nextInt(5)][1 + random.nextInt(5)];
            for (int[] row : g) for (int c = 0; c < row.length; c++) row[c] = random.nextInt(9);
            assertEquals(everyWalk(g, 0, 0), PathCheck.cheapest(g));
        }
    }

    private static int everyWalk(int[][] g, int i, int j) {
        if (i == g.length || j == g[0].length) return 1_000_000;
        if (i == g.length - 1 && j == g[0].length - 1) return g[i][j];
        return g[i][j] + Math.min(everyWalk(g, i + 1, j), everyWalk(g, i, j + 1));
    }
}
