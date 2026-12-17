package visualizer.status;

// NOTE: The status card's state, free of Swing. The command name lives on the
// ModeLabel (read live by the panel); this holds only what the card itself
// owns - the last result text and whether the current command was executed.
public final class StatusModel
{
    private String result = "";
    private boolean executed = false;

    public String resultText()   { return result; }
    public boolean isExecuted()  { return executed; }
    public boolean hasResult()   { return !result.isEmpty(); }

    // NOTE: Show a result (trimmed); empty clears it.
    public void showResult(String text)
    {
        result = text == null
                ? ""
                : text.trim();
    }

    // NOTE: The current command ran - dim the icon to mark it as done.
    public void markExecuted()
    {
        executed = true;
    }

    public void clearResult()
    {
        result = "";
    }
}
