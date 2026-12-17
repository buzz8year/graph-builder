package visualizer.panel;


import visualizer.theme.Palette;
import visualizer.MainFrame;
import visualizer.button.WindowButton;

import javax.swing.*;
import java.awt.*;

public class OldCustomTitlePanel
{
    JFrame frame;
    // NOTE: windowed bounds to restore after fullscreen
    private final java.awt.Rectangle normalBounds;
    private boolean isFullscreen;
    private JPanel panel;

    public OldCustomTitlePanel(MainFrame frame) {
        this.frame = frame;
        this.normalBounds = frame.getBounds();
    }
    // NOTE: custom title bar replacing the OS one - painted in the window background
    // so it blends with the content (reads as "no title bar"), carrying only the
    // minimize / fullscreen / close buttons at the top-left. The whole bar is draggable.
    public void build()
    {
        panel = new JPanel(new BorderLayout());
        panel.setBackground(Palette.BG);

        // NOTE: fullWindowContent puts the top ~28px under the OS title-bar / traffic-light
        // zone. Pad above the custom buttons (which sit top-left) so they clear the native
        // traffic lights and stay clickable.
        panel.setBorder(BorderFactory.createEmptyBorder(28, 10, 5, 10));
        panel.setPreferredSize(new java.awt.Dimension(120, 88));

        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));
        buttons.setOpaque(false);

        buttons.add(windowButton("close", "Close", e -> closeWindow()));
        buttons.add(windowButton("min", "Minimize", e -> minimize()));
        buttons.add(windowButton("full", "Fullscreen", e -> toggleFullscreen()));

        panel.add(buttons, BorderLayout.WEST);

        // NOTE: drag the undecorated window by grabbing anywhere on the bar
        onPanelGrab();

        frame.getContentPane().add(panel, BorderLayout.NORTH);
    }

    private void onPanelGrab()
    {
        java.awt.Point[] grab = new java.awt.Point[1];

        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) { grab[0] = e.getPoint(); }
        });

        panel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (isFullscreen || grab[0] == null)
                    return;
                java.awt.Point p = e.getLocationOnScreen();
                frame.setLocation(p.x - grab[0].x, p.y - grab[0].y);
            }
        });
    }

    private JButton windowButton(String kind, String tip, java.awt.event.ActionListener onClick)
    {
        WindowButton b = new WindowButton(kind, tip);
        b.addActionListener(onClick);
        return b;
    }

    private void minimize()
    {
        frame.setExtendedState(Frame.ICONIFIED);
    }

    private void closeWindow()
    {
        frame.dispose();
        System.exit(0);
    }

    // NOTE: fullscreen = cover the whole display (menu bar included); restoring snaps
    // back to the windowed bounds captured on startup.
    private void toggleFullscreen()
    {
        if (isFullscreen)
        {
            frame.setExtendedState(Frame.NORMAL);
            frame.setBounds(normalBounds);
            isFullscreen = false;
        }
        else
        {
            java.awt.GraphicsConfiguration gc = frame.getGraphicsConfiguration();
            java.awt.Rectangle full = (gc != null)
                    ? gc.getBounds()
                    : new java.awt.Rectangle(java.awt.Toolkit.getDefaultToolkit().getScreenSize());

            frame.setBounds(full);
            isFullscreen = true;
        }
    }
}
