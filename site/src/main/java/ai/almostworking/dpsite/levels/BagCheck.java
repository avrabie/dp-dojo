package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.BagCode.Bag;
import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;

/**
 * Looks at what the student's knapsack printed in the browser, and finds the first step that isn't right yet.
 * Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 */
public final class BagCheck {
    private record Problem(int step, String message, String why) { }

    private BagCheck() { }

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
        if (memo != null && RunMarks.fillsMinusOne(RunMarks.flat(source))) {
            int solved = 0;
            for (String cell : memo.substring(memo.indexOf('[')).split(",")) if (!cell.contains("-1")) solved++;
            shown = " For the bag of 10 kilos, your memo has 66 cells and only " + solved + " are filled: `f` solves only the rooms that can really happen.";
        }
        return new Report(BagCode.STEPS, "Every step is right, even for " + BagCode.MANY + " items." + shown, "", new int[0], rows, -1, null, console);
    }

    private static Problem problem(String source, String output, Ending ending) {
        String flat = RunMarks.flat(source);
        boolean memo = triesMemo(source);
        int wrong = 0;
        while (wrong < BagCode.CASES.length && ("" + best(BagCode.CASES[wrong])).equals(RunMarks.after(output, "@best " + wrong + " "))) wrong++;
        if (wrong < BagCode.CASES.length) {
            Problem stop = stop(output, memo);
            return stop != null ? stop : answer(flat, output, ending, memo, wrong);
        }

        String many = BagCode.MANY + " items";
        if (!memo) return new Problem(2, "Every answer is right, but `f` works out the same bags again and again.", "");
        String large = RunMarks.after(output, "@large ");
        if (large == null) {
            String why = !flat.matches(".*\\w\\[\\w+\\]\\[\\w+\\]=[^=].*") ? "`f` never writes in the memo. Store the result before you return it: `return memo[i][room] = Math.max(skip, take);`"
                    : "`f` stores answers but doesn't use them. Check `if (memo[i][room] != -1) return memo[i][room];` before you skip or take, and pass the same memo to every call.";
            return new Problem(2, "The small bags are right, but " + many + " take too long. The memo doesn't help yet.", why);
        }
        int right = best(BagCode.large());
        if (!large.equals("" + right)) {
            return new Problem(2, "The small bags are right, but for " + many + " you return " + large + " instead of " + right + ".", "Store in `memo[i][room]` the same value that you return.");
        }
        if (RunMarks.after(output, "@zeros ") == null) {
            return new Problem(2, "Your memo works, but not when every item is worth 0. Then " + many + " take too long.",
                    "You use 0 for “not solved yet”, but 0 can also be a real answer. `f` can't see that the cell was solved, and solves it again. Fill the memo with -1, and check for -1.");
        }
        return null;
    }

    /** Step 0: after the last item, nothing more can be taken. */
    private static Problem stop(String output, boolean memo) {
        String error = RunMarks.after(output, "@ferror ");
        if (error != null) {
            String message = "After the last item, `f` stopped with `" + RunMarks.name(error) + "`.";
            return memo ? new Problem(2, message, "The memo has no row there. Check `i == weight.length` first, and read `memo[i][room]` after that.")
                    : new Problem(0, message, "There are 6 items, with the indexes 0 to 5. When `i == weight.length`, return at once, before you read `weight[i]`.");
        }
        String value = RunMarks.after(output, "@f ");
        if (value == null && !output.contains("@best ") && !output.contains("@error ") && !memo) {
            return new Problem(0, "After the last item, `f` doesn't stop.", "When `i == weight.length`, return 0, without calling `f` again.");
        }
        if (value == null || value.equals("0")) return null;
        return new Problem(0, "After the last item, `f` returns " + value + ", but nothing is left to take.", "When `i == weight.length`, return 0.");
    }

    private static Problem answer(String flat, String output, Ending ending, boolean memo, int k) {
        Bag bag = BagCode.CASES[k];
        int step = memo ? 2 : 1;
        String where = "For the weights `" + HrCode.literal(bag.weight()) + "`, the values `" + HrCode.literal(bag.value()) + "` and a bag of " + bag.capacity() + " kilos, ";
        String error = RunMarks.after(output, "@error " + k + " ");
        if (error != null) {
            return new Problem(step, where + "your program stopped with `" + RunMarks.name(error) + "`.",
                    error.contains("NullPointer") ? "`memo` was never created. Create it in `knapsack`, and give it to `f`."
                            : !error.contains("IndexOutOfBounds") ? ""
                            : !fits(flat) ? "`room` becomes negative. Take an item only when it fits: `if (weight[i] <= room)`."
                            : memo ? "An index is outside its array. The room goes from 0 to `capacity`, so the memo needs `capacity + 1` columns: `new int[weight.length][capacity + 1]`."
                            : "An index is outside its array. Check `i == weight.length` before you read `weight[i]`.");
        }
        String value = RunMarks.after(output, "@best " + k + " ");
        if (value == null) {
            return new Problem(step, RunMarks.ended(ending), ending == Ending.TOO_MUCH_OUTPUT ? "Print less inside `f`, because it is called very often."
                    : "Each call must move on to the next item, `i + 1`, whether you skip this one or take it.");
        }
        int right = best(bag);
        String message = where + "your answer is " + value + ", but the best value is " + right + ".";
        if (memo && value.equals("0") && flat.contains("!=-1") && !RunMarks.fillsMinusOne(flat)) {
            return new Problem(2, message, "The memo starts with zeros, and 0 isn't -1, so `f` thinks every cell is already solved. Fill it with -1: `for (int[] row : memo) Arrays.fill(row, -1);`");
        }
        if (memo && value.equals("-1")) return new Problem(2, message, "`f` returned a cell that is still -1, the mark for “not solved yet”. Return `memo[i][room]` only when it isn't -1.");
        String why;
        if (flat.contains("Math.min(")) why = "You want the most value, so take the larger one with `Math.max`.";
        else if (!fits(flat)) why = "You took an item that doesn't fit. Take it only when `weight[i] <= room`.";
        else if (flat.contains("weight[i]<room") || flat.contains("room>weight[i]")) why = "An item that fills the bag exactly still fits, so compare with `<=`.";
        else if (!flat.contains("-weight[i]")) why = "The item you take uses up room. Go on with `room - weight[i]`.";
        else if (!flat.contains("value[i]")) why = "When you take the item, add its value: `value[i]`.";
        else why = "Skip is `f(weight, value, i + 1, room)`. Take is `value[i]` plus `f(weight, value, i + 1, room - weight[i])`. Return the larger one.";
        return new Problem(step, message, why);
    }

    /** True when the program looks into a table or a map. Then Run also tries many items. */
    static boolean triesMemo(String source) {
        String flat = RunMarks.flat(source);
        return !RunMarks.tables(flat).isEmpty() || RunMarks.usesMap(flat);
    }

    /** True when the program compares a weight with the room, or checks for a negative room. */
    private static boolean fits(String flat) {
        return flat.matches(".*(weight\\[i\\](<=?|>=?)room|room(<=?|>=?)weight\\[i\\]|room-weight\\[i\\](<|>=)0|room<0).*");
    }

    static int best(Bag bag) {
        int n = bag.weight().length;
        int[][] best = new int[n + 1][bag.capacity() + 1];
        for (int i = n - 1; i >= 0; i--) {
            for (int room = 0; room <= bag.capacity(); room++) {
                best[i][room] = best[i + 1][room];
                if (bag.weight()[i] <= room) best[i][room] = Math.max(best[i][room], bag.value()[i] + best[i + 1][room - bag.weight()[i]]);
            }
        }
        return best[0][bag.capacity()];
    }
}
