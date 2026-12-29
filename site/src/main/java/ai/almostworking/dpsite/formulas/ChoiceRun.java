package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.formulas.Choice.Line;
import java.util.ArrayList;
import java.util.List;

/**
 * A formula with two questions, one line of code at a time: which call runs, which line it is on, and what its two
 * variables hold. An answer that was found before is looked up. The message says so, because the code on the page has no memo.
 */
final class ChoiceRun {
    /** A question that is still open, or an answer on its way back when value is there. It belongs to one of the two variables. */
    record Arrow(int asker, int asked, boolean second, Integer value) { }

    /** One moment. The arrays have one place for each state, and null means "not known yet". */
    record Moment(int call, Line line, Integer[] first, Integer[] second, Integer[] answer, boolean[] called, List<Arrow> arrows, String message) { }

    final Choice choice;
    final List<Moment> moments = new ArrayList<>();
    private final Integer[] first;
    private final Integer[] second;
    private final Integer[] answer;
    private final boolean[] called;
    /** The questions that wait for an answer. The last one is the question that the running call has to answer. */
    private final List<Arrow> waiting = new ArrayList<>();

    ChoiceRun(Choice choice) {
        this.choice = choice;
        first = new Integer[choice.states];
        second = new Integer[choice.states];
        answer = new Integer[choice.states];
        called = new boolean[choice.states];
        f(choice.start);
        List<Integer> path = path();
        List<Arrow> arrows = new ArrayList<>();
        for (int s : path) arrows.add(new Arrow(s, takesSecond(s) ? choice.askSecond(s) : choice.askFirst(s), takesSecond(s), null));
        moments.add(new Moment(choice.start, Line.DONE, first.clone(), second.clone(), answer.clone(), called.clone(), arrows, choice.saysPath(path, this)));
    }

    int answer() {
        return answer[choice.start];
    }

    /** How many different calls there are. */
    int answers() {
        int n = 0;
        for (boolean c : called) if (c) n++;
        return n;
    }

    boolean takesSecond(int s) {
        return second[s] != null && choice.secondWins(first[s], second[s]);
    }

    /** The states that the winning choices go through, without the stop. */
    List<Integer> path() {
        List<Integer> path = new ArrayList<>();
        for (int s = choice.start; !choice.isStop(s); s = takesSecond(s) ? choice.askSecond(s) : choice.askFirst(s)) path.add(s);
        return path;
    }

    private int f(int s) {
        called[s] = true;
        if (choice.isStop(s)) {
            answer[s] = 0;
            boolean forSecond = !waiting.isEmpty() && waiting.get(waiting.size() - 1).second;
            add(s, Line.STOP, 0, choice.saysStop(s, forSecond));
            return 0;
        }
        first[s] = ask(s, choice.askFirst(s), Line.FIRST, choice.saysFirst(s));
        int other = choice.askSecond(s);
        if (other < 0) {
            answer[s] = first[s];
            add(s, Line.HEAVY, answer[s], choice.saysHeavy(s, first[s]) + goesBack());
            return answer[s];
        }
        second[s] = choice.second(s, ask(s, other, Line.SECOND, choice.saysSecond(s, first[s])));
        answer[s] = choice.best(s, first[s], second[s]);
        add(s, Line.BEST, answer[s], choice.saysBest(s, first[s], second[s]) + goesBack());
        return answer[s];
    }

    private int ask(int s, int asked, Line line, String message) {
        waiting.add(new Arrow(s, asked, line == Line.SECOND, null));
        add(s, line, null, message);
        Integer value = answer[asked];
        if (value == null) value = f(asked);
        else add(s, line, value, choice.saysKnown(s, asked, value));
        waiting.remove(waiting.size() - 1);
        return value;
    }

    private String goesBack() {
        if (waiting.isEmpty()) return "";
        Arrow to = waiting.get(waiting.size() - 1);
        return " It goes back to `" + (to.second ? choice.second : choice.first) + "` in `" + choice.name(to.asker) + "`.";
    }

    /** With a value, the last open question gets its answer. */
    private void add(int call, Line line, Integer value, String message) {
        List<Arrow> arrows = new ArrayList<>(waiting);
        if (value != null && !arrows.isEmpty()) {
            Arrow last = arrows.remove(arrows.size() - 1);
            arrows.add(new Arrow(last.asker, last.asked, last.second, value));
        }
        moments.add(new Moment(call, line, first.clone(), second.clone(), answer.clone(), called.clone(), arrows, message));
    }
}
