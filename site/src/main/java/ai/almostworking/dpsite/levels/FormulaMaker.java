package ai.almostworking.dpsite.levels;

import java.util.ArrayList;
import java.util.List;

/**
 * The part of a lesson where the student makes the formula: first the possibilities, by clicking places on a board,
 * then how their answers come together, and last the stops. After that the formula fills the board, also when a stop is
 * wrong, so the student sees what it does. A Recipe holds one, and RecipeTest checks that it fits the lesson.
 */
public final class FormulaMaker {
    public enum Stage { MOVES, JOIN, STOPS, DONE }

    /** What the page says about the last click. */
    public record Reply(boolean good, String text) { }

    /** A place that f may ask next. The mark stands on it when it is found, known is its answer. */
    public record Possibility(int row, int column, String mark, int known, String term, String reply) { }

    /** A way to put the answers together. The pattern has a # for every term, and is null when the way is wrong. */
    public record Join(String label, String pattern, String reply) { }

    public record Stop(String label, String name, int answer, int... choices) { }

    public interface Place { String text(int row, int column); }
    public interface Fill { int[][] values(int[] stops); }
    public interface WrongStops { String reply(int[] stops, int[][] values); }

    public final int rows;
    public final int columns;
    public int row;
    public int column;
    public String here;
    private Integer first;
    private String state;
    private String question;
    private String allFound;
    private String suppose;
    private String asks;
    private String doneReply;
    private String done;
    private Place board = (r, c) -> "";
    private Place wrongPlace;
    private Fill fill;
    private WrongStops wrongStops;
    final List<Possibility> possibilities = new ArrayList<>();
    public final List<Join> joins = new ArrayList<>();
    public final List<Stop> stops = new ArrayList<>();

    private final List<Possibility> found = new ArrayList<>();
    private Join join;
    private Integer[] chosen;

    public FormulaMaker(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
    }

    // ---- The lesson

    /** What stands on the board from the start, such as the prices, or ★ for the goal. */
    public FormulaMaker board(Place text) {
        board = text;
        return this;
    }

    /** Where the student stands while looking for the possibilities, what is written there, the name of its answer, and the first question. */
    public FormulaMaker at(int row, int column, String here, String state, String question) {
        this.row = row;
        this.column = column;
        this.here = here;
        this.state = state;
        this.question = question;
        return this;
    }

    /** What the first place of the board says in the end, when that isn't the answer of the whole problem. */
    public FormulaMaker first(int answer) {
        first = answer;
        return this;
    }

    /** What the first place must say in the end, or null when it is the answer of the whole problem. */
    Integer first() { return first; }

    public FormulaMaker possibility(int row, int column, String mark, int known, String term, String reply) {
        possibilities.add(new Possibility(row, column, mark, known, term, reply));
        return this;
    }

    /** Said after the reply to the last possibility. */
    public FormulaMaker allFound(String text) {
        allFound = text;
        return this;
    }

    /** Why a place is not a possibility. */
    public FormulaMaker otherwise(Place why) {
        wrongPlace = why;
        return this;
    }

    /** The second question. It names the known answers. */
    public FormulaMaker suppose(String text) {
        suppose = text;
        return this;
    }

    public FormulaMaker wrongJoin(String label, String reply) {
        joins.add(new Join(label, null, reply));
        return this;
    }

    /** The right way, such as "# + #" or "max(#, #)". The terms go in, in the order in which the student found them. */
    public FormulaMaker join(String label, String pattern, String reply) {
        joins.add(new Join(label, pattern, reply));
        return this;
    }

    /** The third question, about the stops. */
    public FormulaMaker asks(String text) {
        asks = text;
        return this;
    }

    public FormulaMaker stop(String label, String name, int answer, int... choices) {
        stops.add(new Stop(label, name, answer, choices));
        return this;
    }

    /** What the formula says for every place, with these answers at the stops. It must work for wrong ones too. */
    public FormulaMaker fills(Fill values) {
        fill = values;
        return this;
    }

