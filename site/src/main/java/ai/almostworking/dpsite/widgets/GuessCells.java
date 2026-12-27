package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.ArrayView;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.levels.LargestDivisibleSubset;
import ai.almostworking.dpsite.levels.OutputCheck;
import java.util.TreeSet;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;

/** The student fills len and parent, one column at a time. */
public final class GuessCells {
    /** Numbers with many small divisors, so that random rounds have chains in them. */
    private static final int[] POOL = {1, 2, 3, 4, 5, 6, 8, 9, 10, 12, 15, 16, 18, 20, 24, 27, 30, 32, 36, 40, 48, 54, 60, 72};

    private final HTMLElement stage;
    private final HTMLElement message;
    private final HTMLElement form;
    private final HTMLElement lenName;
    private final HTMLElement parentName;
    private final HTMLInputElement lenInput;
    private final HTMLInputElement parentInput;

    private LargestDivisibleSubset level;
    private ArrayView view;
    private int column;
    private int firstTry;
    private boolean missed;

    public GuessCells(HTMLElement host, int[] first) {
        host.setTextContent("");
        stage = Dom.add(host, "div", "stage");
        form = Dom.add(host, "form", "guess");
        HTMLElement a = Dom.add(form, "label", "");
        lenName = Dom.add(a, "code", "");
        lenInput = input(a);
        HTMLElement b = Dom.add(form, "label", "");
        parentName = Dom.add(b, "code", "");
        parentInput = input(b);
        Dom.text(Dom.add(form, "button", "primary"), "Check");
        Dom.button(form, "Show me", "quiet", this::showMe);
        form.onEvent("submit", e -> { e.preventDefault(); check(); });
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        Dom.button(Dom.add(host, "div", "controls"), "New numbers", "quiet", () -> start(random()));
        start(first);
    }

    private void start(int[] nums) {
        level = new LargestDivisibleSubset(nums);
        view = new ArrayView(stage, nums.length, 1, "len", "parent");
        column = 0;
        firstTry = 0;
        missed = false;
        say("", "Start with " + level.nums()[0] + ". Nobody stands before it. How long is its chain, and whom does it follow?");
        next();
    }

    private void next() {
        Scene s = new Scene(level.nums(), level.len(), level.parent());
        s.filled = column;
        boolean finished = column == level.nums().length;
        form.setHidden(finished);
        if (!finished) {
            s.i = column;
            Dom.text(lenName, "len[" + column + "] =");
            Dom.text(parentName, "parent[" + column + "] =");
            lenInput.setValue("");
            parentInput.setValue("");
        }
        view.render(s);
    }

    private void check() {
        int[] nums = level.nums();
        int[] len = level.len();
        Integer l = read(lenInput);
        Integer p = read(parentInput);
        if (l == null || p == null) {
            say("bad", "Fill in both boxes. If " + nums[column] + " follows nobody, its parent is -1.");
            return;
        }
        String problem = lenProblem(l, len, nums);
        if (problem == null) problem = parentProblem(p, len, nums);
        if (problem != null) {
            missed = true;
            say("bad", problem);
            return;
        }
        if (!missed) firstTry++;
        advance("Yes. " + explain());
    }

    private String lenProblem(int l, int[] len, int[] nums) {
        int right = len[column];
        if (l == right) return null;
        String who = OutputCheck.whoMayBeFollowed(nums, column, len);
        if (l == right - 1) return "`len` is one too small. Did you count " + nums[column] + " itself? " + who;
        if (l > right) return "`len` is too large. " + who + " Add 1 to the best of those" + (right == 1 ? ", or answer 1 when there is nobody." : ".");
        return "There is a longer chain. " + who;
    }

    private String parentProblem(int p, int[] len, int[] nums) {
        if (OutputCheck.isGoodParent(nums, len, column, p)) return null;
        if (len[column] == 1) return "`len` is right. But " + nums[column] + " follows nobody, so its parent is -1.";
        if (p == nums[level.parent()[column]]) return "`len` is right. For `parent`, write the index of " + p + ", not the number itself.";
        if (p == column) return "`len` is right. But " + nums[column] + " can't follow itself. Look at the numbers before it.";
        if (p < 0 || p > column) return "`len` is right. The parent must be the index of a number before " + nums[column] + ".";
        if (nums[column] % nums[p] != 0) return "`len` is right. But index " + p + " is the number " + nums[p] + ", and " + nums[column] + " can't be divided by it.";
        return "`len` is right. " + nums[p] + " divides " + nums[column] + ", but its chain is shorter. Follow the one with the largest `len`.";
    }

    private String explain() {
        int parent = level.parent()[column];
        int number = level.nums()[column];
        if (parent == -1) return number + " starts a chain of its own.";
        return number + " follows " + level.nums()[parent] + ", so its chain has length " + level.len()[parent] + " + 1 = " + level.len()[column] + ".";
    }

    private void showMe() {
        advance(explain());
    }

    private void advance(String text) {
        column++;
        missed = false;
        int n = level.nums().length;
        if (column == n) {
            say("good", text + " You filled the whole table, " + firstTry + " of " + n + " at the first try. The largest group is `" + level.answer() + "`.");
        } else {
            say("good", text + " Now " + level.nums()[column] + ".");
            lenInput.focus();
        }
        next();
    }

    private static int[] random() {
        TreeSet<Integer> chosen = new TreeSet<>();
        while (chosen.size() < 7) chosen.add(POOL[(int) (Math.random() * POOL.length)]);
        int[] nums = new int[chosen.size()];
        int k = 0;
        for (int x : chosen) nums[k++] = x;
        return nums;
    }

    private static HTMLInputElement input(HTMLElement label) {
        HTMLInputElement i = (HTMLInputElement) Dom.add(label, "input", "");
        i.setAttribute("autocomplete", "off");
        i.setAttribute("size", "3");
        return i;
    }

    private static Integer read(HTMLInputElement input) {
        String v = input.getValue().trim();
        return v.matches("-?[0-9]{1,6}") ? Integer.valueOf(v) : null;
    }

    private void say(String mood, String text) {
        message.setClassName("message " + mood);
        Dom.rich(message, text);
    }
}
