package visualizer.icon;

import javax.swing.*;
import java.awt.*;

public class IconUtils
{
    public static final int BTN_SIZE = 50;

    /** NOTE: A rounded icon button matching the spotlight bar style. */
    public static JButton makeIconButton(String iconKey, String tip)
    {
        JButton b = new JButton(AppIcons.glyph(iconKey, 24));
        b.setToolTipText(tip);
        b.setOpaque(false);

        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);

        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(BTN_SIZE, BTN_SIZE));
        b.setMinimumSize(new Dimension(BTN_SIZE, BTN_SIZE));
        b.setMaximumSize(new Dimension(BTN_SIZE, BTN_SIZE));

        return b;
    }
}
