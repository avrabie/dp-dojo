package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.code.Highlighter;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * One formula in the middle, and around it every formula that is one change away. A click moves to that formula.
 * The whole map shows all formulas at once. The address ends with #id, so every formula has a link of its own.
 */
public final class FormulaMap {
    /** Below this width the cards stand under each other, without lines. */
    private static final int NARROW = 1040;
    private static final int CARD = 244;

    private record Spot(double x, double y) { }

    private final HTMLElement host;
    private final HTMLElement trail;
    private final HTMLElement toggle;
    private final HTMLElement sky;
    private final Element lines;
    private final HTMLElement note;
    private final HTMLElement details;
    private final Map<Formula, HTMLElement> cards = new LinkedHashMap<>();
    private Map<Formula, Spot> spots = new HashMap<>();
    private HTMLElement focus;
    private Formula now;
    private boolean wholeMap;
    private int width;

    public FormulaMap(HTMLElement host) {
        this.host = host;
        HTMLElement bar = Dom.add(host, "div", "map-bar");
        trail = Dom.add(bar, "nav", "trail");
        trail.setAttribute("aria-label", "The changes that lead to this formula");
        toggle = Dom.button(bar, "", "", () -> showMap(!wholeMap));
        sky = Dom.add(host, "div", "sky");
        lines = Dom.svg(sky, "svg", "class", "lines", "aria-hidden", "true");
        for (Formula f : Formulas.all()) card(f);
        note = Dom.add(host, "p", "map-note");
        details = Dom.add(host, "div", "details");
        Window.current().onEvent("hashchange", e -> follow(true));
        follow(false);
        width = sky.getClientWidth();
        Motion.whenRestyled(sky, () -> {
            if (width == sky.getClientWidth()) return;
            width = sky.getClientWidth();
            place();
        });
    }

    private void card(Formula f) {
        HTMLElement a = Dom.add(sky, "a", "");
        a.setAttribute("href", "#" + f.id());
        a.onEvent("click", e -> {
            if (f == now) showMap(false);
        });
        a.onEvent("mouseenter", e -> point(f, true));
        a.onEvent("mouseleave", e -> point(f, false));
        a.onEvent("focus", e -> point(f, true));
        a.onEvent("blur", e -> point(f, false));
        cards.put(f, a);
    }

    private void follow(boolean byVisitor) {
        String hash = Window.current().getLocation().getHash();
        Formula f = hash == null || hash.length() < 2 ? null : Formulas.get(hash.substring(1));
        if (f == null) f = Formulas.get(Formulas.START);
        if (f == now && !wholeMap) return;
        now = f;
        wholeMap = false;
        update();
        if (byVisitor && host.getBoundingClientRect().getTop() < -40) host.scrollIntoView();
    }

    private void showMap(boolean map) {
        wholeMap = map;
        update();
    }

    private void update() {
        host.setClassName((wholeMap ? "formulas whole alt-" : "formulas alt-") + now.level());
        Dom.text(toggle, wholeMap ? "Zoom in" : "See the whole map");
        trail();
        // The new card starts where the visitor clicked
        Spot from = spots.get(now);
        if (focus != null) sky.removeChild(focus);
        focus = focusCard(from);
        sky.appendChild(focus);
        place();
        Dom.text(note, "Point at a problem to see its formula. Click to zoom in.");
        details.setTextContent("");
        if (!wholeMap) details();
    }

    private void trail() {
        trail.setTextContent("");
        List<Formula> path = new ArrayList<>();
        for (Formula f = now; f != null; f = Formulas.get(f.parent())) path.add(0, f);
        for (Formula f : path) {
            if (f == now) {
                HTMLElement b = Dom.add(trail, "b", "");
                b.setAttribute("aria-current", "page");
                Dom.text(b, f.name());
            } else {
                HTMLElement a = Dom.add(trail, "a", "");
                a.setAttribute("href", "#" + f.id());
                Dom.text(a, f.name());
            }
        }
    }

    // The formula in the middle

