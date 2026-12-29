package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.code.Highlighter;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Plays a formula with two calls next to its code. Each call has a place for skip and one for take, because one
 * question mark can't show which of the two lines is running. Skip is blue and take is amber, everywhere.
 */
final class ChoiceView {
    private static final double LEFT = 46;
    private static final double PITCH = 88;
    private static final double WIDTH = 78;
    private static final double END_PITCH = 58;
    private static final double END_WIDTH = 52;
    private static final double TOP = 84;

    private final ChoiceRun run;
    private final HTMLElement[] lines;
    private final HTMLElement[] notes;
    private final Element picture;
    private final HTMLElement message;
    private final HTMLElement playButton;
    private final HTMLInputElement timeline;
    private int position;
    private boolean playing;
    private int timer;

    ChoiceView(HTMLElement host, Formula formula, int... numbers) {
        run = new ChoiceRun(numbers);
        Dom.text(Dom.add(host, "p", "example"), formula.example() + ".");

        HTMLElement pre = Dom.add(host, "pre", "running");
        String[] code = formula.code().strip().split("\n");
        lines = new HTMLElement[code.length];
        notes = new HTMLElement[code.length];
        for (int k = 0; k < code.length; k++) {
            HTMLElement line = lines[k] = Dom.add(pre, "span", "");
            Highlighter.split(code[k], (kind, text) -> Dom.text(Dom.add(line, "span", kind.isEmpty() ? "" : "java-" + kind), text));
            notes[k] = Dom.add(line, "span", "note");
        }

        HTMLElement stage = Dom.add(host, "div", "stage choice");
        double right = x(run.a.length + 1) + END_WIDTH + 4;
        picture = Dom.svg(stage, "svg", "viewBox", "0 0 " + right + " 286", "role", "img", "aria-label", "The calls, with skip and take for each house",
                "style", "min-width:520px;max-width:" + right * 1.15 + "px");
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");

        HTMLElement bar = Dom.add(host, "div", "controls");
        Dom.button(bar, "Back", "", () -> step(-1));
        playButton = Dom.button(bar, "Play", "primary", this::toggle);
        Dom.button(bar, "Next", "", () -> step(1));
        Dom.text(Dom.add(bar, "span", "answer"), "Answer: " + run.answer());
        HTMLElement track = Dom.add(host, "div", "track");
        timeline = (HTMLInputElement) Dom.add(track, "input", "");
        timeline.setType("range");
        timeline.setAttribute("aria-label", "Step");
        timeline.setAttribute("min", "0");
        timeline.setAttribute("max", "" + (run.moments.size() - 1));
        timeline.onEvent("input", e -> {
            pause();
            show(Integer.parseInt(timeline.getValue()));
        });
        long plain = formula.model().solve().plainCalls();
        Dom.text(Dom.add(host, "p", "soft"), "The picture looks up an answer that it found before. The code above has no memo, so it works it out again: "
                + plain + " calls, where " + (run.a.length + 2) + " answers are enough.");

        show(0);
        if (Motion.isReduced()) return;
        boolean[] started = {false};
        Motion.whenSeen(stage, seen -> {
            if (!seen || started[0]) return;
            started[0] = true;
            if (position == 0 && !playing) toggle();
        });
    }

    private void step(int by) {
        pause();
        show(position + by);
    }

    private void toggle() {
        if (playing) {
            pause();
            return;
        }
        if (position == run.moments.size() - 1) show(0);
        playing = true;
        Dom.text(playButton, "Pause");
        schedule();
    }

    private void schedule() {
        ChoiceRun.Moment m = run.moments.get(position);
        // The way out says the same for each house. The way back is where the reader has to think
        int pause = m.line() == ChoiceRun.Line.SKIP && m.call() > 0 ? 1500 : 2800;
        timer = Window.setTimeout(() -> {
            // The reader went on to another formula
            if (!playButton.getOwnerDocument().getDocumentElement().contains(playButton)) return;
            show(position + 1);
            if (position == run.moments.size() - 1) pause();
            else schedule();
        }, pause);
    }

    private void pause() {
        if (playing) Window.clearTimeout(timer);
        playing = false;
        Dom.text(playButton, "Play");
    }

    private void show(int target) {
        position = Math.max(0, Math.min(run.moments.size() - 1, target));
        ChoiceRun.Moment m = run.moments.get(position);
        timeline.setValue("" + position);
        Dom.rich(message, m.message());
        code(m);
        picture.setTextContent("");
        for (int i = 0; i < m.answer().length; i++) {
            if (i < run.a.length) house(m, i);
            answer(m, i);
        }
        label("row-name", 0, 219, "skip");
        label("row-name", 0, 253, "take");
        for (ChoiceRun.Arrow arrow : m.arrows()) arrow(arrow, m.line() == ChoiceRun.Line.DONE);
    }

    /** The line that runs, and what its variables hold in this call. */
    private void code(ChoiceRun.Moment m) {
        int i = m.call();
        boolean done = m.line() == ChoiceRun.Line.DONE;
        for (int k = 0; k < lines.length; k++) lines[k].setClassName(!done && k == m.line().ordinal() + 1 ? "on " + m.line().name().toLowerCase() : "");
        boolean stop = m.line() == ChoiceRun.Line.STOP;
        boolean max = m.line() == ChoiceRun.Line.MAX || done;
        note(0, "i = " + i);
        note(1, stop ? "yes, 0" : "");
        note(2, stop ? "" : m.skip()[i] == null ? "?" : "" + m.skip()[i]);
        note(3, stop || m.skip()[i] == null ? "" : m.take()[i] == null ? run.a[i] + " + ?" : sum(i, m.take()[i], " "));
        note(4, max ? "" + m.answer()[i] : "");
    }

