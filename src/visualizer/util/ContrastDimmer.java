package visualizer.util;

import javax.swing.*;

public class ContrastDimmer
{
    // NOTE: Borderless button: the outline is dropped but the normal FlatLaf
    // background stays, so the undo/redo row reads as part of the panel.
    public static void lowContrast(JButton b)
    {
        b.setBorderPainted(false);
        // NOTE: Keep the FlatLaf fill but knock its alpha to 50%, so the pill lets
        // the card's PANEL color show through halfway.
        java.awt.Color bg = b.getBackground();
        b.setBackground(new java.awt.Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 128));
    }
}
