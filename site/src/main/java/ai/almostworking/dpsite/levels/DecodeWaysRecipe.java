package ai.almostworking.dpsite.levels;

/** The Decode Ways lesson: Climbing Stairs, where some steps are not allowed. */
final class DecodeWaysRecipe {
    static final Recipe LESSON = new Recipe("decode-ways", "Decode Ways", 4, """
            import java.util.*;

            class Solution {
                public static void main(String[] args) {
                    String s = "226";
                    System.out.println("Decode Ways: " + new Solution().numDecodings(s));
                }

                public int numDecodings(String s) {
            todo3|        // TODO step 3: create the memo, and give it to f
            todo3|        return f(s, 0);
            done3|        int[] dp = new int[s.length() + 1];
            done3|        Arrays.fill(dp, -1);
            done3|        return f(s, 0, dp);
                }

                // The number of messages in the digits from place i to the end
            todo3|    public int f(String s, int i) {
            done3|    public int f(String s, int i, int[] dp) {
            todo1|        // TODO step 1: when do we stop?
            done1|        if (i > s.length()) return 0;
            done1|        if (i == s.length()) return 1;
            todo2|        // TODO step 2: the special cases
            done2|        if (s.charAt(i) == '0') return 0;
            done2 todo3|        if (s.charAt(i) > '2') return f(s, i + 1);
            done2 todo3|        if (s.charAt(i) == '2' && i + 1 < s.length() && s.charAt(i + 1) > '6') return f(s, i + 1);
            done3|        if (dp[i] != -1) return dp[i];
            done3|        if (s.charAt(i) > '2') return dp[i] = f(s, i + 1, dp);
            done3|        if (s.charAt(i) == '2' && i + 1 < s.length() && s.charAt(i + 1) > '6') return dp[i] = f(s, i + 1, dp);
            todo0|        // TODO step 0: your formula
            todo0|        return -1;   // for now
            done0 todo3|        int one = f(s, i + 1);
            done0 todo3|        int two = f(s, i + 2);
            done0 todo3|        // TODO step 3: remember the answer
            done0 todo3|        return one + two;
            done3|        int one = f(s, i + 1, dp);
            done3|        int two = f(s, i + 2, dp);
            done3|        return dp[i] = one + two;
                }
            }
            """)
            .formula(new FormulaMaker(1, 4)
                    .board((row, column) -> column == 3 ? "end" : "226".substring(column, column + 1))
                    .at(0, 0, "i", "f(i)", "You stand on place `i`, on the first 2 of 226. `f(i)` is the number of messages in the digits from there to the end. Now read one letter. On which place can you stand after it? Click the places.")
                    .possibility(0, 1, "→", 2, "f(i + 1)", "Read one digit: 2 is a B. The rest starts at `i + 1`.")
                    .possibility(0, 2, "→→", 1, "f(i + 2)", "Read two digits: 22 is a V. The rest starts at `i + 2`.")
                    .allFound("A letter has one digit or two, so there is no third one.")
                    .otherwise((row, column) -> column == 0 ? "You stand here now. A letter has at least one digit, so you must move."
                            : "That reads 226 as one letter. But the last letter, Z, is 26.")
                    .suppose("Suppose somebody already counted: 2 messages in the rest after one digit (26), and 1 in the rest after two digits (6). How many messages are in 226?")
                    .wrongJoin("the larger one", "That gives 2. But then you forget the message that starts with 22. It is a message too.")
                    .wrongJoin("add them, plus 1 for each choice", "That gives 5. But a choice is not a new message. It only puts one letter in front of messages that are already counted. This answers a different question: you count choices too.")
                    .join("add them", "#  +  #", "2 + 1 = 3. The first letter has one digit or two, never both. So you count each message once.")
                    .wrongJoin("the smaller one", "That gives 1. But then you forget the 2 messages that start with a single 2.")
                    .asks("Your formula always asks two more places. Who can answer without asking anybody? You are at the end and every digit is read: how many ways are there to finish? And what if you jumped past the end?")
                    .stop("Exactly at the end:", "f(end)", 1, 0, 1)
                    .stop("Past the end:", "f(past the end)", 0, 0, 1)
                    .fills(DecodeWaysRecipe::fill)
                    .wrongStops((stops, values) -> stops[0] == 0 && stops[1] == 0 ? "Every place says 0. You read the whole message, but nobody counts it."
                            : stops[0] == 1 ? "The start says " + values[0][0] + ". Look at the 6. It says 2, but one digit is only one letter. Where does the other message come from?"
                            : "The end says 0. Now you count the messages that read a digit that isn’t there, not the finished ones.")
                    .done("The start says 3. You made the whole formula: the possibilities, how they come together, and the stops.",
                            "Each digit says the sum of the next two places. Past the end is 0."))
            .trust(0, "f(\"226\", 0)", 3, "`f` asks two places: after one digit and after two. What did you do with their answers in your formula?", "f(\"226\", 1)", 2, "f(\"226\", 2)", 1)
            .probe(1, "f(\"226\", 3)", 1, "At the end", "Every digit is read. There is exactly one way to finish: do nothing more.")
            .probe(1, "f(\"226\", 4)", 0, "Past the end", "You read a digit that isn’t there. That is not a message.")
            .probe(2, "f(\"106\", 1)", 0, "On the 0 of 106", "No letter starts with 0. So how many messages start here?")
            .probe(2, "f(\"31\", 0)", 1, "On the 3 of 31", "31 is not a letter. Only one of the two choices is left.")
            .probe(2, "f(\"27\", 0)", 1, "On the 2 of 27", "27 is not a letter, because Z is 26. Only one of the two choices is left.")
            .probe(2, "f(\"26\", 0)", 2, "On the 2 of 26", "26 is still a letter: Z. So both choices are allowed.")
            .solves("numDecodings(\"226\")", 3)
            .solves("numDecodings(\"12\")", 2)
            .solves("numDecodings(\"10\")", 1)
            .solves("numDecodings(\"06\")", 0)
            .solves("numDecodings(\"2\")", 1)
            .solves("numDecodings(\"30\")", 0)
            .solves("numDecodings(\"2101\")", 1)
            .solves("numDecodings(\"11106\")", 2)
            .otherwise("Look at the digit where you stand, and at the next one. Which of the two choices make a number from 1 to 26?")
            .before(1, "`f` asks the right two places and adds their answers. But it never stops asking.")
            .before(2, "226 works. But in 226 every choice is a letter. That is not always so.")
            .before(3, "You count every message, and only real ones.")
            .memo("new int[4]", "f(\"226\", 0)")
            .large("numDecodings(\"1\".repeat(45))", 1836311903, "a message of 45 ones", "")
            .mistake(1, "if (i > s.length()) return 0;\n        if (i == s.length()) return 1;", "if (i >= s.length()) return 1;", "i>=s\\.length\\(\\)\\)\\{?return1", "At the end and past the end are not the same. At the end you finished a message. Past the end you read a digit that isn’t there.")
            .mistake(1, "if (i == s.length()) return 1", "if (i == s.length()) return 0", "i==s\\.length\\(\\)\\)\\{?return0", "Nothing is left to read, but you did finish. There is one way to go on from here: do nothing more. With 0 here, there is nothing to count anywhere.")
            .mistake(2, "s.charAt(i) == '0'", "s.charAt(i) == 0", "charAt\\(i\\)==0", "The string holds characters, not numbers. The character `'0'` is not the number 0, so this is never true.")
            .mistake(2, "s.charAt(i) == '0') return 0", "s.charAt(i) == '0') return 1", "=='0'\\)\\{?return1", "You count a message that nobody can finish. No letter starts with 0, so nothing goes on from here.")
            .mistake(2, "s.charAt(i) == '0') return 0", "s.charAt(i) == '0') return f(s, i + 1)", "=='0'\\)\\{?returnf\\(", "You jump over the 0 as if it weren’t there. But every digit must be part of a letter, and no letter starts with 0.")
            .mistake(2, "s.charAt(i + 1) > '6'", "s.charAt(i + 1) >= '6'", "charAt\\(i\\+1\\)>='6'", "26 is still a letter: Z. Only 27, 28 and 29 are too big.")
            .mistake(2, "s.charAt(i) == '2' && i + 1 < s.length() && ", "s.charAt(i) == '2' && ", "^(?!.*i\\+1(<|>=|==|!=)s\\.length)(?!.*s\\.length\\(\\)-1).*charAt\\(i\\+1\\)", "When you stand on the last digit, there is no next one to read. First ask if it is there.")
            .mistake(0, "return one + two;", "return 1 + one + 1 + two;", "1\\+(one|two|f\\()|(one|two|\\))\\+[12]\\b", "You count your choices too. But a choice is not a new message, it is only the next letter of one. `f` already counts all the finished messages after that choice.")
            .mistake(0, "return one + two;", "return Math.max(one, two);", "Math\\.(max|min)", "You keep one of the two answers. But we don’t look for the best message, we count all of them.");

    /** The student's formula for every place of 226, with their answers at the end and past it. */
    private static int[][] fill(int[] stops) {
        int[] f = new int[4];
        f[3] = stops[0];
        for (int i = 2; i >= 0; i--) f[i] = f[i + 1] + (i < 2 ? f[i + 2] : stops[1]);
        return new int[][] {f};
    }

    private DecodeWaysRecipe() { }
}
