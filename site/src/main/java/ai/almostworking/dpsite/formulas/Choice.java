package ai.almostworking.dpsite.formulas;

import java.util.List;

/**
 * A formula that asks two smaller questions and keeps the better answer: what it asks, what it says, and which line
 * of its code does what. The first question is drawn in blue and the second one in amber.
 */
abstract class Choice {
    /** What a call is doing. HEAVY is only there when the second choice is not always possible. */
    enum Line { STOP, FIRST, HEAVY, SECOND, BEST, DONE }

    /** The names of the two variables in the code. */
    final String first;
    final String second;
    final int states;
    final int start;

    Choice(String first, String second, int states, int start) {
        this.first = first;
        this.second = second;
        this.states = states;
        this.start = start;
    }

    abstract boolean isStop(int s);

    abstract int askFirst(int s);

    /** The other state to ask, or -1 when this choice is not possible. */
    abstract int askSecond(int s);

    /** What the second variable holds when this answer comes back. */
    abstract int second(int s, int rest);

    abstract int best(int s, int first, int second);

    /** True when the second choice is better. When both are the same, the first one wins. */
    abstract boolean secondWins(int first, int second);

    /** The name of a call, as the reader writes it. */
    abstract String name(int s);

    /** The variables of a call. */
    abstract String variables(int s);

    /** What the second variable holds, as a sum when it is one. The value is null while the call waits. */
    abstract String secondText(int s, Integer value, String space);

    abstract String bestText(int s, int first, int second);

    /** Which line of the code on the page this is. */
    abstract Line lineOf(int codeLine);

    // The sentences. The parts between ` are shown as code

    abstract String saysFirst(int s);

    abstract String saysStop(int s, boolean second);

    abstract String saysSecond(int s, int first);

    String saysKnown(int s, int asked, int value) {
        return "We found `" + name(asked) + "` a moment ago: " + value + ". It goes back to `" + second + "`.";
    }

    String saysHeavy(int s, int first) {
        throw new IllegalStateException();
    }

    abstract String saysBest(int s, int first, int second);

    /** The end: the states on the best way, without the stop. */
    abstract String saysPath(List<Integer> path, ChoiceRun run);

    /** The choice that is played for this formula, or null when it has another picture. */
    static Choice of(String formula) {
        return switch (formula) {
            case "house-robber" -> new Houses(Formulas.HOUSES);
            case "cheapest-stairs" -> new Stairs(Formulas.PRICES);
            case "knapsack" -> new Bag(Formulas.WEIGHTS, Formulas.VALUES, Formulas.BAG);
            default -> null;
        };
    }

    /** Houses or steps in a row. The two states after the last one are both past the end. */
    private abstract static class Row extends Choice {
        final int[] a;

        Row(String first, String second, int[] a) {
            super(first, second, a.length + 2, 0);
            this.a = a;
        }

        @Override boolean isStop(int s) {
            return s >= a.length;
        }

        @Override int askFirst(int s) {
            return s + 1;
        }

        @Override int askSecond(int s) {
            return s + 2;
        }

        @Override String name(int s) {
            return "f(a, " + s + ")";
        }

        @Override String variables(int s) {
            return "i = " + s;
        }

        @Override Line lineOf(int codeLine) {
            return switch (codeLine) {
                case 1 -> Line.STOP;
                case 2 -> Line.FIRST;
                case 3 -> Line.SECOND;
                case 4 -> Line.BEST;
                default -> null;
            };
        }
    }

    static final class Houses extends Row {
        Houses(int... a) {
            super("skip", "take", a);
        }

        @Override int second(int s, int rest) {
            return a[s] + rest;
        }

        @Override int best(int s, int skip, int take) {
            return Math.max(skip, take);
        }

        @Override boolean secondWins(int skip, int take) {
            return take > skip;
        }

        @Override String secondText(int s, Integer take, String space) {
            return sum(a[s], take, space);
        }

        @Override String bestText(int s, int skip, int take) {
            return "" + Math.max(skip, take);
        }

