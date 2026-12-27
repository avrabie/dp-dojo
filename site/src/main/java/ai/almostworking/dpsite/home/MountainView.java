package ai.almostworking.dpsite.home;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Motion;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.events.MouseEvent;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.TextRectangle;
import org.teavm.jso.dom.xml.NodeList;

/**
 * Draws the mountain. The blocks rise in the order in which the table is filled, then the best route lights up and
 * the camps appear on it. The camps are normal links in the page, and this class only puts them in their place.
 */
public final class MountainView {
    private static final int SIZE = 13;
    private static final int WAVE = 75;
    private static final int RISE = 700;
    private static final int STEP = 55;
    private static final int ROUTE_START = 2 * SIZE * WAVE + RISE - 500;
    private static final int[] SUMMIT = {SIZE - 1, SIZE - 1};

    private final Mountain mountain = new Mountain(SIZE, 7);
    private final HTMLElement host;
    private final HTMLElement note;
    private final String firstNote;
    private final HTMLCanvasElement canvas;
    private final CanvasRenderingContext2D g;
    private final NodeList<? extends HTMLElement> camps;
    private final int[][] main = mountain.route(SIZE - 1, SIZE - 1);
    private final double[][] height = new double[SIZE][SIZE];
    private final boolean[][] onRoute = new boolean[SIZE][SIZE];

    private int[][] altitude;
    private int[] routeColour;
    private int[] tree;
    private int[] shallow;
    private double width;
    private double tileWidth;
    private double tileHeight;
    private double peak;
    private double baseY;
    private double startTime = -1;
    private double time;
    private int[] target = SUMMIT;
    private boolean waiting;

    public MountainView(HTMLElement host) {
        this.host = host;
        note = host.querySelector(".mountain-note");
        firstNote = note.getTextContent();
        camps = host.querySelectorAll(".camps a");
        canvas = (HTMLCanvasElement) Dom.el("canvas", "");
        canvas.setAttribute("aria-hidden", "true");
        host.insertBefore(canvas, host.getFirstChild());
        g = (CanvasRenderingContext2D) canvas.getContext("2d");
        host.getClassList().add("drawn");
        if (Motion.isReduced()) time = 1e9;

        canvas.onEvent("pointermove", e -> point((MouseEvent) e));
        canvas.onEvent("pointerdown", e -> point((MouseEvent) e));
        canvas.onEvent("pointerleave", e -> { if (!isTouch(e)) aim(SUMMIT, firstNote); });
        for (int k = 0; k < camps.getLength(); k++) {
            int[] cell = main[campAt(k)];
            HTMLElement camp = camps.item(k);
            String text = camp.getAttribute("data-note");
            camp.onEvent("pointerenter", e -> aim(cell, text));
            camp.onEvent("focus", e -> aim(cell, text));
            camp.onEvent("pointerleave", e -> aim(SUMMIT, firstNote));
            camp.onEvent("blur", e -> aim(SUMMIT, firstNote));
        }
        Motion.whenRestyled(host, this::layout);
        layout();
    }

    private static int campAt(int k) {
        return (int) Math.round(k * (2 * SIZE - 2) / 9.0);
    }

    private void layout() {
        TextRectangle box = canvas.getBoundingClientRect();
        width = box.getWidth();
        double h = box.getHeight();
        if (width < 10) return;
        double ratio = Motion.pixelRatio();
        canvas.setWidth((int) (width * ratio));
        canvas.setHeight((int) (h * ratio));
        g.setTransform(ratio, 0, 0, ratio, 0, 0);

        tileWidth = Math.min((width - 12) / SIZE, h / SIZE * 1.12);
        tileHeight = tileWidth * .5;
        baseY = h - tileWidth * .75;
        peak = Math.min(baseY - SIZE * tileHeight - 54, SIZE * tileWidth * .62);

        altitude = new int[6][];
        for (int k = 0; k < 6; k++) altitude[k] = Motion.colour(host, "--alt" + k);
        routeColour = Motion.colour(host, "--route");
        tree = Motion.colour(host, "--tree");
        shallow = Motion.colour(host, "--shine");
        placeCamps();
        repaint();
    }

    private void placeCamps() {
        for (int k = 0; k < camps.getLength(); k++) {
            int[] cell = main[campAt(k)];
            HTMLElement camp = camps.item(k);
            camp.getStyle().setProperty("left", x(cell[0], cell[1]) + "px");
            camp.getStyle().setProperty("top", ground(cell[0], cell[1]) - fullHeight(cell[0], cell[1]) + "px");
        }
    }

    private void repaint() {
        if (waiting) return;
        waiting = true;
        Window.requestAnimationFrame(now -> {
            waiting = false;
            if (startTime < 0) startTime = now;
            time = Math.max(time, now - startTime);
            draw();
            if (time < ROUTE_START + main.length * STEP + 400) repaint();
        });
    }

    private double x(int r, int c) {
        return width / 2 + (c - r) * tileWidth / 2;
    }

    /** The y of the middle of a block's place on the ground. */
    private double ground(int r, int c) {
        return baseY - (r + c) * tileHeight / 2;
    }

    private double fullHeight(int r, int c) {
        return 8 + (peak - 8) * Math.pow((double) mountain.best[r][c] / mountain.best[SIZE - 1][SIZE - 1], 1.55);
    }

