package ai.almostworking.dpsite.levels;

/** The Number of Longest Increasing Subsequence lesson. The lengths are given: they are the lesson before this one. */
final class NumberOfLongestIncreasingSubsequenceRecipe {
    private static final int[] ARR = {3, 1, 4, 6, 5, 2, 3};
    private static final int[] LENGTH = {3, 3, 2, 1, 1, 2, 1};
    private static final String ROW = "new int[] {3, 1, 4, 6, 5, 2, 3}";
    private static final String LENGTHS = "new int[] {3, 3, 2, 1, 1, 2, 1}";

    static final Recipe LESSON = new Recipe("number-of-longest-increasing-subsequence", "Number of Longest Increasing Subsequence", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    int[] arr = {3, 1, 4, 6, 5, 2, 3};
                    System.out.println("Number of Longest Increasing Subsequences: " + new Solution().findNumberOfLIS(arr));
                }

                public int findNumberOfLIS(int[] arr) {
                    int[] length = lengths(arr);
            todo2|        // TODO step 2: add the answers of every place where a longest chain starts
            todo2|        return f(arr, 0, length);   // for now, only the first place
            done2 todo3|        // TODO step 3: create the memo, and give it to f
            done3|        int[] count = new int[arr.length];
            done2|        int maxLength = 0;
            done2|        for (int len : length) maxLength = Math.max(maxLength, len);
            done2|        int totalCount = 0;
            done2|        for (int i = 0; i < arr.length; i++) {
            done2 todo3|            if (length[i] == maxLength) totalCount += f(arr, i, length);
            done3|            if (length[i] == maxLength) totalCount += f(arr, i, length, count);
            done2|        }
            done2|        return totalCount;
                }

                // How many longest chains start at place i
            todo3|    public int f(int[] arr, int i, int[] length) {
            done3|    public int f(int[] arr, int i, int[] length, int[] count) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (length[i] == 1) return 1;
            done3|        if (count[i] != 0) return count[i];
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0|        int total = 0;
            done0|        for (int j = i + 1; j < arr.length; j++) {
            done0 todo3|            if (arr[j] > arr[i] && length[j] + 1 == length[i]) total += f(arr, j, length);
            done3|            if (arr[j] > arr[i] && length[j] + 1 == length[i]) total += f(arr, j, length, count);
            done0|        }
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return total;
            done3|        return count[i] = total;
                }

