package ai.almostworking.dpsite.code;

import java.util.Set;
import java.util.function.BiConsumer;

/** Splits Java code into parts to colour. It only needs to look right, so it doesn't parse. */
public final class Highlighter {
    private static final Set<String> KEYWORDS = Set.of("abstract", "boolean", "break", "case", "catch", "char", "class", "continue",
            "default", "do", "double", "else", "enum", "extends", "false", "final", "finally", "float", "for", "if", "implements",
            "import", "instanceof", "int", "interface", "long", "new", "null", "package", "private", "protected", "public", "record",
            "return", "static", "super", "switch", "this", "throw", "throws", "true", "try", "var", "void", "while");

    private Highlighter() { }

    /** Calls sink with a css class (empty for plain text) and the text, for every part in order. */
    public static void split(String code, BiConsumer<String, String> sink) {
        int n = code.length();
        int plain = 0;
        int k = 0;
        while (k < n) {
            char c = code.charAt(k);
            int end = k;
            String kind = "";
            if (code.startsWith("//", k)) {
                end = code.indexOf('\n', k);
                if (end < 0) end = n;
                kind = code.startsWith("// TODO", k) ? "todo" : "comment";
            } else if (code.startsWith("/*", k)) {
                end = code.indexOf("*/", k + 2);
                end = end < 0 ? n : end + 2;
                kind = "comment";
            } else if (c == '"' || c == '\'') {
                end = k + 1;
                while (end < n && code.charAt(end) != c && code.charAt(end) != '\n') end += code.charAt(end) == '\\' ? 2 : 1;
                end = Math.min(n, end + 1);
                kind = "string";
            } else if (Character.isJavaIdentifierStart(c)) {
                end = k + 1;
                while (end < n && Character.isJavaIdentifierPart(code.charAt(end))) end++;
                if (KEYWORDS.contains(code.substring(k, end))) kind = "keyword";
            } else if (c >= '0' && c <= '9') {
                end = k + 1;
                while (end < n && Character.isLetterOrDigit(code.charAt(end))) end++;
                kind = "number";
            }
            if (end == k) end = k + 1;
            if (!kind.isEmpty()) {
                if (plain < k) sink.accept("", code.substring(plain, k));
                sink.accept(kind, code.substring(k, end));
                plain = end;
            }
            k = end;
        }
        if (plain < n) sink.accept("", code.substring(plain));
    }
}
