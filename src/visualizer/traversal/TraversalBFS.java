package visualizer.traversal;

import visualizer.graph.Graph;
import visualizer.demo.DemoRunner;
import visualizer.vertex.Vertex;
import visualizer.edge.Edge;
import visualizer.label.Display;

import javax.swing.SwingUtilities;
import java.util.HashSet;
import java.util.LinkedList;

public class TraversalBFS
{
    Graph graph;

    public TraversalBFS(Graph graph)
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
        SwingUtilities.invokeLater(() -> graph.display.update("BFS : " + String.join(Display.DELIMITER, graph.results)));
    }

    public void traverse(Vertex source)
    {
        LinkedList<Vertex> q = new LinkedList<>();
        HashSet<Vertex> seen = new HashSet<>();
        q.add(source); seen.add(source);

        try
        {
            while (!q.isEmpty())
            {
                Vertex v = q.poll();
                graph.visited.add(v);

                // NOTE: Highlight the vertex being processed (yellow).
                SwingUtilities.invokeAndWait(() -> v.setState("current"));
                Thread.sleep(DemoRunner.DEMO_STEP_MS);

                process(v);

                for (Vertex nb : v.neighbors)
                {
                    if (!seen.contains(nb))
                    {
                        seen.add(nb);
                        q.add(nb);
                        graph.queue.add(nb);

                        // NOTE: Pulse the edge being traversed.
                        Edge edge = graph.getEdgeBetween(v, nb);
                        if (edge != null)
                        {
                            SwingUtilities.invokeAndWait(() -> edge.setTraversing(true));
                            Thread.sleep(DemoRunner.DEMO_STEP_MS / 2);
                        }

                        // NOTE: Color discovered neighbors (red).
                        SwingUtilities.invokeAndWait(() -> nb.setState("visited"));
                    }
                }

                // NOTE: Done — mark as result (green).
                SwingUtilities.invokeAndWait(() -> v.setState("result"));
                Thread.sleep(DemoRunner.DEMO_STEP_MS / 2);
            }
        }
        catch (Exception ignored) {}
    }

    public void process(Vertex v)
    {
        graph.results.add(v.character);
        graph.queue.remove(v);
    }
}
