package visualizer.demo;

import visualizer.graph.Graph;

/**
 * NOTE:
 * Resolution point for the demo strategies - the one place that maps a name (or the
 * legacy {@code (treeLayout, heapMode)} pair) to a concrete {@link DemoStrategy}. Keeps
 * the {@code -Ddemo.strategy} / menu / button wiring in one spot so {@link DemoRunner}
 * and {@link Graph} just ask for a strategy and never branch on the type.
 */
public final class DemoStrategies
{
    private static final DemoStrategy TREE    = new BinaryTreeStrategy();
    private static final DemoStrategy SCATTER = new ScatterStrategy();
    private static final DemoStrategy HEAP    = new HeapStrategy();

    private DemoStrategies() { }

    /** NOTE: Map a strategy name to a strategy; null/unknown falls back to "random". */
    public static DemoStrategy forName(String name)
    {
        if (name == null)
            return SCATTER;

        return switch (name) {
            case "binary-tree" -> TREE;
            case "heap" -> HEAP;
            default -> SCATTER;
        };
    }

    /** NOTE: The default strategy from -Ddemo.strategy (null -> scatter). */
    public static DemoStrategy defaultStrategy()
    {
        return forName(System.getProperty("demo.strategy"));
    }

    /** NOTE: Legacy (treeLayout, heapMode) callers map to the matching strategy. */
    public static DemoStrategy legacy(boolean treeLayout, boolean heapMode)
    {
        if (heapMode)
            return HEAP;
        if (treeLayout)
            return TREE;

        return SCATTER;
    }
}
