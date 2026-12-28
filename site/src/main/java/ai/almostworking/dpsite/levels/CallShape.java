package ai.almostworking.dpsite.levels;

import java.util.ArrayList;
import java.util.List;

/**
 * Which calls a recursion makes, so that the page can draw every one of them, with the memo off and on.
 * A call is a number, for example i in f(i). Size is how large the input is.
 */
public interface CallShape {
    /** What happens to a call when there is a memo. */
    enum Kind { WORK, FROM_MEMO, BASE, NEVER }

    /** One call, and the calls it makes in the order the code makes them. */
    record Call(int id, int depth, Kind withMemo, List<Call> children) { }

    int smallest();

    int largest();

    int start();

    /** "5 houses" */
    String sizeName(int size);

    int root(int size);

    int[] children(int call, int size);

    /** True when the call answers at once, with or without a memo. */
    boolean isBase(int call, int size);

    /** True for a base call that counts as one way to reach the goal. */
    default boolean isGoal(int call, int size) { return false; }

    String label(int call);

    String plain(int size, int calls);

    String memo(int size, int calls, int work, int fromMemo, int base);

    /** Every call for this size. With the memo, a repeated call is answered at once, and the calls under it never happen. */
    static Call tree(CallShape shape, int size) {
        return build(shape, size, shape.root(size), 0, false, new ArrayList<>());
    }

    private static Call build(CallShape shape, int size, int id, int depth, boolean skipped, List<Integer> solved) {
        Kind kind = skipped ? Kind.NEVER : shape.isBase(id, size) ? Kind.BASE : solved.contains(id) ? Kind.FROM_MEMO : Kind.WORK;
        List<Call> children = new ArrayList<>();
        for (int child : shape.children(id, size)) children.add(build(shape, size, child, depth + 1, kind != Kind.WORK, solved));
        if (kind == Kind.WORK) solved.add(id);
        return new Call(id, depth, kind, children);
    }

    /** Largest Divisible Subset on 1, 2, 4, 8, ...: endingAt(i) asks every j before i. */
    CallShape DIVISORS = new CallShape() {
        @Override public int smallest() { return 3; }
        @Override public int largest() { return 6; }
        @Override public int start() { return 5; }
        @Override public String sizeName(int size) { return size + " numbers"; }
        @Override public int root(int size) { return size - 1; }
        @Override public int[] children(int call, int size) {
            int[] c = new int[call];
            for (int j = 0; j < call; j++) c[j] = j;
            return c;
        }
        @Override public boolean isBase(int call, int size) { return false; }
        @Override public String label(int call) { return "" + (1 << call); }
        @Override public String plain(int size, int calls) {
            return "To answer for " + (1 << (size - 1)) + ", plain recursion makes " + calls
                    + " calls. One more number doubles that. Look how often the same number comes back.";
        }
        @Override public String memo(int size, int calls, int work, int fromMemo, int base) {
            return "With the memo, " + (1 << (size - 1)) + " needs " + calls + " calls. Only " + work
                    + " do real work, one per number. The " + fromMemo + " with a dashed circle read the memo, and the faded ones never happen.";
        }
    };

    /** House Robber: f(i) asks f(i + 2) for rob, then f(i + 1) for skip. Past the last house it returns 0. */
    CallShape HOUSES = new CallShape() {
        @Override public int smallest() { return 3; }
        @Override public int largest() { return 6; }
        @Override public int start() { return 5; }
        @Override public String sizeName(int size) { return size + " houses"; }
        @Override public int root(int size) { return 0; }
        @Override public int[] children(int call, int size) { return call >= size ? new int[0] : new int[] {call + 2, call + 1}; }
        @Override public boolean isBase(int call, int size) { return call >= size; }
        @Override public String label(int call) { return "" + call; }
        @Override public String plain(int size, int calls) {
            return "For " + size + " houses, plain recursion makes " + calls + " calls. Each house more makes it about 1.6 times as many. "
                    + "Look how often `f(2)` and `f(3)` come back.";
        }
        @Override public String memo(int size, int calls, int work, int fromMemo, int base) {
            return "With the memo, " + size + " houses need " + calls + " calls. Only " + work + " do real work, one per house. "
                    + "The " + fromMemo + " with a dashed circle read the memo, the " + base
                    + " grey ones are past the last house and return 0, and the faded ones never happen.";
        }
    };

    /** Climbing Stairs: f(i) asks f(i + 1) and f(i + 2). At the top it returns 1, and past the top 0. */
    CallShape STAIRS = new CallShape() {
        @Override public int smallest() { return 2; }
        @Override public int largest() { return 5; }
        @Override public int start() { return 4; }
        @Override public String sizeName(int size) { return size + " steps"; }
        @Override public int root(int size) { return 0; }
        @Override public int[] children(int call, int size) { return call >= size ? new int[0] : new int[] {call + 1, call + 2}; }
        @Override public boolean isBase(int call, int size) { return call >= size; }
        @Override public boolean isGoal(int call, int size) { return call == size; }
        @Override public String label(int call) { return "" + call; }
        @Override public String plain(int size, int calls) {
            return "Every green circle is one way to land exactly on " + size + ". Count them: " + ways(size) + ". "
                    + "Plain recursion makes " + calls + " calls to find them.";
        }
        @Override public String memo(int size, int calls, int work, int fromMemo, int base) {
            return "Still " + ways(size) + " ways, now with " + calls + " calls. "
                    + (fromMemo == 0 ? "Nothing repeats yet, so the memo doesn't help. Try more steps."
                    : (fromMemo == 1 ? "The dashed circle reads" : "The " + fromMemo + " dashed circles read") + " the memo, and the faded calls never happen.");
        }
        private int ways(int size) {
            int now = 1;
            int before = 0;
            for (int i = 0; i < size; i++) {
                int next = now + before;
                before = now;
                now = next;
            }
            return now;
        }
    };
}
