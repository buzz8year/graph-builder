package visualizer.vertex;

import visualizer.label.Display;
import visualizer.graph.Graph;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class VertexListener extends MouseAdapter
{
    public Graph graph;
    public Vertex vertex;

    public VertexListener(Graph graph, Vertex vertex)
    {
        this.graph = graph;
        this.vertex = vertex;
    }

    public void mouseClicked(MouseEvent e)
    {
        //System.out.println(graph.modeLabel.cmd);

        if (graph.modeLabel.cmd.equals("Remove a Vertex"))
        {
            graph.history.push(graph.getState());   // snapshot before mutating
            vertex.selfRemove();
        }

        if (graph.modeLabel.cmd.equals("Add an Edge"))
            graph.handleEdge(vertex);

        if (graph.modeLabel.cmd.contains("Algo") || graph.modeLabel.cmd.contains("Search"))
        {
            graph.display.update(Display.STATE_WAIT);
            graph.source = vertex;
            graph.traverseByAlgo();
        }
    }

    // Show the vertex's name/degree label while the mouse is over it
    // (Vertex.paintComponent draws it when hover is set).
    public void mouseEntered(MouseEvent e)
    {
        vertex.setHover(true);
    }

    public void mouseExited(MouseEvent e)
    {
        vertex.setHover(false);
    }
}