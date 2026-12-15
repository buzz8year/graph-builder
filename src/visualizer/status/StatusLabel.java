package visualizer.status;

import visualizer.MainFrame;
import visualizer.label.ModeLabel;
import visualizer.icon.AppIcons;
import visualizer.panel.SidePanel;

import javax.swing.*;
import java.awt.*;

// NOTE: Rounded status zone, styled like the hover popovers / the app's dark chrome.
// Two children: the last applied command on its own line at the top, and the
// algorithm's output below it in a taller area (RESULT_LINES lines) that wraps
// long lines instead of eliding them, so the whole result is readable. The zone
// dims to a bit transparent once that command has finished executing.
public class StatusLabel extends JPanel
{
    private static final Color PANEL_FILL = visualizer.ApplicationRunner.PANEL;   // NOTE: chat card surface
    private static final Color ACCENT     = visualizer.ApplicationRunner.ACCENT;   // NOTE: indigo accent
    private static final Color MUTED      = visualizer.ApplicationRunner.MUTED;    // NOTE: gray secondary
    private static final Color TEXT       = visualizer.ApplicationRunner.TEXT;      // NOTE: white primary
    private static final int PAD_X        = 12;   // NOTE: text inset inside the rounded fill
    private static final int PAD_TOP      = 11;   // NOTE: inset at the top of the fill (1px more room above the badge line)
    private static final int CMD_ROW      = 32;   // NOTE: height of the command line
    private static final int LINE_H       = 19;   // NOTE: height of one wrapped result line
    private static final int RESULT_LINES = 4;    // NOTE: lines kept for the output

    // NOTE: algorithm output, wrapped under the command
    private String result = "";
    private boolean executed = false;

    // NOTE: the mode/command name is never stored here -- it is read from ModeLabel, so
    // there is exactly one copy of it. This class owns only the run-state (executed).
    private final ModeLabel mode;

    public StatusLabel(ModeLabel mode)
    {
        this.mode = mode;

        setName("Status");

        // NOTE: we paint our own rounded panel
        setOpaque(false);

        // NOTE: Hosted by the left panel bar (SidePanel, SOUTH), so it needs a layout
        // size instead of absolute frame bounds. Take a bit more than the bar's
        // inner column and keep it taller: the command and its result each get a
        // full row instead of being elided to fit.
        setPreferredSize(new Dimension(MainFrame.SIDEBAR_W - 2 * SidePanel.PAD + 16,
                PAD_TOP + CMD_ROW + RESULT_LINES * LINE_H));
    }

    // NOTE: ModeLabel picked a new mode/command: the name is read from ModeLabel at paint
    // time, so this only clears the "already ran" dimming -- a fresh selection is pending.
    public void modeChanged()
    {
        executed = false;

        // NOTE: keep the layout in step with the zone's state
        revalidate();
        repaint();
    }

    // NOTE: Algorithm output (e.g. "DFS : 0 -> 1 -> 2"): the second child, drawn in
    // white under the command and wrapped across RESULT_LINES lines.
    public void showResult(String text)
    {
        result = (text == null) ? "" : text;
        revalidate();
        repaint();
    }

    // NOTE: The shown command has finished: keep the name but render it semi-transparent.
    public void markExecuted()
    {
        executed = true;
        revalidate();
        repaint();
    }

    // NOTE: vertically-centred baseline for the given font
    private int baseline(Graphics2D g2, Font f, int h)
    {
        FontMetrics fm = g2.getFontMetrics(f);
        return (h + fm.getAscent() - fm.getDescent()) / 2;
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int a = executed ? 175 : 255;           // NOTE: "a bit transparent" once already executed
        int right = w - PAD_X;                  // NOTE: right edge of the text area

        g2.setColor(PANEL_FILL);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);

        // NOTE: no outline: the container reads as a plain filled zone

        // NOTE: child 1 -- the command line, fixed at the top of the zone
        int rowH = CMD_ROW;
        int y = PAD_TOP;

        // NOTE: the name comes straight from ModeLabel -- there is no second copy here
        // to drift out of step, and "None" is shown as-is so both surfaces agree.
        String name = (mode == null || mode.cmd == null) ? "" : mode.cmd;

        // NOTE: glyph of the shown command (same icon language as the menu bar),
        // then the muted CURRENT caption, then the command name
        String iconKey = name.isEmpty()
                ? "status-cmd"
                : AppIcons.keyForCommand(name);

