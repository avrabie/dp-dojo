import java.util.Arrays;

/** Level 5. State: "the best chain that ENDS at i". Reads EVERY earlier j that is compatible. */
class Level05Lis {

    /** Longest Increasing Subsequence, O(n^2). */
    static int lengthOfLIS(int[] a) {
        int[] dp = new int[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            dp[i] = 1;                                       // the chain that is just a[i]
            for (int j = 0; j < i; j++)
                if (a[j] < a[i]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);                    // the answer can end anywhere
        }
        return best;
    }

    /** Top-down: endingAt(i) = longest chain that ends at i. Every i can be the end, so try them all. */
    static int lengthOfLISMemo(int[] a) {
        Integer[] memo = new Integer[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) best = Math.max(best, endingAt(a, i, memo));
        return best;
    }
    private static int endingAt(int[] a, int i, Integer[] memo) {
        if (memo[i] != null) return memo[i];
        int best = 1;                                              // the chain that is just a[i]
        for (int j = 0; j < i; j++)
            if (a[j] < a[i]) best = Math.max(best, endingAt(a, j, memo) + 1);
        return memo[i] = best;
    }

    // ---- Variants ----

    /** O(n log n). tails[k] = smallest value that can end an increasing chain of length k + 1. */
    static int lengthOfLISFast(int[] a) {
        int[] tails = new int[a.length];
        int size = 0;
        for (int x : a) {
            int pos = Arrays.binarySearch(tails, 0, size, x);
            if (pos < 0) pos = -pos - 1;
            tails[pos] = x;
            if (pos == size) size++;
        }
        return size;
    }

    /** Number of LIS: carry a second table that counts how many chains reach the best length. */
    static int findNumberOfLIS(int[] a) {
        int n = a.length, best = 0, total = 0;
        int[] len = new int[n], count = new int[n];
        for (int i = 0; i < n; i++) {
            len[i] = count[i] = 1;
            for (int j = 0; j < i; j++) {
                if (a[j] >= a[i]) continue;
                if (len[j] + 1 > len[i]) { len[i] = len[j] + 1; count[i] = count[j]; }
                else if (len[j] + 1 == len[i]) count[i] += count[j];
            }
            if (len[i] > best) { best = len[i]; total = count[i]; }
            else if (len[i] == best) total += count[i];
        }
        return total;
    }

    /** Largest Divisible Subset (size only): sort, then "a[j] < a[i]" becomes "a[i] % a[j] == 0". */
    static int largestDivisibleSubsetSize(int[] input) {
        int[] a = input.clone();
        Arrays.sort(a);
        int[] dp = new int[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++)
                if (a[i] % a[j] == 0) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    /** Russian Doll Envelopes: width up, height DOWN on ties, then a plain LIS on the heights. */
    static int maxEnvelopes(int[][] envelopes) {
        int[][] e = envelopes.clone();
        Arrays.sort(e, (x, y) -> x[0] != y[0] ? Integer.compare(x[0], y[0]) : Integer.compare(y[1], x[1]));
        return lengthOfLISFast(Arrays.stream(e).mapToInt(p -> p[1]).toArray());
    }
}
