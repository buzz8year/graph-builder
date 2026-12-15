package visualizer.panel;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.DefaultListModel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JScrollPane;
import visualizer.ApplicationRunner;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import visualizer.border.RoundedBorder;
import visualizer.graph.Graph;
import visualizer.graph.GraphState;
import visualizer.icon.IconUtils;

public class SearchPanel extends JPanel
{
    public static final int FIELD_BTN_GAP = 10;
    public static final int FIELD_WIDTH = 760;
    public static final int BAR_HEIGHT = 60;

    public static final int BAR_V_GAP = 10;        // NOTE: gap between the bar and the history card
    public static final int HISTORY_HEIGHT = 200;   // NOTE: visible height of the persistent history list
    public static final int HISTORY_WIDTH = 1000;   // NOTE: visible height of the persistent history list

    private final JPanel bar = new JPanel();         // NOTE: the horizontal spotlight bar
    private final JPanel wrapper = new JPanel();     // NOTE: bar + persistent history stacked vertically
    private final JTextField field = new JTextField();
    private final JButton algorithmButton;
    private final JButton generateButton;
    private final JButton modeButton;

    // NOTE: Persistent (always-visible) history list — not a dropdown
    private final JPanel historyCard = new JPanel();
    private final JList<String> historyList = new JList<>();
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();

    private Timer refreshTimer;
    private Graph graph;

    public SearchPanel()
    {
        // NOTE: bar (field + icon buttons)
        this.bar.setOpaque(false);
        this.bar.setLayout(new FlowLayout(FlowLayout.LEFT, FIELD_BTN_GAP, 0));

        this.field.setOpaque(false);
        this.field.setForeground(ApplicationRunner.TEXT);
        this.field.setCaretColor(ApplicationRunner.TEXT);
        this.field.setFont(ApplicationRunner.UI_FONT.deriveFont(22.0f));
        this.field.setPreferredSize(new Dimension(FIELD_WIDTH, BAR_HEIGHT));
        this.field.setMinimumSize(new Dimension(FIELD_WIDTH, BAR_HEIGHT));
        this.field.setMaximumSize(new Dimension(FIELD_WIDTH, BAR_HEIGHT));
        this.field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(60, 10), BorderFactory.createEmptyBorder(0, 20, 0, 8)));

        this.generateButton = IconUtils.makeIconButton("generate", "Generate");
        this.algorithmButton = IconUtils.makeIconButton("menu-algo", "Algorithms");
        this.modeButton = IconUtils.makeIconButton("menu-mode", "Mode");

        this.bar.add(this.field);
        this.bar.add(this.algorithmButton);
        this.bar.add(this.modeButton);
        this.bar.add(this.generateButton);

        // NOTE: persistent history card
        this.historyCard.setOpaque(false);
        this.historyCard.setLayout(new BoxLayout(this.historyCard, BoxLayout.Y_AXIS));
        this.historyCard.setBorder(BorderFactory.createEmptyBorder(50, 60, 0, 0));

        JPanel historyPanel = HistoryPanel.get();

        this.historyList.setModel(this.historyModel);
        this.historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.historyList.setFont(ApplicationRunner.UI_FONT.deriveFont(15.0f));
        this.historyList.setBackground(ApplicationRunner.BG);
        this.historyList.setForeground(ApplicationRunner.TEXT);
        this.historyList.setSelectionBackground(ApplicationRunner.ACCENT);
        this.historyList.setSelectionForeground(ApplicationRunner.BG);
        this.historyList.setCellRenderer(new StateRenderer());
        this.historyList.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        this.historyList.addMouseListener(new MouseAdapter()
        {
            @Override public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 1)
                    restoreSelected();
            }
        });

        this.historyList.addKeyListener(new KeyAdapter()
        {
            @Override public void keyPressed(KeyEvent e)
            {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    restoreSelected();
            }
        });

        JScrollPane scroll = new JScrollPane(this.historyList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ApplicationRunner.BG);
        scroll.setPreferredSize(new Dimension(HISTORY_WIDTH, HISTORY_HEIGHT));
        scroll.setMaximumSize(new Dimension(HISTORY_WIDTH, HISTORY_HEIGHT));

        this.historyCard.add(historyPanel);
        this.historyCard.add(scroll);

        // NOTE: wrapper
        this.wrapper.setOpaque(false);
        this.wrapper.setLayout(new BoxLayout(this.wrapper, BoxLayout.Y_AXIS));
        this.wrapper.add(this.bar);
        this.wrapper.add(Box.createVerticalStrut(BAR_V_GAP));
        this.wrapper.add(this.historyCard);
    }

    /**
     * NOTE: Attaches the graph so the persistent history card reflects the saved states.
     * The card is always visible (not a popup); it refreshes on graph changes.
     */
    public void attachHistory(Graph graph)
    {
        this.graph = graph;
        populate();

        // NOTE: cheap periodic refresh keeps the card current as edits/demo mutate the graph
        this.refreshTimer = new Timer(700, e -> populate());
        this.refreshTimer.setRepeats(true);
        this.refreshTimer.start();
    }

    private void populate()
    {
        int prevSelection = historyList.getSelectedIndex();
        historyModel.clear();

        if (graph == null)
            return;

        List<GraphState> states = graph.getHistoryStates();
        for (int i = 0; i < states.size(); i++)
        {
            GraphState s = states.get(i);
            String label = String.format("%d.  %d vertices  ·  %d edges",
                i + 1, s.vertices.size(), s.edges.size());

            if (i == states.size() - 1)
                label += "   (current)";

            historyModel.addElement(label);
        }

        // NOTE: preserve selection across refreshes unless it no longer exists
        if (prevSelection >= 0 && prevSelection < historyModel.size())
            historyList.setSelectedIndex(prevSelection);
    }

    private void restoreSelected()
    {
        int index = historyList.getSelectedIndex();
        if (index < 0)
            return;
        graph.restoreHistoryState(index);
        populate();
    }



    public JPanel getPanel() { return wrapper; }
    public JTextField getField() { return field; }
    public JButton getAlgorithmButton() { return algorithmButton; }
    public JButton getGenerateButton() { return generateButton; }
    public JButton getModeButton() { return modeButton; }
}
