package ai.almostworking.dpsite.formulas;

import java.util.HashMap;
import java.util.Map;

/** What every problem on the formula page asks, in our own words, for readers who don't know the problem yet. */
public final class Statements {
    /** @param because how you can see that the answer is right, or empty */
    public record Statement(String text, String given, String answer, String because) { }

    private static final Map<String, Statement> ALL = new HashMap<>();
    private static final String TREE = "3 at the top, 4 and 5 below it. Below 4 are 1 and 3, below 5 on the right is 1";

    private Statements() { }

    static {
        oneIndex();
        room();
        stocks();
        anyNext();
        words();
        ranges();
        trees();
    }

    /** The statement of the problem with this title, or null. */
    public static Statement get(String title) {
        return ALL.get(title);
    }

    static int size() {
        return ALL.size();
    }

    private static void add(String title, String text, String given, String answer, String because) {
        if (ALL.put(title, new Statement(text, given, answer, because)) != null) throw new IllegalStateException(title);
    }

    private static void oneIndex() {
        add("Sum of an array",
                "You get a list of numbers. Add them all up.",
                "2, 7, 9, 3, 1", "22", "2 + 7 + 9 + 3 + 1");
        add("Factorial",
                "You get a number n. Multiply all whole numbers from n down to 1.",
                "n = 5", "120", "5 · 4 · 3 · 2 · 1");
        add("Climbing Stairs",
                "A staircase has n steps. Each time you climb 1 step or 2 steps. In how many different ways can you reach the top?",
                "n = 5", "8", "for example 1+1+1+1+1, 2+2+1 and 1+2+2");
        add("Fibonacci Number",
                "The Fibonacci numbers start with 0 and 1. Every next number is the sum of the two before it. Find number n, counting from 0.",
                "n = 6", "8", "0, 1, 1, 2, 3, 5, 8");
        add("Decode Ways",
                "A message was turned into digits: A is 1, B is 2, up to Z, which is 26. Nobody wrote down where one letter ends. How many messages can the digits mean? No letter starts with 0.",
                "226", "3", "2 2 6, 22 6 or 2 26");
        add("Unique Paths",
                "A robot stands in the top left corner of a grid. It can only move right or down. In how many ways can it reach the bottom right corner?",
                "3 rows, 4 columns", "10", "");
        add("Unique Paths II",
                "The robot goes from the top left to the bottom right again, only right or down. This time some cells are blocked. How many ways are left?",
                "3 rows, 3 columns, the middle is blocked", "2", "around it on either side");
        add("Combination Sum IV",
                "You get different numbers and a target. You may use each number as often as you like. How many lists add up to the target? Another order is another list.",
                "1, 2, 3 and the target 4", "7", "1+3 and 3+1 both count");
        add("Word Break",
                "You get a text without spaces and a list of words. Can you cut the text so that every piece is a word from the list? A word may be used again.",
                "applepenapple with the words apple, pen", "yes", "apple pen apple");
        add("House Robber",
                "You want to rob the houses in a street, and you know how much money is in each. If you rob two houses next to each other, the alarm goes off. What is the most you can take?",
                "2, 7, 9, 3, 1", "12", "2 + 9 + 1");
        add("House Robber II",
                "The houses now stand in a circle, so the first and the last are neighbours too. Two neighbours still set off the alarm. What is the most you can take?",
                "2, 3, 2", "3", "the two 2s are neighbours");
        add("Delete and Earn",
                "Pick a number x from the list and earn x points. In return, every x−1 and every x+1 disappears from the list. Repeat until the list is empty. What is the most you can earn?",
                "2, 2, 3, 3, 3, 4", "9", "take all three 3s");
        add("Min Cost Climbing Stairs",
                "Every step of a staircase has a price. After you pay it, you may climb 1 or 2 steps. Start on step 0 or on step 1. What is the lowest price to get past the last step?",
                "1, 9, 2, 3, 1", "4", "1 + 2 + 1");
        add("Minimum Path Sum",
                "Every cell of a grid has a price. Walk from the top left to the bottom right, only right or down, and pay for every cell you stand on. What is the cheapest walk?",
                "1 3 1 / 1 5 1 / 4 2 1", "7", "1 + 3 + 1 + 1 + 1");
        add("Maximal Square",
                "You get a grid of 0s and 1s. Find the biggest square that holds only 1s. What is its area?",
                "1 1 0 1 / 0 1 1 1 / 1 1 1 1 / 0 1 1 1", "9", "the side is 3, and 3 × 3 = 9");
        add("Maximal Square, faster",
                "The same question: what is the area of the biggest square of 1s? But now the grid can have 300 rows and 300 columns. There is no time to measure a square from every cell.",
                "1 1 0 1 / 0 1 1 1 / 1 1 1 1 / 0 1 1 1", "9", "three neighbours say 2, so the side is 3, and 3 × 3 = 9");
        add("Count Square Submatrices with All Ones",
                "You get a grid of 0s and 1s. Count every square that holds only 1s, small ones and big ones. A single 1 is a square too.",
                "1 1 / 1 1", "5", "four small squares and one big one");
        add("Dungeon Game",
                "A knight walks from the top left room to the princess in the bottom right, only right or down. A negative room takes health, a positive one gives it. At 0 health the knight dies. What is the smallest health to start with?",
                "−2 −3 3 / −5 −10 1 / 10 30 −5", "7", "right, right, down, down: 7, then 5, 2, 5, 6, 1");
        add("Triangle",
                "Numbers form a triangle: one in the first row, two in the second, and so on. Go from the top to the last row. Each time you step to one of the two numbers just below. What is the smallest sum?",
                "2 / 3 4 / 6 5 7 / 4 1 8 3", "11", "2 + 3 + 5 + 1");
        add("Minimum Falling Path Sum",
                "Start on any number in the first row of a square grid. Fall to the last row, each time straight down or one column to the side. What is the smallest sum?",
                "2 1 3 / 6 5 4 / 7 8 9", "13", "1 + 5 + 7");
        add("Jump Game II",
                "You stand on the first number. Each number says how many places you may jump forward at most. How few jumps do you need to reach the last place?",
                "2, 3, 1, 1, 4", "2", "first to the 3, then to the end");
        add("Jump Game",
                "You stand on the first number. Each number says how many places you may jump forward at most. Can you reach the last place at all?",
                "3, 2, 1, 0, 4", "no", "every way ends on the 0");
    }

