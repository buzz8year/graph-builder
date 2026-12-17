package visualizer.icon;

import visualizer.theme.Palette;
import visualizer.menu.MenuBar;

import javax.swing.*;
import java.awt.*;

// NOTE: Java2D-drawn 16px glyphs for the side panel's menu bar: one per top-level
// menu and one per command, so the stacked rows read by shape as well as text.
// Kept in the app's style: everything here is painted, not loaded from files.
public final class AppIcons
{
    public static final int SIZE = 16;

    private AppIcons() {}

    public static Icon glyph(String key) {
        return new Glyph(key, SIZE);
    }
    public static Icon glyph(String key, int size) {
        return new Glyph(key, size);
    }
    public static Icon glyph(String key, int size, float alpha) {
        Glyph g = new Glyph(key, size); g.alpha = alpha; return g;
    }
    public static Icon glyph(String key, int size, float alpha, int extraWidth) {
        Glyph g = new Glyph(key, size); g.alpha = alpha; g.extraWidth = extraWidth; return g;
    }

    // NOTE: Command text -> icon key (history entries fall back to the generic dot).
    public static String keyForCommand(String text)
    {
        return switch (text) {
            case "New" -> "new";
            case "Exit" -> "exit";
            case "Add a Vertex" -> "add-vertex";
            case "Add an Edge" -> "add-edge";
            case "Remove a Vertex" -> "remove-vertex";
            case "Remove an Edge" -> "remove-edge";
            case "None" -> "none";
            case "List Components" -> "components";
            case "Undo" -> "undo";
            case "Redo" -> "redo";
            case MenuBar.ALGO_DFS -> "dfs";
            case MenuBar.ALGO_BFS -> "bfs";
            case MenuBar.ALGO_PATH -> "path";
            case MenuBar.ALGO_PRIM -> "prim";
            case "Generate: Random 3D Graph", "Generate: Binary Tree", "Generate: Max Heap" -> "menu-algo";
            default -> "generic";
        };
    }

    private static final class Glyph implements Icon
    {
        private final String key;
        private final int size;
        private float alpha = 1.0f;
        private int extraWidth = 0;

        Glyph(String key, int size) { this.key = key; this.size = size; }

        public int getIconWidth()  { return size + extraWidth; }
        public int getIconHeight() { return size; }

        public void paintIcon(Component c, Graphics g, int x, int y)
        {
            Graphics2D g2 = (Graphics2D) g.create(x, y, size, size);

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (alpha < 1.0f)
                g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, alpha));

            double scale = (double) size / SIZE;
            g2.scale(scale, scale);

