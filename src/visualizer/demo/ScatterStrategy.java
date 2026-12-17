package visualizer.demo;

import java.util.*;

import visualizer.vertex.Vertex;

/**
 * NOTE: The default "random" demo: a scatter graph with a random-parent spanning tree plus
 * a few cycle-closing edges, then a breadth-first sweep. No settle pass (the scatter has no
 * layered layout to straighten).
 */
final class ScatterStrategy implements DemoStrategy
{
    public String name() { return "random"; }

    public DemoPlan build(Random random, int N, int extraEdges, int gw, int gh)
    {
        return new DemoGraphBuilder(random).buildScatter(N, extraEdges, gw, gh);
    }

    public boolean settlesAfterEdges() { return false; }

    public String walkIntro(ArrayList<Vertex> vs)
    {
        return "Demo: BFS from " + vs.getFirst().character + " ...";
    }

    public void runWalk(DemoWalk walk, ArrayList<Vertex> vs) throws Exception
    {
        walk.bfs(vs, vs.getFirst());
    }
}
