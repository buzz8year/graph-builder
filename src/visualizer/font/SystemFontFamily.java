package visualizer.font;

import java.awt.*;

public class SystemFontFamily
{
    public static String cachedFamily = null;

    /**
     * NOTE: Font family used for ALL app text: Apple's system font (SF).
     * On macOS Java the SF UI font is registered as ".AppleSystemUIFont" (bold
     * maps to SF Pro automatically via the system). We verify by constructing the
     * Font and checking getFamily() rather than trusting getAllFonts() names,
     * because Java silently substitutes unknown names. Falls back to SF Pro /
     * Helvetica Neue / Segoe UI / DejaVu / system sans on other platforms.
     */
    public static String get()
    {
        if (cachedFamily != null)
            return cachedFamily;

        String[] prefs = {
                ".AppleSystemUIFont",   // SF UI on macOS  (preferred)
                "SF Pro Text",
                "SF Pro Display",
                "SF Pro",
                "HelveticaNeue",
                "Helvetica Neue",
                "Segoe UI",
                "DejaVu Sans",
                "Arial"
        };

        for (String candidate : prefs)
        {
            try
            {
                Font f = new Font(candidate, Font.PLAIN, 14);
                String fam = f.getFamily();

                if (fam == null)
                    continue;

                boolean matches = FontMatcher.isMatches(candidate, fam);
                if (matches)
                {
                    cachedFamily = fam;
                    return fam;
                }
            }
            catch (Throwable ignored) {}
        }

        cachedFamily = Font.SANS_SERIF;

        return cachedFamily;
    }
}
