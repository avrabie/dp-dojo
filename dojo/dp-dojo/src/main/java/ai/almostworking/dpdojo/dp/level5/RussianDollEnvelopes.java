package ai.almostworking.dpdojo.dp.level5;

import java.util.Arrays;
import java.util.Comparator;
// problem 354 https://leetcode.com/problems/russian-doll-envelopes/
public class RussianDollEnvelopes {

    public static void main(String[] args) {
        int[][] envelopes = {
                {5, 4},
                {6, 4},
                {6, 7},
                {2, 3}
        };
        System.out.println("Max number of envelopes that can be Russian dolled: " + new RussianDollEnvelopes().maxEnvelopes(envelopes));
    }

    public int maxEnvelopes(int[][] envelopes) {
        Arrays.sort(envelopes,
                Comparator.comparingInt((int[] a) -> a[0])
                        .thenComparing(a -> a[1]));
        int[] dp = new int[envelopes.length];
        Arrays.fill(dp, -1);
        for (int i = 0; i < envelopes.length; i++) f(envelopes, i, dp);
        int max = 0;
        for (int i = 0; i < dp.length; i++) if (max < dp[i]) max = dp[i];
        return max;

    }

    private int f(int[][] envelopes, int i, int[] dp) {
        if (i >= envelopes.length) return 0;
        if (dp[i] != -1) return dp[i];
        int best = 1;

        for (int j = 0; j < i; j++) {
            if (isSmaller(envelopes[j], envelopes[i])) {
                best = Math.max(best, dp[j] + 1);
            }
        }
        return dp[i] = best;

    }

    private boolean isSmaller(int[] a, int[] b) {
        return (a[0] < b[0]) && (a[1] < b[1]);
    }

}
