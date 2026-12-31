package ai.almostworking.dpsite.pages;

import ai.almostworking.dpsite.code.Highlighter;
import ai.almostworking.dpsite.formulas.Formula;
import ai.almostworking.dpsite.formulas.Formulas;
import ai.almostworking.dpsite.home.Calls;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

/**
 * Makes the pages of the site: the start page, how it works, all problems, levels/level-N.html, and problems/*.html.
 * The text of the levels and the list of problems come from dp-course/guide.md, so a change there reaches the site
 * with the next build. A problem gets its lesson from a file in the folder with the lessons.
 * Arguments: guide.md, the folder with the templates, the folder with the lessons, and the output folder.
 */
public final class Pages {
    private static final String REPOSITORY = "https://github.com/avrabie/dp-dojo/blob/main/dp-course/";
    private static final Pattern LINK = Pattern.compile("\\[(\\d+) ([^]]+)]\\(([^)]+)\\)");
    /** The note on the map for a problem that has exactly this formula begins with one of these. */
    private static final Pattern EXACT = Pattern.compile("(Exactly this|This) formula.*");
    private static final String VARIANTS = "**Variants usually asked**";

    /** One row of the table under "The ladder". */
    private record Level(int number, String name, String state, String idea) {
        String page() {
            return "levels/level-" + number + ".html";
        }
    }

    /** The interactive page of one problem: the lines at the top of its file, and the text after them. */
    private record Lesson(String file, Map<String, String> settings, String text) {
        String page() {
            return "problems/" + file;
        }

        String title() {
            return setting("title");
        }

        int level() {
            return Integer.parseInt(setting("level"));
        }

        /** Where the lesson stands among the lessons of its level. Without a line "order: ..." it comes after the ones that have it. */
        int order() {
            return Integer.parseInt(settings.getOrDefault("order", "100"));
        }

        String setting(String name) {
            String value = settings.get(name);
            if (value == null) throw new IllegalStateException(file + " has no line \"" + name + ": ...\" at the top");
            return value;
        }
    }

    /** A problem in the lists. The number is empty for a classic problem, and the lesson is null when there is none yet. */
    private record Problem(Level level, String number, String title, String url, String note, boolean main, Lesson lesson) { }

    private final Map<String, String> guide;
    private final Map<String, String> kernel;
    private final List<Level> levels = new ArrayList<>();
    private final List<Lesson> lessons = new ArrayList<>();
    private final List<Problem> problems = new ArrayList<>();
    private final Path templates;
    private final Path out;

    private Pages(Path guideFile, Path templates, Path lessonFolder, Path out) throws IOException {
        this.templates = templates;
        this.out = out;
        guide = split(Files.readString(guideFile), "## ");
        kernel = split(section(guide, "The kernel"), "### ");
        for (String[] row : rows(section(guide, "The ladder"))) levels.add(new Level(Integer.parseInt(row[0]), row[1], row[2], row[3]));
        if (levels.size() != 10) throw new IllegalStateException("The ladder in guide.md has " + levels.size() + " levels. The site has pictures for 10.");
        try (Stream<Path> files = Files.list(lessonFolder)) {
            for (Path f : files.filter(f -> f.toString().endsWith(".html")).sorted().toList()) lessons.add(readLesson(f));
        }
        lessons.sort(Comparator.comparingInt(Lesson::level).thenComparingInt(Lesson::order));   // "Next lesson" goes up through the levels
        for (Level level : levels) findProblems(level);
        for (Formula f : Formulas.all()) for (Formula.Problem p : f.problems()) {
            if (!p.page().isEmpty() && lessons.stream().noneMatch(l -> l.page().equals(p.page()))) throw new IllegalStateException("The formula " + f.id() + " links to " + p.page() + ", but there is no such lesson");
        }
    }

