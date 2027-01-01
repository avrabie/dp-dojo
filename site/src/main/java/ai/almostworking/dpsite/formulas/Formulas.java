package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.formulas.Formula.Problem;
import ai.almostworking.dpsite.formulas.Model.Place;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The map of formulas. Every formula is its parent with one thing changed. */
public final class Formulas {
    /** Two formulas on different branches that are worth comparing. */
    public record Twin(String a, String b, String text) { }

    public static final String START = "one-step";
    private static final int NEVER = Model.NEVER;
    static final int[] HOUSES = {2, 7, 9, 3, 1};
    static final int[] PRICES = {1, 9, 2, 3, 1};
    static final int[] WEIGHTS = {1, 3, 4};
    static final int[] VALUES = {15, 20, 30};
    static final int BAG = 4;
    static final int[] GAINS = {2, -5, 4, -1, 3};
    private static final List<Formula> ALL = new ArrayList<>();
    public static final List<Twin> TWINS = List.of(
            new Twin("orderings", "coin-combinations", "The same coins and the same sum. Without the i, 1+3 and 3+1 are two ways. With it, they are one."),
            new Twin("unique-paths", "minimum-path-sum", "The same walk through the same grid. One adds the two ways, the other keeps the cheaper one."),
            new Twin("cooldown", "house-robber", "The same trick: i+2 jumps over the day, or the house, that is not allowed."),
            new Twin("house-robber-tree", "house-robber", "The same choice. The children are i+1, and the grandchildren are i+2."),
            new Twin("common-subsequence", "minimum-path-sum", "The same moves through a table. There you get the grid, here two words build it."),
            new Twin("jump", "increasing", "Both try many next places. One looks a limited way ahead, the other to the very end."),
            new Twin("maximum-subarray", "common-run", "Both look for a run without gaps. It can start anywhere, so one function fixes the start and the answer is the best start."),
            new Twin("maximum-subarray", "stocks", "Where you are decides what you may do. With a share you may sell, and inside a run you may only go on or stop."),
            new Twin("palindrome", "cut-in-the-middle", "Both solve a range from i to j. One only works at the two ends, the other anywhere in between."));

    private Formulas() { }

    static {
        build();
    }

    public static List<Formula> all() {
        return ALL;
    }

    /** The formula with this id, or null. */
    public static Formula get(String id) {
        for (Formula f : ALL) if (f.id().equals(id)) return f;
        return null;
    }

    public static List<Formula> children(Formula parent) {
        return ALL.stream().filter(f -> f.parent().equals(parent.id())).toList();
    }

    private static Problem p(int number, String title, String slug, String note) {
        return new Problem("" + number, title, slug, note, "");
    }

    private static Problem lesson(String number, String title, String slug, String note, String page) {
        return new Problem(number, title, slug, note, "problems/" + page + ".html");
    }

    private static Problem classic(String title, String note) {
        return new Problem("", title, "", note, "");
    }

    private static String[] s(String... names) {
        return names;
    }

    private static String[] upTo(int n) {
        String[] names = new String[n + 1];
        for (int k = 0; k <= n; k++) names[k] = "" + k;
        return names;
    }

    private static void add(String id, String parent, int level, String name, String change, String asks, List<String> lines, String stop,
                            String why, String example, Model model, String code, Problem... problems) {
        ALL.add(new Formula(id, parent, level, name, change, asks, lines, stop, why, example, model, code.strip(), List.of(problems)));
    }

    private static void build() {
        oneIndex();
        room();
        modes();
        anyNext();
        twoWords();
        ranges();
        trees();
    }

