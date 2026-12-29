package ai.almostworking.dpsite.formulas;

import java.util.ArrayList;
import java.util.List;

/**
 * Maximum Subarray, one line of code at a time. f looks for the start of the run, and solve goes on inside it. The other
 * version has only one function: there a skip can hide inside the run, and the answer joins numbers that are not neighbours.
 */
final class MaxSubarrayRun {
    static final String TWO_FUNCTIONS = """
            int f(int[] nums, int i) {
                if (i == nums.length) return Integer.MIN_VALUE;
                int current = solve(nums, i);
                int skip = f(nums, i + 1);
                return Math.max(current, skip);
            }

            int solve(int[] nums, int i) {
                if (i == nums.length - 1) return nums[i];
                return Math.max(nums[i], nums[i] + solve(nums, i + 1));
            }
            """;
    static final String ONE_FUNCTION = """
            int f(int[] nums, int i) {
                if (i == nums.length - 1) return nums[i];
                int skip = f(nums, i + 1);
                int take = Math.max(nums[i], nums[i] + f(nums, i + 1));
                return Math.max(take, skip);
            }
            """;
    /** The answer when there is no run at all. */
    static final int NONE = Integer.MIN_VALUE;

    enum Line { STOP, START, SKIP, BEST, SOLVE_STOP, SOLVE, DONE }

    /** START goes from f(i) to solve(i). SKIP and TAKE go from f(i) to f(i+1), and GO_ON from solve(i) to solve(i+1). */
    enum Way { START, SKIP, TAKE, GO_ON }

    /** A question from place i, or its answer on the way back when value is there. */
    record Arrow(Way way, int i, Integer value) { }

    /** The answers that are known so far. Null means "not known yet". rest is what solve(i+1), or f(i+1) after a take, gave back. */
    record Known(Integer[] start, Integer[] skip, Integer[] f, Integer[] rest, Integer[] solve, boolean[] askedF, boolean[] askedSolve) {
        Known(int n) {
            this(new Integer[n], new Integer[n], new Integer[n], new Integer[n], new Integer[n], new boolean[n], new boolean[n]);
        }

        Known copy() {
            return new Known(start.clone(), skip.clone(), f.clone(), rest.clone(), solve.clone(), askedF.clone(), askedSolve.clone());
        }
    }

    /**
     * @param caller the i of the f that runs or waits
     * @param run    the numbers in the run that this moment is about
     * @param open   true while nobody knows yet where the run stops
     * @param before how many numbers were skipped before the search came here
     * @param wrong  true when the run has a gap
     */
    record Moment(Line line, int i, int caller, Known known, List<Arrow> arrows, boolean[] run, boolean open, int before, boolean wrong, String message) { }

    final int[] nums;
    final int n;
    final boolean two;
    final List<Moment> moments = new ArrayList<>();
    private final Known known;
    private final List<Arrow> waiting = new ArrayList<>();
    /** The numbers behind f(i) and behind solve(i). */
    private final boolean[][] runOfF;
    private final boolean[][] runOfSolve;
    private int caller;

    MaxSubarrayRun(int[] nums, boolean two) {
        this.nums = nums;
        this.two = two;
        n = nums.length;
        known = new Known(n + 1);
        runOfF = new boolean[n + 1][n];
        runOfSolve = new boolean[n][n];
        if (two) f(0);
        else one(0);
        done();
    }

    int answer() {
        return known.f[0];
    }

    boolean goesOn(int i) {
        return known.rest[i] != null && known.rest[i] > 0;
    }

    static boolean skips(Known k, int i) {
        return k.skip[i] != null && k.start[i] != null && k.skip[i] > k.start[i];
    }

    /** True when a number between the first and the last one of this run is not in it. */
    static boolean hasGap(boolean[] run) {
        int changes = 0;
        for (int i = 0; i < run.length; i++) if (run[i] && (i == 0 || !run[i - 1])) changes++;
        return changes > 1;
    }

    // Two functions

