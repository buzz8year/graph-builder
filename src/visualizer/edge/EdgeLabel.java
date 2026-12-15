package visualizer.edge;

import javax.swing.*;
import java.awt.*;

public class EdgeLabel extends JLabel
{
    public EdgeLabel(String text)
    {
        super(text, SwingConstants.CENTER);

        setFont(visualizer.ApplicationRunner.MONO_FONT);   // edge weights render in the chat's code stack
        setForeground(Color.WHITE);
    }
}