    private HTMLElement focusCard(Spot from) {
        HTMLElement card = Dom.el("article", "focus");
        card.setAttribute("style", "--fx:" + (from == null ? 0 : from.x) + "px;--fy:" + (from == null ? 0 : from.y) + "px");
        HTMLElement title = Dom.add(card, "h2", "");
        Dom.text(title, now.name());
        if (now.level() > 0) {
            HTMLElement level = Dom.add(card, "a", "to-level");
            level.setAttribute("href", "levels/level-" + now.level() + ".html");
            Dom.text(level, "Level " + now.level());
        }
        Dom.text(Dom.add(card, "p", "asks"), now.asks().endsWith("?") ? now.asks() : now.asks() + ".");
        formula(Dom.add(card, "div", "formula"), now, Formulas.get(now.parent()), "changed");
        Dom.text(Dom.add(card, "p", "stop"), "Stop: " + now.stop() + ".");
        HTMLElement solves = Dom.add(card, "p", "solves");
        Dom.text(Dom.add(solves, "span", ""), "Solves");
        for (Formula.Problem p : now.problems()) {
            HTMLElement name = Dom.button(solves, "", "read", () -> { });
            Dom.text(Dom.add(name, "span", ""), name(p));
            Element page = Dom.svg(name, "svg", "viewBox", "0 0 24 24", "aria-hidden", "true");
            Dom.svg(page, "path", "d", "M6 3h12v18H6zM9.5 8h5M9.5 12h5M9.5 16h3");
            name.setAttribute("aria-label", "Read the problem: " + name(p));
            name.setAttribute("title", "Read the problem");
            name.onEvent("click", e -> turn(card, p, name));
        }
        return card;
    }

    private static String name(Formula.Problem p) {
        return p.title().replace(" (classic)", "");
    }

    /** Turns the card over. The problem is on its back, so reading it takes no extra space. */
    private void turn(HTMLElement card, Formula.Problem p, HTMLElement opener) {
        card.getStyle().setProperty("min-height", card.getOffsetHeight() + "px");
        HTMLElement back = Dom.add(card, "div", "back-side");
        Runnable close = () -> {
            card.removeChild(back);
            card.getStyle().removeProperty("min-height");
            card.setClassName("focus returned");
            opener.focus();
        };
        Dom.text(Dom.add(back, "h2", ""), name(p));
        statement(back, p);
        Dom.text(Dom.add(back, "p", "hint"), p.note() + ".");
        HTMLElement go = Dom.add(back, "div", "go");
        HTMLElement button = Dom.button(go, "Back to the formula", "", close);
        links(go, p, true);
        back.onEvent("keydown", e -> {
            if (((KeyboardEvent) e).getKey().equals("Escape")) close.run();
        });
        card.setClassName("focus turned");
        button.focus();
    }

    private static void statement(HTMLElement parent, Formula.Problem p) {
        Statements.Statement s = Statements.get(p.title());
        Dom.text(Dom.add(parent, "p", "statement"), s.text());
        HTMLElement example = Dom.add(parent, "p", "sample");
        Dom.text(Dom.add(example, "span", "given"), s.given());
        example.appendChild(Window.current().getDocument().createTextNode(" → "));
        Dom.text(Dom.add(example, "b", ""), s.answer());
        if (!s.because().isEmpty()) Dom.text(Dom.add(example, "span", "because"), s.because());
    }

    private static void links(HTMLElement parent, Formula.Problem p, boolean onCard) {
        if (!p.page().isEmpty()) link(parent, p.page(), "Open the lesson", p.title());
        if (!p.url().isEmpty()) link(parent, p.url(), "LeetCode" + (onCard ? " " + p.number() : ""), p.title());
    }

    private static void formula(HTMLElement parent, Formula f, Formula other, String mark) {
        for (List<Formula.Part> line : Formula.parts(f, other)) {
            HTMLElement row = Dom.add(parent, "div", "");
            for (Formula.Part part : line) {
                // No line starts with a comma or a bracket
                String before = part == line.get(0) || part.text().equals(",") ? "" : part.text().equals(")") ? "\u00a0" : " ";
                row.appendChild(Window.current().getDocument().createTextNode(before));
                Dom.text(Dom.add(row, "span", part.kind() + (part.changed() ? " " + mark : "")), part.text());
            }
        }
    }

    /** Pointing at a card shows what that change does to the formula in the middle. */
    private void point(Formula f, boolean on) {
        if (wholeMap) {
            if (!on) return;
            note.setTextContent("");
            Dom.text(Dom.add(note, "b", ""), f.change().isEmpty() ? "Everything starts here" : f.change());
            formula(Dom.add(note, "span", "formula"), f, Formulas.get(f.parent()), "changed");
            return;
        }
        if (!f.parent().equals(now.id())) return;
        HTMLElement place = (HTMLElement) focus.querySelector(".formula");
        place.setTextContent("");
        if (on) formula(place, now, f, "going");
        else formula(place, now, Formulas.get(now.parent()), "changed");
    }

    // Where everything stands

