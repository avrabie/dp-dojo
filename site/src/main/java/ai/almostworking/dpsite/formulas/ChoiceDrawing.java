package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.formulas.Choice.Line;
import org.teavm.jso.dom.xml.Element;

/** Draws one moment of a {@link ChoiceRun}: a box for each call, a place for each of its two variables, and the arrows. */
abstract class ChoiceDrawing {
    final ChoiceRun run;
    final Choice choice;
    final double width;
    final double height;
    Element svg;

    private ChoiceDrawing(ChoiceRun run, double width, double height) {
        this.run = run;
        this.choice = run.choice;
        this.width = width;
        this.height = height;
    }

    static ChoiceDrawing of(ChoiceRun run) {
        return run.choice instanceof Choice.Bag ? new Table(run) : new Row(run);
    }

    final void draw(Element svg, ChoiceRun.Moment m) {
        this.svg = svg;
        svg.setTextContent("");
        draw(m);
    }

    abstract void draw(ChoiceRun.Moment m);

    /** Where a call is, from 0 on the left to 1 on the right. */
    abstract double across(int s);

    final void label(String cssClass, double x, double y, String text) {
        Dom.svg(svg, "text", "class", cssClass, "x", "" + x, "y", "" + y).setTextContent(text);
    }

    final void box(String cssClass, double x, double y, double w, double h) {
        Dom.svg(svg, "rect", "class", cssClass, "x", "" + x, "y", "" + y, "width", "" + w, "height", "" + h, "rx", "6");
    }

    static boolean isRunning(ChoiceRun.Moment m, int s) {
        return s == m.call() && m.line() != Line.DONE;
    }

    static String boxState(ChoiceRun.Moment m, int s) {
        return isRunning(m, s) ? " here" : m.answer()[s] != null ? " known" : m.called()[s] ? " waits" : "";
    }

    static String value(ChoiceRun.Moment m, int s) {
        return m.answer()[s] != null ? "" + m.answer()[s] : m.called()[s] ? "?" : "";
    }

    /** The two variables of a call. The winner is marked as soon as both are known. */
    final void slots(ChoiceRun.Moment m, int s, double x, double y, double w, double h, double step) {
        Integer first = m.first()[s];
        Integer second = m.second()[s];
        boolean heavy = first != null && choice.askSecond(s) < 0;
        boolean compared = first != null && (second != null || heavy);
        boolean secondWins = compared && !heavy && choice.secondWins(first, second);
        slot(x, y, w, h, "skip", !m.called()[s] ? "" : first == null ? "?" : "" + first, compared, compared && !secondWins);
        slot(x, y + step, w, h, "take", first == null ? "" : heavy ? "too heavy" : choice.secondText(s, second, ""), compared, secondWins);
    }

    private void slot(double x, double y, double w, double h, String kind, String text, boolean compared, boolean wins) {
        String state = text.isEmpty() ? " empty" : !compared ? "" : wins ? " wins" : " loses";
        box("slot " + kind + state, x, y, w, h);
        label("slot-text" + state, x + w / 2, y + h / 2 + 5, text);
    }

    /** The number travels from the call that answers to the call that asked. */
    final void pill(String css, double x, double y, double fromX, double fromY, int value) {
        Element g = Dom.svg(svg, "g", "class", "travels", "style", "--from:" + (fromX - x) + "px;--down:" + (fromY - y) + "px");
        Dom.svg(g, "rect", "class", "pill " + css, "x", "" + (x - 17), "y", "" + (y - 12), "width", "34", "height", "24", "rx", "12");
        Dom.svg(g, "text", "class", "pill-text", "x", "" + x, "y", "" + (y + 5)).setTextContent("" + value);
    }

    static String css(ChoiceRun.Arrow a, boolean path) {
        return (a.second() ? "take" : "skip") + (a.value() != null || path ? "" : " asks");
    }

    /** Houses or steps next to each other. The arrows are above: a short one to the next, and a high one over it. */
    private static final class Row extends ChoiceDrawing {
        private static final double LEFT = 46;
        private static final double PITCH = 88;
        private static final double WIDTH = 78;
        private static final double END_PITCH = 58;
        private static final double END_WIDTH = 52;
        private static final double TOP = 84;

