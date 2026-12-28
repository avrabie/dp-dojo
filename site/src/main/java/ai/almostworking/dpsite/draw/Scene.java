package ai.almostworking.dpsite.draw;

/** Everything needed to draw one moment of an array algorithm. */
public final class Scene {
    /** A value that isn't known. Its cell stays empty. */
    public static final int UNKNOWN = Integer.MIN_VALUE;

    public final int[] nums;
    /** One array per row under nums, for example len and parent. */
    public final int[][] rows;
    /** Columns before this one are finished. */
    public int filled;
    /** Values that column i holds right now, while it is still being worked out. */
    public int[] draft;
    public int i = -1;
    public int j = -1;
    public Verdict verdict = Verdict.ASKING;
    /** The column with the largest len so far. */
    public int best = -1;
    /** A cell to mark as wrong, or -1. Row 0 is the first row under nums. */
    public int wrongRow = -1;
    public int wrongColumn = -1;
    public boolean showArrows = true;
    /** Which columns are finished, for an algorithm that doesn't fill from left to right. Null means: use filled. */
    public boolean[] done;
    /** What an empty cell shows, for example "-1" for a memo that hasn't been filled. */
    public String blank = "";
    /** A column whose answer is read from the memo right now, or -1. */
    public int read = -1;
    /** A column whose answer was just stored, or -1. */
    public int stored = -1;
    /** The calls that are open right now, for example "f(0) → f(2)". Null when there are none to show. */
    public String calls;
    /** The columns that belong to the chain we collected. */
    public final boolean[] chain;

    public Scene(int[] nums, int[]... rows) {
        this.nums = nums.clone();
        this.rows = new int[rows.length][];
        for (int r = 0; r < rows.length; r++) this.rows[r] = rows[r].clone();
        this.chain = new boolean[nums.length];
    }
}