    private void place() {
        int w = sky.getClientWidth();
        boolean narrow = w < NARROW;
        sky.setClassName(narrow ? "sky narrow" : "sky");
        int children = Formulas.children(now).size();
        int h = wholeMap || children > 2 ? 680 : children > 1 ? 540 : 420;
        sky.getStyle().setProperty("height", narrow ? "auto" : h + "px");
        spots = wholeMap ? mapSpots(w, h) : closeSpots(w, h);
        lines.setTextContent("");
        lines.setAttribute("viewBox", -w / 2 + " " + -h / 2 + " " + w + " " + h);
        for (Map.Entry<Formula, HTMLElement> e : cards.entrySet()) {
            Formula f = e.getKey();
            HTMLElement a = e.getValue();
            Spot at = spots.get(f);
            boolean back = f.id().equals(now.parent());
            if (at == null) {
                a.setClassName("card away");
                a.setAttribute("tabindex", "-1");
                a.setAttribute("style", "transform:translate(-50%,-50%) scale(.3)");
                continue;
            }
            a.removeAttribute("tabindex");
            a.setClassName("card alt-" + f.level() + (wholeMap ? f == now ? " small here" : " small" : back ? " back" : ""));
            fill(a, f, back);
            int size = wholeMap ? w / 8 - 16 : CARD;
            a.setAttribute("style", narrow
                    ? "order:" + (wholeMap ? line(f) : back ? 1 : 2) + ";margin-left:" + (wholeMap ? depth(f) * 18 : 0) + "px"
                    : "width:" + size + "px;transform:translate(calc(-50% + " + at.x + "px),calc(-50% + " + at.y + "px))");
            if (narrow) continue;
            Spot parent = wholeMap ? spots.get(Formulas.get(f.parent())) : new Spot(0, 0);
            if (parent != null) line(parent, at, back);
        }
        int middle = Math.min(640, w - 2 * CARD - 96);
        focus.getStyle().setProperty("width", narrow ? "auto" : middle + "px");
    }

    private void fill(HTMLElement a, Formula f, boolean back) {
        a.setTextContent("");
        if (wholeMap) {
            Dom.text(Dom.add(a, "b", ""), f.name());
            if (f.parent().isEmpty()) formula(Dom.add(a, "span", "formula"), f, null, "");
            return;
        }
        Dom.text(Dom.add(a, "b", ""), back ? "Go back" : f.change());
        Dom.text(Dom.add(a, "span", "name"), f.name());
        formula(Dom.add(a, "span", "formula"), f, back ? null : now, "changed");
    }

    private void line(Spot from, Spot to, boolean back) {
        double middle = (from.x + to.x) / 2;
        String path = wholeMap ? "M" + from.x + " " + from.y + "C" + middle + " " + from.y + " " + middle + " " + to.y + " " + to.x + " " + to.y
                : "M" + from.x + " " + from.y + "L" + to.x + " " + to.y;
        Dom.svg(lines, "path", "d", path, "pathLength", "1", "class", back ? "back" : "");
    }

    /** The place in the list of a narrow screen: every formula comes right after its parent and the branches before it. */
    private static int line(Formula f) {
        Formula parent = Formulas.get(f.parent());
        if (parent == null) return 0;
        int at = line(parent) + 1;
        for (Formula child : Formulas.children(parent)) {
            if (child == f) return at;
            at += size(child);
        }
        throw new IllegalStateException(f.id());
    }

    private static int size(Formula f) {
        return 1 + Formulas.children(f).stream().mapToInt(FormulaMap::size).sum();
    }

    private static int depth(Formula f) {
        return f.parent().isEmpty() ? 0 : 1 + depth(Formulas.get(f.parent()));
    }

    /** The way back is on the left, and the changes are around the other sides. The first formula has no way back. */
    private Map<Formula, Spot> closeSpots(int w, int h) {
        double x = w / 2.0 - CARD / 2.0 - 2;
        double y = h / 2.0 - 88;
        Spot left = new Spot(-x, 0);
        Spot right = new Spot(x, 0);
        Spot rightUp = new Spot(x, -y);
        Spot rightDown = new Spot(x, y);
        List<Formula> children = Formulas.children(now);
        Spot[] free = switch (children.size()) {
            case 0, 1 -> new Spot[] {right};
            case 2 -> new Spot[] {rightUp, rightDown};
            case 3 -> new Spot[] {rightUp, right, rightDown};
            case 4 -> new Spot[] {new Spot(0, -y), rightUp, rightDown, new Spot(0, y)};
            default -> new Spot[] {new Spot(-x, -y), new Spot(0, -y), new Spot(x, -y), right, new Spot(x * .52, y), new Spot(-x * .52, y), left};
        };
        Map<Formula, Spot> all = new HashMap<>();
        Formula parent = Formulas.get(now.parent());
        if (parent != null) all.put(parent, left);
        for (int k = 0; k < children.size(); k++) all.put(children.get(k), free[k]);
        return all;
    }

