package visualizer.menu;

import visualizer.label.Display;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class MenuListener implements ActionListener
{
    public MenuBar menuBar;

    public MenuListener(MenuBar menuBar)
    {
        this.menuBar = menuBar;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent)
    {
        String command = actionEvent.getActionCommand();

        // NOTE: Undo/Redo are actions on the history stack, not modes: handle them
        // before the mode label is overwritten (the old code let them fall
        // through and did nothing useful).
        if (command.equals(MenuBar.CMD_UNDO))
        {
            menuBar.graph.undo();
            return;
        }
        if (command.equals(MenuBar.CMD_REDO))
        {
            menuBar.graph.redo();
            return;
        }

        // NOTE: one call moves both surfaces now: ModeLabel owns the name and pushes it
        // to the status pill.
        menuBar.graph.modeLabel.update(command);

        // Leaving "Add an Edge" drops any endpoint selection so the pulsing
        // "selected" animation always reflects the real state of the current mode.
        if (!command.equals("Add an Edge"))
            menuBar.graph.clearSelected();

        if (command.equals("Exit"))
            System.exit(0);

        else if (command.equals("New")) {
            menuBar.graph.clear();
            menuBar.graph.modeLabel.reset();
            menuBar.graph.repaint();
        }
        else if (command.contains("List"))
            menuBar.graph.listComponents();

        else if (command.contains("Algo") || command.contains("Search"))
            menuBar.display.update(Display.STATE_INIT);
    }
}
