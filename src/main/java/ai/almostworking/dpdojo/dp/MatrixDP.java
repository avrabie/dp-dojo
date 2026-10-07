package ai.almostworking.dpdojo.dp;

public class MatrixDP {
    static int[][] c = {
            {1, 3, 1, 2, 9},
            {2, 1, 8, 1, 3},
            {4, 2, 1, 5, 7},
            {6, 1, 2, 2, 4},
            {3, 7, 1, 6, 1}
    };
    static Integer[][] memo;

    static void main() {
        memo = new Integer[c.length][c[0].length];
        Position start = new Position(0, 2);
        System.out.println("Calculating min cost path: "+c[start.row][start.col]);
        System.out.println("Start: " + start.row + " " + start.col);
        Position end = new Position(c.length - 1, c[0].length - 2);
        System.out.println("End: " + end.row + " " + end.col);
        System.out.println("Cost: " + c[end.row][end.col]);
        System.out.println("Min Cost Path: " + minCostPath(start, end));

    }

    private static int minCostPath( Position start, Position end) {
        if (start.row == end.row && start.col == end.col) return c[start.row][start.col];
        if (start.row < 0 || start.row >= c.length || start.col < 0 || start.col >= c[0].length) return Integer.MAX_VALUE;

        if (memo[start.row][start.col] != null) return memo[start.row][start.col];

        int left = minCostPath( new Position(start.row+1, start.col - 1), end);
        int right = minCostPath( new Position(start.row+1, start.col + 1), end);
        int down = minCostPath( new Position(start.row + 1, start.col), end);

        int minChildCost = Math.min(Math.min(left, right), down);
        int result = (minChildCost == Integer.MAX_VALUE) ? Integer.MAX_VALUE : c[start.row][start.col] + minChildCost;

        memo[start.row][start.col] = result;
        return result;
    }

    record Position(int row,
                    int col) {

    }

}
