package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.code.Highlighter;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.formulas.MaxSubarrayRun.Arrow;
import ai.almostworking.dpsite.formulas.MaxSubarrayRun.Known;
import ai.almostworking.dpsite.formulas.MaxSubarrayRun.Line;
import ai.almostworking.dpsite.formulas.MaxSubarrayRun.Moment;
import ai.almostworking.dpsite.formulas.MaxSubarrayRun.Way;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Plays Maximum Subarray. The calls of f are in the upper row and the calls of solve below them, so going down means "the
 * run starts here". Skip is blue, start is amber and go on is green, everywhere. A second tab shows what goes wrong with one function.
 */
public final class MaxSubarrayView {
    private static final double LEFT = 84;
    private static final double PITCH = 94;
    private static final double WIDTH = 86;
    private static final double END = 62;
    private static final double F_TOP = 48;
    private static final double HEAD = 28;
    private static final double SLOT = 24;
    private static final double SLOTS = 2 * SLOT + 8;
    private static final double SOLVE_TOP = F_TOP + HEAD + SLOTS + 34;

    private final boolean withCode;
    private final HTMLElement body;
    private final HTMLElement[] tabs = new HTMLElement[2];
    private MaxSubarrayRun run;
    private HTMLElement[] lines;
    private HTMLElement[] notes;
    private HTMLElement stage;
    private Element svg;
    private HTMLElement message;
    private double tiles;
    private double width;

    /** @param withCode false leaves the code out, for a page where the reader still has to write it */
    public MaxSubarrayView(HTMLElement host, boolean withCode) {
        this.withCode = withCode;
        StringBuilder numbers = new StringBuilder();
        for (int x : Formulas.GAINS) numbers.append(numbers.length() == 0 ? "" : ", ").append(MaxSubarrayRun.text(x));
        Dom.text(Dom.add(host, "p", "example"), "The numbers " + numbers + ".");
        HTMLElement bar = Dom.add(host, "div", "controls versions");
        tabs[0] = Dom.button(bar, "Two functions", "quiet", () -> open(true));
        tabs[1] = Dom.button(bar, "What if there is only one?", "quiet", () -> open(false));
        body = Dom.add(host, "div", "");
        open(true);
    }

    private void open(boolean two) {
        tabs[0].setAttribute("aria-pressed", "" + two);
        tabs[1].setAttribute("aria-pressed", "" + !two);
        body.setTextContent("");
        run = new MaxSubarrayRun(Formulas.GAINS, two);
        tiles = two ? SOLVE_TOP + HEAD + SLOTS + 42 : F_TOP + HEAD + SLOTS + 14;
        width = x(run.n - 1) + WIDTH + (two ? PITCH - WIDTH + END : 0) + 4;
        lines = new HTMLElement[0];
        if (withCode) code(two ? MaxSubarrayRun.TWO_FUNCTIONS : MaxSubarrayRun.ONE_FUNCTION);
        stage = Dom.add(body, "div", "stage choice subarray");
        svg = Dom.svg(stage, "svg", "viewBox", "0 0 " + width + " " + (tiles + 48), "role", "img", "aria-label",
                two ? "The calls of f, the calls of solve below them, and the run that they find" : "The calls of f, and the numbers that they add up",
                "style", "min-width:520px;max-width:" + width * 1.15 + "px");
        message = Dom.add(body, "p", "message");
        message.setAttribute("aria-live", "polite");
        new StepPlayer(body, stage, run.moments.size(), "Answer: " + run.answer() + (two ? "" : ", but it should be " + new MaxSubarrayRun(Formulas.GAINS, true).answer()), this::show, this::millis);
        if (two) Dom.text(Dom.add(body, "p", "soft"), "The picture looks up an answer of solve that it found before. " + (withCode ? "The code above has no memo, so it works it out again" : "Without a memo, it is worked out again")
                + ": " + run.n * (run.n + 1) / 2 + " calls of solve, where " + run.n + " answers are enough.");
    }

