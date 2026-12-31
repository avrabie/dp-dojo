package ai.almostworking.dpsite.reels;

import static ai.almostworking.dpsite.reels.Reel.line;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * One reel per level. Each method runs the real algorithm of that level on a tiny input, and records a frame whenever
 * a new answer is stored. Classes: now is the answer being worked out, read is an earlier answer it uses,
 * done is a stored answer, best is part of the final solution, and off is out of sight.
 */
public final class Reels {
    private static final int END = 4200;

    private Reels() { }

    public static Reel of(int level) {
        return switch (level) {
            case 1 -> sum(new int[] {2, 7, 9, 3, 1});
            case 2 -> grid(new int[][] {{1, 3, 1, 5, 2}, {2, 1, 4, 1, 3}, {5, 2, 1, 6, 1}, {1, 4, 2, 1, 2}});
            case 3 -> knapsack(new int[] {3, 2, 4}, new int[] {4, 3, 6}, 7);
            case 4 -> coins(new int[] {1, 4, 5}, 8);
            case 5 -> increasing(new int[] {3, 1, 4, 2, 6, 5, 8});
            case 6 -> common("STONE", "LONGEST");
            case 7 -> stocks(new int[] {2, 5, 1, 3, 8, 4});
            case 8 -> balloons(new int[] {3, 1, 5, 8});
            case 9 -> tree(new int[] {4, 9, 3, 2, 5, 6, 7});
            case 10 -> cities(new int[][] {{60, 200}, {130, 40}, {300, 70}, {390, 180}, {225, 235}});
            default -> throw new IllegalArgumentException("There is no level " + level);
        };
    }

    /** Level 1, the first variant with a choice. */
    public static Reel houseRobber() {
        return houses(new int[] {2, 7, 9, 3, 1, 5});
    }

    /** Level 2, the Dungeon Game lesson. With 7 health the knight comes down to 1, just before the room that gives 8. */
    public static Reel dungeon() {
        return dungeon(new int[][] {{-3, 3, -4, -4}, {3, -6, -3, 6}, {-5, -1, -5, 2}, {-4, 8, -2, -4}});
    }

    /**
     * Level 3, the Target Sum lesson: five 1s and the target 3. ways[i][k] is the number of ways to go on from the sum
     * 2k - i, when i numbers have a sign. Plus goes to k + 1 in the next row, and minus stays at k.
     */
    public static Reel signs() {
        int n = 5;
        int target = 3;
        Reel r = new Reel(440, 330, "A pyramid of sums. From the top, every number goes right with a plus or left with a minus. "
                + "Then the number of ways comes back from the last row to the top, and every way to the target is shown.");
        for (int sum = -n; sum <= n; sum++) r.text(238 + sum * 35, 16, "small", signed(sum));
        int[] turn = new int[n + 1];
        int[][] cell = new int[n + 1][n + 1];
        int[][] minus = new int[n][n];
        int[][] plus = new int[n][n];
        for (int i = 0; i <= n; i++) {
            double y = 26 + i * 52;
            turn[i] = r.text(18, y + 22, "small", i < n ? 1 : "end");
            for (int k = 0; k <= i; k++) {
                double x = 238 + (2 * k - i) * 35;
                if (i < n) {
                    minus[i][k] = r.path("edge off", line(x - 12, y + 36, x - 24, y + 50));
                    plus[i][k] = r.path("edge off", line(x + 12, y + 36, x + 24, y + 50));
                }
                cell[i][k] = r.box(x - 23, y, 46, 34, "cell", i == n && 2 * k - i == target ? "★" : "");
            }
        }
        int[] sign = {r.text(194, 72, "small off", "−1"), r.text(282, 72, "small off", "+1")};
        r.frame(3600, "Five 1s, and each one gets a plus or a minus. The columns say the sum so far. How many ways end at 3?");

        String[] down = {"Start with the sum 0. A plus goes to the right, and a minus goes to the left.",
                "After one number the sum is −1 or 1. The next number can again get a plus or a minus.",
                "After two numbers. Plus then minus, or minus then plus: both come to 0.",
                "After three numbers the sum can be 3 already. But two numbers are left, and they need a sign too.",
                "After four numbers. Only one number is left.",
                "No numbers are left. Now every place can answer: is my sum 3?"};
        for (int i = 0; i <= n; i++) {
            r.only("now", Arrays.copyOf(cell[i], i + 1));
            for (int k = 0; k <= i; k++) {
                if (i < n || 2 * k - i != target) r.write(cell[i][k], "?");
                if (i < n) {
                    r.remove(minus[i][k], "off");
                    r.remove(plus[i][k], "off");
                }
            }
            if (i == 0) for (int s : sign) r.remove(s, "off");
            r.frame(i == 3 ? 3400 : 2800, down[i]);
        }

        int[][] ways = new int[n + 1][n + 1];
        r.only("now");
        for (int k = 0; k <= n; k++) {
            ways[n][k] = 2 * k - n == target ? 1 : 0;
            r.write(cell[n][k], ways[n][k]);
            r.add(cell[n][k], "done");
        }
        r.frame(3200, "The 3 is right, and that is 1 way. All other sums are wrong, and that is 0 ways.");
        for (int i = n - 1; i >= 0; i--) {
            for (int k = i; k >= 0; k--) {
                ways[i][k] = ways[i + 1][k + 1] + ways[i + 1][k];
                r.only("now", cell[i][k]);
                r.only("read", cell[i + 1][k + 1], cell[i + 1][k]);
                r.only("used", plus[i][k], minus[i][k]);
                r.write(cell[i][k], ways[i][k]);
                r.add(cell[i][k], "done");
                r.frame(ways[i][k] == 0 ? 1500 : 2300, "The sum is " + signed(2 * k - i) + ". A plus leads to " + ways(ways[i + 1][k + 1]) + ", a minus leads to " + ways(ways[i + 1][k])
                        + ". Together: " + ways[i][k] + ".");
            }
        }

        r.only("used");
        int shown = 0;
        for (int signs = 0; signs < 1 << n; signs++) {
            if (2 * Integer.bitCount(signs) - n != target) continue;
            List<Integer> best = new ArrayList<>(List.of(cell[0][0]));
            StringBuilder sum = new StringBuilder();
            int k = 0;
            for (int i = 0; i < n; i++) {
                boolean up = (signs >> i & 1) == 1;
                best.add(up ? plus[i][k] : minus[i][k]);
                if (up) k++;
                best.add(cell[i + 1][k]);
                r.write(turn[i], up ? "+1" : "−1");
                sum.append(up ? i == 0 ? "1" : " + 1" : i == 0 ? "−1" : " − 1");
            }
            r.only("now");
            r.only("read");
            r.only("best", best.stream().mapToInt(x -> x).toArray());
            r.frame(1900, "Way " + ++shown + ": " + sum + " = " + target + ".");
        }
        r.only("best", cell[0][0]);
        for (int i = 0; i < n; i++) r.write(turn[i], 1);
        r.frame(END, "There are " + ways[0][0] + " ways, and the first place knew it.");
        return r;
    }

