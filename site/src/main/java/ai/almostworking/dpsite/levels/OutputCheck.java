package ai.almostworking.dpsite.levels;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads what a student's program printed and says what is probably wrong.
 * It knows the usual mistakes, works out what each one would print for the same numbers, and compares.
 */
public final class OutputCheck {
    /**
     * @param step     the lesson step this is about, 0 to 4
     * @param message  what is right or wrong
     * @param why      the likely reason, or an empty string. The page can keep it back as a hint
     * @param column   the first wrong column, or -1
     */
    public record Finding(int step, boolean ok, String message, String why, int column) {
        Finding(int step, boolean ok, String message) {
            this(step, ok, message, "", -1);
        }

        public String full() {
            return why.isEmpty() ? message : message + " " + why;
        }
    }

    private OutputCheck() { }

    public static List<Finding> check(String output) {
        List<Finding> found = new ArrayList<>();
        int[] nums = row(output, "nums");
        if (nums == null || nums.length < 2) {
            found.add(new Finding(0, false, "I can't find the `nums:` row. Paste everything your program prints, with the `nums:`, `len:` and `parent:` rows."));
            return found;
        }
        for (int x : nums) {
            if (x <= 0) {
                found.add(new Finding(0, false, "The `nums:` row has " + x + " in it. This problem uses positive numbers only."));
                return found;
            }
        }
        for (int k = 1; k < nums.length; k++) {
            if (nums[k] <= nums[k - 1]) {
                found.add(new Finding(0, false, nums[k] == nums[k - 1]
                        ? nums[k] + " is there twice. In this problem all numbers are different."
                        : "`nums` isn't sorted: " + nums[k - 1] + " comes before " + nums[k] + ". Sort it before you fill `len`."));
                return found;
            }
        }
        found.add(new Finding(0, true, "`nums` is sorted."));

        LargestDivisibleSubset right = new LargestDivisibleSubset(nums);
        int[] len = row(output, "len");
        if (!checkLen(nums, len, right, found)) return found;
        int[] parent = row(output, "parent");
        if (!checkParent(nums, parent, right, found)) return found;
        checkAnswer(nums, row(output, "answer"), right, found);
        return found;
    }

    private static boolean checkLen(int[] nums, int[] len, LargestDivisibleSubset right, List<Finding> found) {
        int[] expected = right.len();
        if (len == null) {
            found.add(new Finding(1, false, "I can't find the `len:` row."));
        } else if (len.length != nums.length) {
            found.add(new Finding(1, false, "`len` has " + len.length + " values, but `nums` has " + nums.length + "."));
        } else if (Arrays.equals(len, expected)) {
            found.add(new Finding(1, true, "`len` is right."));
            return true;
        } else {
            int k = firstDifference(len, expected);
            String what = "`len[" + k + "]` is " + len[k] + ", but the best chain that ends at " + nums[k] + " has length " + expected[k] + ".";
            String why;
            if (all(len, 0)) {
                what = "`len` is all zeros.";
                why = "Either `f` is still empty, or your best starts at 0. A number alone is already a chain of length 1.";
            } else if (isOneTooSmall(len, expected)) {
                why = "Every value is one too small. Start your best at 1, because a number alone is already a chain of length 1.";
            } else if (all(len, 1)) {
                why = "`len` is all ones, so no number ever follows another. Compare the same value that you store, `len[j] + 1`, and check that you wrote `nums[i] % nums[j]`, not the other way round.";
            } else {
                why = whoMayBeFollowed(nums, k, expected) + " Take the best of those, and add 1.";
            }
            found.add(new Finding(1, false, what, why, k));
        }
        return false;
    }

    private static boolean checkParent(int[] nums, int[] parent, LargestDivisibleSubset right, List<Finding> found) {
        int[] expected = right.parent();
        int[] len = right.len();
        if (parent == null) {
            found.add(new Finding(2, false, "Now add the `parent:` row."));
            return false;
        }
        if (parent.length != nums.length) {
            found.add(new Finding(2, false, "`parent` has " + parent.length + " values, but `nums` has " + nums.length + "."));
            return false;
        }
        int wrong = 0;
        while (wrong < nums.length && isGoodParent(nums, len, wrong, parent[wrong])) wrong++;
        if (wrong == nums.length) {
            found.add(new Finding(2, true, "`parent` is right."));
            return true;
        }
        String what = "`parent[" + wrong + "]` is " + parent[wrong] + ", but " + nums[wrong]
                + (len[wrong] == 1 ? " follows nobody, so it should be -1." : " should follow index " + expected[wrong] + ".");
        String why;
        if (all(parent, 0)) {
            what = "`parent` is still all zeros. Time for step 2.";
            why = "";
        } else if (Arrays.equals(parent, neverMinusOne(expected))) {
            why = "You never set -1. Set `parent[i] = -1` before the loop. Without it, step 4 can run forever.";
        } else if (Arrays.equals(parent, valuesInsteadOfIndexes(nums, expected))) {
            why = "You saved the value `nums[j]`. Save the index `j`.";
        } else if (Arrays.equals(parent, lastDivisor(nums))) {
            why = "You update `parent` for every number that divides, not only for a better one. Check your `{ }`: without them, an `if` controls only one line.";
        } else {
            why = whoMayBeFollowed(nums, wrong, len) + " Follow the one with the largest `len`.";
        }
        found.add(new Finding(2, false, what, why, wrong));
        return false;
    }

