package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.BagCode.Bag;
import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real knapsack programs, runs them, and checks what the page would say. */
class BagCheckTest {
    private static final String PLAIN = BagCode.solvedUpTo(2);
    private static final String DONE = BagCode.solvedUpTo(3);
    private static final String STOP = "        if (i == weight.length || room == 0) return 0;\n";
    private static final String READ = "        if (memo[i][room] != -1) return memo[i][room];\n";
    private static final String FILL = "        for (int[] row : memo) Arrays.fill(row, -1);\n";

    @TempDir
    Path dir;

    private void expect(String source, int step, String part) throws Exception {
        said(Programs.run(BagCode.LESSON, source, dir), step, part);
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
        for (int k = 0; k <= BagCode.STEPS; k++) {
            Report r = Programs.run(BagCode.LESSON, BagCode.solvedUpTo(k), dir);
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            if (k < BagCode.STEPS) assertTrue(BagCode.solvedUpTo(k).contains("TODO step " + k));
            assertEquals(k == BagCode.STEPS, BagCheck.triesMemo(BagCode.solvedUpTo(k)));
        }
    }

    @Test
    void theFinishedProgramCountsTheMemo() throws Exception {
        Report r = Programs.run(BagCode.LESSON, DONE, dir);
        assertEquals("best value: 20\n", r.console());
        assertTrue(r.message().contains("66 cells and only 34 are filled"), r.message());
    }

    @Test
    void mistakesInThePlainRecursion() throws Exception {
        expect(change(PLAIN, STOP, ""), 0, "doesn't stop");
        expect(change(BagCode.solvedUpTo(0), "return -1;", "return weight[i];"), 0, "before you read `weight[i]`");
        expect(change(PLAIN, "return 0;", "return 1;"), 0, "nothing is left to take");
        expect(change(PLAIN, "Math.max(", "Math.min("), 1, "Math.max");
        expect(change(PLAIN, "if (weight[i] <= room) {", "{"), 1, "doesn't fit");
        expect(change(PLAIN, "weight[i] <= room", "weight[i] < room"), 1, "fills the bag exactly");
        expect(change(PLAIN, "room - weight[i]", "room"), 1, "uses up room");
        expect(change(PLAIN, "value[i] + ", ""), 1, "add its value");
        expect(change(PLAIN, "i + 1, room - weight[i]", "i, room - weight[i]"), 1, "Take is");
        expect(change(PLAIN, "i + 1, room)", "i, room)"), 1, "next item");
    }

    @Test
    void mistakesWithTheMemo() throws Exception {
        expect(change(DONE, FILL, ""), 2, "Fill it with -1");
        expect(change(DONE, STOP + READ, READ + STOP), 2, "after that");
        expect(change(DONE, "[capacity + 1]", "[capacity]"), 2, "`capacity + 1` columns");
        expect(change(DONE, "if (memo[i][room] != -1)", "if (memo[i][room] == -1)"), 2, "still -1");
        expect(change(DONE, "if (weight[i] <= room) {", "{"), 2, "becomes negative");
    }

    /** These programs are too slow to wait for, so the test says what they print until Run stops them. */
    @Test
    void aMemoThatDoesNotHelp() {
        StringBuilder output = new StringBuilder("@f 0\n");
        for (int k = 0; k < BagCode.CASES.length; k++) output.append("@best ").append(k).append(' ').append(BagCheck.best(BagCode.CASES[k])).append('\n');
        output.append("@many\n");
        said(BagCheck.check(change(DONE, "return memo[i][room] = Math", "return Math"), output.toString(), Ending.TOO_SLOW), 2, "never writes");
        said(BagCheck.check(change(DONE, READ, ""), output.toString(), Ending.TOO_SLOW), 2, "doesn't use them");
        output.append("@large ").append(BagCheck.best(BagCode.large())).append('\n');
        String zeroMark = change(change(DONE, FILL, ""), "memo[i][room] != -1", "memo[i][room] != 0");
        said(BagCheck.check(zeroMark, output.toString(), Ending.TOO_SLOW), 2, "0 can also be a real answer");
    }

    @Test
    void otherGoodProgramsPass() throws Exception {
        expect(DONE.replace("room", "w").replace("weight", "kg"), BagCode.STEPS, "Every step is right");
        expect(change(DONE, "public int f(", "private int f("), BagCode.STEPS, "Every step is right");
        // Another way to say it: let the room become negative, and make that a very bad choice.
        expect(change(change(DONE, "if (weight[i] <= room) {", "{"), STOP, "        if (room < 0) return -1_000_000;\n" + STOP), BagCode.STEPS, "Every step is right");
    }

    @Test
    void thePageShowsTheSameCode() throws Exception {
        String page = Files.readString(Path.of("src/pages/problems/0-1-knapsack.html")).replace("&lt;", "<");
        for (String line : (PLAIN + DONE).split("\n")) {
            String code = line.strip();
            if (line.contains("TODO") || code.startsWith("//") || line.contains("main(") || line.contains("println") || line.contains("{4, 2, 5, 1, 3, 6}") || line.contains("{7, 4, 9, 2, 6, 12}")) continue;
            if (code.startsWith("import") || code.startsWith("public int f(") && !code.contains("memo")) continue;
            if (code.equals("return f(weight, value, 0, capacity);")) continue;
            assertTrue(page.contains(code), code);
        }
    }

    @Test
    void theAnswersAreRight() {
        Random random = new Random(1);
        for (int k = 0; k < 500; k++) {
            int n = 1 + random.nextInt(8);
            Bag bag = new Bag(random.ints(n, 1, 9).toArray(), random.ints(n, 0, 9).toArray(), random.nextInt(25));
            int best = 0;
            for (int set = 0; set < 1 << n; set++) {
                int kilos = 0;
                int value = 0;
                for (int i = 0; i < n; i++) if ((set >> i & 1) == 1) {
                    kilos += bag.weight()[i];
                    value += bag.value()[i];
                }
                if (kilos <= bag.capacity()) best = Math.max(best, value);
            }
            assertEquals(best, BagCheck.best(bag));
        }
    }
}