    private static String signed(int number) {
        return ("" + number).replace('-', '−');
    }

    private static String ways(int n) {
        return n == 1 ? "1 way" : n + " ways";
    }

    /** Level 1. rest[i] is the sum of the numbers from i to the end. The questions go out first, then the answers come back. */
    static Reel sum(int[] nums) {
        int n = nums.length;
        Reel r = new Reel(440, 210, "A row of numbers. Each cell waits for the sum of the rest, and then adds its own number.");
        int[] number = new int[n];
        int[] cell = new int[n + 1];
        int[] arrow = new int[n];
        for (int i = 0; i <= n; i++) {
            double x = 26 + i * 66;
            if (i < n) number[i] = r.box(x, 20, 58, 46, "cell", nums[i]);
            else r.text(x + 29, 48, "small", "the end");
            cell[i] = r.box(x, 134, 58, 46, "cell", "");
        }
        for (int i = 0; i < n; i++) arrow[i] = r.path("arrow off", "");
        r.frame(1200, "Add up all numbers. Each cell takes one, and asks the next cell for the rest.");
        for (int i = 0; i < n; i++) {
            r.only("now", number[i], cell[i]);
            r.write(cell[i], nums[i] + "+?");
            double x = 55 + i * 66;
            showArrow(r, arrow[i], true, x, 134, x + 62, 134, 16);
            r.frame(800, "Take " + nums[i] + ". What is the sum of the rest?");
        }
        int[] rest = new int[n + 1];
        r.only("now", cell[n]);
        r.write(cell[n], 0);
        r.add(cell[n], "done");
        r.frame(1500, "No numbers are left, so the answer is 0. Now the answers come back.");
        for (int i = n - 1; i >= 0; i--) {
            rest[i] = nums[i] + rest[i + 1];
            r.only("now", number[i], cell[i]);
            r.only("read", cell[i + 1]);
            double x = 55 + i * 66;
            showArrow(r, arrow[i], true, x + 66, 134, x + 4, 134, -16);
            r.write(cell[i], rest[i]);
            r.add(cell[i], "done");
            r.frame(1300, "This number and the rest: " + nums[i] + " + " + rest[i + 1] + " = " + rest[i] + ".");
            r.add(arrow[i], "off");
        }
        clear(r, arrow);
        r.add(cell[0], "best");
        r.frame(END, "The sum of all numbers is " + rest[0] + ".");
        return r;
    }

