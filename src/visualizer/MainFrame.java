package visualizer;


import visualizer.theme.Palette;
import com.formdev.flatlaf.ui.FlatNativeMacLibrary;
import com.formdev.flatlaf.util.SystemInfo;
import visualizer.graph.Graph;
import visualizer.label.Display;
import visualizer.label.ModeLabel;
import visualizer.menu.MenuBar;
import visualizer.panel.SidePanel;
import visualizer.panel.SearchPanel;
import visualizer.status.StatusPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


public class MainFrame extends JFrame
{
    public Graph graph;
    public Display display;
    public ModeLabel modeLabel;
    public StatusPanel statusPanel;
    public SidePanel sidePanel;
    public MenuBar menuBar;

    // NOTE: Width of the left panel bar that hosts the menu bar and the status bar.
    // Widened well past the chat window's --sidebar-width token: the status bar
    // lives in this column, and 420px gives the wrapped algorithm output wide
    // lines, so a long traversal reads in full within the zone.
    public static final int SIDEBAR_W = 420;

    // NOTE: Fill the usable screen (excludes macOS menu bar / Dock) rather than a fixed 800x600.
    public static final Rectangle SCREEN = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    public static final int H = SCREEN.height;
    public static final int W = SCREEN.width;

    // NOTE: Native macOS window corner radius (px). macOS draws decorated-window
    // corners at a fixed OS radius; FlatLaf's native macOS library can override it
    // with an arbitrary radius via setWindowRoundedBorder(). Only takes effect on
    // the real window, so it must be applied after setVisible().
    private final SearchPanel searchPanel;
    private final JLayeredPane centerPane;
    private boolean searchPanelVisible = true;
    public static final int WINDOW_CORNER_RADIUS = 16;
    // private static final int TOP_FLOAT_PAD = 22;

    // NOTE: Native window border stroke: color #aaaaaa, drawn 1px wide. A width of
    // 0 would draw no stroke at all, so the color needs a non-zero width to be visible.
    public static final Color WINDOW_BORDER_COLOR = Palette.WINDOW_BORDER;
    public static final float WINDOW_BORDER_WIDTH = 0.75f;

    /**
     * Rounds the real NSWindow corners to {@link #WINDOW_CORNER_RADIUS}px and draws a
     * {@link #WINDOW_BORDER_WIDTH}px border in {@link #WINDOW_BORDER_COLOR}.
     */
    private void applyRoundedWindowBorder()
    {
        if (!SystemInfo.isMacOS || !isDisplayable() || !FlatNativeMacLibrary.isLoaded())
            return;

        // NOTE: (window, radius, border-width, border-color-rgb)
        FlatNativeMacLibrary.setWindowRoundedBorder(this, WINDOW_CORNER_RADIUS,
                WINDOW_BORDER_WIDTH, WINDOW_BORDER_COLOR.getRGB());
    }

