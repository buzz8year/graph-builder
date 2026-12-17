package visualizer.status;

import java.awt.*;

import visualizer.icon.AppIcons;
import visualizer.theme.Palette;
import visualizer.theme.StatusStyle;
import visualizer.util.TextFlow;

// NOTE: All the status-card painting, decoupled from the Swing component. It
// draws the rounded card, the "command" badge, the command icon/name row and
// the wrapped result lines, reading state from a StatusModel and look from StatusStyle.
// The owning component is passed so icons can paint themselves.
public final class StatusRenderer
{
    private final StatusModel model;
    private final Component owner;
    private String commandName;
    private Graphics2D g2;
    private int width;

    public StatusRenderer(Component owner, StatusModel model)
    {
        this.owner = owner;
        this.model = model;
    }

    public void paint(Graphics2D g2, int width, String commandName)
    {
        this.g2 = g2;
        this.width = width - StatusStyle.PAD_X * 3;
        this.commandName = commandName;

        // NOTE: Smooth text + shapes.
        setAntialiasing();
        // NOTE: Rounded card fill + border.
        drawCard();
        // NOTE: Result area (command badge + result).
        drawResultArea();
    }

    private void setAntialiasing()
    {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private void drawCard()
    {
        int height = contentHeight(model.hasResult());

        g2.setColor(StatusStyle.PANEL_FILL);
        g2.drawRoundRect(0, 0, width, height, StatusStyle.CARD_RADIUS, StatusStyle.CARD_RADIUS);
    }

    private void drawResultArea()
    {
        int iconX = drawBadge();
        drawIcon(iconX);

        // NOTE: Command name line.
        Font fontName = StatusStyle.NAME_FONT;
        g2.setFont(fontName);

        g2.setColor(StatusStyle.TEXT);
        g2.drawString(commandName, iconX + 20, baseline(fontName, StatusStyle.CMD_ROW));

        // NOTE: Result area (when present).
        if (model.hasResult())
            drawResult(fontName);
    }

    // NOTE: "command" badge pill, sized from the caption width.
    private int drawBadge()
    {
        FontMetrics captionFM = g2.getFontMetrics(StatusStyle.CAPTION_FONT);

        int badgeWidth = Math.max(captionFM.stringWidth(StatusStyle.BADGE_CAP) + 2 * StatusStyle.BADGE_PAD_X, StatusStyle.BADGE_MIN_W);
        int badgeHeight = Math.max(captionFM.getHeight() + 2 * StatusStyle.BADGE_PAD_Y, StatusStyle.BADGE_MIN_H);

        g2.setColor(StatusStyle.BLUISH);
        g2.fillRoundRect(StatusStyle.PAD_X, StatusStyle.PAD_TOP, badgeWidth, badgeHeight, 20, 20);

        g2.setColor(StatusStyle.ACCENT);
        g2.drawRoundRect(StatusStyle.PAD_X, StatusStyle.PAD_TOP, badgeWidth, badgeHeight, 20, 20);

        g2.setColor(Palette.WHITE);
        g2.setFont(StatusStyle.CAPTION_FONT);
        g2.drawString(StatusStyle.BADGE_CAP,
                StatusStyle.PAD_X + StatusStyle.BADGE_PAD_X + 5,
                StatusStyle.PAD_TOP + baseline(StatusStyle.CAPTION_FONT, badgeHeight) + 0.5f);

        return StatusStyle.PAD_X + badgeWidth + StatusStyle.ICON_GAP;
    }

    // NOTE: If there is an icon, draw it instead of the text glyph.
    private void drawIcon(int iconX)
    {
        String iconKey = AppIcons.keyForCommand(commandName);
        javax.swing.Icon icon = AppIcons.glyph(iconKey);

        if (model.isExecuted())
        {
            java.awt.Composite base = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, StatusStyle.ICON_DIM_ALPHA / 255f));

            // icon.paintIcon(owner, g2, iconX, StatusStyle.PAD_TOP + (StatusStyle.CMD_ROW - icon.getIconHeight()) / 2);
            icon.paintIcon(owner, g2, iconX, StatusStyle.PAD_TOP + 2);
            g2.setComposite(base);
        }
        else icon.paintIcon(owner, g2, iconX, StatusStyle.PAD_TOP + 2);
    }

    private void drawResult(Font fontName)
    {
        int y = StatusStyle.PAD_TOP + StatusStyle.CMD_ROW + StatusStyle.PAD_TOP;
        g2.setColor(StatusStyle.TEXT);
        g2.setFont(fontName);

        FontMetrics lineFM = g2.getFontMetrics(fontName);
        int maxWidth = Math.max(1, width - 2 * StatusStyle.PAD_X);

        javax.swing.Icon icon = AppIcons.glyph("status-out");
        icon.paintIcon(owner, g2, StatusStyle.PAD_X, y + 1);

        TextFlow textFlow = new TextFlow(lineFM, maxWidth, StatusStyle.RESULT_LINES);
        String[] lines = textFlow.wrap(model.resultText());

        for (String ln : lines)
        {
            g2.setColor(StatusStyle.MUTED);
            int lineY = y + baseline(fontName, StatusStyle.LINE_H);

            // if (ln.equals(lines[0])) g2.setColor(StatusStyle.TEXT);
            g2.drawString(ln, StatusStyle.PAD_X * 3, lineY);
            y += StatusStyle.LINE_H;
        }
    }

    // NOTE: Content height for the given width + whether a result is shown
    // (shared by paint so the card always sizes itself the same way).
    public int contentHeight(boolean hasResult)
    {
        int height = StatusStyle.PAD_TOP + StatusStyle.CMD_ROW;

        //if (hasResult)
            height += StatusStyle.RESULT_LINES * StatusStyle.LINE_H + StatusStyle.PAD_TOP;

        height += StatusStyle.PAD_TOP;
        return height;
    }

    // NOTE: The vertical baseline that centres a line of height h within h,
    // measured from the top of the row.
    private int baseline(Font f, int h)
    {
        FontMetrics fm = g2.getFontMetrics(f);
        return (h - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent();
    }
}
