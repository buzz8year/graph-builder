package visualizer.vertex;

import visualizer.graph.Graph;

import javax.swing.*;

public class VertexDialog extends JFrame
{
    public String title = "Vertex";
    public JLabel question = new JLabel("Enter the Vertex ID (Should be 1 char):");

    public Graph graph;

    public VertexDialog(Graph graph)
    {
        super();
        this.graph = graph;

        String val = getPaneAnswer();
        if (val != null)
            graph.addVertex(val);
    }

    public String getPaneAnswer()
    {
        String answer = JOptionPane.showInputDialog(this, question, title, JOptionPane.QUESTION_MESSAGE);

        if (answer == null)
            return null;

        if (answer.length() != 1 || answer.isBlank())
            return getPaneAnswer();

        return answer;
    }

}