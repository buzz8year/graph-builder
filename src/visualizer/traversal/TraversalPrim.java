package visualizer.traversal;

import visualizer.edge.Edge;
import visualizer.graph.Graph;
import visualizer.demo.DemoRunner;
import visualizer.vertex.Vertex;

import javax.swing.SwingUtilities;
import java.util.PriorityQueue;

public class TraversalPrim
{
    Graph graph;
    PriorityQueue<Edge> minHeap = new PriorityQueue<>();

    public TraversalPrim(Graph graph)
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
        minHeap.add(new Edge(source, source, 0));

        try
        {
            while (!minHeap.isEmpty())
            {
                Edge current = minHeap.poll();
                if (graph.visited.contains(current.v1))
                    continue;

                graph.visited.add(current.v1);

                // NOTE: Highlight the vertex being added to the MST (yellow).
                SwingUtilities.invokeAndWait(() -> current.v1.setState("current"));

                // NOTE: Glow the edge connecting it to the tree.
                if (current.weight > 0)
                {
                    Edge treeEdge = graph.getEdgeBetween(current.v2, current.v1);
                    if (treeEdge != null)
                        SwingUtilities.invokeAndWait(() -> treeEdge.setTraversing(true));
                    else if (current.labeled)
                        SwingUtilities.invokeAndWait(() -> current.setTraversing(true));
                }

                Thread.sleep(DemoRunner.DEMO_STEP_MS);
                process(current);

                SwingUtilities.invokeAndWait(() -> current.v1.setState("result"));
                Thread.sleep(DemoRunner.DEMO_STEP_MS / 2);

                for (Edge edge : current.v1.edges)
                    if (!graph.visited.contains(edge.v1))
                    {
                        minHeap.add(edge);
                        // NOTE: Color discovered vertex (red).
                        SwingUtilities.invokeAndWait(() -> edge.v1.setState("visited"));
                    }
            }
        }
        catch (Exception ignored) {}
    }

    public void process(Edge edge)
    {
        if (edge.weight > 0)
            graph.results.add(edge.v1.character + "=" + edge.v2.character);
    }
}
