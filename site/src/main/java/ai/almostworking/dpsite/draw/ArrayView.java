package ai.almostworking.dpsite.draw;

import java.util.function.IntConsumer;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Draws nums and the rows under it, with an arrow from every number to its parent.
 * The elements are created once. Drawing a new scene only changes their classes and positions, so CSS can animate it.
 */
public final class ArrayView {
    private static final int PITCH = 64;
    private static final int CELL = 54;
    private static final int LEFT = 78;
    private static final int ROW = 46;
    private static final int CELL_HEIGHT = 38;

    private final int n;
    private final int parentRow;
    private final int top;
    private final Element svg;
    private final Element[] indexPill;
    private final Element[] indexText;
    private final Element[] tile;
    private final Element[] tileText;
    private final Element[][] cell;
    private final Element[][] cellText;
    private final Element[] arrow;
    private final Element question;

    public ArrayView(HTMLElement host, int n, int parentRow, String... rowNames) {
        this(host, n, parentRow, true, rowNames);
    }

    /** @param arrows false leaves out the space for the arrows above the numbers */
    public ArrayView(HTMLElement host, int n, int parentRow, boolean arrows, String... rowNames) {
        this.n = n;
        this.parentRow = parentRow;
        this.top = arrows ? 26 + 11 * (n - 1) : 0;
        int width = LEFT + n * PITCH;
        int height = top + 30 + ROW * (rowNames.length + 1);

        host.setTextContent("");
        svg = Dom.svg(host, "svg", "viewBox", "0 0 " + width + " " + height, "class", "arrays", "role", "group",
                "style", "min-width:" + width * 7 / 10 + "px;max-width:" + width * 5 / 4 + "px");

        label("index", top + 18);
        label("nums", rowY(0) + 25);
        for (int r = 0; r < rowNames.length; r++) label(rowNames[r], rowY(r + 1) + 25);

        arrow = new Element[n];
        for (int c = 0; c < n; c++) arrow[c] = arrowElement("arrow");
        question = arrowElement("arrow question");

        indexPill = new Element[n];
        indexText = new Element[n];
        for (int c = 0; c < n; c++) {
            Element g = Dom.svg(svg, "g", "class", "index");
            Dom.svg(g, "rect", "x", "" + (x(c) - 25), "y", "" + (top + 3), "width", "50", "height", "22", "rx", "11");
            indexText[c] = Dom.svg(g, "text", "x", "" + x(c), "y", "" + (top + 18));
            indexPill[c] = g;
        }

        tile = new Element[n];
        tileText = new Element[n];
        for (int c = 0; c < n; c++) {
            tile[c] = Dom.svg(svg, "g", "class", "cell num");
            box(tile[c], 0, rowY(0));
            tileText[c] = Dom.svg(tile[c], "text", "x", "0", "y", "" + (rowY(0) + 25));
        }

        cell = new Element[rowNames.length][n];
        cellText = new Element[rowNames.length][n];
        for (int r = 0; r < rowNames.length; r++) {
            for (int c = 0; c < n; c++) {
                cell[r][c] = Dom.svg(svg, "g", "class", "cell");
                box(cell[r][c], x(c), rowY(r + 1));
                cellText[r][c] = Dom.svg(cell[r][c], "text", "x", "" + x(c), "y", "" + (rowY(r + 1) + 25));
            }
        }
    }

    /** Makes every column a button. */
    public void onColumn(IntConsumer handler) {
        for (int c = 0; c < n; c++) {
            int column = c;
            Element hit = Dom.svg(svg, "rect", "class", "hit", "x", "" + (x(c) - PITCH / 2), "y", "" + top,
                    "width", "" + PITCH, "height", "" + (rowY(cell.length) + CELL_HEIGHT + 4 - top), "rx", "8",
                    "tabindex", "0", "role", "button", "aria-label", "index " + c);
            HTMLElement target = (HTMLElement) hit;
            target.onEvent("click", e -> handler.accept(column));
            target.onEvent("keydown", e -> {
                String key = ((KeyboardEvent) e).getKey();
                if (key.equals("Enter") || key.equals(" ")) {
                    e.preventDefault();
                    handler.accept(column);
                }
            });
        }
    }

