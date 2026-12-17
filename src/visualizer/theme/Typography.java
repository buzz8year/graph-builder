package visualizer.theme;

import visualizer.font.SystemFontFamily;
import java.awt.Font;
import java.awt.GraphicsEnvironment;

/**
 * NOTE: Typography configuration. The UI font family is resolved once from the
 * bundled SF-Pro system font (SystemFontFamily), so every widget draws with the
 * same face/size. Widgets read these named fonts instead of constructing their own
 * or calling deriveFont(...) inline.
 */
public final class Typography
{
    private Typography() {}

    public static final int UI_SIZE = 13;

    public static final Font UI_FONT    = new Font(SystemFontFamily.get(), Font.PLAIN, UI_SIZE);
    public static final Font CHAT_FONT  = new Font(SystemFontFamily.get(), Font.PLAIN, 14);
    public static final Font ANNOT_FONT = new Font(SystemFontFamily.get(), Font.PLAIN, 11);
    public static final Font MONO_FONT  = new Font(monoFontFamily(), Font.PLAIN, 12);

    // NOTE: Semantic UI fonts (previously inline deriveFont(...) sizes in the widgets)
    public static final Font UI_FONT_BOLD  = UI_FONT.deriveFont(Font.BOLD);
    public static final Font SECTION_FONT  = UI_FONT.deriveFont(13f);   // NOTE: panel titles
    public static final Font HINT_FONT     = UI_FONT.deriveFont(12f);   // NOTE: secondary hint text
    public static final Font SEARCH_FONT   = UI_FONT.deriveFont(22f);   // NOTE: search field
    public static final Font LIST_FONT     = UI_FONT.deriveFont(15f);   // NOTE: history list rows
    public static final Font CAPTION_FONT  = UI_FONT.deriveFont((float) (UI_SIZE - 4)); // NOTE: status caption

    // NOTE: line height for the chat transcript (scaled from UI_SIZE)
    public static final int LINE_HEIGHT = Math.round(UI_SIZE * 1.4f);

    public static Font ui() { return UI_FONT; }

    // NOTE: Mono font: keep a real monospace family (Menlo/Monaco when present);
    // never map to the UI font, so code/log text stays aligned.
    public static String monoFontFamily()
    {
        String[] candidates = {"Menlo", "Monaco"};
        Font f = new Font(Font.MONOSPACED, Font.PLAIN, 12);

        String resolved = f.getFamily();
        String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();

        for (String c : candidates)
            for (String n : names)
                if (n.equalsIgnoreCase(c))
                    return c;

        return Font.MONOSPACED;
    }
}