    private static void oneIndex() {
        int[] a = HOUSES;
        String[] houses = s("0", "1", "2", "3", "4", "end");
        Model.Words[] sum = new Model.Words[6];
        sum[5] = new Model.Words("?", "f(5): no numbers are left, so this is the stop.", "f(5) = 0. Now the answers go back.");
        for (int i = 4, rest = 0; i >= 0; i--) {
            String next = "f(" + (i + 1) + ")";
            sum[i] = new Model.Words(a[i] + " + ?", "f(" + i + ") = " + a[i] + " + " + next + ". It has to wait for " + next + ".",
                    "f(" + i + ") = " + a[i] + " + " + rest + " = " + (a[i] + rest) + (i == 0 ? ". That is the whole sum." : ". It goes back to f(" + (i - 1) + ")."));
            rest += a[i];
        }
        add(START, "", 0, "One step", "",
                "The sum of the numbers from i to the end",
                List.of("f(i) = a[i] + f(i+1)"),
                "f(n) = 0, because no numbers are left",
                "There is no choice yet. Suppose somebody already added up the rest. Then one step is left: add a[i]. Every other formula on this page is this one with something changed.",
                "The numbers 2, 7, 9, 3, 1",
                Model.row(0, houses, (i, m) -> i == 5 ? 0 : a[i] + m.f(i + 1)).notes("2", "7", "9", "3", "1", "").words(sum),
                """
                int f(int[] a, int i) {
                    if (i == a.length) return 0;
                    return a[i] + f(a, i + 1);
                }
                """,
                lesson("", "Sum of an array", "", "The first recursion everybody writes", "sum-of-an-array"),
                classic("Factorial", "Multiply instead of adding, and stop at 1"));

        add("climbing-stairs", START, 1, "Climbing Stairs", "Two ways to go on: count them",
                "The number of ways from step i to the top",
                List.of("f(i) = f(i+1) !+ f(i+2)"),
                "f(n) = 1, because you arrived. Past n it is 0",
                "Nothing is added on the way. Where do the numbers come from, then? From the stop: every arrival is one way. So a formula that counts stops with 1, and a formula that collects stops with 0.",
                "5 steps",
                Model.row(0, s("0", "1", "2", "3", "4", "top", "past"), (i, m) -> i == 5 ? 1 : i == 6 ? 0 : m.f(i + 1) + m.f(i + 2)),
                """
                int f(int n, int i) {
                    if (i == n) return 1;
                    if (i > n) return 0;
                    return f(n, i + 1) + f(n, i + 2);
                }
                """,
                lesson("70", "Climbing Stairs", "climbing-stairs", "Exactly this formula", "climbing-stairs"),
                p(509, "Fibonacci Number", "fibonacci-number", "The same two calls, but from n down to 0"),
                lesson("91", "Decode Ways", "decode-ways", "A step counts only if its digits make a number from 1 to 26", "decode-ways"));

        add("unique-paths", "climbing-stairs", 2, "Unique Paths", "Stand on a grid: two numbers, not one",
                "The number of walks from cell i, j to the goal",
                List.of("f(i,j) = f(i+1,j) !+ f(i,j+1)"),
                "f(goal) = 1. Outside the grid it is 0",
                "Still two ways to go on, and still a plus. Only the place changed: one number can't say where you are on a grid, so f gets two.",
                "A grid of 3 by 4",
                Model.table(0, s("row 0", "row 1", "row 2"), s("0", "1", "2", "3"), (c, m) -> {
                    int i = c / 4;
                    int j = c % 4;
                    if (i == 2 && j == 3) return 1;
                    return (i < 2 ? m.f(c + 4) : 0) + (j < 3 ? m.f(c + 1) : 0);
                }),
                """
                int f(int m, int n, int i, int j) {
                    if (i == m - 1 && j == n - 1) return 1;
                    if (i == m || j == n) return 0;
                    return f(m, n, i + 1, j) + f(m, n, i, j + 1);
                }
                """,
                lesson("62", "Unique Paths", "unique-paths", "Exactly this formula", "unique-paths"),
                lesson("63", "Unique Paths II", "unique-paths-ii", "A blocked cell is one more stop: 0", "unique-paths-ii"));

        int[] coins = {1, 2, 3};
        add("orderings", "climbing-stairs", 4, "Combination Sum IV", "The steps come from a list",
                "The number of ways to pay the amount s, where the order matters",
                List.of("f(s) = !sum~of f(s−c) for~every~coin~c"),
                "f(0) = 1, because everything is paid. Skip a coin that is larger than s",
                "Climbing Stairs has the steps 1 and 2. Here the steps are coins, and s is what is still left to climb. After each coin, all coins are open again.",
                "Pay 4 with the coins 1, 2, 3",
                Model.row(4, upTo(4), (left, m) -> {
                    if (left == 0) return 1;
                    int ways = 0;
                    for (int c : coins) if (c <= left) ways += m.f(left - c);
                    return ways;
                }),
                """
                int f(int[] coins, int s) {
                    if (s == 0) return 1;
                    int ways = 0;
                    for (int c : coins)
                        if (c <= s) ways += f(coins, s - c);
                    return ways;
                }
                """,
                p(377, "Combination Sum IV", "combination-sum-iv", "Exactly this formula"),
                p(139, "Word Break", "word-break", "Words are the steps, and the sum becomes or: is there a way at all?"));

        add("house-robber", START, 1, "House Robber", "A choice: skip it, or take it",
                "The most money from house i to the end of the street",
                List.of("f(i) = !max( f(i+1) , a[i] + f(i+2) )"),
                "f = 0, because no houses are left",
                "We don't know which choice is better, so max tries both. The whole rule of the problem is in one number: after taking house i, the neighbour is not allowed, so i+1 becomes i+2.",
                "The houses 2, 7, 9, 3, 1",
                Model.row(0, houses, (i, m) -> i == 5 ? 0 : Math.max(m.f(i + 1), a[i] + m.f(Math.min(5, i + 2)))).notes("2", "7", "9", "3", "1", ""),
                """
                int f(int[] a, int i) {
                    if (i >= a.length) return 0;
                    int skip = f(a, i + 1);
                    int take = a[i] + f(a, i + 2);
                    return Math.max(skip, take);
                }
                """,
                lesson("198", "House Robber", "house-robber", "Exactly this formula", "house-robber"),
                p(213, "House Robber II", "house-robber-ii", "A circle: solve it without the first house, then without the last"),
                lesson("740", "Delete and Earn", "delete-and-earn", "All equal numbers together are one house", "delete-and-earn"));

        int[] price = PRICES;
        add("cheapest-stairs", START, 1, "Min Cost Climbing Stairs", "Pay here, then go the cheaper way",
                "The lowest price from step i to the top",
                List.of("f(i) = a[i] + !min( f(i+1) , f(i+2) )"),
                "f = 0 at the top, because nothing is left to pay",
                "House Robber can skip a house for free. Here you stand on step i, so you always pay a[i]. That is why a[i] is outside: the choice is only about where to go next.",
                "The steps cost 1, 9, 2, 3, 1",
                Model.row(0, s("0", "1", "2", "3", "4", "top"), (i, m) -> i == 5 ? 0 : price[i] + Math.min(m.f(i + 1), m.f(Math.min(5, i + 2)))).notes("1", "9", "2", "3", "1", ""),
                """
                int f(int[] a, int i) {
                    if (i >= a.length) return 0;
                    int one = f(a, i + 1);
                    int two = f(a, i + 2);
                    return a[i] + Math.min(one, two);
                }
                """,
                p(746, "Min Cost Climbing Stairs", "min-cost-climbing-stairs", "You may start on step 0 or 1, so take the smaller of f(0) and f(1)"));

        int[][] grid = {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}};
        add("minimum-path-sum", "cheapest-stairs", 2, "Minimum Path Sum", "Stand on a grid: two numbers, not one",
                "The lowest price from cell i, j to the goal",
                List.of("f(i,j) = a[i][j] + !min( f(i+1,j) , f(i,j+1) )"),
                "f(goal) = its own price. Outside the grid it is ∞, so min never goes there",
                "One step or two becomes down or right. The rest of the sentence stays the same: pay here, then go the cheaper way.",
                "The small number in each cell is its price",
                Model.table(0, s("row 0", "row 1", "row 2"), s("0", "1", "2"), (c, m) -> {
                    int i = c / 3;
                    int j = c % 3;
                    if (i == 2 && j == 2) return grid[i][j];
                    return grid[i][j] + Math.min(i < 2 ? m.f(c + 3) : NEVER, j < 2 ? m.f(c + 1) : NEVER);
                }).corners("price", grid),
                """
                int f(int[][] a, int i, int j) {
                    if (i == a.length - 1 && j == a[0].length - 1) return a[i][j];
                    if (i == a.length || j == a[0].length) return 1_000_000;
                    return a[i][j] + Math.min(f(a, i + 1, j), f(a, i, j + 1));
                }
                """,
                lesson("64", "Minimum Path Sum", "minimum-path-sum", "Exactly this formula", "minimum-path-sum"),
                p(120, "Triangle", "triangle", "Down, or down and right: f(i+1,j) and f(i+1,j+1)"),
                p(931, "Minimum Falling Path Sum", "minimum-falling-path-sum", "Three ways down, and you may start anywhere in the first row"));

