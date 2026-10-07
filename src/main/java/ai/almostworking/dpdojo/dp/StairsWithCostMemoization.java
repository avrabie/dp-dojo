package ai.almostworking.dpdojo.dp;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

public class StairsWithCostMemoization {
    static int[] cost = {0, 1, 10, 3, 10, 3, 10, 2, 2,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 0,
            3, 2, 3, 2, 3, 5, 4, 6, 4, 5,
            3, 5, 3, 5, 3, 5, 4, 6, 4, 0,
            3, 2, 3, 2, 3, 5, 4, 6, 4, 5,
            1, 2, 3, 2, 3, 5, 4, 6, 4, 0,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 5,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 6,
            3, 2, 3, 2, 3, 5, 4, 2, 6, 8,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 0,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 0,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 0,
            3, 2, 3, 2, 3, 5, 4, 2, 4, 0,
    };
    static Map<Integer, Integer> mem = new ConcurrentHashMap<>();
    static Map<Integer, Integer> bestStep = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int n = 90;
        long startTime = System.nanoTime();
        int minCost = stairs(n);
        long endTime = System.nanoTime();
        System.out.println("Stairs Cost: " + minCost);
        System.out.println("Execution time: " + (endTime - startTime) / 1_000_000.0 + " ms");
        printStepts(n);
        printCosts(n);
    }

    public static int stairs(int n) {
        return stairs(n, 0);
    }

    private static int stairs(int n, int step) {
        if (n <= step) {
            return cost[n];
        }
        if (mem.containsKey(step)) return mem.get(step);

        StepResult stepResult = IntStream
                .iterate(3, i -> i > 0, i -> --i)
//                .range(1, 4) // number of jump stairs
                .filter(j -> step + j <= n)
                .mapToObj(j -> new StepResult(j, cost[step] + stairs(n, step + j)))
//                .parallel()
                .min(Comparator.comparingInt(r -> r.cost))

                .orElseThrow();
        bestStep.put(step, stepResult.step);
        mem.put(step, stepResult.cost);
        return stepResult.cost;
    }

    private static void printStepts(int n) {
        System.out.print("Path: 0");
        int current = 0;
        while (current < n) {
            int step = bestStep.get(current);
            current += step;
            System.out.print(" -> " + current);
        }
        System.out.println();
    }

    private static void printCosts(int n) {
        int current = 0;
        System.out.print("Cost: " + cost[current]);
        while (current < n) {
            int step = bestStep.get(current);
            current += step;
            System.out.print(" -> " + cost[current]);
        }
        System.out.println();
    }

    record StepResult(int step, int cost) {
    }
}
