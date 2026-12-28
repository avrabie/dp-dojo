package ai.almostworking.dpsite.player;

import java.util.HashSet;
import java.util.Set;

/** Reads the numbers a student types. */
public final class Numbers {
    public static final int MAX_COUNT = 10;

    private Numbers() { }

    /** @throws IllegalArgumentException with a message for the student */
    public static int[] parse(String text) {
        String[] parts = text.trim().split("[^0-9.\\-]+");
        int count = 0;
        for (String p : parts) if (!p.isEmpty()) count++;
        if (count < 2) throw new IllegalArgumentException("Type at least 2 numbers, with spaces between them.");
        if (count > MAX_COUNT) throw new IllegalArgumentException("Use at most " + MAX_COUNT + " numbers, so that the picture stays readable.");

        int[] nums = new int[count];
        Set<Integer> seen = new HashSet<>();
        int k = 0;
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!p.matches("[0-9]{1,5}") || Integer.parseInt(p) == 0) {
                throw new IllegalArgumentException("\"" + p + "\" doesn't work here. Use whole numbers from 1 to 99999.");
            }
            int x = Integer.parseInt(p);
            if (!seen.add(x)) throw new IllegalArgumentException(x + " is there twice. In this problem all numbers are different.");
            nums[k++] = x;
        }
        return nums;
    }

    /** Money in houses: 1 to MAX_COUNT whole numbers from 0 to 999. The same amount may come back. */
    public static int[] money(String text) {
        String[] parts = text.trim().split("[^0-9.\\-]+");
        int count = 0;
        for (String p : parts) if (!p.isEmpty()) count++;
        if (count < 1) throw new IllegalArgumentException("Type the money in each house, with spaces between the numbers.");
        if (count > MAX_COUNT) throw new IllegalArgumentException("Use at most " + MAX_COUNT + " houses, so that the picture stays readable.");
        int[] nums = new int[count];
        int k = 0;
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!p.matches("[0-9]{1,3}")) throw new IllegalArgumentException("\"" + p + "\" doesn't work here. Use whole numbers from 0 to 999.");
            nums[k++] = Integer.parseInt(p);
        }
        return nums;
    }
}