        add("maximal-square", "minimum-path-sum", 2, "Maximal Square", "Ask three neighbours: the smallest decides",
                "The side of the biggest square of 1s whose top left corner is cell i, j. LeetCode wants the area, so take the largest side and multiply: side × side",
                List.of("f(i,j) = 1 + !min( f(i+1,j) , f(i,j+1) , f(i+1,j+1) )"),
                "f = 0 on a 0, because no square of 1s starts there. Outside the grid it is 0 too",
                "Suppose three neighbours know their squares: down, right and diagonal. Before, min chose the cheaper way. Now you don't choose, you need all three. So the smallest one decides, and your own 1 makes the side one longer. The biggest square can start anywhere, so the answer is not f(0,0). Take the largest f, here 3. That is only the side. The area is 3 × 3 = 9.",
                "The small number in each cell is the 0 or 1 of the grid",
                square("1101", "0111", "1111", "0111"),
                """
                // the side is the largest f(a, i, j), over every i and j
                // the answer is side * side
                int f(char[][] a, int i, int j) {
                    if (i == a.length || j == a[0].length) return 0;
                    if (a[i][j] == '0') return 0;
                    int down = f(a, i + 1, j);
                    int right = f(a, i, j + 1);
                    int diagonal = f(a, i + 1, j + 1);
                    return 1 + Math.min(down, Math.min(right, diagonal));
                }
                """,
                lesson("221", "Maximal Square", "maximal-square", "Start here: every cell measures its own square. That is easy to see, but slow", "maximal-square-grow"),
                lesson("221", "Maximal Square, faster", "maximal-square", "This formula: don't measure, ask three neighbours. At the end, return side × side", "maximal-square"),
                p(1277, "Count Square Submatrices with All Ones", "count-square-submatrices-with-all-ones", "The same f, but add up all the answers. A cell that says 3 starts three squares: sides 1, 2 and 3"));

        add("dungeon-game", "minimum-path-sum", 2, "Dungeon Game", "Stay alive: never need less than 1",
                "The smallest health you need at the door of room i, j",
                List.of("f(i,j) = !max( 1 , !min( f(i+1,j) , f(i,j+1) ) −\u00a0a[i][j] )"),
                "At the princess f = max( 1 , 1 − her room ). Outside the dungeon it is ∞, so min never goes there",
                "The price becomes health. Suppose you know what you need at the next door. Then subtract what this room gives. A bad room gives −5, and minus −5 means 5 more. A good room can give more than you need, but the need never falls below 1: a knight with 0 health is dead. That is why max is there.",
                "The small number in each room is the health it gives or takes",
                dungeon(new int[][] {{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}),
                """
                int f(int[][] a, int i, int j) {
                    if (i == a.length - 1 && j == a[0].length - 1)
                        return Math.max(1, 1 - a[i][j]);
                    if (i == a.length || j == a[0].length) return 1_000_000;
                    int next = Math.min(f(a, i + 1, j), f(a, i, j + 1));
                    return Math.max(1, next - a[i][j]);
                }
                """,
                lesson("174", "Dungeon Game", "dungeon-game", "Exactly this formula", "dungeon-game"));

        int[] far = {2, 3, 1, 1, 4};
        add("jump", "cheapest-stairs", 1, "Jump Game II", "The number says how far you may go",
                "The fewest jumps from place i to the last one",
                List.of("f(i) = 1 + !min~of f(j) for~j~from~i+1~to~i+a[i]"),
                "f(last) = 0, because you are there. If a[i] is 0 you are stuck: ∞",
                "Every jump costs the same, so a[i] becomes 1. The numbers now do another job: they decide how many next places there are.",
                "The numbers 2, 3, 1, 1, 4",
                Model.row(0, upTo(4), (i, m) -> {
                    if (i == 4) return 0;
                    int best = NEVER;
                    for (int j = i + 1; j <= Math.min(4, i + far[i]); j++) best = Math.min(best, 1 + m.f(j));
                    return best;
                }).notes("2", "3", "1", "1", "4"),
                """
                int f(int[] a, int i) {
                    if (i == a.length - 1) return 0;
                    int best = 1_000_000;
                    for (int j = i + 1; j <= i + a[i] && j < a.length; j++)
                        best = Math.min(best, 1 + f(a, j));
                    return best;
                }
                """,
                p(45, "Jump Game II", "jump-game-ii", "Exactly this formula"),
                p(55, "Jump Game", "jump-game", "Can you get there at all? min becomes or"));
    }

