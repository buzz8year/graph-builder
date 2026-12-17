package visualizer.demo;

import java.util.*;

import visualizer.vertex.Vertex;

/**
 * NOTE: The "binary-tree" demo: a complete binary tree laid out one row per level with
 * "N"+idx labels, then a breadth-first sweep. Settles the layout once edges are in.
 */
final class BinaryTreeStrategy implements DemoStrategy
{
    public String name() { return "binary-tree"; }

    public DemoPlan build(Random random, int N, int extraEdges, int gw, int gh)
    {
        return new DemoGraphBuilder(random).buildTree(N, gw, gh);
    }

    public String walkIntro(ArrayList<Vertex> vs)
    {
        return "Demo: BFS from " + vs.getFirst().character + " ...";
    }

    public void runWalk(DemoWalk walk, ArrayList<Vertex> vs) throws Exception
    {
        walk.bfs(vs, vs.getFirst());
    }

    public boolean settlesAfterEdges() { return true; }
}
