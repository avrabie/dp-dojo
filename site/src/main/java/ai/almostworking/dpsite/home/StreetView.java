package ai.almostworking.dpsite.home;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.home.Street.Phase;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/** Walks down the street from the first house, tries both choices at each one, and brings the answers back. */
public final class StreetView {
    private static final double LEFT = 60;
    private static final double PITCH = 88;
    private static final double CELL = 78;
    private static final double END = 48;
    private static final double TOP = 100;

    private final Street street = new Street(4, 9, 3, 1, 8, 2);
    private final int n = street.money.length;
    private final Element picture;
    private final HTMLElement message;
    private final HTMLElement back;
    private final HTMLElement next;
    private final HTMLElement play;
    private int position;
    private boolean playing;
    private int timer;

    public StreetView(HTMLElement host) {
        picture = Dom.svg(host, "svg", "viewBox", "0 -8 " + (LEFT + n * PITCH + END + 2) + " 314", "role", "img", "aria-label",
                "A street of " + n + " houses. Below each house: what you get when you skip it, when you rob it, and the larger of the two");
        message = Dom.add(host, "p", "street-message");
        message.setAttribute("aria-live", "polite");
        HTMLElement buttons = Dom.add(host, "div", "street-buttons");
        next = Dom.button(buttons, "Next", "primary", () -> {
            pause();
            show(position == street.steps() - 1 ? 0 : position + 1);
        });
        back = Dom.button(buttons, "Back", "", () -> {
            pause();
            show(position - 1);
        });
        play = Dom.button(buttons, "Play", "", this::toggle);
        show(0);
    }

    private void toggle() {
        if (playing) {
            pause();
            return;
        }
        playing = true;
        Dom.text(play, "Pause");
        if (position == street.steps() - 1) show(0);
        schedule();
    }

    private void schedule() {
        // On the way out each house says the same. The first one and the way back need more time
        boolean quick = position > 0 && street.step(position).phase() == Phase.ASK;
        timer = Window.setTimeout(() -> {
            show(position + 1);
            if (position == street.steps() - 1) pause();
            else schedule();
        }, quick ? 2200 : position == 0 ? 5500 : 3800);
    }

    private void pause() {
        if (playing) Window.clearTimeout(timer);
        playing = false;
        Dom.text(play, "Play");
    }

    private void show(int target) {
        position = Math.max(0, Math.min(street.steps() - 1, target));
        Street.Step step = street.step(position);
        Dom.text(message, street.says(step));
        Dom.text(next, step.phase() == Phase.DONE ? "Again" : "Next");
        if (position == 0) back.setAttribute("disabled", "");
        else back.removeAttribute("disabled");
        draw(step);
    }

    private void draw(Street.Step step) {
        picture.setTextContent("");
        text("row", 0, 208, "skip");
        text("row", 0, 244, "rob");
        text("row", 0, 288, "best");
        boolean[] plan = street.plan();
        for (int i = 0; i < n; i++) house(step, i, plan[i]);
        boolean ended = step.phase() != Phase.ASK;
        double middle = x(n) + END / 2;
        text("end", middle, TOP + 58, "end");
        box("best" + (ended ? " known" : ""), x(n), 262, END, 42);
        text("best" + (ended ? " known" : ""), middle, 291, ended ? "0" : "");
        if (step.phase() == Phase.ASK || step.phase() == Phase.ANSWER) {
            arrow(step, false);
            arrow(step, true);
        }
    }

    private void house(Street.Step step, int i, boolean robbed) {
        boolean asked = step.phase() != Phase.ASK || i <= step.house();
        boolean known = step.phase() == Phase.DONE || step.phase() == Phase.ANSWER && i >= step.house();
        boolean here = i == step.house() && step.phase() != Phase.DONE;
        String state = here ? " here" : step.phase() == Phase.DONE ? robbed ? " robbed" : " skipped" : "";
        double middle = x(i) + CELL / 2;
        double roof = TOP + 28;
        Dom.svg(picture, "path", "class", "home" + state, "d", "M" + x(i) + " " + roof + "L" + middle + " " + TOP + "L" + (x(i) + CELL) + " " + roof
                + "H" + (x(i) + CELL - 7) + "V" + (TOP + 74) + "H" + (x(i) + 7) + "V" + roof + "z");
        text("money" + state, middle, TOP + 58, "" + street.money[i]);
        boolean robs = street.robs(i);
        String skip = !asked ? " empty" : !known ? "" : robs ? " loses" : " wins";
        String rob = !asked ? " empty" : !known ? "" : robs ? " wins" : " loses";
        cell("skip" + skip, i, 186, !asked ? "" : known ? "" + street.skip(i) : "?");
        cell("rob" + rob, i, 222, !asked ? "" : street.money[i] + "+" + (known ? "" + street.best(i + 2) : "?"));
        box("best" + (known ? " known" : ""), x(i), 262, CELL, 42);
        text("best" + (known ? " known" : ""), middle, 291, known ? "" + street.best(i) : asked ? "?" : "");
    }

    /** Skip goes to the next house, and rob jumps over it. On the way back the arrow carries the answer. */
    private void arrow(Street.Step step, boolean rob) {
        int i = step.house();
        int to = Math.min(n, i + (rob ? 2 : 1));
        boolean answer = step.phase() == Phase.ANSWER;
        double ax = x(i) + CELL * (rob ? .3 : .62);
        double bx = x(to) + (to == n ? END : CELL) * (rob ? .62 : .32);
        double high = rob ? 118 : 58;
        double y = TOP - 4;
        String css = (rob ? "rob" : "skip") + (answer ? "" : " asks");
        Dom.svg(picture, "path", "class", "arc " + css, "d", "M" + ax + " " + y + "C" + ax + " " + (y - high) + " " + bx + " " + (y - high) + " " + bx + " " + y);
        Dom.svg(picture, "path", "class", "tip " + css, "d", "M" + (answer ? ax : bx) + " " + (y + 5) + "l-7 -13h14z");
        double px = (ax + bx) / 2;
        double py = y - high * .75;
        Element pill = Dom.svg(picture, "g", "class", answer ? "travels" : "", "style", "--from:" + (bx - px) + "px;--down:" + (y - py) + "px");
        String words = answer ? "" + street.best(i + (rob ? 2 : 1)) : rob ? "rob" : "skip";
        double w = answer ? 38 : 56;
        Dom.svg(pill, "rect", "class", "pill " + css, "x", "" + (px - w / 2), "y", "" + (py - 14), "width", "" + w, "height", "28", "rx", "14");
        Dom.svg(pill, "text", "class", "pill-text", "x", "" + px, "y", "" + (py + 6)).setTextContent(words);
    }

    private static double x(int i) {
        return LEFT + i * PITCH;
    }

    private void cell(String css, int i, double y, String words) {
        box("try " + css, x(i), y, CELL, 32);
        text("try " + css, x(i) + CELL / 2, y + 23, words);
    }

    private void box(String css, double x, double y, double w, double h) {
        Dom.svg(picture, "rect", "class", css, "x", "" + x, "y", "" + y, "width", "" + w, "height", "" + h, "rx", "6");
    }

    private void text(String css, double x, double y, String words) {
        Dom.svg(picture, "text", "class", css, "x", "" + x, "y", "" + y).setTextContent(words);
    }
}
