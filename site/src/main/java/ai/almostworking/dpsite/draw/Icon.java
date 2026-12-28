package ai.almostworking.dpsite.draw;

import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/** Buttons with a drawing instead of a word. The word shows on hover, and screen readers read it. */
public enum Icon {
    RUN("M7 4.2v15.6L20 12z"),
    START_OVER("M5.2 8.5A8 8 0 1 1 4 13M5 3.5v5h5"),
    UNDO("M8 5L4 9l4 4M4 9h10.5a5.5 5.5 0 0 1 0 11H9"),
    MAXIMIZE("M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5"),
    SHRINK("M9 4v5H4M15 4v5h5M9 20v-5H4M15 20v-5h5"),
    CLEAR("M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"),
    CLOSE("M6 6l12 12M18 6L6 18");

    private final String path;

    Icon(String path) {
        this.path = path;
    }

    public HTMLElement button(HTMLElement parent, String label, Runnable onClick) {
        HTMLElement b = Dom.button(parent, "", this == RUN ? "icon run" : "icon", onClick);
        show(b, label);
        return b;
    }

    /** Puts this drawing and this word on a button. */
    public void show(HTMLElement button, String label) {
        button.setTextContent("");
        Element svg = Dom.svg(button, "svg", "viewBox", "0 0 24 24", "aria-hidden", "true");
        Dom.svg(svg, "path", "d", path);
        button.setAttribute("aria-label", label);
        button.setAttribute("data-tip", this == RUN ? label + (isMac() ? " (\u2318 Enter)" : " (Ctrl + Enter)") : label);
    }

    @JSBody(script = "return /Mac|iPhone|iPad/.test(navigator.platform);")
    private static native boolean isMac();
}