    private void note(int line, String text) {
        Dom.text(notes[line], text.isEmpty() ? "" : "  // " + text);
    }

    private String sum(int i, int take, String space) {
        return run.a[i] + space + "+" + space + (take - run.a[i]) + space + "=" + space + take;
    }

    private double x(int i) {
        int n = run.a.length;
        return LEFT + Math.min(i, n) * PITCH + Math.max(0, i - n) * END_PITCH;
    }

    private double width(int i) {
        return i < run.a.length ? WIDTH : END_WIDTH;
    }

    private Element label(String cssClass, double x, double y, String text) {
        Element t = Dom.svg(picture, "text", "class", cssClass, "x", "" + x, "y", "" + y);
        t.setTextContent(text);
        return t;
    }

    private void box(String cssClass, double x, double y, double w, double h) {
        Dom.svg(picture, "rect", "class", cssClass, "x", "" + x, "y", "" + y, "width", "" + w, "height", "" + h, "rx", "6");
    }

    private void answer(ChoiceRun.Moment m, int i) {
        boolean here = i == m.call() && m.line() != ChoiceRun.Line.DONE;
        boolean known = m.answer()[i] != null;
        box("call-box" + (here ? " here" : known ? " known" : m.called()[i] ? " waits" : ""), x(i), TOP, width(i), 52);
        double middle = x(i) + width(i) / 2;
        label("call-name" + (here ? " here" : ""), middle, TOP + 17, i < run.a.length ? ChoiceRun.name(i) : "f(" + i + ")");
        label("call-value" + (here ? " here" : ""), middle, TOP + 41, known ? "" + m.answer()[i] : m.called()[i] ? "?" : "");
        if (i >= run.a.length) label("no-house", middle, TOP + 84, "end");
    }

    private void house(ChoiceRun.Moment m, int i) {
        boolean done = m.line() == ChoiceRun.Line.DONE;
        boolean taking = done ? run.taken().contains(i) : i == m.call() && m.line() == ChoiceRun.Line.TAKE;
        boolean closed = false;
        for (ChoiceRun.Arrow arrow : m.arrows()) {
            if (!done && arrow.take()) {
                taking |= arrow.asker() == i;
                closed |= arrow.asker() == i - 1;
            }
        }
        boolean skipping = done ? !taking : i == m.call() && m.line() == ChoiceRun.Line.SKIP;
        double middle = x(i) + WIDTH / 2;
        String state = "home" + (taking ? " taking" : skipping || closed ? " skipping" : "");
        Dom.svg(picture, "path", "class", state, "d", "M" + (middle - 27) + " 163L" + middle + " 144L" + (middle + 27) + " 163M" + (middle - 21) + " 163V194H" + (middle + 21) + "V163z");
        label("money" + (skipping || closed ? " skipping" : ""), middle, 184, "" + run.a[i]);
        if (closed) Dom.svg(picture, "path", "class", "closed", "d", "M" + (middle - 22) + " 150L" + (middle + 22) + " 194M" + (middle + 22) + " 150L" + (middle - 22) + " 194");

        Integer skip = m.skip()[i];
        Integer take = m.take()[i];
        boolean compared = skip != null && take != null;
        slot(i, 201, "skip", m.called()[i] ? skip == null ? "?" : "" + skip : "", compared, compared && skip >= take);
        slot(i, 235, "take", skip == null ? "" : take == null ? run.a[i] + "+?" : sum(i, take, ""), compared, compared && take > skip);
    }

    private void slot(int i, double y, String kind, String text, boolean compared, boolean wins) {
        String state = text.isEmpty() ? " empty" : !compared ? "" : wins ? " wins" : " loses";
        box("slot " + kind + state, x(i), y, WIDTH, 28);
        label("slot-text" + state, x(i) + WIDTH / 2, y + 19, text);
    }

    /** Above the calls: a short arrow to the neighbour for skip, and a high one over the neighbour for take. */
    private void arrow(ChoiceRun.Arrow a, boolean path) {
        // The two directions of a skip never meet a take at the same point
        double ax = x(a.asker()) + width(a.asker()) * (a.take() ? .5 : .72);
        double bx = x(a.asked()) + width(a.asked()) * (a.take() ? .5 : .28);
        double height = a.take() ? 100 : 52;
        double y = TOP - 3;
        boolean back = a.value() != null;
        String css = (a.take() ? "take" : "skip") + (back || path ? "" : " asks");
        Dom.svg(picture, "path", "class", "arc " + css, "d", "M" + ax + " " + y + "C" + ax + " " + (y - height) + " " + bx + " " + (y - height) + " " + bx + " " + y);
        double tip = back ? ax : bx;
        Dom.svg(picture, "path", "class", "arc-tip " + css, "d", "M" + tip + " " + (y + 3) + "l-6 -11h12z");
        // The number travels from the call that answers to the call that asked
        double middle = (ax + bx) / 2;
        double top = y - height * .75;
        if (!back) return;
        Element g = Dom.svg(picture, "g", "class", "travels", "style", "--from:" + (bx - middle) + "px;--down:" + (y - top) + "px");
        Dom.svg(g, "rect", "class", "pill " + css, "x", "" + (middle - 17), "y", "" + (top - 12), "width", "34", "height", "24", "rx", "12");
        Dom.svg(g, "text", "class", "pill-text", "x", "" + middle, "y", "" + (top + 5)).setTextContent("" + a.value());
    }
}
