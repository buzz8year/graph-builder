package visualizer.button;


import visualizer.theme.Palette;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public final class SearchButton extends JButton
{
    private final Color fill;
    private final Glyph glyph;
    private boolean hover;
    private static final int BUTTON_SIZE = 59;
    private static final int GLYPH_SIZE = 18;

    public enum Glyph { HISTORY, ALGORITHMS, MODES, GENERATE }

    public SearchButton(Glyph glyph, Color fill, String tip, Runnable action)
    {
        this.glyph = glyph;
        this.fill = fill;
        this.setToolTipText(tip);
        this.setPreferredSize(new Dimension(59, 59));
        this.setFocusPainted(false);
        this.setOpaque(false);
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        this.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseEntered(MouseEvent e) {
                SearchButton.this.hover = true;
                SearchButton.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                SearchButton.this.hover = false;
                SearchButton.this.repaint();
            }
        });
        this.addChangeListener(e -> this.repaint());
        if (action != null) {
            this.addActionListener(e -> action.run());
        }
    }

    private boolean isHover()
    {
        return this.hover || this.getModel().isRollover();
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = this.getWidth();
        int h = this.getHeight();
        int size = Math.min(w, h);
        int x = (w - size) / 2;
        int y = (h - size) / 2;
        int cx = x + size / 2;
        int cy = y + size / 2;
        int borderSize = size - 4;
        if (this.getModel().isArmed()) {
            g2.setColor(Palette.ICON_SOFT);
            g2.fillOval(cx - borderSize / 2, cy - borderSize / 2, borderSize, borderSize);
        } else if (this.isHover()) {
            g2.setColor(Palette.ICON_DIM);
            g2.fillOval(cx - borderSize / 2, cy - borderSize / 2, borderSize, borderSize);
        }
        g2.setColor(this.isHover() ? Palette.ICON_HOVER : Palette.withAlpha(Color.WHITE, 95));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawOval(cx - borderSize / 2, cy - borderSize / 2, borderSize, borderSize);
        this.drawGlyph(g2, this.glyph, cx, cy, GLYPH_SIZE, Color.WHITE);
        g2.dispose();
    }

    private void drawGlyph(Graphics2D g2, Glyph kind, int cx, int cy, int size, Color c)
    {
        g2.setColor(c);
        float stroke = 1.0f;

        g2.setStroke(new BasicStroke(stroke, 1, 1));
        int half = size / 2;

        switch (kind)
        {
            case HISTORY: {
                int d = (int)((double)size * 0.72d);
                int ox = cx - d / 2;
                int oy = cy - d / 2 + 1;
                g2.drawOval(ox, oy, d, d);
                int hl = d / 3;
                g2.drawLine(cx, cy + 1, cx, cy + 1 - hl);
                g2.drawLine(cx, cy + 1, cx + hl - 1, cy + 2);
                break;
            }
            case ALGORITHMS: {
                double s = (double) size / 16.0;
                int n1x = cx - (int)(4.5 * s), n1y = cy - (int)(4 * s);
                int n2x = cx + (int)(4.5 * s), n2y = cy - (int)(4 * s);
                int n3x = cx, n3y = cy + (int)(4 * s);
                g2.drawLine(n1x, n1y, n2x, n2y);
                g2.drawLine(n1x, n1y, n3x, n3y);
                g2.drawLine(n2x, n2y, n3x, n3y);
                int dr = (int)(1.7 * s);
                g2.fillOval(n1x - dr, n1y - dr, dr * 2, dr * 2);
                g2.fillOval(n2x - dr, n2y - dr, dr * 2, dr * 2);
                g2.fillOval(n3x - dr, n3y - dr, dr * 2, dr * 2);
                break;
            }
            case MODES: {
                int d = (int)((double)size * 0.75d);
                int ox = cx - d / 2;
                int oy = cy - d / 2;
                g2.drawOval(ox, oy, d, d);
                g2.fillArc(ox, oy, d, d, -90, 180);
                break;
            }
            case GENERATE: {
                int r = half;
                int ri = (int)((double)r * 0.38d);
                Polygon p = new Polygon();
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4 - Math.PI / 2;
                    int rad = (i % 2 == 0) ? r : ri;
                    p.addPoint(cx + (int)(Math.cos(a) * rad), cy + (int)(Math.sin(a) * rad));
                }
                g2.fillPolygon(p);
                break;
            }
        }
    }
}