        private final int[] a;
        private final boolean stairs;

        Row(ChoiceRun run) {
            super(run, LEFT + (run.choice.states - 2) * PITCH + END_PITCH + END_WIDTH + 4, 286);
            stairs = run.choice instanceof Choice.Stairs;
            a = stairs ? ((Choice.Stairs) run.choice).a : ((Choice.Houses) run.choice).a;
        }

        private double x(int i) {
            return LEFT + Math.min(i, a.length) * PITCH + Math.max(0, i - a.length) * END_PITCH;
        }

        private double width(int i) {
            return i < a.length ? WIDTH : END_WIDTH;
        }

        @Override void draw(ChoiceRun.Moment m) {
            for (int i = 0; i < choice.states; i++) {
                String here = isRunning(m, i) ? " here" : "";
                double middle = x(i) + width(i) / 2;
                box("call-box" + boxState(m, i), x(i), TOP, width(i), 52);
                label("call-name" + here, middle, TOP + 17, i < a.length ? choice.name(i) : "f(" + i + ")");
                label("call-value" + here, middle, TOP + 41, value(m, i));
                if (i >= a.length) {
                    label("no-house", middle, TOP + 84, stairs ? "top" : "end");
                    continue;
                }
                if (stairs) step(m, i, middle);
                else house(m, i, middle);
                slots(m, i, x(i), 201, WIDTH, 28, 34);
            }
            label("row-name", 0, 219, choice.first);
            label("row-name", 0, 253, choice.second);
            boolean done = m.line() == Line.DONE;
            for (ChoiceRun.Arrow arrow : m.arrows()) if (!done || stairs || arrow.asked() < a.length) arrow(arrow, done);
        }

        @Override double across(int i) {
            return (x(i) + width(i) / 2) / width;
        }

        private void house(ChoiceRun.Moment m, int i, double middle) {
            boolean done = m.line() == Line.DONE;
            boolean taking = done && run.path().contains(i) && run.takesSecond(i);
            boolean closed = false;
            for (ChoiceRun.Arrow arrow : m.arrows()) {
                if (done || !arrow.second()) continue;
                taking |= arrow.asker() == i;
                closed |= arrow.asker() == i - 1;
            }
            boolean faint = closed || (done ? !taking : i == m.call() && m.line() == Line.FIRST);
            Dom.svg(svg, "path", "class", "home" + (taking ? " taking" : faint ? " skipping" : ""), "d", "M" + (middle - 27) + " 163L" + middle + " 144L" + (middle + 27) + " 163M"
                    + (middle - 21) + " 163V194H" + (middle + 21) + "V163z");
            label("money" + (faint ? " skipping" : ""), middle, 184, "" + a[i]);
            if (closed) Dom.svg(svg, "path", "class", "closed", "d", "M" + (middle - 22) + " 150L" + (middle + 22) + " 194M" + (middle + 22) + " 150L" + (middle - 22) + " 194");
        }

        /** A step with its price. Every step is a little higher than the one before. */
        private void step(ChoiceRun.Moment m, int i, double middle) {
            boolean done = m.line() == Line.DONE;
            boolean on = done ? run.path().contains(i) : i == m.call();
            double top = 170 - 24.0 * i / Math.max(1, a.length - 1);
            Dom.svg(svg, "path", "class", "home" + (on ? " standing" : done ? " skipping" : ""), "d", "M" + (middle - WIDTH / 2) + " 195V" + top + "H" + (middle + WIDTH / 2) + "V195z");
            label("money" + (on ? " standing" : done ? " skipping" : ""), middle, 190, "" + a[i]);
        }

        private void arrow(ChoiceRun.Arrow a, boolean path) {
            // The two directions of a short arrow never meet a high one at the same point
            double ax = x(a.asker()) + width(a.asker()) * (a.second() ? .5 : .72);
            double bx = x(a.asked()) + width(a.asked()) * (a.second() ? .5 : .28);
            double height = a.second() ? 100 : 52;
            double y = TOP - 3;
            String css = css(a, path);
            Dom.svg(svg, "path", "class", "arc " + css, "d", "M" + ax + " " + y + "C" + ax + " " + (y - height) + " " + bx + " " + (y - height) + " " + bx + " " + y);
            Dom.svg(svg, "path", "class", "arc-tip " + css, "d", "M" + (a.value() != null ? ax : bx) + " " + (y + 3) + "l-6 -11h12z");
            if (a.value() != null) pill(css, (ax + bx) / 2, y - height * .75, bx, y, a.value());
        }
    }

