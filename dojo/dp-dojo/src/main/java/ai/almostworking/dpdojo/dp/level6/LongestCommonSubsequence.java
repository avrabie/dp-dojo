package ai.almostworking.dpdojo.dp.level6;

import java.util.Arrays;

public class LongestCommonSubsequence {
    public static void main(String[] args) {
        LongestCommonSubsequence lcs = new LongestCommonSubsequence();
        System.out.println(lcs.longestCommonSubsequence("longest", "stone")); // Expected: 3
    }

    public int longestCommonSubsequence(String text1, String text2) {
        int[][] memo = new int[text1.length()+1][text2.length()+1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
            }

        int f = f(text1, text2, 0, 0, memo);
        System.out.println("Memoization Table:");
        for (int i = 0; i < memo.length; i++) {
            for (int j = 0; j < memo[i].length; j++) {
                System.out.print(memo[i][j] + " ");
            }
            System.out.println();
        }
        return f;
        }

        public int f(String text1, String text2, int i, int j, int[][] memo){
            if(i==text1.length() || j ==text2.length()) return 0;
            if(memo[i][j]!=-1) return memo[i][j];
            if(text1.charAt(i)==text2.charAt(j)) return 1+f(text1, text2, i+1, j+1, memo);

            int skip1 = f(text1, text2, i+1, j, memo);
            int skip2 = f(text1, text2, i, j+1, memo);
            return memo[i][j] = Math.max(skip1, skip2);
        }

}
