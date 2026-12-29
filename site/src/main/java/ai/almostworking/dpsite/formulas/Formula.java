package ai.almostworking.dpsite.formulas;

import java.util.ArrayList;
import java.util.List;

/**
 * One recurrence, and what is different from the one it comes from.
 *
 * @param change what you change in the parent, as a short order: "Count instead of choosing"
 * @param asks   what f means, as a full sentence
 * @param lines  the formula. Parts are separated by spaces, and the part that combines the answers starts with a !
 */
public record Formula(String id, String parent, int level, String name, String change, String asks, List<String> lines,
                      String stop, String why, String example, Model model, String code, List<Problem> problems) {

    /** @param page the lesson on this site, or empty. @param url the address on LeetCode, or empty for a classic problem. */
    public record Problem(String number, String title, String slug, String note, String page) {
        public String url() {
            return slug.isEmpty() ? "" : "https://leetcode.com/problems/" + slug + "/";
        }
    }

    /** A part of a formula to draw. Its kind is a css class. */
    public record Part(String text, String kind, boolean changed) { }

    /** Splits every line in parts, and marks the parts that are not in the other formula. The other one can be null. */
    public static List<List<Part>> parts(Formula f, Formula other) {
        List<String> mine = words(f);
        boolean[] same = new boolean[mine.size()];
        if (other != null) markSame(mine, words(other), same);
        List<List<Part>> all = new ArrayList<>();
        int k = 0;
        for (String line : f.lines) {
            List<Part> parts = new ArrayList<>();
            for (String word : line.split(" ")) {
                String text = word.startsWith("!") ? word.substring(1) : word;
                String kind = kind(word, parts.isEmpty() || parts.size() == 1 && parts.get(0).kind.equals("when"));
                boolean changed = other != null && !same[k++] && !kind.equals("plain");
                // A call stays on one line. Only the longer words around it may break
                parts.add(new Part(text.replace('~', kind.equals("smaller") ? '\u00a0' : ' '), kind, changed));
            }
            all.add(parts);
        }
        return all;
    }

    private static List<String> words(Formula f) {
        List<String> all = new ArrayList<>();
        for (String line : f.lines) for (String word : line.split(" ")) all.add(word.replace("!", ""));
        return all;
    }

    private static String kind(String word, boolean first) {
        if (word.startsWith("!")) return "combine";
        if (word.endsWith(":")) return "when";
        if (word.startsWith("f(") || word.startsWith("−f(") || word.startsWith("solve(")) return first ? "whole" : "smaller";
        if (word.equals("=") || word.equals("+") || word.equals(",") || word.equals(")")) return "plain";
        return "gain";
    }

    /** The longest common subsequence of level 6: whatever is not in it was changed. */
    private static void markSame(List<String> a, List<String> b, boolean[] same) {
        int[][] f = new int[a.size() + 1][b.size() + 1];
        for (int i = a.size() - 1; i >= 0; i--)
            for (int j = b.size() - 1; j >= 0; j--)
                f[i][j] = a.get(i).equals(b.get(j)) ? 1 + f[i + 1][j + 1] : Math.max(f[i + 1][j], f[i][j + 1]);
        int i = 0;
        int j = 0;
        while (i < a.size() && j < b.size()) {
            if (a.get(i).equals(b.get(j))) {
                same[i++] = true;
                j++;
            } else if (f[i + 1][j] >= f[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
    }
}
