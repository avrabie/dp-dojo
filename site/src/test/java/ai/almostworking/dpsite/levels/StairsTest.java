package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the two programs on the Climbing Stairs page, and checks the numbers that the page and its tree show. */
class StairsTest {
    private static final Path PAGE = Path.of("src/pages/problems/climbing-stairs.html");
    private static final int[] WAYS = {0, 1, 2, 3, 5, 8, 13, 21, 34, 55, 89};

    @TempDir
    Path dir;

    @Test
    void bothProgramsOnThePageAreRight() throws Exception {
        Matcher code = Pattern.compile("(?s)<pre><code>(class Solution.*?)</code></pre>").matcher(Files.readString(PAGE));
        int programs = 0;
        while (code.find()) {
            String source = code.group(1).replace("&gt;", ">").replace("&lt;", "<").replaceFirst("class", "import java.util.*;\npublic class");
            for (int n = 1; n < WAYS.length; n++) assertEquals(WAYS[n], climb(source, n));
            programs++;
            if (programs == 2) assertEquals(1836311903, climb(source, 45));
        }
        assertEquals(2, programs);
    }

    private int climb(String source, int n) throws Exception {
        Path files = Files.createTempDirectory(dir, "run");
        Path file = Files.writeString(files.resolve("Solution.java"), source);
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, file.toString()));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {files.toUri().toURL()})) {
            Class<?> type = loader.loadClass("Solution");
            return (int) type.getMethod("climbStairs", int.class).invoke(type.getConstructor().newInstance(), n);
        }
    }

    @Test
    void theTreeHasOneGoalForEveryWay() {
        for (int n = CallShape.STAIRS.smallest(); n <= CallShape.STAIRS.largest(); n++) {
            assertEquals(WAYS[n], goals(CallShape.tree(CallShape.STAIRS, n), n));
            assertTrue(CallShape.STAIRS.plain(n, 0).contains("Count them: " + WAYS[n] + "."));
        }
    }

    private static int goals(CallShape.Call call, int n) {
        int sum = CallShape.STAIRS.isGoal(call.id(), n) ? 1 : 0;
        for (CallShape.Call child : call.children()) sum += goals(child, n);
        return sum;
    }

    @Test
    void theNumberOfCallsOnThePage() throws IOException {
        long[] plain = new long[47];
        plain[0] = 1;
        plain[1] = 3;
        for (int n = 2; n <= 45; n++) plain[n] = 1 + plain[n - 1] + plain[n - 2];
        assertEquals(5_942_430_145L, plain[45]);
        assertEquals(91, callsWithMemo(45, 0, new boolean[45]));
        assertTrue(Files.readString(PAGE).contains("almost 6 billion calls"));
    }

    private static int callsWithMemo(int n, int i, boolean[] solved) {
        if (i >= n || solved[i]) return 1;
        int calls = 1 + callsWithMemo(n, i + 1, solved) + callsWithMemo(n, i + 2, solved);
        solved[i] = true;
        return calls;
    }
}