    /** Items down and room across. Skip goes straight down, and take goes down and to the left, because it uses up room. */
    private static final class Table extends ChoiceDrawing {
        private static final double LEFT = 76;
        private static final double PITCH = 96;
        private static final double WIDTH = 88;
        private static final double TOP = 30;
        private static final double CELL = 86;
        private static final double GAP = 44;
        private static final double LAST = 40;

        private final Choice.Bag bag;

        Table(ChoiceRun run) {
            super(run, LEFT + ((Choice.Bag) run.choice).bag * PITCH + WIDTH + 4, TOP + ((Choice.Bag) run.choice).weight.length * (CELL + GAP) + LAST + 4);
            bag = (Choice.Bag) run.choice;
        }

        private double x(int s) {
            return LEFT + bag.room(s) * PITCH;
        }

        private double y(int s) {
            return TOP + bag.item(s) * (CELL + GAP);
        }

        @Override double across(int s) {
            return (x(s) + WIDTH / 2) / width;
        }

        /** A full bag is a stop too, so its box has no variables. */
        private double height(int s) {
            return bag.isStop(s) ? LAST : CELL;
        }

        @Override void draw(ChoiceRun.Moment m) {
            boolean done = m.line() == Line.DONE;
            label("row-name", 0, 18, "room left");
            for (int room = 0; room <= bag.bag; room++) label("head", LEFT + room * PITCH + WIDTH / 2, 18, room + " kg");
            for (int i = 0; i < bag.weight.length; i++) {
                double y = TOP + i * (CELL + GAP);
                boolean taking = false;
                for (ChoiceRun.Arrow a : m.arrows()) taking |= a.second() && bag.item(a.asker()) == i;
                label("row-name item" + (taking ? " taking" : ""), 0, y + 16, bag.weight[i] + " kg");
                label("row-name", 0, y + 33, "worth " + bag.value[i]);
                label("row-name", 0, y + 55, choice.first);
                label("row-name", 0, y + 76, choice.second);
            }
            label("row-name", 0, TOP + bag.weight.length * (CELL + GAP) + 24, "no items");
            for (int s = 0; s < choice.states; s++) {
                boolean stop = bag.isStop(s);
                String here = isRunning(m, s) ? " here" : "";
                box("call-box" + (m.called()[s] ? boxState(m, s) : " unasked"), x(s), y(s), WIDTH, height(s));
                if (!m.called()[s]) continue;
                double middle = x(s) + WIDTH / 2;
                label("call-name" + here, middle, y(s) + 14, choice.name(s));
                label("call-value" + here, middle, y(s) + 33, value(m, s));
                if (!stop) slots(m, s, x(s) + 5, y(s) + 41, WIDTH - 10, 19, 21);
            }
            for (ChoiceRun.Arrow a : m.arrows()) arrow(a, done);
        }

        private void arrow(ChoiceRun.Arrow a, boolean path) {
            double side = a.second() ? .28 : .72;
            double ax = x(a.asker()) + WIDTH * side;
            double ay = y(a.asker()) + height(a.asker()) + 2;
            double bx = x(a.asked()) + WIDTH * side;
            double by = y(a.asked()) - 2;
            String css = css(a, path);
            Dom.svg(svg, "path", "class", "arc " + css, "d", "M" + ax + " " + ay + "C" + ax + " " + (ay + 30) + " " + bx + " " + (by - 30) + " " + bx + " " + by);
            Dom.svg(svg, "path", "class", "arc-tip " + css, "d", a.value() != null ? "M" + ax + " " + (ay - 2) + "l-6 10h12z" : "M" + bx + " " + (by + 2) + "l-6 -10h12z");
            if (a.value() != null) pill(css, (ax + bx) / 2, (ay + by) / 2 + 3, bx, by, a.value());
        }
    }
}
