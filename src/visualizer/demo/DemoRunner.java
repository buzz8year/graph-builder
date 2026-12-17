package visualizer.demo;

import java.util.*;
import javax.swing.*;

import visualizer.animate.Rotation;
import visualizer.graph.Graph;
import visualizer.vertex.Vertex;

/**
 * NOTE:
 * DemoRunner is the demo's choreographer. It owns the background worker thread, the
 * demoRunning flag and the reveal timing; it selects a {@link DemoStrategy} (which decides
 * *what to build* and *how to walk it*) and reveals the resulting {@link DemoPlan} step by
 * step. The per-variant branching that used to live here (if treeLayout / if heapMode) is
 * now polymorphism in the strategies. Extracted from {@link Graph}; Graph keeps a thin
 * handle and relayout3D()/rotate()/resetView() are thin delegators to the camera's
 * {@link Rotation}. Operates on a Graph via its public API - the graph owns the UI, this
 * class owns the choreography.
 */
public class DemoRunner
{
    private final Graph graph;

    public DemoRunner(Graph graph)
    {
        this.graph = graph;
    }

    // NOTE: Slowed random DEMO
    // Builds a graph *step by step* (nodes, then edges), then runs the strategy's walk
    // lighting the nodes one at a time. Runs on a worker thread; every UI mutation is
    // posted to the EDT with a human-friendly pause between steps.
    // Human-friendly pacing by default; override with -Ddemo.node/-Ddemo.edge/-Ddemo.step
    // (milliseconds) to speed the demo up for automated checks.
    public static long DEMO_NODE_MS = Long.getLong("demo.node", 140L);
    public static long DEMO_EDGE_MS = Long.getLong("demo.edge", 90L);
    public static long DEMO_STEP_MS = Long.getLong("demo.step", 120L);

    private final Random demoRandom = new Random();
    private volatile boolean demoRunning = false;
    public boolean isDemoRunning() { return demoRunning; }

    public void runDemo() { runDemo(null, 0); }

    // NOTE: strategy picks the demo variant: "binary-tree" / "heap" build a complete
    // binary tree (index i -> parent (i-1)/2) - "heap" paints max-heap numbers and runs a
    // delete-max sift-down instead of BFS; "random" keeps the scatter + cycle-closing
    // edges. null falls back to -Ddemo.strategy, then to "random". Resolution lives in
    // {@link DemoStrategies}.
    public void startDemo(String pStrategy) { runDemo(pStrategy); }
    public void startDemo(String pStrategy, int vertexCount) { runDemo(pStrategy, vertexCount); }
    public void startDemo(int N, boolean treeLayout, boolean heapMode)
    {
        // NOTE: legacy (N, treeLayout, heapMode) call - map to the matching named strategy.
        runDemo(DemoStrategies.legacy(treeLayout, heapMode).name(), N);
    }

    public void runDemo(String pStrategy) { runDemo(pStrategy, 0); }

    public void runDemo(String pStrategy, int vertexCount)
    {
        final DemoStrategy strategy = DemoStrategies.forName(pStrategy == null || pStrategy.isEmpty()
                ? System.getProperty("demo.strategy")
                : pStrategy);

        int N = vertexCount < 1 ? Integer.getInteger("demo.nodes", 50) : vertexCount;
        final int EXTRA_EDGES = Integer.getInteger("demo.edges", N / 2);

        // NOTE: only one demo at a time
        if (demoRunning)
            return;

        demoRunning = true;
        Thread t = new Thread(() ->
        {
            try
            {
                // NOTE: start from an empty graph.
                graph.clear();
                graph.say("Building the demo graph…");

                // NOTE: capture the canvas size on the EDT, then build the plan off the
                // EDT; the reveal below posts each step back to the EDT.
                final int[] size = new int[2];
                SwingUtilities.invokeAndWait(() -> {
                    size[0] = graph.getWidth();
                    size[1] = graph.getHeight();
                });

                demoRandom.setSeed(System.nanoTime());
                DemoPlan plan = strategy.build(demoRandom, N, EXTRA_EDGES, size[0], size[1]);

                final ArrayList<Vertex> vs = new ArrayList<>();
                graph.say("Demo: adding graph.vertices...");

                for (DemoPlan.VertexSpec s : plan.vertices())
                {
                    SwingUtilities.invokeAndWait(() ->
                    {
                        // NOTE: graph.x/y seed the Vertex constructor's position; z is set after.
                        graph.x = s.x();
                        graph.y = s.y();
                        Vertex v = new Vertex(graph, s.label());
                        v.z = s.z();
                        graph.vertices.add(v);
                        graph.add(v);
                        graph.relayout3D();
                        vs.add(v);
                    });
                    Thread.sleep(DEMO_NODE_MS);
                }

                graph.say("Demo: connecting edges...");
                for (DemoPlan.EdgeSpec e : plan.edges())
                {
                    SwingUtilities.invokeAndWait(() ->
                    {
                        Vertex a = vs.get(e.from()), b = vs.get(e.to());
                        graph.addEdgeBetween(a, b, e.weight(), false);
                        graph.relayout3D();
                    });
                    Thread.sleep(DEMO_EDGE_MS);
                }

                // NOTE: tree/heap strategies settle the layered layout once edges exist.
                if (strategy.settlesAfterEdges())
                    SwingUtilities.invokeAndWait(graph::relayout3D);

                SwingUtilities.invokeAndWait(() -> {
                    for (Vertex v : vs) v.setState("default");
                });
                Thread.sleep(400);

                if (!vs.isEmpty())
                {
                    // NOTE: after building, walk the graph so the demo shows the algorithm
                    // the strategy names (BFS sweep, or a heap delete-max sift).
                    final DemoWalk walk = new DemoWalk(graph);
                    graph.say(strategy.walkIntro(vs));
                    strategy.runWalk(walk, vs);

                    // NOTE: finish by clearing the walk colors so the graph is left neutral.
                    SwingUtilities.invokeAndWait(() -> {
                        for (Vertex v : vs) v.setState("default");
                    });
                    Thread.sleep(400);
                }

                // NOTE: the graph stays in the flat, un-rotated layout (the build's own
                // relayout3D() keeps it facing the camera). Only the user spinning it can
                // change that now - so the demo finishes on the clean, readable tree/heap
                // (or scatter) rather than an odd camera angle.
                graph.say("Demo complete — drag background to rotate, drag a node to move it.");
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            finally
            {
                demoRunning = false;
            }
        });
        t.start();
    }
}
