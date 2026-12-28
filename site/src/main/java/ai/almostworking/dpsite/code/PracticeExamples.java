package ai.almostworking.dpsite.code;

/** Programs to start from on the practice page. */
public enum PracticeExamples {
    HELLO("Hello", """
            public class Main {

                public static void main(String[] args) {
                    System.out.println("Hello!");

                    for (int i = 1; i <= 5; i++) {
                        System.out.println(i + " squared is " + i * i);
                    }
                }
            }
            """),
    STATEMENTS("Only statements, no class", """
            int[] nums = {4, 8, 1, 9, 2, 3};
            Arrays.sort(nums);
            System.out.println(Arrays.toString(nums));

            List<Integer> even = new ArrayList<>();
            for (int x : nums) {
                if (x % 2 == 0) even.add(x);
            }
            System.out.println("even: " + even);
            """),
    MEMO("House Robber with a memo", """
            import java.util.*;

            public class Main {

                static int calls = 0;

                public static void main(String[] args) {
                    int[] money = {2, 7, 9, 3, 1, 5};
                    Integer[] memo = new Integer[money.length];

                    System.out.println("best: " + rob(money, money.length - 1, memo));
                    System.out.println("memo: " + Arrays.toString(memo));
                    System.out.println("calls: " + calls);
                }

                static int rob(int[] money, int i, Integer[] memo) {
                    calls++;
                    if (i < 0) return 0;
                    if (memo[i] != null) return memo[i];
                    int skip = rob(money, i - 1, memo);
                    int take = rob(money, i - 2, memo) + money[i];
                    return memo[i] = Math.max(skip, take);
                }
            }
            """),
    TABLE("Print a table row by row", """
            import java.util.*;

            public class Main {

                public static void main(String[] args) {
                    int[][] price = {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}};
                    int[][] dp = new int[3][3];

                    for (int r = 0; r < 3; r++) {
                        for (int c = 0; c < 3; c++) {
                            int before = 0;
                            if (r > 0 && c > 0) before = Math.min(dp[r - 1][c], dp[r][c - 1]);
                            else if (r > 0) before = dp[r - 1][c];
                            else if (c > 0) before = dp[r][c - 1];
                            dp[r][c] = before + price[r][c];
                        }
                        System.out.println("row " + r + ": " + Arrays.toString(dp[r]));
                    }
                }
            }
            """);

    public final String title;
    public final String code;

    PracticeExamples(String title, String code) {
        this.title = title;
        this.code = code;
    }
}
