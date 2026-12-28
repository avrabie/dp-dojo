package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Looks at what the student's House Robber printed in the browser, and finds the first step that isn't right yet.
 * Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 */
public final class HrCheck {
    private record Problem(int step, String message, String why, int column) {
        Problem(int step, String message, String why) {
            this(step, message, why, -1);
        }
    }

    private HrCheck() { }

    public static Report check(String source, String output, Ending ending) {
        String console = "";
        int main = output.indexOf("@main\n");
        if (main >= 0) {
            console = output.substring(main + 6);
            output = output.substring(0, main);
        }
        String[] parts = output.split("@case [0-9]+\n", -1);
        if (main < 0) console = parts[parts.length - 1].replaceAll("(?m)^@past.*\n?", "").replace("@error ", "Exception: ");

        Problem worst = null;
        int worstCase = 0;
        for (int k = 0; k < HrCode.CASES.length; k++) {
            if (k + 1 >= parts.length) break;
            boolean last = k + 2 == parts.length;
            Problem p = problem(source, parts[k + 1], k, last && main < 0 ? ending : Ending.FINISHED);
            if (p != null && (worst == null || p.step < worst.step)) {
                worst = p;
                worstCase = k;
            }
        }
        if (worst == null && parts.length <= HrCode.CASES.length) {
            worst = ending == Ending.TOO_DEEP
                    ? new Problem(0, ended(ending), "Past the last house, `f` must return 0 at once, without calling itself.")
                    : new Problem(0, "Your program stopped before it printed anything.", ending == Ending.FINISHED ? "" : "Look for a call of `f` that never reaches the end.");
        }
        String text = worstCase + 1 < parts.length ? parts[worstCase + 1] : "";
        int[][] rows = {OutputCheck.row(text, "nums"), OutputCheck.row(text, "dp")};
        int[] input = HrCode.CASES[worstCase];
        int[] answer = OutputCheck.row(text, "answer");
        if (worst == null) {
            return new Report(HrCode.STEPS, "Every step is right, for all " + HrCode.CASES.length + " inputs.", "", input, rows, -1, answer, console);
        }
        return new Report(worst.step, worst.message, worst.why, input, rows, worst.column, answer, console);
    }

