package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Looks at what the student's Minimum Path Sum printed in the browser, and finds the first step that isn't right yet.
 * Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 */
public final class PathCheck {
    /** Outside the grid, f must return more than any walk in the lesson can cost. */
    private static final int HIGH = 1000;
    private static final Pattern CELL = Pattern.compile("(\\w+)\\[\\w+\\]\\[\\w+\\]");

    private record Problem(int step, String message, String why) { }

    private PathCheck() { }

    public static Report check(String source, String output, Ending ending) {
        String console;
        int main = output.indexOf("@main\n");
        if (main >= 0) {
            console = output.substring(main + 6);
            output = output.substring(0, main);
            ending = Ending.FINISHED;
        } else {
            console = output.replaceAll("(?m)^@.*\n?", "");
        }
        Problem p = problem(source, output, ending);
        int[][] rows = {};
        if (p != null) return new Report(p.step, p.message, p.why, new int[0], rows, -1, null, console);
        String memo = RunMarks.after(output, "@memo ");
        String shown = "";
        if (memo != null) {
            String cells = memo.substring(memo.indexOf('[') + 1, memo.length() - 1);
            shown = " Your memo, row by row: `" + cells.replace("], [", "]`, `[") + "`."
                    + (cells.endsWith("-1]") ? " The goal is still -1, because `f` returns there before it stores anything." : "");
        }
        return new Report(PathCode.STEPS, "Every step is right, even for " + large() + "." + shown, "", new int[0], rows, -1, null, console);
    }

    private static Problem problem(String source, String output, Ending ending) {
        Problem stop = stops(source, output, ending);
        if (stop != null) return stop;

        String flat = RunMarks.flat(source);
        int step = triesMemo(source) ? 2 : 1;
        for (int k = 0; k < PathCode.CASES.length; k++) {
            int[][] grid = PathCode.CASES[k];
            String error = RunMarks.after(output, "@error " + k + " ");
            if (error != null) {
                return new Problem(step, "For the grid " + text(grid) + ", your program stopped with `" + RunMarks.name(error) + "`.",
                        error.contains("IndexOutOfBounds") ? "An index is outside its array. Check for the goal and for the outside before you read `memo[i][j]`."
                                : error.contains("NullPointer") ? "`memo` was never created. Create it in `minPathSum`, and give it to `f`." : "");
            }
            String value = RunMarks.after(output, "@cost " + k + " ");
            if (value == null) {
                return new Problem(step, RunMarks.ended(ending), ending == Ending.TOO_MUCH_OUTPUT ? "Print less inside `f`, because it is called very often."
                        : "Each call must move on: down with `i + 1`, or right with `j + 1`.");
            }
            if (!value.equals("" + cheapest(grid))) return wrong(source, flat, grid, value);
        }

        if (!triesMemo(source)) return new Problem(2, "Every answer is right, but `f` works out the same cells again and again.", "");
        String large = RunMarks.after(output, "@large ");
        if (large == null) {
            String why = !flat.matches(".*\\w\\[\\w+\\]\\[\\w+\\]=[^=].*") ? "`f` never writes in the memo. Store the result before you return it: `return memo[i][j] = Math.min(down, right);`"
                    : "`f` stores answers but doesn't use them. Check `if (memo[i][j] != -1) return memo[i][j];` before you go down or right, and pass the same memo to every call.";
            return new Problem(2, "The small grids are right, but " + large() + " takes too long. The memo doesn't help yet.", why);
        }
        int right = cheapest(PathCode.large());
        if (!large.equals("" + right)) {
            return new Problem(2, "The small grids are right, but for " + large() + " you return " + large + " instead of " + right + ".", "Store in `memo[i][j]` the same value that you return.");
        }
        if (RunMarks.after(output, "@zeros ") == null) {
            return new Problem(2, "Your memo works, but not when every cell costs 0. Then " + large() + " takes too long.",
                    "You use 0 for “not solved yet”, but 0 can also be a real answer. `f` can't see that the cell was solved, and solves it again. A price is never negative, so fill the memo with -1, and check for -1.");
        }
        return null;
    }

