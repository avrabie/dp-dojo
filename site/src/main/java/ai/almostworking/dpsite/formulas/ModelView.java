package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Plays the recursion of a small example as Java runs it: the questions go out to the stop, and the answers come back.
 * After that it shows for each answer which smaller answers it was made from.
 */
public final class ModelView {
    private static final double CELL = 56;
    private static final double GAP = 8;
    /** With a number in the corner a cell holds two numbers, and the arrows stay in the wider gap between the cells. */
    private static final double CORNER_CELL = 60;
    private static final double CORNER_GAP = 20;
    private static final Set<String> NEVER_TWICE = Set.of("one-step", "tree", "one-arm");

    private final Model model;
    private final Element[] cells;
    private final Element[] values;
    private final Element arrows;
    private final HTMLElement message;
    private final boolean corners;
    private final double cell;
    private final double gap;
    private final double left;
    private final double top;
    /** How many events of the model are shown. */
    private int shown;
    private int chosen = -1;
    private int run;

    public ModelView(HTMLElement host, Formula formula) {
        model = formula.model().solve();
        corners = model.corners.length > 0;
        cell = corners ? CORNER_CELL : CELL;
        gap = corners ? CORNER_GAP : GAP;
        cells = new Element[model.places.size()];
        values = new Element[cells.length];
        Dom.text(Dom.add(host, "p", "example"), formula.example() + ".");
        boolean table = model.columns.length > 0;
        int longest = 0;
        for (String r : model.rows) longest = Math.max(longest, r.length());
        left = longest == 0 ? 6 : longest * 8.6 + 18;
        top = table ? model.columnNotes.length > 0 ? 58 : 32 : model.parents.length > 0 ? 6 : 26;
        double right = 0;
        double bottom = 0;
        for (Model.Place p : model.places) {
            right = Math.max(right, x(p) + cell + 6);
            bottom = Math.max(bottom, y(p) + cell + 8);
        }
        // Arrows between neighbours in one row need room below it
        if (table && model.rows.length == 0) bottom += 46;
        HTMLElement stage = Dom.add(host, "div", "stage");
        Element svg = Dom.svg(stage, "svg", "viewBox", "0 0 " + right + " " + bottom, "style", "max-width:" + right * 1.15 + "px;min-width:" + Math.min(right, 430) + "px");
        for (int j = 0; j < model.columns.length; j++) {
            double x = left + j * (cell + gap) + cell / 2;
            if (model.columnNotes.length > 0) label(svg, "note", x, 20, model.columnNotes[j]);
            label(svg, "head", x, top - 10, model.columns[j]);
        }
        for (int i = 0; i < model.rows.length; i++) label(svg, "row-name", 2, top + i * (cell + gap) + cell / 2 + 5, model.rows[i]);
        for (int s = 0; s < model.parents.length; s++) {
            if (model.parents[s] < 0) continue;
            Model.Place a = model.places.get(s);
            Model.Place b = model.places.get(model.parents[s]);
            Dom.svg(svg, "path", "class", "edge", "d", "M" + (x(a) + cell / 2) + " " + (y(a) + cell / 2) + "L" + (x(b) + cell / 2) + " " + (y(b) + cell / 2));
        }
        for (int s = 0; s < cells.length; s++) cell(svg, s, table);
        arrows = Dom.svg(svg, "g", "class", "reads");
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        HTMLElement bar = Dom.add(host, "div", "controls");
        Dom.button(bar, "Watch it again", "primary", this::play);
        Dom.text(Dom.add(bar, "span", "answer"), (model.isAnywhere() ? "Largest anywhere: " : "Answer: ") + model.text(model.answer));
        long plain = model.plainCalls();
        Dom.text(Dom.add(host, "p", "soft"), NEVER_TWICE.contains(formula.id())
                ? "This formula never asks the same thing twice, so it needs no memo."
                : plain > model.order.size()
                ? "Plain recursion makes " + plain + " calls here. With a memo, " + model.order.size() + " answers are enough."
                : "This example is too small to ask the same thing twice. Larger ones do, and then a memo helps.");
        draw();
        if (Motion.isReduced()) {
            finish();
            return;
        }
        boolean[] started = {false};
        Motion.whenSeen(stage, seen -> {
            if (!seen || started[0] || chosen >= 0) return;
            started[0] = true;
            play();
        });
        Dom.text(message, "");
    }

