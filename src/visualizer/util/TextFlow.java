package visualizer.util;

import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.List;

// NOTE: Pure text-layout helpers for the status card. No Swing state - just
// word-wrapping a string into at most maxLines (with an ellipsis on overflow)
// and truncating a single line to a pixel width. Used by StatusRenderer.
public final class TextFlow
{
    FontMetrics fm;
    int maxWidth;
    int maxLines;

    public TextFlow(FontMetrics fm, int maxWidth, int maxLines) {
        this.fm = fm;
        this.maxWidth = maxWidth;
        this.maxLines = maxLines;
    }

    // NOTE: Greedy word-wrap to <= maxLines. If the text needs more lines than
    // fit, the last shown line is truncated with an ellipsis.
    public String[] wrap(String s)
    {
        if (s == null)
            s = "";

        s = s.trim();
        if (s.isEmpty())
            return new String[0];

        StringBuilder line = new StringBuilder();
        List<String> out = new ArrayList<>();
        int width = 0;

        String[] words = s.split("\\s+");
        processWordsToFit(words, line, out, width);

        if (!line.isEmpty() && out.size() < maxLines)
            out.add(line.toString());

        // NOTE: If there is leftover text beyond the shown lines, mark the last
        // shown line as truncated with an ellipsis.
        boolean truncated = !s.isEmpty() && out.size() >= maxLines;
        String[] res = out.toArray(new String[0]);

        if (truncated && res.length > 0)
            res[res.length - 1] = elide(res[res.length - 1] + " …");

        return res;
    }

    private void processWordsToFit(
            String[] words,
            StringBuilder line,
            List<String> out,
            int width)
    {
        for (String word : words)
        {
            int wordWidth = fm.stringWidth(word);

            // NOTE: A single word wider than the line:
            // hard-break it so it never disappears off the edge.
            if (wordWidth > maxWidth)
            {
                // NOTE: flush current line
                if (!line.isEmpty())
                {
                    out.add(line.toString());
                    line.setLength(0);
                    width = 0;
                }

                StringBuilder chunk = new StringBuilder();
                processWordForRemainingChunk(word, chunk, out);

                if (!chunk.isEmpty() && out.size() < maxLines)
                    out.add(chunk.toString());

                if (out.size() >= maxLines)
                    break;

                continue;
            }

            int add = line.isEmpty() ? wordWidth : fm.charWidth(' ') + wordWidth;
            if (width + add <= maxWidth)
            {
                if (!line.isEmpty()) line.append(' ');
                line.append(word);
                width += add;
            }
            else
            {
                out.add(line.toString());
                line.setLength(0);

                line.append(word);
                width = wordWidth;

                if (out.size() >= maxLines)
                    break;
            }
        }
    }

    private void processWordForRemainingChunk(
        String word,
        StringBuilder chunk,
        List<String> out)
    {
        int chunkWidth = 0;
        for (int i = 0; i < word.length(); i++)
        {
            char c = word.charAt(i);
            int charWidth = fm.charWidth(c);

            if (chunkWidth + charWidth > maxWidth)
            {
                out.add(chunk.toString());
                chunk.setLength(0);
                chunkWidth = 0;

                if (out.size() >= maxLines)
                    break;
            }

            chunk.append(c);
            chunkWidth += charWidth;
        }
    }

    // NOTE: Truncate a single line to fit maxWidth pixels, appending an ellipsis.
    public String elide(String s)
    {
        if (fm.stringWidth(s) <= maxWidth)
            return s;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++)
        {
            String trial = sb.append(s.charAt(i)).toString();

            if (fm.stringWidth(trial + " …") > maxWidth)
                return sb.substring(0, Math.max(0, sb.length() - 1)) + " …";
        }

        return s;
    }
}