    private void code(String text) {
        HTMLElement pre = Dom.add(body, "pre", "running");
        String[] code = text.strip().split("\n");
        lines = new HTMLElement[code.length];
        notes = new HTMLElement[code.length];
        for (int k = 0; k < code.length; k++) {
            HTMLElement line = lines[k] = Dom.add(pre, "span", "");
            Highlighter.split(code[k].isEmpty() ? " " : code[k], (kind, part) -> Dom.text(Dom.add(line, "span", kind.isEmpty() ? "" : "java-" + kind), part));
            notes[k] = Dom.add(line, "span", "note");
        }
    }

    private int millis(int position) {
        Moment m = run.moments.get(position);
        if (m.wrong()) return 5000;
        // The way out repeats itself. The way back is where the reader has to think
        boolean out = m.line() == Line.SOLVE && m.open() && m.i() > 0 || !run.two && m.line() == Line.SKIP && m.i() > 0;
        return out ? 1800 : 3400;
    }

    private void show(int position) {
        Moment m = run.moments.get(position);
        // Without the code there are no variables and no lines to point at
        Dom.rich(message, withCode ? m.message() : m.message().replace("`current`", "“start here”").replace("`skip`", "“skip”").replace("`take`", "“take”")
                .replace("Now the next line: what", "What").replace("smaller than every number, so `max` never chooses it", "smaller than every number, so it never wins"));
        message.setClassName(m.wrong() ? "message bad" : "message");
        if (withCode) mark(m);
        svg.setTextContent("");
        draw(m);
        stage.setScrollLeft((int) ((x(m.i()) + WIDTH / 2) / width * stage.getScrollWidth() - stage.getClientWidth() / 2.0));
    }

    // The code

    private void mark(Moment m) {
        Known k = m.known();
        boolean inSolve = m.line() == Line.SOLVE || m.line() == Line.SOLVE_STOP;
        int c = m.caller();
        String[] note = new String[lines.length];
        note[0] = "i = " + c;
        int on;
        if (run.two) {
            on = switch (m.line()) {
                case STOP -> 1;
                case START -> 2;
                case SKIP -> 3;
                case BEST -> 4;
                case SOLVE_STOP -> 8;
                case SOLVE -> 9;
                case DONE -> -1;
            };
            if (m.line() == Line.STOP) note[1] = "yes, −∞";
            else {
                note[2] = value(k.start()[c]);
                if (k.start()[c] != null) note[3] = value(k.skip()[c]);
                if (k.f()[c] != null) note[4] = value(k.f()[c]);
            }
            if (inSolve) {
                note[7] = "i = " + m.i();
                if (m.line() == Line.SOLVE_STOP) note[8] = "yes, " + value(k.solve()[m.i()]);
                else note[9] = k.solve()[m.i()] == null ? "?" : value(k.solve()[m.i()]);
            }
        } else {
            on = switch (m.line()) {
                case STOP -> 1;
                case SKIP -> 2;
                case START -> 3;
                case BEST -> 4;
                default -> -1;
            };
            if (m.line() == Line.STOP) note[1] = "yes, " + value(k.f()[c]);
            else {
                note[2] = value(k.skip()[c]);
                if (k.skip()[c] != null) note[3] = value(k.start()[c]);
                if (k.f()[c] != null) note[4] = value(k.f()[c]);
            }
        }
        for (int l = 0; l < lines.length; l++) {
            lines[l].setClassName(l != on ? "" : m.line() == Line.SKIP ? "on skip" : m.line() == Line.START ? "on take" : m.line() == Line.SOLVE ? "on go-on" : "on");
            Dom.text(notes[l], note[l] == null ? "" : "  // " + note[l]);
        }
    }

    private static String value(Integer v) {
        return v == null ? "?" : MaxSubarrayRun.text(v);
    }

    // The picture

    private static double x(int i) {
        return LEFT + i * PITCH;
    }

