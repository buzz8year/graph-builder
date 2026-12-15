package visualizer.panel;

import visualizer.MainFrame;
import visualizer.border.RoundedBorder;
import visualizer.icon.AppIcons;
import visualizer.menu.MenuBar;
import visualizer.status.StatusLabel;
import visualizer.util.ContrastDimmer;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;


// NOTE: Left panel bar: the menu bar and the status bar now live here instead of
// floating over the frame (top menu strip / bottom status pill over the graph).
// The bar keeps the same fill as the graph frame (ApplicationRunner.BG) and is
// drawn as a rounded card (CORNER) sitting inside a MARGIN on every side;
// the card is edged by a hairline #ffffff10 outline over its lighter fill.
public class SidePanel extends JPanel
{
    public StatusLabel statusLabel;
    public MenuBar menuBar;

    // NOTE: chat --gutter around the contents
    public static final int PAD = 16;

    // NOTE: the top gutter is 20px deeper than the other three, so the content starts
    // further down inside the rounded card.

    // NOTE: non-actionable first combo entry
    public static final String DEMO_PLACEHOLDER = "-- Generate --";

    // NOTE: gap between the card and the panel edge
    public static final int PAD_TOP = PAD + 20;
    public static final int MARGIN = 60;

    // NOTE: corner radius of the rounded card
    public static final int CORNER = 35;

    public SidePanel(MenuBar menuBar, StatusLabel statusLabel)
    {
        this.menuBar = menuBar;
        this.statusLabel = statusLabel;

        setName("SidePanel");
        setLayout(new BorderLayout());
        setOpaque(true);

        // NOTE: Side-rail color copied from the chat window's sidebar (#1b1b1b).
        setBackground(visualizer.ApplicationRunner.RAIL);
        setBorder(BorderFactory.createEmptyBorder(MARGIN + PAD_TOP, MARGIN + PAD, MARGIN + PAD, MARGIN + PAD));

        // NOTE: Menus stack at the top of the bar.
        JPanel menuPanel = new JPanel(new BorderLayout());
        menuPanel.add(menuBar, BorderLayout.NORTH);
        menuPanel.setOpaque(false);

        JPanel demoPanel = new JPanel(new BorderLayout());
        demoPanel.setOpaque(false);
        setDemoSelect(demoPanel);

        // NOTE: The status zone anchors to the bottom of the bar. It is a few px wider
        // than the bar's inner column and keeps its own preferred height: the
        // wrapped algorithm output needs that height, and the graph's bottom edge
        // would otherwise be pinned over the zone's rounded corner.
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.SOUTH);
        statusPanel.setOpaque(false);
        setUndoRedoRow(statusPanel);

        menuPanel.add(statusPanel, BorderLayout.SOUTH);

        add(menuPanel, BorderLayout.NORTH);
        add(demoPanel, BorderLayout.CENTER);