    public MainFrame()
    {
        super("Graph-Algorithms Visualizer");

        // NOTE: keep the frame DECORATED (do not call setUndecorated(true)).
        // An undecorated JFrame cannot be resized natively on macOS — no OS resize
        // edges. A decorated frame is natively resizable, so setResizable(true)
        // gives real drag-to-resize borders.
        setResizable(true);
        setBackground(Palette.BG);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setBounds(SCREEN);

        // NOTE: native macOS "full window content": extend the content pane to the very top
        // (y=0) and make the native title bar transparent so the navy frame background
        // (0x171a21) bleeds behind the traffic lights. JDK 12+ root-pane client properties;
        // must be set before the window is shown (buildContent calls setVisible).
        JRootPane root = getRootPane();
        root.putClientProperty("apple.awt.fullWindowContent", true);
        root.putClientProperty("apple.awt.transparentTitleBar", true);
        root.putClientProperty("apple.awt.windowTitleVisible", false);

        // NOTE: add padding around the NATIVE traffic lights (FlatLaf 3.4). This property
        // accepts only the presets "medium" or "large" — not an arbitrary pixel value.
        root.putClientProperty("FlatLaf.macOS.windowButtonsSpacing", "large");

        setDisplay();
        setMode();
        setStatus();

        // NOTE: the search bar now lives in the SAME frame as the graph,
        // as a floating overlay inside a layered center pane (the graph fills the
        // pane; the bar is centred near the top). This replaces the old separate
        // NORTH band, so the search panel shares the graph's frame.
        centerPane = new JLayeredPane();
        centerPane.setOpaque(false);
        centerPane.addComponentListener(new ComponentAdapter()
        {
            @Override public void componentResized(ComponentEvent e) { layoutCenter(); }
        });
        add(centerPane, BorderLayout.CENTER);

        // NOTE: now adds the graph into centerPane (see setGraph())
        setGraph();
        setMenu();

        // NOTE: the layered center pane has a null layout, so it would otherwise
        // report a near-zero preferred size and shrink the window. Mirror the
        // graph's preferred size so the frame keeps its 700x500 canvas area.
        if (graph != null)
            centerPane.setPreferredSize(graph.getPreferredSize());

        searchPanel = new SearchPanel();
        centerPane.add(searchPanel.getPanel(), JLayeredPane.PALETTE_LAYER);

        // NOTE: the saved-state history now lives in a persistent card under the search
        // field (always visible); picking a state restores it.
        searchPanel.attachHistory(graph);

        // NOTE: restore the spotlight-bar icon shortcuts — Algorithm, Mode and Generate.
        searchPanel.getModeButton().addActionListener(e -> menuBar.openModeMenu());
        searchPanel.getAlgorithmButton().addActionListener(e -> menuBar.openAlgorithmMenu());
        searchPanel.getGenerateButton().addActionListener(e -> graph.runDemo());

        // NOTE: hide the search bar whenever a mode/command is applied; restore it
        // on New / clear so the floating spotlight returns to the initial state.
        modeLabel.attachSearchBar(() -> setSearchPanelVisible(false),
                                  () -> setSearchPanelVisible(true));

        // NOTE: TitlePanel creation muted — the frame is now decorated with a transparent
        // native macOS title bar (fullWindowContent), so the OS traffic lights already give
        // close / minimize / zoom and the custom bar is redundant. Re-enable by uncommenting.
        // TitlePanel titlePanel = new TitlePanel(this);
        // titlePanel.build();

        // NOTE: thin navy strip at the very top. fullWindowContent puts the content pane at
        // y=0, so this paints the frame background (0x171a21) over the title-bar band and the
        // macOS dark-mode top rim blends into dark navy instead of reading as a white line.
        // Pure background — no buttons (the native traffic lights handle close/min/zoom).
        // NOTE: position the graph (fill) and the floating search bar (top-center)
        // within the layered center pane now that the canvas has its real size.
        layoutCenter();

        // NOTE: initial pseudo-3D
        graph.relayout3D();
        setVisible(true);

        // NOTE: re-center once realized
        SwingUtilities.invokeLater(this::layoutCenter);

        // NOTE: round the native window corners to WINDOW_CORNER_RADIUS and draw the
        // border; re-apply on resize / re-show because macOS can reset it when zoomed.
        applyRoundedWindowBorder();
        addComponentListener(new ComponentAdapter()
        {
            @Override public void componentResized(ComponentEvent e) { applyRoundedWindowBorder(); }
            @Override public void componentShown(ComponentEvent e)   { applyRoundedWindowBorder(); }
        });

        // NOTE: start the slowed random demo immediately
        if (System.getProperty("demo.autostart") != null)
            graph.runDemo();

        // NOTE: The menu bar and the status bar are laid out inside the left panel bar,
        // so nothing here has to re-anchor them on resize.
    }


    public void setDisplay()
    {
        display = new Display();
        // NOTE: The old red result label is retired: Display.update() mirrors its text
        // into the status bar, so we keep the object but never render it.
    }


    public void setMode()
    {
        modeLabel = new ModeLabel("Add a Vertex");
        add(modeLabel);
    }


    public void setGraph()
    {
        graph = new Graph(modeLabel, statusPanel, display);
        display.setGraph(graph);

        // NOTE: The graph keeps the rest of the content pane; the left panel bar takes
        // WEST, so BorderLayout shrinks the canvas by SIDEBAR_W. The canvas
        // reaches the bottom of the pane, which lets the status zone keep the
        // height it needs to wrap the algorithm output over 4 lines.
        centerPane.add(graph, JLayeredPane.DEFAULT_LAYER);
    }

    // NOTE: lays out the layered center pane -- the graph fills it and the
    // Spotlight bar floats centred near the top. Called on construction and on
    // every center-pane resize so the bar stays centred as the window changes.
    private void layoutCenter()
    {
        if (centerPane == null) return;
        Dimension s = centerPane.getSize();

        if (graph != null)
            graph.setBounds(0, 0, s.width, s.height);

        if (searchPanel != null)
        {
            JPanel bar = searchPanel.getPanel();
            bar.setVisible(searchPanelVisible);
            Dimension p = bar.getPreferredSize();
            // NOTE: center the bar in BOTH axes -- macOS Spotlight floats in the
            // middle of the frame, so the search panel sits at the center of the
            // whole window rather than pinned to the top.
            int x = (s.width - p.width) / 2;
            int y = (s.height - p.height) / 2;
            bar.setBounds(x, y, p.width, p.height);
        }
        centerPane.repaint();
    }

    // NOTE: shows/hides the floating search bar. Hidden when a command
    // is applied (the graph/mode surface takes over); restored on New / clear.
    public void setSearchPanelVisible(boolean visible)
    {
        if (searchPanelVisible == visible) return;
        searchPanelVisible = visible;
        layoutCenter();
    }


    public void setMenu()
    {
        menuBar = new MenuBar(this, graph, modeLabel, display);

        // NOTE: The menu bar and the status bar become the contents of one left panel bar.
        sidePanel = new SidePanel(menuBar, statusPanel);
        add(sidePanel, BorderLayout.WEST);
    }

    public void setStatus()
    {
        // NOTE: wire the two surfaces together here, once: the pill reads the name from
        // ModeLabel, and ModeLabel pushes its repaints to the pill.
        statusPanel = new StatusPanel(modeLabel);
        modeLabel.attachStatus(statusPanel);
    }
}
