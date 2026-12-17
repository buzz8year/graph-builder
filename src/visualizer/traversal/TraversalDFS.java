package visualizer.traversal;

import visualizer.graph.Graph;
import visualizer.demo.DemoRunner;
import visualizer.vertex.Vertex;
import visualizer.edge.Edge;
import visualizer.label.Display;

import javax.swing.SwingUtilities;

public class TraversalDFS
{
    Graph graph;

    public TraversalDFS(Graph graph)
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
        SwingUtilities.invokeLater(() -> graph.display.update("DFS : " + String.join(Display.DELIMITER, graph.results)));
    }

    public void traverse(Vertex source)
    {
        if (graph.visited.contains(source))
            return;

        // NOTE: Mark the vertex as "current" (yellow) and pause so the
        // human eye can follow the active step, matching the demo animation.
        try
        {
            SwingUtilities.invokeAndWait(() -> source.setState("current"));
            Thread.sleep(DemoRunner.DEMO_STEP_MS);
        }
        catch (Exception ignored) {}

        graph.visited.add(source);
        process(source);

        for (Vertex neighbor : source.neighbors)
        {
            if (!graph.visited.contains(neighbor))
            {
                // NOTE: Pulse the edge being traversed before diving into the neighbor.
                Edge edge = graph.getEdgeBetween(source, neighbor);
                if (edge != null)
                {
                    try
                    {
                        SwingUtilities.invokeAndWait(() -> edge.setTraversing(true));
                        Thread.sleep(DemoRunner.DEMO_STEP_MS);
                    }
                    catch (Exception ignored) {}
                }

                // NOTE: Color the next vertex "visited" (red) before diving in.
                try
                {
                    SwingUtilities.invokeAndWait(() -> neighbor.setState("visited"));
                    Thread.sleep(DemoRunner.DEMO_STEP_MS);
                }
                catch (Exception ignored) {}

                traverse(neighbor);
            }
        }

        // NOTE: Done with this branch — mark "result" (green) like the demo.
        try
        {
            SwingUtilities.invokeAndWait(() -> source.setState("result"));
            Thread.sleep(DemoRunner.DEMO_STEP_MS / 2);
        }
        catch (Exception ignored) {}
    }

    public void process(Vertex v)
    {
        graph.results.add(v.character);
    }
}
