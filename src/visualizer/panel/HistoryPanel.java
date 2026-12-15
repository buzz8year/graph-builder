package visualizer.panel;


import visualizer.theme.Typography;
import visualizer.theme.Palette;
import javax.swing.*;
import java.awt.*;

public class HistoryPanel
{
    public static JPanel get()
    {
        JPanel historyTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        historyTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        historyTitle.setOpaque(false);

        JLabel title = new JLabel("Saved history");
        title.setFont(Typography.SECTION_FONT);
        title.setForeground(Palette.TEXT);

        JLabel hint = new JLabel("(click a state to restore it)");
        hint.setFont(Typography.HINT_FONT);
        hint.setForeground(Palette.HINT);

        historyTitle.add(title);
        historyTitle.add(hint);

        return historyTitle;
    }
}