        setPreferredSize(new Dimension(MainFrame.SIDEBAR_W, MainFrame.H));
    }


    private void setDemoSelect(JPanel demoPanel)
    {
        String[] demoKeys = { "", "random", "binary-tree", "heap" };
        String[] demoStrategies = { DEMO_PLACEHOLDER, "Random 3D Graph", "Binary Tree", "Max-Heap" };
        JComboBox<String> demoComboBox = getStringJComboBox(demoStrategies);

        // NOTE: Vertex-count spinner + checkbox below the demo combo.
        JCheckBox amountCheckbox = new JCheckBox("Amount:", false);

        JSpinner amountSpinner = new JSpinner(new SpinnerNumberModel(20, 3, 500, 1));
        amountSpinner.setEnabled(false);
        amountSpinner.setBorder(new RoundedBorder(8, 6));
        amountSpinner.putClientProperty("JComponent.sizeMinimum", new Dimension(60, 26));
        amountCheckbox.addActionListener(e -> amountSpinner.setEnabled(amountCheckbox.isSelected()));

        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        amountPanel.setOpaque(false);
        amountPanel.add(amountCheckbox);
        amountPanel.add(amountSpinner);

        demoComboBox.addItemListener(e ->
        {
            if (e.getStateChange() != java.awt.event.ItemEvent.SELECTED)
                return;

            int i = Math.max(0, Math.min(demoKeys.length - 1, demoComboBox.getSelectedIndex()));
            if (Objects.equals(DEMO_PLACEHOLDER, demoStrategies[i]))
                return;

            menuBar.graph.announce("Generate: " + demoStrategies[i]);
            if (amountSpinner.getEditor() instanceof JSpinner.DefaultEditor ed)
            {
                try { ed.commitEdit(); }
                catch (Exception ignored) {}
            }

            int vc = amountCheckbox.isSelected()
                    ? ((Number) amountSpinner.getValue()).intValue()
                    : 0;

            menuBar.graph.runDemo(demoKeys[i], vc);
            menuBar.graph.markDone();
        });
        demoComboBox.putClientProperty("JComboBox.buttonStyle", "none");
        demoComboBox.putClientProperty("JComponent.borderColor", new Color(0, 0, 0, 0));
        demoComboBox.setBorder(new RoundedBorder(40, 11));

        // NOTE: To prevent checkbox from being stretched along all available height.
        JPanel demoWrapperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        demoWrapperPanel.add(demoComboBox);
        // NOTE: The amount row sits directly under the demo comboBox.
        demoWrapperPanel.add(amountPanel, BorderLayout.SOUTH);

        demoPanel.add(demoWrapperPanel, BorderLayout.CENTER);

    }


    private void setUndoRedoRow(JPanel statusHolder)
    {
        // NOTE: Undo/Redo shortcuts sit directly above the status zone, drawn with
        // the same glyphs as the History menu rows and doing what those items
        // do (no-ops when there is nothing on the stack). Executing one shows
        // the command in the status zone, then dims it like every other.
        JPanel undoRedoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 20));
        undoRedoRow.setOpaque(false);

        JButton undoButton = new JButton(AppIcons.glyph("undo"));
        undoButton.setMargin(new Insets(4, 6, 4, 6));
        undoButton.getAccessibleContext().setAccessibleName("Undo");
        undoButton.setToolTipText("Undo");
        undoButton.setFocusable(false);

        ContrastDimmer.lowContrast(undoButton);
        undoButton.addActionListener(e -> {
            if (!menuBar.graph.history.canUndo()) return;
            menuBar.graph.announce("Undo");
            menuBar.graph.undo();
            menuBar.graph.markDone();
        });

        JButton redoButton = new JButton(AppIcons.glyph("redo"));
        redoButton.setMargin(new Insets(4, 6, 4, 6));
        redoButton.getAccessibleContext().setAccessibleName("Redo");
        redoButton.setToolTipText("Redo");
        redoButton.setFocusable(false);

        ContrastDimmer.lowContrast(redoButton);
        redoButton.addActionListener(e -> {
            if (!menuBar.graph.history.canRedo()) return;
            menuBar.graph.announce("Redo");
            menuBar.graph.redo();
            menuBar.graph.markDone();
        });

        undoRedoRow.add(undoButton);
        undoRedoRow.add(redoButton);

        statusHolder.add(undoRedoRow, BorderLayout.NORTH);
    }


    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // NOTE: The bar's frame matches the graph frame's fill (BG), so the panel
        // blends into the canvas; the card inside it is a shade lighter.
        g2.setColor(visualizer.ApplicationRunner.BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        int m = MARGIN;
        int cardW = Math.max(1, getWidth() - 2 * m);
        int cardH = Math.max(1, getHeight() - 2 * m);

        g2.setColor(visualizer.ApplicationRunner.PANEL);   // a quant lighter than BG
        g2.fillRoundRect(m, m, cardW, cardH, 2 * CORNER, 2 * CORNER);

        // NOTE: hairline #ffffff10 outline, inset by 1px so the stroke sits inside the
        // fill -- a faint edge, so the card reads as raised without a hard line.
        g2.setColor(new Color(0x10ffffff, true));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(m, m, cardW - 1, cardH - 1, 2 * CORNER, 2 * CORNER);

        g2.dispose();
    }


    private static JComboBox<String> getStringJComboBox(String[] demoStrategies)
    {
        JComboBox<String> demoSelect = new JComboBox<>(demoStrategies);
        demoSelect.setFocusable(false);
        demoSelect.setToolTipText("Generation strategy: random spanning tree + cycles, or a complete binary tree laid out by level");
        return demoSelect;
    }
}
