package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.code.Highlighter;
import ai.almostworking.dpsite.draw.Dom;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLTextAreaElement;

/** A small Java editor: a see-through textarea on top of the same text in colour, with line numbers. */
public final class Editor {
    private static final int INDENT = 4;

    private final HTMLElement frame;
    private final HTMLElement gutter;
    private final HTMLElement colours;
    private final HTMLTextAreaElement area;
    private final Runnable onChange;
    private int errorLine = -1;
    private boolean leaveWithTab;

    public Editor(HTMLElement host, Runnable onChange) {
        this.onChange = onChange;
        frame = Dom.add(host, "div", "editor");
        gutter = Dom.add(frame, "div", "gutter");
        gutter.setAttribute("aria-hidden", "true");
        HTMLElement body = Dom.add(frame, "div", "editor-body");
        colours = Dom.add(body, "pre", "");
        colours.setAttribute("aria-hidden", "true");
        area = (HTMLTextAreaElement) Dom.add(body, "textarea", "");
        area.setAttribute("aria-label", "Your Java code. Press Escape, then Tab, to leave the editor");
        area.setAttribute("spellcheck", "false");
        area.setAttribute("autocapitalize", "off");
        area.setAttribute("autocomplete", "off");
        area.setAttribute("autocorrect", "off");
        area.setAttribute("wrap", "off");
        area.onEvent("input", e -> {
            errorLine = -1;
            draw();
            onChange.run();
        });
        area.onEvent("keydown", e -> key((KeyboardEvent) e));
    }

    public String text() {
        return area.getValue().replace("\r\n", "\n");
    }

    public void setText(String text) {
        area.setValue(text);
        errorLine = -1;
        draw();
    }

    public void focus() {
        focusInPlace(area);
    }

    @JSBody(params = "e", script = "e.focus({ preventScroll: true });")
    private static native void focusInPlace(HTMLElement e);

    /** Marks a line and brings it into view. Lines start at 1. */
    public void showError(int line) {
        errorLine = line;
        draw();
        goTo(line);
    }

    /** Scrolls so that the first line with this text can be seen. */
    public void reveal(String part) {
        int at = text().indexOf(part);
        if (at < 0) return;
        int line = 1;
        for (int k = 0; k < at; k++) if (text().charAt(k) == '\n') line++;
        goTo(line);
    }

    private void goTo(int line) {
        HTMLElement number = gutter.querySelector("span:nth-child(" + line + ")");
        if (number != null) frame.setScrollTop(Math.max(0, number.getOffsetTop() - frame.getClientHeight() / 3));
    }

    private void draw() {
        String text = text();
        colours.setTextContent("");
        Highlighter.split(text, (kind, part) -> {
            if (kind.isEmpty()) colours.appendChild(Window.current().getDocument().createTextNode(part));
            else Dom.text(Dom.add(colours, "span", kind), part);
        });
        colours.appendChild(Window.current().getDocument().createTextNode("\n"));

        int lines = 1;
        for (int k = 0; k < text.length(); k++) if (text.charAt(k) == '\n') lines++;
        gutter.setTextContent("");
        for (int k = 1; k <= lines; k++) Dom.text(Dom.add(gutter, "span", k == errorLine ? "error-line" : ""), "" + k);
    }

    private void key(KeyboardEvent e) {
        if (e.isCtrlKey() || e.isMetaKey() || e.isAltKey() || e.isComposing()) return;
        String key = e.getKey();
        if (key.equals("Escape")) {
            leaveWithTab = true;
            return;
        }
        if (key.equals("Tab") && !leaveWithTab && !e.isShiftKey() && area.getSelectionStart() == area.getSelectionEnd()) {
            e.preventDefault();
            insert(" ".repeat(INDENT));
        } else if (key.equals("Enter")) {
            e.preventDefault();
            String before = text().substring(0, area.getSelectionStart());
            String line = before.substring(before.lastIndexOf('\n') + 1);
            int spaces = 0;
            while (spaces < line.length() && line.charAt(spaces) == ' ') spaces++;
            insert("\n" + " ".repeat(spaces + (line.endsWith("{") ? INDENT : 0)));
        } else if (key.equals("}")) {
            String before = text().substring(0, area.getSelectionStart());
            String line = before.substring(before.lastIndexOf('\n') + 1);
            if (line.length() >= INDENT && line.isBlank() && area.getSelectionStart() == area.getSelectionEnd()) {
                e.preventDefault();
                area.setSelectionStart(area.getSelectionStart() - INDENT);
                insert("}");
            }
        }
        leaveWithTab = false;
    }

    /** Types the text at the cursor. Unlike setting the value, this keeps undo working. */
    @JSBody(params = "text", script = "document.execCommand('insertText', false, text);")
    private static native void insert(String text);
}
