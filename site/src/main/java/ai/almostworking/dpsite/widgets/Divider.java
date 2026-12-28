package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import java.util.function.Supplier;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.events.MouseEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.TextRectangle;

/** A border that the student can drag, or move with the arrow keys. A double click brings the first size back. */
public final class Divider {
    private static final int KEY_STEP = 24;

    /** The size that a divider changes: a number in percent, kept in a css variable and in the browser. */
    public static final class Share {
        private final HTMLElement target;
        private final String name;
        private final String unit;
        private final int smallest;
        private final int largest;
        private final Place place;
        private double percent = -1;

        /** @param name the css variable is "--" + name */
        public Share(HTMLElement target, String name, String unit, int smallest, int largest, Place place) {
            this.target = target;
            this.name = name;
            this.unit = unit;
            this.smallest = smallest;
            this.largest = largest;
            this.place = place;
            String kept = load("dpsite.size." + name);
            if (kept != null && kept.matches("[0-9]{1,2}(\\.[0-9]+)?")) set(Double.parseDouble(kept));
        }

        private void set(double p) {
            percent = Math.max(smallest, Math.min(largest, p));
            setVariable(target, "--" + name, percent + unit);
        }

        private void keep() {
            if (percent >= 0) store("dpsite.size." + name, "" + percent);
        }

        private void reset() {
            percent = -1;
            setVariable(target, "--" + name, "");
            store("dpsite.size." + name, "");
        }
    }

    /** Turns a point in the window into a size in percent. */
    public interface Place {
        double percent(double x, double y);
    }

    private final HTMLElement handle;
    private final HTMLElement body = Window.current().getDocument().getBody();
    private final Supplier<Share> share;
    private boolean dragging;
    /** Where the student grabbed the handle, measured from its middle. Without it the border jumps at the start. */
    private double grabX;
    private double grabY;

    /** @param share asked at every move, because the same border can change the width in one view and the height in another */
    public Divider(HTMLElement parent, String cssClass, String label, Supplier<Share> share) {
        this.share = share;
        handle = Dom.add(parent, "div", "divider " + cssClass);
        handle.setAttribute("role", "separator");
        handle.setAttribute("tabindex", "0");
        handle.setAttribute("aria-label", label);
        handle.setAttribute("title", "Drag to resize. Double-click to reset.");
        handle.onEvent("pointerdown", e -> {
            e.preventDefault();
            capture(handle, e);
            dragging = true;
            grabX = ((MouseEvent) e).getClientX() - middleX();
            grabY = ((MouseEvent) e).getClientY() - middleY();
            body.getClassList().add("resizing");
        });
        handle.onEvent("pointermove", e -> {
            if (dragging) moveTo(((MouseEvent) e).getClientX() - grabX, ((MouseEvent) e).getClientY() - grabY);
        });
        handle.onEvent("pointerup", e -> stop());
        handle.onEvent("pointercancel", e -> stop());
        handle.onEvent("dblclick", e -> share.get().reset());
        handle.onEvent("keydown", e -> {
            String key = ((KeyboardEvent) e).getKey();
            int dx = key.equals("ArrowLeft") ? -KEY_STEP : key.equals("ArrowRight") ? KEY_STEP : 0;
            int dy = key.equals("ArrowUp") ? -KEY_STEP : key.equals("ArrowDown") ? KEY_STEP : 0;
            if (dx == 0 && dy == 0) return;
            e.preventDefault();
            moveTo(middleX() + dx, middleY() + dy);
            share.get().keep();
        });
    }

    public void setUpright(boolean upright) {
        handle.setAttribute("aria-orientation", upright ? "vertical" : "horizontal");
    }

    private double middleX() {
        TextRectangle box = handle.getBoundingClientRect();
        return (box.getLeft() + box.getRight()) / 2.0;
    }

    private double middleY() {
        TextRectangle box = handle.getBoundingClientRect();
        return (box.getTop() + box.getBottom()) / 2.0;
    }

    private void moveTo(double x, double y) {
        Share s = share.get();
        s.set(s.place.percent(x, y));
    }

    private void stop() {
        if (!dragging) return;
        dragging = false;
        body.getClassList().remove("resizing");
        share.get().keep();
    }

    @JSBody(params = {"element", "event"}, script = "element.setPointerCapture(event.pointerId);")
    private static native void capture(HTMLElement element, Event event);

    @JSBody(params = {"element", "name", "value"}, script = "if (value) element.style.setProperty(name, value); else element.style.removeProperty(name);")
    private static native void setVariable(HTMLElement element, String name, String value);

    @JSBody(params = {"key", "value"}, script = "try { localStorage.setItem(key, value); } catch (e) { }")
    private static native void store(String key, String value);

    @JSBody(params = "key", script = "try { return localStorage.getItem(key); } catch (e) { return null; }")
    private static native String load(String key);
}
