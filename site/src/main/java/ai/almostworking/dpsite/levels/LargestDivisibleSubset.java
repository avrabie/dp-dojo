package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.draw.Scene;
import ai.almostworking.dpsite.draw.Verdict;
import ai.almostworking.dpsite.player.Frame;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Level 5, LeetCode 368. The solution is the one from the lesson. The calls to record(...) are the only extra lines:
 * they save a picture of the arrays, and the page plays those pictures.
 */
public final class LargestDivisibleSubset {
    private final int[] nums;
    private final int[] len;
    private final int[] parent;
    private final List<Frame> frames = new ArrayList<>();
    private final List<Integer> answer;

    public LargestDivisibleSubset(int[] input) {
        nums = input.clone();
        len = new int[nums.length];
        parent = new int[nums.length];
        answer = largestDivisibleSubset();
    }

    public int[] nums() { return nums; }
    public int[] len() { return len; }
    public int[] parent() { return parent; }
    public List<Integer> answer() { return answer; }
    public List<Frame> frames() { return frames; }

    private List<Integer> largestDivisibleSubset() {
        record("start", "These are the numbers. We want the largest group in which every pair divides.", true, scene(0));
        Arrays.sort(nums);
        record("sort", "Sort first. Now a number can only be divisible by numbers before it.", true, scene(0));

        for (int i = 0; i < nums.length; i++) f(i);

        int index = indexOfBest();
        List<Integer> result = walkBack(index, new boolean[nums.length]);

        Scene end = scene(nums.length);
        for (int k = index; k != -1; k = parent[k]) end.chain[k] = true;
        record("answer", "Done. The largest group is `" + result + "`.", true, end);
        return result;
    }

    /** Works out len[i] and parent[i], using only the numbers before i. */
    private void f(int i) {
        int maxLen = 1;
        parent[i] = -1;
        record("init", nums[i] + " starts alone: a chain of length 1, and it follows nobody (-1).", true, asking(i, -1, maxLen, null));

        for (int j = 0; j < i; j++) {
            if (nums[i] % nums[j] == 0) {
                record("ask", "`" + nums[i] + " % " + nums[j] + "` is 0, so " + nums[i] + " may follow " + nums[j]
                        + ". That gives a chain of `len[" + j + "] + 1 = " + (len[j] + 1) + "`.", false, asking(i, j, maxLen, Verdict.YES));
                if (len[j] + 1 > maxLen) {
                    int before = maxLen;
                    maxLen = len[j] + 1;
                    parent[i] = j;
                    record("take", maxLen + " is longer than " + before + ", so take it. Remember the index: `parent[" + i + "] = " + j + "`.",
                            false, asking(i, j, maxLen, Verdict.YES));
                } else {
                    record("better", (len[j] + 1) + " is not longer than " + maxLen + ", so nothing changes.", false,
                            asking(i, j, maxLen, Verdict.NO));
                }
            } else {
                record("ask", "`" + nums[i] + " % " + nums[j] + "` is " + nums[i] % nums[j] + ", not 0, so " + nums[i]
                        + " can't follow " + nums[j] + ".", false, asking(i, j, maxLen, Verdict.NO));
            }
        }
        len[i] = maxLen;
        Scene stored = scene(i + 1);
        stored.i = i;
        record("store", "Everyone before " + nums[i] + " has answered. Store `len[" + i + "] = " + maxLen + "`.", false, stored);
    }

    /** Returns the index of the largest value in len. */
    private int indexOfBest() {
        int maxLen = 0;
        int maxIndex = 0;
        for (int i = 0; i < len.length; i++) {
            boolean better = len[i] > maxLen;
            int before = maxLen;
            if (better) {
                maxLen = len[i];
                maxIndex = i;
            }
            Scene s = scene(nums.length);
            s.i = i;
            s.best = maxIndex;
            record(better ? "best" : "scan", better
                    ? "`len[" + i + "]` is " + len[i] + ", the longest so far. Remember index " + i + "."
                    : "`len[" + i + "]` is " + len[i] + ", not longer than " + before + ".", i == 0, s);
        }
        return maxIndex;
    }

    /** Collects the chain that ends at index, by following the parents until -1. */
    private List<Integer> walkBack(int index, boolean[] visited) {
        if (index == -1) {
            record("stop", "The parent is -1, so the chain starts here. Return an empty list, and fill it on the way back.", false,
                    walking(-1, visited));
            return new ArrayList<>();
        }
        visited[index] = true;
        boolean first = true;
        for (int k = 0; k < visited.length; k++) if (k != index && visited[k]) first = false;
        record("down", (first ? "Start at the end of the longest chain, index " + index + ". " : "")
                + nums[index] + " is in the chain. Its parent is `" + parent[index] + "`"
                + (parent[index] == -1 ? "." : ", so go to index " + parent[index] + "."), first, walking(index, visited));

        List<Integer> result = walkBack(parent[index], visited);
        result.add(nums[index]);
        record("add", "Add " + nums[index] + ". The list is now `" + result + "`.", false, walking(index, visited));
        return result;
    }

    private Scene scene(int filled) {
        Scene s = new Scene(nums, len, parent);
        s.filled = filled;
        return s;
    }

    private Scene asking(int i, int j, int maxLen, Verdict verdict) {
        Scene s = scene(i);
        s.i = i;
        s.j = j;
        s.verdict = verdict;
        s.draft = new int[] {maxLen, parent[i]};
        return s;
    }

    private Scene walking(int index, boolean[] visited) {
        Scene s = scene(nums.length);
        s.i = index;
        System.arraycopy(visited, 0, s.chain, 0, visited.length);
        return s;
    }

    private void record(String line, String message, boolean chapter, Scene scene) {
        frames.add(new Frame(line, message, chapter, scene));
    }
}
