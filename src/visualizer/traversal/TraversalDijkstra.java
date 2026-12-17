package visualizer.traversal;

import visualizer.graph.Graph;
import visualizer.demo.DemoRunner;
import visualizer.vertex.Vertex;
import visualizer.edge.Edge;

import javax.swing.SwingUtilities;
import java.util.*;

public class TraversalDijkstra
{
    Graph graph;
    Map<Vertex, Integer> distances = new HashMap<>();

    public TraversalDijkstra(Graph graph)
    {
        this.graph = graph;
    }

    public void run()
    {
        graph.resetTraversalState();
        try
        {
            SwingUtilities.invokeAndWait(() -> graph.source.setState("source"));
            Thread.sleep(DemoRunner.DEMO_STEP_MS);
        }
        catch (Exception ignored) {}

        traverse(graph.source);
        SwingUtilities.invokeLater(() -> graph.display.update(String.join(", ", graph.results)));
    }

    public void traverse(Vertex source)
    {
        for (Vertex v : graph.vertices)
            distances.put(v, source.equals(v) ? 0 : Integer.MAX_VALUE);

        HashSet<Vertex> done = new HashSet<>();
        PriorityQueue<Vertex> pq = new PriorityQueue<>(Comparator.comparingInt(v -> distances.get(v)));

        pq.add(source);

        try
        {
            while (!pq.isEmpty())
            {
                Vertex current = pq.poll();

                if (done.contains(current))
                    continue;
                done.add(current);

                if (!current.equals(source))
                {
                    // NOTE: Highlight the vertex being finalized (yellow).
                    SwingUtilities.invokeAndWait(() -> current.setState("current"));
                    Thread.sleep(DemoRunner.DEMO_STEP_MS);

                    // NOTE: Glow the edge that led to this vertex.
                    Vertex parent = findParent(current, done);
                    if (parent != null)
                    {
                        Edge edge = graph.getEdgeBetween(parent, current);
                        if (edge != null)
                            SwingUtilities.invokeAndWait(() -> edge.setTraversing(true));
                    }

                    process(current);
                    SwingUtilities.invokeAndWait(() -> current.setState("result"));
                    Thread.sleep(DemoRunner.DEMO_STEP_MS / 2);
                }

                int currentDistance = distances.get(current);
                if (currentDistance == Integer.MAX_VALUE)
                    continue;

                for (Vertex neighbor : current.neighbors)
                {
                    if (neighbor == null || done.contains(neighbor))
                        continue;

                    int newDistance = currentDistance + neighbor.getCostTo(current);

                    if (newDistance < distances.get(neighbor))
                    {
                        distances.put(neighbor, newDistance);
                        pq.add(neighbor);

                        // NOTE: Color the relaxed neighbor (red).
                        SwingUtilities.invokeAndWait(() -> neighbor.setState("visited"));
                    }
                }
            }
        }
        catch (Exception ignored) {}
    }

    // NOTE: Find which finalized vertex first discovered `current`
    // (used to locate the edge to glow).
    private Vertex findParent(Vertex current, HashSet<Vertex> done)
    {
        for (Vertex nb : current.neighbors)
            if (done.contains(nb) && nb != current)
                return nb;
        return null;
    }

    public void process(Vertex v)
    {
        graph.results.add(v.character + "=" + distances.get(v));
    }
}