    private static void room() {
        int[] weight = WEIGHTS;
        int[] value = VALUES;
        String[] items = s("1 kg, 15", "3 kg, 20", "4 kg, 30", "no items");
        add("knapsack", "house-robber", 3, "0/1 Knapsack", "Taking uses up room",
                "The most value from item i on, with this much room in the bag",
                List.of("f(i,room) = !max( f(i+1,room) , value[i] + f(i+1,room−weight[i]) )"),
                "f = 0 when no items or no room are left. Take only what fits",
                "The neighbour is allowed again, so i+2 becomes i+1. But taking still has a price: less room. The room is not in the input. You add it to f because the rest of the problem depends on it.",
                "A bag for 4 kg. The columns are the room left",
                Model.table(4, items, upTo(4), (c, m) -> {
                    int i = c / 5;
                    int room = c % 5;
                    if (i == 3 || room == 0) return 0;
                    int skip = m.f(c + 5);
                    return weight[i] > room ? skip : Math.max(skip, value[i] + m.f(c + 5 - weight[i]));
                }),
                """
                int f(int[] weight, int[] value, int i, int room) {
                    if (i == weight.length || room == 0) return 0;
                    int skip = f(weight, value, i + 1, room);
                    if (weight[i] > room) return skip;
                    int take = value[i]
                             + f(weight, value, i + 1, room - weight[i]);
                    return Math.max(skip, take);
                }
                """,
                lesson("", "0/1 Knapsack (classic)", "", "Exactly this formula", "0-1-knapsack"),
                p(1049, "Last Stone Weight II", "last-stone-weight-ii", "Fill a bag of half the total. Weight and value are the same number"),
                p(474, "Ones and Zeroes", "ones-and-zeroes", "Two kinds of room, so f gets one more number"));

        int[] half = {1, 3, 2, 2};
        add("equal-halves", "knapsack", 3, "Partition Equal Subset Sum", "Only ask: is it possible?",
                "Can the numbers from i on make exactly the sum s?",
                List.of("f(i,s) = f(i+1,s) !or f(i+1,s−a[i])"),
                "s = 0 is yes, because it is done. No numbers left is no",
                "Values disappear, because there is nothing to collect. One yes is enough, so max becomes or. The hard part is to see the bag: two equal halves means one group with exactly half of the total.",
                "Can 1, 3, 2, 2 be split into two halves of 4?",
                Model.table(4, s("1", "3", "2", "2", "none left"), upTo(4), (c, m) -> {
                    int i = c / 5;
                    int left = c % 5;
                    if (left == 0) return 1;
                    if (i == 4) return 0;
                    return m.f(c + 5) == 1 || half[i] <= left && m.f(c + 5 - half[i]) == 1 ? 1 : 0;
                }).yesNo(),
                """
                boolean f(int[] a, int i, int s) {
                    if (s == 0) return true;
                    if (i == a.length || s < 0) return false;
                    return f(a, i + 1, s) || f(a, i + 1, s - a[i]);
                }
                """,
                lesson("416", "Partition Equal Subset Sum", "partition-equal-subset-sum", "This formula: s starts at half of the total. An odd total is no", "partition-equal-subset-sum"),
                classic("Subset Sum", "Exactly this formula, for any s"));

        int[] four = {1, 2, 3, 3};
        add("count-subsets", "equal-halves", 3, "Target Sum", "Count the ways: or becomes +",
                "In how many ways can the numbers from i on make the sum s?",
                List.of("f(i,s) = f(i+1,s) !+ f(i+1,s−a[i])"),
                "When no numbers are left: 1 if s = 0, else 0",
                "One sign turns “is there a way?” into “how many ways?”. Look at the stop too: don't stop early at s = 0, because a number 0 further on gives two ways.",
                "Make 3 from 1, 2, 3, 3",
                Model.table(3, s("1", "2", "3", "3", "none left"), upTo(3), (c, m) -> {
                    int i = c / 4;
                    int left = c % 4;
                    if (i == 4) return left == 0 ? 1 : 0;
                    return m.f(c + 4) + (four[i] <= left ? m.f(c + 4 - four[i]) : 0);
                }),
                """
                int f(int[] a, int i, int s) {
                    if (s < 0) return 0;
                    if (i == a.length) return s == 0 ? 1 : 0;
                    return f(a, i + 1, s) + f(a, i + 1, s - a[i]);
                }
                """,
                lesson("494", "Target Sum", "target-sum", "The numbers with a plus must make (total + target) / 2", "target-sum"),
                classic("Count Subsets With a Given Sum", "Exactly this formula"));

        add("take-again", "knapsack", 4, "Unbounded Knapsack", "Take it again: the item stays",
                "The most value from item i on, when you can take each item many times",
                List.of("f(i,room) = !max( f(i+1,room) , value[i] + f(i,room−weight[i]) )"),
                "f = 0 when no items or no room are left. Take only what fits",
                "Only one thing changed: i+1 became i. After taking the item you still stand in front of it. The same bag and the same items are now worth 60 instead of 35.",
                "A bag for 4 kg. The columns are the room left",
                Model.table(4, items, upTo(4), (c, m) -> {
                    int i = c / 5;
                    int room = c % 5;
                    if (i == 3 || room == 0) return 0;
                    int skip = m.f(c + 5);
                    return weight[i] > room ? skip : Math.max(skip, value[i] + m.f(c - weight[i]));
                }),
                """
                int f(int[] weight, int[] value, int i, int room) {
                    if (i == weight.length || room == 0) return 0;
                    int skip = f(weight, value, i + 1, room);
                    if (weight[i] > room) return skip;
                    int take = value[i] + f(weight, value, i, room - weight[i]);
                    return Math.max(skip, take);
                }
                """,
                classic("Unbounded Knapsack", "Exactly this formula"),
                classic("Rod Cutting", "The length of a piece is its weight"));

        int[] odd = {1, 3, 4};
        add("fewest-coins", "take-again", 4, "Coin Change", "Use as few as possible",
                "The fewest coins, from coin i on, that make the amount s",
                List.of("f(i,s) = !min( f(i+1,s) , 1 + f(i,s−coin[i]) )"),
                "s = 0 needs 0 coins. No coins left is ∞: not possible",
                "Every coin costs 1, and less is better: max becomes min. Then “not possible” can't be 0, or min would choose it. It must be so large that min never takes it.",
                "Pay 6 with the coins 1, 3, 4",
                Model.table(6, s("coin 1", "coin 3", "coin 4", "no coins"), upTo(6), (c, m) -> {
                    int i = c / 7;
                    int left = c % 7;
                    if (left == 0) return 0;
                    if (i == 3) return NEVER;
                    int skip = m.f(c + 7);
                    return odd[i] > left ? skip : Math.min(skip, Math.min(NEVER, 1 + m.f(c - odd[i])));
                }),
                """
                int f(int[] coin, int i, int s) {
                    if (s == 0) return 0;
                    if (i == coin.length || s < 0) return 1_000_000;
                    return Math.min(f(coin, i + 1, s), 1 + f(coin, i, s - coin[i]));
                }
                """,
                lesson("322", "Coin Change", "coin-change", "Return -1 when the answer is “not possible”", "coin-change"),
                p(279, "Perfect Squares", "perfect-squares", "The coins are 1, 4, 9, 16 and so on"));

        add("coin-combinations", "take-again", 4, "Coin Change II", "Count the ways: max becomes +",
                "The number of ways to pay s with the coins from i on, in any order",
                List.of("f(i,s) = f(i+1,s) !+ f(i,s−coin[i])"),
                "s = 0 is 1 way. No coins left is 0",
                "Once you skip a coin, it never comes back. So the coins are always used in the same order, and 1+3 and 3+1 are counted once.",
                "Pay 4 with the coins 1, 2, 3",
                Model.table(4, s("coin 1", "coin 2", "coin 3", "no coins"), upTo(4), (c, m) -> {
                    int i = c / 5;
                    int left = c % 5;
                    if (left == 0) return 1;
                    if (i == 3) return 0;
                    return m.f(c + 5) + (coins(i) <= left ? m.f(c - coins(i)) : 0);
                }),
                """
                int f(int[] coin, int i, int s) {
                    if (s == 0) return 1;
                    if (i == coin.length || s < 0) return 0;
                    return f(coin, i + 1, s) + f(coin, i, s - coin[i]);
                }
                """,
                p(518, "Coin Change II", "coin-change-ii", "Exactly this formula"));
    }

    private static int coins(int i) {
        return i + 1;
    }

