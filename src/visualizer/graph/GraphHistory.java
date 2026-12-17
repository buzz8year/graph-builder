package visualizer.graph;

import java.util.Collections;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * NOTE: Dual-stack undo/redo manager holding {@link GraphState} snapshots.
 *
 * <p>The caller ({@link Graph}) pushes the *pre-mutation* snapshot via
 * {@link #push(GraphState)} before every edit. {@link #undo(GraphState)} moves the
 * current state onto the redo stack and returns the previous one; {@link #redo(GraphState)}
 * is the symmetric operation. The history stays decoupled from the live graph — it only
 * stores immutable snapshots.
 */
public class GraphHistory
{
    private final Deque<GraphState> undoStack = new ArrayDeque<>();
    private final Deque<GraphState> redoStack = new ArrayDeque<>();

    public void push(GraphState state)
    {
        undoStack.push(state);
        redoStack.clear();
    }

    public boolean canUndo()
    {
        return !undoStack.isEmpty();
    }

    public boolean canRedo()
    {
        return !redoStack.isEmpty();
    }

    /** NOTE: Move {@code current} onto the redo stack and return the previous state. */
    public GraphState undo(GraphState current)
    {
        redoStack.push(current);
        return undoStack.pop();
    }

    /** NOTE: Move {@code current} onto the undo stack and return the next state. */
    public GraphState redo(GraphState current)
    {
        undoStack.push(current);
        return redoStack.pop();
    }

    /**
     * NOTE: A non-destructive view of the saved snapshots, ordered oldest → newest.
     *
     * <p>{@code push} uses {@code ArrayDeque.push} (add-first), so the head is the
     * newest entry; iterating yields newest → oldest, which we reverse.
     */
    public List<GraphState> getUndoStates()
    {
        List<GraphState> states = new ArrayList<>(this.undoStack);
        Collections.reverse(states);
        return states;
    }
}