    /** The first formula is in the middle. Two of its branches grow to the right, and the others to the left. */
    private static Map<Formula, Spot> mapSpots(int w, int h) {
        Map<Formula, Spot> all = new HashMap<>();
        double step = w / 8.0;
        double centre = -step / 2;
        Formula start = Formulas.get(Formulas.START);
        List<Formula> branches = Formulas.children(start);
        for (int side = -1; side <= 1; side += 2) {
            List<Formula> mine = new ArrayList<>();
            for (Formula f : branches) if ((f.id().equals("climbing-stairs") || f.id().equals("house-robber")) == (side == 1)) mine.add(f);
            int leaves = mine.stream().mapToInt(FormulaMap::leaves).sum();
            double top = -h / 2.0;
            for (Formula f : mine) {
                double height = (double) h * leaves(f) / leaves;
                grow(all, f, centre + side * step, side * step, top, height);
                top += height;
            }
        }
        all.put(start, new Spot(centre, 0));
        return all;
    }

    private static void grow(Map<Formula, Spot> all, Formula f, double x, double step, double top, double height) {
        all.put(f, new Spot(x, top + height / 2));
        double y = top;
        for (Formula child : Formulas.children(f)) {
            double part = height * leaves(child) / leaves(f);
            grow(all, child, x + step, step, y, part);
            y += part;
        }
    }

    private static int leaves(Formula f) {
        List<Formula> children = Formulas.children(f);
        return children.isEmpty() ? 1 : children.stream().mapToInt(FormulaMap::leaves).sum();
    }

    // Below the map

    private void details() {
        HTMLElement words = Dom.add(details, "div", "words");
        Dom.text(Dom.add(words, "h2", ""), now.change().isEmpty() ? "Where every formula starts" : now.change());
        Dom.text(Dom.add(words, "p", "why"), now.why());
        Dom.text(Dom.add(words, "h3", ""), "Problems with this formula");
        HTMLElement list = Dom.add(words, "ul", "problems");
        for (Formula.Problem p : now.problems()) {
            HTMLElement item = Dom.add(list, "li", "");
            HTMLElement read = Dom.add(item, "details", "");
            Dom.text(Dom.add(read, "summary", ""), (p.number().isEmpty() ? "" : p.number() + " ") + p.title());
            statement(read, p);
            Dom.text(Dom.add(item, "p", ""), p.note() + ".");
            links(Dom.add(item, "p", "go"), p, false);
        }
        boolean any = false;
        for (Formulas.Twin t : Formulas.TWINS) {
            String other = t.a().equals(now.id()) ? t.b() : t.b().equals(now.id()) ? t.a() : null;
            if (other == null) continue;
            if (!any) Dom.text(Dom.add(words, "h3", ""), "Compare it with");
            any = true;
            HTMLElement p = Dom.add(words, "p", "twin");
            HTMLElement a = Dom.add(p, "a", "");
            a.setAttribute("href", "#" + other);
            Dom.text(a, Formulas.get(other).name());
            p.appendChild(Window.current().getDocument().createTextNode(" " + t.text()));
        }
        HTMLElement work = Dom.add(details, "div", "work");
        Dom.text(Dom.add(work, "h2", ""), "Watch it work");
        if (now.id().equals("maximum-subarray")) {
            new MaxSubarrayView(work, true);
            return;
        }
        Choice choice = Choice.of(now.id());
        if (choice != null) {
            // Its picture runs next to the code, so the code is part of it
            new ChoiceView(work, now, choice);
            return;
        }
        new ModelView(work, now);
        Dom.text(Dom.add(work, "h3", ""), "The same in Java");
        HTMLElement code = Dom.add(Dom.add(work, "pre", ""), "code", "");
        Highlighter.split(now.code(), (kind, text) -> code.appendChild(kind.isEmpty() ? Window.current().getDocument().createTextNode(text) : word(kind, text)));
    }

    private static HTMLElement word(String kind, String text) {
        HTMLElement e = Dom.el("span", "java-" + kind);
        e.setTextContent(text);
        return e;
    }

    private static void link(HTMLElement parent, String href, String text, String title) {
        HTMLElement a = Dom.add(parent, "a", "");
        a.setAttribute("href", href);
        a.setAttribute("aria-label", text + ": " + title);
        Dom.text(a, text);
    }
}