    private static void modes() {
        int[] gain = GAINS;
        add("maximum-subarray", "house-robber", 7, "Maximum Subarray", "No gaps: what you take must be neighbours",
                "The best run of neighbours that starts at i or later",
                List.of("f(i) = !max( f(i+1) , solve(i) )",
                        "solve(i) = !max( a[i] , a[i] + solve(i+1) )"),
                "solve(last) = a[last]. f(n) is −∞, because no run is left",
                "The robber may skip a house at any moment. Here you may skip only before the run starts: a skip inside it leaves a gap. One function can't know whether the run has started, so there are two. f looks for the start, and solve stands inside the run, where the only choice is to stop or to go on.",
                "The numbers 2, −5, 4, −1, 3",
                Model.table(0, s("f", "solve"), s("0", "1", "2", "3", "4", "end"), (c, m) -> {
                    int i = c % 6;
                    if (c < 6) return i == 5 ? -NEVER : Math.max(m.f(c + 6), m.f(c + 1));
                    return i == 4 ? gain[i] : Math.max(gain[i], gain[i] + m.f(c + 1));
                }),
                MaxSubarrayRun.TWO_FUNCTIONS,
                lesson("53", "Maximum Subarray", "maximum-subarray", "Exactly this formula", "maximum-subarray"),
                p(918, "Maximum Sum Circular Subarray", "maximum-sum-circular-subarray", "The best run, or everything without the worst run"),
                p(152, "Maximum Product Subarray", "maximum-product-subarray", "Keep the smallest product too: a minus can turn it into the largest"));

        int[] price = {1, 2, 3, 0, 2};
        String[] days = s("0", "1", "2", "3", "4", "end");
        String[] notes = s("1", "2", "3", "0", "2", "");
        String example = "The prices 1, 2, 3, 0, 2";
        add("stocks", "house-robber", 7, "Buy and Sell Stock II", "Taking changes what you may do next",
                "The most profit from day i on. You own a share now, or you are free",
                List.of("f(i,own) = !max( f(i+1,own) , price[i] + f(i+1,free) )",
                        "f(i,free) = !max( f(i+1,free) , −price[i] + f(i+1,own) )"),
                "f = 0, because no days are left",
                "In the knapsack you remember a number. Here one word is enough: own or free. It decides whether you may sell or buy, so each word gets its own line.",
                example,
                Model.table(0, s("free", "own"), days, (c, m) -> {
                    int i = c % 6;
                    if (i == 5) return 0;
                    boolean own = c >= 6;
                    return Math.max(m.f(c + 1), own ? price[i] + m.f(i + 1) : -price[i] + m.f(6 + i + 1));
                }).notes(notes),
                """
                int f(int[] price, int i, boolean own) {
                    if (i == price.length) return 0;
                    int wait = f(price, i + 1, own);
                    int act = own ? price[i] + f(price, i + 1, false)
                                  : -price[i] + f(price, i + 1, true);
                    return Math.max(wait, act);
                }
                """,
                p(122, "Best Time to Buy and Sell Stock II", "best-time-to-buy-and-sell-stock-ii", "Exactly this formula"),
                p(714, "Stock with Transaction Fee", "best-time-to-buy-and-sell-stock-with-transaction-fee", "Subtract the fee when you sell"));

        add("cooldown", "stocks", 7, "Stock with Cooldown", "Rest one day after selling",
                "The most profit from day i on. You own a share now, or you are free",
                List.of("f(i,own) = !max( f(i+1,own) , price[i] + f(i+2,free) )",
                        "f(i,free) = !max( f(i+1,free) , −price[i] + f(i+1,own) )"),
                "f = 0, because no days are left",
                "The rule “no buying on the next day” is one number again: i+1 becomes i+2. The same prices now give 3 instead of 4.",
                example,
                Model.table(0, s("free", "own"), days, (c, m) -> {
                    int i = c % 6;
                    if (i == 5) return 0;
                    boolean own = c >= 6;
                    return Math.max(m.f(c + 1), own ? price[i] + m.f(Math.min(5, i + 2)) : -price[i] + m.f(6 + i + 1));
                }).notes(notes),
                """
                int f(int[] price, int i, boolean own) {
                    if (i >= price.length) return 0;
                    int wait = f(price, i + 1, own);
                    int act = own ? price[i] + f(price, i + 2, false)
                                  : -price[i] + f(price, i + 1, true);
                    return Math.max(wait, act);
                }
                """,
                p(309, "Stock with Cooldown", "best-time-to-buy-and-sell-stock-with-cooldown", "Exactly this formula"));

        add("k-trades", "stocks", 7, "Stock with k Trades", "Only k trades are allowed",
                "The most profit from day i on, with k trades left",
                List.of("f(i,k,own) = !max( f(i+1,k,own) , price[i] + f(i+1,k−1,free) )",
                        "f(i,k,free) = !max( f(i+1,k,free) , −price[i] + f(i+1,k,own) )"),
                "f = 0 when no days are left, or when you are free and k = 0",
                "Room in a bag, and a word: this is the knapsack and the stocks together. Each new rule in a problem adds one thing to remember.",
                example + ", with 1 trade",
                Model.table(0, s("k = 1, free", "k = 1, own", "k = 0, free"), days, (c, m) -> {
                    int i = c % 6;
                    int mode = c / 6;
                    if (i == 5 || mode == 2) return 0;
                    return Math.max(m.f(c + 1), mode == 1 ? price[i] + m.f(12 + i + 1) : -price[i] + m.f(6 + i + 1));
                }).notes(notes),
                """
                int f(int[] price, int i, int k, boolean own) {
                    if (i == price.length || !own && k == 0) return 0;
                    int wait = f(price, i + 1, k, own);
                    int act = own ? price[i] + f(price, i + 1, k - 1, false)
                                  : -price[i] + f(price, i + 1, k, true);
                    return Math.max(wait, act);
                }
                """,
                p(121, "Best Time to Buy and Sell Stock", "best-time-to-buy-and-sell-stock", "k = 1"),
                p(123, "Best Time to Buy and Sell Stock III", "best-time-to-buy-and-sell-stock-iii", "k = 2"),
                p(188, "Best Time to Buy and Sell Stock IV", "best-time-to-buy-and-sell-stock-iv", "k is in the input"));
    }

    static Model square(String... grid) {
        int columns = grid[0].length();
        String[] names = new String[grid.length];
        for (int i = 0; i < names.length; i++) names[i] = "row " + i;
        return Model.table(0, names, upTo(columns - 1), (c, m) -> {
            if (grid[c / columns].charAt(c % columns) == '0') return 0;
            boolean below = c / columns < grid.length - 1;
            boolean beside = c % columns < columns - 1;
            int down = below ? m.f(c + columns) : 0;
            int right = beside ? m.f(c + 1) : 0;
            int diagonal = below && beside ? m.f(c + columns + 1) : 0;
            return 1 + Math.min(down, Math.min(right, diagonal));
        }).anywhere().corners("number", Arrays.stream(grid).map(row -> row.chars().map(c -> c - '0').toArray()).toArray(int[][]::new));
    }

