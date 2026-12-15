package visualizer.edge;

import visualizer.graph.Graph;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class EdgeListener extends MouseAdapter
{
    public Graph graph;
    public Edge edge;

    public EdgeListener(Graph graph, Edge edge)
    {
        this.graph = graph;
        this.edge = edge;
    }

    public void mouseClicked(MouseEvent e)
    {
        if (graph.modeLabel.cmd.equals("Remove an Edge"))
        {
            // Act on the visually hovered (nearest) edge, not whichever
            // component happened to receive the click: overlapping edges
            // make those differ.
            arbitrate(e);
            Edge target = graph.hoveredEdge;
            if (target == null)
                target = (edge.mirrorEdge != null && !edge.labeled) ? edge.mirrorEdge : edge;
            graph.history.push(graph.getState());   // snapshot before mutating
            target.selfRemove();
        }
    }

    // Hover used to be set straight from entered/exited: with overlapping
    // edge boxes the topmost component got every event and an underlaying
    // edge could never light up. All pointer motion now feeds the graph's
    // central distance-based arbiter (Graph.updateEdgeHover) instead.
    private void arbitrate(MouseEvent e)
    {
        // Edge bounds live in graph coordinates: local point + origin.
        graph.updateEdgeHover(edge.getX() + e.getPoint().x,
                              edge.getY() + e.getPoint().y);
    }

    public void mouseEntered(MouseEvent e)
    {
        arbitrate(e);
    }

    public void mouseExited(MouseEvent e)
    {
        arbitrate(e);
    }

    public void mouseMoved(MouseEvent e)
    {
        arbitrate(e);
    }
}