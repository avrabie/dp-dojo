package ai.almostworking.dpdojo.dp.level8;

public class LongestPalindromicSubsequence {

    static void main() {
        String s = "bbabcbcab";
        System.out.println("Longest Palindromic Subsequence: " + new LongestPalindromicSubsequence().longestPalindromeSubseq(s));
    }
        public int longestPalindromeSubseq(String s) {
            Integer[][] dp = new Integer[s.length()][s.length()];
            //for(int[] arr : dp) Arrays.fill(arr, -1);
            int f = f(s, 0, s.length() - 1, dp);
            System.out.println("DP Matrix:");
            for (Integer[] row : dp) {
                for (Integer val : row) {
                    System.out.print((val != null ? val : "null") + " ");
                }
                System.out.println();
            }
            return f;
        }

        private int f(String s, int i, int j, Integer[][] dp){
            if(i==j) return 1;
            if(i>j) return 0;
            if(dp[i][j]!= null) return dp[i][j];
            if(s.charAt(i)==s.charAt(j)) return dp[i][j]= 2+f(s,i+1,j-1, dp);
            //int left = f(s,i+1,j, dp);
            //int right = f(s,i,j-1, dp);
            return dp[i][j]=Math.max(f(s,i+1,j, dp), f(s,i,j-1, dp));

        }

}
