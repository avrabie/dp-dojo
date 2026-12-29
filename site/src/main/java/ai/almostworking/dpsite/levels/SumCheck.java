package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;

/**
 * Looks at what the student's Sum of an Array printed in the browser, and finds the first step that isn't right yet.
 * Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 */
public final class SumCheck {
    private record Problem(int step, String message, String why) { }

    private SumCheck() { }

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
        Problem p = problem(RunMarks.flat(source), output, ending);
        int[][] rows = {};
        if (p != null) return new Report(p.step, p.message, p.why, new int[0], rows, -1, null, console);
        String all = RunMarks.after(output, "@all ");
        String shown = all == null ? "" : " For " + SumCode.list(SumCode.SHOWN) + ", your `f(0)` to `f(" + SumCode.SHOWN.length + ")` are `" + all + "`. Read them from the right.";
        return new Report(SumCode.STEPS, "Every step is right, even for an empty list." + shown, "", new int[0], rows, -1, null, console);
    }

    private static Problem problem(String flat, String output, Ending ending) {
        int length = SumCode.SHOWN.length;
        String end = "With " + length + " numbers, `f(nums, " + length + ")` has no numbers left. ";
        String error = RunMarks.after(output, "@enderror ");
        if (error != null) {
            return new Problem(0, end + "It must return 0, but it stopped with `" + RunMarks.name(error) + "`.",
                    "There is no `nums[" + length + "]`. Before you read `nums[i]`, check `i == nums.length` and return 0.");
        }
        String value = RunMarks.after(output, "@end ");
        if (value == null && SumCode.canAsk(flat) && ending != Ending.FINISHED) {
            return new Problem(0, end + "It must return 0, but it never stops.", "When `i == nums.length`, return 0, without calling `f` again.");
        }
        if (value != null && !value.equals("0")) {
            return new Problem(0, end + "It must return 0, but it returns " + value + ".", "The sum of no numbers is 0: when `i == nums.length`, return 0.");
        }

        for (int k = 0; k < SumCode.CASES.length; k++) {
            int[] nums = SumCode.CASES[k];
            String list = nums.length == 0 ? "an empty list" : "`" + SumCode.list(nums) + "`";
            error = RunMarks.after(output, "@error " + k + " ");
            if (error != null) {
                return new Problem(1, "For " + list + ", your program stopped with `" + RunMarks.name(error) + "`.",
                        error.contains("IndexOutOfBounds") ? "An index is outside `nums`. Read only `nums[i]`, and leave the numbers after it to `f(nums, i + 1)`." : "");
            }
            value = RunMarks.after(output, "@sum " + k + " ");
            if (value == null) {
                return new Problem(1, RunMarks.ended(ending), "Each call must move one number on: `f(nums, i + 1)`, never `f(nums, i)` or `f(nums, i++)`.");
            }
            int sum = 0;
            for (int x : nums) sum += x;
            if (!value.equals("" + sum)) return new Problem(1, "For " + list + ", your answer is " + value + ", but the sum is " + sum + ".", why(flat));
        }

        if (SumCode.canAsk(flat) && flat.matches(".*(for|while)\\(.*") && !callsItself(flat)) {
            return new Problem(1, "Every answer is right, but a loop does the work. Here we practise the other way.",
                    "Take only `nums[i]`, and ask `f(nums, i + 1)` for the rest.");
        }
        return null;
    }

    private static String why(String flat) {
        if (!callsItself(flat)) return "`f` never asks for the rest. Add `f(nums, i + 1)`.";
        if (!flat.matches(".*\\w\\[i\\].*")) return "`f` never adds its own number, `nums[i]`.";
        if (flat.contains("]*") || flat.contains(")*")) return "We want the sum, so add with `+`.";
        if (flat.contains("i+2")) return "`i + 2` jumps over a number. Go on from `i + 1`.";
        if (flat.matches(".*[^t]f\\(\\w+,[1-9]\\).*")) return "Start with the first number: `f(nums, 0)` in `sum`.";
        return "`f` returns this number plus the sum of the rest: `nums[i]` plus `f(nums, i + 1)`. Add nothing else.";
    }

    /** Sum calls f once. A second call is the one that f makes itself. The names if and printf also end with an f. */
    private static boolean callsItself(String flat) {
        return flat.split("(?<!int|i)f\\(", -1).length > 2;
    }
}
