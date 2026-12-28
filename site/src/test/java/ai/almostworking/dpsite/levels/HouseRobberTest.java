package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.home.Calls;
import ai.almostworking.dpsite.player.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class HouseRobberTest {
    @Test
    void theLessonExample() {
        HouseRobber r = new HouseRobber(new int[] {2, 7, 9, 3, 1});
        assertEquals(12, r.answer());
        assertArrayEquals(new int[] {12, 10, 10, 3, 1}, r.dp());
        assertEquals(4, HouseRobber.best(new int[] {2, 1, 1, 2}));
        assertEquals(5, HouseRobber.best(new int[] {5}));
        assertEquals(0, HouseRobber.best(new int[] {0, 0, 0}));
    }

    @Test
    void theMemoFillsFromRightToLeft() {
        List<Integer> stored = new ArrayList<>();
        int reads = 0;
        for (Frame f : new HouseRobber(new int[] {2, 7, 9, 3, 1}).frames()) {
            if (f.scene().stored >= 0) stored.add(f.scene().stored);
            if (f.scene().read >= 0) reads++;
        }
        assertEquals(List.of(4, 3, 2, 1, 0), stored);
        assertEquals(3, reads);
    }

    @Test
    void everyFrameShowsWhatIsKnown() {
        for (Frame f : new HouseRobber(new int[] {2, 7, 9, 3, 1}).frames()) {
            Scene s = f.scene();
            for (int c = 0; c < s.nums.length; c++) assertEquals(s.rows[0][c] != -1, s.done[c], f.message());
            assertTrue(!f.line().isEmpty() && !f.message().isEmpty());
        }
    }

    @Test
    void sameAsTryingEveryChoice() {
        Random random = new Random(7);
        for (int round = 0; round < 300; round++) {
            int[] nums = new int[random.nextInt(9) + 1];
            for (int k = 0; k < nums.length; k++) nums[k] = random.nextInt(12);
            HouseRobber r = new HouseRobber(nums);
            assertEquals(everyChoice(nums, 0), r.answer());
            int sum = 0;
            boolean[] robbed = HrCode.robbed(r.dp(), nums);
            for (int k = 0; k < nums.length; k++) {
                if (robbed[k]) sum += nums[k];
                if (k > 0) assertTrue(!(robbed[k] && robbed[k - 1]));
            }
            assertEquals(r.answer(), sum);
        }
    }

    private static int everyChoice(int[] nums, int i) {
        if (i >= nums.length) return 0;
        return Math.max(nums[i] + everyChoice(nums, i + 2), everyChoice(nums, i + 1));
    }

    @Test
    void theTreeOfCallsMatchesTheStartPage() {
        for (int n = 1; n <= 10; n++) {
            CallShape.Call root = CallShape.tree(CallShape.HOUSES, n);
            assertEquals(Calls.plain(n), count(root, false), n + " houses");
            assertEquals(Calls.withMemo(n), count(root, true), n + " houses with the memo");
        }
        // Largest Divisible Subset keeps its tree: 2^(n-1) calls, and n do work with the memo.
        CallShape.Call lds = CallShape.tree(CallShape.DIVISORS, 5);
        assertEquals(16, count(lds, false));
        assertEquals(1 + 4 + 3 + 2 + 1, count(lds, true));
    }

    private static long count(CallShape.Call call, boolean memo) {
        if (memo && call.withMemo() == CallShape.Kind.NEVER) return 0;
        long sum = 1;
        for (CallShape.Call child : call.children()) sum += count(child, memo);
        return sum;
    }
}
