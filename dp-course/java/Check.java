import java.util.*;
import java.util.function.*;

/** Runs every solution on hundreds of small random inputs and compares it with a slow, obviously-correct search. */
class Check {
    static final Random R = new Random(7);
    static final int ROUNDS = 300;
    static int passed = 0;

    static void same(String name, Object expected, Object actual, Object... input) {
        if (!Objects.deepEquals(expected, actual))
            throw new AssertionError(name + ": expected " + expected + " but got " + actual + " for " + Arrays.deepToString(input));
        passed++;
    }
    static int[] ints(int n, int lo, int hi) { return R.ints(n, lo, hi + 1).toArray(); }
    static int len(int lo, int hi) { return R.nextInt(hi - lo + 1) + lo; }
    static String str(int n, String alphabet) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(alphabet.charAt(R.nextInt(alphabet.length())));
        return b.toString();
    }
    static boolean in(int mask, int i) { return (mask >> i & 1) == 1; }
    static int sum(int[] a, int mask) { int s = 0; for (int i = 0; i < a.length; i++) if (in(mask, i)) s += a[i]; return s; }
    static int[] pick(int[] a, int mask) { return java.util.stream.IntStream.range(0, a.length).filter(i -> in(mask, i)).map(i -> a[i]).toArray(); }
    static boolean chain(int[] a, IntBinaryOperator ok) {
        for (int i = 1; i < a.length; i++) if (ok.applyAsInt(a[i - 1], a[i]) == 0) return false;
        return true;
    }
    static void permute(int[] p, int k, Consumer<int[]> f) {
        if (k == p.length) { f.accept(p); return; }
        for (int i = k; i < p.length; i++) {
            int t = p[k]; p[k] = p[i]; p[i] = t;
            permute(p, k + 1, f);
            t = p[k]; p[k] = p[i]; p[i] = t;
        }
    }
    static int[] range(int n) { return java.util.stream.IntStream.range(0, n).toArray(); }

    public static void main(String[] args) {
        for (int i = 0; i < ROUNDS; i++) {
            level1(); level2(); level3(); level4(); level5();
            level6(); level7(); level8(); level9(); level10();
        }
        System.out.println("All " + passed + " checks passed.");
    }

    // ---------------- 1
    static int stairs(int n) { return n < 0 ? 0 : n == 0 ? 1 : stairs(n - 1) + stairs(n - 2); }
    static int minStairs(int[] c, int i) { return i >= c.length ? 0 : c[i] + Math.min(minStairs(c, i + 1), minStairs(c, i + 2)); }
    static int decode(String s) {
        if (s.isEmpty()) return 1;
        int w = s.charAt(0) == '0' ? 0 : decode(s.substring(1));
        if (s.length() > 1 && s.charAt(0) != '0' && Integer.parseInt(s.substring(0, 2)) <= 26) w += decode(s.substring(2));
        return w;
    }
    static void level1() {
        int n = len(1, 9);
        int[] a = ints(n, 0, 20);
        int line = 0, circle = 0;
        for (int m = 0; m < 1 << n; m++) {
            if ((m & m << 1) != 0) continue;
            line = Math.max(line, sum(a, m));
            if (n == 1 || !(in(m, 0) && in(m, n - 1))) circle = Math.max(circle, sum(a, m));
        }
        same("sum", Arrays.stream(a).sum(), Level01FixedLookback.sum(a, 0), a);
        same("rob recursive", line, Level01FixedLookback.robRecursive(a, n - 1), a);
        same("rob memo", line, Level01FixedLookback.robMemo(a), a);
        same("rob table", line, Level01FixedLookback.robTable(a), a);
        same("rob", line, Level01FixedLookback.rob(a), a);
        same("rob circle", circle, Level01FixedLookback.robCircle(a), a);
        same("stairs", stairs(n), Level01FixedLookback.climbStairs(n), n);
        int[] c = ints(len(2, 9), 0, 20);
        same("min stairs", Math.min(minStairs(c, 0), minStairs(c, 1)), Level01FixedLookback.minCostClimbingStairs(c), c);
        String s = str(len(1, 8), "0123");
        same("decode", decode(s), Level01FixedLookback.numDecodings(s), s);
        int[] b = ints(n, -10, 10);
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) for (int j = i, t = 0; j < n; j++) best = Math.max(best, t += b[j]);
        same("max subarray", best, Level01FixedLookback.maxSubArray(b), b);
    }

    // ---------------- 2
    static int cheapest(int[][] g, int r, int c) {
        if (r == g.length || c == g[0].length) return 1_000_000;
        if (r == g.length - 1 && c == g[0].length - 1) return g[r][c];
        return g[r][c] + Math.min(cheapest(g, r + 1, c), cheapest(g, r, c + 1));
    }
    static int ways(int[][] g, int r, int c) {
        if (r == g.length || c == g[0].length || g[r][c] == 1) return 0;
        if (r == g.length - 1 && c == g[0].length - 1) return 1;
        return ways(g, r + 1, c) + ways(g, r, c + 1);
    }
    static boolean survives(int[][] g, int r, int c, int hp) {
        if (r == g.length || c == g[0].length) return false;
        hp += g[r][c];
        if (hp <= 0) return false;
        return (r == g.length - 1 && c == g[0].length - 1) || survives(g, r + 1, c, hp) || survives(g, r, c + 1, hp);
    }
    static void level2() {
        int m = len(1, 4), n = len(1, 4);
        int[][] g = new int[m][], block = new int[m][], d = new int[m][];
        char[][] sq = new char[m][];
        for (int r = 0; r < m; r++) {
            g[r] = ints(n, 0, 9); d[r] = ints(n, -9, 5);
            block[r] = Arrays.stream(ints(n, 0, 3)).map(x -> x == 0 ? 1 : 0).toArray();
            sq[r] = str(n, "0111").toCharArray();
        }
        same("min path", cheapest(g, 0, 0), Level02Grid.minPathSum(g), (Object) g);
        same("min path memo", cheapest(g, 0, 0), Level02Grid.minPathSumMemo(g), (Object) g);
        same("paths", ways(new int[m][n], 0, 0), Level02Grid.uniquePaths(m, n), m, n);
        same("obstacles", ways(block, 0, 0), Level02Grid.uniquePathsWithObstacles(block), (Object) block);
        int hp = 1;
        while (!survives(d, 0, 0, hp)) hp++;
        same("dungeon", hp, Level02Grid.calculateMinimumHP(d), (Object) d);
        int area = 0;
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) for (int k = 1; r + k <= m && c + k <= n; k++) {
            boolean full = true;
            for (int i = r; i < r + k; i++) for (int j = c; j < c + k; j++) full &= sq[i][j] == '1';
            if (full) area = Math.max(area, k * k);
        }
        same("square", area, Level02Grid.maximalSquare(sq), (Object) sq);
    }

    // ---------------- 3
    static void level3() {
        int n = len(1, 8), cap = len(0, 25);
        int[] w = ints(n, 1, 10), v = ints(n, 0, 20);
        int best = 0, total = Arrays.stream(w).sum(), target = len(-20, 20), signs = 0, gap = total;
        boolean half = false;
        int[] z = ints(n, 0, 5);
        for (int m = 0; m < 1 << n; m++) {
            if (sum(w, m) <= cap) best = Math.max(best, sum(v, m));
            half |= 2 * sum(w, m) == total;
            gap = Math.min(gap, Math.abs(total - 2 * sum(w, m)));
            if (2 * sum(z, m) - Arrays.stream(z).sum() == target) signs++;
        }
        same("knapsack table", best, Level03ZeroOneKnapsack.knapsackTable(w, v, cap), w, v, cap);
        same("knapsack", best, Level03ZeroOneKnapsack.knapsack(w, v, cap), w, v, cap);
        same("knapsack memo", best, Level03ZeroOneKnapsack.knapsackMemo(w, v, cap), w, v, cap);
        same("half", half, Level03ZeroOneKnapsack.canPartition(w), w);
        same("target sum", signs, Level03ZeroOneKnapsack.findTargetSumWays(z, target), z, target);
        same("stones", gap, Level03ZeroOneKnapsack.lastStoneWeightII(w), w);
        String[] s = new String[n];
        for (int i = 0; i < n; i++) s[i] = str(len(1, 4), "01");
        int zeros = len(0, 6), ones = len(0, 6), most = 0;
        for (int m = 0; m < 1 << n; m++) {
            int z0 = 0, o1 = 0;
            for (int i = 0; i < n; i++) if (in(m, i)) for (char ch : s[i].toCharArray()) { if (ch == '0') z0++; else o1++; }
            if (z0 <= zeros && o1 <= ones) most = Math.max(most, Integer.bitCount(m));
        }
        same("ones zeroes", most, Level03ZeroOneKnapsack.findMaxForm(s, zeros, ones), s, zeros, ones);
    }

    // ---------------- 4
    static void sequences(int[] c, int left, int used, int[] out) {  // out = {fewest, orderings}
        if (left == 0) { out[0] = Math.min(out[0], used); out[1]++; return; }
        for (int x : c) if (x <= left) sequences(c, left - x, used + 1, out);
    }
    static int combos(int[] c, int i, int left) {
        if (left == 0) return 1;
        if (left < 0 || i == c.length) return 0;
        return combos(c, i, left - c[i]) + combos(c, i + 1, left);
    }
    static boolean breaks(String s, List<String> d) {
        if (s.isEmpty()) return true;
        for (String w : d) if (s.startsWith(w) && breaks(s.substring(w.length()), d)) return true;
        return false;
    }
    static void level4() {
        int[] coins = R.ints(1, 8).distinct().limit(len(1, 3)).toArray();
        int amount = len(0, 12);
        int[] out = {99, 0};
        sequences(coins, amount, 0, out);
        same("coins", out[0] == 99 ? -1 : out[0], Level04UnboundedKnapsack.coinChange(coins, amount), coins, amount);
        same("coins memo", out[0] == 99 ? -1 : out[0], Level04UnboundedKnapsack.coinChangeMemo(coins, amount), coins, amount);
        same("orderings", out[1], Level04UnboundedKnapsack.combinationSum4(coins, amount), coins, amount);
        same("combinations", combos(coins, 0, amount), Level04UnboundedKnapsack.change(amount, coins), coins, amount);
        int n = len(1, 14);
        int[] sq = {99, 0};
        sequences(new int[] {1, 4, 9}, n, 0, sq);
        same("squares", sq[0], Level04UnboundedKnapsack.numSquares(n), n);
        List<String> words = List.of(str(len(1, 2), "ab"), str(len(2, 3), "ab"), str(3, "ab"));
        String s = str(len(1, 8), "ab");
        same("word break", breaks(s, words), Level04UnboundedKnapsack.wordBreak(s, words), s, words);
    }

    // ---------------- 5
    static void level5() {
        int n = len(1, 8);
        int[] a = ints(n, 1, 9), distinct = R.ints(1, 25).distinct().limit(n).toArray(), sorted = distinct.clone();
        Arrays.sort(sorted);
        int best = 0, count = 0, div = 0;
        for (int m = 1; m < 1 << n; m++) {
            int size = Integer.bitCount(m);
            if (chain(pick(a, m), (x, y) -> x < y ? 1 : 0)) {
                if (size > best) { best = size; count = 0; }
                if (size == best) count++;
            }
            int[] p = pick(sorted, m);
            boolean ok = true;
            for (int x : p) for (int y : p) ok &= x % y == 0 || y % x == 0;
            if (ok) div = Math.max(div, size);
        }
        same("lis", best, Level05Lis.lengthOfLIS(a), a);
        same("lis memo", best, Level05Lis.lengthOfLISMemo(a), a);
        same("lis fast", best, Level05Lis.lengthOfLISFast(a), a);
        same("lis count", count, Level05Lis.findNumberOfLIS(a), a);
        same("divisible", div, Level05Lis.largestDivisibleSubsetSize(distinct), distinct);
        int k = len(1, 7), dolls = 0;
        int[][] e = new int[k][];
        for (int i = 0; i < k; i++) e[i] = ints(2, 1, 6);
        for (int m = 1; m < 1 << k; m++) {
            boolean ok = true;
            for (int i = 0; i < k; i++) for (int j = i + 1; j < k; j++) if (in(m, i) && in(m, j))
                ok &= (e[i][0] < e[j][0] && e[i][1] < e[j][1]) || (e[i][0] > e[j][0] && e[i][1] > e[j][1]);
            if (ok) dolls = Math.max(dolls, Integer.bitCount(m));
        }
        same("dolls", dolls, Level05Lis.maxEnvelopes(e), (Object) e);
    }

    // ---------------- 6
    static String sub(String s, int m) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) if (in(m, i)) b.append(s.charAt(i));
        return b.toString();
    }
    static int edit(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return a.length() + b.length();
        int keep = edit(a.substring(1), b.substring(1)) + (a.charAt(0) == b.charAt(0) ? 0 : 1);
        return Math.min(keep, 1 + Math.min(edit(a.substring(1), b), edit(a, b.substring(1))));
    }
    static void level6() {
        String a = str(len(0, 6), "abc"), b = str(len(0, 6), "abc"), t = str(len(0, 3), "abc");
        int lcs = 0, lcsub = 0, times = 0;
        Set<String> subs = new HashSet<>();
        for (int m = 0; m < 1 << b.length(); m++) subs.add(sub(b, m));
        for (int m = 0; m < 1 << a.length(); m++) {
            String s = sub(a, m);
            if (subs.contains(s)) lcs = Math.max(lcs, s.length());
            if (s.equals(t)) times++;
        }
        for (int i = 0; i <= a.length(); i++) for (int j = i; j <= a.length(); j++)
            if (b.contains(a.substring(i, j))) lcsub = Math.max(lcsub, j - i);
        same("lcs", lcs, Level06TwoSequences.longestCommonSubsequence(a, b), a, b);
        same("lcs memo", lcs, Level06TwoSequences.longestCommonSubsequenceMemo(a, b), a, b);
        same("edit", edit(a, b), Level06TwoSequences.minDistance(a, b), a, b);
        same("substring", lcsub, Level06TwoSequences.longestCommonSubstring(a, b), a, b);
        same("distinct", times, Level06TwoSequences.numDistinct(a, t), a, t);
        StringBuilder p = new StringBuilder();
        for (int i = len(0, 4); i > 0; i--) p.append(str(1, "ab.")).append(R.nextBoolean() ? "*" : "");
        String s = str(len(0, 5), "ab");
        same("regex", s.matches(p.toString()), Level06TwoSequences.isMatch(s, p.toString()), s, p);
    }

    // ---------------- 7
    static int trade(int[] p, int day, boolean own, int left, int fee, int rest) {
        if (day >= p.length) return 0;
        int best = trade(p, day + 1, own, left, fee, rest);
        if (own) best = Math.max(best, p[day] - fee + trade(p, day + 1 + rest, false, left, fee, rest));
        else if (left > 0) best = Math.max(best, -p[day] + trade(p, day + 1, true, left - 1, fee, rest));
        return best;
    }
    static void level7() {
        int[] p = ints(len(1, 8), 0, 12);
        int k = len(1, 3), fee = len(0, 3);
        same("cooldown", trade(p, 0, false, 99, 0, 1), Level07StateMachine.maxProfitCooldown(p), p);
        same("cooldown memo", trade(p, 0, false, 99, 0, 1), Level07StateMachine.maxProfitCooldownMemo(p), p);
        same("one trade", trade(p, 0, false, 1, 0, 0), Level07StateMachine.maxProfitOneTrade(p), p);
        same("unlimited", trade(p, 0, false, 99, 0, 0), Level07StateMachine.maxProfitUnlimited(p), p);
        same("fee", trade(p, 0, false, 99, fee, 0), Level07StateMachine.maxProfitWithFee(p, fee), p, fee);
        same("k trades", trade(p, 0, false, k, 0, 0), Level07StateMachine.maxProfitKTrades(k, p), p, k);
    }

    // ---------------- 8
    static int burst(List<Integer> a) {
        int best = 0;
        for (int i = 0; i < a.size(); i++) {
            int coins = (i > 0 ? a.get(i - 1) : 1) * a.get(i) * (i + 1 < a.size() ? a.get(i + 1) : 1);
            List<Integer> rest = new ArrayList<>(a);
            rest.remove(i);
            best = Math.max(best, coins + burst(rest));
        }
        return best;
    }
    static int multiply(List<Integer> d) {               // try every FIRST multiplication
        if (d.size() <= 2) return 0;
        int best = Integer.MAX_VALUE;
        for (int i = 1; i + 1 < d.size(); i++) {
            List<Integer> rest = new ArrayList<>(d);
            rest.remove(i);
            best = Math.min(best, d.get(i - 1) * d.get(i) * d.get(i + 1) + multiply(rest));
        }
        return best;
    }
    static int stones(int[] p, int i, int j) {
        return i > j ? 0 : Math.max(p[i] - stones(p, i + 1, j), p[j] - stones(p, i, j - 1));
    }
    static void level8() {
        int[] a = ints(len(1, 6), 0, 9);
        same("balloons", burst(Arrays.stream(a).boxed().toList()), Level08Interval.maxCoins(a), a);
        same("balloons memo", burst(Arrays.stream(a).boxed().toList()), Level08Interval.maxCoinsMemo(a), a);
        int[] d = ints(len(2, 7), 1, 9);
        same("matrix chain", multiply(Arrays.stream(d).boxed().toList()), Level08Interval.matrixChain(d), d);
        String s = str(len(1, 8), "abc");
        int pal = 0;
        for (int m = 1; m < 1 << s.length(); m++) {
            String t = sub(s, m);
            if (new StringBuilder(t).reverse().toString().equals(t)) pal = Math.max(pal, t.length());
        }
        same("palindrome", pal, Level08Interval.longestPalindromeSubseq(s), s);
        int n = 12;
        int[] cuts = R.ints(1, n).distinct().limit(len(1, 5)).toArray();
        int[] best = {Integer.MAX_VALUE};
        permute(cuts.clone(), 0, order -> {
            TreeSet<Integer> done = new TreeSet<>(List.of(0, n));
            int cost = 0;
            for (int x : order) { cost += done.higher(x) - done.lower(x); done.add(x); }
            best[0] = Math.min(best[0], cost);
        });
        same("cut stick", best[0], Level08Interval.minCostToCut(n, cuts), cuts);
        same("stone game", stones(a, 0, a.length - 1), Level08Interval.stoneGameDifference(a), a);
    }

    // ---------------- 9
    static void level9() {
        int n = len(1, 8);
        int[] val = ints(n, 0, 9), signed = ints(n, -9, 9);
        int[] parent = new int[n];
        Level09Tree.TreeNode[] t = new Level09Tree.TreeNode[n], neg = new Level09Tree.TreeNode[n];
        for (int i = 0; i < n; i++) {
            t[i] = new Level09Tree.TreeNode(val[i]);
            neg[i] = new Level09Tree.TreeNode(signed[i]);
            while (i > 0) {
                int p = parent[i] = R.nextInt(i);
                if (t[p].left == null)  { t[p].left = t[i];  neg[p].left = neg[i];  break; }
                if (t[p].right == null) { t[p].right = t[i]; neg[p].right = neg[i]; break; }
            }
        }
        int[][] dist = new int[n][n], edges = new int[n - 1][];
        for (int[] row : dist) Arrays.fill(row, 100);
        for (int i = 0; i < n; i++) dist[i][i] = 0;
        for (int i = 1; i < n; i++) { dist[i][parent[i]] = dist[parent[i]][i] = 1; edges[i - 1] = new int[] {parent[i], i}; }
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
            dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
        int rob = 0, cams = n, diameter = 0, path = Integer.MIN_VALUE;
        for (int m = 0; m < 1 << n; m++) {
            boolean apart = true, covered = true;
            for (int i = 0; i < n; i++) {
                if (i > 0) apart &= !(in(m, i) && in(m, parent[i]));
                boolean seen = false;
                for (int j = 0; j < n; j++) seen |= in(m, j) && dist[i][j] <= 1;
                covered &= seen;
            }
            if (apart) rob = Math.max(rob, sum(val, m));
            if (covered) cams = Math.min(cams, Integer.bitCount(m));
        }
        int[] sums = new int[n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            diameter = Math.max(diameter, dist[i][j]);
            sums[i] += dist[i][j];
            int onPath = 0;                               // k is on the path i..j when the detour through k is free
            for (int k = 0; k < n; k++) if (dist[i][k] + dist[k][j] == dist[i][j]) onPath += signed[k];
            path = Math.max(path, onPath);
        }
        same("tree rob", rob, Level09Tree.rob(t[0]), val, parent);
        same("tree rob memo", rob, Level09Tree.robMemo(t[0]), val, parent);
        same("diameter", diameter, Level09Tree.diameterOfBinaryTree(t[0]), parent);
        same("max path", path, Level09Tree.maxPathSum(neg[0]), signed, parent);
        same("cameras", cams, Level09Tree.minCameraCover(t[0]), parent);
        same("distances", sums, Level09Tree.sumOfDistancesInTree(n, edges), parent);
    }

    // ---------------- 10
    static boolean buckets(int[] a, int i, int[] b) {
        if (i == a.length) return Arrays.stream(b).distinct().count() == 1;
        for (int j = 0; j < b.length; j++) {
            b[j] += a[i];
            boolean ok = buckets(a, i + 1, b);
            b[j] -= a[i];
            if (ok) return true;
        }
        return false;
    }
    static boolean win(Set<Integer> left, int need) {
        for (int x : left) {
            Set<Integer> rest = new TreeSet<>(left);
            rest.remove(x);
            if (x >= need || !win(rest, need - x)) return true;
        }
        return false;
    }
    static void level10() {
        int n = len(1, 6);
        int[][] d = new int[n][];
        for (int i = 0; i < n; i++) { d[i] = ints(n, 1, 20); d[i][i] = 0; }
        int[] tour = {Integer.MAX_VALUE}, assign = {Integer.MAX_VALUE};
        permute(range(n), 0, p -> {
            int cost = 0, route = 0;
            for (int i = 0; i < n; i++) { cost += d[i][p[i]]; route += d[p[i]][p[(i + 1) % n]]; }
            assign[0] = Math.min(assign[0], cost);
            tour[0] = Math.min(tour[0], route);
        });
        same("tsp", tour[0], Level10Bitmask.tsp(d), (Object) d);
        same("tsp memo", tour[0], Level10Bitmask.tspMemo(d), (Object) d);
        same("assignment", assign[0], Level10Bitmask.minAssignmentCost(d), (Object) d);
        int k = len(1, 3);
        int[] a = ints(len(k, 7), 1, 5);
        same("k subsets", buckets(a, 0, new int[k]), Level10Bitmask.canPartitionKSubsets(a, k), a, k);

        List<Set<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new TreeSet<>());
        for (int i = 1; i < n; i++) { int p = R.nextInt(i); g.get(i).add(p); g.get(p).add(i); }
        if (n > 2) { int x = R.nextInt(n), y = R.nextInt(n); if (x != y) { g.get(x).add(y); g.get(y).add(x); } }
        int[][] graph = g.stream().map(s -> s.stream().mapToInt(x -> x).toArray()).toArray(int[][]::new);
        int[][] hop = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) hop[i][j] = i == j ? 0 : g.get(i).contains(j) ? 1 : 100;
        for (int m = 0; m < n; m++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
            hop[i][j] = Math.min(hop[i][j], hop[i][m] + hop[m][j]);
        int[] walk = {Integer.MAX_VALUE};
        permute(range(n), 0, p -> {
            int len = 0;
            for (int i = 1; i < n; i++) len += hop[p[i - 1]][p[i]];
            walk[0] = Math.min(walk[0], len);
        });
        same("visit all", walk[0], Level10Bitmask.shortestPathLength(graph), (Object) graph);

        int max = len(1, 5), target = len(0, 16);
        Set<Integer> all = new TreeSet<>();
        for (int i = 1; i <= max; i++) all.add(i);
        same("can i win", target <= 0 || (max * (max + 1) / 2 >= target && win(all, target)), Level10Bitmask.canIWin(max, target), max, target);
    }
}
