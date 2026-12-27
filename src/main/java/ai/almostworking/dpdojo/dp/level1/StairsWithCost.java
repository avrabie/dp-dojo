package ai.almostworking.dpdojo.dp.level1;

public class StairsWithCost {
    static int[] cost = {0, 1, 3, 2, 4, 3, 1, 2, 2, 3, 2, 3, 2};

    static void main() {
        int n = 7;

        System.out.println("Stairs Cost: " + " " + stairs(n));
    }

    public static int stairs(int n) {
        return stairs(n, 0);
    }

    private static int stairs(int n, int i) {
        if (n <= i) return cost[i];
        int a = cost[i] + stairs(n, i + 1);
        int b = cost[i] + stairs(n, i + 2);
//        System.out.println(a<b?"1":"2");
        int min = Math.min(a, b);
        return min;
    }
}
