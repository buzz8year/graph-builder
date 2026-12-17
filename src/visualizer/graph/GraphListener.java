package visualizer.graph;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GraphListener extends MouseAdapter
{
    public Graph graph;
    private int lastX, lastY;

    public GraphListener(Graph graph)
    {
        this.graph = graph;
    }

    public void mouseClicked(MouseEvent e)
    {
        if (!graph.modeLabel.cmd.equals("Add a Vertex"))
            return;

        graph.x = e.getX();
        graph.y = e.getY();
        graph.openVertexDialog();
    }

    // NOTE: Drag on empty background = rotate the pseudo-3D camera. Vertex/edge
    // components consume their own mouse events, so this only fires on the
    // background, never while grabbing a node.
    public void mousePressed(MouseEvent e)
    {
        lastX = e.getX();
        lastY = e.getY();
    }

    // NOTE: Background motion feeds the graph's distance-based edge-hover arbiter;
    // edge components consume their own events and forward them likewise.
    public void mouseMoved(MouseEvent e)
    {
        graph.updateEdgeHover(e.getPoint().x, e.getPoint().y);
    }

    public void mouseExited(MouseEvent e)
    {
        graph.clearEdgeHover();
    }

    public void mouseDragged(MouseEvent e)
    {
        graph.rotate(e.getX() - lastX, e.getY() - lastY);
        lastX = e.getX();
        lastY = e.getY();
    }
}
