package visualizer.vertex;


import visualizer.theme.Typography;
import javax.swing.*;
import java.awt.*;

public class VertexLabel extends JLabel
{
    public VertexLabel(String name)
    {
        super(name, SwingConstants.CENTER);

        setName("VertexLabel " + name);
        setFont(Typography.MONO_FONT);   // node numbers render in the chat's code stack
        setBounds(0, 0, Vertex.D, Vertex.D);
        setForeground(Color.BLACK);
    }
}