    private void draw(Moment m) {
        Known k = m.known();
        boolean done = m.line() == Line.DONE;
        boolean inSolve = m.line() == Line.SOLVE || m.line() == Line.SOLVE_STOP;
        label("row-name", 0, F_TOP + HEAD + 4 + 17, "skip");
        label("row-name", 0, F_TOP + HEAD + 4 + SLOT + 4 + 17, !run.two ? "take" : withCode ? "current" : "start here");
        if (run.two) {
            label("row-name", 0, SOLVE_TOP + HEAD + 4 + 17, "stop here");
            label("row-name", 0, SOLVE_TOP + HEAD + 4 + SLOT + 4 + 17, "go on");
        }
        for (int i = 0; i < run.n; i++) {
            head(x(i), F_TOP, WIDTH, "f(" + i + ")", k.askedF()[i], k.f()[i], !done && !inSolve && m.i() == i);
            boolean last = !run.two && i == run.n - 1;
            boolean compared = k.f()[i] != null;
            boolean later = compared && MaxSubarrayRun.skips(k, i);
            double y = F_TOP + HEAD + 4;
            if (!last) {
                slot(x(i), y, "skip", k.skip()[i] != null ? value(k.skip()[i]) : isAsked(m, Way.SKIP, i) ? "?" : "", compared, later);
                String start = k.start()[i] == null ? isAsked(m, Way.START, i) ? "?" : "" : run.two || k.rest()[i] <= 0 ? value(k.start()[i]) : MaxSubarrayRun.sum(run.nums[i], k.rest()[i], "");
                slot(x(i), y + SLOT + 4, "take", start, compared, compared && !later);
            }
            if (run.two) {
                head(x(i), SOLVE_TOP, WIDTH, "solve(" + i + ")", k.askedSolve()[i], k.solve()[i], !done && inSolve && m.i() == i);
                boolean known = k.solve()[i] != null;
                boolean on = known && k.rest()[i] != null && k.rest()[i] > 0;
                y = SOLVE_TOP + HEAD + 4;
                slot(x(i), y, "stop-here", k.askedSolve()[i] && (inSolve || known || m.i() != i) ? value(run.nums[i]) : "", known, known && !on);
                if (i < run.n - 1) slot(x(i), y + SLOT + 4, "go-on", k.rest()[i] != null || isAsked(m, Way.GO_ON, i) ? MaxSubarrayRun.sum(run.nums[i], k.rest()[i], "") : "", known, on);
            }
        }
        if (run.two) head(x(run.n), F_TOP, END, "f(" + run.n + ")", k.askedF()[run.n], k.f()[run.n], m.line() == Line.STOP);
        numbers(m);
        for (Arrow a : m.arrows()) arrow(a, done);
    }

    private static boolean isAsked(Moment m, Way way, int i) {
        for (Arrow a : m.arrows()) if (a.way() == way && a.i() == i) return true;
        return false;
    }

    /** The name of a call on the left, and its answer on the right. */
    private void head(double x, double y, double w, String name, boolean asked, Integer answer, boolean here) {
        String on = here ? " here" : "";
        box("call-box" + (here ? " here" : answer != null ? " known" : asked ? " waits" : ""), x, y, w, HEAD);
        label("call-name" + on, x + 5, y + 18, name);
        label("call-value" + on, x + w - 6, y + 20, !asked ? "" : value(answer));
    }

    private void slot(double x, double y, String kind, String text, boolean compared, boolean wins) {
        String state = text.isEmpty() ? " empty" : !compared ? "" : wins ? " wins" : " loses";
        box("slot " + kind + state, x, y, WIDTH, SLOT);
        label("slot-text" + state, x + WIDTH / 2, y + SLOT / 2 + 5, text);
    }

