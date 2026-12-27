import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Finished version of the lesson. Written by Adrian, step by step. */
public class LargestDivisibleSubsetSolution {

    public static void main(String[] args) {
        int[] nums = {4, 8, 1, 9, 2, 3};
        System.out.println("answer: " + largestDivisibleSubset(nums));
    }

    static List<Integer> largestDivisibleSubset(int[] nums) {
        Arrays.sort(nums);

        int[] len = new int[nums.length];       // len[i]    = longest chain that ends at i
        int[] parent = new int[nums.length];    // parent[i] = index of the number i follows, or -1

        for (int i = 0; i < nums.length; i++) f(nums, i, len, parent);

        show("nums", nums);
        show("len", len);
        show("parent", parent);

        int index = indexOfBest(len);
        return walkBack(nums, parent, index);
    }

    /** Works out len[i] and parent[i], using only the numbers before i. */
    static void f(int[] nums, int i, int[] len, int[] parent) {
        int maxLen = 1;
        parent[i] = -1;
        for (int j = 0; j < i; j++) {
            if (nums[i] % nums[j] == 0) {
                if (len[j] + 1 > maxLen) {
                    maxLen = len[j] + 1;
                    parent[i] = j;
                }
            }
        }
        len[i] = maxLen;
    }

    /** Returns the index of the largest value in len. */
    static int indexOfBest(int[] len) {
        int maxLen = 0;
        int maxIndex = 0;
        for (int i = 0; i < len.length; i++) {
            if (len[i] > maxLen) {
                maxLen = len[i];
                maxIndex = i;
            }
        }
        return maxIndex;
    }

    /** Collects the chain that ends at index, by following the parents until -1. */
    static List<Integer> walkBack(int[] nums, int[] parent, int index) {
        if (index == -1) return new ArrayList<>();
        List<Integer> result = walkBack(nums, parent, parent[index]);
        result.add(nums[index]);
        return result;
    }

    /** Prints one row of the picture, with the columns lined up. */
    static void show(String name, int[] row) {
        StringBuilder line = new StringBuilder(String.format("%-8s", name + ":"));
        for (int x : row) line.append(String.format("%4d", x));
        System.out.println(line);
    }
}