    private double x(Model.Place p) {
        return left + p.x() * (cell + gap);
    }

    private double y(Model.Place p) {
        return top + p.y() * (cell + gap);
    }

    private static Element label(Element parent, String cssClass, double x, double y, String text) {
        Element t = Dom.svg(parent, "text", "class", cssClass, "x", "" + x, "y", "" + y);
        t.setTextContent(text);
        return t;
    }

    private void cell(Element svg, int s, boolean table) {
        Model.Place p = model.places.get(s);
        Element g = Dom.svg(svg, "g", "tabindex", "0", "role", "button", "aria-label", model.spokenName(s));
        boolean tree = model.parents.length > 0;
        Dom.svg(g, "rect", "x", "" + x(p), "y", "" + y(p), "width", "" + cell, "height", "" + cell, "rx", tree ? "28" : "6");
        if (!table && !tree) label(g, "head", x(p) + cell / 2, y(p) - 8, p.name());
        if (tree) label(g, "value", x(p) + cell / 2, y(p) + 17, p.name());
        if (corners) label(g, "corner", x(p) + 6, y(p) + 17, model.corners[s]);
        values[s] = corners ? label(g, "", x(p) + cell * .62, y(p) + 46, "")
                : label(g, "", x(p) + cell / 2, y(p) + cell / 2 + (tree ? 14 : 6), "");
        EventTarget t = (EventTarget) g;
        t.addEventListener("click", e -> choose(s));
        t.addEventListener("mouseenter", e -> {
            if (shown == model.events.size()) choose(s);
        });
        t.addEventListener("focus", e -> choose(s));
        cells[s] = g;
    }

    private void play() {
        int mine = ++run;
        chosen = -1;
        shown = 0;
        Dom.text(message, model.words.length > 0 ? "" : "Blue arrows ask for a smaller answer. Green arrows bring it back.");
        draw();
        // With words there must be time to read them
        int pause = model.words.length > 0 ? 1500 : Math.max(110, Math.min(450, 12000 / model.events.size()));
        Window.setTimeout(() -> next(mine, pause), 250);
    }

    private void next(int mine, int pause) {
        if (mine != run) return;
        if (shown == model.events.size()) {
            finish();
            return;
        }
        Model.Event e = model.events.get(shown++);
        draw();
        if (model.words.length > 0) Dom.text(message, e.kind() == Model.Kind.CALL ? model.words[e.state()].asks() : model.words[e.state()].done());
        Window.setTimeout(() -> next(mine, pause), pause);
    }

    private void finish() {
        choose(model.first());
    }

    private void choose(int s) {
        run++;
        shown = model.events.size();
        chosen = s;
        draw();
        int[] reads = model.reads[s];
        if (!model.isSolved(s)) {
            Dom.text(message, "Nobody asks for this one, so it is never worked out.");
        } else if (reads.length == 0) {
            Dom.text(message, "This is " + model.show(s) + ". It needs no smaller answer.");
        } else {
            StringBuilder t = new StringBuilder("This is " + model.show(s) + ". It is made from the green ");
            for (int k = 0; k < reads.length; k++) t.append(k == 0 ? "" : k == reads.length - 1 ? " and " : ", ").append(model.show(reads[k]));
            Dom.text(message, t + ".");
        }
    }

