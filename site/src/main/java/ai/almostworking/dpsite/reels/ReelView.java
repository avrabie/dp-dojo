package ai.almostworking.dpsite.reels;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/** Plays a reel in a loop while it is on the screen. */
public final class ReelView {
    private static final List<ReelView> ALL = new ArrayList<>();

    private final Reel reel;
    private final Element[] groups;
    private final Element[] texts;
    private final Element[] outlines;
    private final HTMLElement caption;
    private HTMLElement playButton;
    private boolean playing = !Motion.isReduced();
    private boolean visible;
    private int position;
    private int timer;
    private Reel.Frame shown;

    /** On a level page the visitor gets buttons, and on the start page the reel only plays. */
    public ReelView(HTMLElement host, Reel reel, boolean controls) {
        this.reel = reel;
        Element svg = Dom.svg(host, "svg", "viewBox", "0 0 " + reel.width + " " + reel.height, "class", "reel", "role", "img", "aria-label", reel.description);
        int n = reel.shapes.size();
        groups = new Element[n];
        texts = new Element[n];
        outlines = new Element[n];
        for (int k = 0; k < n; k++) build(svg, k, reel.shapes.get(k));

        caption = Dom.add(host, "p", "reel-caption");
        if (controls) {
            HTMLElement bar = Dom.add(host, "div", "reel-controls");
            Dom.button(bar, "Back", "", () -> step(-1));
            playButton = Dom.button(bar, "Play", "primary", () -> setPlaying(!playing));
            Dom.button(bar, "Next", "", () -> step(1));
        } else {
            caption.setAttribute("aria-hidden", "true");
        }
        ALL.add(this);
        show(playing ? 0 : reel.frames.size() - 1);
        setPlaying(playing);
        Motion.whenSeen(host, seen -> {
            visible = seen;
            schedule();
        });
    }

    private void build(Element svg, int k, Reel.Shape s) {
        String x = Reel.n(s.x());
        String y = Reel.n(s.y());
        groups[k] = Dom.svg(svg, "g");
        switch (s.kind()) {
            case BOX -> {
                Dom.svg(groups[k], "rect", "x", x, "y", y, "width", Reel.n(s.w()), "height", Reel.n(s.h()), "rx", "4");
                texts[k] = Dom.svg(groups[k], "text", "x", Reel.n(s.x() + s.w() / 2), "y", Reel.n(s.y() + s.h() / 2), "dy", ".36em");
            }
            case CIRCLE -> {
                Dom.svg(groups[k], "circle", "cx", x, "cy", y, "r", Reel.n(s.w()));
                texts[k] = Dom.svg(groups[k], "text", "x", x, "y", y, "dy", ".36em");
            }
            case TEXT -> texts[k] = Dom.svg(groups[k], "text", "x", x, "y", y);
            case PATH -> outlines[k] = Dom.svg(groups[k], "path");
        }
    }

    private void show(int target) {
        position = target;
        Reel.Frame f = reel.frames.get(target);
        for (int k = 0; k < groups.length; k++) {
            if (shown == null || !f.css()[k].equals(shown.css()[k])) groups[k].setAttribute("class", f.css()[k]);
            if (texts[k] != null && (shown == null || !f.text()[k].equals(shown.text()[k]))) Dom.text(texts[k], f.text()[k]);
            if (outlines[k] != null && (shown == null || !f.path()[k].equals(shown.path()[k]))) outlines[k].setAttribute("d", f.path()[k]);
        }
        Dom.text(caption, f.caption());
        shown = f;
    }

    private void schedule() {
        Window.clearTimeout(timer);
        if (!playing || !visible) return;
        timer = Window.setTimeout(() -> {
            show((position + 1) % reel.frames.size());
            schedule();
        }, shown.millis());
    }

    private void step(int by) {
        setPlaying(false);
        caption.setAttribute("aria-live", "polite");
        show(Math.floorMod(position + by, reel.frames.size()));
    }

    private void setPlaying(boolean on) {
        playing = on;
        if (playButton != null) Dom.text(playButton, on ? "Pause" : "Play");
        if (on) caption.setAttribute("aria-live", "off");
        schedule();
    }

    /** One button that stops or starts every reel on the page. */
    public static void pauseButton(HTMLElement host) {
        boolean[] on = {!Motion.isReduced()};
        HTMLElement[] button = new HTMLElement[1];
        button[0] = Dom.button(host, on[0] ? "Pause the animations" : "Play the animations", "", () -> {
            on[0] = !on[0];
            for (ReelView v : ALL) v.setPlaying(on[0]);
            Dom.text(button[0], on[0] ? "Pause the animations" : "Play the animations");
        });
    }
}
