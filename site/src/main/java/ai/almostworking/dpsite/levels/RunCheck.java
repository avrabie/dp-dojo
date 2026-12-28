package ai.almostworking.dpsite.levels;

import java.util.ArrayList;
import java.util.List;

/** Looks at what the student's program printed in the browser, and finds the first step that isn't right yet. */
public final class RunCheck {
    /** How the program ended. */
    public enum Ending { FINISHED, TOO_SLOW, TOO_DEEP, TOO_MUCH_OUTPUT, CRASHED }

    /**
     * @param step     the first step that isn't right yet, or 5 when everything is right
     * @param message  what is wrong
     * @param why      the likely reason, kept back as the first hint. Can be empty
     * @param input    the numbers that show the problem
     * @param rows     what the student printed for them: nums, len and parent. A missing row is null
     * @param column   the first wrong column of len (step 1) or parent (step 2), or -1
     * @param console  what the student's own main method printed. When the program stopped before main could run,
     *                 it is what the program printed until then
     */
    public record Report(int step, String message, String why, int[] input, int[][] rows, int column, int[] answer, String console) { }

    private record Problem(int step, String message, String why, int column) { }

    private RunCheck() { }

    public static Report check(String source, String output, Ending ending) {
        String console = "";
        int main = output.indexOf("@main\n");
        if (main >= 0) {
            console = output.substring(main + 6);
            output = output.substring(0, main);
        }
        String[] parts = output.split("@case [0-9]+\n", -1);
        if (main < 0) console = parts[parts.length - 1].replace("@error ", "Exception: ").replaceAll("(?m)^@best .*\n?", "");
        boolean walkWritten = !source.contains("TODO step 4");

        Problem worst = null;
        int worstCase = 0;
        for (int k = 0; k < LdsCode.CASES.length; k++) {
            if (k + 1 >= parts.length) break;
            boolean last = k + 2 == parts.length;
            Problem p = problem(parts[k + 1], k, last && main < 0 ? ending : Ending.FINISHED, walkWritten);
            if (p != null && (worst == null || p.step < worst.step)) {
                worst = p;
                worstCase = k;
            }
        }
        if (worst == null && parts.length <= LdsCode.CASES.length) {
            worst = new Problem(0, "Your program stopped before it printed anything.", reason(ending, 0), -1);
        }
        String text = worstCase + 1 < parts.length ? parts[worstCase + 1] : "";
        int[][] rows = {OutputCheck.row(text, "nums"), OutputCheck.row(text, "len"), OutputCheck.row(text, "parent")};
        int[] input = LdsCode.CASES[worstCase];
        int[] answer = OutputCheck.row(text, "answer");
        if (worst == null) return new Report(LdsCode.STEPS, "Every step is right, for all " + LdsCode.CASES.length + " inputs.", "", input, rows, -1, answer, console);
        return new Report(worst.step, worst.message, worst.why, input, rows, worst.column, answer, console);
    }

    private static Problem problem(String text, int caseIndex, Ending ending, boolean walkWritten) {
        String error = null;
        for (String line : text.split("\n")) if (line.startsWith("@error ")) error = line.substring(7).trim();

        if (OutputCheck.row(text, "nums") == null) {
            if (error != null) return new Problem(1, stopped(error), explain(error, 1), -1);
            if (ending != Ending.FINISHED) return new Problem(1, ended(ending), reason(ending, 1), -1);
            return new Problem(0, "Your program didn't print the `nums:` row.", "Keep the three `show` lines. They draw your picture.", -1);
        }

        List<OutputCheck.Finding> findings = new ArrayList<>(OutputCheck.check(text));
        OutputCheck.Finding last = findings.get(findings.size() - 1);
        if (!last.ok() && last.step() < 3) return new Problem(last.step(), last.message(), last.why(), last.column());

        Problem best = bestProblem(text, caseIndex);
        if (best != null) return best;

        int step = walkWritten ? 4 : 3;
        if (error != null) return new Problem(step, stopped(error), explain(error, step), -1);
        if (ending != Ending.FINISHED) return new Problem(step, ended(ending), reason(ending, step), -1);
        if (last.ok()) return null;
        if (last.step() == 3) return new Problem(4, "`walkBack` returns an empty list.", "", -1);
        return new Problem(4, last.message(), last.why(), -1);
    }

    private static Problem bestProblem(String text, int caseIndex) {
        for (String line : text.split("\n")) {
            if (!line.startsWith("@best ")) continue;
            int[] len = new LargestDivisibleSubset(LdsCode.CASES[caseIndex]).len();
            int index = Integer.parseInt(line.substring(6).trim());
            int max = 0;
            for (int x : len) max = Math.max(max, x);
            if (index < 0 || index >= len.length) {
                return new Problem(3, "`indexOfBest` returned " + index + ", and that index doesn't exist.", "Return the index where you saw the largest value.", -1);
            }
            if (len[index] == max) return null;
            return new Problem(3, "`indexOfBest` returned index " + index + ", where `len` is " + len[index] + ". The largest `len` is " + max + ".",
                    index == max ? "It looks like you returned the largest length. Return the index where you saw it."
                    : index == len.length - 1 ? "The longest chain doesn't always end at the last number, so look at all of them." : "", -1);
        }
        return null;
    }

    private static String stopped(String error) {
        return "Your program stopped with `" + error.substring(error.lastIndexOf('.') + 1) + "`.";
    }

    private static String explain(String error, int step) {
        if (error.contains("IndexOutOfBounds")) {
            return step < 3 ? "An index is outside its array. In `f`, j must stay below i."
                    : step == 3 ? "An index is outside its array. In `indexOfBest`, i must stay below `len.length`."
                    : "An index is outside its array. `walkBack` must stop when `index` is -1, before it reads `nums[index]`.";
        }
        if (error.contains("NullPointer")) return "Something is `null` where you use it. Did you create the list with `new ArrayList<>()`?";
        if (error.contains("Arithmetic")) return "You divide by zero. Use `nums[j]` after the `%`, because it is never 0.";
        if (error.contains("UnsupportedOperation")) return "This list can't be changed. Create it with `new ArrayList<>()`.";
        return "";
    }

    private static String ended(Ending ending) {
        return switch (ending) {
            case TOO_SLOW -> "Your program was still running after 2 seconds, so I stopped it.";
            case TOO_DEEP -> "A method keeps calling itself and never stops.";
            case TOO_MUCH_OUTPUT -> "Your program printed far too much, so I stopped it.";
            default -> "Your program stopped with an error.";
        };
    }

    private static String reason(Ending ending, int step) {
        if (ending == Ending.TOO_DEEP) {
            return step == 4 ? "`walkBack` needs a case where it stops: when `index` is -1, return an empty list. Before each call, `index` must become `parent[index]`."
                    : "Look for a method that calls itself with the same values.";
        }
        if (step == 4) return "The walk never reaches -1. Does `index` change to `parent[index]` every time?";
        return "Look at your loop. Does its variable change every time, and can the condition become false?";
    }
}
