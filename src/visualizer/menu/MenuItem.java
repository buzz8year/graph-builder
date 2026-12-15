package visualizer.menu;

import visualizer.icon.AppIcons;

import javax.swing.*;

public class MenuItem extends JMenuItem
{
    public MenuBar menuBar;

    public  MenuItem(MenuBar menuBar, String name)
    {
        super(name);
        this.menuBar = menuBar;

        setName(name);
        setIcon(AppIcons.glyph(AppIcons.keyForCommand(name)));   // Java2D glyph
        addActionListener(new MenuListener(menuBar));
    }
}
