package visualizer.menu;




import visualizer.theme.Palette;
import visualizer.theme.Typography;
import visualizer.label.Display;
import visualizer.MainFrame;
import visualizer.label.ModeLabel;
import visualizer.graph.Graph;
import visualizer.icon.AppIcons;
import visualizer.panel.SidePanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

public class MenuBar extends JMenuBar
{
    public MainFrame mainFrame;
    public ModeLabel modeLabel;
    public Display display;
    public Graph graph;

    // NOTE: Hosted inside the left panel bar (SidePanel), which paints the shared
    // Palette.BG fill; the bar itself only stacks its menus vertically.
    private static final int MENU_H   = 25;      // NOTE: chat --row-height for one stacked menu row
    private static final int ROW_GAP  = 5;       // NOTE: gap between stacked menu rows

    public static final String ALGO_DFS = "Depth-First Search";
    public static final String ALGO_BFS = "Breadth-First Search";
    public static final String ALGO_PATH = "Dijkstra's Algorithm";
    public static final String ALGO_PRIM = "Prim's Algorithm";

    // NOTE: Edit-menu action commands (must match the menu item strings below).
    public static final String CMD_UNDO = "Undo";
    public static final String CMD_REDO = "Redo";
    // NOTE: menu references kept so the search bar can open them directly.
    private JMenu modeMenu;
    private JMenu algoMenu;
    private JMenu historyMenu;

    public ArrayList<String> cmdsAlgo = new ArrayList<>(Arrays.asList(
            ALGO_DFS,
            ALGO_BFS,
            ALGO_PATH,
            ALGO_PRIM
    ));

    public final ArrayList<String> cmdsFile =
        new ArrayList<>(Arrays.asList(
            "New",
            "Exit"
    ));
    public final ArrayList<String> cmdsMode =
        new ArrayList<>(Arrays.asList(
            "Add a Vertex",
            "Add an Edge",
            "Remove a Vertex",
            "Remove an Edge",
            "None"
    ));

    public final ArrayList<String> cmdsHist =
        new ArrayList<>(Arrays.asList(
            "List Components",
            "Undo",
            "Redo"
        ));

    public MenuBar(MainFrame mainFrame, Graph graph, ModeLabel modeLabel, Display display)
    {
        this.mainFrame = mainFrame;
        this.modeLabel = modeLabel;
        this.display = display;
        this.graph = graph;

        // NOTE: Home button at the top of the bar re-summons the spotlight search panel.
        JMenu homeMenu = new JMenu("Home");
        JMenu fileMenu = new JMenu("File");
        JMenu modeMenu = new JMenu("Mode");
        JMenu algoMenu = new JMenu("Algorithms");
        JMenu histMenu = new JMenu("History");

        // NOTE: Glyphs on the menu rows so the stacked bar reads by shape, not just text.
        homeMenu.setIcon(AppIcons.glyph("menu-home"));
        fileMenu.setIcon(AppIcons.glyph("menu-file"));
        modeMenu.setIcon(AppIcons.glyph("menu-mode"));
        algoMenu.setIcon(AppIcons.glyph("menu-algo"));
        histMenu.setIcon(AppIcons.glyph("menu-hist"));

        for (String cmd1 : cmdsFile)
            fileMenu.add(new MenuItem(this, cmd1));

        for (String cmd2 : cmdsMode)
            modeMenu.add(new MenuItem(this, cmd2));

        for (String cmd3 : cmdsAlgo)
            algoMenu.add(new MenuItem(this, cmd3));

        for (String cmd4 : cmdsHist)
            histMenu.add(new MenuItem(this, cmd4));

        // NOTE: Home is now a JMenu so the styling loop below sizes/positions it exactly
        // like File/Mode/Algorithms/History; its item re-summons the search panel.
        javax.swing.JMenuItem homeItem = new javax.swing.JMenuItem("Show Search Panel");
        homeItem.addActionListener(e -> goHome());
        homeMenu.add(homeItem);

        add(homeMenu);
        add(fileMenu);
        add(modeMenu);
        add(algoMenu);
        add(histMenu);

        // NOTE: keep references so the search bar can open these menus directly.
        this.historyMenu = histMenu;
        this.modeMenu = modeMenu;
        this.algoMenu = algoMenu;

        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setBackground(Palette.TRANSPARENT);
        setFont(Typography.UI_FONT);

        // NOTE: Stack the menus top-to-bottom down the bar (JMenuBar defaults to horizontal).
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        for (JMenu m : new JMenu[]{homeMenu, fileMenu, modeMenu, algoMenu, histMenu})
        {
            m.setFont(getFont());
            m.setIconTextGap(15);

            // NOTE: Keep the top-level menu buttons transparent so the panel fill
            // shows through instead of the flat near-black look.
            m.setOpaque(false);
            m.setBorder(new EmptyBorder(0, 15, 0, 0));
            m.setBackground(Palette.TRANSPARENT);

            // NOTE: Stretch each menu across the bar and left-align it.
            m.setAlignmentX(Component.LEFT_ALIGNMENT);
            m.setMaximumSize(new Dimension(innerWidth(), MENU_H));
            m.setPreferredSize(new Dimension(innerWidth(), MENU_H));
        }
    }

    // NOTE: Inner column width: the panel bar minus it's padding on both sides.
    private int innerWidth()
    {
        return visualizer.MainFrame.SIDEBAR_W - 2 * (SidePanel.MARGIN + SidePanel.PAD);
    }

    @Override
    public Dimension getPreferredSize()
    {
        // NOTE: File / Mode / Algorithms / History
        int rows = 4;
        return new Dimension(innerWidth(), rows * MENU_H + (rows + 1) * ROW_GAP);
    }

    // NOTE: No fill of its own: the host SidePanel already paints the graph-frame
    // background behind these menus, so painting again would just double it up.
    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
    }

    // NOTE: spotlight-bar shortcuts open the same top-level menus the sidebar uses.
    public void openModeMenu()
    {
        if (modeMenu != null)
            modeMenu.getPopupMenu().show(modeMenu, 0, modeMenu.getHeight());
    }

    public void openAlgorithmMenu()
    {
        if (algoMenu != null)
            algoMenu.getPopupMenu().show(algoMenu, 0, algoMenu.getHeight());
    }

    // NOTE: the Home behavior is owned by MenuBar; it re-summons the search panel.
    public void goHome()
    {
        mainFrame.setSearchPanelVisible(true);
    }
}
