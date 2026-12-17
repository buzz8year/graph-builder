package visualizer.edge;


import visualizer.theme.Palette;
import visualizer.animate.Pulse;
import visualizer.animate.Grow;
import visualizer.graph.Graph;
import visualizer.vertex.Vertex;

import javax.swing.*;
import java.awt.*;


public class Edge extends JComponent implements Comparable<Edge>
{
    public Graph graph;
    public EdgeLabel label;
    public Edge mirrorEdge;

    public Vertex v1;
    public Vertex v2;

    public int weight;
    public boolean labeled;

    public int sourceX, sourceY;
    public int endX, endY;
    public int x, y, w, h;

    // NOTE: tunable look (system properties, human-friendly defaults)
    // NOTE: resting transparency
    public static int  EDGE_ALPHA = Integer.getInteger("edge.alpha", 80);
    // NOTE: resting thickness
    public static float EDGE_W    = Float.parseFloat(System.getProperty("edge.width", "1.4f"));

    // NOTE: hover animation state
    public boolean hover = false;
    public boolean traversing = false;
    public boolean dimmed = false;
    // NOTE: Hover/traversing pulse + grow-in live in visualizer.animate.
    // pulse oscillates like Vertex (step 0.22); grow ramps 0->1 for the grow-in.
    private final Pulse pulse = new Pulse(this::repaint, 0.22f);
    private final Grow grow = new Grow(this::onGrowFrame);

    // NOTE: Grow-in: the line is drawn from the v1 endpoint outward until the
    // full segment is reached (grow=1), then drawing settles back to normal.
    // Called right after the edge is added to the graph. The Grow owns the ramp
    // timer; the pulse also runs while growing so the dot travels with the tip.
    public void startGrow()
    {
        pulse.start();
        grow.start();
    }

    // NOTE: Grow frame callback: repaint, and once the ramp settles drop the
    // pulse if nothing else animates us (no hover, no traversal).
    private void onGrowFrame()
    {
        repaint();
        if (!grow.active() && !hover && !traversing)
        {
            pulse.stop();
            pulse.reset();
        }
    }

    public void setHover(boolean h)
    {
        // NOTE: The mirror edge draws nothing: hand hover (and its hover popover)
        // over to the drawn twin instead of highlighting an invisible edge.
        // Delegation runs BEFORE the no-change guard, because the mirror's
        // own flag never flips and its exit events must still reach the twin.
        if (mirrorEdge != null && !labeled)
        {
            mirrorEdge.setHover(h);
            return;
        }

        if (this.hover == h)
            return;

        // NOTE: Hover now shows an informative popover drawn by Graph.paint
        // (same style as vertices), so we no longer reveal the plain weight label.
        this.hover = h;
        if (h) pulse.start();
        else {
            pulse.stop();
            pulse.reset();
        }
        repaint();

        // NOTE: Graph.paint draws/clears the hover popover for this edge
        graph.repaint();
    }

    // NOTE: Traversing pulse: activates the same timer as hover so the edge
    // glows while the traversal walks across it.
    public void setTraversing(boolean t)
    {
        if (mirrorEdge != null && !labeled)
        {
            mirrorEdge.setTraversing(t);
            return;
        }

        if (this.traversing == t)
            return;

        this.traversing = t;
        if (t) pulse.start();
        else if (!hover) {
            pulse.stop();
            pulse.reset();
        }
        repaint();
    }

    public Edge(Vertex v2, int weight)
    {
        this.weight = weight;
        this.v2 = v2;
    }

    public Edge(Vertex v1, Vertex v2, int weight)
    {
        this.weight = weight;
        this.v1 = v1;
        this.v2 = v2;
    }

    public Edge(Graph graph, int weight, boolean labeled)
    {
        this.graph = graph;
        this.weight = weight;
        this.labeled = labeled;

        v1 = graph.selected.get(0);
        v2 = graph.selected.get(1);

        v1.neighbors.add(v2);

        v1.edges.add(this);
        v2.edges.add(this);

        setLayout(null);
        handleCoordinates();
        setBounds(x, y, w, h);
        setName("Edge " + getNameString());

        if (labeled)
            addLabel();

        EdgeListener el = new EdgeListener(graph, this);
        addMouseListener(el);

        // NOTE: Motion events are consumed by components: without a motion listener
        // here, mouseMoved over an edge would never reach the graph's arbiter.
        addMouseMotionListener(el);
    }


    @Override
    public int compareTo(Edge edge)
    {
        return Integer.compare(this.weight, edge.weight);
    }


