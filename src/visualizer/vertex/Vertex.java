package visualizer.vertex;


import visualizer.theme.Palette;
import visualizer.animate.Pulse;
import visualizer.animate.Motion;
import visualizer.edge.Edge;
import visualizer.graph.Graph;

import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;

public class Vertex extends JPanel
{
    // NOTE: stable unique identifier within the graph (assigned by Graph.nextId); used for identity-preserving undo/redo.
    public int id;

    // NOTE: default node diameter (px)
    public static int D = Integer.getInteger("node.size", 40);
    // NOTE: Glow intensity, pulse frame interval, hover-brightness range and the
    // depth-desaturation floor now live in visualizer.animate (Motion.GLOW /
    // Motion.HOVER_B_* / Motion.SAT_FLOOR, Pulse.FRAME_MS).
    // NOTE: glow strength (peak alpha)
    // NOTE: hover/select animation frame interval

    // NOTE: brightness multiplier at the trough
    // NOTE: brightness multiplier at the crest
    // NOTE: saturation multiplier at the farthest depth

    public Graph graph;
    public JLabel label;
    public String character;

    // NOTE: Pseudo-3D: x,y are world coordinates; z is depth. Graph.project() maps
    // (x,y,z) to on-screen (sx,sy) plus a perspective scale factor.
    public double z = 0;
    public int sx, sy;
    public double scale = 1.0;

    // NOTE: camera-space depth used for perspective size
    public double depth = 0;
    // NOTE: 1 = nearest in the current scene, 0 = farthest
    public double depthFade = 1.0;
    // NOTE: Visual state drives the node color during a traversal / demo.
    public String state = "default";

    // NOTE: per-vertex pastel hue
    public Color randomColor = pastelHue();
    // NOTE: slot in HUES; -1 = custom / not from the palette
    public int colorIndex = -1;

    // NOTE: hover / selection animation
    public boolean hover = false;
    // NOTE: Hover/selection pulse driven by a shared visualizer.animate.Pulse (its own
    // Swing timer that repaints this vertex); hover + selected share one Pulse.
    private final Pulse pulse = new Pulse(this::repaint, 0.16f);

    // NOTE: (Re)start the shared pulse timer that drives BOTH the hover and the
    // selection animation. A selected vertex keeps pulsing even when it is not
    // hovered, so the motion reflects the real stored state, not a one-off.
    private void startPulse()
    {
        pulse.start();
    }

    // NOTE: Stop the pulse and reset its phase only when nothing else animates us
    // (neither hover nor the "selected" state is active).
    private void stopPulseIfIdle()
    {
        if (!hover && !state.equals("selected")) { pulse.stop(); pulse.reset(); }
    }

    public void setHover(boolean h)
    {
        if (this.hover == h)
            return;

        this.hover = h;

        if (h) startPulse();

        // NOTE: leaving hover keeps the pulse if still selected
        else stopPulseIfIdle();

        repaint();

        // NOTE: Graph.paint draws/clears the hover label for this vertex
        graph.repaint();
    }

    public final java.util.Map<String,Color> colors = new java.util.HashMap<>();
    {
        // NOTE: State colors copied from the chat window's system-color set.
        colors.put("default", Palette.ACCENT);   // NOTE: system blue
        colors.put("selected", Palette.TEXT);    // NOTE: near-white
        colors.put("source",  Palette.ACCENT2);  // NOTE: system green
        colors.put("visited", Palette.DANGER);   // NOTE: system red
        colors.put("current", Palette.WARNING);  // NOTE: system yellow
        colors.put("result",  Palette.ACCENT2);
        // NOTE: neutral gray before traversal
        colors.put("idle", Palette.VERTEX_IDLE);
    }

    public ArrayList<Vertex> neighbors = new ArrayList<>();
    public ArrayList<Edge> edges = new ArrayList<>();
    public int x;
    public int y;



    public Vertex(Graph graph, String name)
    {
        this.graph = graph;
        this.character = name;
        this.id = graph.nextId++;

        // NOTE: pastel hue, remembered by index
        assignPaletteColor();

        x = graph.x;
        y = graph.y;

        this.sx = x;
        this.sy = y;
        this.scale = 1;

        setLayout(null);

        // NOTE: only the disc shows, no black square
        setOpaque(false);
        setBounds(x - D/2, y - D/2, D, D);
        setName("Vertex " + name);

        addMouseListener(new VertexListener(graph, this));

        label = new VertexLabel(name);
        add(label);
    }


    /** NOTE: Per-vertex hue: the chat palette is a fixed system-color set, so this
     *  cycles through those colors instead of drawing a random pastel. */

    // NOTE: The base palette is a fixed array and each vertex remembers its
    // slot in it (colorIndex) instead of just a Color. GraphState carries that
    // index through undo/redo, so restoring a state repaints the *same* hue
    // rather than drawing a fresh random pastel. pastelHue() stays for
    // callers that want a random pick.
    public static final Color[] HUES = {
            Palette.ACCENT,    // NOTE: system blue
            Palette.ACCENT2,   // NOTE: system green
            Palette.WARNING,   // NOTE: system yellow
            Palette.DANGER,    // NOTE: system red
            Palette.CYAN,      // NOTE: system cyan
            Palette.ORANGE     // NOTE: system orange
    };

    public static final int HUE_COUNT = HUES.length;

    // NOTE: round-robin so neighbors differ
    private static int hueCursor = 0;

    public static Color pastelHue()
    {
        return HUES[(int) (Math.random() * HUES.length)];
    }

    /** NOTE: Assign the next palette slot and derive randomColor from it. */
    public void assignPaletteColor()
    {
        colorIndex = Math.floorMod(hueCursor++, HUE_COUNT);
        randomColor = HUES[colorIndex];
    }