    public static void main(String[] args) throws IOException {
        Pages p = new Pages(Path.of(args[0]), Path.of(args[1]), Path.of(args[2]), Path.of(args[3]));
        Files.createDirectories(p.out.resolve("levels"));
        Files.createDirectories(p.out.resolve("problems"));
        p.startPage();
        p.ideaPage();
        p.problemsPage();
        p.write("practice.html", "practice.html", "practice", Map.of("title", "Practice Java in the browser",
                "description", "Write any Java program, run it in the browser, and see what it prints."));
        p.write("formulas.html", "formulas.html", "formulas", Map.of("title", "One formula, many problems",
                "description", "Change one part of a recurrence formula at a time, and see which problems it solves then."));
        for (Level level : p.levels) p.levelPage(level);
        for (Lesson lesson : p.lessons) p.lessonPage(lesson);
    }

    // The problems

    /** The main example of a level comes from its first paragraph, and the others from its table of variants. */
    private void findProblems(Level l) {
        String text = levelText(l);
        String[] main = switch (l.number) {
            case 1 -> new String[] {"", "Sum of an array", ""};
            case 3 -> new String[] {"", "0/1 Knapsack (classic)", ""};
            case 10 -> new String[] {"", "Travelling Salesman (classic)", ""};
            default -> {
                Matcher m = LINK.matcher(text);
                if (!m.find()) throw new IllegalStateException("Level " + l.number + " links to no problem");
                yield new String[] {m.group(1), m.group(2), m.group(3)};
            }
        };
        add(l, main[0], main[1], main[2], "The main example of this level", true);
        for (String[] row : rows(text.substring(text.indexOf(VARIANTS)))) {
            String note = html(row[1]).replaceAll("</?p>", "").trim();
            Matcher m = LINK.matcher(row[0]);
            boolean linked = false;
            while (m.find()) {
                add(l, m.group(1), m.group(2), m.group(3), note, false);
                linked = true;
            }
            if (!linked) add(l, "", row[0], "", note, false);
        }
        // A lesson can also be about a problem that the guide doesn't mention.
        for (Lesson lesson : lessons) {
            if (lesson.level() != l.number || problems.stream().anyMatch(p -> p.lesson == lesson)) continue;
            problems.add(new Problem(l, lesson.settings.getOrDefault("leetcode", ""), lesson.title(), "", escape(lesson.setting("summary")), false, lesson));
        }
    }

    private void add(Level l, String number, String title, String url, String note, boolean main) {
        Lesson lesson = lessons.stream().filter(x -> x.level() == l.number)
                .filter(x -> number.isEmpty() ? x.title().equals(title) : number.equals(x.settings.get("leetcode"))).findFirst().orElse(null);
        // A second lesson about the same problem stands in the guide without a link. Its number comes from the lesson.
        String shown = number.isEmpty() && lesson != null ? lesson.settings.getOrDefault("leetcode", "") : number;
        problems.add(new Problem(l, shown, title, url, note, main, lesson));
    }

    private List<Problem> problemsOf(Level l) {
        return problems.stream().filter(p -> p.level == l).toList();
    }

    /** One list of problems. The ones with a lesson come first, in the order of the lessons. */
    private String list(List<Problem> list, String root, String headingTag) {
        StringBuilder s = new StringBuilder("<ul class=\"problems\">\n");
        list.stream().sorted(Comparator.comparingInt(p -> p.lesson == null ? lessons.size() : lessons.indexOf(p.lesson))).forEach(p -> {
            boolean here = p.lesson != null;
            String target = here ? root + p.lesson.page() : p.url;
            String title = escape(p.title);
            s.append("<li class=\"problem%s\"><span class=\"no\">%s</span>\n<div><%s>%s</%s>\n%s</div>\n<p class=\"go\">".formatted(
                    here ? " here" : "", p.number, headingTag, target.isEmpty() ? title : "<a href=\"" + target + "\">" + title + "</a>", headingTag,
                    p.main && headingTag.equals("h4") ? change(p.lesson) : "<p>" + p.note + "</p>"));
            if (here) s.append("<a class=\"button primary\" href=\"").append(target).append("\">Open the lesson</a> ");
            if (!p.url.isEmpty()) s.append("<a href=\"").append(p.url).append("\"><span class=\"for-readers\">").append(title).append(" on </span>LeetCode</a>");
            s.append("</p></li>\n");
        });
        return s.append("</ul>\n").toString();
    }

