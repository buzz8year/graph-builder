package visualizer.theme;

import java.awt.Color;

/**
 * NOTE: Dark palette — single source of truth for every color the app draws with.
 * The base values mirror the chat client's window palette (BG / PANEL / SURFACE / RAIL /
 * ACCENT / TEXT / MUTED / BORDER) so the two surfaces read as one system.
 * Widgets read these constants (and the withAlpha/scaleAlpha helpers) instead of
 * inlining their own colors or reassembling RGB+alpha by hand.
 */
public final class Palette
{
    private Palette() {}

    // NOTE: Core window chrome
    public static final Color BG        = new Color(0x171a21);
    public static final Color PANEL     = new Color(0x181b22);
    public static final Color SURFACE   = new Color(0x252932);
    public static final Color RAIL      = new Color(0x151820);
    public static final Color ACCENT    = new Color(0x3478f6);
    public static final Color ACCENT2   = new Color(0x65c466);
    public static final Color DANGER    = new Color(0xeb564f);
    public static final Color WARNING   = new Color(0xf8d849);
    public static final Color TEXT      = new Color(0xdcdcdc);
    public static final Color MUTED     = new Color(0x9f9f9f);
    public static final Color BORDER    = new Color(0x2e2e2e);
    public static final Color HAIR      = new Color(0x4b4b4b);

    // NOTE: Extra named colors that used to be inline literals in the widgets
    public static final Color TRANSPARENT   = new Color(0, 0, 0, 0);
    public static final Color BLUISH   = new Color(0, 120, 250, 50);
    public static final Color WHITE   = new Color(255, 255, 255, 255);
    public static final Color HINT          = new Color(150, 150, 150);   // NOTE: secondary hint gray
    public static final Color GLYPH         = new Color(240, 240, 240);   // NOTE: window-button glyph
    public static final Color WINDOW_BORDER = new Color(0x666666);              // NOTE: native title-bar border
    public static final Color VERTEX_IDLE   = new Color(80, 80, 80);      // NOTE: node before traversal
    public static final Color EDGE_DIM      = new Color(70, 70, 70);      // NOTE: dimmed edge
    public static final Color CYAN          = new Color(0x5ac8fa);              // NOTE: system cyan (hue)
    public static final Color ORANGE        = new Color(0xff9f0a);              // NOTE: system orange (hue)
    public static final Color EDGE_GLOW     = new Color(0, 130, 65);      // NOTE: green glow base (opaque)

    // NOTE: White icon/glyph tints at fixed alpha, used by the rail buttons
    public static final Color ICON_DIM     = new Color(255, 255, 255, 30);
    public static final Color ICON_SOFT    = new Color(255, 255, 255, 60);
    public static final Color ICON_NORMAL  = new Color(255, 255, 255, 95);
    public static final Color ICON_HOVER   = new Color(255, 255, 255, 165);

    // NOTE: Translucent white overlays (hairline / faint highlight)
    public static final Color HAIRLINE      = new Color(0x22ffffff, true); // NOTE: #ffffff22
    public static final Color OVERLAY_FAINT = new Color(0x10ffffff, true); // NOTE: #ffffff10

    /** NOTE: Keep c's RGB but set an explicit alpha (0..255, clamped). */
    public static Color withAlpha(Color c, int alpha)
    {
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** NOTE: Scale an existing color's own alpha by factor (0..1). */
    public static Color scaleAlpha(Color c, double factor)
    {
        return withAlpha(c, (int) Math.round(c.getAlpha() * factor));
    }
}