    private int f(int i) {
        known.askedF[i] = true;
        caller = i;
        if (i == n) {
            known.f[i] = NONE;
            add(Line.STOP, i, NONE, none(), false, i, "No numbers are left, so there is no run at all. This is the stop of `f`: −∞, smaller than every number, so `max` never chooses it.");
            return NONE;
        }
        String here = text(nums[i]);
        waiting.add(new Arrow(Way.START, i, null));
        if (known.solve[i] == null) {
            known.askedSolve[i] = true;
            add(Line.START, i, null, only(i), true, i, (i == 0 ? "We look for the best run. First idea: it starts right here, on the " + here + ". " : "What if the run starts on the " + here + "? ")
                    + "How good can it get? That is a question for the other function: ask `solve(" + i + ")`, and wait.");
            known.start[i] = solve(i, i);
        } else {
            known.start[i] = known.solve[i];
            add(Line.START, i, known.solve[i], runOfSolve[i], false, i,
                    "What if the run starts on the " + here + "? We found `solve(" + i + ")` a moment ago: " + text(known.solve[i]) + ". So `current` is " + text(known.solve[i]) + ".");
        }
        waiting.remove(waiting.size() - 1);
        waiting.add(new Arrow(Way.SKIP, i, null));
        add(Line.SKIP, i, null, none(), false, i + 1, "In `f(" + i + ")`, `current` is " + text(known.start[i]) + ". Now the next line: what if the run starts later? Skip the " + here
                + " and ask `f(" + (i + 1) + ")`." + (i == 0 ? " Skipping is fine here, because no run has started yet." : ""));
        known.skip[i] = f(i + 1);
        caller = i;
        waiting.remove(waiting.size() - 1);
        boolean later = skips(known, i);
        known.f[i] = later ? known.skip[i] : known.start[i];
        runOfF[i] = later ? runOfF[i + 1] : runOfSolve[i];
        add(Line.BEST, i, known.f[i], runOfF[i], false, i, "Starting on the " + here + " gives " + text(known.start[i]) + ", starting later gives " + text(known.skip[i]) + ". "
                + (known.start[i].equals(known.skip[i]) ? "Both are the same" : later ? "Later wins" : "Starting here wins") + ", so `f(" + i + ")` is " + text(known.f[i]) + "." + back());
        return known.f[i];
    }

    /** from is where the run started. */
    private int solve(int i, int from) {
        known.askedSolve[i] = true;
        String here = text(nums[i]);
        if (i == n - 1) {
            known.solve[i] = nums[i];
            runOfSolve[i][i] = true;
            add(Line.SOLVE_STOP, i, nums[i], runOfSolve[i], false, from, "The " + here + " is the last number, so the run can't go on. This is the stop of `solve`: `solve(" + i + ")` is " + here + "." + back());
            return nums[i];
        }
        waiting.add(new Arrow(Way.GO_ON, i, null));
        if (known.solve[i + 1] == null) {
            add(Line.SOLVE, i, null, between(from, i), true, from, "The run is on the " + here + ". It can stop here, or go on to its neighbour, the " + text(nums[i + 1]) + ". Ask `solve(" + (i + 1) + ")`."
                    + (i == from ? " There is no skip in `solve`, so the run never gets a gap." : ""));
            known.rest[i] = solve(i + 1, from);
        } else {
            known.rest[i] = known.solve[i + 1];
        }
        waiting.remove(waiting.size() - 1);
        boolean on = goesOn(i);
        known.solve[i] = on ? nums[i] + known.rest[i] : nums[i];
        if (on) runOfSolve[i] = runOfSolve[i + 1].clone();
        runOfSolve[i][i] = true;
        add(Line.SOLVE, i, known.solve[i], runOfSolve[i], false, i, "Stopping on the " + here + " gives " + here + ". Going on gives " + sum(nums[i], known.rest[i], " ") + ". "
                + (on ? "Going on wins" : "Stopping wins") + ", so `solve(" + i + ")` is " + text(known.solve[i]) + "." + back());
        return known.solve[i];
    }

    // One function, which gives a wrong answer

    private int one(int i) {
        known.askedF[i] = true;
        caller = i;
        String here = text(nums[i]);
        if (i == n - 1) {
            known.f[i] = nums[i];
            runOfF[i][i] = true;
            add(Line.STOP, i, nums[i], runOfF[i], false, i, "The " + here + " is the last number. This is the stop: `f(" + i + ")` is " + here + ". It goes back to `skip`.");
            return nums[i];
        }
        waiting.add(new Arrow(Way.SKIP, i, null));
        add(Line.SKIP, i, null, none(), false, i + 1, (i == 0 ? "Let's try it with one function: skip a number or take it, like the robber. " : "") + "What if we skip the " + here + "? Ask `f(" + (i + 1) + ")`, and wait.");
        known.skip[i] = one(i + 1);
        caller = i;
        waiting.remove(waiting.size() - 1);

        waiting.add(new Arrow(Way.TAKE, i, null));
        int rest = known.rest[i] = known.f[i + 1];
        boolean on = goesOn(i);
        known.start[i] = on ? nums[i] + rest : nums[i];
        boolean[] taken = on ? runOfF[i + 1].clone() : none();
        taken[i] = true;
        boolean jumps = on && !runOfF[i + 1][i + 1];
        String gap = "";
        if (jumps) {
            int next = i + 1;
            while (!taken[next]) next++;
            gap = next == i + 2 ? " But look: `f(" + (i + 1) + ")` skipped the " + text(nums[i + 1]) + ". So the " + here + " and the " + text(nums[next]) + " are not neighbours!"
                    : " But look: the next number after the " + here + " is now the " + text(nums[next]) + ", and what is between them was skipped.";
        }
        add(Line.START, i, rest, taken, false, i, "Now take the " + here + ". We ask the same question again, and `f(" + (i + 1) + ")` is " + text(rest) + ". "
                + (on ? sum(nums[i], rest, " ") + "." : "That doesn't help, so `take` is only " + here + ".") + gap);
        waiting.remove(waiting.size() - 1);

        boolean later = skips(known, i);
        known.f[i] = later ? known.skip[i] : known.start[i];
        runOfF[i] = later ? runOfF[i + 1] : taken;
        add(Line.BEST, i, known.f[i], runOfF[i], false, i, "Take gives " + text(known.start[i]) + ", skip gives " + text(known.skip[i]) + ". "
                + (known.start[i].equals(known.skip[i]) ? "Both are the same" : later ? "Skipping wins" : "Taking wins") + ", so `f(" + i + ")` is " + text(known.f[i]) + "."
                + (later && i > 0 ? " Remember: the " + here + " is not in it, and the number " + text(known.f[i]) + " doesn't tell you that." : ""));
        return known.f[i];
    }

