package ai.almostworking.dpsite.home;

/**
 * The street on the start page. It is solved from the last house to the first: for every house the answer of the
 * houses after it is already known, so only one choice is left.
 */
public final class Street {
    public final int[] money;
    /** best[i] is the most money from house i on. best[money.length] is 0, because no house is left. */
    private final int[] best;

    public Street(int... money) {
        this.money = money;
        best = new int[money.length + 1];
        for (int i = money.length - 1; i >= 0; i--) best[i] = Math.max(skip(i), rob(i));
    }

    public int best(int i) {
        return i >= money.length ? 0 : best[i];
    }

    public int skip(int i) {
        return best(i + 1);
    }

    public int rob(int i) {
        return money[i] + best(i + 2);
    }

    public boolean robs(int i) {
        return rob(i) > skip(i);
    }

    /** The houses of the best plan, walking from the first house to the last. */
    public boolean[] plan() {
        boolean[] robbed = new boolean[money.length];
        for (int i = 0; i < money.length; i++) {
            if (!robs(i)) continue;
            robbed[i] = true;
            i++;   // the next house has to be skipped
        }
        return robbed;
    }

    public String question(int i) {
        if (i == money.length - 1) return "Start with the smallest street: only the last house, with " + money[i] + ". After it there is nothing left, and nothing is worth 0.";
        return (i == 0 ? "The first house" : "One house more") + ", with " + money[i] + ". Suppose the yellow houses are already solved. Skip this house, or rob it?";
    }

    /** What the page says after a choice. */
    public String answer(int i, boolean rob) {
        boolean right = rob == robs(i);
        if (!right) return "Compare again: skipping gives " + skip(i) + ", robbing gives " + rob(i) + ". Take the larger one.";
        return "Right: " + best(i) + " is the most from this house on.";
    }

    public String end() {
        return "Solved: " + best(0) + ". You never planned the whole street. You made one choice at a time, and trusted the answer for the rest.";
    }
}
