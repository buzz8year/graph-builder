package visualizer.theme;

import java.awt.Color;
import java.awt.Font;

// NOTE: The status card's look + layout, in one place - palette colors, the
// paddings/row-heights the card paints by, the badge caption and its fonts.
// Mirrors Palette/Typography: hardcoded finals derived from the shared theme,
// so the card re-themes automatically when Palette changes.
public final class StatusStyle
{
    private StatusStyle() {}

    // NOTE: Colors come straight from the active palette.
    public static final Color PANEL_FILL  = Palette.PANEL;
    public static final Color BLUISH      = Palette.BLUISH;
    public static final Color ACCENT      = Palette.ACCENT;
    public static final Color MUTED       = Palette.MUTED;
    public static final Color TEXT        = Palette.TEXT;

    // NOTE: Fonts come from the shared typography (caption for the badge, UI
    // for the command name and result lines).
    public static final Font NAME_FONT    = Typography.UI_FONT;
    public static final Font CAPTION_FONT = Typography.CAPTION_FONT;

    // NOTE: Card geometry / spacing.
    public static final int PAD_X      = 12;   // NOTE: horizontal padding
    public static final int PAD_TOP    = 5;   // NOTE: vertical padding
    public static final int CMD_ROW    = 30;   // NOTE: height of the command row
    public static final int LINE_H     = 19;   // NOTE: result-line height
    public static final int RESULT_LINES = 4;  // NOTE: max result lines shown

    // NOTE: The badge ("command") pill.
    public static final String BADGE_CAP   = "CURRENT";
    public static final int BADGE_MIN_W    = 70;   // NOTE: badge never narrower than this
    public static final int BADGE_PAD_X    = 8;    // NOTE: caption side padding (badge width = cap + 2*PAD_X)
    public static final int BADGE_PAD_Y    = 3;    // NOTE: caption vertical padding
    public static final int BADGE_MIN_H    = 18;   // NOTE: badge never shorter than this

    // NOTE: Icon sits to the right of the badge with this gap; the name sits
    // just right of the icon.
    public static final int ICON_GAP       = 6;    // NOTE: badge -> icon gap
    public static final int ICON_NAME_GAP  = 6;    // NOTE: icon -> name gap
    public static final int ICON_SIZE      = 18;   // NOTE: glyph size

    // NOTE: When executed, the icon dims to this alpha (0-255).
    public static final int ICON_DIM_ALPHA = 175;

    // NOTE: The rounded card radius.
    public static final int CARD_RADIUS = 18;
}
