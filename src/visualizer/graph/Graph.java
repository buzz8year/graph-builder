package visualizer.graph;

import visualizer.*;
import visualizer.theme.Typography;
import visualizer.theme.Palette;
import visualizer.edge.Edge;
import visualizer.edge.EdgeSnap;
import visualizer.vertex.VertexSnap;
import visualizer.edge.EdgeDialog;
import visualizer.label.Display;
import visualizer.label.ModeLabel;
import visualizer.status.StatusPanel;
import visualizer.traversal.Traversal;
import visualizer.vertex.Vertex;
import visualizer.vertex.VertexDialog;

import javax.swing.*;
import java.util.*;
import java.awt.*;


public class Graph extends JPanel
{
    public int x, y;

    public Display display;
    public ModeLabel modeLabel;
    public StatusPanel statusPanel;
    public ArrayList<Edge> edges = new ArrayList<>();
    public ArrayList<Vertex> vertices = new ArrayList<>();
    public ArrayList<Vertex> selected = new ArrayList<>();
    public int nextId = 0; // NOTE: monotonically increasing id

    // NOTE: world z units per depth step handed to each Vertex; tunable: -Ddepth.scale=400
    public static final double DEPTH_SCALE = Double.parseDouble(System.getProperty("depth.scale", "180"));
    public final visualizer.animate.Rotation rotation = new visualizer.animate.Rotation(this);



    public ArrayList<String> results = new ArrayList<>();
    public ArrayList<Vertex> visited = new ArrayList<>();
    public Queue<Vertex> queue = new LinkedList<>();
    public Vertex source;
    public GraphHistory history = new GraphHistory();


