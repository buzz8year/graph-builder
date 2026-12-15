package visualizer.border;

import visualizer.theme.Palette;
import java.awt.*;

// NOTE: Custom border that paints a rounded-rect outline with a fixed arc,
// bypassing FlatLaf's Component.arc lookup so the radius is always exact.
public class RoundedBorder implements javax.swing.border.Border
{
    private final int arc;
    // NOTE: space before the content; 1 keeps the chip's text tight against its edge
    private final int padLeft;

    RoundedBorder(int arc) { this(arc, 1); }

    public RoundedBorder(int arc, int padLeft) { this.arc = arc; this.padLeft = padLeft; }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.HAIRLINE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) { return new Insets(1, padLeft, 1, 1); }

    @Override
    public boolean isBorderOpaque() { return false; }
}