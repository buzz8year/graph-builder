package visualizer.edge;


import visualizer.theme.Typography;
import javax.swing.*;
import java.awt.*;

public class EdgeLabel extends JLabel
{
    public EdgeLabel(String text)
    {
        super(text, SwingConstants.CENTER);

        setFont(Typography.MONO_FONT);   // edge weights render in the chat's code stack
        setForeground(Color.WHITE);
    }
}
