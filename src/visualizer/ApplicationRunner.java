package visualizer;

import com.formdev.flatlaf.FlatDarkLaf;
import visualizer.font.SystemFontFamily;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.GraphicsEnvironment;

public class ApplicationRunner
{
    // NOTE: Palette copied from the chat client window this session runs in (MLX-Serve):
    // sampled straight off a screenshot of that window -- a neutral macOS dark
    // gray ramp with the system-blue accent. The grays below are nudged a bit
    // bluish (blue channel lifted above red) at the same lightness, so the
    // window reads cool rather than indigo.

    // NOTE: main content pane (graph frame)
    public static final Color BG      = new Color(0x171a21);
    // NOTE: card / bubble / composer
    public static final Color PANEL   = new Color(0x181b22);
    // NOTE: raised control / hover
    public static final Color SURFACE = new Color(0x252932);
    // NOTE: sidebar (left panel)
    public static final Color RAIL    = new Color(0x151820);
    // NOTE: system blue accent
    public static final Color ACCENT  = new Color(0x3478f6);
    // NOTE: system green (success)
    public static final Color ACCENT2 = new Color(0x65c466);
    // NOTE: system red
    public static final Color DANGER  = new Color(0xeb564f);
    // NOTE: system yellow
    public static final Color WARNING = new Color(0xf8d849);
    // NOTE: text-primary
    public static final Color TEXT    = new Color(0xdcdcdc);
    // NOTE: text-secondary
    public static final Color MUTED   = new Color(0x9f9f9f);
    // NOTE: All borders: the chat's hairline separators, lighter than the pane.
    public static final Color BORDER  = new Color(0x2e2e2e);
    // NOTE: brighter separator
    public static final Color HAIR    = new Color(0x4b4b4b);

    // NOTE: Typography: chat type scale ----
    // Chrome text uses the system UI font at the chat's body size; graph data
    // (node / edge / queue numbers) renders in the chat's mono code stack.
    // NOTE: --type-body (.8125rem)
    public static final int  UI_SIZE   = 13;
    public static final Font UI_FONT   = new Font(SystemFontFamily.get(), Font.PLAIN, UI_SIZE);
    // NOTE: --type-chat
    public static final Font CHAT_FONT  = new Font(SystemFontFamily.get(), Font.PLAIN, 14);
    // NOTE: --type-annotation
    public static final Font ANNOT_FONT = new Font(SystemFontFamily.get(), Font.PLAIN, 11);
    // NOTE: ui-monospace
    public static final Font MONO_FONT  = new Font(monoFontFamily(), Font.PLAIN, 12);

    // NOTE: Uniform line height (px) used wherever text is laid out / painted.
    public static final int  LINE_HEIGHT = Math.round(UI_SIZE * 1.4f);   // ~20px

    // NOTE: Convenience: the canonical font for any component or paint call.
    public static Font ui() { return UI_FONT; }

    public static void main(String[] args)
    {
        // NOTE: force the NATIVE macOS title bar to the DARK appearance so it matches the
        // always-dark graph frame (0x171a21) instead of the default light gray — regardless
        // of the OS light/dark setting (content is always FlatDarkLaf). Keeps the OS title
        // bar (and native resizing) intact. Must run before any UI/AWT code (JDK 14+).
        //System.setProperty("apple.awt.application.appearance", "dark");

        applyTheme();
        new MainFrame();
    }

