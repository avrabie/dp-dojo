package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** The wrong rows are the ones from the "if you see something else" tables of the lesson. */
class OutputCheckTest {
    private static final String NUMS = "nums:      1   2   3   4   8   9\n";
    private static final String LEN = NUMS + "len:       1   2   2   3   4   3\n";
    private static final String PARENT = LEN + "parent:   -1   0   0   1   3   2\n";

    private static void expect(String output, int step, String part) {
        List<OutputCheck.Finding> all = OutputCheck.check(output);
        OutputCheck.Finding last = all.get(all.size() - 1);
        assertFalse(last.ok(), last.message());
        assertEquals(step, last.step(), last.message());
        assertTrue(last.full().contains(part), last.message());
    }

    @Test
    void rightOutput() {
        assertTrue(OutputCheck.check(PARENT + "answer: [1, 2, 4, 8]").stream().allMatch(OutputCheck.Finding::ok));
        assertTrue(OutputCheck.check(PARENT + "answer: [8, 4, 2, 1]").stream().allMatch(OutputCheck.Finding::ok));
    }

    @Test
    void rightOutputForManyInputs() {
        Random random = new Random(2);
        for (int round = 0; round < 500; round++) {
            LargestDivisibleSubset r = new LargestDivisibleSubset(LargestDivisibleSubsetTest.randomNumbers(random));
            String out = "nums: " + Arrays.toString(r.nums()) + "\nlen: " + Arrays.toString(r.len())
                    + "\nparent: " + Arrays.toString(r.parent()) + "\nanswer: " + r.answer();
            assertTrue(OutputCheck.check(out).stream().allMatch(OutputCheck.Finding::ok), out);
        }
    }

    @Test
    void mistakesInTheInput() {
        expect("hello", 0, "can't find");
        expect("nums: 4 8 1 9 2 3\nlen: 0 0 0 0 0 0", 0, "isn't sorted");
        expect("nums: 0 1 2", 0, "positive");
        expect("nums: 2 2 4", 0, "twice");
    }

    @Test
    void mistakesInLen() {
        expect(NUMS, 1, "can't find");
        expect(NUMS + "len: 0 0 0 0 0 0", 1, "all zeros");
        expect(NUMS + "len: 0 1 1 2 3 2", 1, "one too small");
        expect(NUMS + "len: 1 1 1 1 1 1", 1, "all ones");
        expect(NUMS + "len: 1 2 2", 1, "3 values");
        expect(NUMS + "len: 1 2 2 3 3 3", 1, "len[4]");
    }

    @Test
    void mistakesInParent() {
        expect(LEN + "parent: 0 0 0 0 0 0", 2, "Time for step 2");
        expect(LEN + "parent: 0 0 0 1 3 2", 2, "never set -1");
        expect(LEN + "parent: -1 1 1 2 4 3", 2, "Save the index");
        expect("nums: 1 2 4 5 20\nlen: 1 2 3 2 4\nparent: -1 0 1 0 3", 2, "every number that divides");
        expect(LEN + "parent: -1 0 0 2 3 2", 2, "parent[3]");
    }

    @Test
    void mistakesInTheAnswer() {
        expect(PARENT + "answer: []", 3, "Next");
        expect(PARENT + "answer: [1, 3, 9]", 4, "one with 4");
        expect(PARENT + "answer: [1, 2, 3]", 4, "don't divide");
        expect(PARENT + "answer: [0, 1, 3, 4]", 4, "indexes");
    }
}