    static Model dungeon(int[][] rooms) {
        int rows = rooms.length;
        int columns = rooms[0].length;
        String[] names = new String[rows];
        for (int i = 0; i < rows; i++) names[i] = "row " + i;
        return Model.table(0, names, upTo(columns - 1), (c, m) -> {
            int i = c / columns;
            int j = c % columns;
            if (i == rows - 1 && j == columns - 1) return Math.max(1, 1 - rooms[i][j]);
            int need = Math.min(i < rows - 1 ? m.f(c + columns) : NEVER, j < columns - 1 ? m.f(c + 1) : NEVER);
            return Math.max(1, need - rooms[i][j]);
        }).corners("health", rooms);
    }

    private static void anyNext() {
        int[] a = {3, 1, 4, 2, 5};
        add("increasing", START, 5, "Longest Increasing Subsequence", "The next one can be anywhere after i",
                "The longest increasing chain that starts with a[i]",
                List.of("f(i) = 1 + !max~of f(j) for~every~j~>~i~with~a[j]~>~a[i]"),
                "If no such j exists, f(i) = 1: the chain is only a[i]",
                "The next number of the chain can be any later one that is larger, so try them all. The chain can also start anywhere, so the answer is the largest f(i), and not f(0).",
                "The numbers 3, 1, 4, 2, 5",
                Model.row(0, upTo(4), (i, m) -> {
                    int best = 0;
                    for (int j = i + 1; j < 5; j++) if (a[j] > a[i]) best = Math.max(best, m.f(j));
                    return 1 + best;
                }).notes("3", "1", "4", "2", "5").anywhere(),
                """
                // the answer is the largest f(a, i), over every i
                int f(int[] a, int i) {
                    int best = 0;
                    for (int j = i + 1; j < a.length; j++)
                        if (a[j] > a[i]) best = Math.max(best, f(a, j));
                    return 1 + best;
                }
                """,
                lesson("300", "Longest Increasing Subsequence", "longest-increasing-subsequence", "Exactly this formula", "longest-increasing-subsequence"),
                lesson("673", "Number of Longest Increasing Subsequence", "number-of-longest-increasing-subsequence", "Find every length first. Then count: + instead of max, and only for a j that is one shorter", "number-of-longest-increasing-subsequence"),
                lesson("368", "Largest Divisible Subset", "largest-divisible-subset", "Sort first. The test becomes a[j] % a[i] == 0", "largest-divisible-subset"),
                lesson("354", "Russian Doll Envelopes", "russian-doll-envelopes", "Sort by width, then look for a chain of heights", "russian-doll-envelopes"));

        int[][] cost = {{4, 2, 8}, {4, 3, 7}, {3, 1, 6}};
        String[] sets = s("none", "A", "B", "AB", "C", "AC", "BC", "ABC");
        List<Place> places = new ArrayList<>();
        double[] y = {1, 0, 1, 0, 2, 1, 2, 1};
        for (int set = 0; set < 8; set++) places.add(new Place(sets[set], 1.6 * Integer.bitCount(set), 1.25 * y[set]));
        add("which-are-used", "increasing", 10, "Assign the Jobs", "Remember everything you used",
                "The lowest price to give out the jobs that are not used yet",
                List.of("f(used) = !min~of cost[i][j] + f(used~+~j) for~every~j~not~in~used"),
                "f(all) = 0, because every job is given out",
                "In a chain the last number tells you what may come next. Here it doesn't: any job that is still free may be next, so f must know the whole set. The worker i is simply the number of used jobs. A set of n things has 2 to the power of n states, so n must stay small.",
                "Three workers. Jobs A, B, C cost them 4 2 8, then 4 3 7, then 3 1 6",
                Model.placed(0, places, (used, m) -> {
                    if (used == 7) return 0;
                    int best = NEVER;
                    for (int j = 0; j < 3; j++)
                        if ((used >> j & 1) == 0) best = Math.min(best, cost[Integer.bitCount(used)][j] + m.f(used | 1 << j));
                    return best;
                }),
                """
                int f(int[][] cost, int used) {
                    int i = Integer.bitCount(used);
                    if (i == cost.length) return 0;
                    int best = Integer.MAX_VALUE;
                    for (int j = 0; j < cost.length; j++) {
                        if ((used >> j & 1) == 1) continue;       // j is used
                        best = Math.min(best, cost[i][j] + f(cost, used | 1 << j));
                    }
                    return best;
                }
                """,
                classic("Assign the Jobs", "Exactly this formula. Also called the assignment problem"),
                p(1879, "Minimum XOR Sum of Two Arrays", "minimum-xor-sum-of-two-arrays", "The cost of a pair is a[i] ^ b[j]"),
                p(526, "Beautiful Arrangement", "beautiful-arrangement", "Count the ways: min becomes +"),
                classic("Travelling Salesman", "Also remember the city where you are now"));
    }

