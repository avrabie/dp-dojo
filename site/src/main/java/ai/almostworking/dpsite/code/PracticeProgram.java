package ai.almostworking.dpsite.code;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prepares whatever a student writes on the practice page, so that it can run. It accepts a normal class with main,
 * a main method without a class, and plain statements. The line numbers stay the same, so errors point to the right line.
 *
 * @param problem what to tell the student when the text can't be run, or an empty text
 */
public record PracticeProgram(String fileName, String source, String launcher, String problem) {
    public static final String LAUNCHER = "Launch_";
    /** The launcher prints this before an exception that main didn't catch. */
    public static final String EXCEPTION = "@exception ";
    private static final String OWN_CLASS = "Practice_";

    private static final Pattern PART = Pattern.compile("[{}]|\\b(?:class|interface|enum|record)\\s+(\\w+)|((?:\\w+\\s+)*)void\\s+main\\s*\\(([^)]*)\\)");

    public static PracticeProgram of(String text) {
        String code = withoutTextAndComments(text);
        if (code.isBlank()) return problem("Write some Java first, then press Run.");
        if (Pattern.compile("(?m)^\\s*package\\s").matcher(code).find()) return problem("Remove the `package` line. The code in this page has no package.");

        String type = null;
        String publicType = null;
        String mainType = null;
        String mainModifiers = "";
        String mainArguments = "";
        boolean mainAlone = false;
        int depth = 0;
        Matcher m = PART.matcher(code);
        while (m.find()) {
            if (m.group().equals("{")) {
                depth++;
            } else if (m.group().equals("}")) {
                depth--;
            } else if (m.group(1) != null) {
                if (depth > 0) continue;
                type = m.group(1);
                if (code.substring(0, m.start()).matches("(?s).*\\bpublic\\s+(?:(?:final|abstract|sealed|strictfp)\\s+)*")) publicType = type;
            } else if (mainType == null && !mainAlone && depth <= 1) {
                if (depth == 0) mainAlone = true;
                else mainType = type;
                mainModifiers = m.group(2);
                mainArguments = m.group(3).trim();
            }
        }

        String arguments = mainArguments.isEmpty() ? "()" : "(new String[0])";
        if (mainType != null) {
            String target = mainModifiers.contains("static") ? mainType : "new " + mainType + "()";
            return new PracticeProgram((publicType == null ? mainType : publicType) + ".java", text, launcher(target + ".main" + arguments), "");
        }
        if (mainAlone) return new PracticeProgram(OWN_CLASS + ".java", wrap(text, code, "public class " + OWN_CLASS + " { ", "\n}"), launcher("new " + OWN_CLASS + "().main" + arguments), "");
        if (type != null) return problem("Run needs a place to start. Add `public static void main(String[] args)` to your class.");
        return new PracticeProgram(OWN_CLASS + ".java", wrap(text, code, "public class " + OWN_CLASS + " { static void main() throws Exception { ", "\n}}"), launcher(OWN_CLASS + ".main()"), "");
    }

    private static PracticeProgram problem(String text) {
        return new PracticeProgram("", "", "", text);
    }

    private static String launcher(String call) {
        return "public class " + LAUNCHER + " {\n"
                + "    public static void main(String[] args) {\n"
                + "        try {\n"
                + "            " + call + ";\n"
                + "        } catch (Exception e) {\n"
                + "            System.out.println();\n"
                + "            System.out.println(\"" + EXCEPTION + "\" + e);\n"
                + "        }\n"
                + "    }\n"
                + "}\n";
    }

    /** Puts the code in a class. The student's imports stay in front of it, and everything stays on its own line. */
    private static String wrap(String text, String code, String before, String after) {
        int at = 0;
        Matcher imports = Pattern.compile("(?m)^\\s*import\\s[^;]*;").matcher(code);
        while (imports.find()) at = imports.end();
        return "import java.util.*; " + text.substring(0, at) + " " + before + text.substring(at) + after;
    }

    /** Replaces comments and texts with spaces, so that every character keeps its place. */
    static String withoutTextAndComments(String text) {
        StringBuilder s = new StringBuilder(text);
        int k = 0;
        while (k < text.length()) {
            int end = k + 1;
            if (text.startsWith("//", k)) {
                end = text.indexOf('\n', k);
            } else if (text.startsWith("/*", k)) {
                end = text.indexOf("*/", k + 2);
                if (end >= 0) end += 2;
            } else if (text.startsWith("\"\"\"", k)) {
                end = text.indexOf("\"\"\"", k + 3);
                if (end >= 0) end += 3;
            } else if (text.charAt(k) == '"' || text.charAt(k) == '\'') {
                while (end < text.length() && text.charAt(end) != text.charAt(k) && text.charAt(end) != '\n') end += text.charAt(end) == '\\' ? 2 : 1;
                end++;
            } else {
                k++;
                continue;
            }
            if (end < 0 || end > text.length()) end = text.length();
            for (int c = k; c < end; c++) if (text.charAt(c) != '\n') s.setCharAt(c, ' ');
            k = end;
        }
        return s.toString();
    }
}
