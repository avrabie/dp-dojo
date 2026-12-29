package ai.almostworking.dpsite.formulas;

import java.util.ArrayList;
import java.util.List;

/**
 * House Robber, one line of code at a time: which call runs, which line it is on, and what skip and take hold.
 * An answer that was found before is looked up. The message says so, because the code on the page has no memo.
 */
public final class ChoiceRun {
    public enum Line { STOP, SKIP, TAKE, MAX, DONE }

    /** A question that is still open, or an answer on its way back when value is there. It belongs to skip or to take. */
    public record Arrow(int asker, int asked, boolean take, Integer value) { }

    /** One moment. The arrays have one place for each call, and null means "not known yet". */
    public record Moment(int call, Line line, Integer[] skip, Integer[] take, Integer[] answer, boolean[] called,
                         List<Arrow> arrows, String message) { }

    public final int[] a;
    public final List<Moment> moments = new ArrayList<>();
    private final Integer[] skip;
    private final Integer[] take;
    private final Integer[] answer;
    private final boolean[] called;
    /** The calls that wait for their skip line. */
    private final List<Arrow> waiting = new ArrayList<>();

    public ChoiceRun(int... a) {
        this.a = a;
        // Taking the last house asks for one place more than skipping it
        int calls = a.length + 2;
        skip = new Integer[calls];
        take = new Integer[calls];
        answer = new Integer[calls];
        called = new boolean[calls];
        f(0);
        follow();
    }

    public int answer() {
        return answer[0];
    }

    /** The houses that the winning choices take. */
    public List<Integer> taken() {
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < a.length; i += takes(i) ? 2 : 1) if (takes(i)) all.add(i);
        return all;
    }

    private boolean takes(int i) {
        return take[i] > skip[i];
    }

    private int f(int i) {
        called[i] = true;
        if (i >= a.length) {
            answer[i] = 0;
            return 0;
        }
        Arrow asksSkip = new Arrow(i, i + 1, false, null);
        waiting.add(asksSkip);
        add(i, Line.SKIP, null, (i == 0 ? "Start with house 0. " : "") + "What if we skip the " + a[i] + "? Then the best is whatever `" + name(i + 1)
                + "` says, so this call has to wait.");
        int skipped = f(i + 1);
        waiting.remove(asksSkip);
        Arrow back = new Arrow(i, i + 1, false, skipped);
        if (i + 1 >= a.length) add(i + 1, Line.STOP, back, "No houses are left. This is the stop: `" + name(i + 1) + "` is 0, and the 0 goes back to skip.");
        skip[i] = skipped;

        add(i, Line.TAKE, new Arrow(i, i + 2, true, null), "Back in `" + name(i) + "`, skip is " + skipped + ". Now the next line: what if we take the " + a[i]
                + "? Then " + (i + 1 < a.length ? "the neighbour is off limits, so we jump over it" : "we jump two places as well") + " and ask `" + name(i + 2) + "`.");
        boolean known = answer[i + 2] != null;
        int rest = known ? answer[i + 2] : f(i + 2);
        add(i + 2 >= a.length && !known ? i + 2 : i, i + 2 >= a.length && !known ? Line.STOP : Line.TAKE, new Arrow(i, i + 2, true, rest),
                known ? "We found `" + name(i + 2) + "` a moment ago: " + rest + ". It goes back to take, where the " + a[i] + " is waiting."
                        : "Past the end again, so 0 goes back to take, where the " + a[i] + " is waiting.");
        take[i] = a[i] + rest;
        answer[i] = Math.max(skip[i], take[i]);
        String wins = take[i].equals(skip[i]) ? "Both are the same" : takes(i) ? "Taking wins" : "Skipping wins";
        add(i, Line.MAX, i == 0 ? null : new Arrow(i - 1, i, false, answer[i]), "Skip gives " + skip[i] + ", take gives " + a[i] + " + " + rest + " = " + take[i] + ". " + wins + ", so `"
                + name(i) + "` is " + answer[i] + (i == 0 ? "." : ". It goes back to the skip line of `" + name(i - 1) + "`."));
        return answer[i];
    }

    private void follow() {
        List<Integer> houses = taken();
        List<Arrow> path = new ArrayList<>();
        StringBuilder sum = new StringBuilder();
        for (int k = 0; k < houses.size(); k++) sum.append(k == 0 ? "" : " + ").append(a[houses.get(k)]);
        for (int i = 0; i < a.length; i += takes(i) ? 2 : 1) {
            int next = takes(i) ? i + 2 : i + 1;
            if (next < a.length) path.add(new Arrow(i, next, takes(i), null));
        }
        moments.add(new Moment(0, Line.DONE, skip.clone(), take.clone(), answer.clone(), called.clone(), path,
                "Follow the winners from house 0 and you see the robbery: " + sum + " = " + answer[0] + "."));
    }

    private void add(int call, Line line, Arrow extra, String message) {
        List<Arrow> arrows = new ArrayList<>(waiting);
        if (extra != null) {
            arrows.removeIf(w -> w.asker() == extra.asker() && w.take() == extra.take());
            arrows.add(extra);
        }
        moments.add(new Moment(call, line, skip.clone(), take.clone(), answer.clone(), called.clone(), arrows, message));
    }

    public static String name(int i) {
        return "f(a, " + i + ")";
    }
}
