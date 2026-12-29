package ai.almostworking.dpsite.formulas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ChoiceRunTest {
    /** The code on the page. */
    private static int f(int[] a, int i) {
        if (i >= a.length) return 0;
        return Math.max(f(a, i + 1), a[i] + f(a, i + 2));
    }

    @Test
    void givesTheAnswersOfTheCode() {
        Random random = new Random(1);
        for (int round = 0; round < 200; round++) {
            int[] a = random.ints(1 + random.nextInt(8), 0, 20).toArray();
            ChoiceRun run = new ChoiceRun(a);
            ChoiceRun.Moment last = run.moments.get(run.moments.size() - 1);
            for (int i = 0; i < a.length; i++) {
                assertEquals(f(a, i + 1), last.skip()[i]);
                assertEquals(a[i] + f(a, i + 2), last.take()[i]);
                assertEquals(f(a, i), last.answer()[i]);
            }
            assertEquals(run.answer(), run.taken().stream().mapToInt(i -> a[i]).sum());
        }
    }

    @Test
    void goesOutThroughSkipAndComesBackLineByLine() {
        ChoiceRun run = new ChoiceRun(Formulas.HOUSES);
        List<String> seen = run.moments.stream().map(m -> m.call() + " " + m.line()).toList();
        assertEquals(List.of("0 SKIP", "1 SKIP", "2 SKIP", "3 SKIP", "4 SKIP", "5 STOP", "4 TAKE", "6 STOP", "4 MAX", "3 TAKE", "3 TAKE", "3 MAX"), seen.subList(0, 12));
        assertEquals("0 DONE", seen.get(seen.size() - 1));
        assertEquals(List.of(0, 2, 4), run.taken());
        assertTrue(run.moments.get(seen.size() - 1).message().endsWith("2 + 9 + 1 = 12."));
    }
}
