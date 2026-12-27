package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.LargestDivisibleSubset;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.dom.html.HTMLElement;

/** The student finds the largest group by clicking numbers. */
public final class PickGroup {
    private final int[] nums;
    private final boolean[] picked;
    private final HTMLElement[] tiles;
    private final HTMLElement message;
    private final int bestSize;

    public PickGroup(HTMLElement host, int[] nums) {
        this.nums = nums;
        this.picked = new boolean[nums.length];
        this.tiles = new HTMLElement[nums.length];
        this.bestSize = new LargestDivisibleSubset(nums).answer().size();
        host.setTextContent("");
        HTMLElement row = Dom.add(host, "div", "tiles");
        for (int k = 0; k < nums.length; k++) {
            int index = k;
            tiles[k] = Dom.button(row, "" + nums[k], "tile", () -> {
                picked[index] = !picked[index];
                update();
            });
        }
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        update();
    }

    private void update() {
        List<Integer> group = new ArrayList<>();
        boolean[] conflict = new boolean[nums.length];
        String problem = null;
        for (int a = 0; a < nums.length; a++) {
            if (!picked[a]) continue;
            group.add(nums[a]);
            for (int b = a + 1; b < nums.length; b++) {
                if (!picked[b] || nums[a] % nums[b] == 0 || nums[b] % nums[a] == 0) continue;
                conflict[a] = true;
                conflict[b] = true;
                if (problem == null) problem = Math.min(nums[a], nums[b]) + " doesn't divide " + Math.max(nums[a], nums[b]) + ". Take one of them out.";
            }
        }
        boolean solved = problem == null && group.size() == bestSize;
        for (int k = 0; k < nums.length; k++) {
            tiles[k].setAttribute("aria-pressed", "" + picked[k]);
            tiles[k].setClassName("tile" + (conflict[k] ? " wrong" : solved && picked[k] ? " right" : ""));
        }
        message.setClassName("message" + (solved ? " good" : problem != null ? " bad" : ""));
        if (group.isEmpty()) {
            Dom.rich(message, "Click numbers to put them in your group.");
        } else if (problem != null) {
            Dom.rich(message, problem);
        } else if (solved) {
            Dom.rich(message, "That is the largest group: " + bestSize + " numbers, and every pair divides.");
        } else if (group.size() == 1) {
            Dom.rich(message, "A group of 1 always works. Add another number.");
        } else {
            Dom.rich(message, "This group works, with " + group.size() + " numbers. There is a larger one.");
        }
    }
}
