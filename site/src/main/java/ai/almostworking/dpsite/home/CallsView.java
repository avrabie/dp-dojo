package ai.almostworking.dpsite.home;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;
import org.teavm.jso.dom.html.TextRectangle;

/** Draws every call of the House Robber recursion as a branch. With a memo, only the trunk and its first branches stay. */
public final class CallsView {
    private static final int FOLD = 900;

    private final HTMLElement host;
    private final HTMLCanvasElement canvas;
    private final CanvasRenderingContext2D g;
    private final HTMLInputElement slider;
    private final HTMLElement count;
    private final HTMLElement label;
    private final HTMLElement button;
    private final boolean[] solved = new boolean[20];

    private int houses;
    private boolean memo;
    /** 1 shows the whole tree, and 0 only the calls that a memo leaves. */
    private double open = 1;
    private double lastTime;
    private boolean waiting;
    private double scale = 1;
    private double originX;
    private double originY;
    private double minX;
    private double maxX;
    private double minY;
    private boolean measuring;
    private String trunk;
    private String leaf;

    public CallsView(HTMLElement host) {
        this.host = host;
        canvas = (HTMLCanvasElement) host.querySelector("canvas");
        g = (CanvasRenderingContext2D) canvas.getContext("2d");
        slider = (HTMLInputElement) host.querySelector("input");
        count = host.querySelector(".calls-count");
        label = host.querySelector(".calls-label");
        button = host.querySelector("button");
        slider.onEvent("input", e -> update());
        button.onEvent("click", e -> {
            memo = !memo;
            if (Motion.isReduced()) open = memo ? 0 : 1;
            update();
        });
        Motion.whenRestyled(canvas, this::layout);
        layout();
    }

    private void layout() {
        TextRectangle box = canvas.getBoundingClientRect();
        double ratio = Motion.pixelRatio();
        canvas.setWidth((int) (box.getWidth() * ratio));
        canvas.setHeight((int) (box.getHeight() * ratio));
        g.setTransform(ratio, 0, 0, ratio, 0, 0);
        trunk = css(Motion.colour(host, "--trunk"));
        leaf = css(Motion.colour(host, "--leaf"));
        update();
    }

    private static String css(int[] c) {
        return "rgb(" + c[0] + "," + c[1] + "," + c[2] + ")";
    }

    private void update() {
        houses = Integer.parseInt(slider.getValue());
        long calls = memo ? Calls.withMemo(houses) : Calls.plain(houses);
        Dom.text(count, "" + calls);
        Dom.text(label, "calls for " + houses + " houses");
        Dom.text(button, memo ? "Forget the answers" : "Remember every answer");

        TextRectangle box = canvas.getBoundingClientRect();
        measuring = true;
        double keep = open;
        open = 1;
        scale = 1;
        originX = originY = minX = maxX = minY = 0;
        grow(false);
        open = keep;
        measuring = false;
        scale = Math.min((box.getWidth() - 24) / (maxX - minX), (box.getHeight() - 20) / -minY);
        originX = (box.getWidth() - (minX + maxX) * scale) / 2;
        originY = box.getHeight();
        repaint();
    }

    private void repaint() {
        if (waiting) return;
        waiting = true;
        lastTime = -1;
        Window.requestAnimationFrame(this::tick);
    }

    private void tick(double now) {
        if (lastTime > 0) {
            double by = (now - lastTime) / FOLD;
            open = memo ? Math.max(0, open - by) : Math.min(1, open + by);
        }
        lastTime = now;
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setLineCap("round");
        // First the repeated calls, then the ones that do real work on top.
        grow(true);
        grow(false);
        if (open != (memo ? 0 : 1)) Window.requestAnimationFrame(this::tick);
        else waiting = false;
    }

    private boolean onlyRepeats;

    private void grow(boolean repeats) {
        onlyRepeats = repeats;
        for (int k = 0; k < solved.length; k++) solved[k] = false;
        call(houses, 0, 0, -Math.PI / 2, 0, false, 1);
    }

    /** Draws one call and the calls it makes. x and y are where the branch starts. */
    private void call(int i, double x, double y, double angle, int depth, boolean repeated, double size) {
        double length = (18 + i * 5) * Math.pow(.93, depth) * size;
        double x2 = x + Math.cos(angle) * length;
        double y2 = y + Math.sin(angle) * length;
        if (measuring) {
            minX = Math.min(minX, x2);
            maxX = Math.max(maxX, x2);
            minY = Math.min(minY, y2);
        } else if (repeated == onlyRepeats) {
            branch(x, y, x2, y2, Math.max(1.2, i * .85) * size, i <= 0);
        }
        if (i <= 0) return;
        // Asking again for a known answer: without a memo everything below grows once more.
        boolean known = solved[i];
        double next = known || repeated ? size * open : size;
        if (next < .02) return;
        double side = depth % 2 == 0 ? 1 : -1;
        call(i - 1, x2, y2, angle + side * .2, depth + 1, repeated || known, next);
        call(i - 2, x2, y2, angle - side * .62, depth + 1, repeated || known, next);
        solved[i] = true;
    }

    private void branch(double x1, double y1, double x2, double y2, double thick, boolean end) {
        double px = originX + x2 * scale;
        double py = originY + y2 * scale;
        g.setStrokeStyle(onlyRepeats ? leaf : trunk);
        g.setLineWidth(Math.max(.7, thick * Math.min(1.6, scale)));
        g.beginPath();
        g.moveTo(originX + x1 * scale, originY + y1 * scale);
        g.lineTo(px, py);
        g.stroke();
        if (!end) return;
        g.setFillStyle(onlyRepeats ? leaf : trunk);
        g.beginPath();
        g.arc(px, py, Math.max(1.5, 3.4 * Math.min(1.4, scale)), 0, Math.PI * 2);
        g.fill();
    }
}