    public void render(Scene s) {
        boolean anyChain = false;
        for (boolean b : s.chain) anyChain |= b;
        placeTiles(s.nums);
        colourTiles(s, anyChain);

        for (int c = 0; c < n; c++) {
            boolean isI = c == s.i;
            boolean isJ = c == s.j;
            String who = isI ? " is-i" : isJ ? " is-j " + verdictClass(s.verdict) : "";
            String chain = s.chain[c] ? " chain" : anyChain ? " dim" : "";

            indexPill[c].setAttribute("class", "index" + who);
            Dom.text(indexText[c], isI ? "i = " + c : isJ ? "j = " + c : "" + c);

            boolean done = s.done != null ? s.done[c] : c < s.filled;
            boolean draft = isI && !done && s.draft != null;
            for (int r = 0; r < cell.length; r++) {
                String state = done ? " done" : draft ? " draft" : " empty";
                if (r != parentRow && c == s.best) state += " best";
                if (r == s.wrongRow && c == s.wrongColumn) state += " wrong";
                if (r != parentRow && c == s.read) state += " read";
                if (r != parentRow && c == s.stored) state += " stored";
                cell[r][c].setAttribute("class", "cell" + state + who + chain);
                int value = done ? s.rows[r][c] : draft ? s.draft[r] : Scene.UNKNOWN;
                Dom.text(cellText[r][c], value == Scene.UNKNOWN ? (done || draft ? "" : s.blank) : "" + value);
            }

            int parent = parentRow < 0 ? -1 : done ? s.rows[parentRow][c] : draft ? s.draft[parentRow] : -1;
            if (parent < 0 || parent >= c || !s.showArrows) {
                arrow[c].setAttribute("class", "arrow hidden");
            } else {
                drawArrow(arrow[c], c, parent);
                arrow[c].setAttribute("class", "arrow" + (s.chain[c] && s.chain[parent] ? " chain" : anyChain ? " dim" : ""));
            }
        }

        if (s.i >= 0 && s.j >= 0) {
            drawArrow(question, s.i, s.j);
            question.setAttribute("class", "arrow question " + verdictClass(s.verdict));
        } else {
            question.setAttribute("class", "arrow question hidden");
        }
    }

    /** Every tile keeps its number. When the order changes, the tile slides to its new column. */
    private void placeTiles(int[] nums) {
        boolean known = true;
        int[] tileAt = new int[n];
        boolean[] used = new boolean[n];
        for (int c = 0; c < n; c++) {
            tileAt[c] = -1;
            for (int t = 0; t < n && tileAt[c] < 0; t++) {
                if (!used[t] && ("" + nums[c]).equals(tileText[t].getTextContent())) tileAt[c] = t;
            }
            if (tileAt[c] < 0) known = false;
            else used[tileAt[c]] = true;
        }
        for (int c = 0; c < n; c++) {
            int t = known ? tileAt[c] : c;
            Dom.text(tileText[t], "" + nums[c]);
            if (nums[c] > 9999) tileText[t].setAttribute("class", "small");
            tile[t].setAttribute("style", "transform:translate(" + x(c) + "px,0)");
            tile[t].setAttribute("data-column", "" + c);
        }
    }

    /** A tile isn't tied to a column, so it is coloured by the column it stands in now. */
    private void colourTiles(Scene s, boolean anyChain) {
        for (int t = 0; t < n; t++) {
            int c = Integer.parseInt(tile[t].getAttribute("data-column"));
            String who = c == s.i ? " is-i" : c == s.j ? " is-j " + verdictClass(s.verdict) : "";
            tile[t].setAttribute("class", "cell num" + who + (s.chain[c] ? " chain" : anyChain ? " dim" : ""));
        }
    }

    private static String verdictClass(Verdict v) {
        return v == Verdict.YES ? "yes" : v == Verdict.NO ? "no" : "asking";
    }

    private static int x(int column) {
        return LEFT + column * PITCH + PITCH / 2;
    }

    private int rowY(int row) {
        return top + 30 + row * ROW;
    }

    private void label(String name, int y) {
        Dom.text(Dom.svg(svg, "text", "class", "row-name", "x", "0", "y", "" + y), name);
    }

    private static void box(Element g, int centre, int y) {
        Dom.svg(g, "rect", "x", "" + (centre - CELL / 2), "y", "" + y, "width", "" + CELL, "height", "" + CELL_HEIGHT, "rx", "5");
    }

    private Element arrowElement(String cssClass) {
        Element g = Dom.svg(svg, "g", "class", cssClass + " hidden");
        Dom.svg(g, "path", "class", "line");
        Dom.svg(g, "path", "class", "head");
        return g;
    }

    private void drawArrow(Element g, int from, int to) {
        int inward = to < from ? 6 : -6;
        int x1 = x(from) - inward;
        int x2 = x(to) + inward;
        int y = top;
        int h = (18 + 11 * Math.abs(from - to)) * 4 / 3;
        g.querySelector(".line").setAttribute("d",
                "M" + x1 + " " + y + " C" + x1 + " " + (y - h) + " " + x2 + " " + (y - h) + " " + x2 + " " + (y - 6));
        g.querySelector(".head").setAttribute("d",
                "M" + (x2 - 5) + " " + (y - 8) + " L" + (x2 + 5) + " " + (y - 8) + " L" + x2 + " " + y + " Z");
    }
}
