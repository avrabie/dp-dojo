package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.RunCheck.Ending;

/**
 * Helpers for lessons whose Run class prints one line per call. Every line starts with a mark, such as "@ways 5 ",
 * and the check looks for that mark.
 */
final class RunMarks {
    private RunMarks() { }

    /** Java code that prints an expression, or the exception that it throws after the error mark. */
    static String attempt(String print, String error) {
        return "        try {\n            System.out.println(" + print + ");\n"
                + "        } catch (RuntimeException e) {\n            System.out.println(\"" + error + "\" + e);\n        }\n";
    }

    /** The rest of the line that starts with this mark, or null. */
    static String after(String output, String mark) {
        for (String line : output.split("\n")) if (line.startsWith(mark)) return line.substring(mark.length()).trim();
        return null;
    }

    /** The code without comments and spaces. */
    static String flat(String source) {
        return source.replaceAll("//[^\n]*", "").replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("\\s+", "");
    }

    static boolean fillsMinusOne(String flat) {
        return flat.matches(".*fill\\(\\w+,-1\\).*");
    }

    /** "java.lang.ArithmeticException: / by zero" becomes "ArithmeticException". */
    static String name(String error) {
        String type = error.split(":", 2)[0].trim();
        return type.substring(type.lastIndexOf('.') + 1);
    }

    static String ended(Ending ending) {
        return switch (ending) {
            case TOO_SLOW -> "Your program was still running after 2 seconds, so I stopped it.";
            case TOO_DEEP -> "`f` keeps calling itself and never stops.";
            case TOO_MUCH_OUTPUT -> "Your program printed far too much, so I stopped it.";
            default -> "Your program stopped with an error.";
        };
    }
}
