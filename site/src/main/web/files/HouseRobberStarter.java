import java.util.*;

/** Starter for the House Robber lesson. It compiles and runs as it is. Fill in one TODO at a time, then run it again. */
public class HouseRobberStarter {

    public static void main(String[] args) {
        int[] nums = {2, 7, 9, 3, 1};
        System.out.println("answer: " + rob(nums));
    }

    static int rob(int[] nums) {
        int[] dp = new int[nums.length];
        // TODO step 3: fill dp with -1, the mark for "not solved yet"
        int answer = f(nums, 0, dp);
        show("nums", nums);
        show("dp", dp);
        return answer;
    }

    // The most money you can take from house i to the end
    static int f(int[] nums, int i, int[] dp) {
        // TODO step 0: the base case
        // TODO step 3: read the memo
        // TODO step 1: rob house i
        // TODO step 2: skip house i, and return the larger
        return nums[i];   // for now: only the money of house i
    }

    static void show(String name, int[] row) {
        System.out.println(name + ": " + Arrays.toString(row));
    }
}
