package visualizer.panel;

import java.awt.*;
import javax.swing.*;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.Timer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ListSelectionModel;

import visualizer.graph.Graph;
import visualizer.theme.Palette;
import visualizer.icon.IconUtils;
import visualizer.status.StateRenderer;
import visualizer.border.RoundedBorder;
import visualizer.theme.Typography;
import visualizer.graph.GraphState;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import java.time.format.DateTimeFormatter;

import java.util.List;

public class SearchPanel extends JPanel
{
    public static final int FIELD_BTN_GAP = 10;
    public static final int FIELD_WIDTH = 760;
    public static final int BAR_HEIGHT = 60;

    public static final int BAR_V_GAP = 10;         // NOTE: gap between the bar and the history card
    public static final int HISTORY_HEIGHT = 200;   // NOTE: visible height of the persistent history list
    public static final int HISTORY_WIDTH = 1000;   // NOTE: visible height of the persistent history list

    // NOTE: corner radius of the rounded card
    private static final int CORNER = 45;
    // NOTE: top padding inside the card
    private static final int TOP_PAD = 45;

    // NOTE: left padding inside the card
    // NOTE: compensated for the bar's FlowLayout leading gap (FIELD_BTN_GAP)
    // so the search field's left inset matches its top inset
    private static final int LEFT_PAD = TOP_PAD - FIELD_BTN_GAP;

    private final JPanel wrapper = new JPanel()   // NOTE: bar + persistent history stacked vertically
    {
        @Override
        protected void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // NOTE: Draw main-panel background rectangle
            g2.setColor(Palette.BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER, CORNER);

            g2.dispose();
        }
    };

    private final JTextField field = new JTextField();

    private final JButton algorithmButton;
    private final JButton generateButton;
    private final JButton modeButton;

    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>();

    private Graph graph;

    public SearchPanel()
    {
        // NOTE: bar (field + icon buttons)
        // NOTE: the horizontal spotlight bar
        JPanel bar = new JPanel();
        bar.setOpaque(false);
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, FIELD_BTN_GAP, 0));

        this.field.setOpaque(false);
        this.field.setForeground(Palette.TEXT);
        this.field.setCaretColor(Palette.TEXT);
        this.field.setFont(Typography.SEARCH_FONT);
        this.field.setPreferredSize(new Dimension(FIELD_WIDTH, BAR_HEIGHT));
        this.field.setMinimumSize(new Dimension(FIELD_WIDTH, BAR_HEIGHT));
        this.field.setMaximumSize(new Dimension(FIELD_WIDTH, BAR_HEIGHT));
        this.field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(60, 10), BorderFactory.createEmptyBorder(0, 20, 0, 10)));

        this.algorithmButton = IconUtils.makeIconButton("menu-algo", "Algorithms");
        this.generateButton = IconUtils.makeIconButton("generate", "Generate");
        this.modeButton = IconUtils.makeIconButton("menu-mode", "Mode");

        bar.add(this.field);
        bar.add(this.modeButton);
        bar.add(this.generateButton);
        bar.add(this.algorithmButton);

        // NOTE: persistent history card
        // NOTE: Persistent (always-visible) history list — not a dropdown
        JPanel historyCard = new JPanel();
        historyCard.setOpaque(false);
        historyCard.setLayout(new BoxLayout(historyCard, BoxLayout.Y_AXIS));
        historyCard.setBorder(BorderFactory.createEmptyBorder(50, 60, 0, 0));

        JPanel historyPanel = HistoryPanel.get();

        this.historyList.setModel(this.historyModel);
        this.historyList.setBackground(Palette.BG);
        this.historyList.setForeground(Palette.TEXT);
        this.historyList.setSelectionBackground(Palette.BG);
        this.historyList.setSelectionForeground(Palette.WHITE);
        this.historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.historyList.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        this.historyList.setCellRenderer(new StateRenderer());
        this.historyList.setFont(Typography.LIST_FONT);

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
        scroll.setPreferredSize(new Dimension(HISTORY_WIDTH, HISTORY_HEIGHT));
        scroll.setMaximumSize(new Dimension(HISTORY_WIDTH, HISTORY_HEIGHT));
        scroll.setBorder(BorderFactory.createEmptyBorder());

        historyCard.add(historyPanel);
        historyCard.add(scroll);

        // NOTE: wrapper
        this.wrapper.setOpaque(false);
        this.wrapper.setBorder(BorderFactory.createEmptyBorder(TOP_PAD, LEFT_PAD, 0, 0));
        this.wrapper.setLayout(new BoxLayout(this.wrapper, BoxLayout.Y_AXIS));
        this.wrapper.add(bar);
        this.wrapper.add(Box.createVerticalStrut(BAR_V_GAP));
        this.wrapper.add(historyCard);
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
        Timer refreshTimer = new Timer(700, e -> populate());
        refreshTimer.setRepeats(true);
        refreshTimer.start();
    }

    private void populate()
    {
        int prevSelection = historyList.getSelectedIndex();
        historyModel.clear();

        if (graph == null)
            return;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<GraphState> states = graph.getHistoryStates();
        for (int i = states.size() - 1; i > 0; i--)
        {
            GraphState s = states.get(i);
            String label;

            if (i == states.size() - 1)
                label = String.format("Current state  /  %d vertices  /  %d edges  /  %s",
                        s.vertices.size(), s.edges.size(), s.date.format(formatter));

            else label = String.format("%s  /  %d vertices  /  %d edges",
                    s.date, s.vertices.size(), s.edges.size());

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
    public JButton getAlgorithmButton() { return algorithmButton; }
    public JButton getGenerateButton() { return generateButton; }
    public JButton getModeButton() { return modeButton; }
    public JTextField getField() { return field; }
}
