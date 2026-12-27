package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Every call that endingAt makes for the last of 1, 2, 4, 8, ... With the memo on, a repeated call is answered
 * at once, and the calls under it never happen.
 */
public final class CallTree {
    private static final int GAP = 44;
    private static final int LEVEL = 62;

    private enum Kind { WORK, FROM_MEMO, NEVER }

    private record Node(int index, int x, int y, Kind withMemo, List<Node> children) { }

    private final HTMLElement stage;
    private final HTMLElement message;
    private final HTMLElement memoButton;
    private final HTMLElement[] sizeButtons = new HTMLElement[4];
    private final List<Element> elements = new ArrayList<>();
    private final List<Node> nodes = new ArrayList<>();
    private int size = 5;
    private boolean memo;
    private int nextLeaf;
    private boolean[] solved;

    public CallTree(HTMLElement host) {
        host.setTextContent("");
        HTMLElement controls = Dom.add(host, "div", "controls");
        memoButton = Dom.button(controls, "Memo is off", "primary", () -> { memo = !memo; update(); });
        for (int k = 0; k < sizeButtons.length; k++) {
            int s = k + 3;
            sizeButtons[k] = Dom.button(controls, s + " numbers", "quiet", () -> { size = s; draw(); });
        }
        stage = Dom.add(host, "div", "stage");
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        draw();
    }

    private void draw() {
        nodes.clear();
        elements.clear();
        nextLeaf = 0;
        solved = new boolean[size];
        Node root = build(size - 1, 0, false);

        int width = Math.max(nextLeaf, 4) * GAP;
        int height = (size - 1) * LEVEL + 50;
        stage.setTextContent("");
        Element svg = Dom.svg(stage, "svg", "viewBox", "0 0 " + width + " " + height, "class", "tree", "role", "img",
                "aria-label", "The tree of calls", "style", "min-width:" + width * 6 / 10 + "px;max-width:" + width * 5 / 4 + "px");
        lines(svg, root);
        for (Node node : nodes) {
            Element g = Dom.svg(svg, "g");
            Dom.svg(g, "circle", "cx", "" + node.x, "cy", "" + node.y, "r", "17");
            Dom.text(Dom.svg(g, "text", "x", "" + node.x, "y", "" + (node.y + 5)), "" + (1 << node.index));
            track(g, "call", node);
        }
        update();
    }

    /** Places the leaves from left to right, and every other call above the middle of its children. */
    private Node build(int index, int depth, boolean skipped) {
        Kind kind = skipped ? Kind.NEVER : solved[index] ? Kind.FROM_MEMO : Kind.WORK;
        List<Node> children = new ArrayList<>();
        for (int j = 0; j < index; j++) children.add(build(j, depth + 1, kind != Kind.WORK));
        if (kind == Kind.WORK) solved[index] = true;
        int x = children.isEmpty() ? nextLeaf++ * GAP + GAP / 2 : (children.get(0).x + children.get(children.size() - 1).x) / 2;
        Node node = new Node(index, x, 24 + depth * LEVEL, kind, children);
        nodes.add(node);
        return node;
    }

    private void lines(Element svg, Node node) {
        for (Node child : node.children) {
            Element line = Dom.svg(svg, "path", "d", "M" + node.x + " " + (node.y + 17) + " L" + child.x + " " + (child.y - 17));
            track(line, "branch", child);
            lines(svg, child);
        }
    }

    private void track(Element e, String name, Node node) {
        e.setAttribute("data-kind", node.withMemo == Kind.NEVER ? "never" : node.withMemo == Kind.FROM_MEMO ? "memo" : "work");
        e.setAttribute("data-name", name);
        elements.add(e);
    }

    private void update() {
        for (Element e : elements) {
            e.setAttribute("class", e.getAttribute("data-name") + (memo ? " " + e.getAttribute("data-kind") : ""));
        }
        int work = 0;
        int fromMemo = 0;
        for (Node node : nodes) {
            if (node.withMemo == Kind.WORK) work++;
            if (node.withMemo == Kind.FROM_MEMO) fromMemo++;
        }
        Dom.text(memoButton, memo ? "Memo is on" : "Memo is off");
        memoButton.setAttribute("aria-pressed", "" + memo);
        for (int k = 0; k < sizeButtons.length; k++) sizeButtons[k].setAttribute("aria-pressed", "" + (k + 3 == size));
        int last = 1 << (size - 1);
        if (memo) {
            Dom.rich(message, "With the memo, " + last + " needs " + (work + fromMemo) + " calls. Only " + work
                    + " do real work, one per number. The " + fromMemo + " with a dashed circle read the memo, and the faded ones never happen.");
        } else {
            Dom.rich(message, "To answer for " + last + ", plain recursion makes " + nodes.size()
                    + " calls. One more number doubles that. Look how often the same number comes back.");
        }
    }
}
