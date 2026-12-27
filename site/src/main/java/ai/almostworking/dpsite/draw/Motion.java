package ai.almostworking.dpsite.draw;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.html.HTMLElement;

/** What the browser knows about motion, colours and what is on the screen. */
public final class Motion {
    @JSFunctor
    public interface Seen extends JSObject {
        void change(boolean visible);
    }

    @JSFunctor
    public interface Action extends JSObject {
        void run();
    }

    private Motion() { }

    /** True when the visitor asked their system for less movement. */
    @JSBody(script = "return window.matchMedia('(prefers-reduced-motion: reduce)').matches;")
    public static native boolean isReduced();

    @JSBody(params = {"e", "action"}, script = "new IntersectionObserver(function (all) { action(all[all.length - 1].isIntersecting); }, { threshold: 0.35 }).observe(e);")
    public static native void whenSeen(HTMLElement e, Seen action);

    /** Calls the action when the element gets another size, or the system changes between light and dark. */
    @JSBody(params = {"e", "action"}, script = "new ResizeObserver(function () { action(); }).observe(e);"
            + "window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', function () { action(); });")
    public static native void whenRestyled(HTMLElement e, Action action);

    /** Reads a colour like #aabbcc from a css variable. */
    public static int[] colour(HTMLElement e, String variable) {
        String hex = variable(e, variable).trim();
        int rgb = Integer.parseInt(hex.substring(1), 16);
        return new int[] {rgb >> 16, rgb >> 8 & 255, rgb & 255};
    }

    @JSBody(params = {"e", "name"}, script = "return getComputedStyle(e).getPropertyValue(name);")
    private static native String variable(HTMLElement e, String name);

    @JSBody(script = "return Math.min(2, window.devicePixelRatio || 1);")
    public static native double pixelRatio();

    public static double ease(double t) {
        double x = Math.max(0, Math.min(1, t));
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }
}
