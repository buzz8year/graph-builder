package visualizer.label;


import visualizer.theme.Typography;
import visualizer.graph.Graph;

import javax.swing.*;
import java.awt.*;

public class Display extends JLabel
{
    public Graph graph;
    public String state;
    public final static String STATE_INIT = "Please choose a starting vertex";
    public final static String STATE_WAIT = "Please wait...";
    public static final String DELIMITER = " -> ";

    public Display()
    {
        super("", SwingConstants.LEFT);
        this.state = STATE_INIT;

        setName("Display");
        setForeground(Color.RED);
        setFont(Typography.UI_FONT);
    }


    public void setGraph(Graph graph)
    {
        this.graph = graph;
    }


    public void update(String state)
    {
        // System.out.println(state);
        this.state = state;
        setText(state);
        // The red label sits behind the graph canvas, so mirror the text into
        // the status zone's right-hand result field where it is actually visible.
        if (graph != null) graph.showResult(state);
    }


}
