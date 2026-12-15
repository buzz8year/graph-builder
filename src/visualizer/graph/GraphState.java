package visualizer.graph;

import visualizer.vertex.Vertex;
import visualizer.edge.Edge;
import java.util.ArrayList;
import java.util.List;

/**
 * An immutable snapshot of the graph's structure, captured by {@link Graph#getState()}
 * and replayed by {@link Graph#setState(GraphState)} for undo/redo.
 *
 * <p>The previous implementation only held a reference to the live {@code Graph}, so
 * every pushed "state" aliased the same mutable object and restoring it was a no-op.
 * This version stores plain data (vertex ids/positions/names and edge endpoints by id)
 * so snapshots are independent of the live graph.
 */
public class GraphState
{
    /** Snapshot of a single vertex. */
    public static class VSnap
    {
        public final int id;
        public final String name;
        public final int x, y;
        // The vertex's palette slot (index into Vertex.HUES) is captured so
        // undo/redo restores the *same* colour instead of drawing a fresh pastel.
        public final int colorIndex;

        VSnap(int id, String name, int x, int y, int colorIndex)
        {
            this.id = id;
            this.name = name;
            this.x = x;
            this.y = y;
            this.colorIndex = colorIndex;
        }
    }

    /** Snapshot of a single logical edge, referenced by its endpoint vertex ids. */
    public static class ESnap
    {
        public final int fromId, toId, weight;
        public final boolean directed;

        ESnap(int fromId, int toId, int weight, boolean directed)
        {
            this.fromId = fromId;
            this.toId = toId;
            this.weight = weight;
            this.directed = directed;
        }
    }

    public final List<VSnap> vertices = new ArrayList<>();
    public final List<ESnap> edges = new ArrayList<>();

    public GraphState(Graph graph)
    {
        for (Vertex v : graph.vertices)
            vertices.add(new VSnap(v.id, v.character, v.x, v.y, v.colorIndex));

        for (Edge e : graph.edges)
        {
            // An undirected edge is stored as a mirrored pair (mirrorEdge != null).
            // Record only the half whose endpoints are in canonical id order so each
            // logical edge appears exactly once. An edge with no mirror is directed.
            if (e.mirrorEdge == null)
                edges.add(new ESnap(e.v1.id, e.v2.id, e.weight, true));
            else if (e.v1.id < e.v2.id)
                edges.add(new ESnap(e.v1.id, e.v2.id, e.weight, false));
        }
    }
}
