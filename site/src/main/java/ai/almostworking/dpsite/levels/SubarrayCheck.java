package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;

/**
 * Looks at what the student's Maximum Subarray printed in the browser, and finds the first step that isn't right yet.
 * Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 * Most reasons come from real first tries, such as one function that skips and adds at the same time.
 */
public final class SubarrayCheck {
    private static final String CALLS_F = ".*(?<!int|i)f\\(.*";

    private record Problem(int step, String message, String why) { }

    private SubarrayCheck() { }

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
        return new Report(SubarrayCode.STEPS, "Every step is right, also for negative numbers and for a list of 2,000 numbers.", "", new int[0], rows, -1, null, console);
    }

    private static Problem problem(String source, String output, Ending ending) {
        String flat = RunMarks.flat(source);
        boolean fast = triesFast(flat);
        if (SubarrayCode.asksSolve(flat)) {
            Problem p = last(source, flat, output);
            if (p == null) p = solve(flat, output);
            if (p != null) return p;
        }
        Problem p = answers(flat, output, ending, fast ? 3 : 2);
        if (p != null) return p;
        if (!fast) return new Problem(3, "Every answer is right, but `solve` works out the same runs again and again.", "Give `solve` a memo with one cell for every `i`.");
        return slow(flat, output);
    }

    /** Step 0: at the last number, the run can't go on. */
    private static Problem last(String source, String flat, String output) {
        int[] nums = SubarrayCode.CASES[0];
        int at = nums.length - 1;
        String where = "`solve(nums, " + at + ")` stands on the last number, " + nums[at] + ". ";
        String error = RunMarks.after(output, "@lasterror ");
        if (error != null) {
            return new Problem(0, where + "It must return " + nums[at] + ", but it stopped with `" + RunMarks.name(error) + "`.",
                    "Nothing comes after the last number. When `i == nums.length - 1`, return `nums[i]` at once.");
        }
        String value = RunMarks.after(output, "@last ");
        if (value == null) return new Problem(0, where + "It must return " + nums[at] + ", but it never stops.", "When `i == nums.length - 1`, return `nums[i]`, without calling `solve` again.");
        if (value.equals("" + nums[at])) return null;
        // Stopping one position later, with nothing left, is right too. It shows only after step 1.
        if (source.contains("TODO step 1") && body(flat, "solve").matches(".*if\\(\\w+(==|>=)\\w+\\.length\\)return0;.*")) return null;
        return new Problem(0, where + "It must return " + nums[at] + ", but it returns " + value + ".", "A run that starts at the last number has only that number: `nums[i]`.");
    }

    /** Step 1: stop here, or go on with the neighbour. */
    private static Problem solve(String flat, String output) {
        String body = body(flat, "solve");
        for (int k = 0; k < SubarrayCode.CASES.length; k++) {
            int[] nums = SubarrayCode.CASES[k];
            for (int i = nums.length - 1; i >= 0; i--) {
                String call = "For `" + SumCode.list(nums) + "`, `solve(nums, " + i + ")` ";
                String error = RunMarks.after(output, "@solveerror " + k + "." + i + " ");
                if (error != null) {
                    return new Problem(1, call + "stopped with `" + RunMarks.name(error) + "`.", error.contains("IndexOutOfBounds") ? "An index is outside `nums`. Read only `nums[i]`, and leave the numbers after it to `solve(nums, i + 1)`." : whySolve(body));
                }
                String value = RunMarks.after(output, "@solve " + k + "." + i + " ");
                if (value == null) return new Problem(1, call + "never comes back with an answer.", "Each call must move on to the neighbour: `solve(nums, i + 1)`.");
                int right = from(nums, i);
                if (!value.equals("" + right)) {
                    return new Problem(1, call + "returns " + value + ", but the best run that starts exactly at " + nums[i] + " has the sum " + right + ".",
                            huge(value) ? overflow() : whySolve(body));
                }
            }
        }
        return null;
    }

    private static String whySolve(String body) {
        if (body.matches(CALLS_F)) return "You ask `f` for the rest, but `f` may skip numbers, and it doesn't tell you. Then there is a hole inside your run. Ask `solve`, because it must start right after your number.";
        if (body.contains("Math.min(")) return "You want the largest sum, so take the larger one with `Math.max`.";
        if (!body.contains("solve(")) return "The run can also go on. Then it is `nums[i]` plus the best run that starts exactly at `i + 1`. Which function finds that one?";
        if (body.contains("i+2")) return "`i + 2` jumps over a number, but the numbers must be neighbours. Go on from `i + 1`.";
        if (!body.contains("max(") && !body.contains("<") && !body.contains(">")) return "Your run always goes on to the end. It must also be allowed to stop after `nums[i]`. Take the better of the two.";
        if (!body.matches(".*(\\]\\+solve\\(|\\)\\+\\w+\\[).*")) return "When the run goes on, it keeps its own number: `nums[i]` plus `solve(nums, i + 1)`.";
        return "Compare two sums: `nums[i]` alone, and `nums[i]` plus `solve(nums, i + 1)`. Return the larger one.";
    }

    /** Step 2, or step 3 when there is a memo: the answer for a whole list. */
    private static Problem answers(String flat, String output, Ending ending, int step) {
        String f = body(flat, "f");
        for (int k = 0; k < SubarrayCode.CASES.length; k++) {
            int[] nums = SubarrayCode.CASES[k];
            String list = "For `" + SumCode.list(nums) + "`, ";
            String error = RunMarks.after(output, "@error " + k + " ");
            if (error != null) {
                String why = error.contains("NullPointer") ? "The memo was never created, or you read an empty cell. Create it in `maxSubArray`, and read `memo[i]` only when it isn't `null`."
                        : !error.contains("IndexOutOfBounds") ? ""
                        : step == 3 ? "An index is outside its array. Check whether you must stop first, and read the memo after that."
                        : "`f` moved past the last number. When `i == nums.length`, no run is left, so stop there before you call `solve`.";
                return new Problem(step, list + "your program stopped with `" + RunMarks.name(error) + "`.", why);
            }
            String value = RunMarks.after(output, "@best " + k + " ");
            if (value == null) {
                return new Problem(step, ending == Ending.TOO_DEEP ? "Your program keeps calling itself and never stops." : RunMarks.ended(ending),
                        "`f` must stop when `i == nums.length`, and each call must move on to `i + 1`.");
            }
            int right = best(nums);
            if (!value.equals("" + right)) {
                return new Problem(step, list + "your answer is " + value + ", but the best sum is " + right + ".", whyAnswer(flat, f, nums, value, step));
            }
        }
        return null;
    }

    private static String whyAnswer(String flat, String f, int[] nums, String value, int step) {
        if (f.matches(".*(\\]\\+f\\(|(?<!int|i)f\\([^()]*\\)\\+\\w+\\[).*")) {
            return "You add `nums[i]` to the answer of `f`. But that run may start later, so there can be a hole between the two. When the run starts here, ask `solve`, which never skips.";
        }
        if (huge(value)) return overflow();
        if (step == 3 && flat.contains("!=-1") && !RunMarks.fillsMinusOne(flat)) return "The memo starts with zeros, and 0 isn't -1, so every cell looks solved. An `Integer[]` starts with `null`, which can't be an answer.";
        if (f.contains("Math.min(")) return "You want the largest sum, so take the larger one with `Math.max`.";
        if (value.equals("0") && best(nums) < 0) {
            return "0 is the sum of no numbers, but a run needs at least one. When no numbers are left, `f` must return something that loses against every real run: `Integer.MIN_VALUE`.";
        }
        if (step == 3) return "Store in the memo exactly what you return. `f` and `solve` answer different questions, so they can't share a cell.";
        if (!f.contains("solve(")) return "`f` never starts a run. The best run that starts exactly at `i` is `solve(nums, i)`.";
        if (!f.matches(CALLS_F)) return "`solve(nums, i)` must start at `i`. But the best run may start later. Let `f` also try that: skip this number, and ask `f(nums, i + 1)`.";
        return "`f` has two possibilities: skip this number with `f(nums, i + 1)`, or start here with `solve(nums, i)`. Return the larger one, and add nothing.";
    }

    /** Step 3: a long list, many times. */
    private static Problem slow(String flat, String output) {
        String list = "a list of 2,000 numbers";
        for (String mark : new String[] {"long", "ones", "zeros"}) {
            String error = RunMarks.after(output, "@" + mark + "error ");
            if (error != null) return new Problem(3, "The short lists are right, but for " + list + " your program stopped with `" + RunMarks.name(error) + "`.", "Give the memo one cell for every number: `new Integer[nums.length]`.");
        }
        if (RunMarks.after(output, "@long ") == null) {
            return new Problem(3, "The short lists are right, but to solve " + list + " 1,500 times takes too long. The memo doesn't help yet.",
                    !writes(flat) && !RunMarks.usesMap(flat) ? "You never write in the memo. Store the result of `solve` before you return it."
                            : "You store answers but don't use them. Look into the memo at the start of `solve`, and pass the same memo to every call.");
        }
        if (RunMarks.after(output, "@ones ") == null) {
            return new Problem(3, "Your memo works, but not when every number is -1. Then to solve " + list + " 1,500 times takes too long.",
                    "You use -1 for “not solved yet”, but here -1 is also a real answer. `solve` can't see that the cell was solved, and solves it again. Use an `Integer[]`, where `null` means “not solved yet”.");
        }
        if (RunMarks.after(output, "@zeros ") == null) {
            return new Problem(3, "Your memo works, but not when every number is 0. Then to solve " + list + " 1,500 times takes too long.",
                    "You use 0 for “not solved yet”, but 0 can also be a real answer. Use an `Integer[]`, where `null` means “not solved yet”.");
        }
        return null;
    }

    /** True when the program has a memo, or needs none because solve doesn't call itself. Then Run also tries long lists. */
    static boolean triesFast(String flat) {
        if (flat.matches(".*new(int|Integer|long|Long)\\[[^\\]].*") || RunMarks.usesMap(flat) || writes(flat)) return true;
        return !body(flat, "solve").contains("solve(") && !body(flat, "f").matches(CALLS_F);
    }

    /** True when the program stores something in a cell, such as memo[i] or memo[i][0]. */
    private static boolean writes(String flat) {
        return flat.matches(".*\\w\\[\\w+\\](\\[\\w+\\])?=[^=].*");
    }

    private static boolean huge(String value) {
        return value.matches("-?\\d{9,}") && !value.equals("" + Integer.MIN_VALUE);
    }

    private static String overflow() {
        return "`Integer.MIN_VALUE` plus a negative number jumps to a huge positive number. Compare with it, but never add to it.";
    }

    /** The code between the braces of a method, or "" when there is no such method. */
    static String body(String flat, String method) {
        int at = flat.indexOf("int" + method + "(int");
        if (at < 0) return "";
        int open = flat.indexOf('{', at);
        int depth = 0;
        for (int k = open; k >= 0 && k < flat.length(); k++) {
            if (flat.charAt(k) == '{') depth++;
            if (flat.charAt(k) == '}' && --depth == 0) return flat.substring(open + 1, k);
        }
        return "";
    }

    /** The best sum of a run that starts exactly at i. */
    static int from(int[] nums, int i) {
        int best = Integer.MIN_VALUE;
        int sum = 0;
        for (int k = i; k < nums.length; k++) best = Math.max(best, sum += nums[k]);
        return best;
    }

    static int best(int[] nums) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) best = Math.max(best, from(nums, i));
        return best;
    }
}
