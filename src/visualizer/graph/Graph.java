package visualizer.graph;

import visualizer.*;
import visualizer.edge.Edge;
import visualizer.edge.EdgeDialog;
import visualizer.label.Display;
import visualizer.label.ModeLabel;
import visualizer.status.StatusLabel;
import visualizer.traversal.Traversal;
import visualizer.vertex.Vertex;
import visualizer.vertex.VertexDialog;

import java.util.*;
import javax.swing.*;
import java.awt.*;


public class Graph extends JPanel
{
    public int x, y;

    public Display display;
    public ModeLabel modeLabel;
    public StatusLabel statusLabel;
    public ArrayList<Edge> edges = new ArrayList<>();
    public ArrayList<Vertex> vertices = new ArrayList<>();
    public ArrayList<Vertex> selected = new ArrayList<>();
    public int nextId = 0; // monotonically increasing id

    // Pseudo-3D camera. Vertices carry a world (x,y,z); project() applies yaw
    // (spin about Z) and pitch (tilt about X) then a perspective divide, so the
    // whole scene can be rotated by dragging the background.
    public double yaw = 0, pitch = 0;
    public int cx = 0, cy = 0;          // projection centre (canvas centre)
    public double focal = 900;          // perspective focal length
    // world z units per depth step handed to each Vertex; tunable: -Ddepth.scale=400
    public static final double DEPTH_SCALE = Double.parseDouble(System.getProperty("depth.scale", "400"));
    public static double SIZE_FLOOR = Double.parseDouble(System.getProperty("size.floor", "0.55")); // size multiplier at the farthest depth



    public ArrayList<String> results = new ArrayList<>();
    public ArrayList<Vertex> visited = new ArrayList<>();
    public Queue<Vertex> queue = new LinkedList<>();
    public Vertex source;
    public GraphHistory history = new GraphHistory();


    public Graph(ModeLabel modeLabel, StatusLabel statusLabel, Display display)
    {
        this.modeLabel = modeLabel;
        this.statusLabel = statusLabel;
        this.display = display;

        setLayout(null);
        setName("Graph");
        setBackground(visualizer.ApplicationRunner.BG);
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
        edge.startGrow();   // animate the new edge growing out from v1

        // NOTE: Push edge to graph-edges-pool, but do not add its mirror
        edges.add(edge);
        edges.add(mirror);

        // NOTE: No need to push to graph-edges-pool, just assign mirror as property to original
        edge.mirrorEdge = mirror;
        mirror.mirrorEdge = edge;

        clearSelected();

        repaint();
        // Route the feedback to the result zone instead of announce(): announce()
        // calls modeLabel.update(), which overwrites modeLabel.cmd with a non-mode
        // string ("Connect Vertices") and stops every later vertex pick. Edge
        // creation is a persistent editing mode, so keep "Add an Edge" active and
        // don't mark it "executed" (that would grey out the mode you're still in).
        showResult("Connect Vertices");
    }


