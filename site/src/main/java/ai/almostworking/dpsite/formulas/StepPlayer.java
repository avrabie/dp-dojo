package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;

/** Back, Play, Next and a timeline for a list of moments. It starts by itself when the picture is on the screen. */
final class StepPlayer {
    private final int count;
    private final IntConsumer show;
    private final IntUnaryOperator millis;
    private final HTMLElement playButton;
    private final HTMLInputElement timeline;
    private int position;
    private boolean playing;
    private int timer;

    /** @param millis how long a moment stays */
    StepPlayer(HTMLElement host, HTMLElement stage, int count, String answer, IntConsumer show, IntUnaryOperator millis) {
        this.count = count;
        this.show = show;
        this.millis = millis;
        HTMLElement bar = Dom.add(host, "div", "controls");
        Dom.button(bar, "Back", "", () -> step(-1));
        playButton = Dom.button(bar, "Play", "primary", this::toggle);
        Dom.button(bar, "Next", "", () -> step(1));
        Dom.text(Dom.add(bar, "span", "answer"), answer);
        HTMLElement track = Dom.add(host, "div", "track");
        timeline = (HTMLInputElement) Dom.add(track, "input", "");
        timeline.setType("range");
        timeline.setAttribute("aria-label", "Step");
        timeline.setAttribute("min", "0");
        timeline.setAttribute("max", "" + (count - 1));
        timeline.onEvent("input", e -> {
            pause();
            show(Integer.parseInt(timeline.getValue()));
        });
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
        if (position == count - 1) show(0);
        playing = true;
        Dom.text(playButton, "Pause");
        schedule();
    }

    private void schedule() {
        timer = Window.setTimeout(() -> {
            // The reader went on to something else
            if (playButton.getClientHeight() == 0) return;
            show(position + 1);
            if (position == count - 1) pause();
            else schedule();
        }, millis.applyAsInt(position));
    }

    private void pause() {
        if (playing) Window.clearTimeout(timer);
        playing = false;
        Dom.text(playButton, "Play");
    }

    private void show(int target) {
        position = Math.max(0, Math.min(count - 1, target));
        timeline.setValue("" + position);
        show.accept(position);
    }
}
