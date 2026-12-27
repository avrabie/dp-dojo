package ai.almostworking.dpsite.home;

import java.util.Random;

/**
 * The mountain on the start page is a level 2 table. Every block has some gold, and best is the most gold you can
 * collect on the way to it, coming from the left or from below. The height of a block is its answer.
 */
public final class Mountain {
    public final int size;
    public final int[][] gold;
    public final int[][] best;

    public Mountain(int size, long seed) {
        this.size = size;
        gold = new int[size][size];
        best = new int[size][size];
        Random random = new Random(seed);
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                gold[r][c] = 1 + random.nextInt(9);
                int left = c > 0 ? best[r][c - 1] : 0;
                int below = r > 0 ? best[r - 1][c] : 0;
                best[r][c] = Math.max(left, below) + gold[r][c];
            }
        }
    }

    /** The best way up to a block, from the start. Every entry is a row and a column. */
    public int[][] route(int r, int c) {
        int[][] route = new int[r + c + 1][];
        for (int k = r + c; k >= 0; k--) {
            route[k] = new int[] {r, c};
            if (c == 0 || r > 0 && best[r - 1][c] > best[r][c - 1]) r--;
            else c--;
        }
        return route;
    }

    public String explain(int r, int c) {
        if (r == 0 && c == 0) return "The first block: " + gold[0][0] + " gold.";
        String own = " Add its own " + gold[r][c] + ": " + best[r][c] + ".";
        if (r == 0) return "Only the left neighbour leads here, with " + best[0][c - 1] + "." + own;
        if (c == 0) return "Only the right neighbour leads here, with " + best[r - 1][0] + "." + own;
        int a = best[r][c - 1];
        int b = best[r - 1][c];
        return "Its two neighbours below already know their best: " + a + " and " + b + ". Take " + Math.max(a, b) + "." + own;
    }
}