        java.awt.Composite base = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a / 255f));

        javax.swing.Icon cmdIcon = AppIcons.glyph(iconKey);
        cmdIcon.paintIcon(this, g2, PAD_X, y + (rowH - cmdIcon.getIconHeight()) / 2);

        g2.setComposite(base);
        // NOTE: the caption is a badge -- an accent-tinted chip with fully rounded ends --
        // so it reads as a label attached to the value beside it, not as part of a sentence.
        // NOTE: the badge glyphs are 4px smaller than the UI font (2px on top of the first
        // step), but the chip keeps the full UI line height, so the row layout and the
        // name's baseline do not shift.
        Font capF = visualizer.ApplicationRunner.ui().deriveFont((float) (visualizer.ApplicationRunner.UI_SIZE - 4));
        g2.setFont(capF);

        // NOTE: width of the small text
        FontMetrics capM = g2.getFontMetrics(capF);
        // NOTE: its height
        FontMetrics lineM = g2.getFontMetrics(visualizer.ApplicationRunner.UI_FONT);

        String cap = "CURRENT";
        int capX = PAD_X + 16 + 6;

        int badgePadX = 8, badgePadY = 3;
        int badgeW = capM.stringWidth(cap) + 2 * badgePadX;
        int badgeH = lineM.getAscent() + lineM.getDescent() + 2 * badgePadY;
        if (badgeH > rowH) badgeH = rowH;
        int badgeY = y + (rowH - badgeH) / 2;
        // NOTE: pill-shaped ends
        int arc = badgeH;

        // NOTE: every part of the chip fades with the row (alpha a) once the command has run
        g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), a * 64 / 255));
        g2.fillRoundRect(capX, badgeY, badgeW, badgeH, arc, arc);

        g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), a * 150 / 255));
        g2.setStroke(new BasicStroke(1f));

        g2.drawRoundRect(capX, badgeY, badgeW, badgeH, arc, arc);
        g2.setColor(new Color(TEXT.getRed(), TEXT.getGreen(), TEXT.getBlue(), a));

        // NOTE: centred inside the chip height
        g2.drawString(cap,
                capX + badgePadX,
                badgeY + (badgeH - capM.getHeight()) / 2 + capM.getAscent());

        int x = capX + badgeW + 10;

        Font cmdF = visualizer.ApplicationRunner.UI_FONT;
        g2.setFont(cmdF);

        g2.setColor(new Color(TEXT.getRed(), TEXT.getGreen(), TEXT.getBlue(), a));
        String shown = elide(name, g2.getFontMetrics(cmdF), right - x);

        g2.drawString(shown, x, y + baseline(g2, cmdF, rowH));
        y += rowH;

        // NOTE: child 2 -- the algorithm output. It gets the rest of the zone and wraps
        // to as many lines as it needs, so a long traversal reads in full.
        if (!result.isEmpty())
        {
            Font resF = visualizer.ApplicationRunner.UI_FONT;
            g2.setFont(resF);

            g2.setColor(new Color(TEXT.getRed(), TEXT.getGreen(), TEXT.getBlue(), a));
            FontMetrics fm = g2.getFontMetrics(resF);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a / 255f));
            javax.swing.Icon outIcon = AppIcons.glyph("status-out");

            outIcon.paintIcon(this, g2, PAD_X, y + (LINE_H - outIcon.getIconHeight()) / 2);
            g2.setComposite(base);

            int resX = PAD_X + 16 + 6;
            int availW = right - resX;

            // NOTE: no bottom inset: the last line's own descender is the margin, so
            // every pixel of the zone is usable for wrapped text
            int availH = h - y;
            int maxLines = Math.max(RESULT_LINES, availH / LINE_H);
            String[] wrapped = wrap(result, fm, availW, maxLines);

            for (int i = 0; i < wrapped.length; i++)
                g2.drawString(wrapped[i], resX, y + i * LINE_H + baseline(g2, resF, LINE_H));
        }

        g2.dispose();

    }

    /*
     * NOTE: Break the result into lines that fit availW, capped at maxLines: only the
     * last kept line gets an ellipsis, so anything the zone cannot show is still
     * signaled rather than silently dropped.
     */
    private String[] wrap(String s, FontMetrics fm, int availW, int maxLines)
    {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();

        for (String word : s.split(" "))
        {
            String trial = cur.isEmpty()
                    ? word
                    : cur + " " + word;

            if (fm.stringWidth(trial) > availW && !cur.isEmpty())
            {
                out.add(cur.toString());
                cur = new StringBuilder(word);
            }
            else cur = new StringBuilder(trial);

            // NOTE: single word longer than the row
            while (fm.stringWidth(cur.toString()) > availW)
            {
                int take = cur.length();
                while (take > 1 && fm.stringWidth(cur.substring(0, take)) > availW)
                    take--;

                out.add(cur.substring(0, take));
                cur = new StringBuilder(cur.substring(take));
            }
        }

        if (!cur.isEmpty())
            out.add(cur.toString());

        if (out.size() > maxLines)
        {
            String tail = out.get(maxLines - 1)
                    + " "
                    + String.join(" ", out.subList(maxLines - 1, out.size()));

            out = new java.util.ArrayList<>(out.subList(0, maxLines - 1));
            out.add(elide(tail.trim(), fm, availW));
        }
        return out.toArray(new String[0]);
    }

    // NOTE: trim from the tail and add an ellipsis until the string fits maxW pixels
    private String elide(String s, FontMetrics fm, int maxW)
    {
        String ell = "...";
        if (maxW <= fm.stringWidth(ell))
            return "";

        int i = s.length();
        while (i > 0 && fm.stringWidth(s.substring(0, i) + ell) > maxW)
            i--;

        return i > 0
                ? s.substring(0, i) + ell
                : "";
    }
}
