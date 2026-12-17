package visualizer.demo;

import java.util.*;

import javax.swing.SwingUtilities;

import visualizer.graph.Graph;
import visualizer.vertex.Vertex;

/**
 * NOTE:
 * The scripted walk-throughs shown after the demo graph is built: a breadth-first
 * recoloring sweep ({@link #bfs}) and a heap delete-max (sift-down) walk
 * ({@link #heapifyDown}). Each step is posted on the EDT with a pause so a human can
 * follow it. They share {@link DemoRunner#DEMO_STEP_MS} so the demo walks and the real
 * traversals run at one tempo. Only node colors / labels are animated; graph.edges stay
 * as they are.
 */
final class DemoWalk
{
    private final Graph graph;

    DemoWalk(Graph graph)
    {
        this.graph = graph;
    }

    /**
     * NOTE: Breadth-first walk that recolors nodes as it goes, with pauses so a human
     * can follow each step: 'source' -> 'current' -> 'visited' / 'result'.
     */
    void bfs(ArrayList<Vertex> all, Vertex root) throws Exception
    {
        LinkedList<Vertex> q = new LinkedList<>();
        HashSet<Vertex> seen = new HashSet<>();

        q.add(root);
        seen.add(root);
        SwingUtilities.invokeAndWait(() -> root.setState("source"));

        while (!q.isEmpty())
        {
            Vertex v = q.poll();
            SwingUtilities.invokeAndWait(() -> v.setState("current"));

            Thread.sleep(DemoRunner.DEMO_STEP_MS);

            for (Vertex nb : v.neighbors)
            {
                if (!seen.contains(nb))
                {
                    seen.add(nb);
                    q.add(nb);
                    SwingUtilities.invokeAndWait(() -> nb.setState("visited"));
                }
            }
            SwingUtilities.invokeAndWait(() -> v.setState("result"));
        }
    }

    /**
     * NOTE: delete-max showcase. The root (the maximum) is "removed" by moving the last
     * leaf's value up to the root, then that value sifts down along the larger-child path
     * until the max-heap property holds again. The tree is left intact so the labels can be
     * read off afterward.
     */
    void heapifyDown(ArrayList<Vertex> vs) throws Exception
    {
        final int n = vs.size();
        if (n < 2)
            return;

        SwingUtilities.invokeAndWait(() ->
        {
            setHeapVal(vs.getFirst(), heapVal(vs.get(n - 1)));
            vs.getFirst().setState("current");
        });
        graph.say("Root holds the last leaf - sifting it down...");
        Thread.sleep(DemoRunner.DEMO_STEP_MS * 4);

        int i = 0;
        while (true)
        {
            int l = 2 * i + 1, r = 2 * i + 2, largest = i;
            if (l < n && heapVal(vs.get(l)) > heapVal(vs.get(largest))) largest = l;
            if (r < n && heapVal(vs.get(r)) > heapVal(vs.get(largest))) largest = r;
            if (largest == i) break;

            final int from = i, to = largest;
            SwingUtilities.invokeAndWait(() ->
            {
                vs.get(from).setState("visited");
                vs.get(to).setState("current");
            });
            graph.say("Swap " + vs.get(from).character + " down past child " + vs.get(to).character);
            Thread.sleep(DemoRunner.DEMO_STEP_MS * 3);

            SwingUtilities.invokeAndWait(() ->
            {
                int tmp = heapVal(vs.get(from));
                setHeapVal(vs.get(from), heapVal(vs.get(to)));
                setHeapVal(vs.get(to), tmp);
                vs.get(from).setState("result");
            });
            Thread.sleep(DemoRunner.DEMO_STEP_MS * 2);

            i = largest;
        }

        final int leaf = i;
        SwingUtilities.invokeAndWait(() ->
        {
            vs.get(leaf).setState("result");
            for (int k = 0; k < Math.min(leaf, n); k++)
                vs.get(k).setState("default");
        });
        graph.say("Sift-down complete - max-heap property holds again.");
    }

    // NOTE: heap value helper - the node label IS the stored number.
    static int heapVal(Vertex v)
    {
        return Integer.parseInt(v.character);
    }

    // NOTE: write an integer value into a node (updates the model label and the on-screen
    // vertex label).
    static void setHeapVal(Vertex v, int val)
    {
        String s = String.valueOf(val);
        v.character = s;
        v.label.setText(s);
        v.label.setName("VertexLabel " + s);
        v.repaint();
    }
}
