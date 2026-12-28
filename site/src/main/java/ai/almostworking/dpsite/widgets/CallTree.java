package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.CallShape;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Every call that a recursion makes, as a tree. With the memo on, a repeated call is answered at once, and the calls
 * under it never happen. The shape says which calls there are.
 */
public final class CallTree {
    private static final int GAP = 44;
    private static final int LEVEL = 62;

    private record Node(CallShape.Call call, int x, int y, List<Node> children) { }

    private final CallShape shape;
    private final HTMLElement stage;
    private final HTMLElement message;
    private final HTMLElement memoButton;
    private final HTMLElement[] sizeButtons;
    private final List<Element> elements = new ArrayList<>();
    private final List<Node> nodes = new ArrayList<>();
    private int size;
    private boolean memo;
    private int nextLeaf;

    public CallTree(HTMLElement host, CallShape shape) {
        this.shape = shape;
        size = shape.start();
        sizeButtons = new HTMLElement[shape.largest() - shape.smallest() + 1];
        host.setTextContent("");
        HTMLElement controls = Dom.add(host, "div", "controls");
        memoButton = Dom.button(controls, "Memo is off", "primary", () -> { memo = !memo; update(); });
        for (int k = 0; k < sizeButtons.length; k++) {
            int s = k + shape.smallest();
            sizeButtons[k] = Dom.button(controls, shape.sizeName(s), "quiet", () -> { size = s; draw(); });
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
        Node root = place(CallShape.tree(shape, size));
        int depth = 0;
        for (Node node : nodes) depth = Math.max(depth, node.call.depth());

        int width = Math.max(nextLeaf, 4) * GAP;
        int height = depth * LEVEL + 50;
        stage.setTextContent("");
        Element svg = Dom.svg(stage, "svg", "viewBox", "0 0 " + width + " " + height, "class", "tree", "role", "img",
                "aria-label", "The tree of calls", "style", "min-width:" + width * 6 / 10 + "px;max-width:" + width * 5 / 4 + "px");
        lines(svg, root);
        for (Node node : nodes) {
            Element g = Dom.svg(svg, "g");
            Dom.svg(g, "circle", "cx", "" + node.x, "cy", "" + node.y, "r", "17");
            Dom.text(Dom.svg(g, "text", "x", "" + node.x, "y", "" + (node.y + 5)), shape.label(node.call.id()));
            track(g, "call", node);
        }
        update();
    }

    /** Places the leaves from left to right, and every other call above the middle of its children. */
    private Node place(CallShape.Call call) {
        List<Node> children = new ArrayList<>();
        for (CallShape.Call child : call.children()) children.add(place(child));
        int x = children.isEmpty() ? nextLeaf++ * GAP + GAP / 2 : (children.get(0).x + children.get(children.size() - 1).x) / 2;
        Node node = new Node(call, x, 24 + call.depth() * LEVEL, children);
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
        CallShape.Kind kind = node.call.withMemo();
        e.setAttribute("data-kind", switch (kind) {
            case NEVER -> "never";
            case FROM_MEMO -> "memo";
            case BASE -> "work base";
            default -> "work";
        });
        e.setAttribute("data-name", name + (shape.isBase(node.call.id(), size) ? " end" : "") + (shape.isGoal(node.call.id(), size) ? " goal" : ""));
        elements.add(e);
    }

    private void update() {
        for (Element e : elements) {
            e.setAttribute("class", e.getAttribute("data-name") + (memo ? " " + e.getAttribute("data-kind") : ""));
        }
        int work = 0;
        int fromMemo = 0;
        int base = 0;
        for (Node node : nodes) {
            switch (node.call.withMemo()) {
                case WORK -> work++;
                case FROM_MEMO -> fromMemo++;
                case BASE -> base++;
                default -> { }
            }
        }
        Dom.text(memoButton, memo ? "Memo is on" : "Memo is off");
        memoButton.setAttribute("aria-pressed", "" + memo);
        for (int k = 0; k < sizeButtons.length; k++) sizeButtons[k].setAttribute("aria-pressed", "" + (k + shape.smallest() == size));
        Dom.rich(message, memo ? shape.memo(size, work + fromMemo + base, work, fromMemo, base) : shape.plain(size, nodes.size()));
    }
}