    private void done() {
        List<Arrow> path = new ArrayList<>();
        int i = 0;
        for (; i < n; i++) {
            if (two && !skips(known, i)) {
                path.add(new Arrow(Way.START, i, null));
                for (; goesOn(i); i++) path.add(new Arrow(Way.GO_ON, i, null));
                break;
            }
            if (i < n - 1 && (skips(known, i) || goesOn(i))) path.add(new Arrow(skips(known, i) ? Way.SKIP : Way.TAKE, i, null));
            else break;
        }
        boolean[] run = runOfF[0];
        StringBuilder sum = new StringBuilder();
        StringBuilder skipped = new StringBuilder();
        int first = -1;
        int last = -1;
        for (int k = 0; k < n; k++) {
            if (!run[k]) continue;
            sum.append(first < 0 ? text(nums[k]) : nums[k] < 0 ? " − " + -nums[k] : " + " + nums[k]);
            if (first < 0) first = k;
            last = k;
        }
        for (int k = first; k < last; k++) if (!run[k]) skipped.append(skipped.length() == 0 ? "" : " and the ").append(text(nums[k]));
        String total = sum + (first == last ? "" : " = " + text(answer()));
        boolean wrong = hasGap(run);
        String message = two ? "Follow the winners. " + (first == 0 ? "" : "`f` skips until the run starts on the " + text(nums[first]) + ". ") + "Then `solve` "
                        + (first == last ? "stops at once: " : "goes on from neighbour to neighbour and stops on the " + text(nums[last]) + ": ") + total + "."
                : wrong ? total + ", but this is not a run: the " + skipped + " were skipped inside it. `f` may skip, so whoever adds `f(i+1)` gets its gaps too. That is why the run needs a function of its own, one that can't skip."
                : total + ". This time there is no gap, but with other numbers there can be one.";
        moments.add(new Moment(Line.DONE, 0, 0, known.copy(), path, run, false, 0, wrong, message));
    }

    private boolean[] none() {
        return new boolean[n];
    }

    private boolean[] only(int i) {
        return between(i, i);
    }

    private boolean[] between(int from, int to) {
        boolean[] run = none();
        for (int k = from; k <= to; k++) run[k] = true;
        return run;
    }

    private String back() {
        if (waiting.isEmpty()) return "";
        Arrow to = waiting.get(waiting.size() - 1);
        return " It goes back to " + (to.way == Way.GO_ON ? "`solve(" : to.way == Way.START ? "`current` in `f(" : "`skip` in `f(") + to.i + ")`.";
    }

    /** With a value, the last open question gets its answer. */
    private void add(Line line, int i, Integer value, boolean[] run, boolean open, int before, String message) {
        List<Arrow> arrows = new ArrayList<>(waiting);
        if (value != null && !arrows.isEmpty()) {
            Arrow last = arrows.remove(arrows.size() - 1);
            arrows.add(new Arrow(last.way, last.i, value));
        }
        moments.add(new Moment(line, i, caller, known.copy(), arrows, run.clone(), open, before, hasGap(run), message));
    }

    static String text(int value) {
        return value == NONE ? "−∞" : ("" + value).replace('-', '−');
    }

    /** 4 + 2 = 6, or 4 − 2 = 2, or 4 + ? while the rest is not known. */
    static String sum(int gain, Integer rest, String space) {
        if (rest == null) return text(gain) + space + "+" + space + "?";
        return text(gain) + space + (rest < 0 ? "−" + space + -rest : "+" + space + rest) + space + "=" + space + text(gain + rest);
    }
}
