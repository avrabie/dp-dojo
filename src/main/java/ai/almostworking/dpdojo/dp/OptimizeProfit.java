package ai.almostworking.dpdojo.dp;

public class OptimizeProfit {
    public static int globalMaxProfit = 0;
    static int[] globalUsedItems;

    static void main() {
        int[] costs = {5, 9, 17, 17, 20, 24, 30};
        int[] benefits = {3, 7, 10, 13, 15, 20, 20};
        int[] used = new int[costs.length];
        int budget = 39;


        System.out.println("Optimize Profit: " + " " + optimizeProfit(costs, benefits, used, budget, 0));
        printUsedItems(costs, benefits, used);
    }

    private static void printUsedItems(int[] costs, int[] benefits, int[] used) {
        System.out.print("Used Items: ");
        for (int i = 0; i < used.length; i++) {
            if (globalUsedItems[i] == 1) {
                System.out.print("Item " + (i + 1) + " (Cost: " + costs[i] + ", Benefit: " + benefits[i] + ") ");
            }
        }
        System.out.println();
    }

    private static int optimizeProfit(int[] costs, int[] benefits, int[] used, int budget, int index) {
        if (budget >= 0 && index == costs.length) {
            compareAndRecordProfit(benefits, used);
        }
        if (budget <= 0 || index >= costs.length) return 0;

        int profitWithoutItem = optimizeProfit(costs, benefits, used, budget, index + 1);
        int profitWithItem = 0;
        if (budget >= costs[index]) {
            used[index] = 1;
            profitWithItem = benefits[index] + optimizeProfit(costs, benefits, used, budget - costs[index], index + 1);
            used[index] = 0;
        }
        return Math.max(profitWithoutItem, profitWithItem);
    }

    private static void compareAndRecordProfit(int[] benefits, int[] used) {
        int totalProfit = 0;
        for (int i = 0; i < used.length; i++) {
            if (used[i] == 1) {
                totalProfit += benefits[i];
            }
        }
        if (totalProfit > globalMaxProfit) {
            globalMaxProfit = totalProfit;
            globalUsedItems = used.clone();
        }
    }
}
