package ai.almostworking.dpsite.levels;

/** The Dungeon Game lesson. */
final class DungeonGameRecipe {
    private static final int[][] ROOMS = {{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}};
    private static final String GRID = "new int[][]{{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}";
    private static final String POTION = "new int[][]{{5, -1}, {-2, 0}}";

    static final Recipe LESSON = new Recipe("dungeon-game", "Dungeon Game", 3, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[][] dungeon = {
                            {-2, -3, 3},
                            {-5, -10, 1},
                            {10, 30, -5}
                    };
                    System.out.println("Minimum HP needed: " + new Solution().calculateMinimumHP(dungeon));
                }

                public int calculateMinimumHP(int[][] dungeon) {
            todo2|        // TODO step 2: create the memo, and give it to f
            todo2|        return f(dungeon, 0, 0);
            done2|        Integer[][] dp = new Integer[dungeon.length][dungeon[0].length];
            done2|        return f(dungeon, 0, 0, dp);
                }

                // The health you need when you enter row i, column j
            todo2|    public int f(int[][] dungeon, int i, int j) {
            done2|    public int f(int[][] dungeon, int i, int j, Integer[][] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i >= dungeon.length || j >= dungeon[0].length) return 1_000_000;
            done1|        if (i == dungeon.length - 1 && j == dungeon[0].length - 1) return Math.max(1, 1 - dungeon[i][j]);
            done2|        if (dp[i][j] != null) return dp[i][j];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo2|        // TODO step 2: remember the answer
            done0 todo2|        return Math.max(1, Math.min(f(dungeon, i + 1, j), f(dungeon, i, j + 1)) - dungeon[i][j]);
            done2|        return dp[i][j] = Math.max(1, Math.min(f(dungeon, i + 1, j, dp), f(dungeon, i, j + 1, dp)) - dungeon[i][j]);
                }
            }
            """)
            .formula(new FormulaMaker(3, 3)
                    .board((row, column) -> "" + ROOMS[row][column])
                    .at(1, 1, "i, j", "f(i, j)", "The knight enters the room in row `i`, column `j`. It takes 10 health, so `dungeon[i][j]` is -10. `f(i, j)` is the smallest health that the knight needs at the door of this room, to reach the princess alive. She is in the last room. Where can the knight go next? Click the rooms.")
                    .possibility(2, 1, "↓", 1, "f(i + 1, j)", "Down: the row becomes `i + 1`, and the column stays `j`.")
                    .possibility(1, 2, "→", 5, "f(i, j + 1)", "Right: the row stays `i`, and the column becomes `j + 1`.")
                    .allFound("Both ways lead to the princess, and there is no third one.")
                    .otherwise((row, column) -> row == 1 && column == 1 ? "The knight stands here now. Where can the knight be after one move?"
                            : row < 1 ? "The knight never goes up. The only moves are down and right."
                            : column < 1 ? "The knight never goes left. The only moves are down and right."
                            : "The princess is two moves away. Think only about the next move. Somebody else solves the rest.")
                    .suppose("Suppose somebody already knows: you need 1 health at the door of the room below, and 5 at the door of the right room. Your own room says -10. How much health do you need at your door?")
                    .wrongJoin("the larger one, minus my room", "That gives 5 - (-10) = 15. It is enough, but the knight chooses the way. Is there one that needs less?")
                    .wrongJoin("the smaller one, plus my room", "That gives 1 + (-10) = -9. But this room takes 10 health. Then you need 10 more at the door, not 10 less.")
                    .wrongJoin("the smaller one, minus my room", "That gives 1 - (-10) = 11, and here it is right. But try the room with the 30. The princess’s room needs 6, and 6 - 30 = -24. Can a knight with -24 health walk in?")
                    .join("the smaller one, minus my room, but at least 1", "max(1, min(#, #) - dungeon[i][j])", "1 - (-10) = 11. You enter with 11, the room takes 10, and 1 is left for the room below. And in a room with a big potion you still need 1, because a knight with 0 health is dead.")
                    .wrongJoin("add them, minus my room", "That gives 1 + 5 - (-10) = 16. But the knight goes only one way, never both.")
                    .asks("Your formula always asks two more rooms. Who can answer without asking anybody? The princess’s room says -5, and you already have a formula for a dungeon with one room. And what must a place outside the dungeon say, so that the knight never chooses it?")
                    .stop("At the princess:", "f(princess)", 6, 1, 5, 6)
                    .stop("Outside the dungeon:", "f(outside)", 1000, 0, 1000)
                    .fills(DungeonGameRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] != 6 ? "The princess’s room says " + stops[0] + ". You enter with " + stops[0] + " health, and the room takes 5. How much is left?"
                            : "The start says " + values[0][0] + ". Look at the room above the princess. It says " + values[1][2] + ", but her room is the only way on, and it needs 6. Who told the knight about a cheaper way?")
                    .done("The start says 7. In this small dungeon, 1000 is enough to keep the knight inside. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Every number is the health that you need at the door of that room. No room needs less than 1."))
            .trust(0, "f(" + GRID + ", 0, 0)", 7, "`f` asks two rooms: the one below and the one to the right. Which answer does the knight choose? And what does the own room change?",
                    "f(" + GRID + ", 1, 0)", 6, "f(" + GRID + ", 0, 1)", 5)
            .trust(0, "f(" + POTION + ", 0, 0)", 1, "This room gives 5 health, more than the knight needs later. But the knight must be alive at the door.",
                    "f(" + POTION + ", 1, 0)", 3, "f(" + POTION + ", 0, 1)", 2)
            .probe(1, "f(" + GRID + ", 2, 2)", 6, "At the princess", "The room takes 5 health, and 1 must be left. How much do you need at the door?")
            .probe(1, "f(new int[][]{{4}}, 0, 0)", 1, "At a princess with a potion", "This last room gives 4 health. But the knight must be alive at the door.")
            .probe(1, "f(" + GRID + ", 1, 2)", 5, "In the last column", "Right of this room is no room. What must `f` say there, so that `min` never takes it? The last column is `dungeon[0].length - 1`.")
            .probe(1, "f(new int[][]{{-2, -3}}, 0, 0)", 6, "In the last row", "Below this room is no room. What must `f` say there, so that `min` never takes it? The last row is `dungeon.length - 1`.")
            .solves("calculateMinimumHP(" + GRID + ")", 7)
            .solves("calculateMinimumHP(new int[][]{{0}})", 1)
            .solves("calculateMinimumHP(new int[][]{{100}})", 1)
            .solves("calculateMinimumHP(new int[][]{{-5}})", 6)
            .solves("calculateMinimumHP(new int[][]{{-3}, {5}})", 4)
            .solves("calculateMinimumHP(new int[][]{{1, -3, 3}, {0, -2, 0}, {-3, -3, -3}})", 3)
            .solves("calculateMinimumHP(new int[][]{java.util.stream.IntStream.generate(() -> -1000).limit(200).toArray()})", 200001)
            .otherwise("Take the smaller answer of the two rooms, and subtract your own room. The knight needs at least 1 health at every door.")
            .before(1, "`f` asks the right two rooms and makes the right number of their answers. But it never stops asking.")
            .before(2, "The knight arrives alive, and brings no more health than needed.")
            .memo("new Integer[3][3]", "f(" + GRID + ", 0, 0)")
            .large("calculateMinimumHP(java.util.stream.Stream.generate(() -> java.util.stream.IntStream.generate(() -> -1).limit(18).toArray()).limit(17).toArray(int[][]::new))", 35, "a dungeon of 17 by 18 where every room takes 1 health", "")
            .mistake(1, "1_000_000", "100_000", "return100_?000;", "100000 looks big enough, but a real answer can be bigger. In a row of 200 rooms that take 1000 health each, the knight needs 200001. Then `min` prefers the place outside. Use a bigger number.")
            .mistake(1, "1_000_000", "0", "\\)\\{?return0;", "With 0, the outside looks like the cheapest way, and `min` takes it. Return a number that is bigger than every real answer.")
            .mistake(1, "return Math.max(1, 1 - dungeon[i][j])", "return 1 - dungeon[i][j]", "return1-dungeon", "When the last room gives health, this is 0 or less. The knight needs at least 1 at the door.")
            .mistake(1, "return Math.max(1, 1 - dungeon[i][j])", "return 1", "\\)\\{?return1;", "1 health must be left after the last room. But that room can take some too. Look at its number.")
            .mistake(0, "Math.max(1, Math.min(f(dungeon, i + 1, j), f(dungeon, i, j + 1)) - dungeon[i][j])", "Math.min(f(dungeon, i + 1, j), f(dungeon, i, j + 1)) - dungeon[i][j]", "returnMath\\.min", "A room with a big potion makes this 0 or less. But a knight with 0 health is dead at the door. What is the smallest health of a living knight?")
            .mistake(0, "Math.min(f(", "Math.max(f(", "Math\\.max\\(f\\(", "You keep the larger answer. But the knight chooses the way, and takes the one that needs less.")
            .mistake(0, " - dungeon[i][j]);", " + dungeon[i][j]);", "\\+dungeon\\[i\\]\\[j\\]", "The sign is the wrong way round. A room that takes 10 says -10, and then you need 10 more at the door.");

    /** The student's formula for every room, with their answers at the princess and outside the dungeon. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[3][3];
        for (int i = 2; i >= 0; i--) {
            for (int j = 2; j >= 0; j--) {
                f[i][j] = i == 2 && j == 2 ? stops[0]
                        : Math.max(1, Math.min(i < 2 ? f[i + 1][j] : stops[1], j < 2 ? f[i][j + 1] : stops[1]) - ROOMS[i][j]);
            }
        }
        return f;
    }

    private DungeonGameRecipe() { }
}