        @Override String saysFirst(int s) {
            return (s == 0 ? "Start with house 0. " : "") + "What if we skip the " + a[s] + "? Then the best is whatever `" + name(s + 1)
                    + "` says, so this call has to wait.";
        }

        @Override String saysStop(int s, boolean second) {
            return second ? "Past the end again, so 0 goes back to take, where the " + a[a.length - 1] + " is waiting."
                    : "No houses are left. This is the stop: `" + name(s) + "` is 0, and the 0 goes back to skip.";
        }

        @Override String saysSecond(int s, int skip) {
            return "Back in `" + name(s) + "`, skip is " + skip + ". Now the next line: what if we take the " + a[s] + "? Then "
                    + (s + 1 < a.length ? "the neighbour is off limits, so we jump over it" : "we jump two places as well") + " and ask `" + name(s + 2) + "`.";
        }

        @Override String saysKnown(int s, int asked, int value) {
            return "We found `" + name(asked) + "` a moment ago: " + value + ". It goes back to take, where the " + a[s] + " is waiting.";
        }

        @Override String saysBest(int s, int skip, int take) {
            return "Skip gives " + skip + ", take gives " + sum(a[s], take, " ") + ". "
                    + (take == skip ? "Both are the same" : take > skip ? "Taking wins" : "Skipping wins") + ", so `" + name(s) + "` is " + Math.max(skip, take) + ".";
        }

        @Override String saysPath(List<Integer> path, ChoiceRun run) {
            return "Follow the winners from house 0 and you see the robbery: "
                    + plus(path.stream().filter(run::takesSecond).map(s -> a[s]).toList()) + " = " + run.answer() + ".";
        }
    }

    static final class Stairs extends Row {
        Stairs(int... a) {
            super("one", "two", a);
        }

        @Override int second(int s, int rest) {
            return rest;
        }

        @Override int best(int s, int one, int two) {
            return a[s] + Math.min(one, two);
        }

        @Override boolean secondWins(int one, int two) {
            return two < one;
        }

        @Override String secondText(int s, Integer two, String space) {
            return two == null ? "?" : "" + two;
        }

        @Override String bestText(int s, int one, int two) {
            return sum(a[s], best(s, one, two), " ");
        }

        @Override String saysFirst(int s) {
            return (s == 0 ? "Start on step 0. " : "") + "We stand on step " + s + ", so we pay " + a[s] + " in any case. What does the rest cost if we go up one step? Ask `"
                    + name(s + 1) + "`, and wait.";
        }

        @Override String saysStop(int s, boolean second) {
            return second ? "Two steps from here go past the top. Nothing is left to pay there either, so 0 goes back to `two`."
                    : "This is the top, and nothing is left to pay. This is the stop: `" + name(s) + "` is 0, and the 0 goes back to `one`.";
        }

        @Override String saysSecond(int s, int one) {
            return "Back in `" + name(s) + "`, `one` is " + one + ". Now the next line: what does the rest cost if we go up two steps? Ask `" + name(s + 2) + "`.";
        }

        @Override String saysBest(int s, int one, int two) {
            return "One step leaves " + one + " to pay, two steps leave " + two + ". " + (one == two ? "Both are the same" : two < one ? "Two steps are cheaper" : "One step is cheaper")
                    + ". Add the " + a[s] + " of this step: `" + name(s) + "` is " + sum(a[s], best(s, one, two), " ") + ".";
        }

        @Override String saysPath(List<Integer> path, ChoiceRun run) {
            return "Follow the winners from step 0 and you see the cheapest way up: " + plus(path.stream().map(s -> a[s]).toList()) + " = " + run.answer() + ".";
        }
    }

    /** The bag. The state for item i with some room left is i * (bag + 1) + room. */
    static final class Bag extends Choice {
        final int[] weight;
        final int[] value;
        final int bag;

        Bag(int[] weight, int[] value, int bag) {
            super("skip", "take", (weight.length + 1) * (bag + 1), bag);
            this.weight = weight;
            this.value = value;
            this.bag = bag;
        }

        int item(int s) {
            return s / (bag + 1);
        }

        int room(int s) {
            return s % (bag + 1);
        }

