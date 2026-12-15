package visualizer.panel;

import visualizer.ApplicationRunner;
import visualizer.icon.AppIcons;

import javax.swing.*;
import java.awt.*;

/** NOTE: Cell renderer: a small rounded highlight for the selected row. */
public final class StateRenderer extends JPanel implements ListCellRenderer<String>
{
    private final JLabel text = new JLabel();
    StateRenderer()
    {
        setOpaque(false);

        // NOTE: left-align the row text so each history element floats to the
        // left edge of the cell instead of the default FlowLayout center.
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        text.setFont(ApplicationRunner.UI_FONT.deriveFont(13.0f));

        // NOTE: prefix every history row with the fork glyph so the list reads
        // as a branching history, not just plain text.
        text.setIcon(AppIcons.glyph("fork"));
        text.setIconTextGap(8);
        add(text);
    }
    @Override public Component getListCellRendererComponent(
            JList<? extends String> list, String value, int index,
            boolean isSelected, boolean cellHasFocus)
    {
        text.setText(value);
        text.setForeground(isSelected ? ApplicationRunner.BG : ApplicationRunner.MUTED);
        setBackground(isSelected ? ApplicationRunner.ACCENT : ApplicationRunner.BG);
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return this;
    }
}
