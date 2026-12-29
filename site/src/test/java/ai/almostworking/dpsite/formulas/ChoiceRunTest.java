package ai.almostworking.dpsite.formulas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ChoiceRunTest {
    // The code on the page

    private static int houses(int[] a, int i) {
        if (i >= a.length) return 0;
        return Math.max(houses(a, i + 1), a[i] + houses(a, i + 2));
    }

    private static int stairs(int[] a, int i) {
        if (i >= a.length) return 0;
        return a[i] + Math.min(stairs(a, i + 1), stairs(a, i + 2));
    }

    private static int bag(int[] weight, int[] value, int i, int room) {
        if (i == weight.length || room == 0) return 0;
        int skip = bag(weight, value, i + 1, room);
        if (weight[i] > room) return skip;
        return Math.max(skip, value[i] + bag(weight, value, i + 1, room - weight[i]));
    }

    private static ChoiceRun.Moment last(ChoiceRun run) {
        return run.moments.get(run.moments.size() - 1);
    }

    @Test
    void housesGiveTheAnswersOfTheCode() {
        Random random = new Random(1);
        for (int round = 0; round < 200; round++) {
            int[] a = random.ints(1 + random.nextInt(8), 0, 20).toArray();
            ChoiceRun run = new ChoiceRun(new Choice.Houses(a));
            for (int i = 0; i < a.length; i++) {
                assertEquals(houses(a, i + 1), last(run).first()[i]);
                assertEquals(a[i] + houses(a, i + 2), last(run).second()[i]);
                assertEquals(houses(a, i), last(run).answer()[i]);
            }
            assertEquals(run.answer(), run.path().stream().filter(run::takesSecond).mapToInt(i -> a[i]).sum());
        }
    }

    @Test
    void stairsGiveTheAnswersOfTheCode() {
        Random random = new Random(2);
        for (int round = 0; round < 200; round++) {
            int[] a = random.ints(1 + random.nextInt(8), 0, 20).toArray();
            ChoiceRun run = new ChoiceRun(new Choice.Stairs(a));
            for (int i = 0; i < a.length; i++) assertEquals(stairs(a, i), last(run).answer()[i]);
            assertEquals(run.answer(), run.path().stream().mapToInt(i -> a[i]).sum());
        }
    }

    @Test
    void bagsGiveTheAnswersOfTheCode() {
        Random random = new Random(3);
        for (int round = 0; round < 200; round++) {
            int n = 1 + random.nextInt(5);
            int[] weight = random.ints(n, 1, 6).toArray();
            int[] value = random.ints(n, 0, 30).toArray();
            Choice.Bag bag = new Choice.Bag(weight, value, 1 + random.nextInt(9));
            ChoiceRun run = new ChoiceRun(bag);
            for (int s = 0; s < bag.states; s++) if (last(run).called()[s]) assertEquals(bag(weight, value, bag.item(s), bag.room(s)), last(run).answer()[s]);
            List<Integer> taken = run.path().stream().filter(run::takesSecond).map(bag::item).toList();
            assertEquals(run.answer(), taken.stream().mapToInt(i -> value[i]).sum());
            assertTrue(taken.stream().mapToInt(i -> weight[i]).sum() <= bag.bag);
        }
    }

    @Test
    void goesOutThroughTheFirstQuestionAndComesBackLineByLine() {
        ChoiceRun run = new ChoiceRun(Choice.of("house-robber"));
        List<String> seen = run.moments.stream().map(m -> m.call() + " " + m.line()).toList();
        assertEquals(List.of("0 FIRST", "1 FIRST", "2 FIRST", "3 FIRST", "4 FIRST", "5 STOP", "4 SECOND", "6 STOP", "4 BEST", "3 SECOND", "3 SECOND", "3 BEST"), seen.subList(0, 12));
        assertEquals("0 DONE", seen.get(seen.size() - 1));
        assertTrue(last(run).message().endsWith("2 + 9 + 1 = 12."));
        assertTrue(last(new ChoiceRun(Choice.of("cheapest-stairs"))).message().endsWith("1 + 2 + 1 = 4."));
        assertTrue(last(new ChoiceRun(Choice.of("knapsack"))).message().endsWith("the 1 kg and the 3 kg. 15 + 20 = 35."));
    }

    @Test
    void everyLineOfTheCodeIsKnown() {
        for (String id : List.of("house-robber", "cheapest-stairs", "knapsack")) {
            String[] code = Formulas.get(id).code().split("\n");
            Choice choice = Choice.of(id);
            for (int k = 1; k < code.length - 1; k++) assertNotNull(choice.lineOf(k), id + code[k]);
            for (int k = 1; k < code.length - 1; k++) {
                if (choice.lineOf(k) == Choice.Line.FIRST) assertTrue(code[k].contains("int " + choice.first + " ="), id);
                if (choice.lineOf(k) == Choice.Line.BEST) assertTrue(code[k].contains("return") && code[k].contains(choice.second), id);
            }
        }
    }
}