    /** The numbers, with a band behind the ones that are in the run. A gap in it is red. */
    private void numbers(Moment m) {
        boolean[] in = m.run();
        int first = -1;
        int last = -1;
        for (int i = 0; i < run.n; i++) {
            if (!in[i]) continue;
            if (first < 0) first = i;
            last = i;
        }
        boolean done = m.line() == Line.DONE;
        for (int i = first; first >= 0 && i <= last; i++) {
            if (!in[i]) continue;
            int from = i;
            while (i < last && in[i + 1]) i++;
            box("band" + (m.open() ? " open" : ""), x(from) + 2, tiles, x(i) - x(from) + WIDTH - 4, 38);
        }
        for (int i = 0; i < run.n; i++) {
            boolean gap = first >= 0 && i > first && i < last && !in[i];
            double middle = x(i) + WIDTH / 2;
            boolean faint = !in[i] && !gap && (done || i < m.before());
            if (gap) Dom.svg(svg, "path", "class", "closed", "d", "M" + (middle - 18) + " " + (tiles + 5) + "l36 28m0 -28l-36 28");
            label("number" + (in[i] ? " in" : gap ? " gap" : faint ? " faint" : ""), middle, tiles + 26, value(run.nums[i]));
        }
        label("row-name", 0, tiles + 24, m.wrong() ? "not a run" : "the run");
    }

    private void arrow(Arrow a, boolean path) {
        boolean answers = a.value() != null;
        String css = switch (a.way()) {
            case SKIP -> "skip";
            case START, TAKE -> "take";
            case GO_ON -> "go-on";
        } + (answers || path ? "" : " asks");
        if (a.way() == Way.START) {
            double x = x(a.i()) + WIDTH / 2;
            double top = F_TOP + HEAD + SLOTS + 1;
            double bottom = SOLVE_TOP - 1;
            Dom.svg(svg, "path", "class", "arc " + css, "d", "M" + x + " " + top + "V" + bottom);
            Dom.svg(svg, "path", "class", "arc-tip " + css, "d", answers ? "M" + x + " " + top + "l-6 10h12z" : "M" + x + " " + bottom + "l-6 -10h12z");
            if (answers) pill(css, x + 26, (top + bottom) / 2, x + 26, bottom, a.value());
            return;
        }
        // Skip and take go over the boxes of f, and going on goes under the boxes of solve
        boolean below = a.way() == Way.GO_ON;
        double side = below ? 1 : -1;
        double y = below ? SOLVE_TOP + HEAD + SLOTS + 1 : F_TOP - 2;
        double ax = x(a.i()) + WIDTH * .7;
        double bx = x(a.i() + 1) + (a.i() + 1 == run.n ? END : WIDTH) * .3;
        double by = below && a.i() + 1 == run.n - 1 ? y - SLOT - 4 : y;
        double bend = y + side * 38;
        Dom.svg(svg, "path", "class", "arc " + css, "d", "M" + ax + " " + y + "C" + ax + " " + bend + " " + bx + " " + bend + " " + bx + " " + by);
        Dom.svg(svg, "path", "class", "arc-tip " + css, "d", "M" + (answers ? ax : bx) + " " + (answers ? y : by) + "l-6 " + side * 10 + "h12z");
        if (answers) pill(css, (ax + bx) / 2, y + side * 28, bx, by, a.value());
    }

    /** The answer travels from the call that found it to the call that asked. */
    private void pill(String css, double x, double y, double fromX, double fromY, int value) {
        Element g = Dom.svg(svg, "g", "class", "travels", "style", "--from:" + (fromX - x) + "px;--down:" + (fromY - y) + "px");
        Dom.svg(g, "rect", "class", "pill " + css, "x", "" + (x - 17), "y", "" + (y - 11), "width", "34", "height", "22", "rx", "11");
        Dom.svg(g, "text", "class", "pill-text", "x", "" + x, "y", "" + (y + 5)).setTextContent(value(value));
    }

    private void box(String css, double x, double y, double w, double h) {
        Dom.svg(svg, "rect", "class", css, "x", "" + x, "y", "" + y, "width", "" + w, "height", "" + h, "rx", "6");
    }

    private void label(String css, double x, double y, String text) {
        Dom.svg(svg, "text", "class", css, "x", "" + x, "y", "" + y).setTextContent(text);
    }
}
