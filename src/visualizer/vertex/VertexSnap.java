package visualizer.vertex;

/**
 * NOTE: Snapshot of a single vertex.
 *
 * @param colorIndex The vertex's palette slot (index into Vertex.HUES) is captured so
 *                   undo/redo restores the *same* color instead of drawing a fresh pastel.
 */
public record VertexSnap(int id, String name, int x, int y, int colorIndex) {}