package ai.almostworking.dpsite.home;

/**
 * The street on the start page, in the order of the recursion. We walk from the first house to the end and ask for both
 * choices at every house. After the last house nothing is left, and then the answers go back to the first house.
 */
public final class Street {
    enum Phase { ASK, STOP, ANSWER, DONE }

    /** One moment: what happens, and at which house. The house is money.length at the stop. */
    record Step(Phase phase, int house) { }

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

    /** All houses on the way out, the stop, all houses on the way back, and the end. */
    int steps() {
        return 2 * money.length + 2;
    }

    Step step(int k) {
        int n = money.length;
        if (k < n) return new Step(Phase.ASK, k);
        if (k == n) return new Step(Phase.STOP, n);
        if (k <= 2 * n) return new Step(Phase.ANSWER, 2 * n - k);
        return new Step(Phase.DONE, 0);
    }

    String says(Step step) {
        int i = step.house();
        return switch (step.phase()) {
            case ASK -> asks(i);
            case STOP -> "No house is left, so there is nothing to rob: 0. This is where we stop. Now the answers go back, one house at a time.";
            case ANSWER -> "Back at the " + money[i] + ". Skip it: " + skip(i) + ". Rob it: " + money[i] + " + " + best(i + 2) + " = " + rob(i) + ". "
                    + (skip(i) == rob(i) ? "Both give the same" : "Keep the larger one") + ": " + best(i) + " is the most "
                    + (i == 0 ? "for the whole street." : "from this house on.");
            case DONE -> "Solved: " + sum() + ". You never planned the whole street. At each house you tried both choices, and trusted the answers for the rest.";
        };
    }

    private String asks(int i) {
        int n = money.length;
        if (i == n - 1) return "The last house. Try both again: skip the " + money[i] + ", or rob it. After it, no house is left.";
        if (i > 0) return "Now the street starts at the " + money[i] + ". It is the same question, only smaller. Try both again, and let them wait.";
        return "Start at the first house, and try both. Skip the " + money[0] + ": the street from the " + money[1] + " on is left. Rob the " + money[0]
                + ": its neighbour is off limits, so " + (n > 2 ? "the street from the " + money[2] + " on is left" : "no house is left")
                + ". We don't know these answers yet, so both wait.";
    }

    private String sum() {
        StringBuilder s = new StringBuilder();
        boolean[] plan = plan();
        for (int i = 0; i < plan.length; i++) if (plan[i]) s.append(s.isEmpty() ? "" : " + ").append(money[i]);
        return s.append(" = ").append(best(0)).toString();
    }
}
