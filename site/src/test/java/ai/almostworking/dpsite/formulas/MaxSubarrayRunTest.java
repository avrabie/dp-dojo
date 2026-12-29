package ai.almostworking.dpsite.formulas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class MaxSubarrayRunTest {
    /** Every run, without DP. */
    private static int best(int[] a, int from) {
        int best = Integer.MIN_VALUE;
        for (int i = from; i < a.length; i++) best = Math.max(best, startsAt(a, i));
        return best;
    }

    private static int startsAt(int[] a, int i) {
        int best = Integer.MIN_VALUE;
        for (int j = i, sum = 0; j < a.length; j++) best = Math.max(best, sum += a[j]);
        return best;
    }

    /** The code with one function, as it is on the page. */
    private static int one(int[] a, int i) {
        if (i == a.length - 1) return a[i];
        int skip = one(a, i + 1);
        int take = Math.max(a[i], a[i] + one(a, i + 1));
        return Math.max(take, skip);
    }

    private static MaxSubarrayRun.Moment last(MaxSubarrayRun run) {
        return run.moments.get(run.moments.size() - 1);
    }

    private static int sum(int[] a, boolean[] in) {
        int sum = 0;
        for (int i = 0; i < a.length; i++) if (in[i]) sum += a[i];
        return sum;
    }

    @Test
    void twoFunctionsFindTheBestRun() {
        Random random = new Random(1);
        for (int round = 0; round < 500; round++) {
            int[] a = random.ints(1 + random.nextInt(8), -9, 10).toArray();
            MaxSubarrayRun run = new MaxSubarrayRun(a, true);
            for (int i = 0; i < a.length; i++) {
                assertEquals(best(a, i), last(run).known().f()[i]);
                assertEquals(startsAt(a, i), last(run).known().solve()[i]);
            }
            assertEquals(run.answer(), sum(a, last(run).run()));
            for (MaxSubarrayRun.Moment m : run.moments) assertFalse(m.wrong());
        }
    }

    @Test
    void oneFunctionPlaysTheMistake() {
        Random random = new Random(2);
        for (int round = 0; round < 500; round++) {
            int[] a = random.ints(1 + random.nextInt(8), -9, 10).toArray();
            MaxSubarrayRun run = new MaxSubarrayRun(a, false);
            for (int i = 0; i < a.length; i++) assertEquals(one(a, i), last(run).known().f()[i]);
            assertEquals(run.answer(), sum(a, last(run).run()));
            // Without a gap the answer is a real run, so it can't be too large
            if (!last(run).wrong()) assertEquals(best(a, 0), run.answer());
        }
    }

    @Test
    void theLessonExample() {
        MaxSubarrayRun two = new MaxSubarrayRun(Formulas.GAINS, true);
        List<String> seen = two.moments.stream().map(m -> m.i() + " " + m.line()).toList();
        assertEquals(List.of("0 START", "0 SOLVE", "1 SOLVE", "2 SOLVE", "3 SOLVE", "4 SOLVE_STOP", "3 SOLVE", "2 SOLVE", "1 SOLVE", "0 SOLVE", "0 SKIP", "1 START", "1 SKIP"), seen.subList(0, 13));
        assertEquals("0 DONE", seen.get(seen.size() - 1));
        assertEquals(6, two.answer());
        assertTrue(last(two).message().endsWith("4 − 1 + 3 = 6."), last(two).message());
        MaxSubarrayRun one = new MaxSubarrayRun(Formulas.GAINS, false);
        assertEquals(9, one.answer());
        assertTrue(last(one).wrong());
        assertTrue(last(one).message().startsWith("2 + 4 + 3 = 9, but this is not a run: the −5 and the −1 were skipped"), last(one).message());
    }
}
