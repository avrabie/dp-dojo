package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Tests every lesson in Lessons, and Recipe itself with House Robber. */
class RecipeTest {
    private static final Recipe ROBBER = new Recipe("house-robber", "House Robber", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    System.out.println("most: " + new Solution().rob(new int[] {2, 7, 9, 3, 1}));
                }

                public int rob(int[] nums) {
            todo2|        // TODO step 2: create the memo
            todo2|        return f(nums, 0);
            done2|        int[] memo = new int[nums.length];
            done2|        Arrays.fill(memo, -1);
            done2|        return f(nums, 0, memo);
                }

            todo2|    public int f(int[] nums, int i) {
            done2|    public int f(int[] nums, int i, int[] memo) {
            todo0|        // TODO step 0: when do we stop?
            done0|        if (i >= nums.length) return 0;
            done2|        if (memo[i] != -1) return memo[i];
            todo1|        // TODO step 1: rob, or skip
            todo1|        return -1;   // for now
            done1 todo2|        return Math.max(nums[i] + f(nums, i + 2), f(nums, i + 1));   // TODO step 2: remember it
            done2|        return memo[i] = Math.max(nums[i] + f(nums, i + 2, memo), f(nums, i + 1, memo));
                }
            }
            """)
            .probe(0, "f(new int[] {2, 7, 9, 3, 1}, 5)", 0, "After the last house", "Return 0 when no house is left.")
            .solves("rob(new int[] {2, 7, 9, 3, 1})", 12)
            .solves("rob(new int[] {2, 1, 1, 2})", 4)
            .otherwise("Take the better one.")
            .memo("new int[5]", "f(new int[] {2, 7, 9, 3, 1}, 0)")
            .large("rob(new int[60])", 0, "60 empty houses", "")
            .mistake(1, "i + 2", "i + 1", "\\+f\\(nums,i\\+1", "You robbed a neighbour.");

    @TempDir
    Path dir;

    static Stream<Recipe> lessons() {
        return Stream.concat(Stream.of(ROBBER), Lessons.ALL.stream());
    }

    private static String change(String program, String from, String to) {
        assertTrue(program.contains(from), "The program has no: " + from);
        return program.replace(from, to);
    }

    private static String said(Report r) {
        return r.message() + " | " + r.why();
    }

    @ParameterizedTest @MethodSource("lessons")
    void everyCheckpointStopsAtTheNextStep(Recipe lesson) throws Exception {
        for (int k = 0; k <= lesson.steps(); k++) {
            Report r = Programs.run(lesson, lesson.solvedUpTo(k), dir);
            assertEquals(k, r.step(), lesson.key() + " solved up to " + k + ": " + said(r));
            if (k < lesson.steps()) assertTrue(lesson.solvedUpTo(k).contains("TODO step " + k), "TODO step " + k);
            else assertFalse(lesson.solvedUpTo(k).contains("TODO"), "a TODO is left");
        }
        assertTrue(lesson.signature().startsWith("public "), lesson.signature());
    }

    @ParameterizedTest @MethodSource("lessons")
    void everyMistakeIsExplained(Recipe lesson) throws Exception {
        assertFalse(lesson.mistakes().isEmpty());
        for (Recipe.Mistake m : lesson.mistakes()) {
            boolean memo = lesson.hasMemo() && m.step() == lesson.steps() - 1;
            String source = change(lesson.solvedUpTo(lesson.steps() - (lesson.hasMemo() && !memo ? 1 : 0)), m.from(), m.to());
            Report r = Programs.run(lesson, source, dir);
            assertEquals(m.step() + " " + m.why(), r.step() + " " + r.why(), m.from() + " -> " + m.to() + ": " + said(r));
        }
    }

    @ParameterizedTest @MethodSource("lessons")
    void aPrivateHelperPasses(Recipe lesson) throws Exception {
        String done = lesson.solvedUpTo(lesson.steps());
        for (Recipe.Call c : lesson.probes()) done = done.replaceAll("public (\\w+) " + c.call().split("\\(")[0] + "\\(", "private $1 " + c.call().split("\\(")[0] + "(");
        Report r = Programs.run(lesson, done, dir);
        assertEquals(lesson.steps(), r.step(), said(r));
    }

    /** A student may print the memo. For the large example that would be too much, so there nobody sees it. */
    @Test
    void printingTheMemoIsFine() throws Exception {
        Recipe lesson = Lessons.get("maximal-square");
        String loud = change(lesson.solvedUpTo(lesson.steps()), "        int size = maxSize(dp);", "        for (int[] row : dp) System.out.println(Arrays.toString(row));\n        int size = maxSize(dp);");
        assertEquals(lesson.steps(), Programs.run(lesson, loud, dir).step());
        assertTrue(lesson.runner(loud).contains("setOut"));
    }

    /** Without the memo, the large example must be too slow, or nobody notices a memo that doesn't help. */
    @ParameterizedTest @MethodSource("lessons")
    void theLargeExampleNeedsTheMemo(Recipe lesson) throws Exception {
        if (!lesson.hasMemo()) return;
        assertFalse(lesson.larges().isEmpty(), "Add a large example");
        String plain = lesson.solvedUpTo(lesson.steps() - 1);
        Path files = Files.createTempDirectory(dir, "slow");
        Path a = Files.writeString(files.resolve("Solution.java"), plain);
        Path b = Files.writeString(files.resolve("Slow.java"), "class Slow { public static void main(String[] a) { new Solution()." + lesson.larges().get(0).call() + "; } }");
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, a.toString(), b.toString()));
        Process p = new ProcessBuilder(System.getProperty("java.home") + File.separator + "bin" + File.separator + "java", "-cp", files.toString(), "Slow")
                .redirectErrorStream(true).redirectOutput(files.resolve("out").toFile()).start();
        boolean ended = p.waitFor(1500, TimeUnit.MILLISECONDS);
        p.destroyForcibly().waitFor();
        assertFalse(ended, "The large example is fast without a memo too, or it crashed: " + Files.readString(files.resolve("out")));
    }

    /** The text asks questions. Only the hints show the solution, and the last hint of a step is exactly the code of the lesson. */
    @ParameterizedTest @MethodSource("lessons")
    void thePageFitsTheCode(Recipe lesson) throws Exception {
        if (lesson == ROBBER) return;
        String page = Files.readString(Path.of("src/pages/problems/" + lesson.key() + ".html")).replace("&gt;", ">").replace("&lt;", "<").replace("&amp;", "&");
        assertTrue(page.contains("data-lesson=\"" + lesson.key() + "\""), "The page doesn't open this lesson");
        String all = lesson.solvedUpTo(lesson.steps() - (lesson.hasMemo() ? 1 : 0)) + lesson.solvedUpTo(lesson.steps());
        String[] parts = page.split("<div data-step=\"");
        assertEquals(lesson.steps(), parts.length - 1, "steps on the page");
        Pattern hint = Pattern.compile("(?s)<div class=\"hint\">(.*?)</div>");
        for (int k = 1; k < parts.length; k++) {
            assertTrue(parts[k].startsWith((k - 1) + "\""), "The steps are numbered from 0");
            String last = "";
            Matcher m = hint.matcher(parts[k]);
            while (m.find()) last = m.group(1);
            Matcher code = Pattern.compile("(?s)<pre><code>(.*?)</code></pre>").matcher(last);
            assertTrue(code.find(), "The last hint of step " + (k - 1) + " shows its code");
            for (String line : code.group(1).split("\n")) {
                String bare = line.replaceAll("//.*", "").strip();
                assertTrue(all.contains(bare), "Not in the program: " + bare);
            }
        }
        String text = hint.matcher(page).replaceAll("");
        List<String> given = lesson.solvedUpTo(0).lines().map(String::strip).toList();
        for (String line : all.split("\n")) {
            String bare = line.replaceAll("//.*", "").strip();
            if (bare.length() > 12 && !given.contains(bare)) assertFalse(text.contains(bare), "Outside the hints, the page gives away: " + bare);
        }
    }

    /** The right clicks give the answer of the page, and every wrong one is explained. */
    @ParameterizedTest @MethodSource("lessons")
    void theFormulaFitsTheLesson(Recipe lesson) throws Exception {
        FormulaMaker f = lesson.formula();
        if (f == null) return;
        assertTrue(Files.readString(Path.of("src/pages/problems/" + lesson.key() + ".html")).contains("data-widget=\"make-formula\" data-lesson=\"" + lesson.key() + "\""), "The page doesn't show the formula");
        f.restart();
        for (int i = 0; i < f.rows; i++) {
            for (int j = 0; j < f.columns; j++) {
                int row = i;
                int column = j;
                if (f.possibilities.stream().noneMatch(p -> p.row() == row && p.column() == column)) explained(f.move(i, j), "place " + i + ", " + j);
            }
        }
        for (int k = f.possibilities.size() - 1; k >= 0; k--) assertTrue(f.move(f.possibilities.get(k).row(), f.possibilities.get(k).column()).good());
        assertEquals(FormulaMaker.Stage.JOIN, f.stage());
        for (FormulaMaker.Join j : f.joins) if (j.pattern() == null) explained(f.join(j), j.label());
        for (FormulaMaker.Join j : f.joins) {
            if (j.pattern() == null) continue;
            assertEquals(f.possibilities.size(), j.pattern().split("#", -1).length - 1, "one # for every possibility");
            f.join(j);
        }
        assertEquals(FormulaMaker.Stage.STOPS, f.stage());
        everyStop(f, 0, new int[f.stops.size()]);
        f.restart();
        while (f.stage() != FormulaMaker.Stage.DONE) f.showNext();
        assertEquals(f.first() == null ? lesson.answer() : "" + f.first(), "" + f.fill()[0][0], "the first place of the board");
        for (FormulaMaker.Possibility p : f.possibilities) assertEquals(p.known(), f.fill()[p.row()][p.column()], "known answer of " + p.term());
        assertFalse(f.formula().contains("?") || f.question().isBlank());
        f.restart();
    }

    private static void explained(FormulaMaker.Reply r, String about) {
        assertFalse(r.good(), about);
        assertFalse(r.text() == null || r.text().isBlank() || r.text().contains("null"), about);
    }

    private static void everyStop(FormulaMaker f, int k, int[] chosen) {
        if (k < chosen.length) {
            assertTrue(java.util.Arrays.stream(f.stops.get(k).choices()).anyMatch(c -> c == f.stops.get(k).answer()), "the right answer is a choice");
            for (int c : f.stops.get(k).choices()) {
                chosen[k] = c;
                everyStop(f, k + 1, chosen);
            }
            return;
        }
        FormulaMaker.Reply r = null;
        boolean right = true;
        for (int s = 0; s < chosen.length; s++) {
            r = f.stop(s, chosen[s]);
            right &= chosen[s] == f.stops.get(s).answer();
        }
        if (right) assertTrue(r.good());
        else explained(r, java.util.Arrays.toString(chosen));
    }

    // ---- What Recipe says about every memo

    private static final String DONE = ROBBER.solvedUpTo(3);

    private void expect(String source, int step, String part) throws Exception {
        Report r = Programs.run(ROBBER, source, dir);
        assertEquals(step, r.step(), said(r));
        assertTrue(said(r).contains(part), said(r));
    }

    @Test
    void mistakesWithAMemo() throws Exception {
        expect(change(DONE, "        Arrays.fill(memo, -1);\n", ""), 2, "Fill it with -1");
        expect(change(DONE, "memo[i] != -1", "memo[i] == -1"), 2, "not solved yet");
        String read = "        if (memo[i] != -1) return memo[i];\n";
        String stop = "        if (i >= nums.length) return 0;\n";
        expect(change(DONE, stop + read, read + stop), 2, "read the memo after them");
        String fast = "@probe 0 0\n@case 0 12\n@case 1 4\n";
        assertTrue(ROBBER.check(change(DONE, read, ""), fast, Ending.TOO_SLOW).why().contains("don’t use them"));
        assertTrue(ROBBER.check(change(DONE, "memo[i] = Math", "Math"), fast, Ending.TOO_SLOW).why().contains("never write"));
    }

    @Test
    void mistakesWithoutAMemo() throws Exception {
        String plain = ROBBER.solvedUpTo(2);
        expect(change(plain, "        if (i >= nums.length) return 0;\n", ""), 0, "stopped with `ArrayIndexOutOfBoundsException`");
        expect(change(plain, "f(nums, i + 1)", "f(nums, i)"), 1, "never stops");
        expect(change(plain, "Math.max", "Math.min"), 1, "Take the better one.");
    }

    @Test
    void otherGoodMemosPass() throws Exception {
        expect(DONE, 3, "`[12, 10, 10, 3, 1]`");
        expect(DONE.replace("nums", "a").replace("memo", "dp").replace("int[] dp)", "int dp[])"), 3, "Every step is right");
        expect(DONE.replace("int[] memo", "Integer[] memo").replace("new int[nums", "new Integer[nums").replace("        Arrays.fill(memo, -1);\n", "").replace("!= -1", "!= null"), 3, "Every step is right");
        expect(DONE.replace("int[] memo = new int[nums.length]", "Map<Integer, Integer> memo = new HashMap<>()").replace("        Arrays.fill(memo, -1);\n", "")
                .replace("int[] memo", "Map<Integer, Integer> memo").replace("if (memo[i] != -1) return memo[i];", "if (memo.containsKey(i)) return memo.get(i);")
                .replace("return memo[i] = Math.max(nums[i] + f(nums, i + 2, memo), f(nums, i + 1, memo));", "int best = Math.max(nums[i] + f(nums, i + 2, memo), f(nums, i + 1, memo));\n        memo.put(i, best);\n        return best;"), 3, "Every step is right");
    }

    /** The recurrence is checked with an array, with a memo, and with other parameter names. */
    @Test
    void theRecurrenceAlone() throws Exception {
        Recipe lesson = new Recipe("house-robber", "House Robber", 3, ROBBER.solvedUpTo(2))
                .trust(0, "f(new int[] {2, 7, 9, 3, 1}, 0)", 12, "Rob or skip?", "f(new int[] {2, 7, 9, 3, 1}, 1)", 10, "f(new int[] {2, 7, 9, 3, 1}, 2)", 10)
                .probe(1, "f(new int[] {2, 7, 9, 3, 1}, 5)", 0, "After the last house", "")
                .solves("rob(new int[] {2, 7, 9, 3, 1})", 12).memo("new int[5]", "f(new int[] {2, 7, 9, 3, 1}, 0)");
        String plain = ROBBER.solvedUpTo(2);
        String noStop = change(plain, "        if (i >= nums.length) return 0;\n", "");
        assertEquals(0, Programs.run(lesson, ROBBER.solvedUpTo(0), dir).step());
        assertEquals(1, Programs.run(lesson, noStop, dir).step());
        assertEquals(2, Programs.run(lesson, plain.replace("nums", "a"), dir).step());
        assertEquals(3, Programs.run(lesson, DONE, dir).step());
        assertEquals(2, Programs.run(lesson, plain.replace("public int f(", "static int f("), dir).step());
        assertTrue(said(Programs.run(lesson, change(noStop, "i + 2", "i + 3"), dir)).contains("`f(3)`"));
        assertTrue(said(Programs.run(lesson, change(noStop, "Math.max", "Math.min"), dir)).contains("must be 12, but yours is 10"));
    }
}