    private static void twoWords() {
        String x = "abcde";
        String y = "bcxd";
        String[] rows = s("a", "b", "c", "d", "e", "end");
        String[] columns = s("b", "c", "x", "d", "end");
        String example = "The words abcde and bcxd";
        add("common-subsequence", START, 6, "Longest Common Subsequence", "Two words, and a finger on each",
                "The longest word you can keep in both, from letter i and letter j on",
                List.of("same~letter: f(i,j) = 1 + f(i+1,j+1)",
                        "different: f(i,j) = !max( f(i+1,j) , f(i,j+1) )"),
                "f = 0, because one word is at its end",
                "Now the input decides which line you use. The same letter: count it and move both fingers. Different letters can't be a pair, so try to skip each one.",
                example,
                Model.table(0, rows, columns, (c, m) -> {
                    int i = c / 5;
                    int j = c % 5;
                    if (i == 5 || j == 4) return 0;
                    return x.charAt(i) == y.charAt(j) ? 1 + m.f(c + 6) : Math.max(m.f(c + 5), m.f(c + 1));
                }),
                """
                int f(String x, String y, int i, int j) {
                    if (i == x.length() || j == y.length()) return 0;
                    if (x.charAt(i) == y.charAt(j)) return 1 + f(x, y, i + 1, j + 1);
                    return Math.max(f(x, y, i + 1, j), f(x, y, i, j + 1));
                }
                """,
                lesson("1143", "Longest Common Subsequence", "longest-common-subsequence", "Exactly this formula", "longest-common-subsequence"),
                p(1035, "Uncrossed Lines", "uncrossed-lines", "The same problem with numbers instead of letters"),
                p(583, "Delete Operation for Two Strings", "delete-operation-for-two-strings", "Everything that you can't keep must be deleted"));

        add("edit-distance", "common-subsequence", 6, "Edit Distance", "Pay for every difference",
                "The fewest changes that turn one word into the other, from i and j on",
                List.of("same~letter: f(i,j) = f(i+1,j+1)",
                        "different: f(i,j) = 1 + !min( f(i+1,j) , f(i,j+1) , f(i+1,j+1) )"),
                "One word is at its end: count the letters left in the other",
                "It is turned around: before, a pair gave 1 and a difference was free. Now a pair is free and a difference costs 1. The three calls are three edits: delete, insert and replace.",
                "Turn horse into ros",
                Model.table(0, s("h", "o", "r", "s", "e", "end"), s("r", "o", "s", "end"), (c, m) -> {
                    int i = c / 4;
                    int j = c % 4;
                    if (i == 5) return 3 - j;
                    if (j == 3) return 5 - i;
                    if ("horse".charAt(i) == "ros".charAt(j)) return m.f(c + 5);
                    return 1 + Math.min(m.f(c + 4), Math.min(m.f(c + 1), m.f(c + 5)));
                }),
                """
                int f(String x, String y, int i, int j) {
                    if (i == x.length()) return y.length() - j;
                    if (j == y.length()) return x.length() - i;
                    if (x.charAt(i) == y.charAt(j)) return f(x, y, i + 1, j + 1);
                    return 1 + Math.min(f(x, y, i + 1, j + 1),
                               Math.min(f(x, y, i + 1, j), f(x, y, i, j + 1)));
                }
                """,
                p(72, "Edit Distance", "edit-distance", "Exactly this formula"));

        add("common-run", "common-subsequence", 6, "Longest Repeated Subarray", "A difference ends the run",
                "The longest common run that starts exactly at i and j",
                List.of("same~letter: f(i,j) = 1 + f(i+1,j+1)",
                        "different: f(i,j) = 0"),
                "f = 0, because one word is at its end",
                "Nothing can be skipped inside a run, so the second line has no choice left. A run can start anywhere, so the answer is the largest cell in the table.",
                example,
                Model.table(5, rows, columns, (c, m) -> {
                    int i = c / 5;
                    int j = c % 5;
                    return i == 5 || j == 4 || x.charAt(i) != y.charAt(j) ? 0 : 1 + m.f(c + 6);
                }).anywhere(),
                """
                // the answer is the largest f(x, y, i, j), over every i and j
                int f(String x, String y, int i, int j) {
                    if (i == x.length() || j == y.length()) return 0;
                    if (x.charAt(i) != y.charAt(j)) return 0;
                    return 1 + f(x, y, i + 1, j + 1);
                }
                """,
                p(718, "Maximum Length of Repeated Subarray", "maximum-length-of-repeated-subarray", "Exactly this formula, with numbers"));

        add("distinct", "common-subsequence", 6, "Distinct Subsequences", "Count the ways to find one in the other",
                "In how many ways can you pick the rest of the short word, from i on?",
                List.of("same~letter: f(i,j) = f(i+1,j+1) !+ f(i+1,j)",
                        "different: f(i,j) = f(i+1,j)"),
                "The short word is done: 1 way. The long word ends first: 0",
                "The same letter doesn't force you to use it. Use it, or wait for a later one, and add both. The finger in the short word moves only when you use a letter.",
                "Find bag in bbag",
                Model.table(0, s("b", "b", "a", "g", "end"), s("b", "a", "g", "done"), (c, m) -> {
                    int i = c / 4;
                    int j = c % 4;
                    if (j == 3) return 1;
                    if (i == 4) return 0;
                    return "bbag".charAt(i) == "bag".charAt(j) ? m.f(c + 5) + m.f(c + 4) : m.f(c + 4);
                }),
                """
                int f(String x, String y, int i, int j) {
                    if (j == y.length()) return 1;
                    if (i == x.length()) return 0;
                    int wait = f(x, y, i + 1, j);
                    if (x.charAt(i) != y.charAt(j)) return wait;
                    return f(x, y, i + 1, j + 1) + wait;
                }
                """,
                p(115, "Distinct Subsequences", "distinct-subsequences", "Exactly this formula"));
    }

    private static void ranges() {
        String word = "bbbab";
        add("palindrome", "common-subsequence", 8, "Longest Palindromic Subsequence", "One word, from both ends",
                "The longest palindrome you can keep between i and j",
                List.of("same~letter: f(i,j) = 2 + f(i+1,j−1)",
                        "different: f(i,j) = !max( f(i+1,j) , f(i,j−1) )"),
                "f(i,i) = 1, because one letter is a palindrome. Nothing left is 0",
                "The second finger starts at the end and walks back, so j+1 becomes j−1. A pair is now two letters of the same word: 2, not 1. The smaller problem is a shorter range.",
                "The word bbbab. Rows are i, columns are j",
                Model.table(4, s("i = 0", "i = 1", "i = 2", "i = 3", "i = 4"), upTo(4), (c, m) -> {
                    int i = c / 5;
                    int j = c % 5;
                    if (i == j) return 1;
                    if (word.charAt(i) != word.charAt(j)) return Math.max(m.f(c + 5), m.f(c - 1));
                    return 2 + (i + 1 > j - 1 ? 0 : m.f(c + 4));
                }).notes("b", "b", "b", "a", "b"),
                """
                int f(String x, int i, int j) {
                    if (i > j) return 0;
                    if (i == j) return 1;
                    if (x.charAt(i) == x.charAt(j)) return 2 + f(x, i + 1, j - 1);
                    return Math.max(f(x, i + 1, j), f(x, i, j - 1));
                }
                """,
                lesson("516", "Longest Palindromic Subsequence", "longest-palindromic-subsequence", "Exactly this formula", "longest-palindromic-subsequence"),
                p(1312, "Minimum Insertion Steps to Make a String Palindrome", "minimum-insertion-steps-to-make-a-string-palindrome", "Every letter that you can't keep needs a partner: n − f"));

        int[] piles = {5, 3, 4, 5};
        add("two-players", "palindrome", 8, "Stone Game", "Take from an end, then the opponent plays",
                "How many points the player whose turn it is wins by, with the piles i to j",
                List.of("f(i,j) = !max( a[i] − f(i+1,j) , a[j] − f(i,j−1) )"),
                "f(i,i) = a[i], because you take the last pile",
                "The rest of the game belongs to the opponent, and they play just as well as you. What is good for them is bad for you, so the plus becomes a minus. One sign, and a puzzle becomes a game.",
                "The piles 5, 3, 4, 5. Rows are i, columns are j",
                Model.table(3, s("i = 0", "i = 1", "i = 2", "i = 3"), upTo(3), (c, m) -> {
                    int i = c / 4;
                    int j = c % 4;
                    return i == j ? piles[i] : Math.max(piles[i] - m.f(c + 4), piles[j] - m.f(c - 1));
                }).notes("5", "3", "4", "5"),
                """
                int f(int[] a, int i, int j) {
                    if (i == j) return a[i];
                    return Math.max(a[i] - f(a, i + 1, j), a[j] - f(a, i, j - 1));
                }
                """,
                p(877, "Stone Game", "stone-game", "The first player wins if f > 0"),
                p(486, "Predict the Winner", "predict-the-winner", "Here a draw is enough: f ≥ 0"));

        int[] b = {1, 3, 1, 5, 8, 1};
        add("cut-in-the-middle", START, 8, "Burst Balloons", "The step is in the middle of a range",
                "The most coins from all balloons strictly between i and j",
                List.of("f(i,j) = !max~of f(i,k) + a[i]·a[k]·a[j] + f(k,j) for~every~k~between"),
                "f(i,j) = 0 when nothing is between i and j",
                "The step doesn't have to be at the start. Choose the balloon k that bursts last. Then the left and the right side are two smaller problems that don't touch each other. So a range has two ends in f, and one step leaves two rests.",
                "The balloons 3, 1, 5, 8, with a 1 added at each end",
                Model.table(5, s("i = 0", "i = 1", "i = 2", "i = 3", "i = 4", "i = 5"), upTo(5), (c, m) -> {
                    int i = c / 6;
                    int j = c % 6;
                    int best = 0;
                    for (int k = i + 1; k < j; k++) best = Math.max(best, m.f(6 * i + k) + b[i] * b[k] * b[j] + m.f(6 * k + j));
                    return best;
                }).notes("1", "3", "1", "5", "8", "1"),
                """
                int f(int[] a, int i, int j) {
                    int best = 0;
                    for (int k = i + 1; k < j; k++) {
                        int burst = a[i] * a[k] * a[j];
                        best = Math.max(best, f(a, i, k) + burst + f(a, k, j));
                    }
                    return best;
                }
                """,
                p(312, "Burst Balloons", "burst-balloons", "Exactly this formula"),
                p(1039, "Minimum Score Triangulation of Polygon", "minimum-score-triangulation-of-polygon", "The same product, but min instead of max"),
                p(1547, "Minimum Cost to Cut a Stick", "minimum-cost-to-cut-a-stick", "min, and a cut costs the length of the range"),
                classic("Matrix Chain Multiplication", "min, and k is the last multiplication"));
    }

