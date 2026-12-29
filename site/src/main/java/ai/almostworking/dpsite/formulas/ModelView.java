package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import java.util.Set;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/** Fills in the answers of a small example, and shows for each answer which smaller answers it was made from. */
final class ModelView {
    private static final double CELL = 56;
    private static final double GAP = 8;
    private static final Set<String> NEVER_TWICE = Set.of("one-step", "tree", "one-arm");

    private final Model model;
    private final Element[] cells;
    private final Element[] values;
    private final Element arrows;
    private final HTMLElement message;
    private final double left;
    private final double top;
    private int filled;
    private int chosen = -1;
    private int run;

    ModelView(HTMLElement host, Formula formula) {
        model = formula.model().solve();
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
            right = Math.max(right, x(p) + CELL + 6);
            bottom = Math.max(bottom, y(p) + CELL + 8);
        }
        // Arrows between neighbours in one row need room below it
        if (table && model.rows.length == 0) bottom += 46;
        HTMLElement stage = Dom.add(host, "div", "stage");
        Element svg = Dom.svg(stage, "svg", "viewBox", "0 0 " + right + " " + bottom, "style", "max-width:" + right * 1.15 + "px;min-width:" + Math.min(right, 430) + "px");
        for (int j = 0; j < model.columns.length; j++) {
            double x = left + j * (CELL + GAP) + CELL / 2;
            if (model.columnNotes.length > 0) label(svg, "note", x, 20, model.columnNotes[j]);
            label(svg, "head", x, top - 10, model.columns[j]);
        }
        for (int i = 0; i < model.rows.length; i++) label(svg, "row-name", 2, top + i * (CELL + GAP) + CELL / 2 + 5, model.rows[i]);
        for (int s = 0; s < model.parents.length; s++) {
            if (model.parents[s] < 0) continue;
            Model.Place a = model.places.get(s);
            Model.Place b = model.places.get(model.parents[s]);
            Dom.svg(svg, "path", "class", "edge", "d", "M" + (x(a) + CELL / 2) + " " + (y(a) + CELL / 2) + "L" + (x(b) + CELL / 2) + " " + (y(b) + CELL / 2));
        }
        for (int s = 0; s < cells.length; s++) cell(svg, s, table);
        arrows = Dom.svg(svg, "g", "class", "reads");
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        HTMLElement bar = Dom.add(host, "div", "controls");
        Dom.button(bar, "Fill it in again", "primary", this::play);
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
        return left + p.x() * (CELL + GAP);
    }

    private double y(Model.Place p) {
        return top + p.y() * (CELL + GAP);
    }

    private static Element label(Element parent, String cssClass, double x, double y, String text) {
        Element t = Dom.svg(parent, "text", "class", cssClass, "x", "" + x, "y", "" + y);
        t.setTextContent(text);
        return t;
    }

    private void cell(Element svg, int s, boolean table) {
        Model.Place p = model.places.get(s);
        Element g = Dom.svg(svg, "g", "tabindex", "0", "role", "button", "aria-label", p.name());
        boolean tree = model.parents.length > 0;
        Dom.svg(g, "rect", "x", "" + x(p), "y", "" + y(p), "width", "" + CELL, "height", "" + CELL, "rx", tree ? "28" : "6");
        if (!table && !tree) label(g, "head", x(p) + CELL / 2, y(p) - 8, p.name());
        if (tree) label(g, "value", x(p) + CELL / 2, y(p) + 17, p.name());
        values[s] = label(g, "", x(p) + CELL / 2, y(p) + CELL / 2 + (tree ? 14 : 6), "");
        EventTarget t = (EventTarget) g;
        t.addEventListener("click", e -> choose(s));
        t.addEventListener("mouseenter", e -> {
            if (filled == model.order.size()) choose(s);
        });
        t.addEventListener("focus", e -> choose(s));
        cells[s] = g;
    }

    private void play() {
        int mine = ++run;
        chosen = -1;
        filled = 0;
        Dom.text(message, "Each answer is written down as soon as the smaller ones are known.");
        draw();
        int pause = Math.max(60, Math.min(260, 2600 / model.order.size()));
        Window.setTimeout(() -> next(mine, pause), 250);
    }

    private void next(int mine, int pause) {
        if (mine != run) return;
        if (filled == model.order.size()) {
            finish();
            return;
        }
        filled++;
        draw();
        Window.setTimeout(() -> next(mine, pause), pause);
    }

    private void finish() {
        filled = model.order.size();
        choose(model.first());
    }

    private void choose(int s) {
        run++;
        filled = model.order.size();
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
        int[] place = new int[cells.length];
        for (int k = 0; k < model.order.size(); k++) place[model.order.get(k)] = k;
        for (int s = 0; s < cells.length; s++) {
            boolean known = model.isSolved(s) && place[s] < filled;
            boolean read = false;
            if (chosen >= 0) for (int r : model.reads[chosen]) read |= r == s;
            String last = chosen < 0 && known && place[s] == filled - 1 ? " chosen" : "";
            cells[s].setAttribute("class", "state" + (known ? " known" : model.isSolved(s) ? "" : " never") + (s == chosen ? " chosen" : last) + (read ? " read" : ""));
            values[s].setTextContent(known ? model.show(s) : "");
        }
        arrows.setTextContent("");
        // More arrows than this would cover the numbers. The green cells say the same
        if (chosen < 0 || model.reads[chosen].length > 3) return;
        for (int r : model.reads[chosen]) arrow(model.places.get(chosen), model.places.get(r));
    }

    /** From the edge of one cell to the edge of the other. In a single row the arrows go below the cells. */
    private void arrow(Model.Place a, Model.Place b) {
        double ax = x(a) + CELL / 2;
        double ay = y(a) + CELL / 2;
        double bx = x(b) + CELL / 2;
        double by = y(b) + CELL / 2;
        double cx;
        double cy;
        if (model.rows.length == 0 && model.columns.length > 0) {
            ay += CELL / 2;
            by += CELL / 2 + 5;
            cx = (ax + bx) / 2;
            cy = ay + 18 + 11 * Math.abs(a.x() - b.x());
        } else {
            double dx = bx - ax;
            double dy = by - ay;
            double length = Math.sqrt(dx * dx + dy * dy);
            // Longer arrows bend, so that they don't run through the numbers between
            double bend = length > 1.6 * CELL ? 22 : 0;
            cx = (ax + bx) / 2 - dy / length * bend;
            cy = (ay + by) / 2 + dx / length * bend;
            ax += dx / length * 20;
            ay += dy / length * 20;
            double ex = bx - cx;
            double ey = by - cy;
            double end = Math.sqrt(ex * ex + ey * ey);
            bx -= ex / end * 22;
            by -= ey / end * 22;
        }
        double ex = bx - cx;
        double ey = by - cy;
        double end = Math.sqrt(ex * ex + ey * ey);
        ex /= end;
        ey /= end;
        Dom.svg(arrows, "path", "d", "M" + ax + " " + ay + "Q" + cx + " " + cy + " " + bx + " " + by);
        Dom.svg(arrows, "path", "class", "tip", "d", "M" + bx + " " + by
                + "L" + (bx - 10 * ex - 5 * ey) + " " + (by - 10 * ey + 5 * ex)
                + "L" + (bx - 10 * ex + 5 * ey) + " " + (by - 10 * ey - 5 * ex) + "z");
    }
}
