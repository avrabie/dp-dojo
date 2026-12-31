package ai.almostworking.dpdojo.dp.level1;

import java.util.Arrays;

public class DecodeWays {

    public static void main(String[] args) {
        String s = "226";
        System.out.println("Decode Ways: " + new DecodeWays().numDecodings(s));
    }

    public int numDecodings(String s) {
        int[] dp = new int[s.length() + 1];
        Arrays.fill(dp, -1);
        return f(s, 0, dp);
    }

    private int f(String s, int i, int[] dp) {
        if (i > s.length()) return 0;
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        if (dp[i] != -1) return dp[i];
        if (s.charAt(i) > '2') return dp[i] = f(s, i + 1, dp);
        if (s.charAt(i) == '2' && i + 1 < s.length() && s.charAt(i + 1) > '6') return dp[i] = f(s, i + 1, dp);
        int one = f(s, i + 1, dp);
        int two = f(s, i + 2, dp);
        return dp[i] = one + two;


    }

}