    /** best[i] is the most money from house i to the end of the street. */
    static Reel houses(int[] money) {
        int n = money.length;
        Reel r = new Reel(440, 250, "A row of houses. The best total from each house on uses only the two totals after it.");
        int[] house = new int[n];
        int[] cell = new int[n];
        for (int i = 0; i < n; i++) {
            double x = 26 + i * 66;
            r.path("roof", line(x - 5, 66, x + 29, 32, x + 63, 66) + "Z");
            house[i] = r.box(x, 66, 58, 54, "house", money[i]);
            cell[i] = r.box(x, 178, 58, 42, "cell", "");
        }
        int a1 = r.path("arrow off", "");
        int a2 = r.path("arrow off", "");
        r.frame(1100, "To rob, or not to rob? Never two neighbours.");

        int[] best = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            int skip = i + 1 < n ? best[i + 1] : 0;
            int rest = i + 2 < n ? best[i + 2] : 0;
            int rob = money[i] + rest;
            best[i] = Math.max(skip, rob);
            double x = 55 + i * 66;
            showArrow(r, a1, i + 1 < n, x + 66, 178, x + 8, 178, -14);
            showArrow(r, a2, i + 2 < n, x + 132, 178, x, 178, -22);
            r.only("now", cell[i], house[i]);
            r.only("read", i + 2 < n ? new int[] {cell[i + 1], cell[i + 2]} : i + 1 < n ? new int[] {cell[i + 1]} : new int[0]);
            r.write(cell[i], best[i]);
            r.add(cell[i], "done");
            r.frame(1500, i == n - 1 ? "The last house: take its " + money[i] + "."
                    : "Not to rob: " + skip + ". To rob: " + money[i] + " + " + rest + ". Best: " + best[i] + ".");
        }
        clear(r, a1, a2);
        List<String> robbed = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (best[i] == (i + 1 < n ? best[i + 1] : 0)) continue;
            r.add(house[i], "best");
            robbed.add("" + money[i]);
            i++;
        }
        r.add(cell[0], "best");
        r.frame(END, "The best plan robs " + list(robbed) + ". Together that is " + best[0] + ".");
        return r;
    }

    /** Level 2. best[y][x] is the cheapest way from that cell to the goal. */
    static Reel grid(int[][] cost) {
        int m = cost.length;
        int n = cost[0].length;
        Reel r = new Reel(440, 270, "A grid of prices. Each cell keeps the cheapest way from there to the goal, down or right.");
        int[][] cell = new int[m][n];
        for (int y = 0; y < m; y++) for (int x = 0; x < n; x++) cell[y][x] = r.box(50 + x * 69, 9 + y * 64, 63, 58, "cell price", cost[y][x]);
        r.frame(1400, "Every cell has a price. Walk from the top left to the bottom right, only down or right.");

        int[][] best = new int[m][n];
        for (int y = m - 1; y >= 0; y--) {
            for (int x = n - 1; x >= 0; x--) {
                boolean canDown = y + 1 < m;
                boolean canRight = x + 1 < n;
                int down = canDown ? best[y + 1][x] : Integer.MAX_VALUE;
                int right = canRight ? best[y][x + 1] : Integer.MAX_VALUE;
                boolean goal = !canDown && !canRight;
                best[y][x] = cost[y][x] + (goal ? 0 : Math.min(down, right));
                r.only("now", cell[y][x]);
                r.only("read", canDown && canRight ? new int[] {cell[y + 1][x], cell[y][x + 1]}
                        : canDown ? new int[] {cell[y + 1][x]} : canRight ? new int[] {cell[y][x + 1]} : new int[0]);
                r.remove(cell[y][x], "price");
                r.add(cell[y][x], "done");
                r.write(cell[y][x], best[y][x]);
                r.frame(canDown ? 640 : 520, goal ? "The goal costs " + cost[y][x] + "."
                        : canDown && canRight ? "Down " + down + ", right " + right + ". Take " + Math.min(down, right) + " and add " + cost[y][x] + "."
                        : "Only one way to go: " + Math.min(down, right) + " + " + cost[y][x] + ".");
            }
        }
        clear(r);
        int y = 0;
        int x = 0;
        while (true) {
            r.add(cell[y][x], "best");
            if (y == m - 1 && x == n - 1) break;
            if (x == n - 1 || y < m - 1 && best[y + 1][x] < best[y][x + 1]) y++;
            else x++;
            r.frame(130, "Now walk, always to the cheaper neighbour.");
        }
        r.frame(END, "The cheapest walk costs " + best[0][0] + ".");
        return r;
    }

    /** need[y][x] is the smallest health at the door of a room that is enough for the way to the princess. */
    static Reel dungeon(int[][] room) {
        int m = room.length;
        int n = room[0].length;
        Reel r = new Reel(440, 300, "A dungeon with 4 rows and 4 columns. From the princess back to the start, every room says how much health "
                + "the knight needs at its door. Then the knight walks, and a bar shows the health.");
        int[][] cell = new int[m][n];
        int[][] change = new int[m][n];
        for (int y = 0; y < m; y++) {
            for (int x = 0; x < n; x++) {
                cell[y][x] = r.box(14 + x * 78, 26 + y * 62, 72, 56, "cell room", "");
                change[y][x] = r.text(31 + x * 78, 43 + y * 62, "small", (room[y][x] > 0 ? "+" : "") + room[y][x]);
            }
        }
        r.text(50, 17, "small", "knight");
        r.text(50 + (n - 1) * 78, 288, "small", "princess");
        int[] panel = {r.text(385, 43, "small off", "health"), r.box(350, 54, 70, 46, "cell done off", ""), r.path("health off", "")};
        r.frame(3600, "Every room gives or takes health. At 0 the knight is dead. How much is just enough at the start?");

        int[][] need = new int[m][n];
        for (int y = m - 1; y >= 0; y--) {
            for (int x = n - 1; x >= 0; x--) {
                boolean canDown = y + 1 < m;
                boolean canRight = x + 1 < n;
                int down = canDown ? need[y + 1][x] : Integer.MAX_VALUE;
                int right = canRight ? need[y][x + 1] : Integer.MAX_VALUE;
                boolean goal = !canDown && !canRight;
                int after = goal ? 1 : Math.min(down, right);
                need[y][x] = Math.max(1, after - room[y][x]);
                r.only("now", cell[y][x], change[y][x]);
                r.only("read", canDown && canRight ? new int[] {cell[y + 1][x], change[y + 1][x], cell[y][x + 1], change[y][x + 1]}
                        : canDown ? new int[] {cell[y + 1][x], change[y + 1][x]}
                        : canRight ? new int[] {cell[y][x + 1], change[y][x + 1]} : new int[0]);
                r.add(cell[y][x], "done");
                r.write(cell[y][x], need[y][x]);
                String ways = goal ? "Start at the princess. After her room, 1 must be left. "
                        : canDown && canRight ? "Down needs " + down + ", right needs " + right + ". Choose " + after + ". "
                        : "You can only go " + (canDown ? "down" : "right") + ", and that needs " + after + ". ";
                String sum = room[y][x] < 0 ? "This room takes " + -room[y][x] + ": " + after + " + " + -room[y][x] + " = " + need[y][x] + "."
                        : "This room gives " + room[y][x] + ": " + after + " - " + room[y][x]
                        + (after - room[y][x] < 1 ? " is less than 1, but you need at least 1." : " = " + need[y][x] + ".");
                r.frame(goal ? 3600 : canDown && canRight ? 2800 : 2400, ways + sum);
            }
        }

        clear(r);
        int start = need[0][0];
        for (int shape : panel) r.remove(shape, "off");
        health(r, panel, start);
        r.frame(3000, "Now every door says what you need there. The first door says " + start + ". Is that really enough?");
        walk(r, room, need, cell, change, panel, start);
        r.frame(3000, "The knight is alive, so " + start + " is enough. But is " + (start - 1) + " enough too?");
        for (int[] row : cell) for (int c : row) r.remove(c, "best");
        for (int[] row : change) for (int c : row) r.remove(c, "best");
        walk(r, room, need, cell, change, panel, start - 1);
        r.frame(3000, "The knight is dead. Every other walk needs even more at the start.");

        clear(r);
        health(r, panel, start);
        int y = 0;
        int x = 0;
        while (true) {
            r.add(cell[y][x], "best");
            r.add(change[y][x], "best");
            if (y == m - 1 && x == n - 1) break;
            if (goesDown(need, y, x)) y++;
            else x++;
        }
        r.frame(END, "So " + start + " is the smallest health to start with, and the first door knew it.");
        return r;
    }

    /** The knight walks to the princess, always to the door that needs less, or until the health is gone. */
    private static void walk(Reel r, int[][] room, int[][] need, int[][] cell, int[][] change, int[] panel, int health) {
        int y = 0;
        int x = 0;
        while (true) {
            int before = health;
            health += room[y][x];
            r.only("now", cell[y][x], change[y][x]);
            health(r, panel, health);
            String sum = before + (room[y][x] < 0 ? " - " : " + ") + Math.abs(room[y][x]) + " = " + health + ". ";
            boolean goal = y == room.length - 1 && x == room[0].length - 1;
            boolean down = !goal && goesDown(need, y, x);
            r.frame(1900, sum + (health < 1 ? "No health is left." : goal ? "The knight is with the princess."
                    : (health == 1 ? "That was close! " : "") + "Next, go " + (down ? "down" : "right") + ". That door needs " + (down ? need[y + 1][x] : need[y][x + 1]) + "."));
            if (health < 1 || goal) return;
            r.add(cell[y][x], "best");
            r.add(change[y][x], "best");
            if (down) y++;
            else x++;
        }
    }

    private static boolean goesDown(int[][] need, int y, int x) {
        return x == need[0].length - 1 || y < need.length - 1 && need[y + 1][x] < need[y][x + 1];
    }

    /** The number in the panel, and one block in the bar for every point of health. */
    private static void health(Reel r, int[] panel, int health) {
        r.write(panel[1], health);
        r.draw(panel[2], health < 1 ? "" : line(385, 268, 385, 268 - health * 16 + 3));
    }

    /** Level 3. best[i][w] is the most value from item i on, in a bag with room for w kilos. */
    static Reel knapsack(int[] weight, int[] value, int capacity) {
        int n = weight.length;
        Reel r = new Reel(440, 250, "A bag with limited room. For every item and every amount of room, skip the item or take it.");
        int[][] cell = new int[n + 1][capacity + 1];
        int[] item = new int[n];
        for (int w = 0; w <= capacity; w++) r.text(120 + w * 39, 22, "small", w == capacity ? w + " kg" : w);
        for (int i = 0; i <= n; i++) {
            if (i < n) item[i] = r.box(8, 34 + i * 52, 84, 44, "item", weight[i] + " kg, " + value[i]);
            else r.text(50, 58 + n * 52, "small", "no items");
            for (int w = 0; w <= capacity; w++) cell[i][w] = r.box(102 + w * 39, 34 + i * 52, 36, 44, i == n ? "cell done" : "cell", i == n ? "0" : "");
        }
        r.frame(1300, "Each item fits once. Which ones give the most value in " + capacity + " kilos?");

        int[][] best = new int[n + 1][capacity + 1];
        for (int i = n - 1; i >= 0; i--) {
            for (int w = 0; w <= capacity; w++) {
                int skip = best[i + 1][w];
                boolean fits = w >= weight[i];
                int rest = fits ? best[i + 1][w - weight[i]] : 0;
                best[i][w] = fits ? Math.max(skip, value[i] + rest) : skip;
                r.only("now", item[i], cell[i][w]);
                r.only("read", fits ? new int[] {cell[i + 1][w], cell[i + 1][w - weight[i]]} : new int[] {cell[i + 1][w]});
                r.write(cell[i][w], best[i][w]);
                r.add(cell[i][w], "done");
                r.frame(fits ? 620 : 260, fits ? "Room for " + w + " kg: skip it for " + skip + ", or take it for " + value[i] + " + " + rest + "."
                        : "Room for " + w + " kg: the item is too heavy, so keep " + skip + ".");
            }
        }
        clear(r);
        int w = capacity;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            r.add(cell[i][w], "best");
            if (best[i][w] != best[i + 1][w]) {
                r.add(item[i], "best");
                taken.add(weight[i] + " kg");
                w -= weight[i];
            }
        }
        r.frame(END, "Take the items of " + list(taken) + ". Their value is " + best[0][capacity] + ".");
        return r;
    }

    /** Level 4. fewest[s] is the smallest number of coins that make s. */
    static Reel coins(int[] coins, int amount) {
        Reel r = new Reel(440, 250, "Coins that you can use again and again. Every amount looks back by the size of each coin.");
        int[] coin = new int[coins.length];
        for (int k = 0; k < coins.length; k++) coin[k] = r.circle(220 + (k - (coins.length - 1) / 2.0) * 74, 44, 29, "coin", coins[k]);
        double step = 412.0 / (amount + 1);
        int[] cell = new int[amount + 1];
        for (int s = 0; s <= amount; s++) {
            cell[s] = r.box(14 + s * step, 168, step - 5, 44, "cell", "");
            r.text(14 + s * step + (step - 5) / 2, 234, "small", s);
        }
        int[] arrows = new int[coins.length];
        for (int k = 0; k < coins.length; k++) arrows[k] = r.path("arrow off", "");
        r.frame(1300, "Pay " + amount + " with as few coins as you can. Every coin can be used again.");

        int[] fewest = new int[amount + 1];
        int[] last = new int[amount + 1];
        Arrays.fill(fewest, Integer.MAX_VALUE);
        fewest[0] = 0;
        for (int s = 0; s <= amount; s++) {
            List<Integer> read = new ArrayList<>();
            List<String> values = new ArrayList<>();
            for (int k = 0; k < coins.length; k++) {
                boolean fits = s >= coins[k];
                double x = 14 + s * step + (step - 5) / 2;
                showArrow(r, arrows[k], fits, x - coins[k] * step, 168, x, 168, 4 + coins[k] * 5);
                if (!fits) continue;
                read.add(cell[s - coins[k]]);
                values.add("" + fewest[s - coins[k]]);
                if (fewest[s - coins[k]] + 1 < fewest[s]) {
                    fewest[s] = fewest[s - coins[k]] + 1;
                    last[s] = k;
                }
            }
            r.only("now", cell[s]);
            r.only("read", read.stream().mapToInt(x -> x).toArray());
            r.write(cell[s], fewest[s]);
            r.add(cell[s], "done");
            r.frame(s == 0 ? 700 : 1300, s == 0 ? "To pay 0 you need 0 coins."
                    : "To pay " + s + ", look back by each coin and find " + list(values) + ". Best: " + fewest[s] + ".");
        }
        clear(r, arrows);
        List<String> used = new ArrayList<>();
        int a = 0;
        for (int s = amount; s > 0; s -= coins[last[s]]) {
            double x = 14 + s * step + (step - 5) / 2;
            int size = coins[last[s]];
            if (a < arrows.length) showArrow(r, arrows[a++], true, x, 168, x - size * step, 168, -(4 + size * 5));
            r.add(cell[s], "best");
            r.add(coin[last[s]], "best");
            used.add("" + size);
        }
        r.add(cell[0], "best");
        r.frame(END, "Pay " + amount + " with " + list(used) + ". Taking the largest coin first would need more.");
        return r;
    }

    /** Level 5. length[i] is the longest chain that starts at i. */
    static Reel increasing(int[] a) {
        int n = a.length;
        Reel r = new Reel(440, 250, "Bars of different heights. Each bar looks ahead at every taller bar and joins the longest chain.");
        int[] bar = new int[n];
        int[] cell = new int[n];
        for (int i = 0; i < n; i++) {
            double h = 18 + a[i] * 16;
            bar[i] = r.box(18 + i * 59, 180 - h, 50, h, "bar", a[i]);
            cell[i] = r.box(18 + i * 59, 196, 50, 40, "cell", "");
        }
        int arrow = r.path("arrow off", "");
        r.frame(1200, "Find the longest chain that keeps growing. You may leave bars out.");

        int[] length = new int[n];
        int[] next = new int[n];
        int start = n - 1;
        for (int i = n - 1; i >= 0; i--) {
            length[i] = 1;
            next[i] = -1;
            List<Integer> read = new ArrayList<>();
            for (int j = i + 1; j < n; j++) {
                if (a[j] <= a[i]) continue;
                read.add(cell[j]);
                read.add(bar[j]);
                if (length[j] + 1 > length[i]) {
                    length[i] = length[j] + 1;
                    next[i] = j;
                }
            }
            if (length[i] > length[start]) start = i;
            r.only("now", cell[i], bar[i]);
            r.only("read", read.stream().mapToInt(x -> x).toArray());
            showArrow(r, arrow, next[i] >= 0, 43 + next[i] * 59, 180 - 22 - a[Math.max(0, next[i])] * 16, 43 + i * 59, 180 - 22 - a[i] * 16, 12);
            r.write(cell[i], length[i]);
            r.add(cell[i], "done");
            r.frame(1500, next[i] < 0 ? "Nothing after " + a[i] + " is taller, so its chain is 1 long."
                    : a[i] + " looks ahead at every taller bar. The best is " + a[next[i]] + ", so " + length[next[i]] + " + 1 = " + length[i] + ".");
        }
        clear(r, arrow);
        List<String> chain = new ArrayList<>();
        for (int i = start; i >= 0; i = next[i]) {
            r.add(bar[i], "best");
            r.add(cell[i], "best");
            chain.add("" + a[i]);
        }
        r.frame(END, "The longest chain is " + list(chain) + ".");
        return r;
    }

    /** Level 6. best[i][j] is the longest text that a from letter i on and b from letter j on share, in order. */
    static Reel common(String a, String b) {
        int m = a.length();
        int n = b.length();
        Reel r = new Reel(440, 270, "Two words, one along each side of a table. Equal letters add 1 to the answer for the rest of both words.");
        int[] left = new int[m];
        int[] top = new int[n];
        int[][] cell = new int[m][n];
        for (int j = 0; j < n; j++) top[j] = r.text(88 + j * 52, 26, "letter", b.charAt(j));
        for (int i = 0; i < m; i++) {
            left[i] = r.text(34, 64 + i * 46, "letter", a.charAt(i));
            for (int j = 0; j < n; j++) cell[i][j] = r.box(64 + j * 52, 38 + i * 46, 48, 41, "cell", "");
        }
        r.frame(1200, "Which letters do " + a + " and " + b + " share, in the same order?");

        int[][] best = new int[m + 1][n + 1];
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                boolean same = a.charAt(i) == b.charAt(j);
                best[i][j] = same ? 1 + best[i + 1][j + 1] : Math.max(best[i + 1][j], best[i][j + 1]);
                List<Integer> read = new ArrayList<>();
                if (same && i + 1 < m && j + 1 < n) read.add(cell[i + 1][j + 1]);
                if (!same && i + 1 < m) read.add(cell[i + 1][j]);
                if (!same && j + 1 < n) read.add(cell[i][j + 1]);
                r.only("now", cell[i][j], left[i], top[j]);
                r.only("read", read.stream().mapToInt(x -> x).toArray());
                r.write(cell[i][j], best[i][j]);
                r.add(cell[i][j], same ? "same" : "done");
                r.frame(same ? 1000 : 270, same ? "Both have " + a.charAt(i) + ": 1 + " + best[i + 1][j + 1] + " for the rest of both words."
                        : a.charAt(i) + " and " + b.charAt(j) + " are different: skip one of them, and keep the better answer, " + best[i][j] + ".");
            }
        }
        clear(r);
        StringBuilder shared = new StringBuilder();
        int i = 0;
        int j = 0;
        while (i < m && j < n) {
            if (a.charAt(i) == b.charAt(j)) {
                for (int s : new int[] {cell[i][j], left[i], top[j]}) r.add(s, "best");
                shared.append(a.charAt(i));
                i++;
                j++;
            } else if (best[i + 1][j] >= best[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
        r.frame(END, "They share " + shared + ", which is " + best[0][0] + " letters long.");
        return r;
    }

    /** Level 7. best[mode][day] is the most money at the end of the day in that mode. */
    static Reel stocks(int[] price) {
        int n = price.length;
        String[] names = {"own", "sold", "free"};
        // allowed[to] lists the modes of yesterday from which you can get there
        int[][] allowed = {{0, 2}, {0}, {2, 1}};
        Reel r = new Reel(440, 290, "Three modes per day: own a share, just sold, or free to buy. Only some moves between them are allowed.");
        double step = 372.0 / n;
        double[] rows = {112, 182, 252};
        int[] tag = new int[n];
        int[][][] edge = new int[n][3][3];
        for (int d = 1; d < n; d++) {
            for (int to = 0; to < 3; to++) {
                for (int from : allowed[to]) edge[d][to][from] = r.path("edge", line(x(d - 1, step), rows[from], x(d, step), rows[to]));
            }
        }
        for (int m = 0; m < 3; m++) r.text(28, rows[m] + 5, "small", names[m]);
        r.text(28, 41, "small", "price");
        int[][] node = new int[n][3];
        for (int d = 0; d < n; d++) {
            tag[d] = r.box(x(d, step) - 21, 16, 42, 38, "price-tag", price[d]);
            for (int m = 0; m < 3; m++) node[d][m] = r.circle(x(d, step), rows[m], 21, "cell", "");
        }
        r.frame(1500, "Buy and sell a share. After you sell, you must wait one day before you buy again.");

        int no = Integer.MIN_VALUE / 2;
        int[][] best = new int[n][3];
        int[][] from = new int[n][3];
        for (int d = 0; d < n; d++) {
            List<Integer> on = new ArrayList<>();
            for (int to = 0; to < 3; to++) {
                best[d][to] = no;
                if (d == 0) {
                    best[0][to] = to == 0 ? -price[0] : to == 2 ? 0 : no;
                } else {
                    for (int f : allowed[to]) {
                        int v = best[d - 1][f] + (to == 0 && f == 2 ? -price[d] : to == 1 ? price[d] : 0);
                        if (v > best[d][to] && best[d - 1][f] > no / 2) {
                            best[d][to] = v;
                            from[d][to] = f;
                        }
                    }
                    if (best[d][to] > no / 2) on.add(edge[d][to][from[d][to]]);
                }
                r.write(node[d][to], best[d][to] > no / 2 ? best[d][to] : "–");
                r.add(node[d][to], "done");
            }
            r.only("now", node[d][0], node[d][1], node[d][2], tag[d]);
            r.only("used", on.stream().mapToInt(x -> x).toArray());
            if (d > 0) r.only("read", node[d - 1][0], node[d - 1][1], node[d - 1][2]);
            r.frame(1700, d == 0 ? "Day 1: buy for " + price[0] + ", or stay free."
                    : "Day " + (d + 1) + ": each mode takes the best move that is allowed. If you sell now, you have " + best[d][1] + ".");
        }
        clear(r);
        r.only("used");
        int m = best[n - 1][1] > best[n - 1][2] ? 1 : 2;
        int answer = best[n - 1][m];
        List<String> deals = new ArrayList<>();
        for (int d = n - 1; d >= 0; d--) {
            r.add(node[d][m], "best");
            int f = from[d][m];
            boolean bought = m == 0 && (d == 0 || f == 2);
            if (bought || m == 1) {
                r.add(tag[d], "best");
                deals.add(0, (bought ? "buy at " : "sell at ") + price[d]);
            }
            if (d > 0) r.add(edge[d][m][f], "best");
            m = f;
        }
        r.frame(END, capital(String.join(", ", deals)) + ". You earn " + answer + ".");
        return r;
    }

    private static double x(int day, double step) {
        return 62 + (day + .5) * step;
    }

    /** Level 8. best[i][j] is the most coins from bursting everything strictly between i and j. */
    static Reel balloons(int[] nums) {
        int n = nums.length;
        int[] a = new int[n + 2];
        a[0] = a[n + 1] = 1;
        System.arraycopy(nums, 0, a, 1, n);
        Reel r = new Reel(440, 300, "A row of balloons, and a pyramid of answers above it. Short ranges are solved first, long ranges use them.");
        double step = 88;
        int[][] cell = new int[n + 2][n + 2];
        for (int len = n; len >= 1; len--) {
            for (int i = 0; i + len <= n; i++) {
                cell[i][i + len + 1] = r.box(44 + (i + (len - 1) / 2.0) * step + 6, 196 - len * 46, step - 12, 40, "cell", "");
            }
        }
        int[] balloon = new int[n + 2];
        for (int k = 1; k <= n; k++) {
            double x = 44 + (k - .5) * step;
            r.path("string", "M" + Reel.n(x) + " 256q6 14 0 30");
            balloon[k] = r.circle(x, 230, 27, "balloon b" + k, a[k]);
        }
        r.frame(1500, "A balloon pays its number times its two neighbours. In which order do you burst them?");

        int[][] best = new int[n + 2][n + 2];
        int[][] lastOne = new int[n + 2][n + 2];
        for (int len = 2; len <= n + 1; len++) {
            for (int i = 0; i + len <= n + 1; i++) {
                int j = i + len;
                for (int k = i + 1; k < j; k++) {
                    int coins = best[i][k] + a[i] * a[k] * a[j] + best[k][j];
                    if (coins > best[i][j]) {
                        best[i][j] = coins;
                        lastOne[i][j] = k;
                    }
                }
                int k = lastOne[i][j];
                List<Integer> read = new ArrayList<>();
                if (k - i > 1) read.add(cell[i][k]);
                if (j - k > 1) read.add(cell[k][j]);
                r.only("now", cell[i][j]);
                r.only("inside", Arrays.copyOfRange(balloon, i + 1, j));
                r.only("last", balloon[k]);
                r.only("read", read.stream().mapToInt(x -> x).toArray());
                r.write(cell[i][j], best[i][j]);
                r.add(cell[i][j], "done");
                r.frame(len == 2 ? 1000 : 1700, len == 2 ? "Only " + a[k] + " is left between " + a[i] + " and " + a[j] + ": " + a[i] + " × " + a[k] + " × " + a[j] + " = " + best[i][j] + "."
                        : "Burst " + a[k] + " last here. The parts beside it are already solved. Best: " + best[i][j] + ".");
            }
        }
        clear(r);
        r.only("inside");
        r.only("last");
        List<Integer> order = new ArrayList<>();
        order(lastOne, 0, n + 1, order);
        r.add(cell[0][n + 1], "best");
        List<String> said = new ArrayList<>();
        for (int k : order) {
            r.add(balloon[k], "burst");
            said.add("" + a[k]);
            r.frame(550, "Burst " + list(said) + ".");
        }
        r.frame(END, "In the order " + list(said) + " you get " + best[0][n + 1] + " coins.");
        return r;
    }

    private static void order(int[][] lastOne, int i, int j, List<Integer> order) {
        if (j - i < 2) return;
        order(lastOne, i, lastOne[i][j], order);
        order(lastOne, lastOne[i][j], j, order);
        order.add(lastOne[i][j]);
    }

    /** Level 9. Every node reports two numbers: the best without it, and the best with it. The tree is full, in heap order. */
    static Reel tree(int[] value) {
        int n = value.length;
        Reel r = new Reel(440, 290, "A tree. Each node waits for its children, then reports the best with it and without it.");
        double[] xs = {220, 118, 322, 62, 174, 266, 378};
        double[] ys = {40, 128, 128, 216, 216, 216, 216};
        for (int k = 1; k < n; k++) r.path("branch", line(xs[(k - 1) / 2], ys[(k - 1) / 2], xs[k], ys[k]));
        int[] node = new int[n];
        int[] without = new int[n];
        int[] with = new int[n];
        for (int k = 0; k < n; k++) node[k] = r.circle(xs[k], ys[k], 25, "node", value[k]);
        for (int k = 0; k < n; k++) {
            boolean leaf = 2 * k + 1 >= n;
            without[k] = r.text(xs[k] + (leaf ? 0 : 62), ys[k] + (leaf ? 43 : -3), "small report", "");
            with[k] = r.text(xs[k] + (leaf ? 0 : 62), ys[k] + (leaf ? 59 : 14), "small report", "");
        }
        r.frame(1400, "Take the most value, but never a node together with its child.");

        int[] skip = new int[n];
        int[] take = new int[n];
        // Children come after their parent in heap order, so going backwards solves them first.
        for (int k = n - 1; k >= 0; k--) {
            int left = 2 * k + 1;
            int right = 2 * k + 2;
            boolean leaf = left >= n;
            skip[k] = leaf ? 0 : Math.max(skip[left], take[left]) + Math.max(skip[right], take[right]);
            take[k] = value[k] + (leaf ? 0 : skip[left] + skip[right]);
            r.only("now", node[k]);
            r.only("read", leaf ? new int[0] : new int[] {node[left], node[right]});
            r.write(without[k], "skip " + skip[k]);
            r.write(with[k], "take " + take[k]);
            r.add(node[k], "done");
            r.frame(leaf ? 800 : 2100, leaf ? "A leaf has no children: skip it for 0, or take " + value[k] + "."
                    : "Skip it and take the best of both children: " + skip[k] + ". Take it and skip them: " + take[k] + ".");
        }
        clear(r);
        List<String> taken = new ArrayList<>();
        choose(0, true, value, skip, take, node, r, taken);
        r.frame(END, "Take " + list(taken) + ". Together that is " + Math.max(skip[0], take[0]) + ".");
        return r;
    }

    private static void choose(int k, boolean may, int[] value, int[] skip, int[] take, int[] node, Reel r, List<String> taken) {
        if (k >= value.length) return;
        boolean chosen = may && take[k] > skip[k];
        if (chosen) {
            r.add(node[k], "best");
            taken.add("" + value[k]);
        }
        choose(2 * k + 1, !chosen, value, skip, take, node, r, taken);
        choose(2 * k + 2, !chosen, value, skip, take, node, r, taken);
    }

    /** Level 10. best[mask][last] is the shortest route from city 0 through exactly the cities in mask, ending at last. */
    static Reel cities(int[][] at) {
        int n = at.length;
        Reel r = new Reel(440, 330, "Five cities. The set of visited cities is a row of five switches, stored in one number.");
        int[][] road = new int[n][n];
        for (int a = 0; a < n; a++) {
            for (int b = a + 1; b < n; b++) road[a][b] = road[b][a] = r.path("road", line(at[a][0], at[a][1], at[b][0], at[b][1]));
        }
        int[] city = new int[n];
        int[] bit = new int[n];
        for (int k = 0; k < n; k++) city[k] = r.circle(at[k][0], at[k][1], 23, "city", (char) ('A' + k));
        for (int k = 0; k < n; k++) bit[k] = r.box(108 + k * 46, 280, 42, 40, "cell", 0);

        int full = (1 << n) - 1;
        double inf = Double.MAX_VALUE / 4;
        double[][] best = new double[full + 1][n];
        int[][] from = new int[full + 1][n];
        for (double[] row : best) Arrays.fill(row, inf);
        best[1][0] = 0;
        for (int mask = 1; mask <= full; mask++) {
            for (int last = 0; last < n; last++) {
                if (best[mask][last] >= inf) continue;
                for (int next = 0; next < n; next++) {
                    if ((mask & 1 << next) != 0) continue;
                    double d = best[mask][last] + distance(at, last, next);
                    if (d < best[mask | 1 << next][next]) {
                        best[mask | 1 << next][next] = d;
                        from[mask | 1 << next][next] = last;
                    }
                }
            }
        }
        int end = 1;
        for (int k = 1; k < n; k++) if (best[full][k] + distance(at, k, 0) < best[full][end] + distance(at, end, 0)) end = k;
        int[] route = new int[n];
        for (int mask = full, k = n - 1, c = end; k >= 0; k--) {
            route[k] = c;
            int before = from[mask][c];
            mask ^= 1 << c;
            c = before;
        }

        r.frame(1700, "Visit every city once and come home. What must you remember on the way?");
        int mask = 0;
        for (int k = 0; k < n; k++) {
            mask |= 1 << route[k];
            r.only("now", city[route[k]], bit[route[k]]);
            r.add(city[route[k]], "seen");
            r.add(bit[route[k]], "seen");
            r.write(bit[route[k]], 1);
            if (k > 0) r.add(road[route[k - 1]][route[k]], "best");
            r.frame(1700, k == 0 ? "Start in A. One switch per city says where you have been."
                    : "In " + (char) ('A' + route[k]) + " now. Only the set and the last city matter, not the order.");
        }
        clear(r);
        r.add(road[route[n - 1]][route[0]], "best");
        long total = Math.round(best[full][end] + distance(at, end, 0));
        r.frame(END, "The shortest round trip is " + total + " long. All switches on is the number " + mask + ".");
        return r;
    }

    private static double distance(int[][] at, int a, int b) {
        return Math.hypot(at[a][0] - at[b][0], at[a][1] - at[b][1]);
    }

    private static void showArrow(Reel r, int shape, boolean visible, double x1, double y1, double x2, double y2, double bend) {
        if (visible) {
            r.draw(shape, Reel.arrow(x1, y1 - 4, x2, y2 - 4, bend));
            r.remove(shape, "off");
        } else {
            r.add(shape, "off");
        }
    }

    private static void clear(Reel r, int... arrows) {
        r.only("now");
        r.only("read");
        for (int a : arrows) r.add(a, "off");
    }

    private static String list(List<String> parts) {
        int n = parts.size();
        return n < 2 ? String.join("", parts) : String.join(", ", parts.subList(0, n - 1)) + " and " + parts.get(n - 1);
    }

    private static String capital(String s) {
        return s.isEmpty() ? "Do nothing" : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
