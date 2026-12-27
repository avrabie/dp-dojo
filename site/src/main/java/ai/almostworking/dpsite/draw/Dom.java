package ai.almostworking.dpsite.draw;

import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Document;
import org.teavm.jso.dom.xml.Element;

/** Small helpers to build the page from Java. */
public final class Dom {
    private static final String SVG = "http://www.w3.org/2000/svg";

    private Dom() { }

    public static HTMLElement el(String tag, String cssClass) {
        HTMLElement e = (HTMLElement) Window.current().getDocument().createElement(tag);
        if (!cssClass.isEmpty()) e.setClassName(cssClass);
        return e;
    }

    public static HTMLElement add(HTMLElement parent, String tag, String cssClass) {
        HTMLElement e = el(tag, cssClass);
        parent.appendChild(e);
        return e;
    }

    public static HTMLElement button(HTMLElement parent, String label, String cssClass, Runnable onClick) {
        HTMLElement b = add(parent, "button", cssClass);
        b.setAttribute("type", "button");
        text(b, label);
        b.onEvent("click", e -> onClick.run());
        return b;
    }

    public static void text(Element e, String text) {
        e.setTextContent(text);
    }

    /** Sets a text in which `parts like this` are shown as code. */
    public static void rich(HTMLElement e, String text) {
        e.setTextContent("");
        Document doc = Window.current().getDocument();
        String[] parts = text.split("`", -1);
        for (int k = 0; k < parts.length; k++) {
            if (parts[k].isEmpty()) continue;
            if (k % 2 == 0) {
                e.appendChild(doc.createTextNode(parts[k]));
            } else {
                text(add(e, "code", ""), parts[k]);
            }
        }
    }

    public static Element svg(Element parent, String tag, String... attributes) {
        Element e = Window.current().getDocument().createElementNS(SVG, tag);
        for (int k = 0; k < attributes.length; k += 2) e.setAttribute(attributes[k], attributes[k + 1]);
        parent.appendChild(e);
        return e;
    }
}
