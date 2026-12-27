import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Level 9. State: (node, mode). The children are the smaller problems. Post-order recursion is the fill order. */
class Level09Tree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    /** House Robber III. Returns {best if we skip this node, best if we rob it}. */
    static int rob(TreeNode root) {
        int[] r = robBoth(root);
        return Math.max(r[0], r[1]);
    }
    private static int[] robBoth(TreeNode node) {
        if (node == null) return new int[] {0, 0};
        int[] l = robBoth(node.left), r = robBoth(node.right);
        int skip = Math.max(l[0], l[1]) + Math.max(r[0], r[1]);
        int take = node.val + l[0] + r[0];
        return new int[] {skip, take};
    }

    /** The same with an explicit memo: best(node, mayRob). The key is the node itself, so the memo is a map. */
    static int robMemo(TreeNode root) {
        return best(root, true, new HashMap<>(), new HashMap<>());
    }
    private static int best(TreeNode node, boolean mayRob,
                            Map<TreeNode, Integer> free, Map<TreeNode, Integer> blocked) {
        if (node == null) return 0;
        Map<TreeNode, Integer> memo = mayRob ? free : blocked;
        if (memo.containsKey(node)) return memo.get(node);
        int result = best(node.left, true, free, blocked)          // skip this node
                   + best(node.right, true, free, blocked);
        if (mayRob)                                                // rob it, so the children are blocked
            result = Math.max(result, node.val + best(node.left, false, free, blocked)
                                               + best(node.right, false, free, blocked));
        memo.put(node, result);
        return result;
    }

    // ---- Variants ----

    /** Diameter: what you RETURN (one arm) differs from what you RECORD (both arms). */
    static int diameterOfBinaryTree(TreeNode root) {
        int[] best = {0};
        depth(root, best);
        return best[0];
    }
    private static int depth(TreeNode node, int[] best) {
        if (node == null) return 0;
        int l = depth(node.left, best), r = depth(node.right, best);
        best[0] = Math.max(best[0], l + r);
        return 1 + Math.max(l, r);
    }

    /** Maximum Path Sum: the Diameter shape with values; drop an arm when it is negative. */
    static int maxPathSum(TreeNode root) {
        int[] best = {Integer.MIN_VALUE};
        arm(root, best);
        return best[0];
    }
    private static int arm(TreeNode node, int[] best) {
        if (node == null) return 0;
        int l = Math.max(0, arm(node.left, best)), r = Math.max(0, arm(node.right, best));
        best[0] = Math.max(best[0], node.val + l + r);
        return node.val + Math.max(l, r);
    }

    private static final int COVERED = 0, HAS_CAMERA = 1, NEEDS_COVER = 2;

    /** Binary Tree Cameras: three modes per node. dp = {covered without a camera here, camera here, not covered}. */
    static int minCameraCover(TreeNode root) {
        int[] r = camera(root);
        return Math.min(r[COVERED], r[HAS_CAMERA]);
    }
    private static int[] camera(TreeNode node) {
        final int impossible = 1_000_000;
        if (node == null) return new int[] {0, impossible, 0};
        int[] l = camera(node.left), r = camera(node.right);
        int lOk = Math.min(l[COVERED], l[HAS_CAMERA]), rOk = Math.min(r[COVERED], r[HAS_CAMERA]);
        int covered = Math.min(l[HAS_CAMERA] + rOk, r[HAS_CAMERA] + lOk);
        int here = 1 + Math.min(lOk, l[NEEDS_COVER]) + Math.min(rOk, r[NEEDS_COVER]);
        int needs = l[COVERED] + r[COVERED];
        return new int[] {covered, here, needs};
    }

    /** Sum of Distances in Tree (rerooting): one pass up, then one pass down to move the root. */
    static int[] sumOfDistancesInTree(int n, int[][] edges) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) { g.get(e[0]).add(e[1]); g.get(e[1]).add(e[0]); }
        int[] size = new int[n], dist = new int[n];
        Arrays.fill(size, 1);
        up(g, 0, -1, size, dist);
        down(g, 0, -1, size, dist);
        return dist;
    }
    private static void up(List<List<Integer>> g, int u, int parent, int[] size, int[] dist) {
        for (int v : g.get(u)) if (v != parent) {
            up(g, v, u, size, dist);
            size[u] += size[v];
            dist[u] += dist[v] + size[v];
        }
    }
    private static void down(List<List<Integer>> g, int u, int parent, int[] size, int[] dist) {
        for (int v : g.get(u)) if (v != parent) {
            dist[v] = dist[u] - size[v] + (g.size() - size[v]);   // size[v] nodes get closer, the rest get farther
            down(g, v, u, size, dist);
        }
    }
}
