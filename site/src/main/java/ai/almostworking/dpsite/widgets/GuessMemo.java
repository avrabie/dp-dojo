package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.ArrayView;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.levels.HouseRobber;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;

/** The student fills the House Robber memo, from the last house to the first. */
public final class GuessMemo {
    private final HTMLElement stage;
    private final HTMLElement message;
    private final HTMLElement form;
    private final HTMLElement name;
    private final HTMLInputElement input;

    private HouseRobber level;
    private ArrayView view;
    private int column;
    private int firstTry;
    private boolean missed;

    public GuessMemo(HTMLElement host, int[] first) {
        host.setTextContent("");
        stage = Dom.add(host, "div", "stage");
        form = Dom.add(host, "form", "guess");
        HTMLElement label = Dom.add(form, "label", "");
        name = Dom.add(label, "code", "");
        input = (HTMLInputElement) Dom.add(label, "input", "");
        input.setAttribute("autocomplete", "off");
        input.setAttribute("size", "3");
        Dom.text(Dom.add(form, "button", "primary"), "Check");
        Dom.button(form, "Show me", "quiet", this::showMe);
        form.onEvent("submit", e -> { e.preventDefault(); check(); });
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        Dom.button(Dom.add(host, "div", "controls"), "New houses", "quiet", () -> start(random()));
        start(first);
    }

    private void start(int[] nums) {
        level = new HouseRobber(nums);
        view = new ArrayView(stage, nums.length, -1, false, "dp");
        column = nums.length - 1;
        firstTry = 0;
        missed = false;
        say("", "Start at the last house, index " + column + ". Nothing comes after it. What is the most money from there to the end?");
        next();
    }

    private void next() {
        int n = level.nums().length;
        Scene s = new Scene(level.nums(), level.dp());
        s.done = new boolean[n];
        for (int c = column + 1; c < n; c++) s.done[c] = true;
        s.blank = "?";
        boolean finished = column < 0;
        form.setHidden(finished);
        if (!finished) {
            s.i = column;
            Dom.text(name, "dp[" + column + "] =");
            input.setValue("");
        }
        view.render(s);
    }

    private void check() {
        String v = input.getValue().trim();
        if (!v.matches("-?[0-9]{1,6}")) {
            say("bad", "Type a whole number: the most money from house " + column + " to the end.");
            return;
        }
        String problem = problem(Integer.parseInt(v));
        if (problem != null) {
            missed = true;
            say("bad", problem);
            return;
        }
        if (!missed) firstTry++;
        advance("Yes. " + explain());
    }

    /** Says what is wrong first, then why. Null when the guess is right. */
    private String problem(int guess) {
        int i = column;
        int[] nums = level.nums();
        int right = level.dp()[i];
        if (guess == right) return null;
        int rob = nums[i] + level.from(i + 2);
        int skip = level.from(i + 1);
        String robText = "rob = " + nums[i] + " + `dp[" + (i + 2) + "]` = " + nums[i] + " + " + level.from(i + 2) + " = " + rob;
        if (i + 2 >= nums.length) robText = "rob = " + nums[i] + (i + 2 == nums.length ? ", because house " + (i + 2) + " is past the end" : "");
        String skipText = i + 1 >= nums.length ? "skip = 0, because nothing comes after it" : "skip = `dp[" + (i + 1) + "]` = " + skip;
        if (guess == rob) return guess + " is what you get when you rob house " + i + ". But " + skipText + ", and that is more. Take the larger one.";
        if (guess == skip) return guess + " is what you get when you skip house " + i + ". But " + robText + ", and that is more. Take the larger one.";
        if (i + 1 < nums.length && guess == nums[i] + level.from(i + 1)) {
            return guess + " is too much: it robs house " + i + " and its neighbour. After house " + i + ", the next house you may rob is " + (i + 2) + ". So " + robText + ".";
        }
        if (guess == nums[i]) return guess + " is only house " + i + ". " + (i + 2 < nums.length ? "After robbing it you may still take `dp[" + (i + 2) + "]`. " : "") + "Compare " + robText + " with " + skipText + ".";
        if (guess > right) return guess + " is too much. Compare two choices: " + robText + ", and " + skipText + ".";
        return "You can take more than " + guess + ". Compare two choices: " + robText + ", and " + skipText + ".";
    }

    private String explain() {
        int i = column;
        int[] nums = level.nums();
        int rob = nums[i] + level.from(i + 2);
        int skip = level.from(i + 1);
        return "rob = " + nums[i] + " + " + level.from(i + 2) + " = " + rob + ", skip = " + skip + ", so `dp[" + i + "] = " + level.dp()[i] + "`.";
    }

    private void showMe() {
        advance(explain());
    }

    private void advance(String text) {
        int n = level.nums().length;
        column--;
        missed = false;
        if (column < 0) {
            say("good", text + " You filled the whole memo, " + firstTry + " of " + n + " at the first try. The answer is `dp[0] = " + level.answer() + "`.");
        } else {
            say("good", text + " Now house " + column + ".");
            input.focus();
        }
        next();
    }

    private static int[] random() {
        int[] nums = new int[6];
        for (int k = 0; k < nums.length; k++) nums[k] = 1 + (int) (Math.random() * 12);
        return nums;
    }

    private void say(String mood, String text) {
        message.setClassName("message " + mood);
        Dom.rich(message, text);
    }
}