    private static Problem problem(String source, String text, int caseIndex, Ending ending) {
        int[] nums = HrCode.CASES[caseIndex];
        int n = nums.length;
        String houses = list(nums);
        String error = null;
        boolean probed = false;
        for (String line : text.split("\n")) {
            if (line.startsWith("@error ")) error = line.substring(7).trim();
            if (line.startsWith("@past ")) {
                probed = true;
                String[] p = line.substring(6).trim().split(" ");
                int value = Integer.parseInt(p[1]);
                if (value != 0) {
                    return new Problem(0, "`f(" + p[0] + ")` returns " + value + ". House " + p[0] + " is past the last house, so there is no money left.",
                            "That is the base case: when `i >= nums.length`, return 0.");
                }
            }
            if (line.startsWith("@pasterror ")) {
                String[] p = line.substring(11).trim().split(" ", 2);
                int at = Integer.parseInt(p[0]);
                String name = "`" + name(p[1]) + "`";
                if (at == n) {
                    return new Problem(0, "For the houses " + houses + ", `f(" + n + ")` stopped with " + name + ". There is no house " + n + ".",
                            memoBeforeBase(source)
                                    ? "You read `dp[i]` before the base case. Check `i >= nums.length` first, because `dp` has no cell " + n + "."
                                    : "That is the base case: when i is past the last house, return 0, before you read `nums[i]`.");
                }
                return new Problem(0, "`f(" + n + ")` works, but `f(" + at + ")` stopped with " + name + ".",
                        "From the last house, rob jumps two houses ahead, to house " + at + ". Write the base case as `i >= nums.length`, so it catches that house too.");
            }
        }
        if (!probed && error == null && ending != Ending.FINISHED && OutputCheck.row(text, "nums") == null) {
            return new Problem(0, ended(ending), "Past the last house, `f` must return 0 at once, without calling itself.");
        }

        int written = written(source);
        if (OutputCheck.row(text, "nums") == null) {
            if (error != null) return new Problem(written, stopped(error), explain(error));
            if (ending != Ending.FINISHED) return new Problem(written, ended(ending), reason(ending));
            return new Problem(0, "Your program didn't print the `nums:` row.", "Keep the two `show` lines in `rob`. They draw your picture.");
        }
        int[] answerRow = OutputCheck.row(text, "answer");
        if (answerRow == null || answerRow.length != 1) {
            if (error != null) return new Problem(written, stopped(error), explain(error));
            return new Problem(0, "Your program didn't print the `answer:` line.", "Keep `rob` as it was in the starter: it returns the answer, and Run prints it.");
        }

        HouseRobber right = new HouseRobber(nums);
        int best = right.answer();
        int answer = answerRow[0];
        int[] dp = OutputCheck.row(text, "dp");
        if (answer != best) return wrongAnswer(source, nums, answer, right, dp);

        if (dp == null || dp.length != n) {
            return new Problem(3, "Your program didn't print the `dp:` row.", "Keep the two `show` lines in `rob`. They draw your picture.");
        }
        if (Arrays.equals(dp, right.dp())) {
            if (markIsZero(source)) {
                return new Problem(3, "Every answer is right, but your memo uses 0 to mean “not solved yet”.",
                        "When a house is worth 0 from there on, as in 0, 0, 0, `f` can't see that it was solved, and solves it again. "
                        + "-1 is never an answer, because money is never negative. Fill `dp` with -1, and read it with `dp[i] != -1`.");
            }
            return null;
        }
        if (all(dp, 0)) {
            return new Problem(3, "Every answer is right, but `dp` is still all zeros. `f` remembers nothing.",
                    source.contains("TODO step 3") ? "" : "`f` never writes in `dp`. Store the result before you return it: `return dp[i] = Math.max(rob, skip);`");
        }
        if (all(dp, -1)) {
            return new Problem(3, "Every answer is right, but `dp` is still all -1. You fill the memo, but `f` never stores an answer in it.",
                    "So `f` still solves the same houses again and again. Store the result before you return it: `return dp[i] = Math.max(rob, skip);`");
        }
        int c = lastDifference(dp, right.dp());
        if (dp[c] == -1) {
            return new Problem(3, "`dp[" + c + "]` is still -1, but `f(" + c + ")` was asked.",
                    "Some calls return without storing. Store the result in `dp[i]` before every `return` that comes after the work.", c);
        }
        return new Problem(3, "`dp[" + c + "]` is " + dp[c] + ", but the most from house " + c + " to the end is " + right.dp()[c] + ".",
                "Store in `dp[i]` the same value that you return: `return dp[i] = Math.max(rob, skip);`", c);
    }

