package ai.almostworking.dpsite.player;

import ai.almostworking.dpsite.draw.ArrayView;
import ai.almostworking.dpsite.draw.Dom;
import java.util.List;
import java.util.function.Function;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;
import org.teavm.jso.dom.html.HTMLSelectElement;
import org.teavm.jso.dom.xml.Element;
import org.teavm.jso.dom.xml.NodeList;

/**
 * Plays the recorded steps of a level. The algorithm has already finished when this starts,
 * so going back is as easy as going forward.
 */
public final class Player {
    private final Function<int[], List<Frame>> algorithm;
    private final Function<String, int[]> parse;
    private final String[] rowNames;
    private final int parentRow;
    private final HTMLElement stage;
    private final HTMLElement message;
    private final HTMLElement calls;
    private final HTMLElement code;
    private final HTMLElement playButton;
    private final HTMLElement backButton;
    private final HTMLElement nextButton;
    private final HTMLElement counter;
    private final HTMLElement error;
    private final HTMLInputElement timeline;
    private final HTMLInputElement numbers;
    private final HTMLSelectElement speed;

    private ArrayView view;
    private List<Frame> frames;
    private int position;
    private boolean playing;
    private int timer;

    /** The host element holds the code listing, a pre with class "code". */
    public Player(HTMLElement host, int[] start, Function<int[], List<Frame>> algorithm, int parentRow, String... rowNames) {
        this(host, start, algorithm, Numbers::parse, "Next number", parentRow, rowNames);
    }

    /**
     * @param parse         reads the numbers that the student types, and throws IllegalArgumentException with a message
     * @param chapterLabel  the button that jumps to the next frame with chapter set
     */
    public Player(HTMLElement host, int[] start, Function<int[], List<Frame>> algorithm, Function<String, int[]> parse,
                  String chapterLabel, int parentRow, String... rowNames) {
        this.algorithm = algorithm;
        this.parse = parse;
        this.rowNames = rowNames;
        this.parentRow = parentRow;
        this.code = host.querySelector(".code");

        HTMLElement left = Dom.el("div", "player-main");
        host.insertBefore(left, host.getFirstChild());

        stage = Dom.add(left, "div", "stage");
        calls = Dom.add(left, "p", "calls-open");
        calls.setHidden(true);
        message = Dom.add(left, "p", "message");
        message.setAttribute("aria-live", "polite");

        HTMLElement controls = Dom.add(left, "div", "controls");
        backButton = Dom.button(controls, "Back", "", () -> { pause(); show(position - 1); });
        playButton = Dom.button(controls, "Play", "primary", this::togglePlay);
        nextButton = Dom.button(controls, "Next", "", () -> { pause(); show(position + 1); });
        Dom.button(controls, chapterLabel, "quiet", this::nextChapter);
        HTMLElement speedLabel = Dom.add(controls, "label", "speed");
        speedLabel.appendChild(Window.current().getDocument().createTextNode("Speed "));
        speed = (HTMLSelectElement) Dom.add(speedLabel, "select", "");
        option("2200", "slow");
        option("1300", "normal");
        option("500", "fast");
        speed.setValue("1300");

        HTMLElement track = Dom.add(left, "div", "track");
        timeline = (HTMLInputElement) Dom.add(track, "input", "");
        timeline.setType("range");
        timeline.setAttribute("aria-label", "Step");
        timeline.setAttribute("min", "0");
        timeline.onEvent("input", e -> { pause(); show(Integer.parseInt(timeline.getValue())); });
        counter = Dom.add(track, "span", "counter");

        HTMLElement form = Dom.add(left, "form", "numbers");
        HTMLElement label = Dom.add(form, "label", "");
        label.appendChild(Window.current().getDocument().createTextNode("Your numbers "));
        numbers = (HTMLInputElement) Dom.add(label, "input", "");
        numbers.setAttribute("autocomplete", "off");
        numbers.setAttribute("spellcheck", "false");
        HTMLElement use = Dom.add(form, "button", "");
        Dom.text(use, "Use them");
        error = Dom.add(form, "p", "error");
        error.setAttribute("role", "alert");
        form.onEvent("submit", e -> { e.preventDefault(); useNumbers(); });

        host.onEvent("keydown", e -> {
            String tag = ((Element) e.getTarget()).getTagName().toLowerCase();
            if (tag.equals("input") || tag.equals("select")) return;
            String key = ((KeyboardEvent) e).getKey();
            if (key.equals("ArrowRight")) { pause(); show(position + 1); e.preventDefault(); }
            if (key.equals("ArrowLeft")) { pause(); show(position - 1); e.preventDefault(); }
        });

        load(start);
    }

    private void load(int[] nums) {
        pause();
        frames = algorithm.apply(nums);
        view = new ArrayView(stage, nums.length, parentRow, rowNames);
        StringBuilder text = new StringBuilder();
        for (int x : nums) text.append(text.length() == 0 ? "" : " ").append(x);
        numbers.setValue(text.toString());
        timeline.setAttribute("max", "" + (frames.size() - 1));
        show(0);
    }

    private void useNumbers() {
        try {
            int[] nums = parse.apply(numbers.getValue());
            Dom.text(error, "");
            load(nums);
        } catch (IllegalArgumentException e) {
            Dom.text(error, e.getMessage());
        }
    }

    private void show(int target) {
        position = Math.max(0, Math.min(frames.size() - 1, target));
        Frame f = frames.get(position);
        view.render(f.scene());
        Dom.rich(message, f.message());
        calls.setHidden(f.scene().calls == null);
        Dom.rich(calls, f.scene().calls == null ? "" : "Open calls: `" + f.scene().calls + "`");
        timeline.setValue("" + position);
        Dom.text(counter, "step " + (position + 1) + " of " + frames.size());
        disable(backButton, position == 0);
        disable(nextButton, position == frames.size() - 1);
        highlight(f.line());
    }

    private void highlight(String line) {
        NodeList<? extends HTMLElement> all = code.querySelectorAll("[data-line]");
        boolean scrolled = false;
        for (int k = 0; k < all.getLength(); k++) {
            HTMLElement e = all.item(k);
            boolean on = e.getAttribute("data-line").equals(line);
            e.setClassName(on ? "on" : "");
            if (on && !scrolled) {
                scrolled = true;
                int y = e.getOffsetTop();
                int visible = code.getClientHeight();
                if (y < code.getScrollTop() + 30 || y > code.getScrollTop() + visible - 60) {
                    code.setScrollTop(Math.max(0, y - visible / 3));
                }
            }
        }
    }

    private void togglePlay() {
        if (playing) {
            pause();
            return;
        }
        if (position == frames.size() - 1) show(0);
        playing = true;
        Dom.text(playButton, "Pause");
        schedule();
    }

    private void schedule() {
        timer = Window.setTimeout(() -> {
            show(position + 1);
            if (position == frames.size() - 1) pause();
            else schedule();
        }, Integer.parseInt(speed.getValue()));
    }

    private void pause() {
        if (playing) Window.clearTimeout(timer);
        playing = false;
        Dom.text(playButton, "Play");
    }

    private void nextChapter() {
        pause();
        int p = position + 1;
        while (p < frames.size() - 1 && !frames.get(p).chapter()) p++;
        show(p);
    }

    private void option(String value, String label) {
        HTMLElement o = Dom.add(speed, "option", "");
        o.setAttribute("value", value);
        Dom.text(o, label);
    }

    private static void disable(HTMLElement button, boolean disabled) {
        if (disabled) button.setAttribute("disabled", "");
        else button.removeAttribute("disabled");
    }
}