    public Graph(ModeLabel modeLabel, StatusPanel statusPanel, Display display)
    {
        this.modeLabel = modeLabel;
        this.statusPanel = statusPanel;
        this.display = display;

        setLayout(null);
        setName("Graph");
        setBackground(Palette.BG);
        setBounds(0, 0, MainFrame.W, MainFrame.H);

        GraphListener gl = new GraphListener(this);
        addMouseListener(gl);

        // NOTE: enables drag-to-rotate
        addMouseMotionListener(gl);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) { relayout3D(); }
        });
    }


    public void addVertex(String name)
    {
        history.push(getState());

        Vertex vertex = new Vertex(this, name);

        // NOTE: Random depth for 3D feel
        vertex.z = (Math.random() * 2 - 1) * DEPTH_SCALE;
        add(vertex);

        // NOTE: Project immediately so the node + its edges are in sync
        vertices.add(vertex);
        relayout3D();
        announce("Add a Vertex");
        markDone();
    }


    public void addEdgeTwice(int weight)
    {
        history.push(getState());

        // NOTE: Create & add edge-component to graph
        Edge edge = new Edge(this, weight, true);
        add(edge);

        // NOTE: Swap selected-vertices to add mirror-edge-component to graph
        swapSelected();

        // NOTE: Create & add mirror-edge-component to graph
        Edge mirror = new Edge(this, weight, false);
        add(mirror);
        edge.startGrow();   // NOTE: animate the new edge growing out from v1

        // NOTE: Push edge to graph-edges-pool, but do not add its mirror
        edges.add(edge);
        edges.add(mirror);

        // NOTE: No need to push to graph-edges-pool, just assign mirror as property to original
        edge.mirrorEdge = mirror;
        mirror.mirrorEdge = edge;

        clearSelected();

        repaint();
        // NOTE: Route the feedback to the result zone instead of announce(): announce()
        // calls modeLabel.update(), which overwrites modeLabel.cmd with a non-mode
        // string ("Connect Vertices") and stops every later vertex pick. Edge
        // creation is a persistent editing mode, so keep "Add an Edge" active and
        // don't mark it "executed" (that would gray out the mode you're still in).
        showResult("Connect Vertices");
    }


    // NOTE: Handle responsive ux actions & populate/depopulate selected-vertices-pool
    public void handleEdge(Vertex vertex)
    {
        // NOTE: Re-clicking an already-picked endpoint deselects it, so a pair can be
        // corrected and the selection pool can never grow past two.
        if (selected.contains(vertex))
        {
            vertex.setState("default");
            selected.remove(vertex);
            repaint();
            return;
        }

        // NOTE: real stored state -> pulsing selection animation
        vertex.setState("selected");
        selected.add(vertex);

        if (selected.size() == 2)
        {
            openEdgeDialog();
            // NOTE: The dialog is modal: addEdgeTwice() clears on OK, but a canceled
            // dialog would otherwise leave the pair stuck at size 2 and silently
            // break every later edge pick. Clear once more so selection always
            // reflects the real state and the next pair starts from a clean pool.
            clearSelected();
        }
    }

    public void swapSelected()
    {
        Vertex v0 = selected.get(0);
        Vertex v1 = selected.get(1);

        selected.set(0, v1);
        selected.set(1, v0);
    }

    // NOTE: Clear selected-vertices-pool
    public void clearSelected()
    {
        // NOTE: back to the stored default state -> stops the animation
        for (Vertex v : selected)
            v.setState("default");

        selected.clear();
    }

    public void openVertexDialog()
    {
        new VertexDialog(this);
    }

    public void openEdgeDialog()
    {
        new EdgeDialog(this);
    }


    // NOTE: Returns a real snapshot of the graph so undo/redo can restore it. The old
    // version returned new GraphState(this) — a wrapper around the live graph —
    // so every pushed state aliased the same mutable object and setState was a
    // no-op self-assignment, which made undo/redo do nothing.
    public GraphState getState()
    {
        return new GraphState(this);
    }

    public void setState(GraphState state)
    {
        removeAll();
        vertices.clear();
        edges.clear();
        selected.clear();
        nextId = 0;

        HashMap<Integer, Vertex> byId = new HashMap<>();
        int maxId = -1;

        for (VertexSnap vs : state.vertices)
        {
            // NOTE: Constructor grabs an id from nextId
            Vertex v = new Vertex(this, vs.name());

            // NOTE: Restore the original id
            v.id = vs.id();
            v.x = vs.x();
            v.y = vs.y();

            // NOTE: restore the palette slot so the vertex keeps its color in history
            v.setColorIndex(vs.colorIndex());
            v.setBounds(v.x - Vertex.D / 2, v.y - Vertex.D / 2, Vertex.D, Vertex.D);

            add(v);
            vertices.add(v);

            byId.put(v.id, v);
            maxId = Math.max(maxId, v.id);
        }

        nextId = maxId + 1;

        for (EdgeSnap es : state.edges)
        {
            Vertex a = byId.get(es.fromId());
            Vertex b = byId.get(es.toId());

            if (a == null || b == null)
                continue;

            // NOTE: A plain edge.
            addEdgeBetween(a, b, es.weight(), es.directed());
        }

        repaint();
    }

    public void undo()
    {
        if (history.canUndo())
            setState(history.undo(getState()));
    }

    public void redo()
    {
        if (history.canRedo())
            setState(history.redo(getState()));
    }

    /**
     * NOTE: The ordered history for the spotlight dropdown: every saved snapshot
     * oldest → newest, with the current state appended last.
     */
    public java.util.List<GraphState> getHistoryStates()
    {
        java.util.List<GraphState> states = new java.util.ArrayList<>(history.getUndoStates());
        states.add(getState()); // the live graph as the final "current" entry
        return states;
    }

    /**
     * NOTE: Jump the graph to the saved state at {@code index} of {@link #getHistoryStates()}.
     * Restoring does not push a new undo entry, so the history list stays stable.
     */
    public void restoreHistoryState(int index)
    {
        java.util.List<GraphState> states = getHistoryStates();
        if (index >= 0 && index < states.size())
            setState(states.get(index));
    }

    // NOTE: Create one logical edge between two given vertices, including its mirror
    // for undirected graphs. Mirrors the inline logic of addEdgeTwice but takes
    // explicit endpoints so undo/redo can rebuild the graph from a snapshot.
    // Reuse the real edge-construction path: Edge(this, weight, labeled) reads
    // its endpoints from graph.selected and performs the full registration
    // (label component, neighbors, connectedEdges, bounds). We stage the
    // endpoints in selected and mirror exactly what addEdgeTwice does so restored
    // edges are indistinguishable from interactively created ones.
    public void addEdgeBetween(Vertex start, Vertex end, int weight, boolean directed)
    {
        selected.clear();
        selected.add(start);
        selected.add(end);

        Edge edge = new Edge(this, weight, true);
        add(edge);
        edges.add(edge);

        if (!directed)
        {
            swapSelected();
            Edge mirror = new Edge(this, weight, false);
            add(mirror);
            edges.add(mirror);
            edge.mirrorEdge = mirror;
            mirror.mirrorEdge = edge;
        }

        clearSelected();
        relayout3D();
        announce("Add an Edge");
        markDone();
    }

    // NOTE: Find the visible (non-mirror) edge connecting two vertices.
    public Edge getEdgeBetween(Vertex a, Vertex b)
    {
        for (Edge e : a.edges)
            if (e.v2 == b)
                return e;

        return null;
    }

    // NOTE: edge hover arbitration
    // Overlapping edge components can swallow each other's entered/exited, so
    // hover is decided centrally: the line CLOSEST to the mouse wins, within
    // EDGE_HOVER_RADIUS of the actual segment. An edge lying under another
    // edge's bounding box is therefore still hoverable. Invisible mirrors of
    // undirected edges are skipped; their drawn originals carry the hover.
    public static final int EDGE_HOVER_RADIUS = 8;
    public Edge hoveredEdge = null;

    public void updateEdgeHover(int gx, int gy)
    {
        Edge best = null;
        double bestD = Double.MAX_VALUE;

        for (Edge e : edges)
        {
            if (e.mirrorEdge != null && !e.labeled)
                continue;

            double d = distToSegment(gx, gy, e.v1.sx, e.v1.sy, e.v2.sx, e.v2.sy);

            if (d < bestD)
            {
                bestD = d;
                best = e;
            }
        }
        if (best != null && bestD <= EDGE_HOVER_RADIUS)
        {
            if (best != hoveredEdge)
            {
                clearEdgeHover();
                hoveredEdge = best;
                best.setHover(true);
            }
        }
        else clearEdgeHover();
    }

    public void clearEdgeHover()
    {
        if (hoveredEdge != null)
        {
            hoveredEdge.setHover(false);
            hoveredEdge = null;
        }
    }

    private static double distToSegment(int px, int py, int x1, int y1, int x2, int y2)
    {
        double dx = x2 - x1, dy = y2 - y1;
        if (dx == 0 && dy == 0)
            return Math.hypot(px - x1, py - y1);

        double t = Math.clamp(((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy), 0, 1);
        return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
    }

    // NOTE: Drive the rounded status zone: show the last applied command (bright), then
    // dim it once that command has finished executing.
    public void announce(String cmd)
    {
        // NOTE: route through ModeLabel: it owns the name and pushes it to the pill, so
        // the floating label and the status pill can never disagree about the command.
        if (modeLabel != null)
            modeLabel.update(cmd);
    }

    public void markDone()
    {
        if (statusPanel != null)
            statusPanel.markExecuted();
    }

    // NOTE: Float an algorithm's output into the right-hand side of the status zone.
    public void showResult(String text)
    {
        if (statusPanel != null)
            statusPanel.showResult(text);
    }



    public void traverseByAlgo()
    {
        // NOTE: a traversal command is now running (bright)
        announce(modeLabel.cmd);
        Traversal traversal = new Traversal(this, modeLabel.cmd);
        Thread thread = new Thread(traversal);
        thread.start();
    }


    public void clear()
    {
        history.push(getState());
        for (Component comp : getComponents())
            if (comp != statusPanel)   // NOTE: keep the status zone; it isn't graph data
                remove(comp);

        // NOTE: The old clear() only removed the Swing components; the model lists
        // kept stale Vertex/Edge references, so the graph looked empty while
        // its data still held the previous contents.
        vertices.clear();
        edges.clear();
        selected.clear();
        source = null;
        nextId = 0;
    }

    // NOTE: Clear the per-run scratch state shared by all traversals. Each run() must
    // call this first, otherwise a second traversal sees the previous run's
    // visited/results/queue and returns stale or empty output.
    // NOTE: Dim all vertices/edges to neutral gray before a traversal so the
    // step-by-step coloring stands out against a flat backdrop.
    public void restoreFromTraversal()
    {
        for (Vertex v : vertices)
            v.setState("default");

        for (Edge e : edges)
            e.setTraversing(false);
    }

    public void clearTraversingEdges()
    {
        for (Edge e : edges)
            e.setTraversing(false);
    }

    public void dimForTraversal()
    {
        for (Vertex v : vertices)
            v.setState("idle");

        repaint();
    }

    public void resetTraversalState()
    {
        results.clear();
        visited.clear();

        queue.clear();
        repaint();
    }

    @Override
    public void paint(Graphics g)
    {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (Vertex v : vertices)
            if (v.hover)
                drawVertexHoverLabel(g2, v);

        for (Edge e : edges)
            if (e.hover)
                drawEdgeHoverLabel(g2, e);

        g2.dispose();
    }

    private void drawVertexHoverLabel(Graphics2D g2, Vertex v)
    {
        String name = v.character == null || v.character.isEmpty()
                ? "Node"
                : v.character;

        // NOTE: entity name first, then the label
        String title = "Vertex: " + name;
        int deg = v.edges.size();

        String sub = deg + (deg == 1 ? " connection" : " connections");
        String coords = "(x: " + v.x + ", y: " + v.y + ", z: " + Math.round(v.z) + ")";

        // NOTE: chat --type-chat
        Font tf = Typography.CHAT_FONT;
        // NOTE: chat --type-annotation
        Font sf = Typography.ANNOT_FONT;

        int tw = g2.getFontMetrics(tf).stringWidth(title);
        int sw = g2.getFontMetrics(sf).stringWidth(sub);
        int cw = g2.getFontMetrics(sf).stringWidth(coords);
        int bw = Math.max(tw, Math.max(sw, cw)) + 18;
        int bh = 48;

        // NOTE: on-screen radius of the disc
        int r = Math.max(2, (int) (Vertex.D * v.scale));
        int bx = v.sx - bw / 2;

        // NOTE: above the disc, in graph coords
        int by = v.sy - r - bh - 6;
        if (bx < 2)
            bx = 2;

        // NOTE: no room above -> drop below
        if (by < 2)
            by = v.sy + r + 6;

        g2.setColor(Palette.PANEL);
        g2.fillRoundRect(bx, by, bw, bh, 12, 12);
        g2.setColor(Palette.BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(bx, by, bw, bh, 12, 12);
        g2.setColor(Palette.TEXT);
        g2.setFont(tf);
        g2.drawString(title, bx + (bw - tw) / 2, by + 16);
        g2.setColor(Palette.MUTED);
        g2.setFont(sf);
        g2.drawString(sub, bx + (bw - sw) / 2, by + 31);
        g2.drawString(coords, bx + (bw - cw) / 2, by + 45);
    }

    private void drawEdgeHoverLabel(Graphics2D g2, Edge e)
    {
        String v1n = (e.v1 != null && e.v1.character != null && !e.v1.character.isEmpty()) ? e.v1.character : "?";
        String v2n = (e.v2 != null && e.v2.character != null && !e.v2.character.isEmpty()) ? e.v2.character : "?";

        // NOTE: undirected edges are stored as mirror pairs
        boolean dir = (e.mirrorEdge == null);

        // NOTE: entity name + endpoints
        String title = "Edge: " + v1n + (dir ? " → " : " — ") + v2n;
        String sub = "weight: " + e.weight + (dir ? " · directed" : " · undirected");

        // NOTE: chat --type-chat
        Font tf = Typography.CHAT_FONT;
        // NOTE: chat --type-annotation
        Font sf = Typography.ANNOT_FONT;

        int tw = g2.getFontMetrics(tf).stringWidth(title);
        int sw = g2.getFontMetrics(sf).stringWidth(sub);
        int bw = Math.max(tw, sw) + 18;
        int bh = 38;

        // NOTE: midpoint of the edge
        int mx = (e.v1.sx + e.v2.sx) / 2;
        int my = (e.v1.sy + e.v2.sy) / 2;
        int bx = mx - bw / 2;

        // NOTE: above the line, in graph coords
        int by = my - bh - 8;
        if (bx < 2) bx = 2;

        // NOTE: no room above -> drop below
        if (by < 2) by = my + 8;

        g2.setColor(Palette.PANEL);
        g2.fillRoundRect(bx, by, bw, bh, 12, 12);

        g2.setColor(Palette.BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(bx, by, bw, bh, 12, 12);

        g2.setColor(Palette.TEXT);
        g2.setFont(tf);
        g2.drawString(title, bx + (bw - tw) / 2, by + 16);

        g2.setColor(Palette.MUTED);
        g2.setFont(sf);
        g2.drawString(sub, bx + (bw - sw) / 2, by + 31);
    }

    // NOTE: The pseudo-3D camera and its rotation live in visualizer.animate.Rotation.
    public void relayout3D() { rotation.relayout3D(); }

    public void rotate(int dx, int dy) { rotation.rotate(dx, dy); }

    public void resetView() { rotation.reset(); }

    // NOTE: The demo and its graph-generation logic now live in
    // visualizer.demo.DemoRunner. Graph keeps a handle plus thin delegators so
    // existing callers (SidePanel, MainFrame) are unchanged.
    public final visualizer.demo.DemoRunner demo = new visualizer.demo.DemoRunner(this);

    public void runDemo()
    {
        demo.runDemo();
    }

    public void runDemo(String pStrategy, int vertexCount)
    {
        demo.runDemo(pStrategy, vertexCount);
    }

    public boolean isDemoRunning()
    {
        return demo.isDemoRunning();
    }

    public void say(String msg)
    {
        SwingUtilities.invokeLater(() -> display.update(msg));
    }

    public void listComponents()
    {
        for (Component comp : getComponents())
            System.out.println(comp);

        for (Vertex v : vertices)
            System.out.println("neighbors: " + v.neighbors);
    }

}