            draw(g2, key);
            g2.dispose();
        }
    }

    // NOTE: Glyphs
    private static void draw(Graphics2D g2, String key)
    {
        Color TEXT = Palette.TEXT;
        Color MUTED = Palette.MUTED;
        Color ACCENT = Palette.ACCENT;
        Color ACCENT2 = Palette.ACCENT2;
        Color DANGER = Palette.DANGER;
        g2.setColor(TEXT);

        switch (key)
        {
            // NOTE: top-level menu rows
            // NOTE: document with folded corner
            case "menu-file":
                line(g2, 4, 2.5, 10, 2.5);
                line(g2, 10, 2.5, 13, 5.5);
                line(g2, 13, 5.5, 13, 13.5);
                line(g2, 13, 13.5, 3, 13.5);
                line(g2, 3, 13.5, 3, 5.5);
                line(g2, 3, 5.5, 4, 2.5);
                line(g2, 10, 2.5, 10, 5.5);
                line(g2, 10, 5.5, 13, 5.5);
                break;

            // NOTE: cursor arrow over three mode-choice dots
            case "menu-mode":
                g2.setColor(ACCENT);
                arrowCursor(g2, 3, 3);
                g2.setColor(MUTED);
                dot(g2, 12.5, 4.0, 1.1);   // NOTE: Edit
                dot(g2, 12.5, 8.0, 1.1);   // NOTE: View
                dot(g2, 12.5, 12.0, 1.1);  // NOTE: Run
                break;

            // NOTE: triangle graph
            case "menu-algo":
                line(g2, 3.5, 4, 12.5, 4);
                line(g2, 3.5, 4, 8, 12);
                line(g2, 12.5, 4, 8, 12);
                dot(g2, 3.5, 4, 1.7);
                dot(g2, 12.5, 4, 1.7);
                dot(g2, 8, 12, 1.7);
                break;

            // NOTE: clock
            case "menu-hist":
                ring(g2, 8, 8.5, 5.5);
                line(g2, 8, 8.5, 8, 5.5);
                line(g2, 8, 8.5, 10.5, 9.5);
                break;

            // NOTE: house (roof + walls + door)
            case "menu-home":
                line(g2, 3, 8, 8, 3);
                line(g2, 8, 3, 13, 8);
                line(g2, 4.5, 8, 4.5, 13.5);
                line(g2, 4.5, 13.5, 11.5, 13.5);
                line(g2, 11.5, 13.5, 11.5, 8);
                line(g2, 7, 13.5, 7, 10.5);
                line(g2, 7, 10.5, 9, 10.5);
                line(g2, 9, 10.5, 9, 13.5);
                break;

            // NOTE: File menu items
            // NOTE: document + green plus
            case "new":
                line(g2, 3.5, 3, 3.5, 13);
                line(g2, 3.5, 13, 10, 13);
                line(g2, 10, 13, 10, 10.5);
                line(g2, 3.5, 3, 8, 3);
                line(g2, 8, 3, 10, 5);
                line(g2, 10, 5, 10, 7);
                plus(g2, 12.5, 10.5, 2.2, ACCENT2);
                break;

            // NOTE: door with arrow leaving it
            case "exit":
                line(g2, 3.5, 3, 3.5, 13);
                line(g2, 3.5, 3, 8, 3);
                line(g2, 3.5, 13, 8, 13);
                line(g2, 8, 3, 8, 13);
                g2.setColor(DANGER);
                line(g2, 9.5, 8, 13.5, 8);
                line(g2, 13.5, 8, 11.5, 6);
                line(g2, 13.5, 8, 11.5, 10);
                break;

            // NOTE: Mode menu items
            // NOTE: ring + green plus
            case "add-vertex":
                ring(g2, 6.5, 8, 4);
                plus(g2, 12.5, 11.5, 2.2, ACCENT2);
                break;

            // NOTE: ring + red minus
            case "remove-vertex":
                ring(g2, 6.5, 8, 4);
                minus(g2, 12.5, 11.5, 2.2, DANGER);
                break;

            // NOTE: two dots joined by a solid link
            case "add-edge":
                dot(g2, 3.5, 11, 1.7);
                dot(g2, 12.5, 5, 1.7);
                g2.setColor(ACCENT2);
                line(g2, 3.5, 11, 12.5, 5);
                break;

            // NOTE: two dots with a broken (dashed) link
            case "remove-edge":
                dot(g2, 3.5, 11, 1.7);
                dot(g2, 12.5, 5, 1.7);
                g2.setColor(DANGER);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT,
                                             BasicStroke.JOIN_MITER,
                                             10f, new float[]{2f, 2.5f}, 0f));
                line(g2, 3.5, 11, 12.5, 5);
                break;

            // NOTE: circle with slash
            case "none":
                g2.setColor(MUTED);
                ring(g2, 8, 8, 5);
                g2.setColor(DANGER);
                line(g2, 5.5, 10.5, 10.5, 5.5);
                break;

            // NOTE: History menu items
            // NOTE: three disconnected clusters
            case "components":
                dot(g2, 4, 5, 1.7);
                dot(g2, 11.5, 4.5, 1.7);
                dot(g2, 8, 11.5, 1.7);
                break;

            // NOTE: undo/redo share one geometry (top arc between two dots) and are
            // exact mirrors: the arc ends in a downward arrowhead on the side
            // it turns to, with a dot tail at the other end.
            // NOTE: east -> over the top -> down at west
            case "undo":
                g2.draw(new java.awt.geom.Arc2D.Double(3, 4, 10, 10,
                        0, 180, java.awt.geom.Arc2D.OPEN));
                dot(g2, 13, 9, 1.6);
                line(g2, 3, 11.5, 1.8, 9);
                line(g2, 3, 11.5, 4.2, 9);
                break;

            // NOTE: west -> over the top -> down at east
            case "redo":
                g2.draw(new java.awt.geom.Arc2D.Double(3, 4, 10, 10,
                        180, -180, java.awt.geom.Arc2D.OPEN));
                dot(g2, 3, 9, 1.6);
                line(g2, 13, 11.5, 11.8, 9);
                line(g2, 13, 11.5, 14.2, 9);
                break;

            // NOTE: one node (history snapshots etc.)
            case "generic":
                dot(g2, 8, 8, 2.6);
                break;

            // NOTE: git-style fork: two prongs drop from their nodes and join
            // in a U at the base; the right prong is the forked line, painted
            // in the accent so the split reads at 16px.
            case "fork":
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(TEXT);
                // NOTE: left prong
                line(g2, 4.5, 4, 4.5, 12);
                g2.setColor(ACCENT);
                // NOTE: forked prong
                line(g2, 11.5, 4, 11.5, 12);
                g2.setColor(TEXT);
                // NOTE: U joining them
                g2.draw(new java.awt.geom.Arc2D.Double(4.5, 9.5, 7, 5,
                        180, -180, java.awt.geom.Arc2D.OPEN));
                // NOTE: left node
                ring(g2, 4.5, 4, 1.9);
                g2.setColor(ACCENT);
                // NOTE: fork node
                ring(g2, 11.5, 4, 1.9);
                dot(g2, 11.5, 4, 1.1);
                g2.setColor(TEXT);
                // NOTE: base node
                dot(g2, 8, 14.5, 1.3);
                break;

            // NOTE: Algorithm items: little graph shapes in the accent color
            // NOTE: deep zigzag path
            case "dfs":
                g2.setColor(ACCENT);
                line(g2, 3, 12, 6.5, 5);
                line(g2, 6.5, 5, 10, 10);
                line(g2, 10, 10, 13, 3.5);
                dot(g2, 3, 12, 1.6);
                dot(g2, 6.5, 5, 1.6);
                dot(g2, 10, 10, 1.6);
                dot(g2, 13, 3.5, 1.6);
                break;

            // NOTE: root fanning out to one level
            case "bfs":
                g2.setColor(ACCENT);
                line(g2, 8, 3.5, 3.5, 11);
                line(g2, 8, 3.5, 8, 11);
                line(g2, 8, 3.5, 12.5, 11);
                dot(g2, 8, 3.5, 1.7);
                dot(g2, 3.5, 11, 1.5);
                dot(g2, 8, 11, 1.5);
                dot(g2, 12.5, 11, 1.5);
                break;

            // NOTE: A -> B with a highlighted detour
            case "path":
                g2.setColor(MUTED);
                line(g2, 3.5, 11, 12.5, 11);
                g2.setColor(ACCENT);
                line(g2, 3.5, 11, 8, 4.5);
                line(g2, 8, 4.5, 12.5, 11);
                dot(g2, 3.5, 11, 1.7);
                dot(g2, 12.5, 11, 1.7);
                dot(g2, 8, 4.5, 1.5);
                break;

            // NOTE: spanning tree from one hub
            case "prim":
                g2.setColor(ACCENT2);
                line(g2, 7, 8, 3, 12.5);
                line(g2, 7, 8, 11, 12.5);
                line(g2, 7, 8, 12.5, 3.5);
                dot(g2, 7, 8, 1.8);
                dot(g2, 3, 12.5, 1.5);
                dot(g2, 11, 12.5, 1.5);
                dot(g2, 12.5, 3.5, 1.5);
                break;

            // NOTE: Status zone. Command marker and output marker
            // NOTE: terminal prompt (chevron + caret)
            case "status-cmd":
                line(g2, 4, 5, 8, 8);
                line(g2, 4, 11, 8, 8);
                g2.setColor(MUTED);
                line(g2, 9.5, 11.5, 12.5, 11.5);
                break;

            // NOTE: output lines with a leading pulse tick
            case "status-out":
                line(g2, 6, 5, 12, 5);
                line(g2, 6, 8, 12, 8);
                line(g2, 6, 11, 12, 11);
                g2.setColor(ACCENT);
                line(g2, 3.5, 6.5, 3.5, 9.5);
                break;

            // NOTE: Search bar. A magnifier (ring + handle). Painted in the
            // field's own color, so leave the caller's color untouched here.
            // NOTE: magnifying glass
            case "search":
                ring(g2, 6, 7, 5);
                line(g2, 9.5, 10.5, 13, 14);
                break;

            // NOTE: Generate action. A four-pointed sparkle/star (tips on the
            // N-E-S-W axes, concave diagonals), painted in the accent so it reads
            // as the "do it" action in the spotlight bar.
            case "generate":
                g2.setColor(Palette.ACCENT);
                star4(g2, 8, 8, 6.0, 2.3);
                g2.setColor(Palette.TEXT);
                break;

            // NOTE: generic node dot
            default:
                dot(g2, 8, 8, 3);
        }
    }

    // NOTE: drawing helpers (all coordinates in the 16x16 glyph box)
    private static void dot(Graphics2D g2, double x, double y, double r)
    {
        g2.fill(new java.awt.geom.Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    // NOTE: four-pointed star (sparkle). Tips sit on the N/E/S/W axes (outer
    // radius); the concave inner vertices sit on the diagonals. Filled, not stroked.
    private static void star4(Graphics2D g2, double cx, double cy,
                              double outer, double inner)
    {
        java.awt.geom.Path2D.Double p = new java.awt.geom.Path2D.Double();
        for (int i = 0; i < 8; i++)
        {
            double r = (i % 2 == 0) ? outer : inner;
            double a = Math.toRadians(i * 45 - 90);   // i=0 tip points up
            double x = cx + r * Math.cos(a);
            double y = cy + r * Math.sin(a);
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        g2.fill(p);
    }

    private static void ring(Graphics2D g2, double x, double y, double r)
    {
        g2.draw(new java.awt.geom.Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    private static void line(Graphics2D g2, double x1, double y1,
                             double x2, double y2)
    {
        g2.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
    }

    private static void plus(Graphics2D g2, double x, double y, double r, Color c)
    {
        g2.setColor(c);
        line(g2, x - r, y, x + r, y);
        line(g2, x, y - r, x, y + r);
        g2.setColor(Palette.TEXT);
    }

    private static void minus(Graphics2D g2, double x, double y, double r, Color c)
    {
        g2.setColor(c);
        line(g2, x - r, y, x + r, y);
        g2.setColor(Palette.TEXT);
    }

    // NOTE: Classic pointer arrow: apex top-left, tail bottom-right, filled so it
    // reads instantly as "selection / mode".
    private static void arrowCursor(Graphics2D g2, int x, int y)
    {
        int[] px = {x, x, x + 6, x + 2, x + 3, x + 6, x};
        int[] py = {y, y + 8, y + 6, y + 10, y + 10, y + 7, y};
        g2.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.fillPolygon(px, py, 7);
        g2.drawPolygon(px, py, 7);
    }

    private static void arrowHead(Graphics2D g2, double x, double y, double dx, double dy)
    {
        // NOTE: two short strokes meeting at (x,y), coming from (dx,dy)
        line(g2, x, y, dx - 1.5, dy - 1.5);
        line(g2, x, y, dx + 1.5 - 2 * (x - dx), dy + 1.5 - 2 * (y - dy));
    }
}
