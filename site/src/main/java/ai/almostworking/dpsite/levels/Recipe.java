package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A lesson for the code panel, written as data: the program with its steps, the calls that Run tries, and the mistakes
 * it can explain. The rest is the same in every lesson and lives here: the Run class, reading its output, and the
 * messages about the memo. RecipeTest checks every recipe in Lessons, so a new lesson needs no test of its own.
 *
 * <p>In the program, a line can start with a mark: "todo1|" shows it until step 1 is solved, "done1|" shows it from
 * then on, and "done1 todo2|" means both. The memo, if there is one, is always the last step.
 */
public final class Recipe implements CodeLesson {
    /** Run makes this call and expects this answer. The why is the hint when no mistake fits. */
    record Call(int step, String call, String answer, String about, String why, String[] known) {
        Call(int step, String call, String answer, String about, String why) { this(step, call, answer, about, why, null); }
    }

    /** Replacing from by to in the solved program is a mistake of this step. The pattern finds it in code without spaces. */
    record Mistake(int step, String from, String to, Pattern sign, String why) { }

    private record Problem(int step, String message, String why) { }

    private static final Pattern MARK = Pattern.compile("((?:(?:todo|done)\\d ?)+)\\|(.*)");
    private static final Pattern READ = Pattern.compile("(\\w+)((?:\\[[^\\[\\]]+\\])+)");

    private final String key;
    private final String title;
    private final int steps;
    private final String program;
    private final List<Call> probes = new ArrayList<>();
    private final List<Call> cases = new ArrayList<>();
    private final List<Call> larges = new ArrayList<>();
    private final List<Mistake> mistakes = new ArrayList<>();
    private final Map<Integer, String> before = new HashMap<>();
    private FormulaMaker formula;
    private String memo;
    private String whole;
    private String elsewhere = "To check it, submit it on LeetCode.";

    /** The key is the file name of the lesson's page. */
    public Recipe(String key, String title, int steps, String program) {
        this.key = key;
        this.title = title;
        this.steps = steps;
        this.program = program;
    }

    /** Asks a helper directly, such as "f(3, 7, 2, 6)", so that a mistake shows in its own step. "about" starts the message: "On the goal". */
    public Recipe probe(int step, String call, Object answer, String about, String why) {
        probes.add(new Call(step, call, "" + answer, about, why));
        return this;
    }

    /**
     * Checks the recurrence alone, before the program has any stop. Run makes this call, but the calls inside it get the
     * known answers: "f(3, 7, 0, 1)", 21, "f(3, 7, 1, 0)", 7. Any other call inside it is a mistake.
     */
    public Recipe trust(int step, String call, Object answer, String why, Object... known) {
        String[] texts = new String[known.length];
        for (int k = 0; k < known.length; k++) texts[k] = "" + known[k];
        probes.add(new Call(step, call, "" + answer, "", why, texts));
        return this;
    }

    /** Calls the main method, such as "uniquePaths(3, 7)". The example of the page comes first. */
    public Recipe solves(String call, Object answer) {
        cases.add(new Call(0, call, "" + answer, "", ""));
        return this;
    }

    /** What is said when the answer is wrong and no mistake fits. */
    public Recipe otherwise(String why) {
        cases.add(new Call(-1, "", "", "", why));
        return this;
    }

    /**
     * Makes the last step a memo.
     * @param fresh an empty memo for the example of the page, such as "new int[3][7]"
     * @param call  the first call of the example without the memo, such as "f(3, 7, 0, 0)". The page shows its memo
     */
    public Recipe memo(String fresh, String call) {
        memo = fresh;
        whole = call;
        return this;
    }

    /** A call that is too slow without a memo: it needs more than a billion calls. "about" names it: "a grid of 17 by 18". */
    public Recipe large(String call, Object answer, String about, String why) {
        larges.add(new Call(steps - 1, call, "" + answer, about, why));
        return this;
    }

    /** Where the student makes the formula, before writing any code. */
    public Recipe formula(FormulaMaker maker) {
        formula = maker;
        return this;
    }

    public FormulaMaker formula() { return formula; }

    /** The answer for the example of the page. */
    String answer() { return cases.get(0).answer; }

    public Recipe mistake(int step, String from, String to, String sign, String why) {
        mistakes.add(new Mistake(step, from, to, Pattern.compile(sign), why));
        return this;
    }

    /** Said when the steps before this one are right. It ends before "Now do step N". */
    public Recipe before(int step, String text) {
        before.put(step, text.strip() + " ");
        return this;
    }

