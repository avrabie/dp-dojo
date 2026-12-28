package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.HouseRobber;
import ai.almostworking.dpsite.levels.LargestDivisibleSubset;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.dom.html.HTMLElement;

/** The student finds the best group by clicking numbers. A rule says which pairs clash and how good a group is. */
public final class PickGroup {
    /** What makes a group allowed, and what the page says about it. */
    public interface Rule {
        /** Why the numbers at a and b (a before b) can't both be in the group, or null when they can. */
        String clash(int[] nums, int a, int b);

        /** How good a group is. Larger is better. */
        int score(int[] nums, List<Integer> picked);

        /** The score of the best group. */
        int best(int[] nums);

        String empty();

        String solved(int[] nums, int score);

        /** The group is allowed, but not the best. */
        String progress(int[] nums, List<Integer> picked, int score);
    }

    /** Largest Divisible Subset: every pair divides, and more numbers are better. */
    public static Rule dividing() {
        return new Rule() {
            @Override public String clash(int[] nums, int a, int b) {
                if (nums[a] % nums[b] == 0 || nums[b] % nums[a] == 0) return null;
                return Math.min(nums[a], nums[b]) + " doesn't divide " + Math.max(nums[a], nums[b]) + ". Take one of them out.";
            }
            @Override public int score(int[] nums, List<Integer> picked) { return picked.size(); }
            @Override public int best(int[] nums) { return new LargestDivisibleSubset(nums).answer().size(); }
            @Override public String empty() { return "Click numbers to put them in your group."; }
            @Override public String solved(int[] nums, int score) { return "That is the largest group: " + score + " numbers, and every pair divides."; }
            @Override public String progress(int[] nums, List<Integer> picked, int score) {
                return picked.size() == 1 ? "A group of 1 always works. Add another number." : "This group works, with " + picked.size() + " numbers. There is a larger one.";
            }
        };
    }

    /** House Robber: never two neighbours, and more money is better. */
    public static Rule houses() {
        return new Rule() {
            @Override public String clash(int[] nums, int a, int b) {
                return b == a + 1 ? "Houses " + a + " and " + b + " are neighbours, and the alarm goes off. Take one of them out." : null;
            }
            @Override public int score(int[] nums, List<Integer> picked) {
                int sum = 0;
                for (int k : picked) sum += nums[k];
                return sum;
            }
            @Override public int best(int[] nums) { return HouseRobber.best(nums); }
            @Override public String empty() { return "Click houses to rob them. Never take two neighbours."; }
            @Override public String solved(int[] nums, int score) { return "That is the most you can take: " + score + "."; }
            @Override public String progress(int[] nums, List<Integer> picked, int score) {
                return "You take " + score + ", and no two houses are neighbours. You can take more.";
            }
        };
    }

    private final int[] nums;
    private final Rule rule;
    private final boolean[] picked;
    private final HTMLElement[] tiles;
    private final HTMLElement message;
    private final int best;

    public PickGroup(HTMLElement host, int[] nums, Rule rule) {
        this.nums = nums;
        this.rule = rule;
        this.picked = new boolean[nums.length];
        this.tiles = new HTMLElement[nums.length];
        this.best = rule.best(nums);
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
        boolean[] clash = new boolean[nums.length];
        String problem = null;
        for (int a = 0; a < nums.length; a++) {
            if (!picked[a]) continue;
            group.add(a);
            for (int b = a + 1; b < nums.length; b++) {
                if (!picked[b]) continue;
                String why = rule.clash(nums, a, b);
                if (why == null) continue;
                clash[a] = true;
                clash[b] = true;
                if (problem == null) problem = why;
            }
        }
        int score = rule.score(nums, group);
        boolean solved = problem == null && !group.isEmpty() && score == best;
        for (int k = 0; k < nums.length; k++) {
            tiles[k].setAttribute("aria-pressed", "" + picked[k]);
            tiles[k].setClassName("tile" + (clash[k] ? " wrong" : solved && picked[k] ? " right" : ""));
        }
        message.setClassName("message" + (solved ? " good" : problem != null ? " bad" : ""));
        if (group.isEmpty()) {
            Dom.rich(message, rule.empty());
        } else if (problem != null) {
            Dom.rich(message, problem);
        } else if (solved) {
            Dom.rich(message, rule.solved(nums, score));
        } else {
            Dom.rich(message, rule.progress(nums, group, score));
        }
    }
}