    private static final int[] VALUE = {3, 4, 5, 1, 3, 1};
    private static final int[] LEFT = {1, 3, -1, -1, -1, -1};
    private static final int[] RIGHT = {2, 4, 5, -1, -1, -1};

    private static int f(Model.Memo m, int node) {
        return node < 0 ? 0 : m.f(node);
    }

    /** The answers of both children of a node. */
    private static int below(Model.Memo m, int node) {
        return node < 0 ? 0 : f(m, LEFT[node]) + f(m, RIGHT[node]);
    }

    private static Model treeModel(Model.Step step) {
        List<Place> places = List.of(new Place("3", 2.5, 0), new Place("4", 1, 1.35), new Place("5", 4, 1.35),
                new Place("1", 0, 2.7), new Place("3", 2, 2.7), new Place("1", 5, 2.7));
        return Model.placed(0, places, step).tree(-1, 0, 0, 1, 1, 2);
    }

    private static void trees() {
        String example = "A tree with the values 3, 4, 5, 1, 3, 1";
        add("tree", START, 9, "Sum of a Tree", "Two rests instead of one: a tree",
                "The sum of this node and everything below it",
                List.of("f(node) = val + f(left) + f(right)"),
                "f(no node) = 0",
                "A list has one rest, and a tree has two. The next problem is no longer i+1, but the child on the left and the child on the right. Suppose both are solved, and add your own value.",
                example,
                treeModel((v, m) -> VALUE[v] + f(m, LEFT[v]) + f(m, RIGHT[v])),
                """
                int f(TreeNode node) {
                    if (node == null) return 0;
                    return node.val + f(node.left) + f(node.right);
                }
                """,
                classic("Sum of a tree", "Exactly this formula"),
                p(104, "Maximum Depth of Binary Tree", "maximum-depth-of-binary-tree", "1 instead of val, and max instead of the last +"));

        add("house-robber-tree", "tree", 9, "House Robber III", "A choice: skip it, or take it",
                "The most money from this house and everything below it",
                List.of("f(node) = !max( f(left) + f(right) , val + f(grandchildren) )"),
                "f(no node) = 0",
                "The robber again. Skip a house, and its children are next. Take it, and the children are not allowed, so jump to the grandchildren. In a street that was i+2.",
                example,
                treeModel((v, m) -> Math.max(below(m, v), VALUE[v] + below(m, LEFT[v]) + below(m, RIGHT[v]))),
                """
                int f(TreeNode node) {
                    if (node == null) return 0;
                    int skip = f(node.left) + f(node.right);
                    int take = node.val + below(node.left) + below(node.right);
                    return Math.max(skip, take);
                }

                int below(TreeNode child) {
                    return child == null ? 0 : f(child.left) + f(child.right);
                }
                """,
                p(337, "House Robber III", "house-robber-iii", "Exactly this formula"));

        add("one-arm", "tree", 9, "Binary Tree Maximum Path Sum", "Go on in one direction only",
                "The best path that starts at this node and goes down",
                List.of("f(node) = val + !max( 0 , f(left) , f(right) )"),
                "f(no node) = 0",
                "A path can't fork, so the parent gets only the better arm. But the best path may use both arms of one node. So at every node, also work out val + left arm + right arm, and keep the largest. What f returns and what you look for are two different things.",
                example,
                treeModel((v, m) -> VALUE[v] + Math.max(0, Math.max(f(m, LEFT[v]), f(m, RIGHT[v]))))
                        .anywhere((v, m) -> VALUE[v] + Math.max(0, f(m, LEFT[v])) + Math.max(0, f(m, RIGHT[v]))),
                """
                int best = Integer.MIN_VALUE;                    // the answer

                int f(TreeNode node) {
                    if (node == null) return 0;
                    int left = Math.max(0, f(node.left));
                    int right = Math.max(0, f(node.right));
                    best = Math.max(best, node.val + left + right);
                    return node.val + Math.max(left, right);
                }
                """,
                p(124, "Binary Tree Maximum Path Sum", "binary-tree-maximum-path-sum", "Exactly this formula"),
                p(543, "Diameter of Binary Tree", "diameter-of-binary-tree", "Count the edges: every step down is 1"));
    }
}