    private static Problem wrongAnswer(String source, int[] nums, int answer, HouseRobber right, int[] dp) {
        int best = right.answer();
        String houses = list(nums);
        String what = "For the houses " + houses + ", your answer is " + answer + ", but the most you can take is " + best + ".";
        int all = 0;
        int everySecond = 0;
        for (int k = 0; k < nums.length; k++) {
            all += nums[k];
            if (k % 2 == 0) everySecond += nums[k];
        }
        if (source.contains("Math.min(")) {
            return new Problem(2, what, "You return the smaller of rob and skip. The robber wants the most money, so use `Math.max`.");
        }
        if (answer == all) {
            return new Problem(1, "For the houses " + houses + ", your answer is " + answer + ": the money of every house. But you may not rob two neighbours.",
                    "After you rob house i, the next house you may rob is i + 2. Check that rob asks `f(nums, i + 2, dp)`, not `i + 1`.");
        }
        // The memo is in use, so its first wrong cell shows where the mistake is.
        if (dp != null && dp.length == nums.length && !all(dp, 0) && !all(dp, -1)) {
            int c = lastDifference(dp, right.dp());
            if (c >= 0) {
                return new Problem(3, what + " The first wrong cell, from the right, is `dp[" + c + "] = " + dp[c] + "`.",
                        "It should be the larger of rob = " + nums[c] + " + " + right.from(c + 2) + " = " + (nums[c] + right.from(c + 2))
                        + " and skip = " + right.from(c + 1) + ". So `dp[" + c + "]` is " + right.dp()[c] + ".", c);
            }
        }
        if (answer == everySecond) {
            return new Problem(2, what + " You rob houses 0, 2, 4 and so on. The best is " + robbedText(right) + ".",
                    "Your `f` always robs house i. Sometimes it is better to skip it. Also work out `skip = f(nums, i + 1, dp)`, and return the larger one.");
        }
        if (answer == nums[0] && source.contains("TODO step 1")) {
            return new Problem(1, what + " That is only the money of house 0.",
                    "Rob house i: take `nums[i]`, and add `f(nums, i + 2, dp)` for the houses after its neighbour.");
        }
        if (answer == 0 && dp != null && all(dp, 0) && !fillsMinusOne(source) && source.replaceAll("\\s+", "").contains("!=-1")) {
            return new Problem(3, what + " `dp` is all zeros.",
                    "`dp` starts with zeros, and you read it with `dp[i] != -1`. 0 isn't -1, so `f` thinks every house is solved, and returns 0. "
                    + "Fill `dp` with -1 in `rob`, before you call `f`.");
        }
        if (answer == -1) {
            return new Problem(3, what, "`f` returned a cell that is still -1, the mark for “not solved yet”. Return `dp[i]` only when it isn't -1.");
        }
        return new Problem(source.contains("TODO step 2") ? 1 : 2, what,
                "`f(i)` is the larger of two choices: rob = `nums[i] + f(nums, i + 2, dp)`, and skip = `f(nums, i + 1, dp)`.");
    }

    /** For a pasted output: what is right and what isn't, one finding per part. */
    public static List<OutputCheck.Finding> pasted(String output) {
        List<OutputCheck.Finding> found = new ArrayList<>();
        int[] nums = OutputCheck.row(output, "nums");
        if (nums == null || nums.length == 0) {
            found.add(new OutputCheck.Finding(0, false, "I can't find the `nums:` row. Paste everything your program prints, with the `nums:`, `dp:` and `answer:` rows.", "", -1));
            return found;
        }
        for (int x : nums) {
            if (x < 0) {
                found.add(new OutputCheck.Finding(0, false, "The `nums:` row has " + x + " in it. A house never has less than 0.", "", -1));
                return found;
            }
        }
        HouseRobber right = new HouseRobber(nums);
        int[] answer = OutputCheck.row(output, "answer");
        if (answer == null || answer.length != 1) {
            found.add(new OutputCheck.Finding(2, false, "I can't find the `answer:` line.", "", -1));
            return found;
        }
        if (answer[0] != right.answer()) {
            Problem p = wrongAnswer("", nums, answer[0], right, OutputCheck.row(output, "dp"));
            found.add(new OutputCheck.Finding(p.step, false, p.message, p.why, p.column));
            return found;
        }
        found.add(new OutputCheck.Finding(2, true, "The answer " + answer[0] + " is right.", "", -1));
        int[] dp = OutputCheck.row(output, "dp");
        if (dp == null || dp.length != nums.length) {
            found.add(new OutputCheck.Finding(3, false, "I can't find a `dp:` row with one value per house.", "", -1));
        } else if (Arrays.equals(dp, right.dp())) {
            found.add(new OutputCheck.Finding(3, true, "`dp` is right. You solved it.", "", -1));
        } else if (all(dp, 0) || all(dp, -1)) {
            found.add(new OutputCheck.Finding(3, false, "`dp` is still all " + dp[0] + ", so `f` remembers nothing. That is step 3.",
                    "Fill `dp` with -1 in `rob`, read it at the top of `f`, and store the result before you return it.", -1));
        } else {
            int c = lastDifference(dp, right.dp());
            found.add(new OutputCheck.Finding(3, false, "`dp[" + c + "]` is " + dp[c] + ", but the most from house " + c + " to the end is " + right.dp()[c] + ".",
                    "Store in `dp[i]` the same value that you return.", c));
        }
        return found;
    }

