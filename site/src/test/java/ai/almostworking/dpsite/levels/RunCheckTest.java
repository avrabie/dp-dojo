package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles real programs, runs them, and checks what the page would say. */
class RunCheckTest {
    private static final String DONE = LdsCode.solvedUpTo(5);

    @TempDir
    Path dir;

    private Report run(String source) throws Exception {
        Path files = Files.createTempDirectory(dir, "run");
        Path a = Files.writeString(files.resolve(LdsCode.CLASS_NAME + ".java"), source);
        Path b = Files.writeString(files.resolve("Run.java"), LdsCode.runner(source));
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, a.toString(), b.toString()), source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream before = System.out;
        Ending ending = Ending.FINISHED;
        System.setOut(new PrintStream(out, true));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {files.toUri().toURL()})) {
            loader.loadClass("Run").getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        } catch (java.lang.reflect.InvocationTargetException e) {
            ending = e.getCause() instanceof StackOverflowError ? Ending.TOO_DEEP : Ending.CRASHED;
        } finally {
            System.setOut(before);
        }
        return RunCheck.check(source, out.toString(), ending);
    }

    private void expect(String source, int step, String part) throws Exception {
        Report r = run(source);
        assertEquals(step, r.step(), r.message() + " " + r.why());
        assertTrue((r.message() + " " + r.why()).contains(part), r.message() + " " + r.why());
    }

    private static String change(String from, String to) {
        assertTrue(DONE.contains(from), from);
        return DONE.replace(from, to);
    }

    @Test
    void everyCheckpointStopsAtTheNextStep() throws Exception {
        for (int k = 0; k <= LdsCode.STEPS; k++) assertEquals(k, run(LdsCode.solvedUpTo(k)).step(), "solved up to " + k);
    }

    @Test
    void theConsoleShowsTheirOwnMain() throws Exception {
        assertTrue(run(DONE).console().endsWith("answer: [1, 2, 4, 8]\n"));
        assertEquals(5, run(change("public static void main(String[] args)", "static void main()")).step());
    }

    @Test
    void aLoopIsAsGoodAsRecursion() throws Exception {
        String recursion = DONE.substring(DONE.indexOf("        if (index == -1)"), DONE.indexOf("        return result;"));
        assertEquals(5, run(change(recursion, "List<Integer> result = new ArrayList<>();\n"
                + "while (index != -1) { result.add(nums[index]); index = parent[index]; }\n")).step());
    }

    @Test
    void mistakesInF() throws Exception {
        expect(change("int maxLen = 1;", "int maxLen = 0;"), 1, "one too small");
        expect(change("len[j] + 1 > maxLen", "len[j] > maxLen"), 1, "Compare the same value");
        expect(change("nums[i] % nums[j]", "nums[j] % nums[i]"), 1, "other way round");
        expect(change("j < i; j++", "j <= nums.length; j++"), 1, "j must stay below i");
        expect(change("parent[i] = -1;", ""), 2, "never set -1");
        expect(change("parent[i] = j;", "parent[i] = nums[j];"), 2, "Save the index");
        expect(DONE.replace("                    parent[i] = j;\n                }\n", "                }\n                parent[i] = j;\n"), 2, "every number that divides");
    }

    @Test
    void mistakesInTheEnd() throws Exception {
        expect(change("return maxIndex;", "return maxLen;"), 3, "returned");
        expect(change("return maxIndex;", "return len.length - 1;"), 3, "last number");
        expect(change("return maxIndex;", "return -1;"), 3, "doesn't exist");
        expect(change("if (index == -1) return new ArrayList<>();", ""), 4, "must stop when");
        expect(change("walkBack(nums, parent, parent[index])", "walkBack(nums, parent, index)"), 4, "never stops");
        expect(change("result.add(nums[index]);", "result.add(index);"), 4, "indexes instead of numbers");
        expect(change("result.add(nums[index]);", ""), 4, "empty list");
    }

    @Test
    void anEndlessLoop() {
        String rows = "@case 0\nnums: [1, 2, 3, 4, 8, 9]\nlen: [1, 2, 2, 3, 4, 3]\nparent: [-1, 0, 0, 1, 3, 2]\n";
        assertEquals(4, RunCheck.check(DONE, rows, Ending.TOO_SLOW).step());
        assertEquals(3, RunCheck.check(LdsCode.solvedUpTo(4), rows, Ending.TOO_SLOW).step());
        assertEquals(1, RunCheck.check(DONE, "@case 0\n", Ending.TOO_SLOW).step());
    }

    @Test
    void showsWhatTheProgramPrinted() throws Exception {
        String console = run(change("Arrays.sort(nums);", "Arrays.sort(nums); System.out.println(\"hi \" + nums.length);")).console();
        assertTrue(console.startsWith("hi 6\nnums: [1, 2, 3, 4, 8, 9]\n"), console);
        assertTrue(console.contains("answer: "), console);
    }

    @Test
    void showsThePrintedPartWhenMainNeverRan() throws Exception {
        String console = run(change("if (index == -1) return new ArrayList<>();", "System.out.println(\"at \" + index); if (index == -1) return walkBack(nums, parent, index);")).console();
        assertTrue(console.startsWith("nums: [1, 2, 3, 4, 8, 9]\n"), console);
        assertTrue(console.contains("at -1\n") && !console.contains("@"), console.substring(0, Math.min(200, console.length())));
    }
}
