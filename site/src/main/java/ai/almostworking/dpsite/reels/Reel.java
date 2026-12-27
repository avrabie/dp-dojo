package ai.almostworking.dpsite.reels;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A short silent film about one level. A reel has shapes that never change place, and frames that say how each shape
 * looks at one moment. The algorithm records the frames while it runs, and ReelView draws them later.
 */
public final class Reel {
    public enum Kind { BOX, CIRCLE, TEXT, PATH }

    /** A shape. For a circle, w is the radius. */
    public record Shape(Kind kind, double x, double y, double w, double h) { }

    /** How every shape looks at one moment. The arrays have one entry per shape. */
    public record Frame(int millis, String caption, String[] css, String[] text, String[] path) { }

    public final int width;
    public final int height;
    /** What a blind visitor hears instead of the animation. */
    public final String description;
    public final List<Shape> shapes = new ArrayList<>();
    public final List<Frame> frames = new ArrayList<>();

    private final List<String> css = new ArrayList<>();
    private final List<String> text = new ArrayList<>();
    private final List<String> path = new ArrayList<>();

    public Reel(int width, int height, String description) {
        this.width = width;
        this.height = height;
        this.description = description;
    }

    public int box(double x, double y, double w, double h, String css, Object text) {
        return shape(new Shape(Kind.BOX, x, y, w, h), css, "" + text, "");
    }

    public int circle(double x, double y, double radius, String css, Object text) {
        return shape(new Shape(Kind.CIRCLE, x, y, radius, 0), css, "" + text, "");
    }

    public int text(double x, double y, String css, Object text) {
        return shape(new Shape(Kind.TEXT, x, y, 0, 0), css, "" + text, "");
    }

    public int path(String css, String d) {
        return shape(new Shape(Kind.PATH, 0, 0, 0, 0), css, "", d);
    }

    private int shape(Shape s, String cssClass, String t, String d) {
        if (!frames.isEmpty()) throw new IllegalStateException("Add all shapes before the first frame");
        shapes.add(s);
        css.add(cssClass);
        text.add(t);
        path.add(d);
        return shapes.size() - 1;
    }

    /** Gives the class to exactly these shapes, and takes it away from all others. */
    public void only(String cssClass, int... shapes) {
        for (int k = 0; k < css.size(); k++) remove(k, cssClass);
        for (int k : shapes) add(k, cssClass);
    }

    public void add(int shape, String cssClass) {
        remove(shape, cssClass);
        css.set(shape, (css.get(shape) + " " + cssClass).trim());
    }

    public void remove(int shape, String cssClass) {
        css.set(shape, (" " + css.get(shape) + " ").replace(" " + cssClass + " ", " ").trim());
    }

    public void write(int shape, Object t) {
        text.set(shape, "" + t);
    }

    public void draw(int shape, String d) {
        path.set(shape, d);
    }

    /** Records how everything looks now. */
    public void frame(int millis, String caption) {
        frames.add(new Frame(millis, caption, css.toArray(new String[0]), text.toArray(new String[0]), path.toArray(new String[0])));
    }

    public Frame last() {
        return frames.get(frames.size() - 1);
    }

    /** A curved arrow. The curve passes beside the straight line, at most bend away from it. */
    public static String arrow(double x1, double y1, double x2, double y2, double bend) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.max(1, Math.hypot(dx, dy));
        double mx = (x1 + x2) / 2 + dy / length * bend * 2;
        double my = (y1 + y2) / 2 - dx / length * bend * 2;
        double tx = x2 - mx;
        double ty = y2 - my;
        double t = Math.max(1, Math.hypot(tx, ty));
        tx = tx / t * 8;
        ty = ty / t * 8;
        return "M" + n(x1) + " " + n(y1) + "Q" + n(mx) + " " + n(my) + " " + n(x2) + " " + n(y2)
                + "M" + n(x2 - tx - ty * .6) + " " + n(y2 - ty + tx * .6) + "L" + n(x2) + " " + n(y2)
                + "L" + n(x2 - tx + ty * .6) + " " + n(y2 - ty - tx * .6);
    }

    public static String line(double... xy) {
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < xy.length; k += 2) s.append(k == 0 ? "M" : "L").append(n(xy[k])).append(' ').append(n(xy[k + 1]));
        return s.toString();
    }

    /** One decimal is enough for a picture. */
    static String n(double x) {
        long tenths = Math.round(x * 10);
        return tenths % 10 == 0 ? "" + tenths / 10 : (tenths < 0 ? "-" : "") + Math.abs(tenths) / 10 + "." + Math.abs(tenths) % 10;
    }

    @Override
    public String toString() {
        return description + " " + Arrays.toString(last().text());
    }
}
