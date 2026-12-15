package visualizer.vertex;

import visualizer.edge.Edge;
import visualizer.graph.Graph;

import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Vertex extends JPanel
{
    public static int D = Integer.getInteger("node.size", 40);   // default node diameter (px)
    public static int GLOW = Integer.getInteger("glow", 45);      // glow strength (peak alpha)
    public static long PULSE_MS = Long.getLong("pulse.ms", 33L);  // hover/select animation frame interval
    public static double HOVER_B_MIN = Double.parseDouble(System.getProperty("hover.b.min", "0.9")); // brightness multiplier at the trough
    public static double HOVER_B_MAX = Double.parseDouble(System.getProperty("hover.b.max", "2.0")); // brightness multiplier at the crest
    public static double SAT_FLOOR = Double.parseDouble(System.getProperty("sat.floor", "0.25"));  // saturation multiplier at the farthest depth

    public Graph graph;
    public JLabel label;
    public String character;
    public int id; // stable unique identifier within the graph (assigned by
                   // Graph.nextId); used for identity-preserving undo/redo.

    // Pseudo-3D: x,y are world coordinates; z is depth. Graph.project() maps
    // (x,y,z) to on-screen (sx,sy) plus a perspective scale factor.
    public double z = 0;
    public int sx, sy;
    public double scale = 1.0;
    public double depth = 0;   // camera-space depth used for perspective size
    public double depthFade = 1.0;   // 1 = nearest in the current scene, 0 = farthest

    // Visual state drives the node colour during a traversal / demo.
    public String state = "default";
    public Color randomColor = pastelHue(); // per-vertex pastel hue
    public int colorIndex = -1;             // slot in HUES; -1 = custom / not from the palette

    // hover / selection animation
    public boolean hover = false;
    private float pulse = 0f;
    private javax.swing.Timer timer;

    // (Re)start the shared pulse timer that drives BOTH the hover and the
    // selection animation. A selected vertex keeps pulsing even when it is not
    // hovered, so the motion reflects the real stored state, not a one-off.
    private void startPulse()
    {
        if (timer == null)
            timer = new javax.swing.Timer((int) PULSE_MS, e -> { pulse += 0.16f; repaint(); });
        timer.start();
    }

    // Stop the pulse and reset its phase only when nothing else animates us
    // (neither hover nor the "selected" state is active).
    private void stopPulseIfIdle()
    {
        if (timer != null && !hover && !state.equals("selected"))
        {
            timer.stop();
            pulse = 0f;
        }
    }

    public void setHover(boolean h)
    {
        if (this.hover == h)
            return;
        this.hover = h;
        if (h)
            startPulse();
        else
            stopPulseIfIdle();   // leaving hover keeps the pulse if still selected
        repaint();
        graph.repaint();   // Graph.paint draws/clears the hover label for this vertex
    }
    public final java.util.Map<String,Color> colors = new java.util.HashMap<>();
    {
        // State colours copied from the chat window's system-colour set.
        colors.put("default", visualizer.ApplicationRunner.ACCENT);   // system blue
        colors.put("selected", visualizer.ApplicationRunner.TEXT);    // near-white
        colors.put("source",  visualizer.ApplicationRunner.ACCENT2);  // system green
        colors.put("visited", visualizer.ApplicationRunner.DANGER);   // system red
        colors.put("current", visualizer.ApplicationRunner.WARNING);  // system yellow
        colors.put("result",  visualizer.ApplicationRunner.ACCENT2);
        colors.put("idle", new Color(80, 80, 80));   // neutral gray before traversal
    }
    public ArrayList<Vertex> neighbors = new ArrayList<>();
    public int x;
    public int y;

    public ArrayList<Edge> edges = new ArrayList<>();


    public Vertex(Graph graph, String name)
    {
        this.graph = graph;
        this.character = name;
        this.id = graph.nextId++;
        assignPaletteColor();             // pastel hue, remembered by index
        x = graph.x;
        y = graph.y;
        this.sx = x; this.sy = y; this.scale = 1;

        setLayout(null);
        setOpaque(false);                       // only the disc shows, no black square
        setBounds(x - D/2, y - D/2, D, D);
        setName("Vertex " + name);

        addMouseListener(new VertexListener(graph, this));

        label = new VertexLabel(name);
        add(label);
    }


    /** Per-vertex hue: the chat palette is a fixed system-colour set, so this
     *  cycles through those colours instead of drawing a random pastel. */
    // NOTE: The base palette is a fixed array and each vertex remembers its
    // slot in it (colorIndex) instead of just a Color. GraphState carries that
    // index through undo/redo, so restoring a state repaints the *same* hue
    // rather than drawing a fresh random pastel. pastelHue() stays for
    // callers that want a random pick.
    public static final Color[] HUES = {
            visualizer.ApplicationRunner.ACCENT,    // system blue
            visualizer.ApplicationRunner.ACCENT2,   // system green
            visualizer.ApplicationRunner.WARNING,   // system yellow
            visualizer.ApplicationRunner.DANGER,    // system red
            new Color(0x5ac8fa),                    // system cyan
            new Color(0xff9f0a)                     // system orange
    };
    public static final int HUE_COUNT = HUES.length;
    private static int hueCursor = 0;               // round-robin so neighbours differ

    public static Color pastelHue()
    {
        return HUES[(int) (Math.random() * HUES.length)];
    }

    /** Assign the next palette slot and derive randomColor from it. */
    public void assignPaletteColor()
    {
        colorIndex = Math.floorMod(hueCursor++, HUE_COUNT);
        randomColor = HUES[colorIndex];
    }

    /** Restore a captured palette slot (index out of range -> random pastel). */
    public void setColorIndex(int idx)
    {
        colorIndex = idx;
        randomColor = (idx >= 0 && idx < HUE_COUNT) ? HUES[idx] : pastelHue();
    }

    public void paint(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color color = state.equals("default") ? randomColor : colors.getOrDefault(state, colors.get("default"));

        // Draw the disc CENTERED in the component so its visual centre equals the
        // projected point (sx,sy) that edges connect to -> edges stay synced during rotation.
        int cw = getWidth(), ch = getHeight();
        int d  = Math.max(6, Math.min(cw, ch));
        int ox = (cw - d) / 2, oy = (ch - d) / 2;
        int ccx = ox + d / 2, ccy = oy + d / 2;

        boolean sel = state.equals("selected");
        boolean animating = sel || hover;
        // Hover feedback is a steady brightness lift (no pulse): the disc is
        // lightened in HSB while the cursor is on it, and released back to the
        // assigned colour when it leaves. The white pulsating core is gone;
        // selection keeps its own ring + label treatment.
        // Hover now pulses as well: amp sweeps 0..1, and the disc brightness
        // multiplier B = B_MIN + (B_MAX - B_MIN) * amp breathes between
        // B_MIN (0.5x) and B_MAX (2.0x) of the assigned colour.
        double amp = animating ? (0.5 + 0.5 * Math.sin(pulse)) : 0.0;
        // Depth is conveyed by hue alone now: every vertex keeps uniform
        // transparency (f = 1), so far discs stay just as solid as near ones.
        double f = 1.0;
        double glowBoost = sel ? 1.8 : (hover ? 1.4 : 1.0);

        // Hover: brightness multiplier on the base colour, pulsating between
        // HOVER_B_MIN (0.9) and HOVER_B_MAX (2.0). >1 clips toward white at
        // the crest, <1 darkens toward black at the trough. Hue and saturation
        // are untouched; alpha stays uniform.
        if (hover && !sel)
        {
            double B = HOVER_B_MIN + (HOVER_B_MAX - HOVER_B_MIN) * amp;
            color = new Color(
                    Math.min(255, Math.max(0, (int) (color.getRed()     * B))),
                    Math.min(255, Math.max(0, (int) (color.getGreen()   * B))),
                    Math.min(255, Math.max(0, (int) (color.getBlue()    * B)))
            );
        }

        // Depth desaturation: nearest (depthFade=1) keeps the full assigned
        // colour, farthest (depthFade=0) drops to SAT_FLOOR of its saturation,
        // so depth reads as vivid->washed-out. Hue and brightness are left
        // alone, and alpha stays uniform. Selected/hovered vertices skip the
        // shift so highlights stay readable.
        if (!animating && !sel && !hover)
        {
            float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
            hsb[1] = (float) Math.max(SAT_FLOOR, hsb[1] * (SAT_FLOOR + (1.0 - SAT_FLOOR) * depthFade));
            color = Color.getHSBColor(hsb[0], hsb[1], hsb[2]);
        }


        // soft outer glow, pulsing when selected; hover: steady glow lift
        int glow = d / 2;
        for (int i = glow; i >= 0; i -= 2)
        {
            // Hover: steady glow lift, no sine pulse. Selection keeps pulsating.
            double pulseFactor = hover ? (0.5 + amp * 1.5) : (1 + amp * glowBoost);
            int a = (int) ((GLOW * (1 - (double) i / glow) * pulseFactor) * f);
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
            g.fillOval(ccx - i, ccy - i, 2 * i, 2 * i);
        }

        // Pulsating transparency replaces the old white selection ring: when
        // selected, the disc's opacity breathes with the pulse (in sync with
        // the glow); otherwise it keeps its steady translucent fill.
        int fillA = sel ? (int) ((110 + 145 * amp) * f) : (int) (205 * f);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), fillA));
        g.fillOval(ox, oy, d, d);

        // top-left specular highlight -> reads as a lit sphere
        g.setColor(new Color(255, 255, 255, (int)(90 * f)));
        g.fillOval(ox + d / 5, oy + d / 6, d / 3, d / 3);

        g.setColor(new Color(visualizer.ApplicationRunner.BORDER.getRed(), visualizer.ApplicationRunner.BORDER.getGreen(), visualizer.ApplicationRunner.BORDER.getBlue(), (int)(255 * f)));
        g.drawOval(ox, oy, d, d);

        // The white inset selection ring is removed; selection now reads purely
        // as the disc's pulsating transparency above.

        // The hover label is drawn by Graph.paint (in graph coordinates) rather
        // than here: this component is only D x D, and Swing clips painting to a
        // component's own bounds, so a label box above/below the disc would be cut off.
    }

    // Set the visual state and repaint (safe to call from the EDT).
    public void setState(String st)
    {
        this.state = st;
        // Reflect the real stored state in the animation: a selected vertex
        // pulses through the same timer the hover animation drives, so the
        // motion is tied to state (persisted via GraphState) instead of being
        // a one-off highlight. Leaving "selected" with no hover stops the timer.
        if ("selected".equals(st))
            startPulse();
        else
            stopPulseIfIdle();
        repaint();
    }


