package visualizer.edge;

import visualizer.graph.Graph;

import javax.swing.*;

public class EdgeDialog extends JFrame
{
    public JLabel question = new JLabel("Enter weight:" );
    public String title = "Edge";
    public String info = "Selected : ";

    public Graph graph;

    public EdgeDialog(Graph graph)
    {
        super();
        this.graph = graph;

        info += graph.selected.toString();

        Integer value = getPaneAnswer();
        if (value != null)
            graph.addEdgeTwice(value);
    }

    public Integer getPaneAnswer()
    {
        String answer = JOptionPane.showInputDialog(this, question, title, JOptionPane.QUESTION_MESSAGE);

        if (answer == null)
            return null;

        if (answer.isBlank())
            return getPaneAnswer();

        try {
            // The old code validated with Double.parseDouble (which accepts a
            // decimal like "5.5") but then parsed with Integer.parseInt (which
            // rejects it). The NumberFormatException fell into the catch, which
            // re-prompted — so entering a decimal looped forever. Parse once as
            // a double and round to an int so validation and parsing agree.
            return (int) Math.round(Double.parseDouble(answer));
        }
        catch(NumberFormatException e) {
            return getPaneAnswer();
        }

    }

}