    /** For problems that aren't on LeetCode. */
    public Recipe elsewhere(String text) {
        elsewhere = text;
        return this;
    }

    @Override public String key() { return key; }
    @Override public String className() { return "Solution"; }
    @Override public String title() { return title; }
    @Override public int steps() { return steps; }
    @Override public String beforeStep(int step) { return before.getOrDefault(step, ""); }
    @Override public String checkElsewhere() { return elsewhere; }
    @Override public Picture picture(Report report) { return null; }

    @Override
    public String signature() {
        String name = cases.get(0).call.split("\\(", 2)[0];
        for (String line : solvedUpTo(0).split("\n")) if (line.contains(" " + name + "(") && line.endsWith("{")) return line.replace("{", "").strip();
        throw new IllegalStateException("The program has no method " + name);
    }

    @Override
    public String solvedUpTo(int solved) {
        StringBuilder s = new StringBuilder();
        for (String line : program.split("\n")) {
            Matcher m = MARK.matcher(line);
            if (!m.matches()) {
                s.append(line).append("\n");
                continue;
            }
            boolean shown = true;
            for (String mark : m.group(1).trim().split(" ")) shown &= mark.startsWith("todo") == (solved <= mark.charAt(4) - '0');
            if (shown) s.append(m.group(2)).append("\n");
        }
        return s.toString();
    }

    List<Mistake> mistakes() { return mistakes; }
    List<Call> probes() { return probes; }
    List<Call> larges() { return larges; }
    boolean hasMemo() { return memo != null; }

    // ---- The Run class

