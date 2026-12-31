package ai.almostworking.dpsite.formulas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FormulasTest {
    /** Worked out without DP, by trying every possibility, and how to start the Java code of the page. */
    private static final Map<String, String[]> ANSWERS = Map.ofEntries(
            Map.entry("one-step", new String[] {"22", "f(new int[] {2, 7, 9, 3, 1}, 0)"}),
            Map.entry("climbing-stairs", new String[] {"8", "f(5, 0)"}),
            Map.entry("unique-paths", new String[] {"10", "f(3, 4, 0, 0)"}),
            Map.entry("orderings", new String[] {"7", "f(new int[] {1, 2, 3}, 4)"}),
            Map.entry("house-robber", new String[] {"12", "f(new int[] {2, 7, 9, 3, 1}, 0)"}),
            Map.entry("cheapest-stairs", new String[] {"4", "f(new int[] {1, 9, 2, 3, 1}, 0)"}),
            Map.entry("minimum-path-sum", new String[] {"7", "f(new int[][] {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}, 0, 0)"}),
            Map.entry("maximal-square", new String[] {"3", "java.util.stream.IntStream.range(0, 16).map(c -> f(new char[][] {\"1101\".toCharArray(), \"0111\".toCharArray(), \"1111\".toCharArray(), \"0111\".toCharArray()}, c / 4, c % 4)).max().getAsInt()"}),
            Map.entry("dungeon-game", new String[] {"7", "f(new int[][] {{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}, 0, 0)"}),
            Map.entry("jump", new String[] {"2", "f(new int[] {2, 3, 1, 1, 4}, 0)"}),
            Map.entry("knapsack", new String[] {"35", "f(new int[] {1, 3, 4}, new int[] {15, 20, 30}, 0, 4)"}),
            Map.entry("equal-halves", new String[] {"yes", "f(new int[] {1, 3, 2, 2}, 0, 4) ? \"yes\" : \"no\""}),
            Map.entry("count-subsets", new String[] {"3", "f(new int[] {1, 2, 3, 3}, 0, 3)"}),
            Map.entry("take-again", new String[] {"60", "f(new int[] {1, 3, 4}, new int[] {15, 20, 30}, 0, 4)"}),
            Map.entry("fewest-coins", new String[] {"2", "f(new int[] {1, 3, 4}, 0, 6)"}),
            Map.entry("coin-combinations", new String[] {"4", "f(new int[] {1, 2, 3}, 0, 4)"}),
            Map.entry("maximum-subarray", new String[] {"6", "f(new int[] {2, -5, 4, -1, 3}, 0)"}),
            Map.entry("stocks", new String[] {"4", "f(new int[] {1, 2, 3, 0, 2}, 0, false)"}),
            Map.entry("cooldown", new String[] {"3", "f(new int[] {1, 2, 3, 0, 2}, 0, false)"}),
            Map.entry("k-trades", new String[] {"2", "f(new int[] {1, 2, 3, 0, 2}, 0, 1, false)"}),
            Map.entry("increasing", new String[] {"3", "java.util.stream.IntStream.range(0, 5).map(i -> f(new int[] {3, 1, 4, 2, 5}, i)).max().getAsInt()"}),
            Map.entry("which-are-used", new String[] {"12", "f(new int[][] {{4, 2, 8}, {4, 3, 7}, {3, 1, 6}}, 0)"}),
            Map.entry("common-subsequence", new String[] {"3", "f(\"abcde\", \"bcxd\", 0, 0)"}),
            Map.entry("edit-distance", new String[] {"3", "f(\"horse\", \"ros\", 0, 0)"}),
            Map.entry("common-run", new String[] {"2", "java.util.stream.IntStream.range(0, 20).map(c -> f(\"abcde\", \"bcxd\", c / 4, c % 4)).max().getAsInt()"}),
            Map.entry("distinct", new String[] {"2", "f(\"bbag\", \"bag\", 0, 0)"}),
            Map.entry("palindrome", new String[] {"4", "f(\"bbbab\", 0, 4)"}),
            Map.entry("two-players", new String[] {"1", "f(new int[] {5, 3, 4, 5}, 0, 3)"}),
            Map.entry("cut-in-the-middle", new String[] {"167", "f(new int[] {1, 3, 1, 5, 8, 1}, 0, 5)"}),
            Map.entry("tree", new String[] {"17", "f(tree())"}),
            Map.entry("house-robber-tree", new String[] {"9", "f(tree())"}),
            Map.entry("one-arm", new String[] {"16", "(f(tree()) & 0) + best"}));

    private static final String TREE = """
            static class TreeNode { int val; TreeNode left, right; TreeNode(int v, TreeNode l, TreeNode r) { val = v; left = l; right = r; } }
            static TreeNode tree() {
                return new TreeNode(3, new TreeNode(4, new TreeNode(1, null, null), new TreeNode(3, null, null)), new TreeNode(5, null, new TreeNode(1, null, null)));
            }
            """;

    @Test
    void everyExampleHasTheRightAnswer() {
        assertEquals(ANSWERS.size(), Formulas.all().size());
        for (Formula f : Formulas.all()) {
            Model m = f.model().solve();
            assertEquals(ANSWERS.get(f.id())[0], m.text(m.answer), f.id());
        }
    }

    /** Every square of every small grid, tried from every cell. */
    @Test
    void theSquareIsAsBigAsItCanBe() {
        Random random = new Random(221);
        for (int round = 0; round < 3000; round++) {
            int rows = 1 + random.nextInt(5);
            int columns = 1 + random.nextInt(5);
            String[] grid = new String[rows];
            for (int i = 0; i < rows; i++) {
                StringBuilder row = new StringBuilder();
                for (int j = 0; j < columns; j++) row.append(random.nextInt(4) == 0 ? '0' : '1');
                grid[i] = row.toString();
            }
            Model m = Formulas.square(grid).solve();
            int largest = 0;
            for (int c = 0; c < rows * columns; c++) {
                int side = 0;
                while (isSquare(grid, c / columns, c % columns, side + 1)) side++;
                assertEquals("" + side, m.show(c), Arrays.toString(grid) + " cell " + c);
                largest = Math.max(largest, side);
            }
            assertEquals(largest, m.answer, Arrays.toString(grid));
        }
    }

    private static boolean isSquare(String[] grid, int i, int j, int side) {
        if (i + side > grid.length || j + side > grid[0].length()) return false;
        for (int a = i; a < i + side; a++) if (grid[a].substring(j, j + side).contains("0")) return false;
        return true;
    }

    /** Every walk of every small dungeon, with the health that it needs counted from the start. */
    @Test
    void theDungeonAsksForJustEnoughHealth() {
        Random random = new Random(174);
        for (int round = 0; round < 3000; round++) {
            int[][] rooms = new int[1 + random.nextInt(4)][1 + random.nextInt(4)];
            for (int[] row : rooms) for (int j = 0; j < row.length; j++) row[j] = random.nextInt(21) - 10;
            assertEquals(walk(rooms, 0, 0, 0, 0), Formulas.dungeon(rooms).solve().answer, Arrays.deepToString(rooms));
        }
    }

    @Test
    void cellsShowTheirOwnNumber() {
        Model m = Formulas.get("dungeon-game").model();
        assertEquals(List.of("−2", "−3", "3", "−5", "−10", "1", "10", "30", "−5"), List.of(m.corners));
        assertEquals("row 1, 1, health −10", m.spokenName(4));
        assertEquals("row 1, 1, price 5", Formulas.get("minimum-path-sum").model().spokenName(4));
        assertEquals("row 1, 1", Formulas.get("unique-paths").model().spokenName(5));
        assertThrows(IllegalArgumentException.class, () -> m.corners("health", new int[][] {{1, 2}, {3, 4}}));
    }

    private static int walk(int[][] rooms, int i, int j, int gained, int lowest) {
        if (i == rooms.length || j == rooms[0].length) return Integer.MAX_VALUE;
        int now = gained + rooms[i][j];
        int low = Math.min(lowest, now);
        if (i == rooms.length - 1 && j == rooms[0].length - 1) return 1 - low;
        return Math.min(walk(rooms, i + 1, j, now, low), walk(rooms, i, j + 1, now, low));
    }

    @Test
    void theFirstFormulaGoesToTheStopAndBack() {
        Model m = Formulas.get("one-step").model().solve();
        List<String> seen = new ArrayList<>();
        for (Model.Event e : m.events) seen.add(e.kind() + " " + e.state() + " from " + e.from());
        assertEquals(List.of("CALL 0 from -1", "CALL 1 from 0", "CALL 2 from 1", "CALL 3 from 2", "CALL 4 from 3", "CALL 5 from 4",
                "RETURN 5 from 4", "RETURN 4 from 3", "RETURN 3 from 2", "RETURN 2 from 1", "RETURN 1 from 0", "RETURN 0 from -1"), seen);
        assertEquals("f(4) = 1 + 0 = 1. It goes back to f(3).", m.words[4].done());
        assertEquals("f(0) = 2 + 20 = 22. That is the whole sum.", m.words[0].done());
    }

    /** Whoever asks is open, every call gets its answer, and nothing is read before it is known. */
    @Test
    void everyRecursionIsPlayedInTheOrderOfJava() {
        for (Formula f : Formulas.all()) {
            Model m = f.model().solve();
            List<Integer> open = new ArrayList<>();
            Set<Integer> known = new HashSet<>();
            for (Model.Event e : m.events) {
                if (e.kind() == Model.Kind.RETURN) assertEquals(e.state(), open.remove(open.size() - 1), f.id());
                assertEquals(open.isEmpty() ? -1 : open.get(open.size() - 1), e.from(), f.id());
                if (e.kind() == Model.Kind.CALL) open.add(e.state());
                if (e.kind() == Model.Kind.READ) assertTrue(known.contains(e.state()), f.id());
                if (e.kind() == Model.Kind.RETURN) assertTrue(known.add(e.state()), f.id());
            }
            assertTrue(open.isEmpty(), f.id());
            assertEquals(new HashSet<>(m.order), known, f.id());
        }
    }

    @Test
    void theJavaOnThePageCompilesAndGivesTheSameAnswer(@TempDir Path folder) throws Exception {
        List<String> files = new ArrayList<>();
        for (Formula f : Formulas.all()) {
            String name = "C_" + f.id().replace('-', '_');
            Path file = folder.resolve(name + ".java");
            Files.writeString(file, "public class " + name + " {\n" + TREE + f.code() + "\npublic String run() { return \"\" + (" + ANSWERS.get(f.id())[1] + "); }\n}\n");
            files.add(file.toString());
        }
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, files.toArray(new String[0])));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.toUri().toURL()})) {
            for (Formula f : Formulas.all()) {
                Class<?> c = loader.loadClass("C_" + f.id().replace('-', '_'));
                Method run = c.getMethod("run");
                assertEquals(ANSWERS.get(f.id())[0], run.invoke(c.getConstructor().newInstance()), f.id());
            }
        }
    }

    @Test
    void theMapIsOneTree() {
        Set<String> seen = new HashSet<>();
        for (Formula f : Formulas.all()) {
            assertTrue(f.parent().isEmpty() ? f.id().equals(Formulas.START) : seen.contains(f.parent()), f.id());
            assertTrue(seen.add(f.id()), f.id());
            assertFalse(f.problems().isEmpty(), f.id());
        }
        for (Formulas.Twin t : Formulas.TWINS) {
            assertNotNull(Formulas.get(t.a()), t.a());
            assertNotNull(Formulas.get(t.b()), t.b());
        }
    }

    @Test
    void everyProblemCanBeRead() {
        Set<String> titles = new HashSet<>();
        for (Formula f : Formulas.all()) {
            for (Formula.Problem p : f.problems()) {
                titles.add(p.title());
                Statements.Statement s = Statements.get(p.title());
                assertNotNull(s, p.title());
                assertTrue(s.text().length() <= 230, p.title() + " is too long: " + s.text().length());
                // These examples are the ones that the reader can watch below the map.
                if (!p.note().startsWith("Exactly this formula") || p.title().equals("Subset Sum")) continue;
                assertEquals(ANSWERS.get(f.id())[0], s.answer(), p.title());
            }
        }
        assertEquals(titles.size(), Statements.size(), "A statement has no problem");
    }

    @Test
    void onlyTheChangedPartIsMarked() {
        assertEquals("[f(i,room−weight[i])]", changed("take-again"));
        assertEquals("[f(i+2,free)]", changed("cooldown"));
        assertEquals("[+]", changed("count-subsets"));
        assertEquals("[1, f(i+1,j+1)]", changed("maximal-square"));
        assertEquals("[max(, 1, −\u00a0a[i][j]]", changed("dungeon-game"));
    }

    private static String changed(String id) {
        Formula f = Formulas.get(id);
        List<String> all = new ArrayList<>();
        for (List<Formula.Part> line : Formula.parts(f, Formulas.get(f.parent())))
            for (Formula.Part p : line) if (p.changed()) all.add(p.text());
        return all.toString();
    }
}
