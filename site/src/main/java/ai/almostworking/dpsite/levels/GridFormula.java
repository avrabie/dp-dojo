package ai.almostworking.dpsite.levels;

import java.util.ArrayList;
import java.util.List;

/**
 * The student makes the formula of Unique Paths: first the possible moves, then how to put their answers together,
 * and last the stops. After that the formula fills the grid, also when a stop is wrong, so the student sees what it does.
 */
public final class GridFormula {
    public enum Stage { MOVES, JOIN, STOPS, DONE }

    /** Ways to put two answers together. */
    public enum Join {
        LARGER("the larger one"), ADD("add them"), ADD_ONE("add them, plus 1 for my move"), SMALLER("the smaller one");

        public final String label;

        Join(String label) { this.label = label; }
    }

    /** What the page says about the last click. */
    public record Reply(boolean good, String text) { }

    public static final int ROWS = 3;
    public static final int COLUMNS = 7;
    /** Where the robot stands while the student looks for the moves. */
    public static final int ROW = 1;
    public static final int COLUMN = 3;
    static final int WALKS = 28;

    private final List<String> terms = new ArrayList<>();
    private Join join;
    private int goal = -1;
    private int outside = -1;

    public Stage stage() {
        return terms.size() < 2 ? Stage.MOVES : join == null ? Stage.JOIN : solved() ? Stage.DONE : Stage.STOPS;
    }

    private boolean solved() {
        return goal == 1 && outside == 0;
    }

    public int goal() { return goal; }
    public int outside() { return outside; }

    /** True when the student already found this cell as a next step. */
    public boolean found(int row, int column) {
        return row == ROW && column == COLUMN + 1 && terms.contains("f(i, j + 1)") || row == ROW + 1 && column == COLUMN && terms.contains("f(i + 1, j)");
    }

    /** The student says that the robot can be here after one move. */
    public Reply move(int row, int column) {
        int down = row - ROW;
        int right = column - COLUMN;
        if (down == 0 && right == 0) return new Reply(false, "The robot stands here now. Where can it be after one move?");
        if (down < 0 || right < 0) return new Reply(false, "The robot never goes " + (down < 0 ? "up" : "left") + ". It moves only right or down.");
        if (down == 1 && right == 1) return new Reply(false, "That takes two moves. Which cell comes first on the way?");
        if (down + right > 1) return new Reply(false, "That is more than one move away. Think only about the next move. Somebody else solves the rest.");
        if (found(row, column)) return new Reply(true, "You already have this one. There is one more possibility.");
        terms.add(right == 1 ? "f(i, j + 1)" : "f(i + 1, j)");
        String text = right == 1 ? "Right: the row stays `i`, and the column becomes `j + 1`." : "Down: the row becomes `i + 1`, and the column stays `j`.";
        return new Reply(true, text + (terms.size() < 2 ? " Is there another possibility?" : " Both can reach the goal, and there is no third one."));
    }

    public Reply join(Join chosen) {
        switch (chosen) {
            case LARGER: return new Reply(false, "That gives 3. But then you forget the walk that starts with a move down. It reaches the goal too.");
            case SMALLER: return new Reply(false, "That gives 1. But then you forget the 3 walks that start with a move to the right. They reach the goal too.");
            case ADD_ONE: return new Reply(false, "That gives 5. But a move is not a new walk. It only makes each of these walks one step longer.");
            default:
                join = chosen;
                return new Reply(true, "3 + 1 = 4. Every walk starts with a move right or a move down, never with both. So you count each walk once.");
        }
    }

    public Reply stops(int newGoal, int newOutside) {
        goal = newGoal;
        outside = newOutside;
        if (goal < 0 || outside < 0) return new Reply(true, "And the other stop?");
        int start = fill()[0][0];
        if (solved()) return new Reply(true, "The start says " + start + ". You made the whole formula: the possibilities, how they come together, and the stops.");
        if (goal == 0 && outside == 0) return new Reply(false, "Your formula filled the grid, and every cell says 0. The robot arrives, but nobody counts it.");
        if (goal == 1) return new Reply(false, "Your formula filled the grid, and the start says " + start + ". Look at the cell left of the goal. It says 2, but there is only one walk from there. Where does the other one go?");
        return new Reply(false, "Your formula filled the grid, but the goal says 0. Now it counts the robots that fell out of the grid, not the ones that arrived.");
    }

    /** Does the next thing for a student who is stuck. */
    public Reply showNext() {
        return switch (stage()) {
            case MOVES -> found(ROW, COLUMN + 1) ? move(ROW + 1, COLUMN) : move(ROW, COLUMN + 1);
            case JOIN -> join(Join.ADD);
            default -> stops(1, 0);
        };
    }

    /** The formula so far, with a question mark for what is missing. */
    public String formula() {
        if (terms.isEmpty()) return "f(i, j) = ?";
        return "f(i, j) = " + terms.get(0) + (join == null ? "  ?  " : "  +  ") + (terms.size() < 2 ? "…" : terms.get(1));
    }

    /** What the student's formula says for every cell, right or wrong. Null while a stop is missing. */
    public int[][] fill() {
        if (join == null || goal < 0 || outside < 0) return null;
        int[][] f = new int[ROWS][COLUMNS];
        for (int i = ROWS - 1; i >= 0; i--) {
            for (int j = COLUMNS - 1; j >= 0; j--) {
                f[i][j] = i == ROWS - 1 && j == COLUMNS - 1 ? goal
                        : (j + 1 < COLUMNS ? f[i][j + 1] : outside) + (i + 1 < ROWS ? f[i + 1][j] : outside);
            }
        }
        return f;
    }
}
