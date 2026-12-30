package ai.almostworking.dpsite.levels;

/** The first Maximal Square lesson: let a square grow from every cell. MaximalSquareRecipe is the faster one. */
final class MaximalSquareGrowRecipe {
    private static final String[] ROWS = {"10100", "10111", "11111", "10010"};
    /** The biggest square that starts in each cell. */
    private static final int[][] GROWN = {{1, 0, 1, 0, 0}, {1, 0, 2, 2, 1}, {1, 1, 1, 1, 1}, {1, 0, 0, 1, 0}};
    private static final String GRID = grid(ROWS);

    static final Recipe LESSON = new Recipe("maximal-square-grow", "Maximal Square", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    char[][] matrix = {
                            {'1', '0', '1', '0', '0'},
                            {'1', '0', '1', '1', '1'},
                            {'1', '1', '1', '1', '1'},
                            {'1', '0', '0', '1', '0'}
                    };
                    System.out.println("Maximal Square: " + new Solution().maximalSquare(matrix));
                }

                public int maximalSquare(char[][] matrix) {
            todo3|        // TODO step 3: create the memo, and give it to f
            todo3|        int maxSize = f(matrix, 0, 0);
            done3|        int[][] dp = new int[matrix.length][matrix[0].length];
            done3|        for (int[] arr : dp) Arrays.fill(arr, -1);
            done3|        int maxSize = f(matrix, 0, 0, dp);
                    return maxSize * maxSize;   // the area
                }