    public void paint(Graphics g)
    {
        // NOTE: Mirrors are fully transparent: the original twin draws the line.
        if (mirrorEdge != null && !labeled)
            return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color c1 = dimmed ? Palette.EDGE_DIM : v1.randomColor;
        Color c2 = dimmed ? Palette.EDGE_DIM : v2.randomColor;

        // NOTE: half-transparent at rest
        int alpha = (hover || traversing) ? 255 : EDGE_ALPHA;

        // NOTE: Grow-in: the line extends from a dot at v1 toward v2 over GROW_MS
        // (linear, so the tip travels at constant speed) while the whole
        // stroke pulsates - width, alpha and the dots breathe on the sine the
        // hover/select pulse uses (phase = pulse), so the edge beats as it appears.
        if (grow.active())
        {
            float sinPulse = (float) pulse.sin();
            int ax = v1.sx, ay = v1.sy;

            int bx = (int) (ax + (v2.sx - ax) * grow.value());
            int by = (int) (ay + (v2.sy - ay) * grow.value());

            float sw = 2.5f * (1f + Grow.PULSE_AMP * sinPulse);
            int a = Math.clamp((int) (alpha * (1f + Grow.PULSE_AMP * sinPulse)), 0, 255);

            g2.setColor(Palette.withAlpha(c2, a));
            g2.setStroke(new java.awt.BasicStroke(sw, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.drawLine(ax, ay, bx, by);

            int dot = Math.max(2, (int) (3f * (1f + Grow.PULSE_AMP * sinPulse)));
            int a2 = Math.clamp((int) ((alpha + 60) * (1f + Grow.PULSE_AMP * sinPulse)), 0, 255);

            g2.setColor(Palette.withAlpha(c2, a2));

            // NOTE: traveling tip
            g2.fillOval(bx - dot, by - dot, dot * 2, dot * 2);
            // NOTE: origin dot it grows from
            g2.fillOval(ax - dot, ay - dot, dot * 2, dot * 2);

            return;
        }
        float sw  = (hover ? 3.0f + (float) pulse.sin() * 1.1f : traversing ? 3.0f : EDGE_W);

        g2.setPaint(new GradientPaint(sourceX, sourceY, Palette.withAlpha(c1, alpha),
                endX, endY, Palette.withAlpha(c2, alpha)));

        // NOTE: Dashed edges: 8px dashes with round caps, 4px gaps.
        g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{8f, 4f}, 0f));
        g2.drawLine(sourceX, sourceY, endX, endY);

        // NOTE: Traversing: draw a steady glow overlay using the same
        // endpoint-color gradient as hover (full alpha, wider stroke).
        if (traversing)
        {
            float glow = (float) pulse.value();
            Color gc1 = Palette.withAlpha(Palette.EDGE_GLOW, (int)(glow * 200));
            Color gc2 = Palette.withAlpha(Palette.EDGE_GLOW, (int)(glow * 200));
            g2.setPaint(new GradientPaint(sourceX, sourceY, gc1, endX, endY, gc2));
            g2.setStroke(new BasicStroke(sw + 0.5f + (float) pulse.sin() * 0.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(sourceX, sourceY, endX, endY);
        }

        // NOTE: The weight label is a child of Graph (see addLabel) and is revealed by
        // setHover -> setVisible(true), which makes Graph paint it. Painting it
        // here as well would draw the same label twice on top of itself.
    }


    public void addLabel()
    {
        label = new EdgeLabel(String.valueOf(weight));
        label.setName("EdgeLabel " + getNameString());
        label.setBounds(x, y, w, h);

        graph.add(label);
        label.setVisible(false);   // revealed only on hover
    }

    public void selfRemove()
    {
        // NOTE: A directed single edge has no mirror;
        // guard against null so we don't NPE when removing one.
        if (mirrorEdge != null)
            removeEdge(mirrorEdge);

        removeEdge(this);
    }

    public void removeEdge(Edge edge)
    {
        if (edge == null)
            return;

        if (edge.label != null)
            graph.remove(edge.label);

        graph.remove(edge);

        // NOTE: Drop the edge from every model list it participates in, otherwise
        // removed edges keep being traversed by the algorithms (ghost edges).
        graph.edges.remove(edge);
        edge.v1.edges.remove(edge);
        edge.v2.edges.remove(edge);

        pruneNeighbour(edge.v1, edge.v2);
        pruneNeighbour(edge.v2, edge.v1);
    }

    // NOTE: Remove b from a's neighbor list only if no edge still connects a and b.
    private void pruneNeighbour(Vertex a, Vertex b)
    {
        for (Edge e : a.edges)
            if ((e.v1 == a && e.v2 == b) || (e.v2 == a && e.v1 == b))
                return;

        a.neighbors.remove(b);
    }


    public String getNameString()
    {
        return "<" + v1.character + " -> " + v2.character + ">";
    }


    public void handleCoordinates()
    {
        w = Math.abs(v1.sx - v2.sx);
        h = Math.abs(v1.sy - v2.sy);

        if (v1.sx < v2.sx && v1.sy < v2.sy)
        {
            x = v1.sx;
            y = v1.sy;

            sourceX = 0;
            sourceY = 0;
            endX = w;
            endY = h;
        }
        else if (v1.sx < v2.sx && v1.sy > v2.sy)
        {
            x = v1.sx;
            y = v2.sy;

            sourceX = 0;
            sourceY = h;
            endX = w;
            endY = 0;
        }
        else if (v1.sx > v2.sx && v1.sy < v2.sy)
        {
            x = v2.sx;
            y = v1.sy;

            sourceX = w;
            sourceY = 0;
            endX = 0;
            endY = h;
        }
        else {
            x = v2.sx;
            y = v2.sy;

            sourceX = w;
            sourceY = h;
            endX = 0;
            endY = 0;
        }

        // NOTE: move the component to the projected box
        setBounds(x, y, Math.max(1, w), Math.max(1, h));
    }

}