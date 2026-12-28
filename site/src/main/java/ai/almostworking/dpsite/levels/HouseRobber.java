package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.draw.Verdict;
import ai.almostworking.dpsite.player.Frame;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Level 1, LeetCode 198. Recursion with a memo: f(i) is the most money you can take from house i to the end.
 * The calls to record(...) are the only extra lines: they save a picture of the memo, and the page plays those pictures.
 */
public final class HouseRobber {
    private final int[] nums;
    private final int[] dp;
    private final List<Frame> frames = new ArrayList<>();
    private final List<Integer> open = new ArrayList<>();
    private final int answer;

    public HouseRobber(int[] input) {
        nums = input.clone();
        dp = new int[nums.length];
        answer = rob();
    }

    public int[] nums() { return nums; }
    /** The full memo: dp[i] is the most money from house i to the end. */
    public int[] dp() { return dp; }
    public int answer() { return answer; }
    public List<Frame> frames() { return frames; }

    /** The answer without the recording, for any input. */
    public static int best(int[] nums) {
        return new HouseRobber(nums).answer;
    }

    /** The most money from house i to the end, counting houses past the end as 0. */
    public int from(int i) {
        return i < nums.length ? dp[i] : 0;
    }

    private int rob() {
        Arrays.fill(dp, -1);
        record("start", "Fill `dp` with -1. It means: not solved yet. Then ask `f(0)`, the most money from house 0 to the end.", true, scene());
        int result = f(0);
        record("answer", "`f(0)` returned " + result + ". That is the most money from all " + nums.length + " houses.", true, scene());
        return result;
    }

    private int f(int i) {
        open.add(i);
        try {
            if (i >= nums.length) {
                record("base", "`f(" + i + ")`: house " + i + " is past the last house. Nothing is left, so return 0.", false, scene());
                return 0;
            }
            if (dp[i] != -1) {
                Scene s = at(i);
                s.read = i;
                record("read", "`f(" + i + ")` again. `dp[" + i + "]` is " + dp[i] + ", not -1, so it was solved before. Return " + dp[i] + " at once.", false, s);
                return dp[i];
            }
            record("call", "`f(" + i + ")`: the most money from house " + i + " to the end. House " + i + " has " + nums[i] + ".", true, at(i));

            record("rob", "Rob house " + i + ": take its " + nums[i] + ". House " + (i + 1) + " is its neighbour, so the next house you may rob is "
                    + (i + 2) + ". Ask `f(" + (i + 2) + ")`.", false, asking(i, i + 2, Verdict.ASKING));
            int after = f(i + 2);
            int rob = nums[i] + after;
            record("rob", "`f(" + (i + 2) + ")` is " + after + ". So rob = " + nums[i] + " + " + after + " = " + rob + ".", false, asking(i, i + 2, Verdict.ASKING));

            record("skip", "Skip house " + i + ": take nothing here, and ask `f(" + (i + 1) + ")`.", false, asking(i, i + 1, Verdict.ASKING));
            int skip = f(i + 1);
            record("skip", "`f(" + (i + 1) + ")` is " + skip + ". So skip = " + skip + ".", false, asking(i, i + 1, Verdict.ASKING));

            dp[i] = Math.max(rob, skip);
            Scene s = asking(i, rob >= skip ? i + 2 : i + 1, Verdict.YES);
            s.stored = i;
            record("store", (rob == skip ? "Rob and skip both give " + rob + ". " : rob > skip
                    ? "Robbing gives more: " + rob + " against " + skip + ". " : "Skipping gives more: " + skip + " against " + rob + ". ")
                    + "Store `dp[" + i + "] = " + dp[i] + "` and return it.", false, s);
            return dp[i];
        } finally {
            open.remove(open.size() - 1);
        }
    }

    private Scene scene() {
        Scene s = new Scene(nums, dp);
        s.done = new boolean[nums.length];
        for (int c = 0; c < nums.length; c++) s.done[c] = dp[c] != -1;
        s.blank = "-1";
        s.showArrows = false;
        if (!open.isEmpty()) {
            StringBuilder calls = new StringBuilder();
            for (int k : open) calls.append(calls.length() == 0 ? "" : " → ").append("f(").append(k).append(")");
            s.calls = calls.toString();
        }
        return s;
    }

    private Scene at(int i) {
        Scene s = scene();
        s.i = i;
        return s;
    }

    /** House i asks a later house. The arrow is drawn only when that house exists. */
    private Scene asking(int i, int j, Verdict verdict) {
        Scene s = at(i);
        if (j < nums.length) {
            s.j = j;
            s.verdict = verdict;
        }
        return s;
    }

    private void record(String line, String message, boolean chapter, Scene scene) {
        frames.add(new Frame(line, message, chapter, scene));
    }
}