    private static void applyTheme()
    {
        String fam = SystemFontFamily.get();

        // NOTE: single canonical font (plain, UI_SIZE)
        Font base = UI_FONT;

        try
        {
            FlatDarkLaf.setup();

            // NOTE: Accent + focus ring (indigo, thin border, like the reference inputs).
            UIManager.put("Component.accentColor", ACCENT);
            UIManager.put("Component.focusColor", ACCENT);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.borderWidth", 1);
            UIManager.put("Component.borderColor", BORDER);
            UIManager.put("Component.borderColorFocused", BORDER);
            UIManager.put("Button.default.startBackground", ACCENT);
            UIManager.put("Button.default.startForeground", TEXT);

            // NOTE: Zoning copied from the chat window: grey pane, darker cards,
            // raised controls on hover, thin separators.
            UIManager.put("Panel.background", BG);
            UIManager.put("content.background", BG);
            UIManager.put("OptionPane.background", BG);
            UIManager.put("OptionPane.messageForeground", TEXT);
            UIManager.put("Tree.background", BG);
            UIManager.put("control", PANEL);
            UIManager.put("Button.background", SURFACE);
            UIManager.put("Button.foreground", TEXT);
            UIManager.put("Button.default.background", ACCENT);
            UIManager.put("Button.default.foreground", new Color(0xffffff));

            // NOTE: Zoning: near-black chrome, subtle card surfaces, thin separators.
            UIManager.put("MenuBar.background", RAIL);
            UIManager.put("JMenuBar.border", new EmptyBorder(0,0,0,0));
            UIManager.put("Menu.foreground", TEXT);
            UIManager.put("Menu.background", RAIL);
            UIManager.put("Menu.foreground", TEXT);
            UIManager.put("Menu.selectionBackground", SURFACE);
            UIManager.put("MenuItem.background", PANEL);
            UIManager.put("Menu.iconTextGap", 20);
            UIManager.put("MenuItem.selectionBackground", SURFACE);
            UIManager.put("MenuItem.selectionForeground", TEXT);
            UIManager.put("PopupMenu.background", PANEL);
            UIManager.put("PopupMenu.borderColors", BORDER);
            UIManager.put("TextField.background", SURFACE);
            UIManager.put("TextField.foreground", TEXT);
            UIManager.put("Label.foreground", TEXT);
            UIManager.put("Separator.foreground", BORDER);

            // NOTE: Corner radii from the chat's geometry tokens: controls/rows 6px,
            // fields 8px, cards 10px, composer 18px.
            // NOTE: --control-radius
            UIManager.put("Component.arc", 6);
            UIManager.put("Button.arc", 6);
            // NOTE: --row-radius
            UIManager.put("MenuBar.arc", 6);
            UIManager.put("Menu.arc", 6);
            UIManager.put("MenuItem.arc", 6);
            // NOTE: --card-radius
            UIManager.put("PopupMenu.arc", 10);
            // -NOTE: -composer-radius
            UIManager.put("TextComponent.arc", 18);

            // NOTE: Tight padding on controls (chat button padding 6/10), roomier fields.
            UIManager.put("Button.margin", new Insets(6, 10, 6, 10));
            UIManager.put("TextField.margin", new Insets(8, 12, 8, 12));

            // NOTE: Demo selector: transparent fill, roomy padding, rounded thin border.
            UIManager.put("ComboBox.background", new Color(0, 0, 0, 0));
            UIManager.put("ComboBox.padding", new Insets(10, 10, 10, 10));
            UIManager.put("ComboBox.margin", new Insets(0, 0, 0, 0));
            UIManager.put("ComboBox.borderColor", new Color(0, 0, 0, 0));
            UIManager.put("ComboBox.arc", 40);
            UIManager.put("ComboBox.buttonBackground", new Color(0, 0, 0, 0));

            // NOTE: SF-style typography across the UI: set EVERY component font key
            // (and the FlatLaf bold-font companions) to the resolved SF family,
            // so all text in the app renders in the same typeface.
            applySystemFont(fam);
        }
        catch (Throwable t)
        {
            System.err.println("FlatLaf unavailable, using default L&F: " + t.getMessage());
        }
    }

    /**
     * NOTE: The chat UI paints code in `ui-monospace, monospace`; Java needs a family
     * actually registered in the toolkit, so try the macOS mono faces in order
     * and fall back to the logical MONOSPACED family.
     */
    public static String monoFontFamily()
    {
        java.util.List<String> names = java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());

        for (String n : new String[]{"Menlo", "Monaco"})
            if (names.contains(n))
                return n;

        return Font.MONOSPACED;
    }

    /**
     * NOTE: Make ALL text uniform: same family, same size (UI_SIZE), plain (no bold),
     * including FlatLaf's bold-font companions so nothing renders bold.
     */
    public static void applySystemFont(String fam)
    {
        String[] keys = {
            "control.font", "Label.font", "Button.font", "Menu.font", "MenuBar.font",
            "MenuItem.font", "MenuItem.acceleratorFont", "PopupMenu.font",
            "TextField.font", "TextArea.font", "EditorPane.font", "FormattedTextField.font",
            "PasswordField.font", "OptionPane.messageFont", "OptionPane.buttonFont",
            "ToolTip.font", "List.font", "Table.font", "TableHeader.font",
            "Tree.font", "ComboBox.font", "Slider.font", "ProgressBar.font",
            "SplitPane.font", "TabbedPane.font", "Viewport.font", "Panel.font",
            "Frame.font", "Dialog.font", "FileChooser.font", "Separator.font",
            "TitlePane.font", "ToggleButton.font", "Spinner.font",
            "CheckBox.font", "RadioButton.font", "LinkLabel.font",
            // NOTE: FlatLaf bold companion keys -> forced to PLAIN so no text is bold.
            "swingBoldFontAdd", "swingBoldFontControl", "swingBoldFontH1",
            "swingBoldFontH2", "swingBoldFontH3", "swingBoldFontMenu",
            "swingBoldFontParagraph", "swingBoldFontSectionHeader", "swingBoldFontSmall",
            "swingBoldFontTitle", "swingBoldFontWarningMessage", "swingBoldFontErrorMessage",
            "flatlaf.font", "flatlaf.boldFont",
        };
        for (String k : keys)
            UIManager.put(k, UI_FONT);   // NOTE: one font for everything: same family/size/plain

        // NOTE: FlatLaf syntheses bold by adding a point-size delta; disable it.
        UIManager.put("swingBoldFontAdd", 0);

        // NOTE: Family-name string keys.
        UIManager.put("Label.fontFamily",   fam);
        UIManager.put("control.fontFamily", fam);
    }
}
