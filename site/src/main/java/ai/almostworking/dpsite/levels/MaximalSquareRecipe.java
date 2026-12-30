package ai.almostworking.dpsite.levels;

/** The second Maximal Square lesson: ask the neighbours. The first one is MaximalSquareGrowRecipe. */
final class MaximalSquareRecipe {
    private static final String[] ROWS = {"10100", "10111", "11111", "10010"};
    private static final String GRID = grid(ROWS);

    static final Recipe LESSON = new Recipe("maximal-square", "Maximal Square, faster", 4, """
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
            todo2|        // TODO step 2: try every corner, and return the area
            todo2|        return f(matrix, 0, 0);   // for now, only the first corner
            done2 todo3|        // TODO step 3: create the memo, and give it to f
            done3|        int[][] dp = new int[matrix.length][matrix[0].length];
            done3|        for (int[] arr : dp) Arrays.fill(arr, -1);
            done3|        f(matrix, 0, 0, dp);
            done3|        int size = maxSize(dp);
            done3|        return size * size;
            done2 todo3|        int size = 0;
            done2 todo3|        for (int i = 0; i < matrix.length; i++) {
            done2 todo3|            for (int j = 0; j < matrix[0].length; j++) {
            done2 todo3|                size = Math.max(size, f(matrix, i, j));
            done2 todo3|            }
            done2 todo3|        }
            done2 todo3|        return size * size;
                }

            done3|    private int maxSize(int[][] dp) {
            done3|        int max = 0;
            done3|        for (int[] arr : dp) {
            done3|            for (int val : arr) max = Math.max(max, val);
            done3|        }
            done3|        return max;
            done3|    }
            done3|
                // The side of the biggest square whose top left corner is row i, column j
            todo3|    public int f(char[][] matrix, int i, int j) {
            done3|    public int f(char[][] matrix, int i, int j, int[][] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i >= matrix.length || j >= matrix[0].length) return 0;
            done1 todo3|        if (matrix[i][j] == '0') return 0;
            done3|        if (dp[i][j] != -1) return dp[i][j];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo3|        int down = f(matrix, i + 1, j);
            done0 todo3|        int right = f(matrix, i, j + 1);
            done0 todo3|        int diagonal = f(matrix, i + 1, j + 1);
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return 1 + Math.min(down, Math.min(right, diagonal));
            done3|        int down = f(matrix, i + 1, j, dp);
            done3|        int right = f(matrix, i, j + 1, dp);
            done3|        int diagonal = f(matrix, i + 1, j + 1, dp);
            done3|        if (matrix[i][j] == '0') return dp[i][j] = 0;
            done3|        return dp[i][j] = 1 + Math.min(down, Math.min(right, diagonal));
                }
            }
            """)
            .formula(new FormulaMaker(4, 5)
                    .board((row, column) -> ROWS[row].substring(column, column + 1))
                    .at(1, 2, "i, j", "f(i, j)", "You stand on a 1, on row `i`, column `j`. `f(i, j)` is the side of the biggest square whose top left corner is exactly your cell. Every other cell already knows its own biggest square. Which three cells do you ask? Click them.")
                    .first(1)
                    .possibility(2, 2, "↓", 1, "f(i + 1, j)", "Down: the square that starts one row lower.")
                    .possibility(1, 3, "→", 2, "f(i, j + 1)", "Right: the square that starts one column further.")
                    .possibility(2, 3, "↘", 1, "f(i + 1, j + 1)", "Diagonal: the square that starts one row lower and one column further.")
                    .allFound("Together with your own cell, these three squares cover your whole square.")
                    .otherwise((row, column) -> row == 1 && column == 2 ? "You stand here now. Your own cell is a 1, you know that already. Who can tell you about the rest?"
                            : row < 1 || column < 2 ? "Your cell is the top left corner. The square grows only right and down, so this cell is never in it."
                            : "That is too far away. The cells that touch yours already looked there.")
                    .suppose("They answer: 1 from below, 2 from the right, 1 from the diagonal. How big is your square?")
                    .wrongJoin("the largest one, plus 1", "That gives 3. But a square of side 3 goes down to the last row, and there is a 0 below your cell. The cell below warned you: it said only 1.")
                    .wrongJoin("the smallest one", "That gives 1. But you stand on a 1 yourself, and all three have at least side 1. So your square can be one bigger.")
                    .join("the smallest one, plus 1", "1 + min(#, #, #)", "1 + 1 = 2. All three squares must be big enough, so the smallest one decides. Your own cell adds 1 to the side.")
                    .wrongJoin("add them, plus 1", "That gives 5, in a grid with only 4 rows. The three squares lie on top of each other, so you count the same cells again and again.")
                    .asks("Your formula always asks three more cells. Who can answer without asking anybody? How big is the square that starts in each of these places?")
                    .stop("On a 0:", "f(a cell with 0)", 0, 0, 1)
                    .stop("Outside the grid:", "f(outside)", 0, 0, 1)
                    .fills(MaximalSquareRecipe::fill)
                    .wrongStops((stops, values) -> stops[1] == 1 ? "Look at row 1, in the last column. It says " + values[1][4] + ". A square of side " + values[1][4] + " that starts there sticks out of the grid."
                            : "Look at the first row. Its second cell is a 0, but now it says " + values[0][1] + ". That is a square with a 0 in it.")
                    .done("The biggest number is 2, so the biggest square has side 2 and area 4. You made the whole formula.",
                            "Every number is the side of the biggest square that starts there. The answer isn’t in the first cell this time. Where is it?"))
            .trust(0, "f(" + GRID + ", 1, 2)", 2, "All three squares must be big enough. Which one decides? And don’t forget your own cell.",
                    "f(" + GRID + ", 2, 2)", 1, "f(" + GRID + ", 1, 3)", 2, "f(" + GRID + ", 2, 3)", 1)
            .trust(0, "f(" + grid("11", "10") + ", 0, 0)", 1, "Here the diagonal cell is the 0. Did you ask it?",
                    "f(" + grid("11", "10") + ", 1, 0)", 1, "f(" + grid("11", "10") + ", 0, 1)", 1, "f(" + grid("11", "10") + ", 1, 1)", 0)
            .trust(0, "f(" + grid("11", "01") + ", 0, 0)", 1, "Here the cell below is the 0. Did you ask it?",
                    "f(" + grid("11", "01") + ", 1, 0)", 0, "f(" + grid("11", "01") + ", 0, 1)", 1, "f(" + grid("11", "01") + ", 1, 1)", 1)
            .trust(0, "f(" + grid("10", "11") + ", 0, 0)", 1, "Here the cell to the right is the 0. Did you ask it?",
                    "f(" + grid("10", "11") + ", 1, 0)", 1, "f(" + grid("10", "11") + ", 0, 1)", 0, "f(" + grid("10", "11") + ", 1, 1)", 1)
            .probe(1, "f(" + GRID + ", 4, 0)", 0, "Below the grid", "No square starts outside the grid. The last row is `matrix.length - 1`.")
            .probe(1, "f(" + GRID + ", 1, 5)", 0, "Right of the grid", "No square starts outside the grid. The last column is `matrix[0].length - 1`.")
            .probe(1, "f(" + GRID + ", 0, 1)", 0, "On a 0", "No square of 1s starts on a 0. Its side is 0.")
            .probe(1, "f(" + GRID + ", 2, 4)", 1, "On a 1 in the last column", "This cell is in the grid, and it is a 1. So it is at least a square of side 1.")
            .solves("maximalSquare(" + GRID + ")", 4)
            .solves("maximalSquare(" + grid("01") + ")", 1)
            .solves("maximalSquare(" + grid("11", "11") + ")", 4)
            .solves("maximalSquare(" + grid("10", "00") + ")", 1)
            .solves("maximalSquare(" + grid("0") + ")", 0)
            .solves("maximalSquare(" + grid("0000", "0111", "0111", "0111") + ")", 9)
            .otherwise("`f` knows only the squares that start in one cell. The biggest square can start anywhere. So ask every cell, keep the biggest side, and return its area.")
            .before(1, "`f` asks the right three cells, and the smallest one decides. But it never stops asking.")
            .before(2, "`f` is right for every corner. But the program asks only the first one.")
            .before(3, "You find the biggest square.")
            .memo("new int[4][5]", "f(" + GRID + ", 0, 0)")
            .large("maximalSquare(java.util.Collections.nCopies(300, \"1\".repeat(300)).stream().map(String::toCharArray).toArray(char[][]::new))", 90000, "a grid of 300 by 300 full of 1s", "")
            .mistake(1, "if (i >= matrix.length || j >= matrix[0].length) return 0;\n        if (matrix[i][j] == '0') return 0;",
                    "if (matrix[i][j] == '0') return 0;\n        if (i >= matrix.length || j >= matrix[0].length) return 0;",
                    "matrix\\[i\\]\\[j\\]==.*i>=matrix\\.length", "You read a cell outside the grid, and there is nothing to read. First ask if the place is in the grid.")
            .mistake(1, "i >= matrix.length || j >= matrix[0].length", "i > matrix.length || j > matrix[0].length", "i>matrix\\.length|j>matrix\\[0\\]\\.length",
                    "`i` is a place, and places count from 0. With 4 rows the last one is row 3, so row 4 is already outside. Is `>` enough?")
            .mistake(1, "j >= matrix[0].length", "j >= matrix.length", "j>=matrix\\.length", "`matrix.length` is the number of rows. `j` is a column, and `matrix[0].length` is the number of columns. In a grid that isn’t square, you miss some of them.")
            .mistake(1, "matrix[i][j] == '0'", "matrix[i][j] == 0", "matrix\\[i\\]\\[j\\]==0", "The grid holds characters, not numbers. The character `'0'` is not the number 0, so this is never true.")
            .mistake(0, "1 + Math.min(down, Math.min(right, diagonal))", "1 + Math.max(down, Math.max(right, diagonal))", "1\\+Math\\.max|Math\\.max\\(down", "One big square doesn’t help when another one is small. All three must be big enough.")
            .mistake(0, "return 1 + Math.min(", "return Math.min(", "returnMath\\.min", "You forgot your own cell. It is a 1, so it makes the side one bigger.")
            .mistake(0, "int diagonal = f(matrix, i + 1, j + 1);\n        // TODO step 3: remember the answer\n        return 1 + Math.min(down, Math.min(right, diagonal));", "return 1 + Math.min(down, right);",
                    "^(?!.*i\\+1,j\\+1)", "You ask only two cells. The last corner of your square can still be a 0, and neither of them sees it. Who does?")
            .mistake(2, "return size * size;", "return size;", "^(?!.*\\w\\*\\w)(?!.*Math\\.pow).*for\\(", "You return the side of the square. The problem asks for its area.")
            .mistake(3, """
                            int down = f(matrix, i + 1, j, dp);
                            int right = f(matrix, i, j + 1, dp);
                            int diagonal = f(matrix, i + 1, j + 1, dp);
                            if (matrix[i][j] == '0') return dp[i][j] = 0;
                    """, """
                            if (matrix[i][j] == '0') return dp[i][j] = 0;
                            int down = f(matrix, i + 1, j, dp);
                            int right = f(matrix, i, j + 1, dp);
                            int diagonal = f(matrix, i + 1, j + 1, dp);
                    """, "^(?!.*,f\\(matrix,i,j)(?=.*=='0'\\)\\{?return.*\\(matrix,i\\+1)", "A 0 answers at once and asks nobody. So the cells behind it may never be asked, and your memo has holes. Let a 0 ask its neighbours too, before it answers.");

    /** The student's formula for every cell, with their answers on a 0 and outside the grid. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[4][5];
        for (int i = 3; i >= 0; i--) {
            for (int j = 4; j >= 0; j--) {
                int down = i < 3 ? f[i + 1][j] : stops[1];
                int right = j < 4 ? f[i][j + 1] : stops[1];
                int diagonal = i < 3 && j < 4 ? f[i + 1][j + 1] : stops[1];
                f[i][j] = ROWS[i].charAt(j) == '0' ? stops[0] : 1 + Math.min(down, Math.min(right, diagonal));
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

    private MaximalSquareRecipe() { }
}