    public FormulaMaker wrongStops(WrongStops reply) {
        wrongStops = reply;
        return this;
    }

    /** What is said when all is right, and the sentence that then stands above the board. */
    public FormulaMaker done(String reply, String text) {
        doneReply = reply;
        done = text;
        return this;
    }

    // ---- The student

    public FormulaMaker restart() {
        found.clear();
        join = null;
        chosen = null;
        return this;
    }

    public Stage stage() {
        return found.size() < possibilities.size() ? Stage.MOVES : join == null ? Stage.JOIN : solved() ? Stage.DONE : Stage.STOPS;
    }

    private boolean solved() {
        if (chosen == null) return false;
        for (int k = 0; k < chosen.length; k++) if (chosen[k] == null || chosen[k] != stops.get(k).answer) return false;
        return true;
    }

    public String question() {
        return switch (stage()) {
            case MOVES -> question;
            case JOIN -> suppose;
            case STOPS -> asks;
            case DONE -> done;
        };
    }

    /** The answer that the student chose for this stop, or null. */
    public Integer chosen(int stop) {
        return chosen == null ? null : chosen[stop];
    }

    /** The possibility here, when the student already found it. */
    public Possibility found(int row, int column) {
        for (Possibility p : found) if (p.row == row && p.column == column) return p;
        return null;
    }

    public String text(int row, int column) {
        return board.text(row, column);
    }

    public Reply move(int row, int column) {
        if (found(row, column) != null) return new Reply(true, "You already have this one. Is there another possibility?");
        for (Possibility p : possibilities) {
            if (p.row != row || p.column != column) continue;
            found.add(p);
            return new Reply(true, p.reply + " " + (found.size() < possibilities.size() ? "Is there another possibility?" : allFound));
        }
        return new Reply(false, wrongPlace.text(row, column));
    }

    public Reply join(Join way) {
        if (way.pattern != null) join = way;
        return new Reply(way.pattern != null, way.reply);
    }

    public Reply stop(int stop, int answer) {
        if (chosen == null) chosen = new Integer[stops.size()];
        chosen[stop] = answer;
        int[][] values = fill();
        if (values == null) return new Reply(true, "And the other stop?");
        return solved() ? new Reply(true, doneReply) : new Reply(false, "Your formula filled the board. " + wrongStops.reply(answers(), values));
    }

    /** Does the next thing for a student who is stuck. */
    public Reply showNext() {
        switch (stage()) {
            case MOVES:
                for (Possibility p : possibilities) if (!found.contains(p)) return move(p.row, p.column);
                break;
            case JOIN:
                for (Join j : joins) if (j.pattern != null) return join(j);
                break;
            default:
        }
        Reply last = null;
        for (int k = 0; k < stops.size(); k++) last = stop(k, stops.get(k).answer);
        return last;
    }

    /** The formula so far, with a question mark for what is missing. */
    public String formula() {
        if (found.isEmpty()) return state + " = ?";
        if (join == null) {
            StringBuilder s = new StringBuilder(state + " = ");
            for (int k = 0; k < found.size(); k++) s.append(k == 0 ? "" : "  ?  ").append(found.get(k).term);
            return s.append(found.size() < possibilities.size() ? "  ?  …" : "").toString();
        }
        String[] parts = join.pattern.split("#", -1);
        StringBuilder s = new StringBuilder(state + " = " + parts[0]);
        for (int k = 0; k < found.size(); k++) s.append(found.get(k).term).append(parts[k + 1]);
        return s.toString();
    }

    /** What the student's formula says for every place, right or wrong. Null while something is missing. */
    public int[][] fill() {
        return join == null || answers() == null ? null : fill.values(answers());
    }

    private int[] answers() {
        if (chosen == null) return null;
        int[] a = new int[chosen.length];
        for (int k = 0; k < a.length; k++) {
            if (chosen[k] == null) return null;
            a[k] = chosen[k];
        }
        return a;
    }
}