    /** Step 0: the goal, and the cells below and right of the grid. */
    private static Problem stops(String source, String output, Ending ending) {
        String[] cells = {"2,2", "3,1", "1,3"};
        for (int k = 0; k < cells.length; k++) {
            boolean goal = k == 0;
            String where = goal ? "On the goal" : k == 1 ? "Below the last row" : "Right of the last column";
            String test = k == 1 ? "`i >= grid.length`" : "`j >= grid[0].length`";
            String error = RunMarks.after(output, "@ferror " + cells[k] + " ");
            if (error != null) {
                String message = where + ", `f` stopped with `" + RunMarks.name(error) + "`.";
                if (triesMemo(source)) return new Problem(2, message, "The memo has no cell there. Check for the goal and for the outside first, and read `memo[i][j]` after that.");
                return new Problem(0, message, goal ? "On the goal, return `grid[i][j]` at once." : "There is no cell there. When " + test + ", return 1_000_000, before you read `grid[i][j]`.");
            }
            String value = RunMarks.after(output, "@f " + cells[k] + " ");
            if (value == null) {
                if (ending == Ending.FINISHED || output.contains("@cost ") || output.contains("@error ")) return null;
                return new Problem(0, where + ", `f` doesn't stop.", goal ? "Return `grid[i][j]` there, without calling `f` again." : "When " + test + ", return 1_000_000, without calling `f` again.");
            }
            if (goal && !value.equals("1")) {
                return new Problem(0, "On the goal, `f` returns " + value + ", but that cell costs 1.", "The goal is the last cell you pay for: when i is the last row and j is the last column, return `grid[i][j]`.");
            }
            if (!goal && number(value) < HIGH) {
                return new Problem(0, where + ", `f` returns " + value + ". That looks cheap, so `min` would walk out of the grid.",
                        "When " + test + ", return a price that is higher than any walk, such as 1_000_000.");
            }
        }
        return null;
    }

    private static Problem wrong(String source, String flat, int[][] grid, String value) {
        String message = "For the grid " + text(grid) + ", your answer is " + value + ", but the cheapest walk costs " + cheapest(grid) + ".";
        if (triesMemo(source)) {
            if (value.equals("0") && flat.contains("!=-1") && !RunMarks.fillsMinusOne(flat)) {
                return new Problem(2, message, "The memo starts with zeros, and 0 isn't -1, so `f` thinks every cell is already solved. Fill it with -1: `for (int[] row : memo) Arrays.fill(row, -1);`");
            }
            if (value.equals("-1")) return new Problem(2, message, "`f` returned a cell that is still -1, the mark for “not solved yet”. Return `memo[i][j]` only when it isn't -1.");
        }
        String why;
        if (number(value) < 0) why = "`Integer.MAX_VALUE` plus a price is too large for an int, and becomes negative. Return 1_000_000 outside the grid.";
        else if (flat.contains("Math.max(")) why = "You want the cheapest walk, so take the smaller one with `Math.min`.";
        else if (!flat.contains("i+1")) why = "You can also go down, to `i + 1`.";
        else if (!flat.contains("j+1")) why = "You can also go right, to `j + 1`.";
        else if (flat.contains("i+1,j+1")) why = "You may go down or right, but not both at once. Change only one of `i` and `j` in each call.";
        else if (!flat.contains("+grid[i][j]") && !flat.contains("grid[i][j]+")) why = "Pay for the cell you stand on too: add `grid[i][j]`.";
        else why = "The cheapest walk from here is `grid[i][j]` plus the smaller of down, `f(grid, i + 1, j)`, and right, `f(grid, i, j + 1)`.";
        return new Problem(1, message, why);
    }

    /** True when the program looks into a second table or a map. Then Run also tries a large grid. */
    static boolean triesMemo(String source) {
        String flat = RunMarks.flat(source);
        Set<String> tables = new HashSet<>();
        Matcher m = CELL.matcher(flat);
        // Without spaces, "return grid[i][j]" reads "returngrid[i][j]". "new int[m][n]" is not a cell.
        while (m.find()) if (!m.group(1).endsWith("newint")) tables.add(m.group(1).replaceFirst("^return", ""));
        return tables.size() > 1 || flat.contains("containsKey(") || flat.contains("computeIfAbsent(") || flat.contains(".get(");
    }

    static int cheapest(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int[][] best = new int[m][n];
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                int down = i + 1 < m ? best[i + 1][j] : Integer.MAX_VALUE;
                int right = j + 1 < n ? best[i][j + 1] : Integer.MAX_VALUE;
                best[i][j] = grid[i][j] + (i == m - 1 && j == n - 1 ? 0 : Math.min(down, right));
            }
        }
        return best[0][0];
    }

    private static long number(String value) {
        return value.matches("-?[0-9]{1,12}") ? Long.parseLong(value) : 0;
    }

    private static String large() {
        return "a grid of " + PathCode.MANY + " by " + PathCode.MANY;
    }

    private static String text(int[][] grid) {
        StringBuilder s = new StringBuilder("`");
        for (int[] row : grid) s.append(s.length() == 1 ? "" : ", ").append(HrCode.literal(row));
        return s.append("`").toString();
    }
}
