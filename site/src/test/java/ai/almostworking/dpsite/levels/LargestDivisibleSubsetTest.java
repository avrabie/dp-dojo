package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.player.Frame;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class LargestDivisibleSubsetTest {

    @Test
    void lessonExample() {
        LargestDivisibleSubset r = new LargestDivisibleSubset(new int[] {4, 8, 1, 9, 2, 3});
        assertArrayEquals(new int[] {1, 2, 3, 4, 8, 9}, r.nums());
        assertArrayEquals(new int[] {1, 2, 2, 3, 4, 3}, r.len());
        assertArrayEquals(new int[] {-1, 0, 0, 1, 3, 2}, r.parent());
        assertEquals(List.of(1, 2, 4, 8), r.answer());
    }

    @Test
    void agreesWithTryingEveryGroup() {
        Random random = new Random(1);
        for (int round = 0; round < 2000; round++) {
            int[] nums = randomNumbers(random);
            LargestDivisibleSubset r = new LargestDivisibleSubset(nums);
            List<Integer> a = r.answer();
            for (int k = 1; k < a.size(); k++) assertEquals(0, a.get(k) % a.get(k - 1));
            assertEquals(bruteForce(nums), a.size());
            assertEquals(a.size(), memo(r.nums()));
        }
    }

    @Test
    void theLastFrameShowsTheAnswer() {
        LargestDivisibleSubset r = new LargestDivisibleSubset(new int[] {2, 3, 4, 8, 9, 12, 27, 81});
        Frame last = r.frames().get(r.frames().size() - 1);
        assertTrue(last.message().contains("[3, 9, 27, 81]"));
        assertArrayEquals(new boolean[] {false, true, false, false, true, false, true, true}, last.scene().chain);
    }

    static int[] randomNumbers(Random random) {
        TreeSet<Integer> set = new TreeSet<>();
        int n = 2 + random.nextInt(9);
        while (set.size() < n) set.add(1 + random.nextInt(60));
        return set.stream().mapToInt(x -> x).toArray();
    }

    private static int bruteForce(int[] nums) {
        int best = 0;
        for (int mask = 0; mask < 1 << nums.length; mask++) {
            boolean ok = true;
            for (int a = 0; a < nums.length; a++)
                for (int b = a + 1; b < nums.length; b++)
                    if ((mask >> a & 1) == 1 && (mask >> b & 1) == 1 && nums[b] % nums[a] != 0) ok = false;
            if (ok) best = Math.max(best, Integer.bitCount(mask));
        }
        return best;
    }

    /** The memo version shown on the page. */
    private static int memo(int[] nums) {
        Integer[] memo = new Integer[nums.length];
        int best = 0;
        for (int i = 0; i < nums.length; i++) best = Math.max(best, endingAt(nums, i, memo));
        return best;
    }

    private static int endingAt(int[] nums, int i, Integer[] memo) {
        if (memo[i] != null) return memo[i];
        int best = 1;
        for (int j = 0; j < i; j++)
            if (nums[i] % nums[j] == 0)
                best = Math.max(best, endingAt(nums, j, memo) + 1);
        return memo[i] = best;
    }
}
