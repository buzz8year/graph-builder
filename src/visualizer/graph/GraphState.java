package visualizer.graph;

import visualizer.edge.EdgeSnap;
import visualizer.vertex.VertexSnap;
import visualizer.vertex.Vertex;
import visualizer.edge.Edge;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * NOTE: An immutable snapshot of the graph's structure, captured by {@link Graph#getState()}
 * and replayed by {@link Graph#setState(GraphState)} for undo/redo.
 *
 * <p>The previous implementation only held a reference to the live {@code Graph}, so
 * every pushed "state" aliased the same mutable object and restoring it was a no-op.
 * This version stores plain data (vertex ids/positions/names and edge endpoints by id)
 * so snapshots are independent of the live graph.
 */
public class GraphState
{
    public final List<VertexSnap> vertices = new ArrayList<>();
    public final List<EdgeSnap> edges = new ArrayList<>();
    public LocalDateTime date;

    public GraphState(Graph graph)
    {
        this.date = LocalDateTime.now();

        for (Vertex v : graph.vertices)
            vertices.add(new VertexSnap(v.id, v.character, v.x, v.y, v.colorIndex));

        for (Edge e : graph.edges)
        {
            // NOTE: An undirected edge is stored as a mirrored pair (mirrorEdge != null).
            // Record only the half whose endpoints are in canonical id order so each
            // logical edge appears exactly once. An edge with no mirror is directed.
            if (e.mirrorEdge == null)
                edges.add(new EdgeSnap(e.v1.id, e.v2.id, e.weight, true));

            else if (e.v1.id < e.v2.id)
                edges.add(new EdgeSnap(e.v1.id, e.v2.id, e.weight, false));
        }
    }
}
