import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Starter for the lesson. It compiles and runs as it is. Fill in one TODO at a time, then run it again. */
public class LargestDivisibleSubsetStarter {

    public static void main(String[] args) {
        int[] nums = {4, 8, 1, 9, 2, 3};
        System.out.println("answer: " + largestDivisibleSubset(nums));
    }

    static List<Integer> largestDivisibleSubset(int[] nums) {
        // TODO step 0: put nums in the order that makes the problem easy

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
        // TODO step 1: fill len[i]
        // TODO step 2: fill parent[i]
    }

    /** Returns the index of the largest value in len. */
    static int indexOfBest(int[] len) {
        return 0;   // TODO step 3
    }

    /** Collects the chain that ends at index, by following the parents until -1. */
    static List<Integer> walkBack(int[] nums, int[] parent, int index) {
        return new ArrayList<>();   // TODO step 4
    }

    /** Prints one row of the picture, with the columns lined up. */
    static void show(String name, int[] row) {
        StringBuilder line = new StringBuilder(String.format("%-8s", name + ":"));
        for (int x : row) line.append(String.format("%4d", x));
        System.out.println(line);
    }
}