    /** NOTE: Restore a captured palette slot (index out of range -> random pastel). */
    public void setColorIndex(int idx)
    {
        colorIndex = idx;
        randomColor = (idx >= 0 && idx < HUE_COUNT)
                ? HUES[idx]
                : pastelHue();
    }

    public void paint(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color color = state.equals("default")
                ? randomColor
                : colors.getOrDefault(state, colors.get("default"));

        // NOTE: Draw the disc CENTERED in the component so its visual center equals the
        // projected point (sx,sy) that edges connect to -> edges stay synced during rotation.
        int cw = getWidth(), ch = getHeight();
        int d  = Math.max(6, Math.min(cw, ch));
        int ox = (cw - d) / 2, oy = (ch - d) / 2;
        int ccx = ox + d / 2, ccy = oy + d / 2;

        boolean isSelected = state.equals("selected");
        boolean animating = isSelected || hover;

        // NOTE: Hover feedback is a steady brightness lift (no pulse): the disc is
        // lightened in HSB while the cursor is on it, and released back to the
        // assigned color when it leaves. The white pulsating core is gone;
        // selection keeps its own ring + label treatment.
        // Hover now pulses as well: amp sweeps 0..1, and the disc brightness
        // multiplier B = B_MIN + (B_MAX - B_MIN) * amp breathes between
        // B_MIN (0.5x) and B_MAX (2.0x) of the assigned color.
        double amp = pulse.amp(animating);

        // NOTE: Depth is conveyed by hue alone now: every vertex keeps uniform
        // transparency (f = 1), so far discs stay just as solid as near ones.
        double f = 1.0;
        double glowBoost = isSelected
                ? 1.8
                : (hover ? 1.4 : 1.0);

        // NOTE: Hover: brightness multiplier on the base color, pulsating between
        // HOVER_B_MIN (0.9) and HOVER_B_MAX (2.0). >1 clips toward white at
        // the crest, <1 darkens toward black at the trough. Hue and saturation
        // are untouched; alpha stays uniform.
        if (hover && !isSelected)
            color = Motion.brighten(color, Motion.brightness(amp));

        // NOTE: Depth desaturation: nearest (depthFade=1) keeps the full assigned
        // color, farthest (depthFade=0) drops to SAT_FLOOR of its saturation,
        // so depth reads as vivid->washed-out. Hue and brightness are left
        // alone, and alpha stays uniform. Selected/hovered vertices skip the
        // shift so highlights stay readable.
        if (!animating && !isSelected && !hover)
            color = Motion.desaturate(color, depthFade);


        // NOTE: soft outer glow, pulsing when selected; hover: steady glow lift
        int glow = d / 2;
        for (int i = glow; i >= 0; i -= 2)
        {
            // NOTE: Hover: steady glow lift, no sine pulse. Selection keeps pulsating.
            double pulseFactor = Motion.glowPulseFactor(hover, amp, glowBoost);
            int a = (int) ((Motion.GLOW * (1 - (double) i / glow) * pulseFactor) * f);
            g.setColor(Palette.withAlpha(color, a));
            g.fillOval(ccx - i, ccy - i, 2 * i, 2 * i);
        }

        // NOTE: Pulsating transparency replaces the old white selection ring: when
        // selected, the disc's opacity breathes with the pulse (in sync with
        // the glow); otherwise it keeps its steady translucent fill.
        int fillA = isSelected
                ? (int) ((110 + 145 * amp) * f)
                : (int) (205 * f);

        g.setColor(Palette.withAlpha(color, fillA));
        g.fillOval(ox, oy, d, d);

        // NOTE: top-left specular highlight -> reads as a lit sphere
        g.setColor(Palette.withAlpha(Color.WHITE, (int)(90 * f)));
        g.fillOval(ox + d / 5, oy + d / 6, d / 3, d / 3);

        g.setColor(Palette.withAlpha(Palette.BORDER, (int)(255 * f)));
        g.drawOval(ox, oy, d, d);

        // NOTE: The white inset selection ring is removed; selection now reads purely
        // as the disc's pulsating transparency above.

        // NOTE: The hover label is drawn by Graph.paint (in graph coordinates) rather
        // than here: this component is only D x D, and Swing clips painting to a
        // component's own bounds, so a label box above/below the disc would be cut off.
    }

    // NOTE: Set the visual state and repaint (safe to call from the EDT).
    public void setState(String st)
    {
        this.state = st;
        // NOTE: Reflect the real stored state in the animation: a selected vertex
        // pulses through the same timer the hover animation drives, so the
        // motion is tied to state (persisted via GraphState) instead of being
        // a one-off highlight. Leaving "selected" with no hover stops the timer.
        if ("selected".equals(st)) startPulse();
        else stopPulseIfIdle();

        repaint();
    }


    public void highlight()
    {
        Graphics g = this.getGraphics();
        g.setColor(Color.YELLOW);
        g.fillOval(0, 0, D, D);
        label.paint(g);
    }


    public void selfRemove()
    {
        // NOTE: Iterate over a copy: edge.selfRemove() removes the edge from this
        // vertex's own `edges` list, which would throw ConcurrentModificationException
        // if we iterated the live list directly.
        for (Edge edge : new ArrayList<>(edges))
            edge.selfRemove();  // NOTE: cleans graph.edges, endpoint lists, neighbors
        edges.clear();

        graph.remove(this); // NOTE: remove the component (panel)
        graph.remove(this); // NOTE: remove the component (panel)

        // NOTE: remove from the model (this was missing,
        // so deleted vertices still participated in traversals and leaked)
        graph.vertices.remove(this);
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
