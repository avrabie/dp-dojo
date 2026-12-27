package ai.almostworking.dpsite.home;

/** Counts the calls of the House Robber recursion for a number of houses, with and without a memo. */
public final class Calls {
    private Calls() { }

    /** Every call asks for two smaller answers, until no house is left. */
    public static long plain(int houses) {
        long before = 1;
        long now = 1;
        for (int k = 1; k <= houses; k++) {
            long next = 1 + now + before;
            before = now;
            now = next;
        }
        return now;
    }

    /** Only the first call for a house asks further. */
    public static long withMemo(int houses) {
        return 1 + 2L * houses;
    }
}