                // The side of the biggest square that starts at row i, column j, or anywhere below or right of it
            todo3|    public int f(char[][] matrix, int i, int j) {
            done3|    public int f(char[][] matrix, int i, int j, int[][] dp) {
            todo2|        // TODO step 2: when do we stop?
            done2|        if (i >= matrix.length || j >= matrix[0].length) return 0;
            done3|        if (dp[i][j] != -1) return dp[i][j];
            todo1|        // TODO step 1: your formula
            todo1|        return -1;   // for now
            done1|        int size = findMaxSize(matrix, i, j, 1);
            done1 todo3|        int down = f(matrix, i + 1, j);
            done1 todo3|        int right = f(matrix, i, j + 1);
            done1 todo3|        // TODO step 3: remember the answer
            done1 todo3|        return Math.max(size, Math.max(down, right));
            done3|        int down = f(matrix, i + 1, j, dp);
            done3|        int right = f(matrix, i, j + 1, dp);
            done3|        return dp[i][j] = Math.max(size, Math.max(down, right));
                }

                // The top left corner is row i, column j. Side size - 1 fits. Does size fit too?
                public int findMaxSize(char[][] matrix, int i, int j, int size) {
            todo0|        // TODO step 0: let the square grow
            todo0|        return -1;   // for now
            done0|        if (i + size > matrix.length || j + size > matrix[0].length) return size - 1;
            done0|        for (int a = i; a < i + size; a++) {
            done0|            if (matrix[a][j + size - 1] == '0') return size - 1;
            done0|        }
            done0|        for (int b = j; b < j + size; b++) {
            done0|            if (matrix[i + size - 1][b] == '0') return size - 1;
            done0|        }
            done0|        return findMaxSize(matrix, i, j, size + 1);
                }
            }
            """)
            .formula(new FormulaMaker(4, 5)
                    .board((row, column) -> ROWS[row].substring(column, column + 1))
                    .at(1, 3, "i, j", "f(i, j)", "You stand on row `i`, column `j`. `f(i, j)` is the side of the biggest square that starts at your cell, or anywhere below or right of it. You can measure your own square: `findMaxSize(i, j)`. Who knows about all the other places? Click two cells.")
                    .first(2)
                    .possibility(2, 3, "↓", 1, "f(i + 1, j)", "Down: this cell knows every square that starts in a lower row.")
                    .possibility(1, 4, "→", 1, "f(i, j + 1)", "Right: this cell knows every square that starts in a later column.")
                    .allFound("Every square starts at your own cell, or one of these two knows it.")
                    .otherwise((row, column) -> row == 1 && column == 3 ? "You stand here now, and you measure this square yourself. Who knows about the other places?"
                            : row < 1 || column < 3 ? "We only look down and right. Somebody else asks about this cell."
                            : row == 2 && column == 4 ? "The cell below you looks right too, so it already asks this one."
                            : "That is too far away. The cell below you already looks there.")
                    .suppose("You measure your own square: side 2. They answer: 1 from below, 1 from the right. What do you say?")
                    .wrongJoin("the larger of the two answers", "That gives 1. But then you forget the square of side 2 that starts at your own cell.")
                    .wrongJoin("add all three", "That gives 4. But these are three different squares. Two small squares don’t make a big one.")
                    .join("the largest of all three", "max(findMaxSize(i, j), #, #)", "That gives 2. The biggest square starts at your cell, or below, or to the right. You don’t care which.")
                    .wrongJoin("the smallest of all three", "That gives 1. But you look for the biggest square, and yours has side 2.")
                    .asks("Your formula always asks two more cells. Who can answer without asking anybody? How big is a square that starts outside the grid?")
                    .stop("Outside the grid:", "f(outside)", 0, 0, 1)
                    .fills(MaximalSquareGrowRecipe::fill)
                    .wrongStops((stops, values) -> "Look at the last cell. It is a 0, and behind it there is nothing. But it says " + values[3][4] + ". Where does that square come from?")
                    .done("The start says 2, so the biggest square has side 2 and area 4. You made the whole formula.",
                            "Every number is the side of the biggest square from there on, down and right. A cell with a 0 is not a stop. Why not?"))
            .probe(0, "findMaxSize(" + GRID + ", 1, 2, 1)", 2, "On row 1, column 2", "Side 1 fits and side 2 fits. Side 3 has a 0 in it. So what was the last side that fitted?")
            .probe(0, "findMaxSize(" + GRID + ", 0, 1, 1)", 0, "On a 0", "Not even a square of side 1 fits here. So the last side that fitted is 0.")
            .probe(0, "findMaxSize(" + GRID + ", 2, 4, 1)", 1, "On a 1 in the last column", "A square of side 1 fits here, and a square of side 2 sticks out of the grid.")
            .probe(0, "findMaxSize(" + grid("111", "111", "110") + ", 0, 0, 1)", 2, "On a grid with one 0 in the last corner", "The new corner of the square is a 0, so side 3 doesn’t fit. Do you look at it?")
            .probe(0, "findMaxSize(" + grid("11", "01") + ", 0, 0, 1)", 1, "On a grid with a 0 in the first column", "Look at the whole new edge: the new column and the new row.")
            .trust(1, "f(" + GRID + ", 1, 3)", 2, "Your own square has side 2. What did you do with it, and with the two answers?",
                    "f(" + GRID + ", 2, 3)", 1, "f(" + GRID + ", 1, 4)", 1)
            .trust(1, "f(" + grid("00", "10") + ", 0, 0)", 1, "You stand on a 0, but the cell below knows a square. Did you ask it?",
                    "f(" + grid("00", "10") + ", 1, 0)", 1, "f(" + grid("00", "10") + ", 0, 1)", 0)
            .trust(1, "f(" + grid("01", "00") + ", 0, 0)", 1, "You stand on a 0, but the cell to the right knows a square. Did you ask it?",
                    "f(" + grid("01", "00") + ", 1, 0)", 0, "f(" + grid("01", "00") + ", 0, 1)", 1)
            .probe(2, "f(" + GRID + ", 4, 0)", 0, "Below the grid", "No square starts outside the grid. The last row is `matrix.length - 1`.")
            .probe(2, "f(" + GRID + ", 1, 5)", 0, "Right of the grid", "No square starts outside the grid. The last column is `matrix[0].length - 1`.")
            .probe(2, "f(" + GRID + ", 2, 4)", 1, "On a 1 in the last column", "This cell is in the grid, and it is a 1. So it is at least a square of side 1.")
            .solves("maximalSquare(" + GRID + ")", 4)
            .solves("maximalSquare(" + grid("01") + ")", 1)
            .solves("maximalSquare(" + grid("11", "11") + ")", 4)
            .solves("maximalSquare(" + grid("10", "00") + ")", 1)
            .solves("maximalSquare(" + grid("0") + ")", 0)
            .solves("maximalSquare(" + grid("0000", "0111", "0111", "0111") + ")", 9)
            .otherwise("Measure your own square, ask below and to the right, and keep the largest side. The area is the side times itself.")
            .before(1, "You can measure the square of every cell.")
            .before(2, "`f` compares the right three squares and keeps the largest. But it never stops asking.")
            .before(3, "You find the biggest square.")
            .elsewhere("Now submit it on LeetCode. It passes nearly all tests, and then comes a huge grid. The next lesson is about that one.")
            .memo("new int[4][5]", "f(" + GRID + ", 0, 0)")
            .large("maximalSquare(java.util.Collections.nCopies(40, \"1\".repeat(40)).stream().map(String::toCharArray).toArray(char[][]::new))", 1600, "a grid of 40 by 40 full of 1s", "")
            .mistake(0, "i + size > matrix.length || j + size > matrix[0].length", "i + size >= matrix.length || j + size >= matrix[0].length", "i\\+size>=matrix\\.length|j\\+size>=matrix\\[0\\]",
                    "The last row of the square is `i + size - 1`. So when `i + size` is equal to the length, the square touches the edge of the grid. Does it still fit?")
            .mistake(0, "j + size > matrix[0].length", "j + size > matrix.length", "j\\+size>=?matrix\\.length", "`matrix.length` is the number of rows. `j` is a column, and `matrix[0].length` is the number of columns.")
            .mistake(0, "== '0') return size - 1;", "== '0') return size;", "=='0'\\)\\{?returnsize;", "You found a 0, so this side does not fit. Which side was the last one that fitted?")
            .mistake(1, "int size = findMaxSize(matrix, i, j, 1);", "if (matrix[i][j] == '0') return 0;\n        int size = findMaxSize(matrix, i, j, 1);", "matrix\\[i\\]\\[j\\]=='0'\\)\\{?return0",
                    "No square starts on a 0. But `f` also speaks for all the cells below and to the right, and there may be a big one. So a 0 is not a stop here.")
            .mistake(1, "Math.max(size, Math.max(down, right))", "Math.min(size, Math.min(down, right))", "Math\\.min", "You keep the smallest square. But we look for the biggest one.")
            .mistake(1, "Math.max(size, Math.max(down, right))", "Math.max(down, right)", "^(?!.*Math\\.max\\([^;]*[sS]ize)", "You ask the two neighbours, but you forget the square that starts at your own cell.")
            .mistake(2, "j >= matrix[0].length", "j >= matrix.length", "j>=matrix\\.length", "`matrix.length` is the number of rows. `j` is a column, and `matrix[0].length` is the number of columns. In a grid that isn’t square, you miss some of them.");

    /** The student's formula for every cell, with their answer outside the grid. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[4][5];
        for (int i = 3; i >= 0; i--) {
            for (int j = 4; j >= 0; j--) {
                f[i][j] = Math.max(GROWN[i][j], Math.max(i < 3 ? f[i + 1][j] : stops[0], j < 4 ? f[i][j + 1] : stops[0]));
            }
        }
        return f;
    }

    /** The Java code of a grid: "10", "11" becomes new char[][] {{'1', '0'}, {'1', '1'}}. */
    private static String grid(String... rows) {
        StringBuilder s = new StringBuilder("new char[][] {");
        for (int i = 0; i < rows.length; i++) {
            s.append(i == 0 ? "{" : ", {");
            for (int j = 0; j < rows[i].length(); j++) s.append(j == 0 ? "'" : ", '").append(rows[i].charAt(j)).append("'");
            s.append("}");
        }
        return s.append("}").toString();
    }

    private MaximalSquareGrowRecipe() { }
}
