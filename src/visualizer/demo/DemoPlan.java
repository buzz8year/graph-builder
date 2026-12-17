package visualizer.demo;

import java.util.*;

/**
 * NOTE:
 * A demo plan is pure data — no UI, no timing, no flags. It is the ordered list of
 * vertices (label + final position + depth) and edges that the self-playing build reveals.
 * Built off the EDT by a {@link DemoStrategy} (via {@link DemoGraphBuilder}) and revealed
 * step-by-step by {@link DemoRunner}. The reveal/settle/walk decisions are strategy
 * behavior, not plan data.
 */
record DemoPlan(List<DemoPlan.VertexSpec> vertices, List<DemoPlan.EdgeSpec> edges)
{
    // NOTE: one vertex to reveal. x/y are screen ints (Vertex stores them as int);
    // z is the pseudo-3D depth.
    record VertexSpec(String label, int x, int y, double z) { }

    // NOTE: one edge to reveal, by index into {@link #vertices}, with its weight.
    record EdgeSpec(int from, int to, int weight) { }
}