    private void draw() {
        boolean[] known = new boolean[cells.length];
        // The states that asked and still wait, with the state that each one asked last
        List<Model.Event> waiting = new ArrayList<>();
        for (Model.Event e : model.events.subList(0, shown)) {
            if (e.kind() == Model.Kind.CALL) waiting.add(e);
            if (e.kind() != Model.Kind.RETURN) continue;
            waiting.remove(waiting.size() - 1);
            known[e.state()] = true;
        }
        Model.Event last = chosen >= 0 || shown == 0 ? null : model.events.get(shown - 1);
        int bright = last == null ? chosen : last.state();
        for (int s = 0; s < cells.length; s++) {
            boolean waits = false;
            for (Model.Event e : waiting) waits |= e.state() == s;
            boolean read = false;
            if (chosen >= 0) for (int r : model.reads[chosen]) read |= r == s;
            cells[s].setAttribute("class", "state" + (known[s] ? " known" : waits ? " waits" : model.isSolved(s) ? "" : " never")
                    + (s == bright ? " chosen" : "") + (read ? " read" : ""));
            values[s].setTextContent(known[s] ? model.show(s) : !waits ? "" : model.words.length > 0 ? model.words[s].open() : "?");
        }
        arrows.setTextContent("");
        if (chosen >= 0) {
            // More arrows than this would cover the numbers. The green cells say the same
            if (model.reads[chosen].length <= 3) for (int r : model.reads[chosen]) arrow(chosen, r, "");
            return;
        }
        for (Model.Event e : waiting) if (e.from() >= 0) arrow(e.from(), e.state(), "asks");
        if (last != null && last.kind() != Model.Kind.CALL && last.from() >= 0) arrow(last.state(), last.from(), "");
    }

    /** From the edge of one cell to the edge of the other. In a single row the arrows go below the cells. */
    private void arrow(int from, int to, String cssClass) {
        Model.Place a = model.places.get(from);
        Model.Place b = model.places.get(to);
        double ax = x(a) + cell / 2;
        double ay = y(a) + cell / 2;
        double bx = x(b) + cell / 2;
        double by = y(b) + cell / 2;
        double cx;
        double cy;
        if (model.rows.length == 0 && model.columns.length > 0) {
            ay += cell / 2;
            by += cell / 2 + 5;
            cx = (ax + bx) / 2;
            cy = ay + 18 + 11 * Math.abs(a.x() - b.x());
        } else {
            double dx = bx - ax;
            double dy = by - ay;
            double length = Math.sqrt(dx * dx + dy * dy);
            // Longer arrows bend, so that they don't run through the numbers between
            double bend = length > 1.6 * (corners ? cell + gap : cell) ? 22 : 0;
            cx = (ax + bx) / 2 - dy / length * bend;
            cy = (ay + by) / 2 + dx / length * bend;
            // From the middle of a cell to its edge, in this direction
            double edge = cell / 2 * length / Math.max(Math.abs(dx), Math.abs(dy));
            double out = corners ? edge - 2 : 20;
            ax += dx / length * out;
            ay += dy / length * out;
            double ex = bx - cx;
            double ey = by - cy;
            double end = Math.sqrt(ex * ex + ey * ey);
            double before = corners ? edge : 22;
            bx -= ex / end * before;
            by -= ey / end * before;
        }
        double ex = bx - cx;
        double ey = by - cy;
        double end = Math.sqrt(ex * ex + ey * ey);
        ex /= end;
        ey /= end;
        Dom.svg(arrows, "path", "class", cssClass, "d", "M" + ax + " " + ay + "Q" + cx + " " + cy + " " + bx + " " + by);
        Dom.svg(arrows, "path", "class", "tip " + cssClass, "d", "M" + bx + " " + by
                + "L" + (bx - 10 * ex - 5 * ey) + " " + (by - 10 * ey + 5 * ex)
                + "L" + (bx - 10 * ex + 5 * ey) + " " + (by - 10 * ey - 5 * ex) + "z");
    }
}
