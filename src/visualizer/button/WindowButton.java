package visualizer.button;

import visualizer.theme.Palette;
import javax.swing.*;
import java.awt.*;

// NOTE: a window button that paints its OWN glyph (minimize = a bar, fullscreen =
// a square, close = an X). Drawing inside paintComponent - instead of relying on a
// JButton icon - avoids the FlatLaf button UI silently skipping custom icons, so the
// glyph is always visible; the hover highlight is painted here too.
public final class WindowButton extends JButton
{
    private final String kind;

    public WindowButton(String kind, String tip)
    {
        this.kind = kind;
        setToolTipText(tip);
        setPreferredSize(new Dimension(30, 30));
        setFocusPainted(false);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addChangeListener(e -> repaint());
    }

    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ButtonModel m = getModel();
        int w = getWidth();
        int h = getHeight();

        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2.setColor(Palette.GLYPH);
        if (m.isRollover() || m.isArmed()) g2.setColor(Palette.ACCENT);

        int cx = w / 2, cy = h / 2, r = 5;

        switch (kind) {
            case "min":
                g2.drawLine(cx - r, cy, cx + r, cy);
                break;
            case "full":
                g2.drawRect(cx - r, cy - r, 2 * r, 2 * r);
                break;
            case "close":
                g2.drawLine(cx - r, cy - r, cx + r, cy + r);
                g2.drawLine(cx + r, cy - r, cx - r, cy + r);
                break;
        }

        g2.dispose();
    }
}