    /** The page of a level says what is new in its main example, if the lesson has a line "change: ...". The table in the guide says it for the others. */
    private static String change(Lesson lesson) {
        String change = lesson == null ? null : lesson.settings.get("change");
        return change == null ? "" : "<p>" + change + "</p>";
    }

    private static String count(int n, String one) {
        return n + " " + one + (n == 1 ? "" : "s");
    }

    private String summary(Level l) {
        List<Problem> all = problemsOf(l);
        long here = all.stream().filter(p -> p.lesson != null).count();
        return count(all.size(), "problem") + (here == 0 ? "" : ", " + here + " with a lesson");
    }

    // The pages

    private void startPage() throws IOException {
        StringBuilder camps = new StringBuilder();
        StringBuilder tiles = new StringBuilder();
        StringBuilder chips = new StringBuilder();
        for (Level l : levels) {
            camps.append("<a href=\"%s\" data-note=\"Level %d, %s. %s.\"><span>%d</span><b>%s</b></a>\n".formatted(l.page(), l.number, l.name, l.idea, l.number, l.name));
            tiles.append("""
                    <li class="tile-level alt-%d">
                    <div class="film" data-widget="reel" data-level="%d"></div>
                    <div class="about"><span class="big" aria-hidden="true">%d</span>
                    <h3><a href="%s"><span class="for-readers">Level %d: </span>%s</a></h3>
                    <p>%s</p>
                    <p class="to-problems"><a href="%s#problems">%s</a></p>
                    </div>
                    </li>
                    """.formatted(l.number, l.number, l.number, l.page(), l.number, l.name, l.idea, l.page(), summary(l)));
            chips.append("<li class=\"alt-%d\"><a href=\"problems.html#level-%d\"><b>%d</b><span>%s</span></a></li>\n".formatted(l.number, l.number, l.number, count(problemsOf(l).size(), "problem")));
        }
        StringBuilder cards = new StringBuilder();
        for (Lesson lesson : lessons.stream().sorted(Comparator.comparing(Lesson::level)).toList()) {
            cards.append("""
                    <li class="lesson-card alt-%d">
                    <div><p>Level %d, %s</p>
                    <h3><a href="%s">%s</a></h3>
                    <p>%s</p>
                    <span class="button primary" aria-hidden="true">Open the lesson</span></div>
                    %s</li>
                    """.formatted(lesson.level(), lesson.level(), levels.get(lesson.level() - 1).name, lesson.page(), lesson.title(), escape(lesson.setting("summary")), picture(lesson)));
        }
        StringBuilder finder = new StringBuilder();
        for (String[] row : rows(section(guide, "Which level is this problem?"))) {
            Level l = levels.get(Integer.parseInt(row[1].replaceAll("\\D", "")) - 1);
            finder.append("<li class=\"alt-%d\"><a href=\"%s\"><span>%s</span><b>%d</b><i>%s</i></a></li>\n".formatted(l.number, l.page(), escape(row[0]), l.number, l.name));
        }
        write("index.html", "index.html", "", Map.of(
                "title", "Dynamic programming in Java",
                "description", "Learn to think inductively, the essence of dynamic programming, and practise it in Java in 10 levels.",
                "camps", camps.toString(), "levels", tiles.toString(), "finder", finder.toString(), "lessons", cards.toString(), "chips", chips.toString(),
                "count", "" + problems.size(), "plain50", String.format(Locale.ENGLISH, "%,d", Calls.plain(50)), "memo50", "" + Calls.withMemo(50)));
    }