    private static void room() {
        add("0/1 Knapsack (classic)",
                "Each item has a weight and a value. Your bag can carry only so much. Every item exists once: take it or leave it. What is the most value you can carry?",
                "1 kg worth 15, 3 kg worth 20, 4 kg worth 30. The bag holds 4 kg", "35", "15 + 20");
        add("Last Stone Weight II",
                "Smash two stones together. The lighter one is gone, and the heavier one keeps only the difference. Go on until at most one stone is left. How light can it be?",
                "2, 7, 4, 1, 8, 1", "1", "two piles, 12 and 11");
        add("Ones and Zeroes",
                "You get words made of 0s and 1s, and a limit for each of the two digits. How many words can you take without going over a limit?",
                "10, 0001, 111001, 1, 0 with at most five 0s and three 1s", "4", "all but 111001");
        add("Partition Equal Subset Sum",
                "Can you split the numbers into two groups with the same sum? Every number must be in one of them.",
                "1, 3, 2, 2", "yes", "1 + 3 = 2 + 2");
        add("Subset Sum",
                "Can you pick some of the numbers so that they add up to exactly s? You may use each number once.",
                "3, 34, 4, 12, 5, 2 and s = 9", "yes", "4 + 5");
        add("Target Sum",
                "Put a plus or a minus in front of every number, then add everything up. In how many ways do you get the target?",
                "1, 1, 1, 1, 1 and the target 3", "5", "any one of them gets the minus");
        add("Count Subsets With a Given Sum",
                "In how many ways can you pick some of the numbers so that they add up to exactly s? You may use each number once.",
                "1, 2, 3, 3 and s = 3", "3", "1+2, the first 3, or the second 3");
        add("Unbounded Knapsack",
                "Each item has a weight and a value, and your bag can carry only so much. The shop never runs out, so you may take the same item many times. What is the most value you can carry?",
                "1 kg worth 15, 3 kg worth 20, 4 kg worth 30. The bag holds 4 kg", "60", "four times 15");
        add("Rod Cutting",
                "You can sell a rod in one piece, or cut it and sell the pieces. Each length has its own price. What is the most money you can get?",
                "A rod of 4. The lengths 1, 2, 3, 4 sell for 1, 5, 8, 9", "10", "two pieces of 2");
        add("Coin Change",
                "You get different coins, and as many of each as you need. What is the fewest coins that pay an amount exactly?",
                "The coins 1, 3, 4 and the amount 6", "2", "3 + 3");
        add("Perfect Squares",
                "A square is a number like 1, 4, 9 or 16. How few squares do you need to add up to n?",
                "n = 12", "3", "4 + 4 + 4");
        add("Coin Change II",
                "You get different coins, and as many of each as you need. In how many ways can you pay an amount? The order of the coins doesn't matter.",
                "The coins 1, 2, 3 and the amount 4", "4", "1+1+1+1, 1+1+2, 2+2 and 1+3");
    }

