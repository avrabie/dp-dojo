package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.ArrayView;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.levels.LargestDivisibleSubset;
import org.teavm.jso.dom.html.HTMLElement;

/** The arrays are already filled. The student walks back through the parents by clicking. */
public final class FollowParents {
    private final LargestDivisibleSubset level;
    private final ArrayView view;
    private final HTMLElement message;
    private boolean[] visited;
    private int current;

    public FollowParents(HTMLElement host, int[] input) {
        level = new LargestDivisibleSubset(input);
        host.setTextContent("");
        HTMLElement stage = Dom.add(host, "div", "stage");
        view = new ArrayView(stage, input.length, 1, "len", "parent");
        view.onColumn(this::click);
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        Dom.button(Dom.add(host, "div", "controls"), "Start again", "quiet", this::restart);
        restart();
    }

    private void restart() {
        visited = new boolean[level.nums().length];
        current = -1;
        say("", "Where does the longest chain end? Click the column with the largest `len`.");
        draw();
    }

    private void click(int c) {
        int[] len = level.len();
        if (current == -1) {
            for (int k = 0; k < len.length; k++) {
                if (len[k] > len[c]) {
                    say(" bad", "`len[" + c + "]` is " + len[c] + ", but there is a larger one.");
                    return;
                }
            }
        } else {
            int parent = level.parent()[current];
            if (parent == -1) return;
            if (c != parent) {
                say(" bad", "Look at the `parent` row under " + level.nums()[current] + ". It says " + parent + ", so go to index " + parent + ".");
                return;
            }
        }
        current = c;
        visited[c] = true;
        int parent = level.parent()[c];
        if (parent == -1) {
            say(" good", "The parent is -1, so the chain starts here. You collected `" + level.answer() + "`, and that is the whole algorithm.");
        } else {
            say("", level.nums()[c] + " is in the group. Which number does it follow? Read its `parent`, and click that index.");
        }
        draw();
    }

    private void draw() {
        Scene s = new Scene(level.nums(), level.len(), level.parent());
        s.filled = visited.length;
        s.i = current;
        System.arraycopy(visited, 0, s.chain, 0, visited.length);
        view.render(s);
    }

    private void say(String mood, String text) {
        message.setClassName("message" + mood);
        Dom.rich(message, text);
    }
}
