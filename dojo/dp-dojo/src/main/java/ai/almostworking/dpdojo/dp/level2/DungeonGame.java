package ai.almostworking.dpdojo.dp.level2;

// Leetcode 174 https://leetcode.com/problems/dungeon-game/
public class DungeonGame {
    static void main() {
        int[][] dungeon = {
                {-2, -3, 3},
                {-5, -10, 1},
                {10, 30, -5}
        };
        System.out.println("Minimum HP needed: " + new DungeonGame().calculateMinimumHP(dungeon));
    }
        public int calculateMinimumHP(int[][] dungeon) {
            Integer[][] dp = new Integer[dungeon.length][dungeon[0].length];
            return f(dungeon, 0,0, dp);
        }

        // min health from i,j
        private int f(int[][] dungeon, int i, int j, Integer[][] dp){

            if(i>=dungeon.length || j>=dungeon[0].length) return 1_000_000;
            int current = Math.max(1,1-dungeon[i][j]);
            if(dp[i][j]!=null) return dp[i][j];

            if(i==dungeon.length-1 && j == dungeon[0].length-1) return dp[i][j]=current;


            return dp[i][j] = Math.max(current,
                    Math.min(f(dungeon,i+1,j, dp)-dungeon[i][j],
                            f(dungeon,i,j+1, dp)-dungeon[i][j]));

        }

}
