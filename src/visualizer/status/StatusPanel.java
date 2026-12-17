package visualizer.status;

import java.awt.*;

import visualizer.MainFrame;
import visualizer.label.ModeLabel;

// NOTE: The status bar card - a thin Swing shell. State lives in StatusModel,
// painting + layout in StatusRenderer, look in theme.StatusStyle, text layout
// in util.TextFlow. The command name is read live from the ModeLabel.
public class StatusPanel extends javax.swing.JPanel
{
    private final ModeLabel mode;
    private final StatusModel model = new StatusModel();
    private final StatusRenderer renderer = new StatusRenderer(this, model);

    public StatusPanel(ModeLabel mode)
    {
        this.mode = mode;
        setOpaque(false);
        setPreferredSize(new Dimension(MainFrame.SIDEBAR_W, preferredHeight()));
    }

    // NOTE: The current command changed - repaint the command row + badge.
    public void modeChanged()
    {
        repaint();
    }

    // NOTE: Show a result line in the card.
    public void showResult(String text)
    {
        model.showResult(text);
        repaint();
    }

    // NOTE: The current command was executed - dim the icon to mark it done.
    public void markExecuted()
    {
        model.markExecuted();
        repaint();
    }

    // NOTE: Height the card needs for the given width (used by the layout).
    public int preferredHeight()
    {
        return renderer.contentHeight(model.hasResult());
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        renderer.paint(g2, getWidth(), mode.cmd.trim());
        g2.dispose();
    }
}
