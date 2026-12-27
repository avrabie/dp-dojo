package ai.almostworking.dpdojo.dp;

public class Stairs {
    static void main() {
        int n = 5;
        System.out.println("Stairs: "+" "+stairs(n));
    }

    public static int stairs(int n) {
        return stairs(n, 0);
    }

    private static int stairs(int n, int i) {
        if (n <= i) return 0;
        if (n == i+1) return 1;
        if (n == i+2) return 2;
        return stairs(n, i+1) + stairs(n, i+2);
    }
}