    /** The newest step the student wrote: the highest one whose TODO is gone. */
    private static int written(String source) {
        int latest = 0;
        for (int k = 0; k < HrCode.STEPS; k++) if (!source.contains("TODO step " + k)) latest = k;
        return latest;
    }

    private static boolean memoBeforeBase(String source) {
        String flat = source.replaceAll("\\s+", "");
        int base = flat.indexOf("if(i>=nums.length)");
        if (base < 0) base = flat.indexOf("if(i>nums.length-1)");
        int memo = flat.indexOf("if(dp[i]");
        return base >= 0 && memo >= 0 && memo < base;
    }

    private static boolean markIsZero(String source) {
        return source.replaceAll("\\s+", "").matches("(?s).*if\\(dp\\[i\\](!=|>)0\\).*");
    }

    private static boolean fillsMinusOne(String source) {
        return source.replaceAll("\\s+", "").matches("(?s).*Arrays\\.fill\\(dp,-1\\).*");
    }

    private static String robbedText(HouseRobber right) {
        boolean[] robbed = HrCode.robbed(right.dp(), right.nums());
        List<String> which = new ArrayList<>();
        for (int k = 0; k < robbed.length; k++) if (robbed[k]) which.add("" + k);
        String last = which.remove(which.size() - 1);
        return (which.isEmpty() ? "house " : "houses " + String.join(", ", which) + " and ") + last;
    }

    private static String stopped(String error) {
        return "Your program stopped with `" + name(error) + "`.";
    }

    /** "java.lang.ArithmeticException: / by zero" becomes "ArithmeticException". */
    private static String name(String error) {
        String type = error.split(":", 2)[0].trim();
        return type.substring(type.lastIndexOf('.') + 1);
    }

    private static String explain(String error) {
        if (error.contains("IndexOutOfBounds")) {
            return "An index is outside its array. Each call of `f` must move toward the end, with `i + 1` or `i + 2`, and stop with the base case before it reads `nums[i]`.";
        }
        if (error.contains("NegativeArraySize")) return "An array got a negative size. Create `dp` with `new int[nums.length]`.";
        return "";
    }

    private static String ended(Ending ending) {
        return switch (ending) {
            case TOO_SLOW -> "Your program was still running after 2 seconds, so I stopped it.";
            case TOO_DEEP -> "`f` keeps calling itself and never stops.";
            case TOO_MUCH_OUTPUT -> "Your program printed far too much, so I stopped it.";
            default -> "Your program stopped with an error.";
        };
    }

    private static String reason(Ending ending) {
        if (ending == Ending.TOO_DEEP) return "Each call must move toward the end: `i + 1` or `i + 2`, never `i` or `i - 1`. Past the last house, return 0.";
        return "Look for a call of `f` that never moves toward the end.";
    }

    private static String list(int[] a) {
        StringBuilder s = new StringBuilder();
        for (int x : a) s.append(s.length() == 0 ? "" : ", ").append(x);
        return s.toString();
    }

    private static boolean all(int[] a, int value) {
        for (int x : a) if (x != value) return false;
        return true;
    }

    /** The last index where the rows differ, or -1. The memo fills from the right, so that is the first mistake. */
    private static int lastDifference(int[] a, int[] b) {
        for (int k = a.length - 1; k >= 0; k--) if (a[k] != b[k]) return k;
        return -1;
    }
}