                // Given: how long is the longest chain that starts at each place?
                private int[] lengths(int[] a) {
                    int[] best = new int[a.length];
                    for (int p = a.length - 1; p >= 0; p--) {
                        best[p] = 1;
                        for (int q = p + 1; q < a.length; q++) {
                            if (a[q] > a[p] && best[q] + 1 > best[p]) best[p] = best[q] + 1;
                        }
                    }
                    return best;
                }
            }
            """)
            .formula(new FormulaMaker(1, 7)
                    .board((row, column) -> "" + ARR[column])
                    .at(0, 1, "i", "f(i)", "You stand on the 1, at place `i`. The longest chain from here has 3 numbers. `f(i)` is how many chains of that length start here. Which number can come next in such a chain? Click every one.")
                    .first(2)
                    .possibility(0, 2, "4", 2, "f(j)", "The 4 is bigger than 1, and its longest chain has 2 numbers. With your 1 in front, that makes 3.")
                    .possibility(0, 5, "2", 1, "f(k)", "The 2 is bigger than 1, and its longest chain has 2 numbers. With your 1 in front, that makes 3.")
                    .allFound("Every longest chain from the 1 goes on with this 4 or with this 2.")
                    .otherwise((row, column) -> column == 1 ? "You stand here now. Which number comes after it?"
                            : column == 0 ? "This 3 stands before you. A chain only goes to the right."
                            : "It is bigger than 1, but its longest chain has only 1 number. With your 1 in front, that makes 2. You need 3.")
                    .suppose("Suppose somebody already counted: 2 longest chains start at the 4, and 1 starts at the 2. How many start at your 1?")
                    .wrongJoin("the larger one", "That gives 2. But then you forget the chain that goes on with the 2. It is just as long.")
                    .wrongJoin("count the places I can go to", "That gives 2, one for the 4 and one for the 2. But after the 4 the chain can go on in two ways. Look at its answer.")
                    .join("add them", "#  +  #", "2 + 1 = 3. Every longest chain from here goes on with exactly one of these numbers. So you count each chain once.")
                    .wrongJoin("add them, plus 1 for my number", "That gives 4. But your number is not a new chain. It only makes each of these chains one number longer.")
                    .asks("Your formula always asks later places. Who can answer without asking anybody? Take a place whose longest chain has only 1 number. How many chains of that length start there?")
                    .stop("Length 1:", "f(a place with length 1)", 1, 0, 1)
                    .fills(NumberOfLongestIncreasingSubsequenceRecipe::fill)
                    .wrongStops((stops, values) -> "Every place says 0. Look at the 6. It has nobody behind it that is bigger, but the 6 alone is a chain too. Who counts it?")
                    .done("You made the whole formula: the possibilities, how they come together, and the stop.",
                            "Every number says how many longest chains start there. The first place says 2, and the next one says 3. So where is the answer for the whole row?"))
            .trust(0, "f(" + ROW + ", 1, " + LENGTHS + ")", 3, "`f` asks every later number that is bigger and has the right length. What did you do with their answers in your formula?",
                    "f(" + ROW + ", 2, " + LENGTHS + ")", 2, "f(" + ROW + ", 5, " + LENGTHS + ")", 1)
            .trust(0, "f(" + ROW + ", 0, " + LENGTHS + ")", 2, "You stand on the first 3 now. Which later numbers are bigger than 3, and have a chain of exactly the right length?",
                    "f(" + ROW + ", 2, " + LENGTHS + ")", 2)
            .probe(1, "f(" + ROW + ", 6, " + LENGTHS + ")", 1, "On the last number", "Nothing comes after it. But the number alone is a chain. How many is that?")
            .probe(1, "f(" + ROW + ", 3, " + LENGTHS + ")", 1, "On the 6", "Numbers come after the 6, but none of them is bigger. The 6 alone is its longest chain. What does `length[i]` say here?")
            .probe(1, "f(" + ROW + ", 2, " + LENGTHS + ")", 2, "On the 4", "The longest chains from the 4 are 4 6 and 4 5. Don’t stop too early here.")
            .solves("findNumberOfLIS(" + ROW + ")", 5)
            .solves("findNumberOfLIS(new int[] {1, 3, 5, 4, 7})", 2)
            .solves("findNumberOfLIS(new int[] {2, 2, 2, 2, 2})", 5)
            .solves("findNumberOfLIS(new int[] {9, 1, 2})", 1)
            .solves("findNumberOfLIS(new int[] {7})", 1)
            .otherwise("`f` counts only the chains that start at one place. Find the biggest length first. Then add the answers of all places that have this length.")
            .before(1, "`f` asks the right places and adds their answers. But nobody ever says 1.")
            .before(2, "`f` is right for every place. But the program asks only the first one.")
            .before(3, "You count every longest chain.")
            .memo("new int[7]", "f(" + ROW + ", 0, " + LENGTHS + ")")
            .large("findNumberOfLIS(java.util.stream.IntStream.range(0, 60).map(i -> i ^ 1).toArray())", 1073741824, "the 60 numbers 1, 0, 3, 2, 5, 4 and so on", "")
            .mistake(1, "length[i] == 1", "i == arr.length - 1", "if\\(i==arr\\.length-1\\)", "The last place is not the only one that stops. The 6 has numbers behind it, but none of them is bigger. Which row tells you that?")
            .mistake(1, "length[i] == 1) return 1", "length[i] == 1) return 0", "length\\[i\\]==1\\)\\{?return0", "Nobody comes next, but the number alone is a chain. With 0 here, there is nothing to count anywhere.")
            .mistake(0, "arr[j] > arr[i] && length[j] + 1 == length[i]", "arr[j] > arr[i]", "^(?!.*length\\[j\\])", "You ask every bigger number. But some of them start only a short chain. Compare `length[j]` with `length[i]` too.")
            .mistake(0, "arr[j] > arr[i] && length[j] + 1 == length[i]", "length[j] + 1 == length[i]", "^(?!.*arr\\[[ij]\\][<>]=?arr\\[[ij]\\])", "The length is right, but is the number bigger? From the first 3, the chain can’t go on with the 2.")
            .mistake(0, "total += f(arr, j, length)", "total = Math.max(total, f(arr, j, length))", "Math\\.(max|min)\\(\\w+,f\\(arr,j", "You keep only one of the answers. But we don’t look for the best place to go on. We count all the chains.")
            .mistake(0, "total += f(arr, j, length)", "total++", "total\\+\\+|total\\+=1;", "You count the places where the chain can go on. But from one place it can go on in more than one way. Ask `f` how many.")
            .mistake(2, "if (length[i] == maxLength) totalCount += f(arr, i, length);", "totalCount += f(arr, i, length);", "for\\(inti=0;[^)]*\\)\\{?\\w+\\+=f\\(", "You add the answers of all places. But some places start only a short chain. Which places count?");

    /** The student's formula for every place, with their answer where the longest chain is one number. */
    private static int[][] fill(int[] stops) {
        int[][] f = new int[1][7];
        for (int i = 6; i >= 0; i--) {
            if (LENGTH[i] == 1) f[0][i] = stops[0];
            else for (int j = i + 1; j < 7; j++) if (ARR[j] > ARR[i] && LENGTH[j] + 1 == LENGTH[i]) f[0][i] += f[0][j];
        }
        return f;
    }

    private NumberOfLongestIncreasingSubsequenceRecipe() { }
}
