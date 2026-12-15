package visualizer.traversal;

import visualizer.graph.Graph;
import visualizer.menu.MenuBar;
import javax.swing.SwingUtilities;


public class Traversal implements Runnable
{
    public String command;
    public Graph graph;

    public Traversal(Graph graph, String command)
    {
        graph.results.clear();
        graph.visited.clear();
        graph.queue.clear();

        this.graph = graph;
        this.command = command;
    }

    public void run()
    {
        try
        {
            Thread.sleep(1000);
        }
        catch (InterruptedException e)
        {
            return;
        }

        try { SwingUtilities.invokeAndWait(() -> graph.dimForTraversal()); } catch (Exception ignored) {}
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}

        // NOTE: Run on this worker thread so animated traversals can use
        // SwingUtilities.invokeAndWait to paint each step on the EDT.
        try
        {
            switch (command)
            {
                case MenuBar.ALGO_DFS -> (new TraversalDFS(graph)).run();
                case MenuBar.ALGO_BFS -> (new TraversalBFS(graph)).run();
                case MenuBar.ALGO_PATH -> (new TraversalDijkstra(graph)).run();
                case MenuBar.ALGO_PRIM -> (new TraversalPrim(graph)).run();
                default -> { }
            }
        }
        catch (Exception ignored) {}

        // NOTE: Hold the final traversal state for 5s so the user can see
        // the complete coloring, then fade everything back to default.
        try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
        try { SwingUtilities.invokeAndWait(() -> graph.restoreFromTraversal()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> graph.markDone());
    }
}