    /** The line "picture: 1* 2 3*" draws three cells, and marks the ones with a star. */
    private static String picture(Lesson lesson) {
        String cells = lesson.settings.get("picture");
        if (cells == null) return "";
        StringBuilder s = new StringBuilder("<p class=\"row\" aria-hidden=\"true\">");
        for (String cell : cells.split(" ")) s.append(cell.endsWith("*") ? "<b>" + cell.replace("*", "") + "</b>" : "<i>" + cell + "</i>");
        return s.append("</p>\n").toString();
    }

    private void problemsPage() throws IOException {
        StringBuilder all = new StringBuilder();
        for (Level l : levels) {
            all.append("""
                    <section id="level-%d" class="problem-level alt-%d">
                    <h2><a href="%s"><b>%d</b> <span>%s</span></a></h2>
                    %s</section>
                    """.formatted(l.number, l.number, l.page(), l.number, l.name, list(problemsOf(l), "", "h3")));
        }
        write("problems.html", "problems.html", "problems", Map.of("title", "Dynamic programming problems by level",
                "description", problems.size() + " dynamic programming problems in 10 levels, and lessons where you write the Java in the browser.",
                "count", "" + problems.size(), "levels", all.toString()));
    }

    private void lessonPage(Lesson lesson) throws IOException {
        Level l = levels.get(lesson.level() - 1);
        int main = lesson.text.indexOf("<main>");
        if (main < 0) throw new IllegalStateException(lesson.file + " has no <main>");
        String number = lesson.settings.get("leetcode");
        String url = problems.stream().filter(p -> p.lesson == lesson).map(Problem::url).findFirst().orElse("");
        String source = url.isEmpty() ? "" : "<p>This is <a href=\"" + url + "\">LeetCode " + number + "</a>.</p>\n";
        String intro = lesson.text.substring(0, main);
        int lead = intro.indexOf("</p>") + 5;
        int at = lessons.indexOf(lesson);
        Lesson after = at + 1 < lessons.size() ? lessons.get(at + 1) : null;
        write("problem.html", lesson.page(), "problems", Map.of(
                "title", lesson.title() + ", step by step in Java", "description", escape(lesson.setting("summary")),
                "name", lesson.title(), "level", "" + l.number, "level-name", l.name,
                "intro", intro.substring(0, lead) + source + intro.substring(lead), "content", withMapLink(lesson, lesson.text.substring(main)),
                "next", after == null ? "<a href=\"../problems.html\"><span>Look around</span><b>All problems</b></a>"
                        : "<a class=\"alt-%d\" href=\"../%s\"><span>Next lesson</span><b>%s</b></a>".formatted(after.level(), after.page(), after.title())));
    }

    /**
     * Ends a lesson with a link to its formula on the map. Formulas.java says which formula that is.
     * A lesson that isn't on the map gets no link, and neither does one whose own text already links to its formula.
     */
    private static String withMapLink(Lesson lesson, String content) {
        for (Formula f : Formulas.all()) for (Formula.Problem p : f.problems()) {
            if (!p.page().equals(lesson.page())) continue;
            String address = "../formulas.html#" + f.id();
            if (content.contains("href=\"" + address + "\"")) return content;
            boolean exact = EXACT.matcher(p.note()).matches();
            String link = "<p class=\"on-the-map\"><a href=\"" + address + "\">See " + (exact ? "this formula" : escape(f.name())) + " on the map</a>. "
                    + (exact ? "" : "The map also says what is different in this problem. ")
                    + "Every formula next to it is only one change away.</p>\n";
            int end = content.lastIndexOf("</main>");
            return content.substring(0, end) + link + content.substring(end);
        }
        return content;
    }

