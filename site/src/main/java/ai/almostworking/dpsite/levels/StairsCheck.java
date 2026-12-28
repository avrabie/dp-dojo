package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;

/**
 * Looks at what the student's Climbing Stairs printed in the browser, and finds the first step that isn't right yet.
 * Each message says what is wrong first. The likely reason comes second, and the page keeps it back as a hint.
 */
public final class StairsCheck {
    private record Problem(int step, String message, String why) { }

    private StairsCheck() { }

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
        String memo = after(output, "@memo ");
        String shown = memo == null ? "" : " Your `dp` for " + StairsCode.CLOSE + " steps is `" + memo.substring(memo.indexOf('[')) + "`. Read it from the right.";
        return new Report(StairsCode.STEPS, "Every step is right, even for " + StairsCode.MANY + " steps." + shown, "", new int[0], rows, -1, null, console);
    }

    private static Problem problem(String source, String output, Ending ending) {
        String flat = flat(source);
        int top = StairsCode.CLOSE;
        for (int i = top; i <= top + 1; i++) {
            boolean onTop = i == top;
            String error = after(output, "@ferror " + i + " ");
            if (error != null) {
                String message = "With " + top + " steps, `f` stopped with `" + name(error) + "` on step " + i + ".";
                return triesMemo(source)
                        ? new Problem(2, message, "`dp` has no cell " + i + ". Check `n == i` and `i > n` first, and read `dp[i]` after that.")
                        : new Problem(0, message, onTop ? "On the top, return 1 at once." : "Past the top, return 0 at once.");
            }
            String value = after(output, "@f " + i + " ");
            if (value == null && ending != Ending.FINISHED && !output.contains("@ways ")) {
                return new Problem(0, onTop ? "On the top, `f` doesn't stop. It keeps climbing." : "`f` stops on the top, but not past it. From one step below, 2 steps jump over the top.",
                        onTop ? "When `n == i` you have arrived. Return 1, without calling `f` again." : "When `i > n`, return 0, without calling `f` again.");
            }
            if (value != null && !value.equals(onTop ? "1" : "0")) {
                return new Problem(0, "With " + top + " steps, `f` returns " + value + " on step " + i + (onTop ? ". That is the top, so it must return 1." : ". That is too far, so it must return 0."),
                        onTop ? "You arrived, and that is one way: when `n == i`, return 1." : "Overshooting isn't allowed, so it is no way at all: when `i > n`, return 0.");
            }
        }

        // Until step 1 is written, f returns 0 everywhere, so the output can't show that the second line is missing.
        if (source.contains("TODO step 1") && !flat.matches(".*(i>|<i|n<|>n).*")) {
            return new Problem(0, "`f` stops on the top. But what happens past it?", "Overshooting isn't allowed, so it is no way at all: when `i > n`, return 0.");
        }

        int step = triesMemo(source) ? 2 : 1;
        for (int n : StairsCode.CASES) {
            String error = after(output, "@error " + n + " ");
            if (error != null) {
                return new Problem(step, "For " + steps(n) + ", your program stopped with `" + name(error) + "`.",
                        error.contains("IndexOutOfBounds") ? "An index is outside `dp`. It needs the cells 0 to n - 1, and `f` must check `n == i` and `i > n` before it reads `dp[i]`."
                                : error.contains("NullPointer") ? "`dp` was never created. Use `new int[n]` in `climbStairs`, and give it to `f`." : "");
            }
            String value = after(output, "@ways " + n + " ");
            if (value == null) {
                return new Problem(step, ended(ending), ending == Ending.TOO_MUCH_OUTPUT ? "Print less inside `f`, because it is called very often."
                        : "Each call must move up: `i + 1` or `i + 2`, never `i` alone.");
            }
            if (!value.equals("" + ways(n))) return wrong(source, flat, n, value);
        }

        if (!triesMemo(source)) return new Problem(2, "Every answer is right, but `f` counts the same steps again and again.", "");
        String many = after(output, "@ways " + StairsCode.MANY + " ");
        if (many == null) {
            String why = !flat.matches(".*\\w+\\[i\\]=[^=].*") ? "`f` never writes in `dp`. Store the result before you return it: `return dp[i] = f(n, i + 1, dp) + f(n, i + 2, dp);`"
                    : flat.matches(".*newint\\[.*newint\\[.*") ? "You create a new `dp` more than once. Create it once, in `climbStairs`, and pass the same one to every call."
                    : "`f` stores answers but doesn't use them. Before you add, check: `if (dp[i] != -1) return dp[i];`";
            return new Problem(2, "Every small answer is right, but " + StairsCode.MANY + " steps take too long. The memo doesn't help yet.", why);
        }
        if (!many.equals("" + ways(StairsCode.MANY))) {
            return new Problem(2, "The small answers are right, but for " + StairsCode.MANY + " steps you return " + many + " instead of " + ways(StairsCode.MANY) + ".",
                    "Store in `dp[i]` the same value that you return.");
        }
        return null;
    }

    private static Problem wrong(String source, String flat, int n, String value) {
        String message = "For " + steps(n) + ", your answer is " + value + ", but there " + (ways(n) == 1 ? "is 1 way" : "are " + ways(n) + " ways") + ".";
        if (triesMemo(source)) {
            if (value.equals("0") && flat.contains("!=-1") && !fillsMinusOne(flat)) {
                return new Problem(2, message, "`dp` starts with zeros, and 0 isn't -1, so `f` thinks every step is already counted. Fill `dp` with -1 before you call `f`.");
            }
            if (value.equals("-1")) return new Problem(2, message, "`f` returned a cell that is still -1, the mark for “not counted yet”. Return `dp[i]` only when it isn't -1.");
        }
        String why;
        if (flat.contains("Math.max(") || flat.contains("Math.min(")) why = "We count all the ways, so add the two calls with `+`.";
        else if (!flat.contains("i+2")) why = "You can also take 2 steps. Add the ways from `i + 2`.";
        else if (!flat.contains("i+1")) why = "You can also take 1 step. Add the ways from `i + 1`.";
        else why = "The ways from step i are the ways from `i + 1` plus the ways from `i + 2`. Add nothing else.";
        return new Problem(1, message, why);
    }

    /** True when the program looks into an array or a map. Then Run also tries many steps. */
    static boolean triesMemo(String source) {
        return flat(source).matches(".*(\\w\\[i\\]|containsKey\\(|computeIfAbsent\\(|\\.get\\().*");
    }

    static boolean fillsMinusOne(String flat) {
        return flat.matches(".*fill\\(\\w+,-1\\).*");
    }

    /** The code without comments and spaces. */
    static String flat(String source) {
        return source.replaceAll("//[^\n]*", "").replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("\\s+", "");
    }

    static int ways(int n) {
        int now = 1;
        int before = 0;
        for (int i = 0; i < n; i++) {
            int next = now + before;
            before = now;
            now = next;
        }
        return now;
    }

    /** The rest of the line that starts with this mark, or null. */
    private static String after(String output, String mark) {
        for (String line : output.split("\n")) if (line.startsWith(mark)) return line.substring(mark.length()).trim();
        return null;
    }

    private static String steps(int n) {
        return n == 1 ? "1 step" : n + " steps";
    }

    /** "java.lang.ArithmeticException: / by zero" becomes "ArithmeticException". */
    private static String name(String error) {
        String type = error.split(":", 2)[0].trim();
        return type.substring(type.lastIndexOf('.') + 1);
    }

    private static String ended(Ending ending) {
        return switch (ending) {
            case TOO_SLOW -> "Your program was still running after 2 seconds, so I stopped it.";
            case TOO_DEEP -> "`f` keeps calling itself and never stops.";
            case TOO_MUCH_OUTPUT -> "Your program printed far too much, so I stopped it.";
            default -> "Your program stopped with an error.";
        };
    }
}
