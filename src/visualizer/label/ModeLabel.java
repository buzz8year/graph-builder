package visualizer.label;

import visualizer.status.StatusPanel;
import visualizer.theme.Typography;

import javax.swing.*;
import java.awt.*;

// NOTE: The single source of truth for the selected mode/command. Both surfaces -- this
// label and the status pill (StatusLabel) -- read from here, so one update() call moves
// the value everywhere. The pill used to keep its own copy of the name, which is how the
// two drifted apart.
public class ModeLabel extends JLabel
{
    public final static String LABEL = "CURRENT ";
    public final static String CMD_INIT = "Add a Vertex";
    public final static String CMD_NONE = "None";
    public String cmd = CMD_INIT;

    // Mirrors cmd into the status pill; wired once by MainFrame.
    private StatusPanel statusPanel;

    // NOTE: optional callbacks fired when a command is applied (update) or the
    // mode returns to the initial/cleared state (reset/clear). MainFrame wires
    // these to hide/show the floating Spotlight search bar that now shares the
    // graph's frame: applying any mode/command hides it; New / clear restores it.
    private Runnable onApply;
    private Runnable onClear;

    public void attachSearchBar(Runnable onApply, Runnable onClear)
    {
        this.onApply = onApply;
        this.onClear = onClear;
    }

    public ModeLabel(String name)
    {
        super(LABEL + name, SwingConstants.RIGHT);

        setName("Mode");
        setForeground(Color.WHITE);
        setFont(Typography.UI_FONT_BOLD);
        setToolTipText("The mode or command currently selected.");
    }

    public void attachStatus(StatusPanel statusPanel)
    {
        this.statusPanel = statusPanel;
    }

    public void update(String name)
    {
        cmd = name;
        setText(LABEL + cmd);
        push();

        // NOTE: a mode/command was applied -> notify to hide the search bar.
        if (onApply != null)
            SwingUtilities.invokeLater(onApply);
    }

    public void clear()
    {
        cmd = CMD_NONE;
        setText(LABEL + CMD_NONE);
        push();

        // NOTE: mode cleared -> notify to restore the search bar.
        if (onClear != null)
            SwingUtilities.invokeLater(onClear);
    }

    public void reset()
    {
        cmd = CMD_INIT;
        setText(LABEL + CMD_INIT);
        push();

        // NOTE: returned to the initial mode -> notify to restore the search bar.
        if (onClear != null)
            SwingUtilities.invokeLater(onClear);
    }

    // NOTE: Tell the pill the name changed (it owns only the run-state, never the name).
    private void push()
    {
        if (statusPanel != null)
            statusPanel.modeChanged();
    }

    @Override
    public void setText(String text)
    {
        // NOTE: skip redundant repaints
        if (getText().equals(text))
            return;

        super.setText(text);
    }
}