    private void ideaPage() throws IOException {
        String body = "<h2>One step at a time</h2>\n" + html(section(kernel, "One step at a time"))
                + "<h2>Five questions</h2>\n" + html(kernel.get(""))
                + "<h2>Memo or table?</h2>\n" + html(section(kernel, "Memo or table?"))
                + "<h2>How to practise</h2>\n" + html(section(guide, "How to practise"));
        write("idea.html", "how-it-works.html", "idea", Map.of("title", "How dynamic programming works",
                "description", "Solve a bigger problem with the answer to a smaller one, until you can stop. Five questions that lead to every solution.", "body", body, "java", REPOSITORY + "java"));
    }

    private String levelText(Level l) {
        String text = guide.keySet().stream().filter(h -> h.startsWith("Level " + l.number + ":")).findFirst().map(guide::get)
                .orElseThrow(() -> new IllegalStateException("guide.md has no section for level " + l.number));
        if (!text.contains(VARIANTS)) throw new IllegalStateException("Level " + l.number + " in guide.md has no \"" + VARIANTS + "\"");
        return text;
    }

    private void levelPage(Level l) throws IOException {
        String text = levelText(l);
        int variants = text.indexOf(VARIANTS);
        String beforeTable = text.substring(variants + VARIANTS.length(), text.indexOf("\n|", variants));
        String afterTable = text.substring(text.lastIndexOf("|\n") + 2);
        // Level 1 goes on with the House Robber text, which stands before the levels in the guide.
        String story = "To rob, or not to rob";
        String body = titled(html(text.substring(0, variants)), "h2") + (l.number == 1 ? "<h2 id=\"" + id(story) + "\">" + story + "</h2>\n"
                + "<div class=\"film boxed\" data-widget=\"house-robber-reel\"></div>\n" + titled(html(section(kernel, story)), "h3") : "");
        String list = "<h3>The main example</h3>\n" + list(problemsOf(l).stream().filter(Problem::main).toList(), "../", "h4")
                + "<h3>Variants usually asked</h3>\n" + html(beforeTable) + list(problemsOf(l).stream().filter(p -> !p.main).toList(), "../", "h4") + html(afterTable);

        write("level.html", l.page(), "levels", Map.ofEntries(
                Map.entry("title", "Level " + l.number + ": " + l.name), Map.entry("description", "Level " + l.number + " of dynamic programming in Java. " + l.idea + "."),
                Map.entry("number", "" + l.number), Map.entry("name", l.name), Map.entry("idea", l.idea), Map.entry("state", l.state), Map.entry("body", body),
                Map.entry("problems", list), Map.entry("problem-count", summary(l)), Map.entry("java", REPOSITORY + "java/" + javaFile(l)),
                Map.entry("previous", l.number == 1 ? "<a href=\"../how-it-works.html\"><span>Before level 1</span><b>How it works</b></a>" : neighbour(l.number - 1)),
                Map.entry("next", l.number == 10 ? "<a href=\"../index.html#levels\"><span>The summit</span><b>See all levels again</b></a>" : neighbour(l.number + 1))));
    }

    private String neighbour(int number) {
        Level l = levels.get(number - 1);
        return "<a class=\"alt-%d\" href=\"../%s\"><span>Level %d</span><b>%s</b></a>".formatted(number, l.page(), number, l.name);
    }

    private static String javaFile(Level l) {
        String[] names = {"FixedLookback", "Grid", "ZeroOneKnapsack", "UnboundedKnapsack", "Lis", "TwoSequences", "StateMachine", "Interval", "Tree", "Bitmask"};
        return "Level%02d%s.java".formatted(l.number, names[l.number - 1]);
    }

    /** Reads the lines between the two --- at the top, and the rest as the page. */
    private static Lesson readLesson(Path file) throws IOException {
        String all = Files.readString(file);
        int end = all.indexOf("\n---\n");
        if (!all.startsWith("---\n") || end < 0) throw new IllegalStateException(file + " must start with its settings between two lines of ---");
        Map<String, String> settings = new LinkedHashMap<>();
        for (String line : all.substring(4, end).lines().toList()) {
            int colon = line.indexOf(':');
            settings.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
        }
        return new Lesson(file.getFileName().toString(), settings, all.substring(end + 5));
    }

