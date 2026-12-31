package ai.almostworking.dpsite.formulas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A formula at work on one small example. It is solved by recursion with a memo, and it remembers for every state
 * which other states the formula asked for. The picture is drawn from that, so it can't differ from the formula.
 */
public final class Model {
    /** Larger than any real answer: "not possible". */
    public static final int NEVER = 1_000_000;

    /** What a formula does for one state. It gets the answers of smaller states from the memo. */
    public interface Step {
        int solve(int state, Memo memo);
    }

    public interface Memo {
        int f(int state);
    }

    /** One state: its name, and where it stands in the picture, in cells. */
    public record Place(String name, double x, double y) { }

    public enum Kind {
        /** A state is asked for the first time. */
        CALL,
        /** A state is asked for again, and its answer is already in the memo. */
        READ,
        /** The answer of a state is known, and goes back to the state that asked. */
        RETURN
    }

    /** One moment of the recursion. from is the state that asked, or -1 when the question came from outside. */
    public record Event(Kind kind, int state, int from) { }

    /** What the reader sees for one state: the open sum while it waits, a sentence when it asks, and one when it is done. */
    public record Words(String open, String asks, String done) { }

    public final List<Place> places = new ArrayList<>();
    /** The names of the columns and rows of a table. They are empty when each state shows its own name. */
    public String[] columns = {};
    public String[] rows = {};
    public String[] columnNotes = {};
    /** What the problem itself writes in each cell, or empty. The picture shows it small, in the corner of the cell. */
    public String[] corners = {};
    /** What the number in the corner is, in one word, for a screen reader. */
    public String cornerName = "";
    /** For a tree: the parent of each state, or -1. */
    public int[] parents = {};
    public final int start;
    private final Step step;
    private boolean yesNo;
    private boolean anywhere;
    private Step finish;
    private Integer[] memo;
    /** The states that each state asked for, in the order of the questions. */
    public int[][] reads;
    /** The states in the order in which their answers were found. */
    public final List<Integer> order = new ArrayList<>();
    /** Everything that happens, in the order in which Java does it. */
    public final List<Event> events = new ArrayList<>();
    /** One for each state, or empty when the picture has to be enough. */
    public Words[] words = {};
    private final List<Integer> open = new ArrayList<>();
    public int answer;

    private Model(int start, Step step) {
        this.start = start;
        this.step = step;
    }

    public static Model row(int start, String[] names, Step step) {
        Model m = new Model(start, step);
        m.columns = names;
        for (int k = 0; k < names.length; k++) m.places.add(new Place(names[k], k, 0));
        return m;
    }

    /** A table. The state in row i and column j has the number i * columns.length + j. */
    public static Model table(int start, String[] rows, String[] columns, Step step) {
        Model m = new Model(start, step);
        m.rows = rows;
        m.columns = columns;
        for (int i = 0; i < rows.length; i++)
            for (int j = 0; j < columns.length; j++) m.places.add(new Place(rows[i] + ", " + columns[j], j, i));
        return m;
    }

    /** States with a place of their own. */
    public static Model placed(int start, List<Place> places, Step step) {
        Model m = new Model(start, step);
        m.places.addAll(places);
        return m;
    }

    public Model notes(String... notes) {
        columnNotes = notes;
        return this;
    }

    /**
     * The number that each cell of a table has in the problem, such as its price. It stands small in the corner, next to the answer.
     *
     * @param name what the number is, in one word
     */
    public Model corners(String name, int[][] numbers) {
        String[] all = Arrays.stream(numbers).flatMapToInt(Arrays::stream).mapToObj(Model::minus).toArray(String[]::new);
        if (all.length != places.size()) throw new IllegalArgumentException(all.length + " numbers for " + places.size() + " cells");
        cornerName = name;
        corners = all;
        return this;
    }

    /** The name of a state for a screen reader, with the number in its corner. */
    public String spokenName(int state) {
        String name = places.get(state).name();
        return corners.length == 0 ? name : name + ", " + cornerName + " " + corners[state];
    }

    public Model tree(int... parents) {
        this.parents = parents;
        return this;
    }

    public Model words(Words... words) {
        this.words = words;
        return this;
    }

    public Model yesNo() {
        yesNo = true;
        return this;
    }

    /** The answer is the best over all states, not the answer of the first one. */
    public Model anywhere() {
        anywhere = true;
        return this;
    }

    /** The answer is the best over all states of something that is worked out next to f. */
    public Model anywhere(Step finish) {
        this.finish = finish;
        return anywhere();
    }

    public Model solve() {
        if (reads != null) return this;
        memo = new Integer[places.size()];
        reads = new int[places.size()][0];
        if (anywhere) {
            for (int s = 0; s < memo.length; s++) ask(s);
            for (int s = 0; s < memo.length; s++) answer = Math.max(answer, finish == null ? memo[s] : finish.solve(s, this::ask));
        } else {
            answer = ask(start);
        }
        return this;
    }

    private int ask(int state) {
        int from = open.isEmpty() ? -1 : open.get(open.size() - 1);
        if (memo[state] != null) {
            if (from >= 0) events.add(new Event(Kind.READ, state, from));
            return memo[state];
        }
        events.add(new Event(Kind.CALL, state, from));
        open.add(state);
        List<Integer> asked = new ArrayList<>();
        int value = step.solve(state, s -> {
            asked.add(s);
            return ask(s);
        });
        reads[state] = asked.stream().mapToInt(s -> s).toArray();
        order.add(state);
        open.remove(open.size() - 1);
        events.add(new Event(Kind.RETURN, state, from));
        return memo[state] = value;
    }

    public boolean isSolved(int state) {
        return memo[state] != null;
    }

    /** The state that the reader should look at first. */
    public int first() {
        if (!anywhere) return start;
        for (int s = 0; s < memo.length; s++) if (finish == null && memo[s] == answer) return s;
        return start;
    }

    public String show(int state) {
        return memo[state] == null ? "" : text(memo[state]);
    }

    public String text(int value) {
        if (yesNo) return value == 1 ? "yes" : "no";
        return value >= NEVER ? "∞" : minus(value);
    }

    private static String minus(int value) {
        return ("" + value).replace('-', '−');
    }

    public boolean isAnywhere() {
        return anywhere;
    }

    /** How many calls plain recursion makes, without a memo. */
    public long plainCalls() {
        long[] calls = new long[memo.length];
        for (int s : order) {
            calls[s] = 1;
            for (int r : reads[s]) calls[s] += calls[r];
        }
        return anywhere ? Arrays.stream(calls).sum() : calls[start];
    }
}
