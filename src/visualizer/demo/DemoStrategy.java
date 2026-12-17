package visualizer.demo;

import java.util.*;

import visualizer.vertex.Vertex;

/**
 * NOTE:
 * Strategy contract for the self-playing demo. Each concrete strategy encapsulates one
 * way to build the demo graph AND the walk-through that best shows it, so {@link DemoRunner}
 * drives the whole demo by calling these methods with no {@code if (treeLayout)} /
 * {@code if (heapMode)} branching. The old type-code switch is replaced by polymorphism.
 * <p>
 * Implementations: {@link ScatterStrategy} ("random"), {@link BinaryTreeStrategy}
 * ("binary-tree"), {@link HeapStrategy} ("heap"). Resolve one via {@link DemoStrategies}.
 */
interface DemoStrategy
{
    /** NOTE: Stable id, e.g. "random" / "binary-tree" / "heap" (used by the resolver). */
    String name();

    /**
     * NOTE: Produce the demo plan for N vertices. {@code random} is the runner's seeded
     * generator; gw/gh are the canvas size captured on the EDT. Each strategy consumes
     * {@code random} in a fixed order so the demo keeps its feel.
     */
    DemoPlan build(Random random, int N, int extraEdges, int gw, int gh);

    /** NOTE: Status-bar message shown right before the walk runs. */
    String walkIntro(ArrayList<Vertex> vs);

    /** NOTE: Run this strategy's animated walk on the built vertices. */
    void runWalk(DemoWalk walk, ArrayList<Vertex> vs) throws Exception;

    /** NOTE: Whether the reveal does a final relayout3D settle once edges are in
     * (true for the layered tree/heap layouts, false for the scatter). */
    boolean settlesAfterEdges();
}
