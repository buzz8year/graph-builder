package visualizer.panel;

import visualizer.ApplicationRunner;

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
        title.setFont(ApplicationRunner.UI_FONT.deriveFont(13.0f));
        title.setForeground(ApplicationRunner.TEXT);

        JLabel hint = new JLabel("(click a state to restore it)");
        hint.setFont(ApplicationRunner.UI_FONT.deriveFont(12.0f));
        hint.setForeground(new Color(150, 150, 150));

        historyTitle.add(title);
        historyTitle.add(hint);

        return historyTitle;
    }
}
