package visualizer.demo;

import java.util.*;

import visualizer.vertex.Vertex;

/**
 * NOTE: The "heap" demo: the same tree layout, but labels are N distinct 3-digit values
 * arranged into a max-heap, then the delete-max (sift-down) showcase instead of BFS.
 * Settles the layout once edges are in.
 */
final class HeapStrategy implements DemoStrategy
{
    public String name() { return "heap"; }

    public DemoPlan build(Random random, int N, int extraEdges, int gw, int gh)
    {
        return new DemoGraphBuilder(random).buildHeap(N, gw, gh);
    }

    public boolean settlesAfterEdges() { return true; }

    public String walkIntro(ArrayList<Vertex> vs)
    {
        return "Max-heap built. Demo: delete-max (sift-down)...";
    }

    public void runWalk(DemoWalk walk, ArrayList<Vertex> vs) throws Exception
    {
        walk.heapifyDown(vs);
    }
}