    private static void stocks() {
        add("Maximum Subarray",
                "You get a list of numbers, and some are negative. Choose one or more neighbours, without a gap, so that their sum is as large as possible.",
                "2, −5, 4, −1, 3", "6", "4 − 1 + 3");
        add("Maximum Sum Circular Subarray",
                "The numbers stand in a circle, so the last one is a neighbour of the first. Choose a run of neighbours with the largest sum. No number may be used twice.",
                "5, −3, 5", "10", "the last 5 and the first 5");
        add("Maximum Product Subarray",
                "You get a list of whole numbers. Choose one or more neighbours, without a gap, so that their product is as large as possible.",
                "2, 3, −2, 4", "6", "2 · 3");
        add("Best Time to Buy and Sell Stock II",
                "You know the price of a share on every day. Buy and sell as often as you like, but never own more than one. What is the most profit?",
                "1, 2, 3, 0, 2", "4", "buy at 1, sell at 3, buy at 0, sell at 2");
        add("Stock with Transaction Fee",
                "You know the price of a share on every day. Trade as often as you like and own at most one share. Each trade, a buy and its sell, costs a fee. What is the most profit?",
                "1, 3, 2, 8, 4, 9 and the fee 2", "8", "(8 − 1 − 2) + (9 − 4 − 2)");
        add("Stock with Cooldown",
                "You know the price of a share on every day. Trade as often as you like and own at most one share. After you sell, you can't buy on the next day. What is the most profit?",
                "1, 2, 3, 0, 2", "3", "buy at 1, sell at 2, rest, buy at 0, sell at 2");
        add("Best Time to Buy and Sell Stock",
                "You know the price of a share on every day. You may buy once and sell once later. What is the most profit?",
                "1, 2, 3, 0, 2", "2", "buy at 1, sell at 3");
        add("Best Time to Buy and Sell Stock III",
                "You know the price of a share on every day. You may buy and sell at most twice, and own at most one share. What is the most profit?",
                "3, 3, 5, 0, 0, 3, 1, 4", "6", "0 to 3, then 1 to 4");
        add("Best Time to Buy and Sell Stock IV",
                "You know the price of a share on every day. You may buy and sell at most k times, and own at most one share. What is the most profit?",
                "3, 2, 6, 5, 0, 3 and k = 2", "7", "2 to 6, then 0 to 3");
    }

    private static void anyNext() {
        add("Longest Increasing Subsequence",
                "Cross out as many numbers as you like and keep the order of the rest. How long can the rest be if every number is larger than the one before?",
                "3, 1, 4, 2, 5", "3", "for example 3, 4, 5");
        add("Number of Longest Increasing Subsequence",
                "Cross out numbers and keep the order of the rest, so that every number is larger than the one before. Some of these chains are the longest. How many longest chains are there?",
                "3, 1, 4, 6, 5, 2, 3", "5", "3 4 6, 3 4 5, 1 4 6, 1 4 5 and 1 2 3");
        add("Largest Divisible Subset",
                "Pick as many of the different numbers as you can. For any two that you pick, the larger one must be divisible by the smaller one.",
                "1, 2, 4, 5, 8", "1, 2, 4, 8", "");
        add("Russian Doll Envelopes",
                "An envelope fits into another one only if both its width and its height are smaller. How many can you put inside each other?",
                "5×4, 6×4, 6×7, 2×3", "3", "2×3 in 5×4 in 6×7");
        add("Assign the Jobs",
                "There are as many workers as jobs, and every worker asks a different price for each job. Give each worker one job. What is the lowest total price?",
                "Jobs A, B, C cost 4 2 8 for the first worker, 4 3 7 for the second, 3 1 6 for the third", "12", "A, C, B: 4 + 7 + 1");
        add("Minimum XOR Sum of Two Arrays",
                "You get two lists of the same length. Pair each number of the first with one of the second. A pair costs a ^ b (XOR: the bits where they differ). What is the lowest total?",
                "1, 2 and 2, 3", "2", "(1 ^ 3) + (2 ^ 2) = 2 + 0");
        add("Beautiful Arrangement",
                "Put the numbers 1 to n in a row. At every place, the number must be divisible by its place, or the place by the number. Places count from 1. How many such rows are there?",
                "n = 3", "3", "1 2 3, 2 1 3 and 3 2 1");
        add("Travelling Salesman",
                "You know the distance between every two cities. Visit every city once and come back to the start. How short can the trip be?",
                "AB 10, AC 15, AD 20, BC 35, BD 25, CD 30", "80", "A B D C A");
    }