        @Override boolean isStop(int s) {
            return item(s) == weight.length || room(s) == 0;
        }

        @Override int askFirst(int s) {
            return s + bag + 1;
        }

        @Override int askSecond(int s) {
            int w = weight[item(s)];
            return w > room(s) ? -1 : s + bag + 1 - w;
        }

        @Override int second(int s, int rest) {
            return value[item(s)] + rest;
        }

        @Override int best(int s, int skip, int take) {
            return Math.max(skip, take);
        }

        @Override boolean secondWins(int skip, int take) {
            return take > skip;
        }

        /** The two arrays are always the same, so the picture leaves them out. */
        @Override String name(int s) {
            return "f(" + item(s) + ", " + room(s) + ")";
        }

        @Override String variables(int s) {
            return "i = " + item(s) + ", room = " + room(s);
        }

        @Override String secondText(int s, Integer take, String space) {
            return sum(value[item(s)], take, space);
        }

        @Override String bestText(int s, int skip, int take) {
            return "" + Math.max(skip, take);
        }

        @Override Line lineOf(int codeLine) {
            return switch (codeLine) {
                case 1 -> Line.STOP;
                case 2 -> Line.FIRST;
                case 3 -> Line.HEAVY;
                case 4, 5 -> Line.SECOND;
                case 6 -> Line.BEST;
                default -> null;
            };
        }

        private String thing(int s) {
            return "the " + weight[item(s)] + " kg";
        }

        @Override String saysFirst(int s) {
            return (s == start ? "Start with item 0 and room for " + bag + " kg. " : "") + "What if we skip " + thing(s) + "? The room stays " + room(s) + ", so ask `"
                    + name(askFirst(s)) + "`, straight below, and wait.";
        }

        @Override String saysStop(int s, boolean second) {
            return (item(s) == weight.length ? "No items are left." : "The bag is full.") + " This is " + (second ? "a" : "the") + " stop: `" + name(s) + "` is 0, and the 0 goes back to "
                    + (second ? "take" : "skip") + ".";
        }

        @Override String saysSecond(int s, int skip) {
            int w = weight[item(s)];
            return "Back in `" + name(s) + "`, skip is " + skip + ". What if we take " + thing(s) + "? We get " + value[item(s)] + ", but the room shrinks: " + room(s) + " − " + w + " = "
                    + (room(s) - w) + ". Ask `" + name(askSecond(s)) + "`.";
        }

        @Override String saysHeavy(int s, int skip) {
            return "Back in `" + name(s) + "`, skip is " + skip + ". Taking is not possible: " + weight[item(s)] + " kg don't fit in room for " + room(s) + ". So the answer is skip, " + skip + ".";
        }

        @Override String saysBest(int s, int skip, int take) {
            return "Skip gives " + skip + ", take gives " + sum(value[item(s)], take, " ") + ". "
                    + (take == skip ? "Both are the same" : take > skip ? "Taking wins" : "Skipping wins") + ", so `" + name(s) + "` is " + Math.max(skip, take) + ".";
        }

        @Override String saysPath(List<Integer> path, ChoiceRun run) {
            List<Integer> taken = path.stream().filter(run::takesSecond).toList();
            StringBuilder items = new StringBuilder();
            for (int k = 0; k < taken.size(); k++) items.append(k == 0 ? "" : k == taken.size() - 1 ? " and " : ", ").append(thing(taken.get(k)));
            return "Follow the winners from the top and you see what is in the bag: " + (taken.isEmpty() ? "nothing" : items) + ". "
                    + plus(taken.stream().map(s -> value[item(s)]).toList()) + " = " + run.answer() + ".";
        }
    }

    /** gain + rest = total, or gain + ? while the rest is not known. */
    private static String sum(int gain, Integer total, String space) {
        return gain + space + "+" + space + (total == null ? "?" : total - gain + space + "=" + space + total);
    }

    private static String plus(List<Integer> numbers) {
        StringBuilder text = new StringBuilder();
        for (int x : numbers) text.append(text.length() == 0 ? "" : " + ").append(x);
        return text.length() == 0 ? "0" : text.toString();
    }
}
