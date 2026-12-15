package visualizer;

import visualizer.theme.Theme;
import javax.swing.SwingUtilities;

public class ApplicationRunner
{
    public static void main(String[] args)
    {
        Theme.apply();
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