    @Override
    public String runner(String source) {
        String flat = RunMarks.flat(source);
        StringBuilder body = new StringBuilder();
        StringBuilder trusts = new StringBuilder();
        for (int k = 0; k < probes.size(); k++) {
            String call = asked(probes.get(k), flat);
            if (call == null) continue;
            if (probes.get(k).known == null) {
                body.append(attempt("probe " + k, call));
            } else {
                body.append(RunMarks.attempt("\"@probe " + k + " \" + new Trust" + k + "()." + call, "@error probe " + k + " "));
                trusts.append(trust(k, flat));
            }
        }
        for (int k = 0; k < cases.size(); k++) if (cases.get(k).step == 0) body.append(attempt("case " + k, cases.get(k).call));
        String type = memo == null ? null : memoType(whole, flat);
        if (type != null && type.contains("[")) {
            body.append("        ").append(type).append(" memo = memo();\n")
                    .append(RunMarks.attempt("\"@memo \" + new Solution()." + asked(whole, flat, "memo") + " + \" \" + java.util.Arrays.deepToString(new Object[] {memo})", "@memoerror "));
        }
        if (triesMemo(flat)) for (int k = 0; k < larges.size(); k++) body.append(quietAttempt("large " + k, larges.get(k).call));
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n    public static void main(String[] args) {\n" + body
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            Solution." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n" + (type == null ? "" : freshMemo(type, RunMarks.fillsMinusOne(flat))) + "}\n" + trusts;
    }

    private static String attempt(String mark, String call) {
        return RunMarks.attempt("\"@" + mark + " \" + new Solution()." + call, "@error " + mark + " ");
    }

    /** Like attempt, but the student's own printing is thrown away. Who prints the memo would print far too much for a large example. */
    private static String quietAttempt(String mark, String call) {
        return "        {\n            java.io.PrintStream screen = System.out;\n            String said;\n"
                + "            System.setOut(new java.io.PrintStream(new java.io.OutputStream() {\n"
                + "                @Override public void write(int b) { }\n"
                + "                @Override public void write(byte[] b, int from, int count) { }\n            }));\n"
                + "            try {\n                said = \"@" + mark + " \" + new Solution()." + call + ";\n"
                + "            } catch (RuntimeException e) {\n                said = \"@error " + mark + " \" + e;\n            }\n"
                + "            System.setOut(screen);\n            System.out.println(said);\n        }\n";
    }

    /** A Solution whose f answers only the first call itself. The calls inside it get the known answers. */
    private String trust(int k, String flat) {
        Call c = probes.get(k);
        String name = c.call.substring(0, c.call.indexOf('('));
        Matcher m = declaration(name, flat);
        if (!m.find()) throw new IllegalStateException(name);
        List<String> given = arguments(c.call);
        String memoType = parameters(c.call, flat).size() > given.size() ? memoType(c.call, flat) : null;
        StringBuilder declared = new StringBuilder();
        StringBuilder passed = new StringBuilder();
        StringBuilder asked = new StringBuilder("\"\"");
        for (int a = 0; a < given.size(); a++) {
            // The student's own names don't matter, but the types must be the same
            String type = split(m.group(4)).get(a).replaceFirst("^final", "").replaceAll("^(int|long|boolean|char|String)((?:\\[\\])*).*?((?:\\[\\])*)$", "$1$2$3");
            declared.append(a == 0 ? "" : ", ").append(type).append(" p").append(a);
            passed.append(a == 0 ? "" : ", ").append("p").append(a);
            if (!type.contains("[")) asked.append(asked.length() == 2 ? "" : " + \", \"").append(" + p").append(a);
        }
        if (memoType != null) {
            declared.append(", ").append(memoType).append(" memo");
            passed.append(", memo");
        }
        StringBuilder s = new StringBuilder("\nclass Trust" + k + " extends Solution {\n    boolean inside;\n\n    @Override public " + m.group(3) + " " + name + "(" + declared + ") {\n"
                + "        if (!inside) {\n            inside = true;\n            return super." + name + "(" + passed + ");\n        }\n        String asked = " + asked + ";\n");
        for (int a = 0; a < c.known.length; a += 2) {
            s.append("        if (asked.equals(\"").append(plainArguments(c.known[a])).append("\")) return ").append(c.known[a + 1]).append(";\n");
        }
        return s.append("        throw new IllegalStateException(\"asked \" + asked);\n    }\n}\n").toString();
    }

    private static List<String> arguments(String call) {
        return split(call.substring(call.indexOf('(') + 1, call.length() - 1));
    }

    /** The arguments without the arrays, as the Trust class prints them: a string has no quotes. */
    private static String plainArguments(String call) {
        StringBuilder s = new StringBuilder();
        for (String a : arguments(call)) if (!a.strip().startsWith("new ")) s.append(s.length() == 0 ? "" : ", ").append(a.strip().replace("\"", ""));
        return s.toString();
    }

    /** The probe as code, or null when Run can't make it. A static method can't be replaced, so its recurrence isn't checked alone. */
    private String asked(Call c, String flat) {
        if (c.known != null) {
            Matcher m = declaration(c.call.substring(0, c.call.indexOf('(')), flat);
            if (!m.find() || m.group(2) != null) return null;
        }
        return asked(c.call, flat, "memo()");
    }

    /** The call as the student's method wants it, with a memo or without, or null when Run can't call it. */
    private String asked(String call, String flat, String memoArgument) {
        List<String> parameters = parameters(call, flat);
        if (parameters == null) return null;
        int given = split(call.substring(call.indexOf('(') + 1, call.length() - 1)).size();
        if (parameters.size() == given) return call;
        return memoType(call, flat) == null ? null : call.substring(0, call.length() - 1) + ", " + memoArgument + ")";
    }

    /** The type of the memo that the student added as the last parameter, or null. */
    private String memoType(String call, String flat) {
        List<String> parameters = parameters(call, flat);
        int given = split(call.substring(call.indexOf('(') + 1, call.length() - 1)).size();
        if (memo == null || parameters == null || parameters.size() != given + 1) return null;
        String last = parameters.get(given);
        Matcher map = Pattern.compile("(?:final)?((?:Hash)?Map<.*>)\\w+").matcher(last);
        if (map.matches()) return "java.util." + map.group(1);
        Matcher array = Pattern.compile("(?:final)?(int|long|Integer|Long|boolean|Boolean)((?:\\[\\])*)\\w+?((?:\\[\\])*)").matcher(last);
        if (!array.matches()) return null;
        String brackets = array.group(2) + array.group(3);
        return brackets.length() / 2 == memo.split("\\[", -1).length - 1 ? array.group(1) + brackets : null;
    }

    private String freshMemo(String type, boolean minusOne) {
        String create = type.contains("[") ? "new " + type.replaceAll("\\[.*", "") + memo.substring(memo.indexOf('[')) : "new java.util.HashMap<>()";
        StringBuilder s = new StringBuilder("\n    static " + type + " memo() {\n        " + type + " memo = " + create + ";\n");
        String base = type.replaceAll("\\[.*", "");
        if (minusOne && (base.equals("int") || base.equals("long"))) {
            int depth = type.split("\\[", -1).length - 1;
            String row = "memo";
            for (int d = 1; d < depth; d++) {
                s.append("        for (").append(base).append("[]".repeat(depth - d)).append(" row").append(d).append(" : ").append(row).append(")\n");
                row = "row" + d;
            }
            s.append("        java.util.Arrays.fill(").append(row).append(", -1);\n");
        }
        return s.append("        return memo;\n    }\n").toString();
    }

    /** The parameters of the student's method, or null when it is missing or private. */
    private static List<String> parameters(String call, String flat) {
        String name = call.substring(0, call.indexOf('('));
        Matcher m = declaration(name, flat);
        return m.find() && m.group(1) == null ? split(m.group(4)) : null;
    }

    private static Matcher declaration(String name, String flat) {
        return Pattern.compile("(private)?(static)?(int|long|boolean|String|double)" + name + "\\(([^()]*)\\)\\{").matcher(flat);
    }

    /** Splits at the commas that aren't inside brackets. */
    private static List<String> split(String list) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int k = 0; k < list.length(); k++) {
            char c = list.charAt(k);
            if ("({[<".indexOf(c) >= 0) depth++;
            else if (")}]>".indexOf(c) >= 0) depth--;
            else if (c == ',' && depth == 0) {
                parts.add(list.substring(start, k));
                start = k + 1;
            }
        }
        if (!list.isBlank()) parts.add(list.substring(start));
        return parts;
    }

    // ---- The check

    @Override
    public Report check(String source, String output, Ending ending) {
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
        if (p != null) return report(p.step, p.message, p.why, console);
        return report(steps, "Every step is right" + (larges.isEmpty() ? "" : ", even for " + larges.get(0).about) + "." + shownMemo(output), "", console);
    }

    private static Report report(int step, String message, String why, String console) {
        return new Report(step, message, why, new int[0], new int[][] {}, -1, null, console);
    }

    private String shownMemo(String output) {
        String line = RunMarks.after(output, "@memo ");
        if (line == null) return "";
        String cells = line.substring(line.indexOf("[") + 1, line.length() - 1);
        boolean rows = cells.startsWith("[[");
        if (rows) cells = cells.substring(1, cells.length() - 1);
        return (rows ? " Your memo, row by row: `" : " Your memo: `") + cells.replace("], [", "]`, `[") + "`."
                + (cells.contains("-1") || cells.contains("null") ? " Where you still see " + (cells.contains("null") ? "null" : "-1") + ", nothing was stored: a stop answered first, or nobody asked." : "");
    }

    private Problem problem(String flat, String output, Ending ending) {
        boolean tries = triesMemo(flat);
        for (int k = 0; k < probes.size(); k++) {
            Call c = probes.get(k);
            if (asked(c, flat) == null) continue;
            if (c.known != null) {
                Problem p = recurrence(k, flat, output);
                if (p != null) return p;
                continue;
            }
            String said = c.about + ", `" + shown(c.call) + "` ";
            String error = RunMarks.after(output, "@error probe " + k + " ");
            if (error != null) {
                // Without the memo in the code, an error comes from the step itself
                boolean early = tries && error.contains("IndexOutOfBounds");
                return new Problem(early ? steps - 1 : c.step, said + "stopped with `" + RunMarks.name(error) + "`.",
                        early ? "The memo has no place there. Write the stops first, and read the memo after them." : why(c.step, flat, c.why));
            }
            String value = RunMarks.after(output, "@probe " + k + " ");
            if (value == null) return new Problem(c.step, said + (ending == Ending.CRASHED ? "stopped with an error." : "never stops."), why(c.step, flat, c.why));
            if (!value.equals(c.answer)) {
                String why = tries ? memoWhy(flat, value) : null;
                if (why != null) return new Problem(steps - 1, said + "returns " + value + ", but it must be " + c.answer + ".", why);
                return new Problem(c.step, said + "returns " + value + ", but it must be " + c.answer + ".", why(c.step, flat, c.why));
            }
        }

        int step = memo == null ? steps - 1 : tries ? steps - 1 : steps - 2;
        String fallback = "";
        for (Call c : cases) if (c.step < 0) fallback = c.why;
        for (int k = 0; k < cases.size(); k++) {
            Call c = cases.get(k);
            if (c.step < 0) continue;
            String error = RunMarks.after(output, "@error case " + k + " ");
            if (error != null) {
                String why = error.contains("NullPointer") && tries ? "The memo was never created. Create it before the first call, and pass it on."
                        : error.contains("IndexOutOfBounds") ? "An index is outside its array. Check the stops before you read anything." : fallback;
                return new Problem(step, "`" + shown(c.call) + "` stopped with `" + RunMarks.name(error) + "`.", why(step, flat, why));
            }
            String value = RunMarks.after(output, "@case " + k + " ");
            if (value == null) return new Problem(step, RunMarks.ended(ending), ending == Ending.TOO_MUCH_OUTPUT ? "Print less, because the method is called very often." : why(step, flat, fallback));
            if (!value.equals(c.answer)) {
                String why = tries ? memoWhy(flat, value) : null;
                return new Problem(step, "`" + shown(c.call) + "` returns " + value + ", but it must be " + c.answer + ".", why != null ? why : why(step, flat, why(steps - 2, flat, fallback)));
            }
        }
        if (memo == null) return null;

        if (!tries) return new Problem(steps - 1, "Every answer is right, but the same questions are answered again and again.", "");
        for (int k = 0; k < larges.size(); k++) {
            Call c = larges.get(k);
            String value = RunMarks.after(output, "@large " + k + " ");
            if (value == null) {
                String error = RunMarks.after(output, "@error large " + k + " ");
                if (error != null) return new Problem(steps - 1, "The small examples are right, but " + c.about + " stopped with `" + RunMarks.name(error) + "`.", "");
                String why = k > 0 ? c.why
                        : !flat.matches(".*\\w\\]=[^=].*") && !flat.contains(".put(") ? "You never write in the memo. Store the result before you return it."
                        : "You store answers but don’t use them. Look in the memo before you call again, and pass the same memo to every call.";
                return new Problem(steps - 1, "The small examples are right, but " + c.about + " takes too long. The memo doesn’t help yet.", why);
            }
            if (!value.equals(c.answer)) return new Problem(steps - 1, "The small examples are right, but for " + c.about + " you return " + value + ", not " + c.answer + ".", k > 0 ? c.why : "Store in the memo the same value that you return.");
        }
        return null;
    }

    /** The recurrence alone: which smaller answers it asks for, and what it makes of them. */
    private Problem recurrence(int k, String flat, String output) {
        Call c = probes.get(k);
        String call = "`" + shown(c.call) + "`";
        StringBuilder known = new StringBuilder("Suppose ");
        for (int a = 0; a < c.known.length; a += 2) known.append(a == 0 ? "" : " and ").append("`").append(shown(c.known[a])).append("` is ").append(c.known[a + 1]);
        String error = RunMarks.after(output, "@error probe " + k + " ");
        if (error != null) {
            int asked = error.indexOf("IllegalStateException: asked ");
            if (asked < 0) return new Problem(c.step, call + " stopped with `" + RunMarks.name(error) + "`.", why(c.step, flat, c.why));
            String name = c.call.substring(0, c.call.indexOf('('));
            return new Problem(c.step, call + " asks about the place `" + name + "(" + error.substring(asked + 29) + ")`. That isn’t one of its possibilities.", why(c.step, flat, c.why));
        }
        String value = RunMarks.after(output, "@probe " + k + " ");
        if (value == null) return new Problem(c.step, call + " never stops.", why(c.step, flat, c.why));
        if (value.equals(c.answer)) return null;
        return new Problem(c.step, known + ". Then " + call + " must be " + c.answer + ", but yours is " + value + ".", why(c.step, flat, c.why));
    }

    /** What went wrong with the mark for "not solved yet", or null. */
    private static String memoWhy(String flat, String value) {
        if (value.equals("0") && flat.contains("!=-1") && !RunMarks.fillsMinusOne(flat)) return "The memo starts with zeros, and 0 isn’t -1, so every place looks solved already. Fill it with -1 first.";
        if (value.equals("-1") && flat.contains("==-1")) return "You returned a -1, the mark for “not solved yet”. Return what is in the memo only when it isn’t -1.";
        return null;
    }

    private String why(int step, String flat, String otherwise) {
        for (Mistake m : mistakes) if (m.step == step && m.sign.matcher(flat).find()) return m.why;
        return otherwise;
    }

    /** "rob(new int[] {2, 7})" is easier to read as "rob({2, 7})". */
    private static String shown(String call) {
        return call.replaceAll("new \\w+(\\[\\])+ \\{", "{");
    }

    /** True when the program reads more arrays than the solution without a memo does, or uses a map. */
    boolean triesMemo(String flat) {
        return memo != null && (arrays(flat).size() > arrays(RunMarks.flat(solvedUpTo(steps - 1))).size() || RunMarks.usesMap(flat));
    }

    private static Set<String> arrays(String flat) {
        Set<String> names = new HashSet<>();
        Matcher m = READ.matcher(flat);
        while (m.find()) if (!m.group(1).matches(".*new(int|long|boolean|Integer|Long|Boolean|String|char)")) names.add(m.group(1).replaceFirst("^return", ""));
        return names;
    }
}