    /** Fills in a template. The place is the menu entry to mark: levels, problems, practice, idea, or nothing. */
    private void write(String template, String file, String place, Map<String, String> values) throws IOException {
        Map<String, String> all = new HashMap<>(values);
        all.put("root", file.contains("/") ? "../" : "");
        for (String entry : List.of("levels", "problems", "formulas", "practice", "idea")) all.put("at-" + entry, entry.equals(place) ? " aria-current=\"true\"" : "");
        for (String part : List.of("head", "menu", "end")) all.put(part, fill("_" + part + ".html", all));
        Files.writeString(out.resolve(file), fill(template, all));
    }

    private String fill(String template, Map<String, String> values) throws IOException {
        return replace(Files.readString(templates.resolve(template)), "\\{\\{([\\w-]+)}}", m -> {
            String value = values.get(m.group(1));
            if (value == null) throw new IllegalStateException(template + " asks for {{" + m.group(1) + "}}");
            return value;
        });
    }

    // Reading the guide

    /** Cuts a text at its headings. The text before the first heading gets an empty name. */
    private static Map<String, String> split(String text, String mark) {
        Map<String, String> parts = new LinkedHashMap<>();
        String name = "";
        StringBuilder part = new StringBuilder();
        boolean code = false;
        for (String line : text.lines().toList()) {
            if (line.startsWith("```")) code = !code;
            if (!code && line.startsWith(mark)) {
                parts.put(name, part.toString());
                name = line.substring(mark.length()).trim();
                part.setLength(0);
            } else {
                part.append(line).append('\n');
            }
        }
        parts.put(name, part.toString());
        return parts;
    }

    private static String section(Map<String, String> parts, String name) {
        String text = parts.get(name);
        if (text == null) throw new IllegalStateException("guide.md has no section \"" + name + "\"");
        return text;
    }

    /** The cells of the first table, without its heading. */
    private static List<String[]> rows(String text) {
        List<String[]> rows = new ArrayList<>();
        for (String line : text.lines().filter(l -> l.startsWith("|")).skip(2).toList()) {
            String[] cells = line.substring(1, line.lastIndexOf('|')).split("\\|");
            for (int k = 0; k < cells.length; k++) cells[k] = cells[k].trim();
            rows.add(cells);
        }
        return rows;
    }

    private static String html(String markdown) {
        var tables = List.of(TablesExtension.create());
        String html = HtmlRenderer.builder().extensions(tables).build().render(Parser.builder().extensions(tables).build().parse(markdown));
        html = replace(html, "(?s)<pre><code class=\"language-java\">(.*?)\n?</code></pre>", m -> "<pre tabindex=\"0\"><code>" + colour(unescape(m.group(1))) + "</code></pre>");
        return html.replace("<table>", "<div class=\"scroll\"><table>").replace("</table>", "</table></div>");
    }

    /** In the guide, a paragraph that starts with a bold name begins a new part. Here that name becomes a heading. */
    private static String titled(String html, String tag) {
        html = replace(html, "(?s)<p><strong>([^<]*?)\\.?</strong>\\s*(.*?)</p>", m ->
                "<" + tag + ">" + m.group(1) + "</" + tag + ">\n" + (m.group(2).isEmpty() ? "" : "<p>" + m.group(2) + "</p>"));
        return html;
    }

    private static String colour(String code) {
        StringBuilder s = new StringBuilder();
        Highlighter.split(code, (kind, part) -> s.append(kind.isEmpty() ? escape(part) : "<span class=\"" + kind + "\">" + escape(part) + "</span>"));
        return s.toString();
    }

    private static String replace(String text, String regex, Function<MatchResult, String> by) {
        return Pattern.compile(regex).matcher(text).replaceAll(m -> Matcher.quoteReplacement(by.apply(m)));
    }

    private static String id(String heading) {
        return heading.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", "").replace(' ', '-');
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String unescape(String s) {
        return s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&");
    }
}
