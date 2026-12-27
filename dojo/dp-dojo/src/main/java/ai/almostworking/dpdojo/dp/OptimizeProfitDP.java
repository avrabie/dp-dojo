package ai.almostworking.dpdojo.dp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OptimizeProfitDP {

    record Item(int id, int cost, int benefit) {}

    record Selection(List<Item> items, int totalBenefit) {
        static final Selection EMPTY = new Selection(List.of(), 0);

        Selection plus(Item item) {
            List<Item> newItems = new ArrayList<>(items);
            newItems.add(item);
            return new Selection(List.copyOf(newItems), totalBenefit + item.benefit());
        }
    }

    static void main() {
        int[] costs = {5, 9, 17, 17, 20, 24, 30};
        int[] benefits = {3, 7, 10, 13, 15, 20, 20};
        int budget = 39;

        List<Item> items = new ArrayList<>();
        for (int i = 0; i < costs.length; i++) {
            items.add(new Item(i + 1, costs[i], benefits[i]));
        }

        Selection best = optimizeProfitDP(items, budget);
        System.out.println("Optimize Profit (DP): " + best.totalBenefit());
        System.out.print("Used Items: ");
        for (Item item : best.items()) {
            System.out.print("Item " + item.id() + " (Cost: " + item.cost() + ", Benefit: " + item.benefit() + ") ");
        }
        System.out.println();
    }

    static Selection optimizeProfitDP(List<Item> items, int budget) {
        if (budget < 0) return Selection.EMPTY;

        List<Item> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparingInt(Item::cost));

        // dp[c] = best selection with total cost <= c, using items processed so far
        Selection[] dp = new Selection[budget + 1];
        for (int c = 0; c <= budget; c++) {
            dp[c] = Selection.EMPTY;
        }

        for (Item item : sorted) {
            if (item.cost() > budget) break; // sorted: all following items are too expensive too
            // high to low, so dp[c - cost] never already contains this item
            for (int c = budget; c >= item.cost(); c--) {
                int take = dp[c - item.cost()].totalBenefit() + item.benefit();
                if (take > dp[c].totalBenefit()) {
                    dp[c] = dp[c - item.cost()].plus(item);
                }
            }
        }
        return dp[budget];
    }
}
