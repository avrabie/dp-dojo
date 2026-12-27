package ai.almostworking.dpdojo.dp;

import ai.almostworking.dpdojo.dp.OptimizeProfitDP.Item;
import ai.almostworking.dpdojo.dp.OptimizeProfitDP.Selection;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OptimizeProfitDPTest {

    private static List<Item> sample() {
        int[] costs = {5, 9, 17, 17, 20, 24, 30};
        int[] benefits = {3, 7, 10, 13, 15, 20, 20};
        List<Item> items = new java.util.ArrayList<>();
        for (int i = 0; i < costs.length; i++) items.add(new Item(i + 1, costs[i], benefits[i]));
        return items;
    }

    private static int bruteForce(List<Item> items, int budget, int idx) {
        if (idx == items.size()) return 0;
        int skip = bruteForce(items, budget, idx + 1);
        Item it = items.get(idx);
        int take = it.cost() <= budget ? it.benefit() + bruteForce(items, budget - it.cost(), idx + 1) : 0;
        return Math.max(skip, take);
    }

    @Test
    void sampleMatchesBruteForce() {
        for (int budget = 0; budget <= 60; budget++) {
            Selection s = OptimizeProfitDP.optimizeProfitDP(sample(), budget);
            assertEquals(bruteForce(sample(), budget, 0), s.totalBenefit(), "budget " + budget);
            assertTrue(s.items().stream().mapToInt(Item::cost).sum() <= budget);
            assertEquals(s.totalBenefit(), s.items().stream().mapToInt(Item::benefit).sum());
        }
    }

    @Test
    void zeroBudgetGivesEmpty() {
        Selection s = OptimizeProfitDP.optimizeProfitDP(sample(), 0);
        assertTrue(s.items().isEmpty());
        assertEquals(0, s.totalBenefit());
    }

    @Test
    void tooExpensiveItemGivesEmpty() {
        Selection s = OptimizeProfitDP.optimizeProfitDP(List.of(new Item(1, 10, 100)), 9);
        assertTrue(s.items().isEmpty());
    }

    @Test
    void eachItemTakenAtMostOnce() {
        // unbounded knapsack would take item 1 ten times (benefit 50)
        Selection s = OptimizeProfitDP.optimizeProfitDP(List.of(new Item(1, 1, 5)), 10);
        assertEquals(List.of(new Item(1, 1, 5)), s.items());
        assertEquals(5, s.totalBenefit());
        Selection sample = OptimizeProfitDP.optimizeProfitDP(sample(), 100);
        assertEquals(sample.items().size(), new HashSet<>(sample.items()).size());
    }
}