    private static void checkAnswer(int[] nums, int[] answer, LargestDivisibleSubset right, List<Finding> found) {
        int size = right.answer().size();
        if (answer == null || answer.length == 0) {
            found.add(new Finding(3, false, "The arrays are ready. Next: find where the longest chain ends, and walk back from there."));
            return;
        }
        String problem = null;
        int[] sorted = answer.clone();
        Arrays.sort(sorted);
        for (int k = 0; k < sorted.length && problem == null; k++) {
            if (Arrays.binarySearch(nums, sorted[k]) < 0) {
                problem = sorted[k] + " is in your answer, but not in `nums`. Did you collect indexes instead of numbers?";
            } else if (k > 0 && sorted[k] == sorted[k - 1]) {
                problem = sorted[k] + " is in your answer twice.";
            } else if (k > 0 && sorted[k] % sorted[k - 1] != 0) {
                problem = sorted[k - 1] + " and " + sorted[k] + " are both in your answer, but they don't divide each other. Follow `parent` to choose the next index.";
            }
        }
        if (problem == null && sorted.length < size) {
            problem = "Your group works, but it has " + sorted.length + " numbers and there is one with " + size
                    + ". Start the walk at the largest `len`, and don't stop before -1.";
        }
        found.add(new Finding(4, problem == null, problem == null ? "The answer is right. You solved it." : problem));
    }

    /** True when k may follow p and that gives the longest chain. There can be more than one good parent. */
    public static boolean isGoodParent(int[] nums, int[] len, int k, int p) {
        if (len[k] == 1) return p == -1;
        return p >= 0 && p < k && nums[k] % nums[p] == 0 && len[p] + 1 == len[k];
    }

    /** "12 may follow 2, 3 and 4." */
    public static String whoMayBeFollowed(int[] nums, int k, int[] len) {
        List<String> who = new ArrayList<>();
        for (int j = 0; j < k; j++) if (nums[k] % nums[j] == 0) who.add(nums[j] + " (len " + len[j] + ")");
        if (who.isEmpty()) return "No number before " + nums[k] + " divides it.";
        String last = who.remove(who.size() - 1);
        return nums[k] + " may follow " + (who.isEmpty() ? "" : String.join(", ", who) + " or ") + last + ".";
    }

    /** Finds the numbers after "name:" in the printed text. Null when there is no such line. */
    static int[] row(String output, String name) {
        int[] result = null;
        for (String raw : output.split("\n")) {
            String line = raw.trim().toLowerCase();
            if (!line.startsWith(name + ":")) continue;
            List<Integer> values = new ArrayList<>();
            for (String part : line.substring(name.length() + 1).split("[^0-9\\-]+")) {
                if (part.matches("-?[0-9]{1,9}")) values.add(Integer.parseInt(part));
            }
            result = new int[values.size()];
            for (int k = 0; k < result.length; k++) result[k] = values.get(k);
        }
        return result;
    }

    private static int[] neverMinusOne(int[] expected) {
        int[] r = expected.clone();
        for (int k = 0; k < r.length; k++) if (r[k] == -1) r[k] = 0;
        return r;
    }

    private static int[] valuesInsteadOfIndexes(int[] nums, int[] expected) {
        int[] r = expected.clone();
        for (int k = 0; k < r.length; k++) if (r[k] != -1) r[k] = nums[r[k]];
        return r;
    }

    private static int[] lastDivisor(int[] nums) {
        int[] r = new int[nums.length];
        for (int i = 0; i < r.length; i++) {
            r[i] = -1;
            for (int j = 0; j < i; j++) if (nums[i] % nums[j] == 0) r[i] = j;
        }
        return r;
    }

    private static boolean all(int[] a, int value) {
        for (int x : a) if (x != value) return false;
        return true;
    }

    private static boolean isOneTooSmall(int[] a, int[] expected) {
        for (int k = 0; k < a.length; k++) if (a[k] != expected[k] - 1) return false;
        return true;
    }

    private static int firstDifference(int[] a, int[] b) {
        int k = 0;
        while (a[k] == b[k]) k++;
        return k;
    }
}
