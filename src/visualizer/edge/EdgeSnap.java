package visualizer.edge;

/**
 * NOTE: Snapshot of a single logical edge, referenced by its endpoint vertex ids.
 */
public record EdgeSnap(int fromId, int toId, int weight, boolean directed) {}