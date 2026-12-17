package visualizer.demo;

import java.util.*;

import visualizer.graph.Graph;

/**
 * NOTE:
 * Shared, non-branching layout primitives the {@link DemoStrategy} implementations use to
 * assemble a {@link DemoPlan}: scatter positions, layered binary-tree positions, and the
 * spanning-tree / extra-cycle edge sets. Each public method builds ONE variant's plan, so
 * there is no {@code treeLayout}/{@code heapMode} switch left in here — the choice of which
 * method to call now lives in the strategies.
 * <p>
 * The random draw order per method mirrors the original inline build (scatter: two position
 * draws per vertex, then per-edge parent/weight draws, then cycle draws; tree/heap: no
 * position draws, then per-edge weight draws) so the demo keeps the same feel.
 */
final class DemoGraphBuilder
{
    // NOTE: margins leave room for the menu (top) + status bar (bottom); side margin
    // is vertex radius + label.
    private static final int MARGIN_X = 90;
    private static final int TOP = 60, BOT = 90;

    private final Random random;

    DemoGraphBuilder(Random random)
    {
        this.random = random;
    }

    // NOTE: "random" — scatter positions, "N"+idx labels, random-parent spanning tree
    // plus a few cycle-closing extra edges.
    DemoPlan buildScatter(int N, int extraEdges, int gw, int gh)
    {
        List<DemoPlan.VertexSpec> vertices = new ArrayList<>(N);
        for (int idx = 0; idx < N; idx++)
        {
            int x = MARGIN_X + random.nextInt(Math.max(1, gw - 2 * MARGIN_X));
            int y = TOP + random.nextInt(Math.max(1, gh - TOP - BOT));

            double z = (Math.random() * 2 - 1) * Graph.DEPTH_SCALE;
            vertices.add(new DemoPlan.VertexSpec("N" + idx, x, y, z));
        }

        List<DemoPlan.EdgeSpec> edges = new ArrayList<>();
        for (int i = 1; i < N; i++)
        {
            int b = random.nextInt(i);
            edges.add(new DemoPlan.EdgeSpec(b, i, 1 + random.nextInt(9)));
        }

        for (int k = 0; k < extraEdges; k++)
        {
            // NOTE: self-edge, skip (draws already consumed)
            int ai = random.nextInt(N), bi = random.nextInt(N);
            if (ai == bi)
                continue;

            edges.add(new DemoPlan.EdgeSpec(ai, bi, 1 + random.nextInt(9)));
        }

        return new DemoPlan(vertices, edges);
    }

    // NOTE: "binary-tree" — deterministic tree positions, "N"+idx labels, parent (i-1)/2.
    DemoPlan buildTree(int N, int gw, int gh)
    {
        return new DemoPlan(treeVertices(N, gw, gh, defaultLabels(N)), treeEdges(N));
    }

    // NOTE: "heap" — same tree positions, but labels are N distinct 3-digit values arranged
    // into a max-heap (slot i >= its children), parent (i-1)/2.
    DemoPlan buildHeap(int N, int gw, int gh)
    {
        int[] heapVals = heapValues(N);
        String[] labels = new String[N];
        for (int i = 0; i < N; i++) labels[i] = String.valueOf(heapVals[i]);
        return new DemoPlan(treeVertices(N, gw, gh, labels), treeEdges(N));
    }

    // NOTE: deterministic complete-binary-tree layout: frac spreads a level's members
    // across the width; rowFrac drops them down as depth grows.
    private List<DemoPlan.VertexSpec> treeVertices(int N, int gw, int gh, String[] labels)
    {
        final int treeLevels = treeLevels(N);
        List<DemoPlan.VertexSpec> vertices = new ArrayList<>(N);

        for (int idx = 0; idx < N; idx++)
        {
            final int level = level(idx);
            int lvl = Math.min(level, treeLevels - 1);

            final int firstOfLevel = (1 << lvl) - 1;
            final int countAtLevel = Math.min(1 << lvl, N - firstOfLevel);

            final int posInLevel = idx - firstOfLevel;
            final int slots = Math.max(1, countAtLevel);

            final double frac = (posInLevel + 0.5) / slots;
            final double rowFrac = (treeLevels == 1) ? 0.5 : (double) lvl / (treeLevels - 1);

            int x = (int) (MARGIN_X + frac * Math.max(1, gw - 2 * MARGIN_X));
            int y = (int) (TOP + rowFrac * Math.max(1, gh - TOP - BOT));

            double z = Graph.DEPTH_SCALE * (1.0 - 2.0 * level / Math.max(1, treeLevels - 1))
                + (Math.random() * 2 - 1) * Graph.DEPTH_SCALE * 0.85;
            vertices.add(new DemoPlan.VertexSpec(labels[idx], x, y, z));
        }

        return vertices;
    }

    // NOTE: spanning tree only — parent of i is (i-1)/2, no extra edges (tree/heap).
    private List<DemoPlan.EdgeSpec> treeEdges(int N)
    {
        List<DemoPlan.EdgeSpec> edges = new ArrayList<>();
        for (int i = 1; i < N; i++)
        {
            edges.add(new DemoPlan.EdgeSpec((i - 1) / 2, i, 1 + random.nextInt(9)));
        }
        return edges;
    }

    private String[] defaultLabels(int N)
    {
        String[] labels = new String[N];
        for (int i = 0; i < N; i++)
            labels[i] = "N" + i;

        return labels;
    }

    // NOTE: N distinct 3-digit values, shuffled then Floyd-built into a max-heap.
    private int[] heapValues(int N)
    {
        int[] heapVals = new int[N];
        List<Integer> pool = new ArrayList<>();
        HashSet<Integer> used = new HashSet<>();

        while (pool.size() < N)
        {
            int vv = 100 + random.nextInt(900);
            if (used.add(vv)) pool.add(vv);
        }

        Collections.shuffle(pool, random);
        for (int i = 0; i < N; i++) heapVals[i] = pool.get(i);

        buildMaxHeap(heapVals);
        return heapVals;
    }

    // NOTE: A complete binary tree of N nodes has ceil(log2(N+1)) levels, so lay out one
    // row per level.
    private static int treeLevels(int N)
    {
        return (N > 1) ? (int) Math.ceil(Math.log(N + 1) / Math.log(2)) : 1;
    }

    // NOTE: level of slot idx in a complete binary tree (0 at root).
    private static int level(int idx)
    {
        return (idx > 0) ? (int) (Math.log(idx + 1) / Math.log(2)) : 0;
    }

    /**
     * NOTE: Floyd's build - turn heapVals into a max-heap (a[parent] >= a[child]) in place,
     * sifting each node down from the last parent up to the root.
     */
    static void buildMaxHeap(int[] a)
    {
        for (int i = a.length / 2 - 1; i >= 0; i--)
        {
            int v = a[i], c;

            while ((c = 2 * i + 1) < a.length)
            {
                if (c + 1 < a.length && a[c + 1] > a[c]) c++;
                if (a[c] <= v) break;

                a[i] = a[c];
                i = c;
            }
            a[i] = v;
        }
    }
}