    private static void words() {
        add("Longest Common Subsequence",
                "Cross out letters in two words until the same word is left in both. The order of the letters stays. How long can that word be?",
                "abcde and bcxd", "3", "bcd");
        add("Uncrossed Lines",
                "Write two lists of numbers above each other. Draw lines between equal numbers. Lines can't cross, and every number has at most one. How many can you draw?",
                "1, 4, 2 above 1, 2, 4", "2", "the line of the 2 and the line of the 4 would cross");
        add("Delete Operation for Two Strings",
                "One step deletes one letter from either of two words. How few steps make the words equal?",
                "sea and eat", "2", "both become ea");
        add("Edit Distance",
                "One edit inserts, deletes or replaces one letter. How few edits turn the first word into the second?",
                "horse into ros", "3", "rorse, rose, ros");
        add("Maximum Length of Repeated Subarray",
                "You get two lists of numbers. Find the longest piece that is in both. The numbers of a piece must stand directly next to each other.",
                "1, 2, 3, 4, 5 and 2, 3, 9, 4", "2", "2, 3");
        add("Distinct Subsequences",
                "You get a long word and a short word. In how many ways can you cross out letters of the long word so that the short one is left?",
                "bbag and bag", "2", "with the first b or with the second");
    }

    private static void ranges() {
        add("Longest Palindromic Subsequence",
                "A palindrome reads the same from both sides, like level. Cross out letters of a word until a palindrome is left. How long can it be?",
                "bbbab", "4", "bbbb");
        add("Minimum Insertion Steps to Make a String Palindrome",
                "A palindrome reads the same from both sides. One step puts one letter anywhere into the word. How few steps make it a palindrome?",
                "mbadm", "2", "for example mbdadbm");
        add("Stone Game",
                "There is a row of piles of stones. Two players take turns, and each takes the first or the last pile. Whoever gets the most stones wins. Both play as well as possible. Does the first player win?",
                "5, 3, 4, 5", "yes", "by 9 to 8");
        add("Predict the Winner",
                "There is a row of numbers. Two players take turns, and each takes the first or the last number and scores it. Both play as well as possible. Does the first player score at least as much as the second?",
                "1, 5, 2", "no", "the second player always gets the 5");
        add("Burst Balloons",
                "Every balloon has a number. If you burst one, you get its number times the numbers of its left and right neighbour. Then those two become neighbours. A missing neighbour counts as 1. What is the most you can collect?",
                "3, 1, 5, 8", "167", "burst 1, 5, 3, 8: 15 + 120 + 24 + 8");
        add("Minimum Score Triangulation of Polygon",
                "A shape has a number at every corner. Cut it into triangles, from corner to corner. A triangle scores the product of its three corners. What is the lowest total score?",
                "1, 3, 1, 4, 1, 5", "13", "3 + 4 + 5 + 1");
        add("Minimum Cost to Cut a Stick",
                "A stick has marks where you must cut it, in any order you like. A cut costs the length of the piece that you are cutting. What is the lowest total price?",
                "Length 7, marks at 1, 3, 4, 5", "16", "cut at 3, 5, 1, 4: 7 + 4 + 3 + 2");
        add("Matrix Chain Multiplication",
                "You multiply a row of matrices. The result is the same wherever you put the brackets, but the work is not: a×b times b×c takes a·b·c multiplications. What is the least work?",
                "10×30, 30×5, 5×60", "4500", "the first two first: 1500 + 3000");
    }

    private static void trees() {
        add("Sum of a tree",
                "Every node of a binary tree has a number. Add them all up.",
                TREE, "17", "3 + 4 + 5 + 1 + 3 + 1");
        add("Maximum Depth of Binary Tree",
                "How many nodes are on the longest way from the top of a binary tree down to a leaf?",
                TREE, "3", "for example 3, 4, 1");
        add("House Robber III",
                "The houses form a binary tree, with money in each. If you rob a house and the one directly above it, the alarm goes off. What is the most you can take?",
                TREE, "9", "4 + 5");
        add("Binary Tree Maximum Path Sum",
                "A path goes from node to node along the lines of a binary tree and visits no node twice. It can start and end anywhere. What is the largest sum of a path?",
                TREE, "16", "3 + 4 + 3 + 5 + 1");
        add("Diameter of Binary Tree",
                "Take the two nodes of a binary tree that are farthest apart. How many lines are on the way between them?",
                TREE, "4", "from a leaf on the left, over the top, to the leaf on the right");
    }
}