    private void draw() {
        g.clearRect(0, 0, width, baseY + tileWidth);
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                height[r][c] = fullHeight(r, c) * Motion.ease((time - (r + c) * WAVE) / RISE);
                onRoute[r][c] = false;
            }
        }
        int[][] route = target == SUMMIT ? main : mountain.route(target[0], target[1]);
        int lit = target == SUMMIT ? (int) ((time - ROUTE_START) / STEP) : route.length;
        for (int k = 0; k < Math.min(lit, route.length); k++) onRoute[route[k][0]][route[k][1]] = true;
        for (int k = 0; k < camps.getLength(); k++) {
            if (time > ROUTE_START + campAt(k) * STEP) camps.item(k).getClassList().add("up");
        }
        // Shallow water around the island
        double edge = SIZE * tileWidth / 2;
        double water = baseY + tileWidth * .28 - (SIZE - 1) * tileHeight / 2;
        double deep = SIZE * tileHeight / 2;
        shade(shallow, 1);
        shape(width / 2 - edge - 16, water, width / 2, water - deep - 8, width / 2 + edge + 16, water, width / 2, water + deep + 9);
        // From the back to the front, so that near blocks cover far ones.
        for (int sum = 2 * SIZE - 2; sum >= 0; sum--) {
            for (int r = Math.max(0, sum - SIZE + 1); r <= Math.min(SIZE - 1, sum); r++) block(r, sum - r);
        }
    }

    private void block(int r, int c) {
        double h = height[r][c];
        if (h <= 0) return;
        double x = x(r, c);
        double y = ground(r, c) - h;
        double w = tileWidth / 2;
        double d = tileHeight / 2;
        // A side is visible down to the top of the block in front of it. At the edge it goes into the lake.
        double left = h - (c > 0 ? height[r][c - 1] : -tileWidth * .28);
        double right = h - (r > 0 ? height[r - 1][c] : -tileWidth * .28);
        boolean lit = onRoute[r][c];
        int[] top = lit ? routeColour : at(h / peak + (mountain.gold[r][c] - 5) * .012);

        shade(top, .84);
        shape(x - w, y, x, y + d, x, y + d + left, x - w, y + left);
        shade(top, .62);
        shape(x + w, y, x, y + d, x, y + d + right, x + w, y + right);
        shade(top, 1);
        shape(x, y - d, x + w, y, x, y + d, x - w, y);
        if (!lit && h > 3 && h < peak * .3 && (r * 7 + c * 5 + mountain.gold[r][c]) % 3 == 0) pine(x, y, Math.min(1, h / fullHeight(r, c)));
    }

    private void pine(double x, double y, double grown) {
        double s = tileWidth * .3 * grown;
        shade(tree, 1);
        triangle(x, y - s * 2.1, s * .62, s * 1.1);
        triangle(x, y - s * 1.45, s * .8, s * 1.35);
        shade(tree, .74);
        g.beginPath();
        g.moveTo(x, y - s * 2.1);
        g.lineTo(x + s * .8, y - s * .1);
        g.lineTo(x, y - s * .1);
        g.closePath();
        g.fill();
    }

    private void triangle(double x, double top, double half, double tall) {
        g.beginPath();
        g.moveTo(x, top);
        g.lineTo(x + half, top + tall);
        g.lineTo(x - half, top + tall);
        g.closePath();
        g.fill();
    }

    private void shape(double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4) {
        g.beginPath();
        g.moveTo(x1, y1);
        g.lineTo(x2, y2);
        g.lineTo(x3, y3);
        g.lineTo(x4, y4);
        g.closePath();
        g.fill();
        g.stroke();
    }

    /** The colour at an altitude between 0 and 1: meadow, forest, rock, snow. */
    private int[] at(double altitudePart) {
        double p = Math.max(0, Math.min(.999, altitudePart)) * (altitude.length - 1);
        int k = (int) p;
        int[] mix = new int[3];
        for (int i = 0; i < 3; i++) mix[i] = (int) (altitude[k][i] + (altitude[k + 1][i] - altitude[k][i]) * (p - k));
        return mix;
    }

    private void shade(int[] rgb, double light) {
        String s = "rgb(" + (int) (rgb[0] * light) + "," + (int) (rgb[1] * light) + "," + (int) (rgb[2] * (light + (1 - light) * .35)) + ")";
        g.setFillStyle(s);
        g.setStrokeStyle(s);
        g.setLineWidth(.6);
    }

    private void point(MouseEvent e) {
        TextRectangle box = canvas.getBoundingClientRect();
        double px = e.getClientX() - box.getLeft();
        double py = e.getClientY() - box.getTop();
        for (int sum = 0; sum <= 2 * SIZE - 2; sum++) {
            for (int r = Math.max(0, sum - SIZE + 1); r <= Math.min(SIZE - 1, sum); r++) {
                int c = sum - r;
                double side = Math.abs(px - x(r, c)) / (tileWidth / 2);
                if (side > 1) continue;
                double reach = (1 - side) * tileHeight / 2;
                double y = ground(r, c);
                if (py >= y - height[r][c] - reach && py <= y + reach) {
                    aim(new int[] {r, c}, mountain.explain(r, c));
                    return;
                }
            }
        }
        aim(SUMMIT, firstNote);
    }

    private void aim(int[] cell, String text) {
        if (cell == target || cell[0] == target[0] && cell[1] == target[1] && note.getTextContent().equals(text)) return;
        target = cell;
        Dom.text(note, text);
        repaint();
    }

    @org.teavm.jso.JSBody(params = "e", script = "return e.pointerType === 'touch';")
    private static native boolean isTouch(org.teavm.jso.dom.events.Event e);
}
