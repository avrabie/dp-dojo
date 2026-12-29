package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real Longest Common Subsequence programs, runs them, and checks what the page would say. */
class WordsCheckTest {
    private static final String SAME_ONLY = WordsCode.solvedUpTo(2);
    private static final String PLAIN = WordsCode.solvedUpTo(3);
    private static final String DONE = WordsCode.solvedUpTo(4);
    private static final String STOP = "        if (i == text1.length() || j == text2.length()) return 0;\n";
    private static final String READ = "        if (memo[i][j] != -1) return memo[i][j];\n";
    private static final String FILL = "        for (int[] row : memo) Arrays.fill(row, -1);\n";

    @TempDir
    Path dir;

    private void expect(String source, int step, String part) throws Exception {
        said(Programs.run(WordsCode.LESSON, source, dir), step, part);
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
        for (int k = 0; k <= WordsCode.STEPS; k++) {
            String program = WordsCode.solvedUpTo(k);
            Report r = Programs.run(WordsCode.LESSON, program, dir);
            assertEquals(k, r.step(), "solved up to " + k + ": " + r.message());
            if (k < WordsCode.STEPS) assertTrue(program.contains("TODO step " + k));
            assertEquals(k == WordsCode.STEPS, WordsCheck.triesMemo(program));
        }
        assertEquals("longest: 3\n", Programs.run(WordsCode.LESSON, DONE, dir).console());
    }

    @Test
    void mistakesInThePlainRecursion() throws Exception {
        expect(change(SAME_ONLY, STOP, ""), 0, "before you compare letters");
        expect(change(SAME_ONLY, " || j == text2.length()", ""), 0, "`text2` is at its end");
        expect(change(PLAIN, "return 0;", "return 1;"), 0, "no pair of letters is left");
        expect(change(SAME_ONLY, "return 1 + f(", "return f("), 1, "Count this pair");
        expect(change(SAME_ONLY, "i + 1, j + 1", "i + 1, j"), 1, "move both fingers");
        expect(change(PLAIN, "Math.max(", "Math.min("), 2, "Math.max");
        expect(change(PLAIN, "int skip1 = f(text1, text2, i + 1, j)", "int skip1 = 0"), 2, "skip the letter of `text1`");
        expect(change(PLAIN, "int skip2 = f(text1, text2, i, j + 1)", "int skip2 = 0"), 2, "skip the letter of `text2`");
        expect(change(PLAIN, "Math.max(skip1, skip2)", "Math.max(skip1, skip2) + 1"), 2, "Don't add anything");
        expect(change(PLAIN, "f(text1, text2, i + 1, j);", "f(text1, text2, i, j);"), 2, "Each call must move on");
    }

    @Test
    void mistakesWithTheMemo() throws Exception {
        expect(change(DONE, FILL, ""), 3, "Fill it with -1");
        expect(change(DONE, STOP + READ, READ + STOP), 3, "before it reads the memo");
        expect(change(DONE, "[text1.length()][text2.length()]", "[text2.length()][text1.length()]"), 3, "a row for every letter of `text1`");
        expect(change(DONE, "if (memo[i][j] != -1)", "if (memo[i][j] == -1)"), 3, "still -1");
    }

    /** These programs are too slow to wait for, so the test says what they print until Run stops them. */
    @Test
    void aMemoThatDoesNotHelp() {
        StringBuilder output = new StringBuilder("@f 7,2 0\n@f 3,5 0\n");
        for (int k = 0; k < WordsCode.CASES.length; k++) output.append("@length ").append(k).append(' ').append(WordsCheck.longest(WordsCode.CASES[k])).append('\n');
        output.append("@many\n");
        said(WordsCheck.check(change(DONE, "return memo[i][j] = Math", "return Math"), output.toString(), Ending.TOO_SLOW), 3, "never writes");
        said(WordsCheck.check(change(DONE, READ, ""), output.toString(), Ending.TOO_SLOW), 3, "doesn't use them");
        output.append("@large ").append(WordsCheck.longest(WordsCode.LARGE)).append('\n');
        String zeroMark = change(change(DONE, FILL, ""), "memo[i][j] != -1", "memo[i][j] != 0");
        said(WordsCheck.check(zeroMark, output.toString(), Ending.TOO_SLOW), 3, "0 can also be a real answer");
    }

    @Test
    void otherGoodProgramsPass() throws Exception {
        // Adrian's version has one row and one column more, and stores the pairs or not.
        expect(change(DONE, "[text1.length()][text2.length()]", "[text1.length() + 1][text2.length() + 1]"), WordsCode.STEPS, "Every step is right");
        expect(change(DONE, "return 1 + f(", "return memo[i][j] = 1 + f("), WordsCode.STEPS, "Every step is right");
        expect(DONE.replace("text1", "a").replace("text2", "b"), WordsCode.STEPS, "Every step is right");
        expect(change(DONE, "public int f(", "private int f("), WordsCode.STEPS, "Every step is right");
    }

    @Test
    void thePageShowsTheSameCode() throws Exception {
        String page = Files.readString(Path.of("src/pages/problems/longest-common-subsequence.html"));
        for (String line : (PLAIN + DONE).split("\n")) {
            String code = line.strip();
            if (line.contains("TODO") || code.startsWith("//") || code.startsWith("import") || line.contains("main(") || line.contains("println")) continue;
            assertTrue(page.contains(code), code);
        }
    }

    @Test
    void theNumbersAreRight() {
        Random random = new Random(1);
        for (int k = 0; k < 1000; k++) {
            String[] words = {word(random), word(random)};
            assertEquals(everyWay(words[0], words[1]), WordsCheck.longest(words), words[0] + " " + words[1]);
        }
        // Words of 20 letters that share none: every call tries both ways until one word is at its end.
        long[][] calls = new long[21][21];
        for (int i = 0; i <= 20; i++) for (int j = 0; j <= 20; j++) calls[i][j] = i == 0 || j == 0 ? 1 : 1 + calls[i - 1][j] + calls[i][j - 1];
        assertTrue(calls[20][20] > 100_000_000_000L);
    }

    private static String word(Random random) {
        StringBuilder s = new StringBuilder();
        for (int k = random.nextInt(8); k >= 0; k--) s.append((char) ('a' + random.nextInt(3)));
        return s.toString();
    }

    /** Tries every way to cross out letters in a. */
    private static int everyWay(String a, String b) {
        int best = 0;
        for (int set = 0; set < 1 << a.length(); set++) {
            int at = 0;
            for (int i = 0; i < a.length() && at >= 0; i++) if ((set >> i & 1) == 1) at = b.indexOf(a.charAt(i), at) + 1 == 0 ? -1 : b.indexOf(a.charAt(i), at) + 1;
            if (at >= 0) best = Math.max(best, Integer.bitCount(set));
        }
        return best;
    }
}