//    public void highlight()
//    {
//        Graphics g = this.getGraphics();
//        g.setColor(Color.YELLOW);
//        g.fillOval(0, 0, D, D);
//        label.paint(g);
//    }


    public void selfRemove()
    {
        // Iterate over a copy: edge.selfRemove() removes the edge from this
        // vertex's own `edges` list, which would throw ConcurrentModificationException
        // if we iterated the live list directly.
        for (Edge edge : new ArrayList<>(edges))
        {
            edge.selfRemove();   // cleans graph.edges, endpoint lists, neighbours
        }
        edges.clear();

        graph.remove(this);          // remove the component (panel)
        graph.remove(this);          // remove the component (panel)
        graph.vertices.remove(this); // remove from the model (this was missing,
                                     // so deleted vertices still participated in
                                     // traversals and leaked)
        graph.repaint();
    }


    public Edge getEdgeTo(Vertex v)
    {
        for (Edge edge : edges)
            if (edge.v1.equals(this) && edge.v2.equals(v))
                return edge;
        return null;
    }


    public Integer getCostTo(Vertex v)
    {
        if (v.equals(this))
            return 0;

        Edge edge = getEdgeTo(v);
        if (edge != null)
            return edge.weight;

        return Integer.MAX_VALUE;
    }

}
