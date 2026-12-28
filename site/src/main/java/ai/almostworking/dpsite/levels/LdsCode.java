package ai.almostworking.dpsite.levels;

/** The program that students complete on the page, and what it looks like after each step. */
public final class LdsCode {
    public static final String CLASS_NAME = "LargestDivisibleSubset";
    public static final int STEPS = 5;

    /** Inputs that the student's method is tried on. Each one catches a mistake that the others don't show. */
    static final int[][] CASES = {{4, 8, 1, 9, 2, 3}, {1, 2, 4, 5, 20}, {81, 2, 3, 4, 8, 9, 12, 27}, {7, 5}};

    private static final String PROGRAM = """
            import java.util.*;

            public class LargestDivisibleSubset {

                public static void main(String[] args) {
                    int[] nums = {4, 8, 1, 9, 2, 3};
                    System.out.println("answer: " + largestDivisibleSubset(nums));
                }

                static List<Integer> largestDivisibleSubset(int[] nums) {
            #0
                    int[] len = new int[nums.length];
                    int[] parent = new int[nums.length];
                    for (int i = 0; i < nums.length; i++)
                        f(nums, i, len, parent);

                    show("nums", nums);
                    show("len", len);
                    show("parent", parent);

                    int index = indexOfBest(len);
                    return walkBack(nums, parent, index);
                }

                // Works out len[i] and parent[i], using the numbers before i
                static void f(int[] nums, int i, int[] len, int[] parent) {
            #1
                }

                // Returns the index of the largest value in len
                static int indexOfBest(int[] len) {
            #3
                }

                // Collects the chain that ends at index
                static List<Integer> walkBack(int[] nums, int[] parent, int index) {
            #4
                }

                static void show(String name, int[] row) {
                    System.out.println(name + ": " + Arrays.toString(row));
                }
            }
            """;

    private static final String F = """
                    int maxLen = 1;
            #a        for (int j = 0; j < i; j++) {
                        if (nums[i] % nums[j] == 0) {
                            if (len[j] + 1 > maxLen) {
                                maxLen = len[j] + 1;
            #b                }
                        }
                    }
                    len[i] = maxLen;""";

    private static final String BEST = """
                    int maxLen = 0;
                    int maxIndex = 0;
                    for (int i = 0; i < len.length; i++) {
                        if (len[i] > maxLen) {
                            maxLen = len[i];
                            maxIndex = i;
                        }
                    }
                    return maxIndex;""";

    private static final String WALK = """
                    if (index == -1) return new ArrayList<>();
                    List<Integer> result = walkBack(nums, parent, parent[index]);
                    result.add(nums[index]);
                    return result;""";

    private LdsCode() { }

    /** The program with the first steps solved: 0 is the starter, 5 is the finished program. */
    public static String solvedUpTo(int steps) {
        String f = steps < 2
                ? "        // TODO step 1: fill len[i]\n        // TODO step 2: fill parent[i]"
                : F.replace("#a", steps < 3 ? "        // TODO step 2: fill parent[i]\n" : "        parent[i] = -1;\n")
                   .replace("#b", steps < 3 ? "" : "                    parent[i] = j;\n");
        return PROGRAM
                .replace("#0", steps < 1 ? "        // TODO step 0: sort nums\n" : "        Arrays.sort(nums);\n")
                .replace("#1", f)
                .replace("#3", steps < 4 ? "        return 0;   // TODO step 3" : inside(BEST))
                .replace("#4", steps < 5 ? "        return new ArrayList<>();   // TODO step 4" : inside(WALK));
    }

    private static String inside(String body) {
        return "        " + body.replace("\n", "\n        ");
    }

    /** A second class that calls the student's methods and prints marks between the results. */
    public static String runner(String source) {
        String flat = source.replaceAll("\\s+", "");
        StringBuilder cases = new StringBuilder();
        StringBuilder lens = new StringBuilder();
        for (int[] c : CASES) {
            cases.append(cases.length() == 0 ? "" : ", ").append(literal(c));
            lens.append(lens.length() == 0 ? "" : ", ").append(literal(new LargestDivisibleSubset(c).len()));
        }
        String best = flat.matches(".*indexOfBest\\(int\\[\\]\\w+\\)\\{.*")
                ? "            System.out.println(\"@best \" + " + CLASS_NAME + ".indexOfBest(lens[k]));\n" : "";
        String main = flat.contains("voidmain()") ? "main()" : flat.contains("voidmain(") ? "main(args)" : null;
        return "public class Run {\n"
                + "    public static void main(String[] args) {\n"
                + "        int[][] cases = {" + cases + "};\n"
                + "        int[][] lens = {" + lens + "};\n"
                + "        for (int k = 0; k < cases.length; k++) {\n"
                + "            System.out.println(\"@case \" + k);\n"
                + "            try {\n"
                + "                System.out.println(\"answer: \" + " + CLASS_NAME + ".largestDivisibleSubset(cases[k]));\n"
                + best
                + "            } catch (RuntimeException e) {\n"
                + "                System.out.println(\"@error \" + e);\n"
                + "            }\n"
                + "        }\n"
                + (main == null ? "" : "        System.out.println(\"@main\");\n"
                + "        try {\n            " + CLASS_NAME + "." + main + ";\n"
                + "        } catch (Exception e) {\n            System.out.println(\"Exception: \" + e);\n        }\n")
                + "    }\n"
                + "}\n";
    }

    private static String literal(int[] a) {
        StringBuilder s = new StringBuilder("{");
        for (int x : a) s.append(s.length() == 1 ? "" : ", ").append(x);
        return s.append("}").toString();
    }
}
