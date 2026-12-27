package ai.almostworking.dpdojo.dp;

import java.util.HashMap;
import java.util.Map;

public class StairsMemoization {
    static Map<Integer, Integer> mem = new HashMap<>() {{
        put(1, 1);
        put(2, 2);
    }};

    public static void main(String[] args) {
        int n = 5;
        System.out.println("Stairs: " + " " + stairs(n));
        System.out.println("mem: " + mem);
    }

    public static int stairs(int n) {
        return stairs(n, 0);
    }

    private static int stairs(int n, int i) {
        if (n <= i) return 0;
        if (mem.containsKey(n - i)) return mem.get(n - i);
        int result = stairs(n, i + 1) + stairs(n, i + 2);
        mem.put(n - i, result);
        return result;
    }
}
