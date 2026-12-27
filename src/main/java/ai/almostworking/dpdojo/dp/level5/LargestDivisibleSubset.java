package ai.almostworking.dpdojo.dp.level5;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LargestDivisibleSubset {
    static void main() {
        int[] nums = {2, 3, 4, 8, 9, 12, 27, 81};
        Arrays.sort(nums);
        System.out.println("nums: " + Arrays.toString(nums));
        System.out.println("Largest Divisible Subset: " + largestDivisibleSubset(nums));
    }

    private static List<Integer> largestDivisibleSubset(int[] nums) {
        int[] len = new int[nums.length];       // longest chain ending at i
        int[] parent = new int[nums.length];    // previous index in the chain
        parent[0] = -1;

        for (int i = 0; i < nums.length; i++) f(nums, i, len, parent);
        System.out.println("len: " + Arrays.toString(len));
        System.out.println("parent: " + Arrays.toString(parent));
        int index = indexOfBest(nums, len, parent);
        System.out.println("max chain index: " + index);
        System.out.println("max chain length: " + len[index]);
        return walkBack(nums, parent, index);
    }

    private static int indexOfBest(int[] nums, int[] len, int[] parent) {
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

    public static void f(int[] nums, int i, int[] len, int[] parent) {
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

    private static List<Integer> walkBack(int[] nums, int[] parent, int index) {
        if (index == -1) return new ArrayList<>();
        List<Integer> result = walkBack(nums, parent, parent[index]);
        result.add(nums[index]);
        return result;
    }


}