    // NOTE: Handle responsive ux actions & populate/depopulate selected-vertices-pool
    public void handleEdge(Vertex vertex)
    {
        // Re-clicking an already-picked endpoint deselects it, so a pair can be
        // corrected and the selection pool can never grow past two.
        if (selected.contains(vertex))
        {
            vertex.setState("default");
            selected.remove(vertex);
            repaint();
            return;
        }

        vertex.setState("selected");   // real stored state -> pulsing selection animation
        selected.add(vertex);

        if (selected.size() == 2)
        {
            openEdgeDialog();
            // The dialog is modal: addEdgeTwice() clears on OK, but a cancelled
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
        for (Vertex v : selected)
            v.setState("default");   // back to the stored default state -> stops the animation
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

        for (GraphState.VSnap vs : state.vertices)
        {
            // NOTE: Constructor grabs an id from nextId
            Vertex v = new Vertex(this, vs.name);
            // NOTE: Restore the original id
            v.id = vs.id;
            v.x = vs.x;
            v.y = vs.y;
            // restore the palette slot so the vertex keeps its colour in history
            v.setColorIndex(vs.colorIndex);

            v.setBounds(v.x - Vertex.D / 2, v.y - Vertex.D / 2, Vertex.D, Vertex.D);

            add(v);
            vertices.add(v);

            byId.put(v.id, v);
            maxId = Math.max(maxId, v.id);
        }

        nextId = maxId + 1;

        for (GraphState.ESnap es : state.edges)
        {
            Vertex a = byId.get(es.fromId);
            Vertex b = byId.get(es.toId);
            if (a == null || b == null)
                continue;
            addEdgeBetween(a, b, es.weight, es.directed);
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
     * The ordered history for the spotlight dropdown: every saved snapshot
     * oldest → newest, with the current state appended last.
     */
    public java.util.List<GraphState> getHistoryStates()
    {
        java.util.List<GraphState> states = new java.util.ArrayList<>(history.getUndoStates());
        states.add(getState()); // the live graph as the final "current" entry
        return states;
    }

    /**
     * Jump the graph to the saved state at {@code index} of {@link #getHistoryStates()}.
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
        else
            clearEdgeHover();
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
        double t = Math.max(0, Math.min(1, ((px - x1) * dx + (py - y1) * dy)
                                        / (dx * dx + dy * dy)));
        return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
    }

    // Drive the rounded status zone: show the last applied command (bright), then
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
        if (statusLabel != null)
            statusLabel.markExecuted();
    }

    // Float an algorithm's output into the right-hand side of the status zone.
    public void showResult(String text)
    {
        if (statusLabel != null)
            statusLabel.showResult(text);
    }



    public void traverseByAlgo()
    {
        announce(modeLabel.cmd);          // a traversal command is now running (bright)
        Traversal traversal = new Traversal(this, modeLabel.cmd);
        Thread thread = new Thread(traversal);
        thread.start();
    }


    public void clear()
    {
        history.push(getState());
        for (Component comp : getComponents())
            if (comp != statusLabel)   // keep the status zone; it isn't graph data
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

    // NOTE: Map a world point (x,y,z) to screen (sx,sy) + perspective scale + depth.
    public double[] project(double x, double y, double z)
    {
        double cy_ = Math.cos(yaw),  sy_ = Math.sin(yaw);
        double cp  = Math.cos(pitch), sp = Math.sin(pitch);

        // NOTE: x,y are panel coordinates: rotate about the canvas centre so the
        // un-rotated view (yaw=pitch=0) reproduces the original 2D layout.
        double ox = x - cx;
        double oy = y - cy;

        // yaw about the Z axis
        double x1 = ox * cy_ - oy * sy_;
        double y1 = ox * sy_ + oy * cy_;
        double z1 = z;

        // pitch about the X axis
        double x2 = x1;
        double y2 = y1 * cp - z1 * sp;
        double z2 = y1 * sp + z1 * cp;

        double depth = focal + z2;
        if (depth < 1) depth = 1;
        double s = focal / depth;

        double sx = cx + x2 * s;
        double sy = cy + y2 * s;
        return new double[]{ sx, sy, s, z2 };
    }

    // NOTE: Recompute every vertex/edge screen position from the camera and redraw.
    public void relayout3D()
    {
        int gw = getWidth(), gh = getHeight();
        cx = gw / 2;
        cy = gh / 2;

        final int PAD = 100;                       // keep every vertex this far inside the frame
        double areaW = Math.max(1, gw - 2 * PAD);
        double areaH = Math.max(1, gh - 2 * PAD);

        // Pass 1: project the RAW world coords at the current yaw/pitch and stash
        // the on-screen centre + perspective scale per vertex. Rotation changes the
        // projected extents, so we fit in screen space to keep every vertex visible.
        int n = vertices.size();
        double[] sx0 = new double[n], sy0 = new double[n], sc0 = new double[n], dp0 = new double[n];
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        int idx = 0;
        for (Vertex v : vertices)
        {
            double[] p = project(v.x, v.y, v.z);
            sx0[idx] = p[0]; sy0[idx] = p[1]; sc0[idx] = p[2]; dp0[idx] = p[3]; idx++;
            if (p[0] < minX) minX = p[0];
            if (p[0] > maxX) maxX = p[0];
            if (p[1] < minY) minY = p[1];
            if (p[1] > maxY) maxY = p[1];
        }

        double ks = 1.0, bcx = cx, bcy = cy;
        if (n > 0)
        {
            bcx = (minX + maxX) / 2.0;
            bcy = (minY + maxY) / 2.0;

            // Iterate: the drawn disc half-extent (D * scale0 * ks / 2) grows with ks,
            // so fit the centre bounding box *inflated by the disc radius* into the
            // padded area. A few refinements converge; this guarantees the discs (not
            // just their centres) stay >= PAD from the frame edge at any rotation.
            for (int iter = 0; iter < 4; iter++)
            {
                double maxHalf = 0;
                for (int j = 0; j < n; j++)
                {
                    double szj = Math.max(10, Vertex.D * sc0[j] * ks);
                    maxHalf = Math.max(maxHalf, szj / 2.0);
                }
                double bw = Math.max(1, (maxX + maxHalf) - (minX - maxHalf));
                double bh = Math.max(1, (maxY + maxHalf) - (minY - maxHalf));
                ks = Math.min(areaW / bw, areaH / bh);
                ks = Math.max(0.02, Math.min(4.0, ks));
            }
        }

        // Pass 2: recentre the projected bounding box on the panel and scale it to
        // fit the padded area, so the whole scene stays within the frame for any
        // rotation or window size. Disc size zooms with the scene (scale0 * ks).
        // Depth fade is normalized across the current scene's camera depths:
        // nearest vertex -> depthFade 1 (opaque), farthest -> 0 (most transparent).
        double minD = Double.MAX_VALUE, maxD = -Double.MAX_VALUE;
        for (int i = 0; i < idx; i++)
        {
            if (dp0[i] < minD) minD = dp0[i];
            if (dp0[i] > maxD) maxD = dp0[i];
        }

        idx = 0;
        for (Vertex v : vertices)
        {
            v.sx = (int) (cx + (sx0[idx] - bcx) * ks);
            v.sy = (int) (cy + (sy0[idx] - bcy) * ks);
            // Depth size ramp: on top of the perspective scale, far vertices
            // shrink toward SIZE_FLOOR of their normal drawn size (nearest keep
            // full size). v.scale feeds Vertex.paintComponent (disc + rings) and
            // the fit iteration below, so the whole scene scales coherently.
            v.scale = sc0[idx] * ks * (SIZE_FLOOR + (1.0 - SIZE_FLOOR) * v.depthFade);
            v.depth = dp0[idx];
            v.depthFade = (maxD == minD) ? 1.0
                    : Math.max(0.0, Math.min(1.0, (maxD - dp0[idx]) / (maxD - minD)));
            int sz = Math.max(10, (int) (Vertex.D * v.scale));
            v.setBounds(v.sx - sz / 2, v.sy - sz / 2, sz, sz);
            idx++;
        }

        for (Edge e : edges)
        {
            if (e.v1 == null || e.v2 == null)
                continue;
            e.handleCoordinates();
            if (e.label != null)
            {
                int lx = (e.v1.sx + e.v2.sx) / 2;
                int ly = (e.v1.sy + e.v2.sy) / 2;
                e.label.setBounds(lx - 10, ly - 10, 20, 20);
            }
        }

        // NOTE: painter's algorithm + correct hit-testing
        applyZOrder();
        repaint();
    }

    // NOTE: Rotate the camera by a drag delta (pixels).
    public void applyZOrder()
    {
        Component[] comps = getComponents();
        // Swing z-order index 0 is the FRONTMOST (painted last, gets mouse first),
        // so sort DESCENDING by zRank: nearest node -> index 0, farthest node ->
        // higher, edges/labels (lowest zRank) -> the back.
        java.util.Arrays.sort(comps, java.util.Comparator.comparingDouble(this::zRank).reversed());
        for (int i = 0; i < comps.length; i++)
            setComponentZOrder(comps[i], i);
    }

    private double zRank(Component c)
    {
        if (c instanceof Vertex) return 1000.0 - ((Vertex) c).depth;
        if (c instanceof Edge)
        {
            Edge e = (Edge) c;
            double mid = ((e.v1 != null ? e.v1.depth : 0) + (e.v2 != null ? e.v2.depth : 0)) / 2.0;
            return -mid;
        }
        return 500.0;
    }

    public void rotate(int dx, int dy)
    {
        yaw  += dx * 0.01;
        pitch += dy * 0.01;
        if (pitch >  Math.PI / 2) pitch =  Math.PI / 2;
        if (pitch < -Math.PI / 2) pitch = -Math.PI / 2;
        relayout3D();
    }

    // Paint edges/vertices/edge-labels (super.paint), then draw each hovered
    // vertex's label here in graph coordinates. Vertices are tiny D x D panels,
    // so their own paintComponent can't show a label box above the disc (it gets
    // clipped to the component bounds) -- drawing it on the Graph avoids that.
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
        String name = (v.character == null || v.character.isEmpty()) ? "Node" : v.character;
        String title = "Vertex: " + name;   // entity name first, then the label
        int deg = v.edges.size();
        String sub = deg + (deg == 1 ? " connection" : " connections");
        String coords = "(x: " + v.x + ", y: " + v.y + ", z: " + Math.round(v.z) + ")";

        Font tf = visualizer.ApplicationRunner.CHAT_FONT;   // chat --type-chat
        Font sf = visualizer.ApplicationRunner.ANNOT_FONT;   // chat --type-annotation
        int tw = g2.getFontMetrics(tf).stringWidth(title);
        int sw = g2.getFontMetrics(sf).stringWidth(sub);
        int cw = g2.getFontMetrics(sf).stringWidth(coords);
        int bw = Math.max(tw, Math.max(sw, cw)) + 18;
        int bh = 48;

        int r = Math.max(2, (int) (Vertex.D * v.scale));   // on-screen radius of the disc
        int bx = v.sx - bw / 2;
        int by = v.sy - r - bh - 6;                        // above the disc, in graph coords
        if (bx < 2) bx = 2;
        if (by < 2) by = v.sy + r + 6;                     // no room above -> drop below

        g2.setColor(visualizer.ApplicationRunner.PANEL);
        g2.fillRoundRect(bx, by, bw, bh, 12, 12);
        g2.setColor(ApplicationRunner.BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(bx, by, bw, bh, 12, 12);
        g2.setColor(visualizer.ApplicationRunner.TEXT);
        g2.setFont(tf);
        g2.drawString(title, bx + (bw - tw) / 2, by + 16);
        g2.setColor(visualizer.ApplicationRunner.MUTED);
        g2.setFont(sf);
        g2.drawString(sub, bx + (bw - sw) / 2, by + 31);
        g2.drawString(coords, bx + (bw - cw) / 2, by + 45);
    }

    private void drawEdgeHoverLabel(Graphics2D g2, Edge e)
    {
        String v1n = (e.v1 != null && e.v1.character != null && !e.v1.character.isEmpty()) ? e.v1.character : "?";
        String v2n = (e.v2 != null && e.v2.character != null && !e.v2.character.isEmpty()) ? e.v2.character : "?";
        boolean dir = (e.mirrorEdge == null);   // undirected edges are stored as mirror pairs
        String title = "Edge: " + v1n + (dir ? " → " : " — ") + v2n;   // entity name + endpoints
        String sub = "weight: " + e.weight + (dir ? " · directed" : " · undirected");

        Font tf = visualizer.ApplicationRunner.CHAT_FONT;   // chat --type-chat
        Font sf = visualizer.ApplicationRunner.ANNOT_FONT;   // chat --type-annotation
        int tw = g2.getFontMetrics(tf).stringWidth(title);
        int sw = g2.getFontMetrics(sf).stringWidth(sub);
        int bw = Math.max(tw, sw) + 18;
        int bh = 38;

        int mx = (e.v1.sx + e.v2.sx) / 2;       // midpoint of the edge
        int my = (e.v1.sy + e.v2.sy) / 2;
        int bx = mx - bw / 2;
        int by = my - bh - 8;                    // above the line, in graph coords
        if (bx < 2) bx = 2;
        if (by < 2) by = my + 8;                 // no room above -> drop below

        g2.setColor(visualizer.ApplicationRunner.PANEL);
        g2.fillRoundRect(bx, by, bw, bh, 12, 12);
        g2.setColor(ApplicationRunner.BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(bx, by, bw, bh, 12, 12);
        g2.setColor(visualizer.ApplicationRunner.TEXT);
        g2.setFont(tf);
        g2.drawString(title, bx + (bw - tw) / 2, by + 16);
        g2.setColor(visualizer.ApplicationRunner.MUTED);
        g2.setFont(sf);
        g2.drawString(sub, bx + (bw - sw) / 2, by + 31);
    }

    public void resetView()
    {
        yaw = 0; pitch = 0;
        relayout3D();
    }

    // NOTE: Slowed random DEMO
    // Builds a random graph *step by step* (vertices, then edges), runs a BFS
    // lighting the nodes one at a time, then gently spins the camera so the
    // pseudo-3D is obvious. Runs on a worker thread; every UI mutation is posted
    // to the EDT with a human-friendly pause between steps.
    // Human-friendly pacing by default; override with -Ddemo.node/-Ddemo.edge/-Ddemo.step
    // (milliseconds) to speed the demo up for automated checks.
    public static long DEMO_NODE_MS = Long.getLong("demo.node", 140L);
    public static long DEMO_EDGE_MS = Long.getLong("demo.edge", 90L);
    public static long DEMO_STEP_MS = Long.getLong("demo.step", 120L);

    private Random demoRnd = new Random();
    private volatile boolean demoRunning = false;
    public boolean isDemoRunning() { return demoRunning; }

    public void runDemo()                       { runDemo(null, 0); }

    // NOTE: strategy picks the generation approach: "binary-tree" builds a
    // complete binary tree (index i -> parent (i-1)/2); "heap" builds the same
    // complete-binary-tree layout but paints 3-digit numbers that already form a
    // max-heap, then showcases delete-max via a sift-down instead of BFS; anything
    // else - e.g. "random" from the classic ShowDemo button - keeps the spanning-tree
    // + cycle-closing scatter. null falls back to -Ddemo.strategy.
    public void runDemo(String pStrategy, int vertexCount)
    {
        if (demoRunning)
        {
            clear();
            demoRunning = false;
        }
        demoRunning = true;

        final String strategy = (pStrategy != null) ? pStrategy
                : System.getProperty("demo.strategy", "binary-tree");
        // Vertex count, tunable: -Ddemo.nodes=50 (default 50)
        final int N = (vertexCount > 0) ? vertexCount : Integer.getInteger("demo.nodes", 50);
        // Extra (non-tree) edges beyond the spanning tree: -Ddemo.edges (default N/2)
        final int EXTRA_EDGES = Integer.getInteger("demo.edges", N / 2);
        final boolean heapMode = strategy.equals("heap");
        final boolean treeLayout = strategy.equals("binary-tree") || heapMode;   // both use the complete-binary-tree slot layout
        Thread t = new Thread(() -> {
            try
            {
                clear();
                final ArrayList<Vertex> vs = new ArrayList<>();

                // NOTE: for the heap demo, pre-arrange N distinct 3-digit values
                // into a max-heap array so slot i already holds a value >= its
                // children; the build loop then just paints those numbers on nodes.
                final int[] heapVals = new int[N];
                if (heapMode)
                {
                    java.util.List<Integer> pool = new java.util.ArrayList<>();
                    java.util.HashSet<Integer> used = new java.util.HashSet<>();
                    while (pool.size() < N)
                    {
                        int vv = 100 + demoRnd.nextInt(900);
                        if (used.add(vv)) pool.add(vv);
                    }
                    java.util.Collections.shuffle(pool, demoRnd);
                    for (int i = 0; i < N; i++) heapVals[i] = pool.get(i);
                    buildMaxHeap(heapVals);
                }

                // Binary tree: a complete tree of N nodes has ceil(N/2) internal
                // levels, so lay out one row per level, children centred under
                // their parent. Depth grows with level -> deeper rows sit further
                // from the camera (z), which the hue/saturation + size ramps read.
                final int treeLevels = (N > 1) ? (int) Math.ceil(Math.log(N + 1) / Math.log(2)) : 1;

                say("Demo: adding vertices...");
                for (int i = 0; i < N; i++)
                {
                    final int idx = i;
                    final String name = heapMode ? String.valueOf(heapVals[idx]) : "N" + idx;
                    final int level = (idx > 0) ? (int) (Math.log(idx + 1) / Math.log(2)) : 0;
                    SwingUtilities.invokeAndWait(() -> {
                        // Spread vertices across the *actual* canvas (the panel fills
                        // the whole frame now), leaving margins for the menu + status bar.
                        int gw = getWidth(), gh = getHeight();
                        int mx = 90;                       // side margin: vertex radius + label
                        int top = 60, bot = 90;            // clear the menu bar / status zone
                        if (treeLayout)
                        {
                            int lvl = Math.min(level, treeLevels - 1);
                            if (lvl >= treeLevels) lvl = treeLevels - 1;
                            int firstOfLevel = (1 << lvl) - 1;
                            int countAtLevel = Math.min(1 << lvl, N - firstOfLevel);
                            int posInLevel = idx - firstOfLevel;
                            int slots = Math.max(1, countAtLevel);
                            double frac = (posInLevel + 0.5) / slots;   // 0..1 across the row
                            double rowFrac = (treeLevels == 1) ? 0.5 : (double) lvl / (treeLevels - 1);
                            x = (int) (mx + frac * Math.max(1, gw - 2 * mx));
                            y = (int) (top + rowFrac * Math.max(1, gh - top - bot));
                        }
                        else
                        {
                            x = mx + demoRnd.nextInt(Math.max(1, gw - 2 * mx));
                            y = top + demoRnd.nextInt(Math.max(1, gh - top - bot));
                        }
                        Vertex v = new Vertex(this, name);
                        if (treeLayout)
                        {
                            // deeper levels = further away; small jitter keeps rows
                            // from looking perfectly flat
                            v.z = DEPTH_SCALE * (1.0 - 2.0 * level / Math.max(1, treeLevels - 1))
                                + (Math.random() * 2 - 1) * DEPTH_SCALE * 0.85;
                        }
                        else
                            v.z = (Math.random() * 2 - 1) * DEPTH_SCALE;
                        vertices.add(v);
                        add(v);
                        relayout3D();
                        vs.add(v);
                    });
                    Thread.sleep(DEMO_NODE_MS);
                }

                say("Demo: connecting edges...");

                // NOTE: spanning tree - parent (i-1)/2 for a binary tree,
                // random earlier vertex otherwise
                for (int i = 1; i < N; i++)
                {
                    final Vertex a = vs.get(i);
                    final Vertex b = treeLayout
                            ? vs.get((i - 1) / 2)
                            : vs.get(demoRnd.nextInt(i));
                    final int w = 1 + demoRnd.nextInt(9);
                    SwingUtilities.invokeAndWait(() -> addEdgeBetween(a, b, w, false));
                    Thread.sleep(DEMO_EDGE_MS);
                }

                // NOTE: cycle-closing random edges (count scales with N);
                // a tree has no cycles, so this only applies to the random strategy
                for (int k = 0; k < (treeLayout ? 0 : EXTRA_EDGES); k++)
                {
                    int ai = demoRnd.nextInt(N), bi = demoRnd.nextInt(N);
                    if (ai == bi) continue;
                    final Vertex a = vs.get(ai), b = vs.get(bi);
                    final int w = 1 + demoRnd.nextInt(9);
                    SwingUtilities.invokeAndWait(() -> addEdgeBetween(a, b, w, false));
                    Thread.sleep(DEMO_EDGE_MS);
                }

                if (treeLayout) relayout3D();   // straighten the tree/heap once every node exists
                SwingUtilities.invokeAndWait(() -> {
                    for (Vertex v : vs) { v.setState("default"); v.setState("idle"); }
                });
                Thread.sleep(400);

                if (heapMode)
                {
                    say("Max-heap built. Demo: delete-max (sift-down)...");
                    demoHeapifyDown(vs);
                }
                else
                {
                    say("Demo: BFS from " + vs.get(0).character + " ...");
                    demoBFS(vs, vs.get(0));
                }

                SwingUtilities.invokeAndWait(() -> {
                    // NOTE: back to pastel color hues
                    for (Vertex v : vs) v.setState("default");
                });
                Thread.sleep(400);

                // NOTE: Leave the tree standing in a gentle 3D tilt and hand control to
                // the user: drag the background (mouse down + move, release on up)
                // to rotate; drag a node to move it. The graph is NOT cleared.
                say("Demo complete — drag background to rotate, drag a node to move it.");

                // NOTE: no showcase spin on demo completion -- the finished
                // graph stays in the flat, un-rotated view (drag still rotates).
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            finally
            {
                demoRunning = false;
            }
        });
        t.start();
    }

    // NOTE: Breadth-first walk that recolours nodes as it goes,
    // with pauses so a human can follow each step.
    private void demoBFS(ArrayList<Vertex> all, Vertex root) throws Exception
    {
        LinkedList<Vertex> q = new LinkedList<>();
        HashSet<Vertex> seen = new HashSet<>();
        q.add(root); seen.add(root);
        SwingUtilities.invokeAndWait(() -> root.setState("source"));

        while (!q.isEmpty())
        {
            Vertex v = q.poll();
            SwingUtilities.invokeAndWait(() -> v.setState("current"));
            Thread.sleep(DEMO_STEP_MS);
            for (Vertex nb : v.neighbors)
            {
                if (!seen.contains(nb))
                {
                    seen.add(nb); q.add(nb);
                    SwingUtilities.invokeAndWait(() -> nb.setState("visited"));
                }
            }
            SwingUtilities.invokeAndWait(() -> v.setState("result"));
        }
    }

    // NOTE: classic bottom-up build-max-heap on the array in place (parent >=
    // children). Used only to seed the heap demo's node labels.
    private static void buildMaxHeap(int[] a)
    {
        for (int i = a.length / 2 - 1; i >= 0; i--)
        {
            int v = a[i], c;
            while ((c = 2 * i + 1) < a.length)
            {
                if (c + 1 < a.length && a[c + 1] > a[c]) c++;
                if (a[c] <= v) break;
                a[i] = a[c]; i = c;
            }
            a[i] = v;
        }
    }

    // NOTE: heap value helper - the node label IS the stored number.
    private static int heapVal(Vertex v) { return Integer.parseInt(v.character); }

    // NOTE: delete-max showcase. The root (the maximum) is "removed" by moving
    // the last leaf's value up to the root, then that value sifts down along the
    // larger-child path until the max-heap property is restored. The tree itself
    // stays intact (no vertices are deleted), so the result is easy to read.
    private void demoHeapifyDown(ArrayList<Vertex> vs) throws Exception
    {
        final int n = vs.size();
        if (n < 2) return;

        // demote the root: copy the last leaf's value into the root slot
        SwingUtilities.invokeAndWait(() -> {
            setHeapVal(vs.get(0), heapVal(vs.get(n - 1)));
            vs.get(0).setState("current");
        });
        say("Root holds the last leaf - sifting it down...");
        Thread.sleep(DEMO_STEP_MS * 4);

        int i = 0;
        while (true)
        {
            int l = 2 * i + 1, r = 2 * i + 2, largest = i;
            if (l < n && heapVal(vs.get(l)) > heapVal(vs.get(largest))) largest = l;
            if (r < n && heapVal(vs.get(r)) > heapVal(vs.get(largest))) largest = r;
            if (largest == i) break;                       // heap property restored

            final int from = i, to = largest;
            SwingUtilities.invokeAndWait(() -> {
                vs.get(from).setState("visited");
                vs.get(to).setState("current");
            });
            say("Swap " + vs.get(from).character + " down past child " + vs.get(to).character);
            Thread.sleep(DEMO_STEP_MS * 3);

            SwingUtilities.invokeAndWait(() -> {
                int tmp = heapVal(vs.get(from));
                setHeapVal(vs.get(from), heapVal(vs.get(to)));
                setHeapVal(vs.get(to), tmp);
                vs.get(from).setState("result");
            });
            Thread.sleep(DEMO_STEP_MS * 2);
            i = largest;
        }

        final int leaf = i;
        SwingUtilities.invokeAndWait(() -> {
            vs.get(leaf).setState("result");
            for (int k = 0; k < Math.min(leaf, n); k++) vs.get(k).setState("default");
        });
        say("Sift-down complete - max-heap property holds again.");
    }

    // NOTE: repaint a vertex's displayed number (label + hover-label source).
    private static void setHeapVal(Vertex v, int val)
    {
        String s = String.valueOf(val);
        v.character = s;
        v.label.setText(s);
        v.label.setName("VertexLabel " + s);
        v.repaint();
    }

    private void say(String msg)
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
